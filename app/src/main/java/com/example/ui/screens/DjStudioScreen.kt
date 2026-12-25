package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.DjMixerState
import com.example.audio.PlaybackState
import com.example.data.DjFxPad
import com.example.data.MusicGenre
import com.example.ui.components.AnimatedWaveformVisualizer
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DjStudioScreen(
    djState: DjMixerState,
    playback: PlaybackState,
    waveform: FloatArray,
    onStartOrToggleDj: () -> Unit,
    onUpdateDj: ((DjMixerState) -> DjMixerState) -> Unit,
    onTriggerFx: (DjFxPad) -> Unit,
    onSaveMix: (String) -> Unit
) {
    val isDjPlaying = djState.isDjModeActive && playback.isPlaying
    var showSaveDialog by remember { mutableStateOf(false) }
    var mixName by remember { mutableStateOf("Neon Club Mix ${djState.bpm}") }

    val transition = rememberInfiniteTransition(label = "turntable_spin")
    val spinAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (4000 * (120f / djState.bpm.coerceAtLeast(60))).toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin_angle"
    )
    val wheelRotation = if (isDjPlaying) spinAngle else 0f

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = ObsidianSurfaceHigh,
            title = { Text("Save DJ Remix", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = mixName,
                    onValueChange = { mixName = it },
                    label = { Text("Mix Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberBlue,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            },
            confirmButton = {
                NeonPrimaryButton(
                    text = "Save to Library",
                    onClick = {
                        onSaveMix(mixName)
                        showSaveDialog = false
                    },
                    modifier = Modifier.height(48.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("DJ Music Studio", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Text("Live remix deck, bass drops & FX pad matrix", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                OutlinedButton(
                    onClick = { showSaveDialog = true },
                    border = BorderStroke(1.dp, CyberBlue.copy(0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("dj_save_mix_btn")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save", color = CyberBlue)
                }
            }
        }

        // DJ Deck Hero Visual + Waveform
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(CyberBlue.copy(0.6f), NeonPurple.copy(0.6f))),
                        RoundedCornerShape(20.dp)
                    )
            ) {
                StudioAsyncImage(
                    resId = R.drawable.img_dj_deck,
                    contentDescription = "DJ turntable controller decks",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(0.30f), ObsidianBg.copy(0.88f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (isDjPlaying) ElectricMagenta.copy(0.25f) else Color.Black.copy(0.6f),
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, if (isDjPlaying) ElectricMagenta else CyberBlue.copy(0.5f))
                        ) {
                            Text(
                                text = if (isDjPlaying) "● LIVE OUTPUT • ${djState.bpm} BPM" else "READY • ${djState.bpm} BPM",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDjPlaying) Color.White else CyberBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "${djState.deckAGenre.displayName} × ${djState.deckBGenre.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    AnimatedWaveformVisualizer(
                        bars = waveform,
                        isPlaying = isDjPlaying,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        barWidthDp = 4.dp
                    )
                }
            }
        }

        // Dual Turntable Wheels
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TurntableWheelCard(
                    label = "DECK A",
                    sub = djState.deckAGenre.displayName,
                    accent = CyberBlue,
                    rotation = wheelRotation,
                    modifier = Modifier.weight(1f)
                )
                TurntableWheelCard(
                    label = "DECK B",
                    sub = djState.deckBGenre.displayName,
                    accent = NeonPurple,
                    rotation = -wheelRotation * 0.9f,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Style Preset Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val styles = listOf(
                    MusicGenre.DJ_REMIX,
                    MusicGenre.EDM,
                    MusicGenre.TRAP,
                    MusicGenre.PUNJABI,
                    MusicGenre.BHOJPURI,
                    MusicGenre.HARYANVI
                )
                items(styles) { g ->
                    val active = djState.deckAGenre == g
                    Surface(
                        color = if (active) NeonPurple.copy(0.26f) else ObsidianSurfaceVariant,
                        shape = RoundedCornerShape(50.dp),
                        border = BorderStroke(1.dp, if (active) NeonPurple else ObsidianOutline),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .clickable { onUpdateDj { it.copy(deckAGenre = g, bpm = g.defaultBpm) } }
                    ) {
                        Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                            Text(g.displayName, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else TextSecondary)
                        }
                    }
                }
            }
        }

        // Transport + Drop / Bass Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeonPrimaryButton(
                    text = if (isDjPlaying) "Pause Deck" else "Start Live Mix",
                    onClick = onStartOrToggleDj,
                    icon = {
                        Icon(
                            if (isDjPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    testTag = "dj_play_toggle_btn",
                    modifier = Modifier.weight(1.25f)
                )
                Surface(
                    color = if (djState.heavyBassBoost) NeonPurple.copy(0.28f) else ObsidianSurfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (djState.heavyBassBoost) NeonPurple else ObsidianOutline),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onUpdateDj { it.copy(heavyBassBoost = !it.heavyBassBoost) } }
                        .testTag("dj_heavy_bass_btn")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = if (djState.heavyBassBoost) Color.White else CyberBlue, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Bass+", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    }
                }
                Surface(
                    color = if (djState.beatDropActive) ElectricMagenta else ObsidianSurfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ElectricMagenta.copy(0.7f)),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            val nextDrop = !djState.beatDropActive
                            onUpdateDj { it.copy(beatDropActive = nextDrop) }
                            if (!nextDrop) onTriggerFx(DjFxPad.BASS_DROP)
                        }
                        .testTag("dj_drop_btn")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.FlashOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text(if (djState.beatDropActive) "DROP!" else "Break", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }

        // Crossfader & Mixer Console
        item {
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioSectionHeader(title = "Mixer & Transitions")
                    LabeledSlider(
                        label = "Deck Crossfader (A Synth ↔ B Beats)",
                        valueText = "${(djState.crossfader * 100).toInt()}%",
                        value = djState.crossfader
                    ) { v -> onUpdateDj { it.copy(crossfader = v) } }
                    LabeledSlider(
                        label = "Tempo (BPM)",
                        valueText = "${djState.bpm} BPM",
                        value = (djState.bpm - 70f) / 90f
                    ) { v -> onUpdateDj { it.copy(bpm = (70 + v * 90).toInt()) } }
                    LabeledSlider(
                        label = "DJ Filter Sweep (Low-Pass)",
                        valueText = if (djState.filterCutoff > 0.9f) "OPEN" else "${(djState.filterCutoff * 100).toInt()}%",
                        value = djState.filterCutoff
                    ) { v -> onUpdateDj { it.copy(filterCutoff = v.coerceIn(0.1f, 1f)) } }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            LabeledSlider("Kick", "${(djState.faderKick * 100).toInt()}%", djState.faderKick) { v ->
                                onUpdateDj { it.copy(faderKick = v) }
                            }
                            LabeledSlider("Melody", "${(djState.faderMelody * 100).toInt()}%", djState.faderMelody) { v ->
                                onUpdateDj { it.copy(faderMelody = v) }
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            LabeledSlider("Sub Bass", "${(djState.faderBass * 100).toInt()}%", djState.faderBass) { v ->
                                onUpdateDj { it.copy(faderBass = v) }
                            }
                            LabeledSlider("Hi-Hats", "${(djState.faderHats * 100).toInt()}%", djState.faderHats) { v ->
                                onUpdateDj { it.copy(faderHats = v) }
                            }
                        }
                    }
                }
            }
        }

        // 8 Sound FX Pad Matrix
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Sound FX Pads",
                    subtitle = "Tap any pad to fire live synthesized DJ effects"
                )
                DjFxPad.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { pad ->
                            val accent = Color(pad.accentHex)
                            Surface(
                                color = accent.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, accent.copy(0.65f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onTriggerFx(pad) }
                                    .testTag("dj_fx_${pad.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = pad.label.uppercase(),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TurntableWheelCard(
    label: String,
    sub: String,
    accent: Color,
    rotation: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = ObsidianSurfaceVariant,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(0.45f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .rotate(rotation),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val r = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(color = Color(0xFF0A0D18), radius = r, center = center)
                    drawCircle(color = accent, radius = r - 3f, center = center, style = Stroke(width = 4f))
                    drawCircle(color = accent.copy(0.28f), radius = r * 0.72f, center = center, style = Stroke(width = 2f))
                    drawCircle(color = accent.copy(0.18f), radius = r * 0.50f, center = center, style = Stroke(width = 2f))
                    drawLine(
                        color = accent,
                        start = center,
                        end = Offset(center.x, center.y - r + 8f),
                        strokeWidth = 4f
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(accent.copy(0.25f))
                        .border(1.5.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Album, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = accent)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
        }
    }
}
