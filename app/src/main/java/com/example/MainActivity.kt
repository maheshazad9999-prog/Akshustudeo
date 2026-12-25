package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ActiveSubScreen
import com.example.ui.StudioTab
import com.example.ui.StudioViewModel
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AudioEditorScreen
import com.example.ui.screens.CreateStudioScreen
import com.example.ui.screens.DjStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LyricsPlayerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.FaltuGaanaTheme
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FaltuGaanaTheme {
                FaltuGaanaApp()
            }
        }
    }
}

@Composable
fun FaltuGaanaApp(vm: StudioViewModel = viewModel()) {
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val subScreen by vm.subScreen.collectAsStateWithLifecycle()
    val songs by vm.songs.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    val playlists by vm.playlists.collectAsStateWithLifecycle()
    val playlistRefs by vm.playlistRefs.collectAsStateWithLifecycle()
    val jobs by vm.jobs.collectAsStateWithLifecycle()
    val downloads by vm.downloads.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val playback by vm.playbackState.collectAsStateWithLifecycle()
    val waveform by vm.waveformBars.collectAsStateWithLifecycle()
    val djState by vm.djState.collectAsStateWithLifecycle()
    val draft by vm.draft.collectAsStateWithLifecycle()
    val librarySubTab by vm.librarySubTab.collectAsStateWithLifecycle()
    val editorSong by vm.editorSong.collectAsStateWithLifecycle()
    val editorParams by vm.editorParams.collectAsStateWithLifecycle()
    val isExporting by vm.isExporting.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val isOnline by vm.isOnline.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val repeatMode by vm.repeatMode.collectAsStateWithLifecycle()
    val isShuffleEnabled by vm.isShuffleEnabled.collectAsStateWithLifecycle()
    val playerVolume by vm.playerVolume.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ObsidianSurfaceHigh,
                    contentColor = TextPrimary,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        bottomBar = {
            if (subScreen !is ActiveSubScreen.LyricsPlayer) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.92f), ObsidianBg)
                            )
                        )
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    if (playback.activeSong != null) {
                        MiniAudioPlayerBar(
                            playback = playback,
                            waveform = waveform,
                            onTogglePlay = vm::togglePlayPause,
                            onOpenEditor = vm::openEditor,
                            onOpenLyrics = vm::openLyricsPlayer
                        )
                    }
                    StudioBottomBar(
                        selectedTab = selectedTab,
                        onSelectTab = vm::selectTab
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            when (val currentSub = subScreen) {
                is ActiveSubScreen.Editor -> {
                    val activeSong = editorSong ?: songs.firstOrNull { it.id == currentSub.songId }
                    if (activeSong != null) {
                        AudioEditorScreen(
                            song = activeSong,
                            params = editorParams,
                            playback = playback,
                            waveform = waveform,
                            isExporting = isExporting,
                            onBack = { vm.navigateBack() },
                            onPlayAudition = {
                                if (playback.activeSong?.id == activeSong.id && playback.isPlaying) {
                                    vm.togglePlayPause()
                                } else {
                                    vm.audioEngine.loadAndPlay(activeSong, editorParams)
                                }
                            },
                            onUpdateParams = vm::updateEditorParams,
                            onApplyPreset = vm::applyMasteringPreset,
                            onExtendTrack = { vm.extendEditorTrack(12) },
                            onSaveProject = vm::saveEditorProject,
                            onExportWav = { vm.exportSongToWav(activeSong, editorParams) }
                        )
                    }
                }

                ActiveSubScreen.AdminDashboard -> {
                    AdminDashboardScreen(
                        profile = profile,
                        songs = songs,
                        jobs = jobs,
                        payments = payments,
                        onBack = { vm.navigateBack() },
                        onAdjustCredits = vm::adminAdjustCredits,
                        onSetModerationFlag = vm::adminSetModerationFlag
                    )
                }

                ActiveSubScreen.LyricsPlayer -> {
                    LyricsPlayerScreen(
                        playback = playback,
                        waveform = waveform,
                        repeatMode = repeatMode,
                        isShuffleEnabled = isShuffleEnabled,
                        volume = playerVolume,
                        onBack = { vm.navigateBack() },
                        onTogglePlay = vm::togglePlayPause,
                        onPrevious = vm::playPreviousSong,
                        onNext = vm::playNextSong,
                        onToggleRepeat = vm::toggleRepeatMode,
                        onToggleShuffle = vm::toggleShuffle,
                        onVolumeChange = vm::setPlayerVolume,
                        onSeek = vm::seekTo,
                        onOpenEditor = vm::openEditor,
                        onExportWav = { vm.exportSongToWav(it) },
                        onDownloadCover = vm::downloadAndShareCover,
                        onShare = vm::shareSongText
                    )
                }

                ActiveSubScreen.None -> {
                    when (selectedTab) {
                        StudioTab.HOME -> HomeScreen(
                            songs = songs,
                            searchQuery = searchQuery,
                            onSearchQueryChange = vm::updateSearchQuery,
                            isOnline = isOnline,
                            projectsCount = projects.size,
                            downloadsCount = downloads.size,
                            profile = profile,
                            playback = playback,
                            waveform = waveform,
                            onCreateSong = { genre -> vm.openCreateWith("SONG", genre) },
                            onOpenLyricsGen = { vm.openCreateWith("LYRICS") },
                            onOpenMusicGen = { vm.openCreateWith("INSTRUMENTAL") },
                            onOpenDjStudio = { vm.selectTab(StudioTab.DJ) },
                            onOpenLibraryTab = vm::openLibraryTab,
                            onOpenProfile = { vm.selectTab(StudioTab.PROFILE) },
                            onPlaySong = { song ->
                                if (playback.activeSong?.id == song.id) vm.togglePlayPause() else vm.playSong(song)
                            },
                            onOpenEditor = vm::openEditor,
                            onExportWav = { vm.exportSongToWav(it) }
                        )

                        StudioTab.CREATE -> CreateStudioScreen(
                            draft = draft,
                            profile = profile,
                            onUpdateDraft = vm::updateDraft,
                            onSuggestTitles = vm::suggestSongTitles,
                            onGenerateLyrics = vm::generateLyricsDraft,
                            onRewriteLyrics = vm::rewriteLyricsDraft,
                            onGenerateSong = vm::generateCompleteSong
                        )

                        StudioTab.DJ -> DjStudioScreen(
                            djState = djState,
                            playback = playback,
                            waveform = waveform,
                            onStartOrToggleDj = vm::startOrToggleDj,
                            onUpdateDj = vm::updateDj,
                            onTriggerFx = vm::triggerFxPad,
                            onSaveMix = vm::saveDjMixAsSong
                        )

                        StudioTab.LIBRARY -> LibraryScreen(
                            activeSubTab = librarySubTab,
                            onSelectSubTab = vm::setLibrarySubTab,
                            songs = songs,
                            projects = projects,
                            playlists = playlists,
                            playlistRefs = playlistRefs,
                            downloads = downloads,
                            jobs = jobs,
                            playback = playback,
                            onPlaySong = { song ->
                                if (playback.activeSong?.id == song.id) vm.togglePlayPause() else vm.playSong(song)
                            },
                            onOpenEditor = vm::openEditor,
                            onExportWav = { song -> vm.exportSongToWav(song) },
                            onShareSong = vm::shareSongText,
                            onDeleteSong = vm::deleteSong,
                            onDeleteProject = vm::deleteProject,
                            onCreatePlaylist = vm::createPlaylist,
                            onDeletePlaylist = vm::deletePlaylist,
                            onAddSongToPlaylist = vm::addSongToPlaylist,
                            onShareDownload = vm::shareExportedFile,
                            onDeleteDownload = vm::deleteDownload
                        )

                        StudioTab.PROFILE -> ProfileScreen(
                            profile = profile,
                            songsCount = songs.size,
                            downloadsCount = downloads.size,
                            onUpdateProfile = vm::updateProfile,
                            onUpdateToggles = vm::updateToggles,
                            onConfirmPlan = vm::confirmDemoPlanUpgrade,
                            onOpenAdmin = vm::openAdminDashboard
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioBottomBar(
    selectedTab: StudioTab,
    onSelectTab: (StudioTab) -> Unit
) {
    val items: List<Triple<StudioTab, ImageVector, ImageVector>> = listOf(
        Triple(StudioTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
        Triple(StudioTab.CREATE, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
        Triple(StudioTab.DJ, Icons.Rounded.Album, Icons.Outlined.Album),
        Triple(StudioTab.LIBRARY, Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic),
        Triple(StudioTab.PROFILE, Icons.Rounded.Person, Icons.Outlined.Person)
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        color = ObsidianSurface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianOutline),
        tonalElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (tab, filled, outlined) ->
                val selected = selectedTab == tab
                Surface(
                    onClick = { onSelectTab(tab) },
                    color = if (selected) NeonPurple.copy(alpha = 0.22f) else Color.Transparent,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .testTag("nav_${tab.name.lowercase()}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) filled else outlined,
                            contentDescription = tab.label,
                            tint = if (selected) CyberBlue else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) Color.White else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
