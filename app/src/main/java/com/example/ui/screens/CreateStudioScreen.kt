package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.InstrumentType
import com.example.data.MusicGenre
import com.example.data.SingingStyle
import com.example.data.SongMood
import com.example.data.UserProfileState
import com.example.data.VocalStyle
import com.example.ui.CreateDraftState
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioNoticeBanner
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.MeterRed
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val STUDIO_LANGUAGES = listOf(
    "Hindi / Hinglish", "Hindi", "English", "Punjabi", "Haryanvi", "Bhojpuri", "Pahadi", "Marathi", "Tamil", "Telugu", "Bengali", "Gujarati"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateStudioScreen(
    draft: CreateDraftState,
    profile: UserProfileState,
    onUpdateDraft: ((CreateDraftState) -> CreateDraftState) -> Unit,
    onSuggestTitles: () -> Unit,
    onGenerateLyrics: () -> Unit,
    onRewriteLyrics: (String) -> Unit,
    onGenerateSong: (Int) -> Unit
) {
    var genreQuery by remember { mutableStateOf("") }
    var showConfirmCreditDialog by remember { mutableStateOf(false) }

    val filteredGenres = remember(genreQuery) {
        if (genreQuery.isBlank()) MusicGenre.entries
        else MusicGenre.entries.filter {
            it.displayName.contains(genreQuery, true) || it.category.contains(genreQuery, true)
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyberBlue,
        unfocusedBorderColor = ObsidianOutline,
        focusedContainerColor = ObsidianSurfaceVariant,
        unfocusedContainerColor = ObsidianSurfaceVariant,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = CyberBlue,
        unfocusedLabelColor = TextSecondary
    )

    if (showConfirmCreditDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmCreditDialog = false },
            containerColor = ObsidianSurfaceHigh,
            title = { Text("Confirm Song Generation", color = TextPrimary) },
            text = {
                Text(
                    "This creates a ${draft.genre.displayName} track (${draft.bpm} BPM, ${draft.language}) using 5 local studio credits.\n\nCurrent balance: ${profile.credits} credits.\nNote: Uses clearly labeled sample drafts & the on-device synth engine.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                NeonPrimaryButton(
                    text = "Confirm (-5 Credits)",
                    onClick = {
                        showConfirmCreditDialog = false
                        onGenerateSong(5)
                    },
                    modifier = Modifier.height(48.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { showConfirmCreditDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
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
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Create AI Music",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Step 1: Describe or write lyrics • Step 2: Pick style & singer • Step 3: Generate",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Firebase Notice
        item {
            StudioNoticeBanner(
                text = stringResource(R.string.firebase_required_notice),
                isWarning = true
            )
        }

        // Mode Switch
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianSurfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("SONG" to "Text-to-Song", "LYRICS" to "Lyrics-to-Song", "INSTRUMENTAL" to "Instrumental").forEach { (id, label) ->
                    val selected = draft.mode == id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) Brush.horizontalGradient(listOf(NeonPurple, CyberBlue))
                                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            )
                            .clickable {
                                onUpdateDraft {
                                    it.copy(
                                        mode = id,
                                        vocalStyle = if (id == "INSTRUMENTAL") VocalStyle.INSTRUMENTAL else if (it.vocalStyle == VocalStyle.INSTRUMENTAL) VocalStyle.MALE else it.vocalStyle
                                    )
                                }
                            }
                            .testTag("create_mode_$id"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) Color.White else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Prompt / Topic Input + Auto Title Suggestions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(title = "Song Topic or Prompt")
                OutlinedTextField(
                    value = draft.prompt,
                    onValueChange = { txt -> onUpdateDraft { it.copy(prompt = txt) } },
                    label = { Text("Describe your vibe (e.g., Heart broken rain song, Motivational rap...)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_prompt_input"),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft.title,
                        onValueChange = { txt -> onUpdateDraft { it.copy(title = txt) } },
                        label = { Text("Song Title") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                    OutlinedButton(
                        onClick = onSuggestTitles,
                        border = BorderStroke(1.dp, NeonPurple.copy(0.65f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("suggest_titles_btn")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Titles", color = Color.White)
                    }
                }
                if (draft.titleSuggestions.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        draft.titleSuggestions.forEach { suggested ->
                            Surface(
                                color = NeonPurple.copy(0.18f),
                                shape = RoundedCornerShape(50.dp),
                                border = BorderStroke(1.dp, NeonPurple.copy(0.5f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .clickable { onUpdateDraft { it.copy(title = suggested) } }
                            ) {
                                Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                    Text(suggested, style = MaterialTheme.typography.labelLarge, color = Color.White)
                                }
                            }
                        }
                    }
                }
                Text("Singing Style", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SingingStyle.entries.forEach { st ->
                        val active = draft.singingStyle == st
                        Surface(
                            color = if (active) ElectricMagenta.copy(0.24f) else ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, if (active) ElectricMagenta else ObsidianOutline),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .clickable {
                                    onUpdateDraft {
                                        it.copy(
                                            singingStyle = st,
                                            bpm = (it.genre.defaultBpm + st.bpmDelta).coerceIn(60, 180)
                                        )
                                    }
                                }
                        ) {
                            Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                                Text(st.label, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        // AI Lyrics Generator Box
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AI Lyrics Studio",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    if (draft.mode != "INSTRUMENTAL") {
                        OutlinedButton(
                            onClick = onGenerateLyrics,
                            enabled = !draft.isGeneratingLyrics,
                            border = BorderStroke(1.dp, CyberBlue.copy(0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("generate_lyrics_btn")
                        ) {
                            if (draft.isGeneratingLyrics) {
                                CircularProgressIndicator(Modifier.size(16.dp), color = CyberBlue, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text("Draft Lyrics", color = CyberBlue)
                        }
                    }
                }

                if (draft.mode != "INSTRUMENTAL") {
                    OutlinedTextField(
                        value = draft.lyrics,
                        onValueChange = { txt -> onUpdateDraft { it.copy(lyrics = txt) } },
                        label = { Text("Intro, Verse, Chorus, Bridge, Outro") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .testTag("create_lyrics_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("More Emotional", "Punchier Hook", "Add Rap Verse", "Devotional Tone").forEach { style ->
                            Surface(
                                color = ObsidianSurfaceVariant,
                                shape = RoundedCornerShape(50.dp),
                                border = BorderStroke(1.dp, ObsidianOutline),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .clickable { onRewriteLyrics(style) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(15.dp))
                                    Text(style, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // All 27 Music Genres Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Select Genre (${MusicGenre.entries.size} Styles)",
                    subtitle = "Selected: ${draft.genre.displayName}"
                )
                OutlinedTextField(
                    value = genreQuery,
                    onValueChange = { genreQuery = it },
                    placeholder = { Text("Search Bhakti, Rap, Lo-Fi, Punjabi, EDM...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filteredGenres.forEach { genre ->
                        val selected = draft.genre == genre
                        val accent = Color(genre.accentHex)
                        Surface(
                            color = if (selected) accent.copy(alpha = 0.25f) else ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (selected) accent else ObsidianOutline),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onUpdateDraft { it.copy(genre = genre, bpm = genre.defaultBpm) }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (selected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = genre.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else TextSecondary
                                )
                            }
                        }
                    }
                }
                if (draft.genre == MusicGenre.CUSTOM) {
                    OutlinedTextField(
                        value = draft.customGenre,
                        onValueChange = { txt -> onUpdateDraft { it.copy(customGenre = txt) } },
                        label = { Text("Describe your Custom Genre") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors
                    )
                }
            }
        }

        // Language & Mood
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(title = "Language")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    STUDIO_LANGUAGES.forEach { lang ->
                        val selected = draft.language == lang
                        Surface(
                            color = if (selected) CyberBlue.copy(0.22f) else ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, if (selected) CyberBlue else ObsidianOutline),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .clickable { onUpdateDraft { it.copy(language = lang) } }
                        ) {
                            Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                                Text(lang, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else TextSecondary)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                StudioSectionHeader(title = "Mood & Energy")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SongMood.entries.forEach { mood ->
                        val selected = draft.mood == mood
                        Surface(
                            color = if (selected) NeonPurple.copy(0.24f) else ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, if (selected) NeonPurple else ObsidianOutline),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .clickable { onUpdateDraft { it.copy(mood = mood) } }
                        ) {
                            Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                                Text(mood.label, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        // AI Singer & Vocal Controls
        item {
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = NeonPurple)
                        Text("AI Singer & Voice Controls", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    VocalStyle.entries.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { style ->
                                val selected = draft.vocalStyle == style
                                Surface(
                                    color = if (selected) NeonPurple.copy(0.22f) else ObsidianBg,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (selected) NeonPurple else ObsidianOutline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onUpdateDraft { it.copy(vocalStyle = style) } }
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(style.label, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else TextPrimary)
                                        Text(style.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                    LabeledSlider("Vocal Warmth / Tone", "${(draft.vocalTone * 100).toInt()}%", draft.vocalTone) { v ->
                        onUpdateDraft { it.copy(vocalTone = v) }
                    }
                    LabeledSlider("Pitch Shift", "${((draft.vocalPitch - 0.5f) * 12).toInt()} st", draft.vocalPitch) { v ->
                        onUpdateDraft { it.copy(vocalPitch = v) }
                    }
                    LabeledSlider("Vibrato Expression", "${(draft.vocalVibrato * 100).toInt()}%", draft.vocalVibrato) { v ->
                        onUpdateDraft { it.copy(vocalVibrato = v) }
                    }
                }
            }
        }

        // Instruments & Tempo
        item {
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = CyberBlue)
                        Text("Instruments & Tempo", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InstrumentType.entries.forEach { inst ->
                            val active = inst in draft.instruments
                            Surface(
                                color = if (active) CyberBlue.copy(0.22f) else ObsidianBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (active) CyberBlue else ObsidianOutline),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onUpdateDraft {
                                            val next = if (active) it.instruments - inst else it.instruments + inst
                                            it.copy(instruments = next)
                                        }
                                    }
                            ) {
                                Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                    Text(inst.label, style = MaterialTheme.typography.labelLarge, color = if (active) Color.White else TextSecondary)
                                }
                            }
                        }
                    }
                    LabeledSlider(
                        label = "Tempo (BPM)",
                        valueText = "${draft.bpm} BPM",
                        value = (draft.bpm - 60f) / 120f
                    ) { frac ->
                        onUpdateDraft { it.copy(bpm = (60 + frac * 120).toInt()) }
                    }
                }
            }
        }

        // Progress & Error Feedback
        item {
            AnimatedVisibility(visible = draft.isGeneratingSong) {
                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CyberBlue.copy(0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = CyberBlue, strokeWidth = 2.dp)
                                Text(draft.activeJobStage, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                            Text("${draft.activeJobProgress}%", style = MaterialTheme.typography.labelMedium, color = CyberBlue)
                        }
                        LinearProgressIndicator(
                            progress = { draft.activeJobProgress / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberBlue,
                            trackColor = ObsidianOutline
                        )
                    }
                }
            }
            if (draft.lastError.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = MeterRed.copy(0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MeterRed.copy(0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(draft.lastError, color = TextPrimary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                }
            }
            if (draft.lastNotice.isNotBlank() && !draft.isGeneratingSong) {
                Spacer(Modifier.height(8.dp))
                StudioNoticeBanner(text = draft.lastNotice, isWarning = true)
            }
        }

        // Primary Generate Button
        item {
            NeonPrimaryButton(
                text = if (draft.isGeneratingSong) "Building Track..." else "Generate Song (5 Credits)",
                enabled = !draft.isGeneratingSong,
                onClick = { showConfirmCreditDialog = true },
                icon = {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(20.dp))
                },
                testTag = "generate_song_submit_btn",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Balance: ${profile.credits} local studio credits • Always asks before deducting",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(10.dp))
            StudioNoticeBanner(text = stringResource(R.string.copyright_notice))
        }
    }
}

@Composable
fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = CyberBlue)
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = CyberBlue,
                activeTrackColor = NeonPurple,
                inactiveTrackColor = ObsidianOutline
            )
        )
    }
}
