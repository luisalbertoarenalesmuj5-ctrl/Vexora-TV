package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.studio.StudioThemePreset

object VexoraThemeState {
    var christmasMode by mutableStateOf(false)
    var studioPreset by mutableStateOf(StudioThemePreset.OBSIDIAN_PRO)
}

internal data class DynamicAccentPalette(
    val primary: Color,
    val primaryContainer: Color,
    val secondary: Color,
    val secondaryContainer: Color,
    val electricBlue: Color,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceBright: Color,
    val divider: Color
)

internal fun paletteForPreset(preset: StudioThemePreset): DynamicAccentPalette = when (preset) {
    StudioThemePreset.OBSIDIAN_PRO -> DynamicAccentPalette(
        primary = Color(0xFF00E5FF),
        primaryContainer = Color(0xFF07314A),
        secondary = Color(0xFF7C3AED),
        secondaryContainer = Color(0xFF281657),
        electricBlue = Color(0xFF2563EB),
        bg = Color(0xFF04050B),
        surface = Color(0xFF090C18),
        surfaceElevated = Color(0xFF101528),
        surfaceBright = Color(0xFF18203B),
        divider = Color(0xFF232C4D)
    )
    StudioThemePreset.ELECTRIC_VIOLET -> DynamicAccentPalette(
        primary = Color(0xFFC084FC),
        primaryContainer = Color(0xFF331859),
        secondary = Color(0xFF3B82F6),
        secondaryContainer = Color(0xFF122B5C),
        electricBlue = Color(0xFF00E5FF),
        bg = Color(0xFF06040D),
        surface = Color(0xFF0D091D),
        surfaceElevated = Color(0xFF161030),
        surfaceBright = Color(0xFF221947),
        divider = Color(0xFF31245E)
    )
    StudioThemePreset.CYBER_BLUE -> DynamicAccentPalette(
        primary = Color(0xFF38BDF8),
        primaryContainer = Color(0xFF0A2E4D),
        secondary = Color(0xFF6366F1),
        secondaryContainer = Color(0xFF1B2158),
        electricBlue = Color(0xFF00E5FF),
        bg = Color(0xFF03060E),
        surface = Color(0xFF081020),
        surfaceElevated = Color(0xFF0F1B33),
        surfaceBright = Color(0xFF18294A),
        divider = Color(0xFF22375E)
    )
    StudioThemePreset.CRIMSON_CINEMA -> DynamicAccentPalette(
        primary = Color(0xFFFF4D7D),
        primaryContainer = Color(0xFF471022),
        secondary = Color(0xFF9333EA),
        secondaryContainer = Color(0xFF31134F),
        electricBlue = Color(0xFF00E5FF),
        bg = Color(0xFF090408),
        surface = Color(0xFF140912),
        surfaceElevated = Color(0xFF1F0F1C),
        surfaceBright = Color(0xFF2E1729),
        divider = Color(0xFF45233D)
    )
    StudioThemePreset.EMERALD_ULTRA -> DynamicAccentPalette(
        primary = Color(0xFF00E676),
        primaryContainer = Color(0xFF073822),
        secondary = Color(0xFF00D4FF),
        secondaryContainer = Color(0xFF073145),
        electricBlue = Color(0xFF2563EB),
        bg = Color(0xFF030908),
        surface = Color(0xFF081513),
        surfaceElevated = Color(0xFF0F211E),
        surfaceBright = Color(0xFF16322D),
        divider = Color(0xFF1F423C)
    )
}

val DefaultObsidianBg = Color(0xFF04050B)
val DefaultObsidianSurface = Color(0xFF090C18)
val DefaultObsidianSurfaceElevated = Color(0xFF101528)
val DefaultObsidianSurfaceBright = Color(0xFF18203B)

val DefaultVexoraCyan = Color(0xFF00E5FF)
val DefaultVexoraCyanContainer = Color(0xFF07314A)
val DefaultVexoraViolet = Color(0xFF7C3AED)
val DefaultVexoraVioletContainer = Color(0xFF281657)
val DefaultVexoraElectricBlue = Color(0xFF2563EB)
val DefaultVexoraAmber = Color(0xFFFFCA45)
val DefaultVexoraLiveRed = Color(0xFFFF3B5C)

val DefaultTextPrimary = Color(0xFFF6F8FF)
val DefaultTextSecondary = Color(0xFFA7B3D6)
val DefaultTextMuted = Color(0xFF6E7BA0)
val DefaultDividerSubtle = Color(0xFF232C4D)

// Modo Navideño PRO ULTRA — Deep Midnight Pine, Champagne Gold & Cranberry Velvet
val ChristmasNightBg = Color(0xFF050D0A)
val ChristmasSurface = Color(0xFF0B1712)
val ChristmasSurfaceElevated = Color(0xFF12241D)
val ChristmasSurfaceBright = Color(0xFF1A3329)

val ChristmasGold = Color(0xFFF5C963)
val ChristmasGoldContainer = Color(0xFF3A2D0C)
val ChristmasBerry = Color(0xFFD62849)
val ChristmasBerryContainer = Color(0xFF42101C)
val ChristmasPine = Color(0xFF34D399)
val ChristmasLiveRed = Color(0xFFFF4D6D)

val ChristmasTextPrimary = Color(0xFFFAF8F3)
val ChristmasTextSecondary = Color(0xFFB3C7BE)
val ChristmasTextMuted = Color(0xFF738A80)
val ChristmasDividerSubtle = Color(0xFF233C32)

val StudioSignalGreen = Color(0xFF22C55E)
val StudioSignalGreenText = Color(0xFF86EFAC)

private val activePresetPalette: DynamicAccentPalette
    get() = paletteForPreset(VexoraThemeState.studioPreset)

val ObsidianBg: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasNightBg else activePresetPalette.bg

val ObsidianSurface: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasSurface else activePresetPalette.surface

val ObsidianSurfaceElevated: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasSurfaceElevated else activePresetPalette.surfaceElevated

val ObsidianSurfaceBright: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasSurfaceBright else activePresetPalette.surfaceBright

val VexoraCyan: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasGold else activePresetPalette.primary

val VexoraCyanContainer: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasGoldContainer else activePresetPalette.primaryContainer

val VexoraViolet: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasBerry else activePresetPalette.secondary

val VexoraVioletContainer: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasBerryContainer else activePresetPalette.secondaryContainer

val VexoraElectricBlue: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasPine else activePresetPalette.electricBlue

val VexoraAmber: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasPine else DefaultVexoraAmber

val VexoraLiveRed: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasLiveRed else DefaultVexoraLiveRed

val TextPrimary: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasTextPrimary else DefaultTextPrimary

val TextSecondary: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasTextSecondary else DefaultTextSecondary

val TextMuted: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasTextMuted else DefaultTextMuted

val DividerSubtle: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasDividerSubtle else activePresetPalette.divider
