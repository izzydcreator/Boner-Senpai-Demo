package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotCoral
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun ArcadeCard(
    modifier: Modifier = Modifier,
    borderColor: Color = OutlineSubtle,
    containerColor: Color = SurfaceCard,
    contentPadding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickableModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = clickableModifier,
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun LocalArtworkImage(
    resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: androidx.compose.ui.layout.ContentScale = androidx.compose.ui.layout.ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(resId)
    } else {
        null
    }
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun TagBadge(
    text: String,
    color: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(backgroundColor)
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(100.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Playful animated "Sperm Wasted Meter" visualizing estimated lives as tiny glowing
 * neon bean/sprout orbs gently floating and fading inside an arcade capsule.
 * Strictly playful/abstract — zero clinical or explicit visuals.
 */
@Composable
fun SproutLivesMeter(
    totalLives: Long,
    fillFraction: Float,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "sprout_meter")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "drift_phase",
    )

    val safeFill = fillFraction.coerceIn(0.06f, 1f)
    val orbCount = when {
        totalLives <= 0L -> 5
        totalLives < 300L -> 9
        totalLives < 1000L -> 13
        else -> 18
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF131122), Color(0xFF201531), Color(0xFF131D2B)),
                ),
            )
            .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp)),
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
            val w = size.width
            val h = size.height

            // Subtle arcade progress bar along the bottom edge
            val barWidth = (w - 24f) * safeFill
            drawRoundRect(
                color = Color(0x33FFFFFF),
                topLeft = Offset(12f, h - 16f),
                size = Size(w - 24f, 8f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(AcidLime, AmberGold, HotCoral)),
                topLeft = Offset(12f, h - 16f),
                size = Size(barWidth, 8f),
                cornerRadius = CornerRadius(4f, 4f),
            )

            // Playful drifting bean/sprout orbs representing fading estimate lives
            for (i in 0 until orbCount) {
                val seed = (i * 0.618f) % 1f
                val driftProgress = ((i.toFloat() / orbCount) + (phase / (2 * PI).toFloat())) % 1f
                val x = 22f + driftProgress * (w - 44f)
                val baseY = 20f + ((i * 29) % 42).toFloat()
                val bob = sin(phase + i * 1.3f) * 8f
                val y = (baseY + bob).coerceIn(16f, h - 28f)

                val fadeAlpha = (1f - driftProgress * 0.72f).coerceIn(0.18f, 0.95f)
                val orbColor = when (i % 3) {
                    0 -> AcidLime
                    1 -> HotCoral
                    else -> if (seed > 0.5f) ElectricCyan else AmberGold
                }
                val r = (7f - driftProgress * 2.5f).coerceAtLeast(3.5f)

                // Soft glow halo
                drawCircle(
                    color = orbColor.copy(alpha = fadeAlpha * 0.25f),
                    radius = r * 2.1f,
                    center = Offset(x, y),
                )
                // Bean body
                drawCircle(
                    color = orbColor.copy(alpha = fadeAlpha),
                    radius = r,
                    center = Offset(x, y),
                )
                // Tiny twin sprout leaves popping off the top
                val leafPath = Path().apply {
                    moveTo(x, y - r * 0.8f)
                    quadraticTo(x - r * 1.1f, y - r * 2.1f, x - r * 0.1f, y - r * 1.7f)
                    moveTo(x, y - r * 0.8f)
                    quadraticTo(x + r * 1.1f, y - r * 2.1f, x + r * 0.1f, y - r * 1.7f)
                }
                drawPath(
                    path = leafPath,
                    color = AcidLime.copy(alpha = fadeAlpha * 0.9f),
                    style = Stroke(width = 2f),
                )
            }
        }
    }
}

@Composable
fun RoastBanner(
    text: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("roast_banner"),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.5.dp, HotCoral.copy(alpha = 0.7f)),
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(HotCoral.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = HotCoral,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SENPAI COMMENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = HotCoral,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_roast_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss comment",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun PrivacyMicroBanner(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ElectricCyan.copy(alpha = 0.08f))
            .border(1.dp, ElectricCyan.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
        )
    }
}
