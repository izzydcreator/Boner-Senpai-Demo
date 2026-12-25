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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SessionSource
import com.example.data.TrackedSession
import com.example.engine.DateHelper
import com.example.ui.components.ArcadeCard
import com.example.ui.components.TagBadge
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeDim
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanDim
import com.example.ui.theme.HotCoral
import com.example.ui.theme.HotCoralDim
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HistoryScreen(
    sessions: List<TrackedSession>,
    activeFilter: SessionSource?,
    onFilterChange: (SessionSource?) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onOpenManualLog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { DateHelper.todayKey() }
    var visibleMonth by remember { mutableStateOf(today.year to today.monthZeroBased) }
    var selectedDate by remember { mutableStateOf<DateHelper.DayKey?>(null) }

    val sessionDateCounts = remember(sessions) {
        sessions.groupingBy { DateHelper.dayKeyOf(it.startTimeMs) }.eachCount()
    }

    val filteredSessions = remember(sessions, activeFilter, selectedDate) {
        sessions.filter { session ->
            val matchesSource = activeFilter == null || session.source == activeFilter
            val date = DateHelper.dayKeyOf(session.startTimeMs)
            val matchesDate = selectedDate == null || date == selectedDate
            matchesSource && matchesDate
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("history_list"),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "History & Calendar",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "Domain + timestamp only. Tap any day to filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
            }
        }

        // Interactive Monthly Calendar Card
        item {
            ArcadeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = {
                        visibleMonth = DateHelper.shiftMonth(visibleMonth.first, visibleMonth.second, -1)
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month", tint = TextPrimary)
                    }
                    Text(
                        text = DateHelper.formatMonthYear(visibleMonth.first, visibleMonth.second),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    IconButton(onClick = {
                        visibleMonth = DateHelper.shiftMonth(visibleMonth.first, visibleMonth.second, 1)
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month", tint = TextPrimary)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { dow ->
                        Text(
                            text = dow,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                val leadingBlanks = DateHelper.firstDayOfMonthOffsetMonday(visibleMonth.first, visibleMonth.second)
                val totalDays = DateHelper.daysInMonth(visibleMonth.first, visibleMonth.second)
                val cells = leadingBlanks + totalDays
                val rows = (cells + 6) / 7

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - leadingBlanks + 1
                                if (dayNum in 1..totalDays) {
                                    val date = DateHelper.DayKey(visibleMonth.first, visibleMonth.second, dayNum)
                                    val count = sessionDateCounts[date] ?: 0
                                    val isSelected = selectedDate == date
                                    val isToday = date == today
                                    val isFuture = date > today

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isSelected -> AcidLimeDim
                                                    count > 0 -> HotCoralDim
                                                    else -> SurfaceElevated.copy(alpha = if (isFuture) 0.35f else 0.7f)
                                                },
                                            )
                                            .border(
                                                width = if (isToday || isSelected) 1.5.dp else 0.dp,
                                                color = when {
                                                    isSelected -> AcidLime
                                                    isToday -> ElectricCyan
                                                    else -> androidx.compose.ui.graphics.Color.Transparent
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                            )
                                            .clickable {
                                                selectedDate = if (selectedDate == date) null else date
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = when {
                                                    count > 0 -> HotCoral
                                                    isFuture -> TextMuted
                                                    else -> TextPrimary
                                                },
                                            )
                                            if (count > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(HotCoral),
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LegendDot("Logged day", HotCoral)
                        LegendDot("Today", ElectricCyan)
                    }
                    if (selectedDate != null) {
                        TextButton(onClick = { selectedDate = null }) {
                            Text("Clear day", color = AcidLime)
                        }
                    }
                }
            }
        }

        // Source Filter Row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChipPill("All (${sessions.size})", activeFilter == null) { onFilterChange(null) }
                FilterChipPill("Offline", activeFilter == SessionSource.MANUAL) { onFilterChange(SessionSource.MANUAL) }
                FilterChipPill("Extension", activeFilter == SessionSource.EXTENSION) { onFilterChange(SessionSource.EXTENSION) }
            }
        }

        if (filteredSessions.isEmpty()) {
            item {
                ArcadeCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = AcidLime,
                            modifier = Modifier.size(38.dp),
                        )
                        Text(
                            text = if (selectedDate != null) "Clean day! Zero entries." else "No sessions logged yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Import JSON from the MV3 Extension tab or log an offline session manually.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                        )
                        TextButton(onClick = onOpenManualLog) {
                            Text("Log Offline Session", color = AcidLime, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(filteredSessions, key = { it.id }) { session ->
                SessionLogCard(
                    session = session,
                    formattedTime = DateHelper.formatDateTime(session.startTimeMs),
                    onDelete = { onDeleteSession(session.id) },
                )
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = if (selected) AcidLimeDim else SurfaceElevated,
        border = BorderStroke(1.dp, if (selected) AcidLime else OutlineSubtle),
        onClick = onClick,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) AcidLime else TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun SessionLogCard(
    session: TrackedSession,
    formattedTime: String,
    onDelete: () -> Unit,
) {
    val isExt = session.source == SessionSource.EXTENSION
    val accent = if (isExt) ElectricCyan else HotCoral
    val dim = if (isExt) ElectricCyanDim else HotCoralDim

    ArcadeCard(borderColor = accent.copy(alpha = 0.3f), contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(dim),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isExt) Icons.Rounded.Extension else Icons.Rounded.TouchApp,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = session.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    if (session.isDemo) {
                        TagBadge("DEMO", AcidLime, AcidLimeDim)
                    }
                }
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagBadge("${session.durationMinutes} min", accent, dim)
                    TagBadge("~${session.estimatedLives} est.", AcidLime, AcidLimeDim)
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_session_${session.id}"),
            ) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete session",
                    tint = TextMuted,
                )
            }
        }
        if (session.cheekyComment.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "“${session.cheekyComment}”",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceElevated)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }
}
