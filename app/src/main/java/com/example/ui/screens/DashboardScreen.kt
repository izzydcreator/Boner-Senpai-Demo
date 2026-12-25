package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DarkQuote
import com.example.data.DashboardMetrics
import com.example.data.UserProfile
import com.example.engine.GameEngine
import com.example.ui.components.ArcadeCard
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.SproutLivesMeter
import com.example.ui.components.TagBadge
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeDim
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDim
import com.example.ui.theme.DarkInk
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanDim
import com.example.ui.theme.HotCoral
import com.example.ui.theme.HotCoralDim
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBg

@Composable
fun DashboardScreen(
    profile: UserProfile,
    metrics: DashboardMetrics,
    activeQuote: DarkQuote?,
    onRotateQuote: () -> Unit,
    onToggleQuotePreview: (Boolean) -> Unit,
    onOpenManualLog: () -> Unit,
    onOpenExtensionBridge: () -> Unit,
    onOpenBadges: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, AcidLime.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                ) {
                    LocalArtworkImage(
                        resId = R.drawable.app_icon_senpai_1798233829001,
                        contentDescription = stringResource(R.string.cd_app_mascot),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (profile.name.isNotBlank()) "Yo, ${profile.name}" else stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = AcidLimeDim,
                    border = BorderStroke(1.dp, AcidLime.copy(alpha = 0.6f)),
                    onClick = onOpenBadges,
                    modifier = Modifier.testTag("level_chip_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            Icons.Rounded.EmojiEvents,
                            contentDescription = "Open badges",
                            tint = AcidLime,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "LVL ${metrics.level}",
                            style = MaterialTheme.typography.labelLarge,
                            color = AcidLime,
                        )
                    }
                }
            }
        }

        // Hero Streak + XP Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1F2719), Color(0xFF1C182E), Color(0xFF28172B)),
                        ),
                    )
                    .border(1.dp, AcidLime.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            TagBadge("CLEAN STREAK", AcidLime, AcidLimeDim)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "${metrics.currentStreakDays}",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = TextPrimary,
                                    modifier = Modifier.testTag("streak_count_text"),
                                )
                                Text(
                                    text = if (metrics.currentStreakDays == 1) "day" else "days",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = AcidLime,
                                    modifier = Modifier.padding(bottom = 8.dp),
                                )
                            }
                            Text(
                                text = metrics.levelTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextSecondary,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, AmberGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
                        ) {
                            LocalArtworkImage(
                                resId = R.drawable.img_clean_streak_1798233829795,
                                contentDescription = stringResource(R.string.cd_clean_streak_trophy),
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    // XP bar
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "XP Progress • ${metrics.totalXp} XP total",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                            Text(
                                text = "${metrics.xpIntoLevel}/${metrics.xpForNextLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AcidLime,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (metrics.xpIntoLevel.toFloat() / metrics.xpForNextLevel.toFloat()).coerceIn(0f, 1f) },
                            color = AcidLime,
                            trackColor = SurfaceElevated,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp)),
                        )
                    }
                }
            }
        }

        // Sperm Wasted Meter (Playful Estimated Lives)
        item {
            val comp = metrics.comparison
            val meterFill = if (metrics.totalEstimatedLives <= 0L) {
                0.08f
            } else {
                val target = comp?.region?.population?.coerceAtLeast(100L) ?: 825L
                (metrics.totalEstimatedLives.toFloat() / target.toFloat()).coerceIn(0.12f, 1f)
            }

            ArcadeCard(borderColor = HotCoral.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Sperm Wasted Meter",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    TagBadge("ESTIMATE ONLY", HotCoral, HotCoralDim)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "~${GameEngine.formatCompactNumber(metrics.totalEstimatedLives)}",
                        style = MaterialTheme.typography.displayMedium,
                        color = HotCoral,
                        modifier = Modifier.testTag("lives_wasted_text"),
                    )
                    Text(
                        text = "estimated lives",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                SproutLivesMeter(
                    totalLives = metrics.totalEstimatedLives,
                    fillFraction = meterFill,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Base ${profile.baseLivesPerSession}/session, +${profile.extraPer10MinPercent}% per extra 10 min (cap ${profile.sessionLivesCap}). ${stringResource(R.string.estimate_disclaimer)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
            }
        }

        // 2x2 Quick Stats Bento Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBentoCard(
                        title = "Best Streak",
                        value = "${metrics.bestStreakDays}d",
                        accent = AcidLime,
                        icon = Icons.Rounded.LocalFireDepartment,
                        modifier = Modifier.weight(1f),
                    )
                    StatBentoCard(
                        title = "Sessions",
                        value = "${metrics.totalSessions}",
                        accent = ElectricCyan,
                        icon = Icons.Rounded.AutoAwesome,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBentoCard(
                        title = "Tracked Time",
                        value = GameEngine.formatDuration(metrics.totalMinutes),
                        accent = AmberGold,
                        icon = Icons.Rounded.Schedule,
                        modifier = Modifier.weight(1f),
                    )
                    StatBentoCard(
                        title = "Web / Offline",
                        value = "${metrics.extensionSessions} / ${metrics.manualSessions}",
                        accent = HotCoral,
                        icon = Icons.Rounded.Extension,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Population Equivalent Card
        item {
            val comp = metrics.comparison
            if (comp != null) {
                ArcadeCard(borderColor = AmberGold.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Public, contentDescription = null, tint = AmberGold, modifier = Modifier.size(22.dp))
                        Text(
                            text = "Population Equivalent",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        TagBadge("ARCADE MATH", AmberGold, AmberGoldDim)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${GameEngine.formatPercent(comp.percentOfRegion)} of ${comp.region.name}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AmberGold,
                        modifier = Modifier.testTag("population_comparison_text"),
                    )
                    Text(
                        text = "${GameEngine.formatCompactNumber(comp.region.population)} pop. • ${comp.region.vibeNote}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (comp.percentOfRegion / 100.0).toFloat().coerceIn(0.03f, 1f) },
                        color = AmberGold,
                        trackColor = SurfaceElevated,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceElevated)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Lagos, Nigeria (~16M)",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${GameEngine.formatPercent(comp.lagosPercent)} est.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                        )
                    }
                }
            }
        }

        // Dark Quote Vault Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        1.dp,
                        if (metrics.quotesUnlocked) AmberGold.copy(alpha = 0.55f) else OutlineSubtle,
                        RoundedCornerShape(24.dp),
                    ),
            ) {
                LocalArtworkImage(
                    resId = R.drawable.img_quote_vault_1798233832137,
                    contentDescription = stringResource(R.string.cd_quote_vault_art),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(VoidBg.copy(alpha = 0.35f), VoidBg.copy(alpha = 0.92f)),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TagBadge(
                            text = when {
                                activeQuote?.isSimulationPreview == true -> "SIMULATION PREVIEW"
                                metrics.quotesUnlocked -> "DARK QUOTE VAULT • OPEN"
                                else -> "LOCKED • ${metrics.daysUntilQuoteUnlock}D LEFT"
                            },
                            color = if (metrics.quotesUnlocked) AmberGold else TextSecondary,
                            backgroundColor = if (metrics.quotesUnlocked) AmberGoldDim else SurfaceElevated,
                        )
                        if (metrics.quotesUnlocked) {
                            Surface(
                                shape = CircleShape,
                                color = SurfaceElevated.copy(alpha = 0.9f),
                                onClick = onRotateQuote,
                                modifier = Modifier.testTag("rotate_quote_button"),
                            ) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Refresh,
                                        contentDescription = "Next dark quote",
                                        tint = AmberGold,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (metrics.quotesUnlocked && activeQuote != null) {
                        Text(
                            text = "“${activeQuote.text}”",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            modifier = Modifier.testTag("active_quote_text"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Featuring ${activeQuote.regionName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                            )
                            if (activeQuote.isSimulationPreview) {
                                TextButton(onClick = { onToggleQuotePreview(false) }) {
                                    Text("Re-lock preview", color = TextMuted)
                                }
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = TextSecondary)
                            Text(
                                text = "Hit a 7-day clean streak to unlock absurd population-comparison quotes.",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (metrics.currentStreakDays / 7f).coerceIn(0.05f, 1f) },
                            color = AmberGold,
                            trackColor = SurfaceElevated,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                        OutlinedButton(
                            onClick = { onToggleQuotePreview(true) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("preview_quotes_button"),
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Preview Vault (Simulation)", color = AmberGold)
                        }
                    }
                }
            }
        }

        // Quick Actions Footer Card
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onOpenManualLog,
                    colors = ButtonDefaults.buttonColors(containerColor = HotCoral, contentColor = DarkInk),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("dashboard_log_manual_button"),
                ) {
                    Text("Log Offline", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenExtensionBridge,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("dashboard_extension_button"),
                ) {
                    Icon(Icons.Rounded.Extension, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("MV3 Bridge", color = ElectricCyan)
                }
            }
        }
    }
}

@Composable
private fun StatBentoCard(
    title: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    ArcadeCard(
        modifier = modifier,
        contentPadding = 16.dp,
        borderColor = accent.copy(alpha = 0.25f),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
        )
    }
}
