package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

object VexoraThemeState {
    var christmasMode by mutableStateOf(false)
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

val ObsidianBg: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasNightBg else DefaultObsidianBg

val ObsidianSurface: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasSurface else DefaultObsidianSurface

val ObsidianSurfaceElevated: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasSurfaceElevated else DefaultObsidianSurfaceElevated

val ObsidianSurfaceBright: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasSurfaceBright else DefaultObsidianSurfaceBright

val VexoraCyan: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasGold else DefaultVexoraCyan

val VexoraCyanContainer: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasGoldContainer else DefaultVexoraCyanContainer

val VexoraViolet: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasBerry else DefaultVexoraViolet

val VexoraVioletContainer: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasBerryContainer else DefaultVexoraVioletContainer

val VexoraElectricBlue: Color
    get() = if (VexoraThemeState.christmasMode) ChristmasPine else DefaultVexoraElectricBlue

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
    get() = if (VexoraThemeState.christmasMode) ChristmasDividerSubtle else DefaultDividerSubtle
