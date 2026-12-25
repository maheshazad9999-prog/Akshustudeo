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
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.StudioTab
import com.example.ui.components.AnimatedWaveformVisualizer
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.StudioNoticeBanner
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class QuickStudioAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    songs: List<SongEntity>,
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
    onOpenEditor: (SongEntity) -> Unit
) {
    val actions = listOf(
        QuickStudioAction("Create New Song", "Prompt to track", Icons.Rounded.AutoAwesome, NeonPurple, "home_create_song") { onCreateSong(null) },
        QuickStudioAction("AI Lyrics Gen", "Hindi, Eng & more", Icons.Rounded.EditNote, CyberBlue, "home_ai_lyrics", onOpenLyricsGen),
        QuickStudioAction("AI Music Gen", "Beats & instruments", Icons.Rounded.MusicNote, ElectricMagenta, "home_ai_music", onOpenMusicGen),
        QuickStudioAction("DJ Music Studio", "Remix & bass drops", Icons.Rounded.Album, CyberBlue, "home_dj_studio", onOpenDjStudio),
        QuickStudioAction("My Songs", "${songs.size} tracks saved", Icons.Rounded.LibraryMusic, NeonPurple, "home_my_songs") { onOpenLibraryTab(0) },
        QuickStudioAction("Saved Projects", "$projectsCount studio edits", Icons.Rounded.FolderOpen, MeterGreen, "home_projects") { onOpenLibraryTab(1) },
        QuickStudioAction("Downloads", "$downloadsCount WAV exports", Icons.Rounded.DownloadDone, CyberBlue, "home_downloads") { onOpenLibraryTab(3) },
        QuickStudioAction("User Profile", "${profile.credits} credits left", Icons.Rounded.Person, ElectricMagenta, "home_profile", onOpenProfile)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                1.5.dp,
                                Brush.linearGradient(listOf(CyberBlue, NeonPurple)),
                                RoundedCornerShape(14.dp)
                            )
                    ) {
                        StudioAsyncImage(
                            resId = R.drawable.ic_app_logo_art,
                            contentDescription = "Faltu Mein Gaana Banao Logo",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    color = NeonPurple.copy(alpha = 0.16f),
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
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = CyberBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${profile.credits}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Hero Studio Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(198.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(NeonPurple.copy(0.65f), CyberBlue.copy(0.65f))),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                StudioAsyncImage(
                    resId = R.drawable.img_studio_hero,
                    contentDescription = "Dark neon AI music studio hero",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.18f),
                                    Color(0xFF06070D).copy(alpha = 0.72f),
                                    Color(0xFF06070D).copy(alpha = 0.94f)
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
                            color = Color.Black.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, CyberBlue.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "ALL-IN-ONE MUSIC STUDIO",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberBlue,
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
                            text = "Drop lyrics. Shape beats.\nMaster like a pro.",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NeonPrimaryButton(
                                text = "Create New Song",
                                onClick = { onCreateSong(null) },
                                icon = {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                testTag = "hero_create_song_btn",
                                modifier = Modifier.height(48.dp)
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        songs.firstOrNull()?.let(onOpenEditor) ?: onOpenDjStudio()
                                    }
                                    .testTag("hero_master_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(18.dp))
                                    Text("Master", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Transparent AI / Firebase status notice
        item {
            StudioNoticeBanner(
                text = stringResource(R.string.firebase_required_notice),
                isWarning = true
            )
        }

        // Quick Tools Grid (2 columns x 4 rows)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Studio Modules",
                    subtitle = "Jump straight into creation, remixing & mastering"
                )
                actions.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { action ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(82.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = action.onClick)
                                    .testTag(action.testTag),
                                color = ObsidianSurfaceVariant,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, ObsidianOutline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(action.accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = action.icon,
                                            contentDescription = action.title,
                                            tint = action.accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = action.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = action.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // All 27 Genres Quick Launcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioSectionHeader(
                    title = "Explore 27+ Genres",
                    subtitle = "Tap any style to launch the generator",
                    actionLabel = "See All",
                    onAction = { onCreateSong(null) }
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MusicGenre.entries) { genre ->
                        val accent = Color(genre.accentHex)
                        Surface(
                            color = accent.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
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
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Text(
                                    text = genre.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Studio Tracks
        item {
            StudioSectionHeader(
                title = "Your Studio Tracks",
                subtitle = "Play synth audio or open in the Mastering Lab",
                actionLabel = "My Songs",
                onAction = { onOpenLibraryTab(0) }
            )
        }

        items(songs.take(5), key = { it.id }) { song ->
            val isThisPlaying = playback.activeSong?.id == song.id && playback.isPlaying
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onPlaySong(song) },
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (isThisPlaying) CyberBlue.copy(0.6f) else ObsidianOutline
                )
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StudioAsyncImage(
                        resId = song.coverRes(),
                        contentDescription = song.title,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${song.genre().displayName} • ${song.bpm} BPM • ${song.language}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (song.isDemoTrack) "Sample Synth Track" else "Sample Draft + Synth Audio",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberBlue
                        )
                    }
                    IconButton(onClick = { onOpenEditor(song) }) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Edit and Master ${song.title}",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { onPlaySong(song) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isThisPlaying) CyberBlue else NeonPurple.copy(alpha = 0.25f))
                    ) {
                        Icon(
                            imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isThisPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
