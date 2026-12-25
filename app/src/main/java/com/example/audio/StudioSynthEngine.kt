package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.DjFxPad
import com.example.data.InstrumentType
import com.example.data.MasteringParams
import com.example.data.MusicGenre
import com.example.data.SongEntity
import com.example.data.VocalStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

const val STUDIO_SAMPLE_RATE = 44100

data class DjMixerState(
    val isDjModeActive: Boolean = false,
    val bpm: Int = 128,
    val crossfader: Float = 0.5f, // 0 = Deck A (Synth/Melody), 1 = Deck B (Heavy Club Beat)
    val heavyBassBoost: Boolean = false,
    val beatDropActive: Boolean = false,
    val filterCutoff: Float = 1.0f, // 0.15 = dark muffled, 1.0 = bright open
    val faderKick: Float = 0.9f,
    val faderBass: Float = 0.85f,
    val faderMelody: Float = 0.78f,
    val faderHats: Float = 0.7f,
    val deckAGenre: MusicGenre = MusicGenre.DJ_REMIX,
    val deckBGenre: MusicGenre = MusicGenre.EDM
)

data class PlaybackState(
    val activeSong: SongEntity? = null,
    val isPlaying: Boolean = false,
    val positionSec: Float = 0f,
    val durationSec: Float = 36f,
    val isLooping: Boolean = true,
    val activeSectionLabel: String = "Intro"
)

class StudioSynthEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var renderJob: Job? = null

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _waveformBars = MutableStateFlow(FloatArray(36) { 0.08f })
    val waveformBars: StateFlow<FloatArray> = _waveformBars.asStateFlow()

    private val _djState = MutableStateFlow(DjMixerState())
    val djState: StateFlow<DjMixerState> = _djState.asStateFlow()

    @Volatile
    private var liveMastering: MasteringParams = MasteringParams()

    @Volatile
    private var seekTargetSec: Float = -1f

    @Volatile
    private var activeFx: ActiveFxEvent? = null

    private class ActiveFxEvent(
        val pad: DjFxPad,
        val startSample: Long,
        val lengthSamples: Long
    )

    fun loadAndPlay(song: SongEntity, mastering: MasteringParams = MasteringParams.fromSong(song)) {
        liveMastering = mastering
        _djState.value = _djState.value.copy(isDjModeActive = false, bpm = song.bpm)
        val dur = song.durationSec.toFloat().coerceAtLeast(8f)
        _playbackState.value = PlaybackState(
            activeSong = song,
            isPlaying = true,
            positionSec = mastering.trimStartSec.coerceIn(0f, dur - 1f),
            durationSec = dur,
            isLooping = true,
            activeSectionLabel = sectionLabelFor(0f, dur)
        )
        startRenderLoop(song, djMode = false)
    }

    fun startDjSession(state: DjMixerState = _djState.value) {
        _djState.value = state.copy(isDjModeActive = true)
        val synthSong = SongEntity(
            id = -999L,
            title = "Live DJ Mix — ${state.deckAGenre.displayName}",
            prompt = "Live DJ Deck Session",
            lyrics = "[Live DJ Deck]\nCrossfade between Deck A & Deck B\nTrigger FX Pads & Beat Drops!",
            genreName = state.deckAGenre.name,
            language = "Instrumental",
            mood = "Party",
            vocalStyle = VocalStyle.INSTRUMENTAL.name,
            bpm = state.bpm,
            musicalKey = state.deckAGenre.defaultKey,
            durationSec = 60,
            instrumentsCsv = "DRUMS,BASS,SYNTH,DJ_BEATS",
            isInstrumental = true
        )
        liveMastering = MasteringParams(
            trimStartSec = 0f,
            trimEndSec = 60f,
            masterVolume = 0.88f,
            vocalBalance = 0.65f,
            fadeInSec = 0.2f,
            fadeOutSec = 0.2f,
            eqLowDb = if (state.heavyBassBoost) 6f else 2f,
            eqHighDb = 2f,
            compression = 0.6f,
            reverb = 0.25f,
            stereoWidth = 1.25f,
            limiterEnabled = true,
            loudnessNorm = true
        )
        _playbackState.value = PlaybackState(
            activeSong = synthSong,
            isPlaying = true,
            positionSec = 0f,
            durationSec = 60f,
            isLooping = true,
            activeSectionLabel = "LIVE DECK"
        )
        startRenderLoop(synthSong, djMode = true)
    }

    fun togglePlayPause() {
        val current = _playbackState.value
        val song = current.activeSong ?: return
        if (current.isPlaying) {
            pause()
        } else {
            _playbackState.value = current.copy(isPlaying = true)
            startRenderLoop(song, djMode = _djState.value.isDjModeActive, resumeSec = current.positionSec)
        }
    }

    fun pause() {
        renderJob?.cancel()
        renderJob = null
        _playbackState.value = _playbackState.value.copy(isPlaying = false)
        _waveformBars.value = FloatArray(36) { 0.06f }
    }

    fun stop() {
        renderJob?.cancel()
        renderJob = null
        _playbackState.value = _playbackState.value.copy(isPlaying = false, positionSec = 0f)
        _waveformBars.value = FloatArray(36) { 0.05f }
    }

    fun seekTo(sec: Float) {
        val current = _playbackState.value
        val clamped = sec.coerceIn(0f, current.durationSec)
        seekTargetSec = clamped
        _playbackState.value = current.copy(
            positionSec = clamped,
            activeSectionLabel = sectionLabelFor(clamped, current.durationSec)
        )
    }

    fun updateMastering(params: MasteringParams) {
        liveMastering = params
    }

    fun setMasterVolume(volume: Float) {
        liveMastering = liveMastering.copy(masterVolume = volume.coerceIn(0f, 1f))
    }

    fun getMasterVolume(): Float = liveMastering.masterVolume

    fun updateDjState(transform: (DjMixerState) -> DjMixerState) {
        val next = transform(_djState.value)
        _djState.value = next
        if (next.isDjModeActive) {
            liveMastering = liveMastering.copy(
                eqLowDb = if (next.heavyBassBoost) 7.5f else 2.0f
            )
        }
    }

    fun triggerFxPad(pad: DjFxPad) {
        val len = when (pad) {
            DjFxPad.BASS_DROP -> (STUDIO_SAMPLE_RATE * 1.1).toLong()
            DjFxPad.AIR_HORN -> (STUDIO_SAMPLE_RATE * 0.9).toLong()
            DjFxPad.RISER -> (STUDIO_SAMPLE_RATE * 1.4).toLong()
            DjFxPad.SCRATCH -> (STUDIO_SAMPLE_RATE * 0.45).toLong()
            DjFxPad.SUB_BOOM -> (STUDIO_SAMPLE_RATE * 0.85).toLong()
            DjFxPad.CHOP -> (STUDIO_SAMPLE_RATE * 0.5).toLong()
            DjFxPad.LASER -> (STUDIO_SAMPLE_RATE * 0.4).toLong()
            DjFxPad.REVERB_CLAP -> (STUDIO_SAMPLE_RATE * 0.7).toLong()
        }
        activeFx = ActiveFxEvent(pad, startSample = -1L, lengthSamples = len)
        // If playback isn't running, briefly fire a standalone one-shot preview buffer
        if (!_playbackState.value.isPlaying) {
            playOneShotFx(pad, len.toInt())
        }
    }

    private fun playOneShotFx(pad: DjFxPad, samples: Int) {
        scope.launch {
            val bufferSize = AudioTrack.getMinBufferSize(
                STUDIO_SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(STUDIO_SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                track.play()
                val chunk = ShortArray(2048)
                var pos = 0
                val bars = FloatArray(36)
                while (pos < samples && isActive) {
                    val frames = minOf(chunk.size / 2, samples - pos)
                    var peak = 0f
                    for (i in 0 until frames) {
                        val s = synthesizeFxSample(pad, (pos + i).toLong(), samples.toLong()) * 0.75f
                        val clamped = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
                        chunk[i * 2] = clamped
                        chunk[i * 2 + 1] = clamped
                        val a = abs(s)
                        if (a > peak) peak = a
                    }
                    track.write(chunk, 0, frames * 2)
                    for (b in bars.indices) {
                        bars[b] = (peak * (0.4f + 0.6f * abs(sin((b * 0.45f) + pos * 0.002f)))).coerceIn(0.05f, 1f)
                    }
                    _waveformBars.value = bars.copyOf()
                    pos += frames
                }
                delay(120)
                _waveformBars.value = FloatArray(36) { 0.06f }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    private fun startRenderLoop(song: SongEntity, djMode: Boolean, resumeSec: Float? = null) {
        renderJob?.cancel()
        renderJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                STUDIO_SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(8192)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(STUDIO_SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            val renderer = SongDspRenderer(song)
            val framesPerChunk = 1024
            val pcm = ShortArray(framesPerChunk * 2)
            val durSec = song.durationSec.toFloat().coerceAtLeast(8f)
            var currentSample = ((resumeSec ?: liveMastering.trimStartSec.coerceIn(0f, durSec - 1f)) * STUDIO_SAMPLE_RATE).toLong()
            var globalSample = 0L
            var uiTick = 0

            try {
                track.play()
                while (isActive) {
                    val requestedSeek = seekTargetSec
                    if (requestedSeek >= 0f) {
                        currentSample = (requestedSeek * STUDIO_SAMPLE_RATE).toLong()
                        seekTargetSec = -1f
                    }

                    val m = liveMastering
                    val dj = _djState.value
                    val trimStart = (m.trimStartSec.coerceIn(0f, durSec - 2f) * STUDIO_SAMPLE_RATE).toLong()
                    val trimEnd = (m.trimEndSec.coerceIn(m.trimStartSec + 2f, durSec) * STUDIO_SAMPLE_RATE).toLong()

                    val bars = FloatArray(36)
                    for (i in 0 until framesPerChunk) {
                        if (currentSample >= trimEnd) {
                            currentSample = trimStart
                        }

                        var fxSample = 0f
                        val fx = activeFx
                        if (fx != null) {
                            val eventStart = if (fx.startSample < 0L) {
                                ActiveFxEvent(fx.pad, globalSample, fx.lengthSamples).also { activeFx = it }.startSample
                            } else {
                                fx.startSample
                            }
                            val fxAge = globalSample - eventStart
                            if (fxAge in 0 until fx.lengthSamples) {
                                fxSample = synthesizeFxSample(fx.pad, fxAge, fx.lengthSamples)
                            } else if (fxAge >= fx.lengthSamples) {
                                activeFx = null
                            }
                        }

                        val (left, right) = renderer.renderFrame(
                            sampleIndex = currentSample,
                            durationSec = durSec,
                            mastering = m,
                            djState = if (djMode) dj else null,
                            fxInjection = fxSample
                        )

                        pcm[i * 2] = (left.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
                        pcm[i * 2 + 1] = (right.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()

                        val barIdx = (i * 36) / framesPerChunk
                        val amp = (abs(left) + abs(right)) * 0.5f
                        if (amp > bars[barIdx]) bars[barIdx] = amp.coerceIn(0.06f, 1f)

                        currentSample++
                        globalSample++
                    }

                    track.write(pcm, 0, pcm.size)

                    uiTick++
                    if (uiTick % 2 == 0) {
                        val posSec = currentSample.toFloat() / STUDIO_SAMPLE_RATE
                        _playbackState.value = _playbackState.value.copy(
                            positionSec = posSec,
                            activeSectionLabel = if (djMode) "LIVE MIX ${dj.bpm} BPM" else sectionLabelFor(posSec, durSec)
                        )
                        _waveformBars.value = bars
                    }
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    private fun sectionLabelFor(sec: Float, total: Float): String {
        val ratio = (sec / total.coerceAtLeast(1f)).coerceIn(0f, 1f)
        return when {
            ratio < 0.16f -> "Intro"
            ratio < 0.40f -> "Verse"
            ratio < 0.65f -> "Chorus / Drop"
            ratio < 0.82f -> "Bridge"
            else -> "Outro"
        }
    }

    fun release() {
        stop()
    }
}

internal fun synthesizeFxSample(pad: DjFxPad, age: Long, total: Long): Float {
    val t = age.toDouble() / STUDIO_SAMPLE_RATE
    val prog = (age.toDouble() / total.coerceAtLeast(1L)).coerceIn(0.0, 1.0)
    val env = (1.0 - prog)
    return when (pad) {
        DjFxPad.BASS_DROP -> {
            val freq = 140.0 * (0.24).pow(prog.pow(0.6))
            (sin(2.0 * PI * freq * t) * exp(-prog * 2.2) * 1.15).let { tanh(it).toFloat() }
        }
        DjFxPad.AIR_HORN -> {
            val base = 392.0
            val s1 = sin(2.0 * PI * base * t) + 0.5 * sin(4.0 * PI * base * t)
            val s2 = sin(2.0 * PI * (base * 1.25) * t) + 0.5 * sin(4.0 * PI * (base * 1.25) * t)
            val gate = if ((t * 7.5).toInt() % 2 == 0 || prog > 0.4) 1.0 else 0.15
            ((s1 + s2) * 0.28 * env * gate).toFloat()
        }
        DjFxPad.RISER -> {
            val freq = 180.0 + 1800.0 * prog.pow(1.8)
            val noise = (Random.nextFloat() * 2f - 1f) * 0.25f
            ((sin(2.0 * PI * freq * t) * 0.45 + noise) * prog.pow(0.8)).toFloat()
        }
        DjFxPad.SCRATCH -> {
            val mod = sin(t * 2.0 * PI * 9.5) * 420.0 + 520.0
            (sin(2.0 * PI * mod * t) * env * 0.55).toFloat()
        }
        DjFxPad.SUB_BOOM -> {
            val freq = 95.0 * exp(-prog * 1.6)
            (tanh(sin(2.0 * PI * freq * t) * 1.8) * exp(-prog * 3.0) * 0.9).toFloat()
        }
        DjFxPad.CHOP -> {
            val step = (t * 12).toInt() % 4
            val f = listOf(440.0, 523.25, 659.25, 587.33)[step]
            (sin(2.0 * PI * f * t) * env * 0.42).toFloat()
        }
        DjFxPad.LASER -> {
            val freq = 2200.0 * exp(-prog * 4.5)
            (sin(2.0 * PI * freq * t) * env * 0.5).toFloat()
        }
        DjFxPad.REVERB_CLAP -> {
            val burst = if (t < 0.03) 1.0 else exp(-prog * 5.0)
            val noise = (Random.nextFloat() * 2f - 1f)
            (noise * burst * 0.55).toFloat()
        }
    }
}

/**
 * Pure Kotlin stereo DSP synthesizer used by both real-time AudioTrack playback and offline WAV export.
 */
class SongDspRenderer(private val song: SongEntity) {
    private val genre = song.genre()
    private val instruments = song.instruments()
    private val vocalStyle = song.vocal()
    private val scale = buildScaleForKey(song.musicalKey, genre)

    // Simple delay/reverb line (~110ms @ 44.1kHz)
    private val delayBufL = FloatArray(4850)
    private val delayBufR = FloatArray(5290)
    private var delayIdxL = 0
    private var delayIdxR = 0

    // 3-band EQ filter states
    private var lowStateL = 0f
    private var lowStateR = 0f
    private var midStateL = 0f
    private var midStateR = 0f
    private var filterStateL = 0f
    private var filterStateR = 0f

    // Simple deterministic pseudo-noise for crisp drums
    private var rngSeed = 0x12345678L

    private fun nextNoise(): Float {
        rngSeed = (rngSeed * 1664525L + 1013904223L) and 0xFFFFFFFFL
        return ((rngSeed.toFloat() / 0xFFFFFFFFL.toFloat()) * 2f - 1f)
    }

    fun renderFrame(
        sampleIndex: Long,
        durationSec: Float,
        mastering: MasteringParams,
        djState: DjMixerState? = null,
        fxInjection: Float = 0f
    ): Pair<Float, Float> {
        val t = sampleIndex.toDouble() / STUDIO_SAMPLE_RATE
        val effectiveBpm = (djState?.bpm ?: song.bpm).coerceIn(60, 180)
        val beatDur = 60.0 / effectiveBpm
        val beatPos = t / beatDur
        val stepInBar = ((beatPos * 4.0) % 16.0).toInt()
        val stepFrac = (beatPos * 4.0) - (beatPos * 4.0).toInt()
        val barIndex = (beatPos / 4.0).toInt()
        val stepT = stepFrac * (beatDur / 4.0)

        val isDevotional = genre in listOf(
            MusicGenre.BHAKTI, MusicGenre.SHIVA_BHAJAN, MusicGenre.KRISHNA_BHAJAN, MusicGenre.HANUMAN_BHAJAN, MusicGenre.CLASSICAL
        )
        val isTrapOrDrill = genre in listOf(MusicGenre.TRAP, MusicGenre.DRILL)
        val isEdmOrDj = genre in listOf(MusicGenre.DJ_REMIX, MusicGenre.EDM, MusicGenre.BHOJPURI)
        val isLofi = genre in listOf(MusicGenre.LO_FI, MusicGenre.SAD, MusicGenre.EMOTIONAL)

        val dropMuted = djState?.beatDropActive == true
        val crossA = if (djState != null) (1f - djState.crossfader * 0.65f).coerceIn(0.2f, 1f) else 1f
        val crossB = if (djState != null) (0.35f + djState.crossfader * 0.65f).coerceIn(0.2f, 1f) else 1f

        val hasDrums = InstrumentType.DRUMS in instruments || InstrumentType.DJ_BEATS in instruments || djState != null
        val hasBass = InstrumentType.BASS in instruments || djState != null
        val hasMelody = !song.isInstrumental || InstrumentType.FLUTE in instruments || InstrumentType.SYNTH in instruments || InstrumentType.PIANO in instruments || InstrumentType.GUITAR in instruments

        // 1. Kick drum
        var kick = 0f
        val isKickStep = when {
            isEdmOrDj -> stepInBar % 4 == 0
            isTrapOrDrill -> stepInBar in listOf(0, 6, 10)
            isDevotional -> stepInBar in listOf(0, 6, 8, 14)
            isLofi -> stepInBar in listOf(0, 7, 10)
            else -> stepInBar in listOf(0, 8, 10)
        }
        if (hasDrums && isKickStep && !dropMuted) {
            val kFreq = 135.0 * exp(-stepT * 28.0) + 46.0
            kick = (sin(2.0 * PI * kFreq * stepT) * exp(-stepT * 11.5)).toFloat() * 0.65f * crossB
            if (djState != null) kick *= djState.faderKick
        }

        // 2. Snare / Clap / Dholak snap
        var snare = 0f
        val isSnareStep = when {
            isTrapOrDrill -> stepInBar == 8
            isDevotional -> stepInBar in listOf(4, 12)
            else -> stepInBar in listOf(4, 12)
        }
        if (hasDrums && isSnareStep && !dropMuted) {
            val noise = nextNoise()
            val body = sin(2.0 * PI * (if (isDevotional) 210.0 else 185.0) * stepT).toFloat()
            snare = (noise * 0.32f + body * 0.25f) * exp(-stepT * 19.0).toFloat() * crossB
        }

        // 3. Hi-Hats / Ghungroo
        var hat = 0f
        val isHatStep = when {
            isTrapOrDrill -> true
            isEdmOrDj -> stepInBar % 2 == 0 || stepInBar in listOf(7, 15)
            else -> stepInBar % 2 == 0
        }
        if (hasDrums && isHatStep) {
            val rollBoost = if (isTrapOrDrill && stepInBar in listOf(13, 14, 15)) 0.22f else 0.12f
            hat = nextNoise() * rollBoost * exp(-stepT * 48.0).toFloat() * crossB
            if (djState != null) hat *= djState.faderHats
        }

        // 4. Chord progression & bassline
        val progression = if (isDevotional) listOf(0, 3, 4, 0) else listOf(0, 5, 3, 4)
        val chordRootIdx = progression[barIndex % progression.size]
        val rootFreq = scale[chordRootIdx % scale.size] * 0.5 // Bass octave

        var bass = 0f
        if (hasBass && !dropMuted) {
            val bassEnv = if (isEdmOrDj) (0.4 + 0.6 * (1.0 - (stepInBar % 4) * 0.22)) else 0.85
            val sub = sin(2.0 * PI * rootFreq * t) + 0.3 * sin(2.0 * PI * rootFreq * 2.0 * t)
            bass = (sub * 0.28 * bassEnv).toFloat() * (if (djState?.heavyBassBoost == true) 1.35f else 1f)
            if (djState != null) bass *= djState.faderBass
        }

        // 5. Warm harmonic pad chords
        val thirdFreq = scale[(chordRootIdx + 2) % scale.size]
        val fifthFreq = scale[(chordRootIdx + 4) % scale.size]
        val padRaw = (
            sin(2.0 * PI * rootFreq * 2.0 * t) +
                0.7 * sin(2.0 * PI * thirdFreq * t) +
                0.7 * sin(2.0 * PI * fifthFreq * t)
            ) * 0.085
        val padL = (padRaw + 0.015 * sin(2.0 * PI * (thirdFreq * 1.004) * t)).toFloat() * crossA
        val padR = (padRaw + 0.015 * sin(2.0 * PI * (fifthFreq * 0.996) * t)).toFloat() * crossA

        // 6. Melodic Lead / Vocal Synth Voice
        var lead = 0f
        if (hasMelody) {
            val melodyPattern = when {
                isDevotional -> listOf(0, 2, 3, 4, 3, 2, 1, 0)
                isTrapOrDrill -> listOf(0, 0, 2, 0, 4, 3, 2, 1)
                isEdmOrDj -> listOf(0, 4, 2, 4, 5, 4, 2, 0)
                else -> listOf(0, 2, 4, 3, 2, 1, 2, 0)
            }
            val noteIndex = (beatPos * (if (isDevotional) 1.0 else 2.0)).toInt()
            val scaleStep = (chordRootIdx + melodyPattern[noteIndex % melodyPattern.size]) % scale.size
            val pitchOffset = 0.85 + song.vocalPitch * 0.35 // Subtle pitch shaping
            var freq = scale[scaleStep] * pitchOffset * (if (vocalStyle == VocalStyle.MALE) 0.5 else 1.0)
            val vib = 1.0 + sin(2.0 * PI * 5.2 * t) * 0.008 * song.vocalVibrato
            freq *= vib
            val noteFrac = ((beatPos * (if (isDevotional) 1.0 else 2.0)) % 1.0)
            val noteEnv = (if (noteFrac < 0.08) noteFrac / 0.08 else exp(-(noteFrac - 0.08) * (if (InstrumentType.GUITAR in instruments) 3.2 else 1.6))).toFloat()

            val coreWave = when {
                InstrumentType.FLUTE in instruments -> sin(2.0 * PI * freq * t) * 0.85 + sin(4.0 * PI * freq * t) * 0.15
                InstrumentType.SYNTH in instruments -> sin(2.0 * PI * freq * t) * 0.6 + sin(4.0 * PI * freq * t) * 0.3 + sin(6.0 * PI * freq * t) * 0.15
                InstrumentType.PIANO in instruments -> sin(2.0 * PI * freq * t) * 0.72 + sin(4.0 * PI * freq * t) * 0.22 + sin(8.0 * PI * freq * t) * 0.08
                else -> sin(2.0 * PI * freq * t) * 0.75 + sin(4.0 * PI * freq * t) * 0.25
            }
            val duetLayer = if (vocalStyle == VocalStyle.DUET) {
                sin(2.0 * PI * (freq * 1.5) * t) * 0.35
            } else 0.0
            val toneScale = 0.6f + song.vocalTone * 0.6f
            lead = ((coreWave + duetLayer) * noteEnv * 0.24f * toneScale).toFloat() * crossA
            if (djState != null) lead *= djState.faderMelody
        }

        // Vocal/Instrumental balance mix
        val instGain = (1.25f - mastering.vocalBalance * 0.55f).coerceIn(0.35f, 1.15f)
        val vocGain = (0.4f + mastering.vocalBalance * 0.9f).coerceIn(0.2f, 1.3f)

        var dryL = (kick + snare + hat + bass + padL) * instGain + lead * vocGain + fxInjection
        var dryR = (kick + snare + hat + bass + padR) * instGain + lead * vocGain + fxInjection

        // DJ lowpass sweep filter
        if (djState != null && djState.filterCutoff < 0.98f) {
            val alpha = djState.filterCutoff.coerceIn(0.08f, 1f)
            filterStateL += alpha * (dryL - filterStateL)
            filterStateR += alpha * (dryR - filterStateR)
            dryL = filterStateL
            dryR = filterStateR
        }

        // 3-Band EQ (simple shelving approximation)
        lowStateL += 0.032f * (dryL - lowStateL)
        lowStateR += 0.032f * (dryR - lowStateR)
        midStateL += 0.22f * (dryL - midStateL)
        midStateR += 0.22f * (dryR - midStateR)

        val lowGain = 10f.pow(mastering.eqLowDb / 20f)
        val midGain = 10f.pow(mastering.eqMidDb / 20f)
        val highGain = 10f.pow(mastering.eqHighDb / 20f)

        var outL = lowStateL * lowGain + (midStateL - lowStateL) * midGain + (dryL - midStateL) * highGain
        var outR = lowStateR * lowGain + (midStateR - lowStateR) * midGain + (dryR - midStateR) * highGain

        // Stereo Reverb / Delay feedback
        val revMix = mastering.reverb.coerceIn(0f, 0.85f) * 0.45f
        val dL = delayBufL[delayIdxL]
        val dR = delayBufR[delayIdxR]
        delayBufL[delayIdxL] = outL + dR * 0.38f
        delayBufR[delayIdxR] = outR + dL * 0.36f
        delayIdxL = (delayIdxL + 1) % delayBufL.size
        delayIdxR = (delayIdxR + 1) % delayBufR.size
        outL += dL * revMix
        outR += dR * revMix

        // Noise reduction gate
        if (mastering.noiseReduction) {
            if (abs(outL) < 0.008f) outL *= 0.25f
            if (abs(outR) < 0.008f) outR *= 0.25f
        }

        // Stereo Width (Mid/Side)
        val mid = (outL + outR) * 0.5f
        val side = (outL - outR) * 0.5f * mastering.stereoWidth.coerceIn(0.4f, 1.8f)
        outL = mid + side
        outR = mid - side

        // Compression & Loudness Norm
        val compDrive = 1f + mastering.compression * 1.4f
        if (mastering.loudnessNorm) {
            outL *= 1.18f
            outR *= 1.18f
        }
        outL = tanh((outL * compDrive).toDouble()).toFloat()
        outR = tanh((outR * compDrive).toDouble()).toFloat()

        // Limiter ceiling
        val ceiling = if (mastering.limiterEnabled) 0.92f else 1.0f
        outL = outL.coerceIn(-ceiling, ceiling)
        outR = outR.coerceIn(-ceiling, ceiling)

        // Fade-In / Fade-Out envelopes
        val trimStart = mastering.trimStartSec.coerceIn(0f, durationSec - 1f)
        val trimEnd = mastering.trimEndSec.coerceIn(trimStart + 1f, durationSec)
        val relPos = t.toFloat() - trimStart
        val remPos = trimEnd - t.toFloat()
        val fadeInGain = if (mastering.fadeInSec > 0.05f) (relPos / mastering.fadeInSec).coerceIn(0f, 1f) else 1f
        val fadeOutGain = if (mastering.fadeOutSec > 0.05f) (remPos / mastering.fadeOutSec).coerceIn(0f, 1f) else 1f
        val masterGain = mastering.masterVolume.coerceIn(0f, 1f) * fadeInGain * fadeOutGain

        return (outL * masterGain) to (outR * masterGain)
    }

    private fun buildScaleForKey(key: String, genre: MusicGenre): DoubleArray {
        val baseFreq = when (key.trim().take(2).replace("m", "")) {
            "C" -> 261.63
            "C#" -> 277.18
            "D" -> 293.66
            "E" -> 329.63
            "F" -> 349.23
            "G" -> 392.00
            "A" -> 440.00
            "B" -> 493.88
            else -> 293.66
        }
        val minor = key.endsWith("m") || genre in listOf(
            MusicGenre.SAD, MusicGenre.BREAKUP, MusicGenre.TRAP, MusicGenre.DRILL, MusicGenre.RAP, MusicGenre.SHIVA_BHAJAN
        )
        val ratios = if (minor) {
            doubleArrayOf(1.0, 1.122, 1.189, 1.335, 1.498, 1.587, 1.782, 2.0)
        } else {
            doubleArrayOf(1.0, 1.122, 1.260, 1.335, 1.498, 1.682, 1.888, 2.0)
        }
        return DoubleArray(ratios.size) { baseFreq * ratios[it] }
    }
}
