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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SubscriptionPlan
import com.example.data.UserProfileState
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioNoticeBanner
import com.example.ui.components.StudioSectionHeader
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.MeterGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    profile: UserProfileState,
    songsCount: Int,
    downloadsCount: Int,
    onUpdateProfile: (String, String, String, String) -> Unit,
    onUpdateToggles: (Boolean, Boolean) -> Unit,
    onConfirmPlan: (SubscriptionPlan) -> Unit,
    onOpenAdmin: () -> Unit
) {
    var name by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var handle by remember(profile.artistHandle) { mutableStateOf(profile.artistHandle) }
    var language by remember(profile.defaultLanguage) { mutableStateOf(profile.defaultLanguage) }
    var pendingPlan by remember { mutableStateOf<SubscriptionPlan?>(null) }

    pendingPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { pendingPlan = null },
            containerColor = ObsidianSurfaceHigh,
            title = { Text("Confirm Plan Change (Demo)", color = TextPrimary) },
            text = {
                Text(
                    "Activate ${plan.title} (${plan.priceLabel})?\n\nThis will add +${plan.creditsIncluded} local studio credits.\n\nNo real payment or billing is charged in local studio mode.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                NeonPrimaryButton(
                    text = "Confirm Plan",
                    onClick = {
                        onConfirmPlan(plan)
                        pendingPlan = null
                    },
                    modifier = Modifier.height(48.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { pendingPlan = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyberBlue,
        unfocusedBorderColor = ObsidianOutline,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedContainerColor = ObsidianBg,
        unfocusedContainerColor = ObsidianBg
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Creator Profile", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
            Text("Credits, subscription plans, settings & admin panel", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }

        // Profile Hero Card
        item {
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, NeonPurple.copy(0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(NeonPurple, CyberBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(profile.displayName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(profile.artistHandle, style = MaterialTheme.typography.labelSmall, color = CyberBlue)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("$songsCount Songs", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("•", color = TextSecondary)
                            Text("$downloadsCount Exports", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = CyberBlue, modifier = Modifier.size(18.dp))
                            Text("${profile.credits}", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        }
                        Text("credits", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }

        item {
            StudioNoticeBanner(
                text = "Local Studio Mode: Google Sign-In, cloud sync, and server billing require enabling Firebase & payment provider keys."
            )
        }

        // Subscription Plans
        item {
            StudioSectionHeader(
                title = "Subscription Plans",
                subtitle = "Transparent pricing — confirmation always required"
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SubscriptionPlan.entries.forEach { plan ->
                    val isActive = profile.activePlanId == plan.id
                    Surface(
                        color = if (isActive) NeonPurple.copy(0.16f) else ObsidianSurfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, if (isActive) CyberBlue else ObsidianOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { pendingPlan = plan }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(plan.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    if (isActive) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = MeterGreen, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(plan.perks, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(plan.priceLabel, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CyberBlue)
                                Text("+${plan.creditsIncluded} cr", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                            }
                        }
                    }
                }
            }
        }

        // Account Settings
        item {
            Surface(
                color = ObsidianSurfaceVariant,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSectionHeader(title = "Account Settings")
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Creator Name") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                    OutlinedTextField(value = handle, onValueChange = { handle = it }, label = { Text("Artist Handle") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors)
                    OutlinedTextField(value = language, onValueChange = { language = it }, label = { Text("Default Language") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors)

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Auto-Master New Tracks", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Apply balanced EQ & peak limiter automatically", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = profile.autoMasterEnabled,
                            onCheckedChange = { onUpdateToggles(it, profile.neonGlowEnabled) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonPurple)
                        )
                    }

                    NeonPrimaryButton(
                        text = "Save Profile",
                        onClick = { onUpdateProfile(name, handle, language, profile.audioQuality) },
                        icon = { Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Admin Dashboard Entry
        item {
            OutlinedButton(
                onClick = onOpenAdmin,
                border = BorderStroke(1.2.dp, ElectricMagenta.copy(0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("open_admin_dashboard_btn")
            ) {
                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = ElectricMagenta, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("Open Admin Dashboard & API Status", color = Color.White, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
