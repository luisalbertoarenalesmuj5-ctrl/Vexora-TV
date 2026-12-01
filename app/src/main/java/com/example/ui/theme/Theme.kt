package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val VexoraDarkColorScheme = darkColorScheme(
    primary = VexoraCyan,
    onPrimary = Color(0xFF001F26),
    primaryContainer = VexoraCyanContainer,
    onPrimaryContainer = VexoraCyan,
    secondary = VexoraViolet,
    onSecondary = Color.White,
    secondaryContainer = VexoraVioletContainer,
    onSecondaryContainer = Color(0xFFD6C8FF),
    tertiary = VexoraAmber,
    onTertiary = Color(0xFF1F1600),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceBright,
    outline = DividerSubtle,
    error = VexoraLiveRed,
    onError = Color.White
)

@Composable
fun VexoraTvTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VexoraDarkColorScheme,
        typography = VexoraTypography,
        content = content
    )
}
