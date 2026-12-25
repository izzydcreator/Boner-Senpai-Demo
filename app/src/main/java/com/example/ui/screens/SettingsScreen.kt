package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HobbyCatalog
import com.example.data.UserProfile
import com.example.ui.components.ArcadeCard
import com.example.ui.components.PrivacyMicroBanner
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeDim
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DarkInk
import com.example.ui.theme.HotCoral
import com.example.ui.theme.HotCoralDim
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    profile: UserProfile,
    domains: List<String>,
    onSaveProfile: ((UserProfile) -> UserProfile) -> Unit,
    onAddDomain: (String) -> Unit,
    onRemoveDomain: (String) -> Unit,
    onResetDefaultDomains: () -> Unit,
    onLoadDemoData: () -> Unit,
    onClearDemoData: () -> Unit,
    onResetAllData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var city by remember(profile.city) { mutableStateOf(profile.city) }
    var cityPop by remember(profile.cityPopulation) { mutableStateOf(profile.cityPopulation.toString()) }
    var baseLives by remember(profile.baseLivesPerSession) { mutableStateOf(profile.baseLivesPerSession.toString()) }
    var extraPct by remember(profile.extraPer10MinPercent) { mutableStateOf(profile.extraPer10MinPercent.toString()) }
    var sessionCap by remember(profile.sessionLivesCap) { mutableStateOf(profile.sessionLivesCap.toString()) }
    var newDomain by remember { mutableStateOf("") }
    var showResetDialog by remember { mutableStateOf(false) }

    val draftFollowUps = remember(profile.followUpAnswers) {
        mutableStateMapOf<String, String>().apply { putAll(profile.followUpAnswers) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_list"),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Settings", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Text("Everything stays local on your device. Edit or wipe anytime.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
        }

        // Profile & Personalization
        item {
            ArcadeCard {
                Text("Profile & City", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(30) },
                    label = { Text("Nickname / Name") },
                    singleLine = true,
                    colors = arcadeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it.take(32) },
                        label = { Text("Your City") },
                        singleLine = true,
                        colors = arcadeTextFieldColors(),
                        modifier = Modifier.weight(1.2f),
                    )
                    OutlinedTextField(
                        value = cityPop,
                        onValueChange = { cityPop = it.filter { ch -> ch.isDigit() }.take(9) },
                        label = { Text("Population") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = arcadeTextFieldColors(),
                        modifier = Modifier.weight(0.9f),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Personalized Roasts", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Use hobbies & answers for cheeky comments.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }
                    Switch(
                        checked = profile.consentPersonalization,
                        onCheckedChange = { checked -> onSaveProfile { it.copy(consentPersonalization = checked) } },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkInk,
                            checkedTrackColor = AcidLime,
                        ),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Hobbies", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HobbyCatalog.presets.forEach { preset ->
                        val active = preset.id in profile.hobbies
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) AcidLimeDim else SurfaceElevated,
                            border = BorderStroke(1.dp, if (active) AcidLime else OutlineSubtle),
                            modifier = Modifier.clickable {
                                onSaveProfile { current ->
                                    val updated = if (active) current.hobbies - preset.id else current.hobbies + preset.id
                                    current.copy(hobbies = updated)
                                }
                            },
                        ) {
                            Text(
                                text = "${preset.emoji} ${preset.label}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) AcidLime else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
                if (profile.consentPersonalization && profile.hobbies.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    profile.hobbies.mapNotNull { HobbyCatalog.byId(it) }.forEach { preset ->
                        OutlinedTextField(
                            value = draftFollowUps[preset.id] ?: "",
                            onValueChange = { draftFollowUps[preset.id] = it.take(60) },
                            label = { Text("${preset.emoji} ${preset.followUpQuestion}") },
                            singleLine = true,
                            colors = arcadeTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        onSaveProfile { current ->
                            current.copy(
                                name = name.trim(),
                                city = city.trim(),
                                cityPopulation = cityPop.toLongOrNull()?.takeIf { it > 0 } ?: 250_000L,
                                followUpAnswers = draftFollowUps.filterValues { it.isNotBlank() }.toMap(),
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AcidLime, contentColor = DarkInk),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_profile_button"),
                ) {
                    Text("Save Profile", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Estimate Rules
        item {
            ArcadeCard {
                Text("Estimate Rules (Playful Math)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(stringResource(R.string.estimate_disclaimer), style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = baseLives,
                        onValueChange = { baseLives = it.filter { ch -> ch.isDigit() }.take(5) },
                        label = { Text("Base/sess") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = arcadeTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = extraPct,
                        onValueChange = { extraPct = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("+%/10m") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = arcadeTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = sessionCap,
                        onValueChange = { sessionCap = it.filter { ch -> ch.isDigit() }.take(5) },
                        label = { Text("Cap") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = arcadeTextFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        onSaveProfile { current ->
                            current.copy(
                                baseLivesPerSession = baseLives.toIntOrNull()?.coerceIn(10, 10_000) ?: 100,
                                extraPer10MinPercent = extraPct.toIntOrNull()?.coerceIn(0, 200) ?: 50,
                                sessionLivesCap = sessionCap.toIntOrNull()?.coerceIn(100, 50_000) ?: 500,
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text("Apply Estimate Rules", color = AmberGold)
                }
            }
        }

        // Editable Adult Domain List
        item {
            ArcadeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Adult Domain List", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    IconButton(onClick = onResetDefaultDomains) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset default domains", tint = TextMuted)
                    }
                }
                Text(
                    "Pre-seeded locally. Syncs directly into the MV3 Extension code viewer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newDomain,
                        onValueChange = { newDomain = it.take(64) },
                        label = { Text("Add domain (e.g., site.com)") },
                        singleLine = true,
                        colors = arcadeTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_domain_input"),
                    )
                    IconButton(
                        onClick = {
                            if (newDomain.isNotBlank()) {
                                onAddDomain(newDomain)
                                newDomain = ""
                            }
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AcidLimeDim)
                            .testTag("add_domain_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add domain", tint = AcidLime)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    domains.forEach { domain ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, OutlineSubtle),
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = domain,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                )
                                IconButton(
                                    onClick = { onRemoveDomain(domain) },
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Remove $domain",
                                        tint = HotCoral,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Optional Sandbox Demo Helper
        item {
            ArcadeCard {
                Text("Optional Demo Mode", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Load 3 clearly-labeled DEMO sample sessions to immediately test a 7-day clean streak, Dark Quotes, and calendar dots.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onLoadDemoData,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AcidLime.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("load_demo_button"),
                    ) {
                        Text("Load Demo 7d", color = AcidLime)
                    }
                    OutlinedButton(
                        onClick = onClearDemoData,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OutlineSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text("Clear Demo", color = TextSecondary)
                    }
                }
            }
        }

        // Privacy + Wipe Data
        item {
            PrivacyMicroBanner(stringResource(R.string.privacy_note_short))
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = HotCoralDim, contentColor = HotCoral),
                border = BorderStroke(1.dp, HotCoral.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("reset_all_data_button"),
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset All Local Data", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Wipe all local data?", color = TextPrimary) },
            text = {
                Text(
                    "This deletes your profile, streaks, history logs, quote history, and custom domains from this device.",
                    color = TextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HotCoral, contentColor = DarkInk),
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text("Wipe Everything", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
        )
    }
}
