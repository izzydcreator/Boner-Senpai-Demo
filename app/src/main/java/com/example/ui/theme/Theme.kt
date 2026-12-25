package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorTokenHighest = androidx.compose.ui.graphics.Color(0xFF302B4B)

private val NeoArcadeColorScheme = darkColorScheme(
    primary = AcidLime,
    onPrimary = DarkInk,
    primaryContainer = AcidLimeDim,
    onPrimaryContainer = AcidLime,
    secondary = HotCoral,
    onSecondary = DarkInk,
    secondaryContainer = HotCoralDim,
    onSecondaryContainer = HotCoral,
    tertiary = AmberGold,
    onTertiary = DarkInk,
    tertiaryContainer = AmberGoldDim,
    onTertiaryContainer = AmberGold,
    background = VoidBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidBg,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = ColorTokenHighest,
    outline = OutlineStrong,
    outlineVariant = OutlineSubtle,
    error = HotCoral,
    onError = DarkInk,
    errorContainer = HotCoralDim,
    onErrorContainer = HotCoral,
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun BonerSenpaiTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = NeoArcadeColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
