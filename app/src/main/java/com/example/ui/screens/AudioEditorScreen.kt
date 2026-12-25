package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.PlaybackState
import com.example.data.MasteringParams
import com.example.data.MasteringPreset
import com.example.data.SongEntity
import com.example.ui.components.AnimatedWaveformVisualizer
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioNoticeBanner
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.formatTime
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AudioEditorScreen(
    song: SongEntity,
    params: MasteringParams,
    playback: PlaybackState,
    waveform: FloatArray,
    isExporting: Boolean,
    onBack: () -> Unit,
    onPlayAudition: () -> Unit,
    onUpdateParams: ((MasteringParams) -> MasteringParams) -> Unit,
    onApplyPreset: (MasteringPreset) -> Unit,
    onExtendTrack: () -> Unit,
    onSaveProject: (String, String) -> Unit,
    onExportWav: () -> Unit
) {
    BackHandler { onBack() }

    val isThisPlaying = playback.activeSong?.id == song.id && playback.isPlaying
    val dur = song.durationSec.toFloat().coerceAtLeast(8f)
    var showSaveDialog by remember { mutableStateOf(false) }
    var projectName by remember { mutableStateOf("${song.title} Master v1") }
    var projectNotes by remember { mutableStateOf("") }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = ObsidianSurfaceHigh,
            title = { Text("Save Editing Project", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = projectName,
                        onValueChange = { projectName = it },
                        label = { Text("Project Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = ObsidianOutline,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = projectNotes,
                        onValueChange = { projectNotes = it },
                        label = { Text("Mastering Notes") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = ObsidianOutline,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                NeonPrimaryButton(
                    text = "Save Project",
                    onClick = {
                        onSaveProject(projectName, projectNotes)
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Editor & AI Mastering", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text("${song.title} • ${song.bpm} BPM • ${song.durationSec}s", style = MaterialTheme.typography.bodySmall, color = CyberBlue)
                }
            }
        }

        // Waveform Display & Transport
        item {
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CyberBlue.copy(0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AnimatedWaveformVisualizer(
                        bars = waveform,
                        isPlaying = isThisPlaying,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp),
                        barWidthDp = 4.dp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Trim: ${formatTime(params.trimStartSec)} → ${formatTime(params.trimEndSec)}", style = MaterialTheme.typography.labelSmall, color = CyberBlue)
                        Text("Total: ${formatTime(dur)}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        NeonPrimaryButton(
                            text = if (isThisPlaying) "Pause Audition" else "Play Live DSP",
                            onClick = onPlayAudition,
                            icon = { Icon(if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null) },
                            testTag = "editor_play_btn",
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onExtendTrack,
                            border = BorderStroke(1.dp, NeonPurple.copy(0.6f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("editor_extend_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Extend 12s", color = NeonPurple)
                        }
                    }
                }
            }
        }

        // Trim, Fade & Mix Balance
        item {
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StudioSectionHeader(title = "Audio Editor", subtitle = "Trim, balance vocals, fades & master volume")
                    LabeledSlider(
                        "Trim Start",
                        formatTime(params.trimStartSec),
                        (params.trimStartSec / dur).coerceIn(0f, 0.85f)
                    ) { v ->
                        val start = (v * dur).coerceAtMost(params.trimEndSec - 2f)
                        onUpdateParams { it.copy(trimStartSec = start.coerceAtLeast(0f)) }
                    }
                    LabeledSlider(
                        "Trim End",
                        formatTime(params.trimEndSec),
                        (params.trimEndSec / dur).coerceIn(0.15f, 1f)
                    ) { v ->
                        val end = (v * dur).coerceAtLeast(params.trimStartSec + 2f)
                        onUpdateParams { it.copy(trimEndSec = end.coerceAtMost(dur)) }
                    }
                    LabeledSlider("Master Volume", "${(params.masterVolume * 100).toInt()}%", params.masterVolume) { v ->
                        onUpdateParams { it.copy(masterVolume = v) }
                    }
                    LabeledSlider("Vocal ↔ Instrumental Balance", "${(params.vocalBalance * 100).toInt()}%", params.vocalBalance) { v ->
                        onUpdateParams { it.copy(vocalBalance = v) }
                    }
                    LabeledSlider("Fade In", "%.1fs".format(params.fadeInSec), (params.fadeInSec / 8f).coerceIn(0f, 1f)) { v ->
                        onUpdateParams { it.copy(fadeInSec = v * 8f) }
                    }
                    LabeledSlider("Fade Out", "%.1fs".format(params.fadeOutSec), (params.fadeOutSec / 8f).coerceIn(0f, 1f)) { v ->
                        onUpdateParams { it.copy(fadeOutSec = v * 8f) }
                    }
                }
            }
        }

        // Mastering Presets
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(title = "Mastering Presets", subtitle = "Real-time DSP applied immediately during playback")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MasteringPreset.entries) { preset ->
                        Surface(
                            color = NeonPurple.copy(0.14f),
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, NeonPurple.copy(0.5f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .clickable { onApplyPreset(preset) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(16.dp))
                                Text(preset.label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Full Mastering Rack
        item {
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioSectionHeader(title = "Mastering Signal Chain", subtitle = "EQ, Compression, Reverb, Limiter, Stereo & LUFS")
                    LabeledSlider("EQ Low (80 Hz)", "%+.1f dB".format(params.eqLowDb), (params.eqLowDb + 12f) / 24f) { v ->
                        onUpdateParams { it.copy(eqLowDb = v * 24f - 12f) }
                    }
                    LabeledSlider("EQ Mid (1.2 kHz)", "%+.1f dB".format(params.eqMidDb), (params.eqMidDb + 12f) / 24f) { v ->
                        onUpdateParams { it.copy(eqMidDb = v * 24f - 12f) }
                    }
                    LabeledSlider("EQ High (10 kHz)", "%+.1f dB".format(params.eqHighDb), (params.eqHighDb + 12f) / 24f) { v ->
                        onUpdateParams { it.copy(eqHighDb = v * 24f - 12f) }
                    }
                    LabeledSlider("Compressor Drive", "${(params.compression * 100).toInt()}%", params.compression) { v ->
                        onUpdateParams { it.copy(compression = v) }
                    }
                    LabeledSlider("Reverb / Hall Tail", "${(params.reverb * 100).toInt()}%", params.reverb) { v ->
                        onUpdateParams { it.copy(reverb = v) }
                    }
                    LabeledSlider("Stereo Enhancement", "%.2fx".format(params.stereoWidth), ((params.stereoWidth - 0.5f) / 1.2f).coerceIn(0f, 1f)) { v ->
                        onUpdateParams { it.copy(stereoWidth = 0.5f + v * 1.2f) }
                    }
                    MasteringToggleRow("Peak Limiter (-0.7 dBFS)", "Prevents digital clipping", params.limiterEnabled) { c ->
                        onUpdateParams { it.copy(limiterEnabled = c) }
                    }
                    MasteringToggleRow("Loudness Normalization", "Target -14 LUFS streaming level", params.loudnessNorm) { c ->
                        onUpdateParams { it.copy(loudnessNorm = c) }
                    }
                    MasteringToggleRow("Noise Reduction Gate", "Suppresses low-level floor hiss", params.noiseReduction) { c ->
                        onUpdateParams { it.copy(noiseReduction = c) }
                    }
                }
            }
        }

        // Export Info & Action Buttons
        item {
            StudioNoticeBanner(
                text = "Exports a real playable 44.1 kHz / 16-bit stereo WAV file directly to your device. MP3 transcoding requires a server FFmpeg pipeline."
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showSaveDialog = true },
                    border = BorderStroke(1.dp, CyberBlue.copy(0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("editor_save_project_btn")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Project", color = CyberBlue)
                }
                NeonPrimaryButton(
                    text = if (isExporting) "Rendering..." else "Export WAV",
                    enabled = !isExporting,
                    onClick = onExportWav,
                    icon = {
                        if (isExporting) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        else Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    testTag = "editor_export_wav_btn",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MasteringToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = NeonPurple,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = ObsidianBg
            )
        )
    }
}
