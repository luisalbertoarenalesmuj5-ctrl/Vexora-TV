package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalChristmasMode = staticCompositionLocalOf { false }

private val VexoraDarkColorScheme = darkColorScheme(
    primary = DefaultVexoraCyan,
    onPrimary = Color(0xFF001F26),
    primaryContainer = DefaultVexoraCyanContainer,
    onPrimaryContainer = DefaultVexoraCyan,
    secondary = DefaultVexoraViolet,
    onSecondary = Color.White,
    secondaryContainer = DefaultVexoraVioletContainer,
    onSecondaryContainer = Color(0xFFD6C8FF),
    tertiary = DefaultVexoraAmber,
    onTertiary = Color(0xFF1F1600),
    background = DefaultObsidianBg,
    onBackground = DefaultTextPrimary,
    surface = DefaultObsidianSurface,
    onSurface = DefaultTextPrimary,
    surfaceVariant = DefaultObsidianSurfaceElevated,
    onSurfaceVariant = DefaultTextSecondary,
    surfaceContainerLow = DefaultObsidianSurface,
    surfaceContainer = DefaultObsidianSurfaceElevated,
    surfaceContainerHigh = DefaultObsidianSurfaceBright,
    outline = DefaultDividerSubtle,
    error = DefaultVexoraLiveRed,
    onError = Color.White
)

private val VexoraChristmasColorScheme = darkColorScheme(
    primary = ChristmasGold,
    onPrimary = ChristmasNightBg,
    primaryContainer = ChristmasGoldContainer,
    onPrimaryContainer = ChristmasGold,
    secondary = ChristmasBerry,
    onSecondary = Color.White,
    secondaryContainer = ChristmasBerryContainer,
    onSecondaryContainer = Color(0xFFFFD8DF),
    tertiary = ChristmasPine,
    onTertiary = ChristmasNightBg,
    background = ChristmasNightBg,
    onBackground = ChristmasTextPrimary,
    surface = ChristmasSurface,
    onSurface = ChristmasTextPrimary,
    surfaceVariant = ChristmasSurfaceElevated,
    onSurfaceVariant = ChristmasTextSecondary,
    surfaceContainerLow = ChristmasSurface,
    surfaceContainer = ChristmasSurfaceElevated,
    surfaceContainerHigh = ChristmasSurfaceBright,
    outline = ChristmasDividerSubtle,
    error = ChristmasLiveRed,
    onError = Color.White
)

@Composable
fun VexoraTvTheme(
    christmasMode: Boolean = false,
    content: @Composable () -> Unit
) {
    SideEffect {
        VexoraThemeState.christmasMode = christmasMode
    }
    val scheme = if (christmasMode) VexoraChristmasColorScheme else VexoraDarkColorScheme
    CompositionLocalProvider(LocalChristmasMode provides christmasMode) {
        MaterialTheme(
            colorScheme = scheme,
            typography = VexoraTypography,
            content = content
        )
    }
}
