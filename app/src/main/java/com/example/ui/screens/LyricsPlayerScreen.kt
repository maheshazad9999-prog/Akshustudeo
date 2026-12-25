package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.PlaybackState
import com.example.data.SongEntity
import com.example.ui.RepeatMode
import com.example.ui.components.AnimatedWaveformVisualizer
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.formatTime
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LyricsPlayerScreen(
    playback: PlaybackState,
    waveform: FloatArray,
    repeatMode: RepeatMode,
    isShuffleEnabled: Boolean,
    volume: Float,
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSeek: (Float) -> Unit,
    onOpenEditor: (SongEntity) -> Unit,
    onExportWav: (SongEntity) -> Unit,
    onDownloadCover: (SongEntity) -> Unit,
    onShare: (SongEntity) -> Unit
) {
    BackHandler { onBack() }
    val song = playback.activeSong ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(NeonPurple.copy(alpha = 0.24f), Color(0xFF0A0614), ObsidianBg)
                )
            )
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("player_back_btn")) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close player", tint = TextPrimary, modifier = Modifier.size(28.dp))
            }
            Text("NOW PLAYING", style = MaterialTheme.typography.labelMedium, color = CyberBlue)
            IconButton(onClick = { onShare(song) }, modifier = Modifier.testTag("player_share_btn")) {
                Icon(Icons.Rounded.Share, contentDescription = "Share song", tint = TextPrimary)
            }
        }

        Box(
            modifier = Modifier
                .size(224.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(
                    2.dp,
                    Brush.linearGradient(listOf(NeonPurple, CyberBlue, ElectricMagenta)),
                    RoundedCornerShape(28.dp)
                )
        ) {
            StudioAsyncImage(
                resId = song.coverRes(),
                contentDescription = song.title,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(song.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary, textAlign = TextAlign.Center)
            Text(
                "${song.genre().displayName} • ${song.bpm} BPM • ${song.language}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        AnimatedWaveformVisualizer(
            bars = waveform,
            isPlaying = playback.isPlaying,
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
            barWidthDp = 4.dp
        )

        // Progress Scrubber
        Column(Modifier.fillMaxWidth()) {
            Slider(
                value = (playback.positionSec / playback.durationSec.coerceAtLeast(1f)).coerceIn(0f, 1f),
                onValueChange = { onSeek(it * playback.durationSec) },
                colors = SliderDefaults.colors(
                    thumbColor = CyberBlue,
                    activeTrackColor = NeonPurple,
                    inactiveTrackColor = ObsidianOutline
                ),
                modifier = Modifier.testTag("player_seek_slider")
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(playback.positionSec), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(playback.activeSectionLabel, style = MaterialTheme.typography.labelSmall, color = CyberBlue)
                Text(formatTime(playback.durationSec), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }

        // Complete Transport Controls: Shuffle, Previous, Play/Pause, Next, Repeat
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleShuffle, modifier = Modifier.testTag("player_shuffle_btn")) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (isShuffleEnabled) CyberBlue else TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(onClick = onPrevious, modifier = Modifier.testTag("player_prev_btn")) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous song", tint = TextPrimary, modifier = Modifier.size(34.dp))
            }
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(NeonPurple, CyberBlue)))
                    .testTag("player_play_pause_btn")
            ) {
                Icon(
                    imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playback.isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
            IconButton(onClick = onNext, modifier = Modifier.testTag("player_next_btn")) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next song", tint = TextPrimary, modifier = Modifier.size(34.dp))
            }
            IconButton(onClick = onToggleRepeat, modifier = Modifier.testTag("player_repeat_btn")) {
                Icon(
                    imageVector = if (repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = "Repeat mode: ${repeatMode.label}",
                    tint = if (repeatMode == RepeatMode.OFF) TextSecondary else NeonPurple,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Volume Control Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Volume", tint = CyberBlue, modifier = Modifier.size(20.dp))
            Slider(
                value = volume,
                onValueChange = onVolumeChange,
                modifier = Modifier
                    .weight(1f)
                    .testTag("player_volume_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = CyberBlue,
                    inactiveTrackColor = ObsidianOutline
                )
            )
            Text("${(volume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }

        // Download Audio, Download Cover & Master Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (song.id > 0) {
                OutlinedButton(
                    onClick = { onExportWav(song) },
                    border = BorderStroke(1.dp, MeterGreen.copy(0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("player_export_wav_btn")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = MeterGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("WAV", color = MeterGreen, maxLines = 1)
                }
            }
            OutlinedButton(
                onClick = { onDownloadCover(song) },
                border = BorderStroke(1.dp, CyberBlue.copy(0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("player_download_cover_btn")
            ) {
                Icon(Icons.Rounded.Image, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Cover", color = CyberBlue, maxLines = 1)
            }
            if (song.id > 0) {
                OutlinedButton(
                    onClick = { onOpenEditor(song) },
                    border = BorderStroke(1.dp, NeonPurple.copy(0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("player_master_btn")
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Master", color = NeonPurple, maxLines = 1)
                }
            }
        }

        // Lyrics Sheet
        Surface(
            color = ObsidianSurfaceVariant,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, ObsidianOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LYRICS DISPLAY", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CyberBlue)
                Text(
                    text = song.lyrics.ifBlank { "Instrumental track — no lyrics." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary.copy(alpha = 0.94f)
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
