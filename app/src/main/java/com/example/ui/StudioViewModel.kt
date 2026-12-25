package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.CoverExporter
import com.example.audio.DjMixerState
import com.example.audio.PlaybackState
import com.example.audio.StudioSynthEngine
import com.example.audio.WavExporter
import com.example.data.AiMusicRepository
import com.example.data.DownloadHistoryEntity
import com.example.data.GenerationJobEntity
import com.example.data.InstrumentType
import com.example.data.LyricsEntity
import com.example.data.MasteringParams
import com.example.data.MasteringPreset
import com.example.data.MusicGenre
import com.example.data.MusicProjectEntity
import com.example.data.NetworkMonitor
import com.example.data.PaymentLogEntity
import com.example.data.PlaceholderAiMusicRepository
import com.example.data.PlaylistEntity
import com.example.data.PlaylistSongCrossRef
import com.example.data.SingingStyle
import com.example.data.SongEntity
import com.example.data.SongMood
import com.example.data.StudioDatabase
import com.example.data.StudioPreferences
import com.example.data.SubscriptionPlan
import com.example.data.UserProfileState
import com.example.data.VocalStyle
import com.example.data.DjFxPad
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class RepeatMode(val label: String) {
    OFF("Off"),
    ALL("All"),
    ONE("One")
}

enum class StudioTab(val label: String) {
    HOME("Home"),
    CREATE("Create"),
    DJ("DJ Deck"),
    LIBRARY("My Songs"),
    PROFILE("Profile")
}

sealed interface ActiveSubScreen {
    data object None : ActiveSubScreen
    data class Editor(val songId: Long) : ActiveSubScreen
    data object AdminDashboard : ActiveSubScreen
    data object LyricsPlayer : ActiveSubScreen
}

data class CreateDraftState(
    val mode: String = "SONG", // SONG (Text-to-Song), LYRICS (Lyrics-to-Song), INSTRUMENTAL
    val prompt: String = "",
    val lyrics: String = "",
    val title: String = "",
    val titleSuggestions: List<String> = emptyList(),
    val genre: MusicGenre = MusicGenre.HEART_BROKEN,
    val customGenre: String = "",
    val language: String = "Hindi / Hinglish",
    val mood: SongMood = SongMood.HEARTBREAK,
    val singingStyle: SingingStyle = SingingStyle.SAD,
    val vocalStyle: VocalStyle = VocalStyle.MALE,
    val vocalTone: Float = 0.5f,
    val vocalPitch: Float = 0.5f,
    val vocalVibrato: Float = 0.4f,
    val bpm: Int = 72,
    val instruments: Set<InstrumentType> = setOf(
        InstrumentType.PIANO,
        InstrumentType.FLUTE,
        InstrumentType.STRINGS,
        InstrumentType.DRUMS
    ),
    val isGeneratingLyrics: Boolean = false,
    val isGeneratingSong: Boolean = false,
    val activeJobProgress: Int = 0,
    val activeJobStage: String = "",
    val lastNotice: String = "",
    val lastError: String = ""
)

class StudioViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = StudioDatabase.getInstance(application).studioDao()
    private val prefs = StudioPreferences(application)
    val aiRepository: AiMusicRepository = PlaceholderAiMusicRepository()
    val audioEngine = StudioSynthEngine()

    val isOnline: StateFlow<Boolean> = NetworkMonitor.observeIsOnline(application)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val songs: StateFlow<List<SongEntity>> = dao.observeSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedLyrics: StateFlow<List<LyricsEntity>> = dao.observeLyrics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val projects: StateFlow<List<MusicProjectEntity>> = dao.observeProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistEntity>> = dao.observePlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlistRefs: StateFlow<List<PlaylistSongCrossRef>> = dao.observePlaylistRefs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val jobs: StateFlow<List<GenerationJobEntity>> = dao.observeJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloads: StateFlow<List<DownloadHistoryEntity>> = dao.observeDownloads()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payments: StateFlow<List<PaymentLogEntity>> = dao.observePayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<UserProfileState> = prefs.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileState())

    val playbackState: StateFlow<PlaybackState> = audioEngine.playbackState
    val waveformBars: StateFlow<FloatArray> = audioEngine.waveformBars
    val djState: StateFlow<DjMixerState> = audioEngine.djState

    private val _selectedTab = MutableStateFlow(StudioTab.HOME)
    val selectedTab: StateFlow<StudioTab> = _selectedTab.asStateFlow()

    private val _subScreen = MutableStateFlow<ActiveSubScreen>(ActiveSubScreen.None)
    val subScreen: StateFlow<ActiveSubScreen> = _subScreen.asStateFlow()

    private val _librarySubTab = MutableStateFlow(0)
    val librarySubTab: StateFlow<Int> = _librarySubTab.asStateFlow()

    private val _draft = MutableStateFlow(CreateDraftState())
    val draft: StateFlow<CreateDraftState> = _draft.asStateFlow()

    private val _editorParams = MutableStateFlow(MasteringParams())
    val editorParams: StateFlow<MasteringParams> = _editorParams.asStateFlow()

    private val _editorSong = MutableStateFlow<SongEntity?>(null)
    val editorSong: StateFlow<SongEntity?> = _editorSong.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.ALL)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    private val _isShuffleEnabled = MutableStateFlow(false)
    val isShuffleEnabled: StateFlow<Boolean> = _isShuffleEnabled.asStateFlow()

    private val _playerVolume = MutableStateFlow(0.85f)
    val playerVolume: StateFlow<Float> = _playerVolume.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleRepeatMode() {
        _repeatMode.value = when (_repeatMode.value) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        showMessage("Repeat: ${_repeatMode.value.label}")
    }

    fun toggleShuffle() {
        _isShuffleEnabled.value = !_isShuffleEnabled.value
        showMessage(if (_isShuffleEnabled.value) "Shuffle ON" else "Shuffle OFF")
    }

    fun setPlayerVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _playerVolume.value = clamped
        audioEngine.setMasterVolume(clamped)
    }

    fun playNextSong() {
        val list = songs.value
        if (list.isEmpty()) return
        val currentId = playbackState.value.activeSong?.id
        if (_repeatMode.value == RepeatMode.ONE && currentId != null) {
            list.firstOrNull { it.id == currentId }?.let { playSong(it) }
            return
        }
        val next = if (_isShuffleEnabled.value && list.size > 1) {
            list.filter { it.id != currentId }.random()
        } else {
            val idx = list.indexOfFirst { it.id == currentId }
            list[(idx + 1).mod(list.size)]
        }
        playSong(next)
    }

    fun playPreviousSong() {
        val list = songs.value
        if (list.isEmpty()) return
        val currentId = playbackState.value.activeSong?.id
        val idx = list.indexOfFirst { it.id == currentId }
        val prev = list[(idx - 1).mod(list.size)]
        playSong(prev)
    }

    fun suggestSongTitles() {
        val state = _draft.value
        viewModelScope.launch {
            val suggestions = aiRepository.suggestTitles(state.prompt, state.genre, state.language)
            _draft.value = _draft.value.copy(
                titleSuggestions = suggestions,
                title = if (_draft.value.title.isBlank()) suggestions.firstOrNull().orEmpty() else _draft.value.title
            )
            showMessage("Suggested ${suggestions.size} song titles")
        }
    }

    fun downloadAndShareCover(song: SongEntity) {
        viewModelScope.launch {
            runCatching {
                val file = CoverExporter.saveCoverImage(getApplication(), song)
                CoverExporter.shareCoverFile(getApplication(), file, song.title)
                showMessage("Cover image saved: ${file.name}")
            }.onFailure {
                showMessage("Cover export failed: ${it.localizedMessage}")
            }
        }
    }

    fun selectTab(tab: StudioTab) {
        _subScreen.value = ActiveSubScreen.None
        _selectedTab.value = tab
    }

    fun openCreateWith(mode: String, genre: MusicGenre? = null) {
        _subScreen.value = ActiveSubScreen.None
        _selectedTab.value = StudioTab.CREATE
        _draft.value = _draft.value.copy(
            mode = mode,
            genre = genre ?: _draft.value.genre,
            bpm = (genre ?: _draft.value.genre).defaultBpm,
            lastError = ""
        )
    }

    fun openLibraryTab(index: Int) {
        _subScreen.value = ActiveSubScreen.None
        _librarySubTab.value = index
        _selectedTab.value = StudioTab.LIBRARY
    }

    fun setLibrarySubTab(index: Int) {
        _librarySubTab.value = index
    }

    fun openEditor(song: SongEntity) {
        val params = MasteringParams.fromSong(song)
        _editorSong.value = song
        _editorParams.value = params
        audioEngine.updateMastering(params)
        _subScreen.value = ActiveSubScreen.Editor(song.id)
    }

    fun openAdminDashboard() {
        _subScreen.value = ActiveSubScreen.AdminDashboard
    }

    fun openLyricsPlayer() {
        if (playbackState.value.activeSong != null) {
            _subScreen.value = ActiveSubScreen.LyricsPlayer
        }
    }

    fun navigateBack(): Boolean {
        return if (_subScreen.value != ActiveSubScreen.None) {
            _subScreen.value = ActiveSubScreen.None
            true
        } else {
            false
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    // Create Draft Updates
    fun updateDraft(transform: (CreateDraftState) -> CreateDraftState) {
        _draft.value = transform(_draft.value)
    }

    fun generateLyricsDraft() {
        val state = _draft.value
        if (state.isGeneratingLyrics) return
        viewModelScope.launch {
            _draft.value = state.copy(isGeneratingLyrics = true, lastError = "", lastNotice = "")
            try {
                val result = aiRepository.generateLyrics(
                    topic = state.prompt,
                    genre = state.genre,
                    language = state.language,
                    mood = state.mood
                )
                _draft.value = _draft.value.copy(
                    title = result.title,
                    lyrics = result.lyrics,
                    bpm = result.suggestedBpm,
                    isGeneratingLyrics = false,
                    lastNotice = result.notice
                )
                dao.insertLyrics(
                    LyricsEntity(
                        title = result.title,
                        topic = state.prompt.ifBlank { state.genre.displayName },
                        language = state.language,
                        genreName = state.genre.name,
                        mood = state.mood.label,
                        content = result.lyrics,
                        isPlaceholder = result.isPlaceholder
                    )
                )
                showMessage("Sample lyrics draft saved to Studio.")
            } catch (e: Exception) {
                _draft.value = _draft.value.copy(
                    isGeneratingLyrics = false,
                    lastError = e.localizedMessage ?: "Failed to generate lyrics draft."
                )
            }
        }
    }

    fun rewriteLyricsDraft(instruction: String) {
        val state = _draft.value
        if (state.isGeneratingLyrics) return
        viewModelScope.launch {
            _draft.value = state.copy(isGeneratingLyrics = true, lastError = "")
            try {
                val result = aiRepository.rewriteLyrics(state.lyrics, instruction, state.language)
                _draft.value = _draft.value.copy(
                    lyrics = result.lyrics,
                    isGeneratingLyrics = false,
                    lastNotice = result.notice
                )
            } catch (e: Exception) {
                _draft.value = _draft.value.copy(
                    isGeneratingLyrics = false,
                    lastError = e.localizedMessage ?: "Rewrite failed."
                )
            }
        }
    }

    fun generateCompleteSong(creditsCost: Int = 5) {
        val state = _draft.value
        if (state.isGeneratingSong) return
        viewModelScope.launch {
            val deducted = prefs.deductCredits(creditsCost)
            if (!deducted) {
                _draft.value = state.copy(lastError = "Not enough credits ($creditsCost needed). Visit Profile or Admin to top up local credits.")
                return@launch
            }
            _draft.value = state.copy(
                isGeneratingSong = true,
                activeJobProgress = 12,
                activeJobStage = "Creating generation job...",
                lastError = ""
            )

            val jobId = dao.insertJob(
                GenerationJobEntity(
                    prompt = state.prompt.ifBlank { "${state.genre.displayName} track" },
                    genreName = state.genre.name,
                    language = state.language,
                    status = "PROCESSING",
                    progress = 15,
                    stageLabel = "Creating song blueprint...",
                    creditsCost = creditsCost
                )
            )

            try {
                delay(450)
                _draft.value = _draft.value.copy(activeJobProgress = 38, activeJobStage = "Drafting structured lyrics...")
                dao.updateJob(
                    GenerationJobEntity(
                        id = jobId,
                        prompt = state.prompt.ifBlank { "${state.genre.displayName} track" },
                        genreName = state.genre.name,
                        language = state.language,
                        status = "PROCESSING",
                        progress = 38,
                        stageLabel = "Drafting lyrics",
                        creditsCost = creditsCost
                    )
                )

                val blueprint = aiRepository.createSongBlueprint(
                    prompt = state.prompt,
                    existingLyrics = state.lyrics,
                    genre = state.genre,
                    customGenre = state.customGenre,
                    language = state.language,
                    mood = state.mood,
                    vocalStyle = state.vocalStyle,
                    instruments = state.instruments,
                    bpm = state.bpm,
                    isInstrumental = state.mode == "INSTRUMENTAL" || state.vocalStyle == VocalStyle.INSTRUMENTAL
                )

                _draft.value = _draft.value.copy(activeJobProgress = 72, activeJobStage = "Arranging instruments & beats...")
                delay(450)

                val songTitle = state.title.trim().ifBlank { blueprint.title }
                val newSong = SongEntity(
                    title = songTitle,
                    prompt = state.prompt.ifBlank { "Created in ${state.genre.displayName} style" },
                    lyrics = blueprint.lyrics,
                    genreName = state.genre.name,
                    customGenre = state.customGenre,
                    language = state.language,
                    mood = state.mood.label,
                    vocalStyle = state.vocalStyle.name,
                    vocalTone = state.vocalTone,
                    vocalPitch = state.vocalPitch,
                    vocalVibrato = state.vocalVibrato,
                    bpm = blueprint.bpm,
                    musicalKey = blueprint.musicalKey,
                    durationSec = blueprint.durationSec,
                    instrumentsCsv = blueprint.instruments.joinToString(",") { it.name },
                    isInstrumental = state.mode == "INSTRUMENTAL" || state.vocalStyle == VocalStyle.INSTRUMENTAL,
                    isPlaceholderAi = blueprint.isPlaceholder,
                    isDemoTrack = false,
                    singingStyle = state.singingStyle.name,
                    isTrending = false,
                    playCount = 1,
                    trimEndSec = blueprint.durationSec.toFloat()
                )
                val songId = dao.insertSong(newSong)
                val savedSong = newSong.copy(id = songId)

                _draft.value = _draft.value.copy(activeJobProgress = 95, activeJobStage = "Applying auto-mastering...")
                delay(300)

                dao.updateJob(
                    GenerationJobEntity(
                        id = jobId,
                        prompt = savedSong.prompt,
                        genreName = savedSong.genreName,
                        language = savedSong.language,
                        status = "COMPLETED",
                        progress = 100,
                        stageLabel = "Complete (Sample draft + Synth audio)",
                        creditsCost = creditsCost,
                        songId = songId
                    )
                )

                _draft.value = _draft.value.copy(
                    isGeneratingSong = false,
                    activeJobProgress = 100,
                    activeJobStage = "Ready to play!",
                    lastNotice = blueprint.notice
                )
                audioEngine.loadAndPlay(savedSong)
                showMessage("\"${savedSong.title}\" created & playing!")
            } catch (e: Exception) {
                dao.updateJob(
                    GenerationJobEntity(
                        id = jobId,
                        prompt = state.prompt,
                        genreName = state.genre.name,
                        language = state.language,
                        status = "FAILED",
                        progress = 0,
                        stageLabel = "Failed",
                        creditsCost = creditsCost,
                        errorMessage = e.localizedMessage ?: "Unknown error"
                    )
                )
                _draft.value = _draft.value.copy(
                    isGeneratingSong = false,
                    lastError = e.localizedMessage ?: "Generation failed."
                )
            }
        }
    }

    // Playback & DJ Controls
    fun playSong(song: SongEntity) {
        audioEngine.loadAndPlay(song)
    }

    fun togglePlayPause() {
        audioEngine.togglePlayPause()
    }

    fun seekTo(sec: Float) {
        audioEngine.seekTo(sec)
    }

    fun startOrToggleDj() {
        val currentDj = djState.value
        if (currentDj.isDjModeActive && playbackState.value.isPlaying) {
            audioEngine.pause()
        } else {
            audioEngine.startDjSession(currentDj)
        }
    }

    fun updateDj(transform: (DjMixerState) -> DjMixerState) {
        audioEngine.updateDjState(transform)
    }

    fun triggerFxPad(pad: DjFxPad) {
        audioEngine.triggerFxPad(pad)
    }

    fun saveDjMixAsSong(name: String) {
        val dj = djState.value
        viewModelScope.launch {
            val song = SongEntity(
                title = name.ifBlank { "DJ Mix ${dj.bpm} BPM" },
                prompt = "Saved from DJ Music Studio (${dj.deckAGenre.displayName} x ${dj.deckBGenre.displayName})",
                lyrics = "[DJ Studio Session]\nDeck A: ${dj.deckAGenre.displayName}\nDeck B: ${dj.deckBGenre.displayName}\nBPM: ${dj.bpm} | Heavy Bass: ${if (dj.heavyBassBoost) "ON" else "OFF"}",
                genreName = MusicGenre.DJ_REMIX.name,
                language = "Instrumental",
                mood = SongMood.PARTY.label,
                vocalStyle = VocalStyle.INSTRUMENTAL.name,
                bpm = dj.bpm,
                musicalKey = dj.deckAGenre.defaultKey,
                durationSec = 40,
                instrumentsCsv = "DRUMS,BASS,SYNTH,DJ_BEATS",
                isInstrumental = true,
                eqLowDb = if (dj.heavyBassBoost) 6.5f else 2f,
                compression = 0.65f,
                trimEndSec = 40f
            )
            dao.insertSong(song)
            showMessage("DJ mix saved to My Songs!")
        }
    }

    // Audio Editor & Mastering
    fun updateEditorParams(transform: (MasteringParams) -> MasteringParams) {
        val next = transform(_editorParams.value)
        _editorParams.value = next
        audioEngine.updateMastering(next)
    }

    fun applyMasteringPreset(preset: MasteringPreset) {
        updateEditorParams {
            it.copy(
                eqLowDb = preset.eqLowDb,
                eqMidDb = preset.eqMidDb,
                eqHighDb = preset.eqHighDb,
                compression = preset.compression,
                reverb = preset.reverb,
                stereoWidth = preset.stereoWidth,
                limiterEnabled = preset.limiterEnabled,
                loudnessNorm = preset.loudnessNorm,
                noiseReduction = preset.noiseReduction
            )
        }
        showMessage("Preset applied: ${preset.label}")
    }

    fun extendEditorTrack(addSeconds: Int = 12) {
        val s = _editorSong.value ?: return
        val newDur = (s.durationSec + addSeconds).coerceAtMost(90)
        val updated = s.copy(durationSec = newDur, trimEndSec = newDur.toFloat())
        _editorSong.value = updated
        _editorParams.value = _editorParams.value.copy(trimEndSec = newDur.toFloat())
        viewModelScope.launch {
            dao.updateSong(updated)
            showMessage("Extended track length to ${newDur}s")
        }
    }

    fun saveEditorProject(projectName: String, notes: String) {
        val song = _editorSong.value ?: return
        val p = _editorParams.value
        val updated = song.copy(
            trimStartSec = p.trimStartSec,
            trimEndSec = p.trimEndSec,
            masterVolume = p.masterVolume,
            vocalBalance = p.vocalBalance,
            fadeInSec = p.fadeInSec,
            fadeOutSec = p.fadeOutSec,
            eqLowDb = p.eqLowDb,
            eqMidDb = p.eqMidDb,
            eqHighDb = p.eqHighDb,
            compression = p.compression,
            reverb = p.reverb,
            stereoWidth = p.stereoWidth,
            limiterEnabled = p.limiterEnabled,
            loudnessNorm = p.loudnessNorm,
            noiseReduction = p.noiseReduction
        )
        viewModelScope.launch {
            dao.updateSong(updated)
            _editorSong.value = updated
            dao.insertProject(
                MusicProjectEntity(
                    songId = song.id,
                    projectName = projectName.ifBlank { "${song.title} Master" },
                    notes = notes.ifBlank { "EQ ${p.eqLowDb}/${p.eqMidDb}/${p.eqHighDb} dB • Reverb ${(p.reverb * 100).toInt()}%" },
                    presetName = "Custom Master"
                )
            )
            showMessage("Mastering & editing project saved!")
        }
    }

    fun exportSongToWav(song: SongEntity, params: MasteringParams = MasteringParams.fromSong(song)) {
        if (_isExporting.value) return
        viewModelScope.launch {
            _isExporting.value = true
            try {
                val res = WavExporter.exportSongToWav(getApplication(), song, params)
                dao.insertDownload(
                    DownloadHistoryEntity(
                        songId = song.id,
                        songTitle = song.title,
                        format = "WAV (PCM 16-bit)",
                        filePath = res.file.absolutePath,
                        fileSizeBytes = res.fileSizeBytes,
                        sampleRate = 44100
                    )
                )
                showMessage("Exported WAV (${res.fileSizeBytes / 1024} KB) — saved to Download History!")
            } catch (e: Exception) {
                showMessage("Export failed: ${e.localizedMessage ?: "error"}")
            } finally {
                _isExporting.value = false
            }
        }
    }

    fun shareSongText(song: SongEntity) {
        val ctx = getApplication<Application>()
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, song.title)
            putExtra(
                Intent.EXTRA_TEXT,
                "🎵 ${song.title} (${song.genre().displayName} • ${song.bpm} BPM)\n\n${song.lyrics}\n\nMade with दर्द भरे गाने – AI Song Maker!"
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(shareIntent, "Share Song").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(chooser)
    }

    fun shareExportedFile(download: DownloadHistoryEntity) {
        val f = File(download.filePath)
        if (!f.exists()) {
            showMessage("Exported file is no longer on device.")
            return
        }
        val ctx = getApplication<Application>()
        runCatching {
            val uri = androidx.core.content.FileProvider.getUriForFile(
                ctx,
                "${ctx.packageName}.fileprovider",
                f
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "audio/wav"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, download.songTitle)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(Intent.createChooser(intent, "Share Audio WAV").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }.onFailure {
            showMessage("Unable to share WAV: ${it.localizedMessage}")
        }
    }

    // Library CRUD
    fun deleteSong(song: SongEntity) {
        viewModelScope.launch {
            if (playbackState.value.activeSong?.id == song.id) {
                audioEngine.stop()
            }
            dao.deleteSongById(song.id)
            showMessage("Deleted \"${song.title}\"")
        }
    }

    fun deleteProject(projectId: Long) {
        viewModelScope.launch { dao.deleteProjectById(projectId) }
    }

    fun deleteDownload(download: DownloadHistoryEntity) {
        viewModelScope.launch {
            runCatching { File(download.filePath).delete() }
            dao.deleteDownloadById(download.id)
        }
    }

    fun createPlaylist(name: String, desc: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            dao.insertPlaylist(PlaylistEntity(name = name.trim(), description = desc.trim()))
            showMessage("Playlist \"$name\" created!")
        }
    }

    fun deletePlaylist(id: Long) {
        viewModelScope.launch { dao.deletePlaylistById(id) }
    }

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            dao.addSongToPlaylist(PlaylistSongCrossRef(playlistId, songId))
            showMessage("Added to playlist")
        }
    }

    // Profile, Credits & Admin
    fun updateProfile(name: String, handle: String, language: String, quality: String) {
        viewModelScope.launch {
            prefs.updateProfile(name, handle, language, quality)
            showMessage("Profile saved!")
        }
    }

    fun updateToggles(autoMaster: Boolean, neonGlow: Boolean) {
        viewModelScope.launch { prefs.setToggles(autoMaster, neonGlow) }
    }

    fun confirmDemoPlanUpgrade(plan: SubscriptionPlan) {
        viewModelScope.launch {
            prefs.applyPlan(plan)
            dao.insertPayment(
                PaymentLogEntity(
                    planId = plan.id,
                    amountLabel = plan.priceLabel,
                    creditsAdded = plan.creditsIncluded,
                    status = "DEMO_CONFIRMED"
                )
            )
            showMessage("${plan.title} activated (Local Demo — no real charge). +${plan.creditsIncluded} credits added!")
        }
    }

    fun adminAdjustCredits(newAmount: Int) {
        viewModelScope.launch {
            prefs.setCredits(newAmount)
            showMessage("Updated local credits to $newAmount")
        }
    }

    fun adminSetModerationFlag(songId: Long, flag: String) {
        viewModelScope.launch {
            dao.updateModerationFlag(songId, flag)
            showMessage("Moderation updated: $flag")
        }
    }

    override fun onCleared() {
        audioEngine.release()
        super.onCleared()
    }
}
