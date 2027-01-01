package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SonicWaveDarkColorScheme = darkColorScheme(
    primary = EqGold,
    onPrimary = CharcoalBg,
    primaryContainer = EqGoldDeep,
    onPrimaryContainer = TextPrimary,
    secondary = SpeedGreen,
    onSecondary = CharcoalBg,
    secondaryContainer = SpeedGreenSurface,
    onSecondaryContainer = SpeedGreen,
    tertiary = SlateSheetBg,
    onTertiary = TextPrimary,
    background = CharcoalBg,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = TextSecondary,
    outline = CharcoalBorder,
    error = DangerRed,
    onError = TextPrimary
)

val SonicWaveShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SonicWaveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SonicWaveDarkColorScheme,
        typography = SonicWaveTypography,
        shapes = SonicWaveShapes,
        content = content
    )
}
