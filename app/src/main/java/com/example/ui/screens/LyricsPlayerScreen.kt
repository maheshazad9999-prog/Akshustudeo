package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.PlaybackState
import com.example.data.SongEntity
import com.example.ui.components.AnimatedWaveformVisualizer
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.formatTime
import com.example.ui.theme.CyberBlue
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
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit,
    onOpenEditor: (SongEntity) -> Unit,
    onShare: (SongEntity) -> Unit
) {
    BackHandler { onBack() }
    val song = playback.activeSong ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(NeonPurple.copy(alpha = 0.18f), ObsidianBg, ObsidianBg)
                )
            )
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Close player", tint = TextPrimary, modifier = Modifier.size(28.dp))
            }
            Text("NOW PLAYING", style = MaterialTheme.typography.labelMedium, color = CyberBlue)
            IconButton(onClick = { onShare(song) }) {
                Icon(Icons.Rounded.Share, contentDescription = "Share lyrics", tint = TextPrimary)
            }
        }

        Box(
            modifier = Modifier
                .size(220.dp)
                .clip(RoundedCornerShape(26.dp))
                .border(
                    2.dp,
                    Brush.linearGradient(listOf(NeonPurple, CyberBlue)),
                    RoundedCornerShape(26.dp)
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
                .height(44.dp),
            barWidthDp = 4.dp
        )

        Column(Modifier.fillMaxWidth()) {
            Slider(
                value = (playback.positionSec / playback.durationSec.coerceAtLeast(1f)).coerceIn(0f, 1f),
                onValueChange = { onSeek(it * playback.durationSec) },
                colors = SliderDefaults.colors(
                    thumbColor = CyberBlue,
                    activeTrackColor = NeonPurple,
                    inactiveTrackColor = ObsidianOutline
                )
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(playback.positionSec), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(playback.activeSectionLabel, style = MaterialTheme.typography.labelSmall, color = CyberBlue)
                Text(formatTime(playback.durationSec), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (song.id > 0) {
                IconButton(onClick = { onOpenEditor(song) }) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Master Track", tint = CyberBlue, modifier = Modifier.size(26.dp))
                }
            }
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(NeonPurple, CyberBlue)))
            ) {
                Icon(
                    imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playback.isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
            IconButton(onClick = { onShare(song) }) {
                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = TextSecondary, modifier = Modifier.size(24.dp))
            }
        }

        Surface(
            color = ObsidianSurfaceVariant,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LYRICS SHEET", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CyberBlue)
                Text(
                    text = song.lyrics.ifBlank { "Instrumental track — no lyrics." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary.copy(alpha = 0.92f)
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
