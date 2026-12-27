package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.studio.StudioThemePreset

val LocalChristmasMode = staticCompositionLocalOf { false }
val LocalStudioThemePreset = staticCompositionLocalOf { StudioThemePreset.OBSIDIAN_PRO }

private fun buildPresetColorScheme(preset: StudioThemePreset): ColorScheme {
    val p = paletteForPreset(preset)
    return darkColorScheme(
        primary = p.primary,
        onPrimary = Color(0xFF021018),
        primaryContainer = p.primaryContainer,
        onPrimaryContainer = p.primary,
        secondary = p.secondary,
        onSecondary = Color.White,
        secondaryContainer = p.secondaryContainer,
        onSecondaryContainer = Color(0xFFE9DFFF),
        tertiary = DefaultVexoraAmber,
        onTertiary = Color(0xFF1F1600),
        background = p.bg,
        onBackground = DefaultTextPrimary,
        surface = p.surface,
        onSurface = DefaultTextPrimary,
        surfaceVariant = p.surfaceElevated,
        onSurfaceVariant = DefaultTextSecondary,
        surfaceContainerLow = p.surface,
        surfaceContainer = p.surfaceElevated,
        surfaceContainerHigh = p.surfaceBright,
        outline = p.divider,
        error = DefaultVexoraLiveRed,
        onError = Color.White
    )
}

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
    studioPreset: StudioThemePreset = VexoraThemeState.studioPreset,
    content: @Composable () -> Unit
) {
    SideEffect {
        VexoraThemeState.christmasMode = christmasMode
        VexoraThemeState.studioPreset = studioPreset
    }
    val scheme = remember(christmasMode, studioPreset) {
        if (christmasMode) VexoraChristmasColorScheme else buildPresetColorScheme(studioPreset)
    }
    CompositionLocalProvider(
        LocalChristmasMode provides christmasMode,
        LocalStudioThemePreset provides studioPreset
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = VexoraTypography,
            content = content
        )
    }
}
