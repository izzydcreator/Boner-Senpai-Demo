package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PendingOverlap
import com.example.data.UserProfile
import com.example.engine.DateHelper
import com.example.engine.GameEngine
import com.example.ui.components.TagBadge
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeDim
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDim
import com.example.ui.theme.DarkInk
import com.example.ui.theme.HotCoral
import com.example.ui.theme.HotCoralDim
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ManualEntrySheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSubmit: (startTimeMs: Long, durationMinutes: Int, note: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val now = remember { System.currentTimeMillis() }
    var daysAgo by remember { mutableIntStateOf(0) }
    var hourOffset by remember { mutableIntStateOf(0) }
    var durationMinutes by remember { mutableIntStateOf(12) }
    var note by remember { mutableStateOf("") }
    var chosenTimeMs by remember { mutableLongStateOf(now) }

    val computedTimeMs = remember(daysAgo, hourOffset) {
        DateHelper.shiftedTimeMs(daysAgo = daysAgo, hoursAgo = hourOffset).also { chosenTimeMs = it }
    }
    val previewFormatted = remember(computedTimeMs) {
        DateHelper.formatDateTime(computedTimeMs)
    }
    val estimatedLives = GameEngine.calculateEstimatedLives(durationMinutes, profile)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceCard,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Log Offline Session",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Other time outside web tracking. Honesty earns +25 XP.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                    )
                }
                TagBadge("~$estimatedLives EST.", HotCoral, HotCoralDim)
            }

            // Date quick chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("When?", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0 to "Today", 1 to "Yesterday", 2 to "2d ago", 3 to "3d ago").forEach { (d, label) ->
                        val selected = daysAgo == d
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) AcidLimeDim else SurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) AcidLime else OutlineSubtle),
                            modifier = Modifier.clickable { daysAgo = d },
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) AcidLime else TextPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = previewFormatted,
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberGold,
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Now", 1 to "-1h", 3 to "-3h", 6 to "-6h").forEach { (h, label) ->
                        val selected = hourOffset == h
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) AmberGoldDim else SurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) AmberGold else OutlineSubtle),
                            modifier = Modifier.clickable { hourOffset = h },
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) AmberGold else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            // Duration slider + chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Duration", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        text = "$durationMinutes min",
                        style = MaterialTheme.typography.titleLarge,
                        color = AcidLime,
                    )
                }
                Slider(
                    value = durationMinutes.toFloat(),
                    onValueChange = { durationMinutes = it.toInt().coerceIn(1, 90) },
                    valueRange = 1f..90f,
                    colors = SliderDefaults.colors(
                        thumbColor = AcidLime,
                        activeTrackColor = AcidLime,
                        inactiveTrackColor = SurfaceElevated,
                    ),
                    modifier = Modifier.testTag("manual_duration_slider"),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 25, 40).forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (durationMinutes == preset) AcidLimeDim else SurfaceElevated,
                            border = BorderStroke(1.dp, if (durationMinutes == preset) AcidLime else OutlineSubtle),
                            modifier = Modifier.clickable { durationMinutes = preset },
                        ) {
                            Text(
                                text = "${preset}m",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (durationMinutes == preset) AcidLime else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            // Optional note
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(80) },
                label = { Text("Optional context tag (stays local)") },
                placeholder = { Text("e.g., Boredom boss fight, late night...") },
                singleLine = true,
                colors = arcadeTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_note_input"),
            )

            // Playful disclaimer preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceElevated)
                    .padding(12.dp),
            ) {
                Text(
                    text = "Logging resets your clean streak to 0 days and adds ~$estimatedLives playful estimate lives. You'll get a cheeky comment right after.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }

            Button(
                onClick = { onSubmit(chosenTimeMs, durationMinutes, note) },
                colors = ButtonDefaults.buttonColors(containerColor = HotCoral, contentColor = DarkInk),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_manual_session_button"),
            ) {
                Text("Log Session & Get Roasted", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun OverlapPromptDialog(
    overlap: PendingOverlap,
    onMerge: () -> Unit,
    onKeepSeparate: () -> Unit,
    onCancel: () -> Unit,
) {
    val existingTime = remember(overlap.existing.startTimeMs) {
        DateHelper.formatShortDateTime(overlap.existing.startTimeMs)
    }

    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = SurfaceCard,
        icon = {
            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AmberGold, modifier = Modifier.size(32.dp))
        },
        title = {
            Text(
                text = "Overlap detected — merge or keep separate?",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "This entry overlaps with an existing session:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceElevated)
                        .padding(12.dp),
                ) {
                    Column {
                        Text(overlap.existing.label, style = MaterialTheme.typography.titleMedium, color = AcidLime)
                        Text(
                            "$existingTime • ${overlap.existing.durationMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onMerge,
                colors = ButtonDefaults.buttonColors(containerColor = AcidLime, contentColor = DarkInk),
                modifier = Modifier.testTag("overlap_merge_button"),
            ) {
                Icon(Icons.Rounded.MergeType, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Merge", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onCancel) {
                    Text("Cancel", color = TextMuted)
                }
                OutlinedButton(
                    onClick = onKeepSeparate,
                    border = BorderStroke(1.dp, HotCoral.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("overlap_separate_button"),
                ) {
                    Text("Keep Separate", color = HotCoral)
                }
            }
        },
    )
}
