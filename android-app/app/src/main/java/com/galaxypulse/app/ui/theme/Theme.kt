package com.galaxypulse.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GalaxyDarkColorScheme = darkColorScheme(
    primary = SamsungBlue,
    onPrimary = TextPrimary,
    primaryContainer = DeepUltraViolet,
    secondary = NeonCyan,
    onSecondary = CosmicBg,
    tertiary = CoralPulse,
    onTertiary = TextPrimary,
    background = CosmicBg,
    onBackground = TextPrimary,
    surface = CosmicSurface,
    onSurface = TextPrimary,
    surfaceVariant = CosmicCard,
    onSurfaceVariant = TextSecondary,
    outline = DividerGlow
)

@Composable
fun GalaxyPulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GalaxyDarkColorScheme,
        typography = GalaxyTypography,
        content = content
    )
}
