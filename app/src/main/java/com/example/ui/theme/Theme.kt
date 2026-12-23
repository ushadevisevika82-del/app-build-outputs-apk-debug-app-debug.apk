package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorSurfaceLow = androidx.compose.ui.graphics.Color(0xFF13111B)

private val ChamakDarkColorScheme = darkColorScheme(
    primary = SaffronCoral,
    onPrimary = WarmWhite,
    primaryContainer = SaffronCoralContainer,
    onPrimaryContainer = SaffronCoralLight,
    secondary = MarigoldGold,
    onSecondary = ObsidianBg,
    secondaryContainer = MarigoldGoldContainer,
    onSecondaryContainer = MarigoldGoldLight,
    tertiary = MintEmerald,
    onTertiary = ObsidianBg,
    tertiaryContainer = MintEmeraldContainer,
    onTertiaryContainer = MintEmerald,
    background = ObsidianBg,
    onBackground = WarmWhite,
    surface = CharcoalSurface,
    onSurface = WarmWhite,
    surfaceVariant = PlumSurfaceVariant,
    onSurfaceVariant = SoftLavenderGrey,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ColorSurfaceLow,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = PlumSurfaceVariant,
    surfaceContainerHighest = ElevatedCard,
    outline = OutlineSubtle,
    outlineVariant = DividerHairline,
    error = ErrorRose,
    onError = WarmWhite,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorRose
)

val ChamakShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ChamakTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ChamakDarkColorScheme,
        typography = ChamakTypography,
        shapes = ChamakShapes,
        content = content
    )
}
