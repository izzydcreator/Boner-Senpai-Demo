package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.BadgeState
import com.example.data.DashboardMetrics
import com.example.ui.components.ArcadeCard
import com.example.ui.components.TagBadge
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeDim
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldDim
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotCoral
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BadgesScreen(
    metrics: DashboardMetrics,
    modifier: Modifier = Modifier,
) {
    val unlockedCount = metrics.badges.count { it.unlocked }
    val rows = metrics.badges.chunked(2)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("badges_list"),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Badges & XP",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "Collect cheeky achievements. Purely for fun and arcade bragging rights.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
            }
        }

        item {
            ArcadeCard(borderColor = AmberGold.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(AmberGoldDim)
                            .border(1.5.dp, AmberGold, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberGold, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LVL ${metrics.level} • ${metrics.levelTitle}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = "$unlockedCount / ${metrics.badges.size} badges unlocked • ${metrics.totalXp} XP",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { (unlockedCount.toFloat() / metrics.badges.size.coerceAtLeast(1)).coerceIn(0.03f, 1f) },
                    color = AmberGold,
                    trackColor = SurfaceElevated,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                )
            }
        }

        rows.forEach { pair ->
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { badge ->
                        BadgeTile(badge = badge, modifier = Modifier.weight(1f))
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeTile(
    badge: BadgeState,
    modifier: Modifier = Modifier,
) {
    val accent = when {
        !badge.unlocked -> TextMuted
        badge.xpReward >= 150 -> AmberGold
        badge.xpReward >= 80 -> ElectricCyan
        else -> AcidLime
    }

    ArcadeCard(
        modifier = modifier,
        borderColor = if (badge.unlocked) accent.copy(alpha = 0.55f) else OutlineSubtle,
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (badge.unlocked) accent.copy(alpha = 0.16f) else SurfaceElevated),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = badgeIconFor(badge.iconKey),
                    contentDescription = null,
                    tint = if (badge.unlocked) accent else TextMuted,
                    modifier = Modifier.size(22.dp),
                )
            }
            TagBadge(
                text = "+${badge.xpReward} XP",
                color = if (badge.unlocked) AcidLime else TextMuted,
                backgroundColor = if (badge.unlocked) AcidLimeDim else SurfaceElevated,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = badge.title,
            style = MaterialTheme.typography.titleMedium,
            color = if (badge.unlocked) TextPrimary else TextSecondary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = badge.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
        )
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { badge.progressFraction.coerceIn(0f, 1f) },
            color = if (badge.unlocked) accent else HotCoral.copy(alpha = 0.6f),
            trackColor = SurfaceElevated,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (badge.unlocked) "Unlocked!" else badge.progressLabel,
            style = MaterialTheme.typography.labelSmall,
            color = if (badge.unlocked) accent else TextMuted,
        )
    }
}

private fun badgeIconFor(key: String): ImageVector = when (key) {
    "bolt" -> Icons.Rounded.Bolt
    "edit" -> Icons.Rounded.EditNote
    "hub" -> Icons.Rounded.Hub
    "flame" -> Icons.Rounded.LocalFireDepartment
    "crown" -> Icons.Rounded.EmojiEvents
    "shield" -> Icons.Rounded.Shield
    "star" -> Icons.Rounded.Star
    "moon" -> Icons.Rounded.Bedtime
    "layers" -> Icons.Rounded.Layers
    "globe" -> Icons.Rounded.Public
    "timer" -> Icons.Rounded.Timer
    "lock" -> Icons.Rounded.Lock
    else -> Icons.Rounded.AutoAwesome
}
