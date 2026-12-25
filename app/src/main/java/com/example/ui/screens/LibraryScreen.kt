package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.PlaybackState
import com.example.data.DownloadHistoryEntity
import com.example.data.GenerationJobEntity
import com.example.data.MusicProjectEntity
import com.example.data.PlaylistEntity
import com.example.data.PlaylistSongCrossRef
import com.example.data.SongEntity
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioAsyncImage
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.MeterAmber
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.MeterRed
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LIB_TABS = listOf("My Songs", "Projects", "Playlists", "Downloads", "Jobs")

@Composable
fun LibraryScreen(
    activeSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    songs: List<SongEntity>,
    projects: List<MusicProjectEntity>,
    playlists: List<PlaylistEntity>,
    playlistRefs: List<PlaylistSongCrossRef>,
    downloads: List<DownloadHistoryEntity>,
    jobs: List<GenerationJobEntity>,
    playback: PlaybackState,
    onPlaySong: (SongEntity) -> Unit,
    onOpenEditor: (SongEntity) -> Unit,
    onExportWav: (SongEntity) -> Unit,
    onShareSong: (SongEntity) -> Unit,
    onDeleteSong: (SongEntity) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onAddSongToPlaylist: (Long, Long) -> Unit,
    onShareDownload: (DownloadHistoryEntity) -> Unit,
    onDeleteDownload: (DownloadHistoryEntity) -> Unit
) {
    val fmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
    var showNewPlaylistDialog by remember { mutableStateOf(false) }
    var newPlName by remember { mutableStateOf("") }
    var newPlDesc by remember { mutableStateOf("") }
    var songForPlaylist by remember { mutableStateOf<SongEntity?>(null) }

    if (showNewPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showNewPlaylistDialog = false },
            containerColor = ObsidianSurfaceHigh,
            title = { Text("Create Playlist", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newPlName,
                        onValueChange = { newPlName = it },
                        label = { Text("Playlist Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = ObsidianOutline,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = newPlDesc,
                        onValueChange = { newPlDesc = it },
                        label = { Text("Description (optional)") },
                        singleLine = true,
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
                    text = "Create",
                    onClick = {
                        onCreatePlaylist(newPlName, newPlDesc)
                        newPlName = ""
                        newPlDesc = ""
                        showNewPlaylistDialog = false
                    },
                    modifier = Modifier.height(48.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { showNewPlaylistDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    songForPlaylist?.let { target ->
        AlertDialog(
            onDismissRequest = { songForPlaylist = null },
            containerColor = ObsidianSurfaceHigh,
            title = { Text("Add to Playlist", color = TextPrimary) },
            text = {
                if (playlists.isEmpty()) {
                    Text("No playlists yet. Create one in the Playlists tab!", color = TextSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        playlists.forEach { pl ->
                            Surface(
                                color = ObsidianSurfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onAddSongToPlaylist(pl.id, target.id)
                                        songForPlaylist = null
                                    }
                            ) {
                                Text(pl.name, color = TextPrimary, modifier = Modifier.padding(14.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { songForPlaylist = null }) { Text("Close", color = CyberBlue) }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Studio Library", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
            Text("Manage tracks, mastering projects, playlists & WAV exports", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LIB_TABS.size) { index ->
                val active = activeSubTab == index
                Surface(
                    color = if (active) NeonPurple.copy(0.26f) else ObsidianSurfaceVariant,
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, if (active) NeonPurple else ObsidianOutline),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .clickable { onSelectSubTab(index) }
                        .testTag("lib_tab_$index")
                ) {
                    Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                        Text(
                            LIB_TABS[index],
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                            color = if (active) Color.White else TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (activeSubTab) {
                0 -> {
                    if (songs.isEmpty()) {
                        item { EmptyLibraryCard("No songs yet", "Create your first AI track in the Create tab!") }
                    }
                    items(songs, key = { it.id }) { song ->
                        val isThisPlaying = playback.activeSong?.id == song.id && playback.isPlaying
                        Surface(
                            color = ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (isThisPlaying) CyberBlue.copy(0.6f) else ObsidianOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StudioAsyncImage(
                                        resId = song.coverRes(),
                                        contentDescription = song.title,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(song.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${song.genre().displayName} • ${song.bpm} BPM • ${song.durationSec}s", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text(
                                            "${song.language} • ${if (song.isInstrumental) "Instrumental" else song.vocal().label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberBlue
                                        )
                                    }
                                    IconButton(
                                        onClick = { onPlaySong(song) },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(NeonPurple, CyberBlue)))
                                    ) {
                                        Icon(
                                            if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (isThisPlaying) "Pause" else "Play",
                                            tint = Color.White
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(onClick = { onOpenEditor(song) }) {
                                        Icon(Icons.Rounded.Tune, contentDescription = "Edit and Master", tint = CyberBlue, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { onExportWav(song) }) {
                                        Icon(Icons.Rounded.Download, contentDescription = "Export WAV", tint = MeterGreen, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { songForPlaylist = song }) {
                                        Icon(Icons.Rounded.PlaylistAdd, contentDescription = "Add to playlist", tint = NeonPurple, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { onShareSong(song) }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "Share song", tint = TextSecondary, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { onDeleteSong(song) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete song", tint = MeterRed, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (projects.isEmpty()) {
                        item { EmptyLibraryCard("No saved projects", "Open any song in the Audio Editor to save a mastering project.") }
                    }
                    items(projects, key = { it.id }) { proj ->
                        val linked = songs.firstOrNull { it.id == proj.songId }
                        Surface(
                            color = ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ObsidianOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { linked?.let(onOpenEditor) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = MeterGreen, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(proj.projectName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(proj.notes, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                                    Text("${proj.presetName} • ${fmt.format(Date(proj.savedAt))}", style = MaterialTheme.typography.labelSmall, color = CyberBlue)
                                }
                                IconButton(onClick = { onDeleteProject(proj.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete project", tint = MeterRed, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        NeonPrimaryButton(
                            text = "New Playlist",
                            onClick = { showNewPlaylistDialog = true },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (playlists.isEmpty()) {
                        item { EmptyLibraryCard("No playlists", "Group your favorite beats, bhajans, and remixes.") }
                    }
                    items(playlists, key = { it.id }) { pl ->
                        val count = playlistRefs.count { it.playlistId == pl.id }
                        Surface(
                            color = ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ObsidianOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(pl.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    if (pl.description.isNotBlank()) {
                                        Text(pl.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Text("$count tracks", style = MaterialTheme.typography.labelSmall, color = CyberBlue)
                                }
                                IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete playlist", tint = MeterRed, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                3 -> {
                    if (downloads.isEmpty()) {
                        item { EmptyLibraryCard("No exported WAVs yet", "Tap Download/Export WAV on any song or in the Mastering Lab.") }
                    }
                    items(downloads, key = { it.id }) { dl ->
                        Surface(
                            color = ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ObsidianOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Download, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(dl.songTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
                                    Text("${dl.format} • ${dl.fileSizeBytes / 1024} KB • ${dl.sampleRate / 1000} kHz", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(fmt.format(Date(dl.exportedAt)), style = MaterialTheme.typography.labelSmall, color = MeterGreen)
                                }
                                IconButton(onClick = { onShareDownload(dl) }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share WAV", tint = CyberBlue, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { onDeleteDownload(dl) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete export", tint = MeterRed, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (jobs.isEmpty()) {
                        item { EmptyLibraryCard("No generation jobs", "Every song creation job is tracked here with real progress.") }
                    }
                    items(jobs, key = { it.id }) { job ->
                        val color = when (job.status) {
                            "COMPLETED" -> MeterGreen
                            "FAILED" -> MeterRed
                            "PROCESSING" -> CyberBlue
                            else -> MeterAmber
                        }
                        Surface(
                            color = ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, color.copy(0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(job.status, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = color)
                                    Text("${job.creditsCost} credits • ${fmt.format(Date(job.createdAt))}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Text(job.prompt, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 2)
                                Text(job.stageLabel, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                LinearProgressIndicator(
                                    progress = { job.progress / 100f },
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                    color = color,
                                    trackColor = ObsidianOutline
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryCard(title: String, subtitle: String) {
    Surface(
        color = ObsidianSurfaceVariant,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = ElectricMagenta.copy(0.75f), modifier = Modifier.size(36.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
