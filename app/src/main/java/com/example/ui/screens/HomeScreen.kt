package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.PlaybackState
import com.example.data.MusicGenre
import com.example.data.SongEntity
import com.example.data.UserProfileState
import com.example.ui.components.AnimatedWaveformVisualizer
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.StudioNoticeBanner
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.MeterAmber
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    songs: List<SongEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isOnline: Boolean,
    projectsCount: Int,
    downloadsCount: Int,
    profile: UserProfileState,
    playback: PlaybackState,
    waveform: FloatArray,
    onCreateSong: (MusicGenre?) -> Unit,
    onOpenLyricsGen: () -> Unit,
    onOpenMusicGen: () -> Unit,
    onOpenDjStudio: () -> Unit,
    onOpenLibraryTab: (Int) -> Unit,
    onOpenProfile: () -> Unit,
    onPlaySong: (SongEntity) -> Unit,
    onOpenEditor: (SongEntity) -> Unit,
    onExportWav: (SongEntity) -> Unit
) {
    val filteredSongs = remember(songs, searchQuery) {
        if (searchQuery.isBlank()) songs
        else songs.filter {
            it.title.contains(searchQuery, true) ||
                it.genre().displayName.contains(searchQuery, true) ||
                it.lyrics.contains(searchQuery, true) ||
                it.mood.contains(searchQuery, true)
        }
    }
    val trendingSongs = remember(filteredSongs) {
        filteredSongs.filter { it.isTrending }.sortedByDescending { it.playCount }.ifEmpty { filteredSongs.take(4) }
    }
    val recentSongs = remember(filteredSongs) {
        filteredSongs.sortedByDescending { it.createdAt }.take(4)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header + Connectivity + Credits
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                1.5.dp,
                                Brush.linearGradient(listOf(NeonPurple, CyberBlue)),
                                RoundedCornerShape(14.dp)
                            )
                    ) {
                        StudioAsyncImage(
                            resId = R.drawable.ic_app_logo_art,
                            contentDescription = "App Logo",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                                contentDescription = if (isOnline) "Online" else "Offline",
                                tint = if (isOnline) MeterGreen else MeterAmber,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isOnline) "Online • Local Studio Ready" else "Offline • Local Mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOnline) MeterGreen else MeterAmber,
                                maxLines = 1
                            )
                        }
                    }
                }
                Surface(
                    color = NeonPurple.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .clickable(onClick = onOpenProfile)
                        .testTag("home_credits_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(16.dp))
                        Text("${profile.credits}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    }
                }
            }
        }

        // Live Search Songs Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search sad songs, rap, bhajan, lyrics...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = CyberBlue) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonPurple,
                    unfocusedBorderColor = ObsidianOutline,
                    focusedContainerColor = ObsidianSurfaceVariant,
                    unfocusedContainerColor = ObsidianSurfaceVariant,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input")
            )
        }

        // Hero Banner with Glowing Create Button & Animated Sound Waves
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(NeonPurple.copy(0.75f), CyberBlue.copy(0.65f))),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                StudioAsyncImage(
                    resId = R.drawable.img_studio_hero,
                    contentDescription = "Dark purple music studio banner",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.2f),
                                    Color(0xFF0A0614).copy(alpha = 0.78f),
                                    Color(0xFF06070D).copy(alpha = 0.95f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = NeonPurple.copy(0.28f),
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, NeonPurple.copy(0.65f))
                        ) {
                            Text(
                                text = "दर्द भरे गाने • AI STUDIO",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        AnimatedWaveformVisualizer(
                            bars = waveform.take(14).toFloatArray(),
                            isPlaying = playback.isPlaying,
                            modifier = Modifier
                                .width(64.dp)
                                .height(22.dp),
                            barWidthDp = 2.5.dp
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Dil ke dard ko\ngaane mein badlo.",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NeonPrimaryButton(
                                text = "Create New Song",
                                onClick = { onCreateSong(null) },
                                icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                testTag = "hero_create_song_btn",
                                modifier = Modifier.height(48.dp)
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CyberBlue.copy(0.5f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClick = onOpenLyricsGen)
                                    .testTag("hero_lyrics_btn")
                            ) {
                                Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                    Text("AI Lyrics", style = MaterialTheme.typography.labelLarge, color = CyberBlue)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Honest Firebase/Sample Draft Banner
        item {
            StudioNoticeBanner(
                text = stringResource(R.string.firebase_required_notice),
                isWarning = true
            )
        }

        // All 14 Requested Categories Horizontal Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Music Categories (14)",
                    subtitle = "Tap a category to compose right away"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MusicGenre.featuredCategories) { genre ->
                        val accent = Color(genre.accentHex)
                        Surface(
                            color = accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .clickable { onCreateSong(genre) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(accent))
                                Text(genre.displayName, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Trending Songs Horizontal Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Trending Songs",
                    subtitle = "Popular Hindi sad, rap, bhajan & lo-fi vibes"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(trendingSongs, key = { "tr_${it.id}" }) { song ->
                        val isThisPlaying = playback.activeSong?.id == song.id && playback.isPlaying
                        Surface(
                            color = ObsidianSurfaceVariant,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, if (isThisPlaying) CyberBlue else ObsidianOutline),
                            modifier = Modifier
                                .width(166.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onPlaySong(song) }
                        ) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(118.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    StudioAsyncImage(
                                        resId = song.coverRes(),
                                        contentDescription = song.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        color = Color.Black.copy(0.65f),
                                        shape = RoundedCornerShape(50.dp),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(6.dp)
                                    ) {
                                        Row(
                                            Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = ElectricMagenta, modifier = Modifier.size(12.dp))
                                            Text("${song.playCount}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(NeonPurple, CyberBlue))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(song.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(song.genre().displayName, style = MaterialTheme.typography.bodySmall, color = CyberBlue, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Recently Created Songs
        item {
            StudioSectionHeader(
                title = "Recently Created Songs",
                subtitle = "$projectsCount saved projects • $downloadsCount WAV exports",
                actionLabel = "View All",
                onAction = { onOpenLibraryTab(0) }
            )
        }
        items(recentSongs, key = { "rec_${it.id}" }) { song ->
            SongListRowCard(
                song = song,
                isPlaying = playback.activeSong?.id == song.id && playback.isPlaying,
                onPlay = { onPlaySong(song) },
                onEdit = { onOpenEditor(song) },
                onExport = { onExportWav(song) }
            )
        }

        // My Songs Section
        item {
            StudioSectionHeader(
                title = "My Songs (${filteredSongs.size})",
                subtitle = if (searchQuery.isBlank()) "Your complete saved library" else "Filtered by \"$searchQuery\"",
                actionLabel = "Playlists",
                onAction = { onOpenLibraryTab(2) }
            )
        }
        if (filteredSongs.isEmpty()) {
            item {
                Surface(
                    color = ObsidianSurfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No songs match \"$searchQuery\". Try another word or create a new song!",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(filteredSongs, key = { "my_${it.id}" }) { song ->
                SongListRowCard(
                    song = song,
                    isPlaying = playback.activeSong?.id == song.id && playback.isPlaying,
                    onPlay = { onPlaySong(song) },
                    onEdit = { onOpenEditor(song) },
                    onExport = { onExportWav(song) }
                )
            }
        }
    }
}

@Composable
private fun SongListRowCard(
    song: SongEntity,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onEdit: () -> Unit,
    onExport: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onPlay),
        color = ObsidianSurfaceVariant,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isPlaying) CyberBlue.copy(0.65f) else ObsidianOutline)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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
                Text("${song.genre().displayName} • ${song.bpm} BPM • ${song.durationSec}s", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                Text(if (song.isDemoTrack) "Sample Synth Track" else "Sample Draft • ${song.singingStyle}", style = MaterialTheme.typography.labelSmall, color = CyberBlue)
            }
            IconButton(onClick = onExport) {
                Icon(Icons.Rounded.Download, contentDescription = "Export WAV", tint = MeterGreen, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Rounded.Tune, contentDescription = "Edit and Master", tint = TextSecondary, modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = onPlay,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isPlaying) CyberBlue else NeonPurple.copy(alpha = 0.35f))
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
