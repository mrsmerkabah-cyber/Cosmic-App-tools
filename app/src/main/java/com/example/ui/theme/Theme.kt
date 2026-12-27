package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ColorMixBorderSurface = CosmicSurfaceHighest.copy(alpha = 0.95f)

private val CosmicDarkColorScheme = darkColorScheme(
    primary = CelestialCyan,
    onPrimary = CosmicVoid,
    primaryContainer = CelestialCyanContainer,
    onPrimaryContainer = CelestialCyanBright,
    secondary = CodexAmber,
    onSecondary = CosmicVoid,
    secondaryContainer = CodexAmberContainer,
    onSecondaryContainer = CodexAmberBright,
    tertiary = EarthPinRedBright,
    onTertiary = CosmicVoid,
    tertiaryContainer = EarthPinRedContainer,
    onTertiaryContainer = EarthPinRedSoft,
    background = CosmicVoid,
    onBackground = TextPrimary,
    surface = CosmicSurface,
    onSurface = TextPrimary,
    surfaceVariant = CosmicSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = CosmicDeep,
    surfaceContainerLow = CosmicSurface,
    surfaceContainer = CosmicSurfaceElevated,
    surfaceContainerHigh = CosmicSurfaceHighest,
    surfaceContainerHighest = ColorMixBorderSurface,
    outline = CosmicBorder,
    outlineVariant = CosmicBorderBright,
    error = EarthPinRedBright,
    onError = CosmicVoid,
    errorContainer = EarthPinRedContainer,
    onErrorContainer = EarthPinRedSoft,
)

@Composable
fun CosmicAddressTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CosmicDarkColorScheme,
        typography = CosmicTypography,
        shapes = CosmicShapes,
        content = content,
    )
}
