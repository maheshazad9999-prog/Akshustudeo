package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pending
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GenerationJobEntity
import com.example.data.PaymentLogEntity
import com.example.data.SongEntity
import com.example.data.UserProfileState
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.MeterAmber
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.MeterRed
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminDashboardScreen(
    profile: UserProfileState,
    songs: List<SongEntity>,
    jobs: List<GenerationJobEntity>,
    payments: List<PaymentLogEntity>,
    onBack: () -> Unit,
    onAdjustCredits: (Int) -> Unit,
    onSetModerationFlag: (Long, String) -> Unit
) {
    BackHandler { onBack() }

    val completedJobs = jobs.count { it.status == "COMPLETED" }
    val failedJobs = jobs.count { it.status == "FAILED" }
    val flaggedSongs = songs.count { it.moderationFlag != "APPROVED" }

    val integrations = listOf(
        Triple("Room SQLite Database", "Connected (On-Device)", true),
        Triple("Synth Audio + DSP Mastering", "Connected (On-Device)", true),
        Triple("WAV Audio Exporter", "Connected (44.1kHz PCM)", true),
        Triple("Firebase AI Logic (Gemini)", "Disabled — Enable Firebase in AI Studio", false),
        Triple("Firebase Auth & Cloud Sync", "Disabled — Enable Firebase in AI Studio", false),
        Triple("Server Music Vocals / FFmpeg MP3", "Not Configured (needs backend URL)", false),
        Triple("Payment Gateway (Razorpay/Stripe)", "Demo Billing Only (needs server keys)", false)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column {
                    Text("Admin Dashboard", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text("Analytics, credits, API integrations & moderation", style = MaterialTheme.typography.bodySmall, color = ElectricMagenta)
                }
            }
        }

        // KPI Stats Grid
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatCard("Total Songs", "${songs.size}", CyberBlue, Modifier.weight(1f))
                AdminStatCard("Jobs Done", "$completedJobs", MeterGreen, Modifier.weight(1f))
                AdminStatCard("Errors", "$failedJobs", MeterRed, Modifier.weight(1f))
                AdminStatCard("Flagged", "$flaggedSongs", MeterAmber, Modifier.weight(1f))
            }
        }

        // Usage Analytics Bar Chart
        item {
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(title = "Songs by Genre Category")
                    val counts = songs.groupingBy { it.genre().category }.eachCount()
                        .entries.sortedByDescending { it.value }.take(6)
                    val maxVal = (counts.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    ) {
                        val barCount = counts.size.coerceAtLeast(1)
                        val barW = size.width / (barCount * 1.8f)
                        val step = size.width / barCount
                        counts.forEachIndexed { i, entry ->
                            val ratio = entry.value.toFloat() / maxVal
                            val h = (size.height * ratio).coerceAtLeast(12f)
                            val x = i * step + (step - barW) / 2f
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(CyberBlue, NeonPurple)),
                                topLeft = Offset(x, size.height - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        counts.forEach { (cat, cnt) ->
                            Text("$cat ($cnt)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
        }

        // Manage Credits
        item {
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, NeonPurple.copy(0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Local Credit Control", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Current balance: ${profile.credits} credits", style = MaterialTheme.typography.bodySmall, color = CyberBlue)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onAdjustCredits((profile.credits - 10).coerceAtLeast(0)) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Remove 10 credits", tint = MeterRed)
                        }
                        IconButton(onClick = { onAdjustCredits(profile.credits + 25) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add 25 credits", tint = MeterGreen)
                        }
                    }
                }
            }
        }

        // API & Backend Integration Status
        item {
            StudioSectionHeader(
                title = "API & Backend Integrations",
                subtitle = "Clear setup checklist of connected vs missing services"
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                integrations.forEach { (name, status, ok) ->
                    Surface(
                        color = ObsidianSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (ok) MeterGreen.copy(0.4f) else MeterAmber.copy(0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Pending,
                                contentDescription = null,
                                tint = if (ok) MeterGreen else MeterAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(status, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        // Demo Payment Logs
        if (payments.isNotEmpty()) {
            item {
                StudioSectionHeader(title = "Demo Billing History")
            }
            items(payments, key = { it.id }) { pay ->
                Surface(
                    color = ObsidianSurfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${pay.planId.uppercase()} (+${pay.creditsAdded} cr)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("${pay.amountLabel} • ${pay.status}", style = MaterialTheme.typography.labelSmall, color = MeterGreen)
                    }
                }
            }
        }

        // Content Moderation
        item {
            StudioSectionHeader(title = "Content Moderation", subtitle = "Approve or flag tracks locally")
        }
        items(songs, key = { it.id }) { song ->
            val flagged = song.moderationFlag != "APPROVED"
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (flagged) MeterRed.copy(0.5f) else ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(song.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
                        Text(song.moderationFlag, style = MaterialTheme.typography.labelSmall, color = if (flagged) MeterRed else MeterGreen)
                    }
                    TextButton(onClick = {
                        onSetModerationFlag(song.id, if (flagged) "APPROVED" else "FLAGGED")
                    }) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, tint = if (flagged) MeterGreen else MeterAmber, modifier = Modifier.size(16.dp))
                        Text(if (flagged) "Approve" else "Flag", color = if (flagged) MeterGreen else MeterAmber)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = ObsidianSurfaceVariant,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(0.45f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
