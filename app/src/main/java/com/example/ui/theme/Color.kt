package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

object VexoraThemeState {
    var christmasMode by mutableStateOf(true)
}

val DefaultObsidianBg = Color(0xFF090B12)
val DefaultObsidianSurface = Color(0xFF111524)
val DefaultObsidianSurfaceElevated = Color(0xFF181E34)
val DefaultObsidianSurfaceBright = Color(0xFF222A45)

val DefaultVexoraCyan = Color(0xFF00E5FF)
val DefaultVexoraCyanContainer = Color(0xFF003640)
val DefaultVexoraViolet = Color(0xFF7C4DFF)
val DefaultVexoraVioletContainer = Color(0xFF281A52)
val DefaultVexoraAmber = Color(0xFFFFB300)
val DefaultVexoraLiveRed = Color(0xFFFF3B5C)

val DefaultTextPrimary = Color(0xFFF3F6FC)
val DefaultTextSecondary = Color(0xFF9EA8C7)
val DefaultTextMuted = Color(0xFF6B7494)
val DefaultDividerSubtle = Color(0xFF252D47)

// Modo Navideño — Luxury Midnight Pine, Champagne Gold & Cranberry Velvet
val ChristmasNightBg = Color(0xFF07110D)
val ChristmasSurface = Color(0xFF0E1D17)
val ChristmasSurfaceElevated = Color(0xFF152921)
val ChristmasSurfaceBright = Color(0xFF1E392E)

val ChristmasGold = Color(0xFFF3C65F)
val ChristmasGoldContainer = Color(0xFF3A2D0C)
val ChristmasBerry = Color(0xFFC82344)
val ChristmasBerryContainer = Color(0xFF42101C)
val ChristmasPine = Color(0xFF34D399)
val ChristmasLiveRed = Color(0xFFFF4D6D)

val ChristmasTextPrimary = Color(0xFFFAF8F3)
val ChristmasTextSecondary = Color(0xFFB3C7BE)
val ChristmasTextMuted = Color(0xFF738A80)
val ChristmasDividerSubtle = Color(0xFF233C32)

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
