package com.example.util

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

enum class DeviceFormFactor(
    val labelEs: String,
    val badgeLabel: String,
    val inputModeLabel: String,
    val optimizationSummaryEs: String
) {
    PHONE(
        labelEs = "Teléfono",
        badgeLabel = "MÓVIL",
        inputModeLabel = "Pantalla táctil",
        optimizationSummaryEs = "Diseño móvil original intacto, barra inferior ergonómica y señal táctil fluida"
    ),
    COMPUTER(
        labelEs = "Computadora",
        badgeLabel = "PC",
        inputModeLabel = "Teclado / Ratón",
        optimizationSummaryEs = "Navegación lateral adaptativa, atajos de teclado (Espacio / Flechas) y foco preciso"
    ),
    TV(
        labelEs = "Televisor",
        badgeLabel = "TV",
        inputModeLabel = "Control Remoto / D-Pad",
        optimizationSummaryEs = "Interfaz Leanback, anillo luminoso D-Pad y control por cruceta / teclas CH+/CH-"
    )
}

data class DeviceAnalysisReport(
    val formFactor: DeviceFormFactor,
    val uiModeType: Int,
    val hasLeanbackFeature: Boolean,
    val hasPcFeature: Boolean,
    val isChromeOsArc: Boolean,
    val hasTouchscreen: Boolean,
    val hasDpadNavigation: Boolean,
    val hasQwertyKeyboard: Boolean,
    val screenWidthDp: Int,
    val screenHeightDp: Int,
    val smallestScreenWidthDp: Int,
    val detectionReasons: List<String>
) {
    val resolutionSummary: String
        get() = "${screenWidthDp}x${screenHeightDp} dp (sw${smallestScreenWidthDp}dp)"

    val deviceModelLabel: String
        get() = buildString {
            val brand = Build.BRAND?.trim().orEmpty()
            val model = Build.MODEL?.trim().orEmpty()
            if (brand.isNotEmpty() && !model.startsWith(brand, ignoreCase = true)) {
                append(brand.replaceFirstChar { it.uppercaseChar() })
                append(' ')
            }
            append(model.ifBlank { "Android" })
        }
}

object DeviceFormFactorAnalyzer {

    private const val FEATURE_PC = "android.hardware.type.pc"
    private const val FEATURE_CHROMIUM_ARC = "org.chromium.arc"
    private const val FEATURE_CHROMIUM_ARC_DM = "org.chromium.arc.device_management"

    fun analyze(context: Context): DeviceAnalysisReport {
        val config = context.resources.configuration
        val pm = context.packageManager
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager

        val configUiModeType = config.uiMode and Configuration.UI_MODE_TYPE_MASK
        val managerUiModeType = uiModeManager?.currentModeType ?: configUiModeType
        val effectiveUiModeType = if (
            managerUiModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
            managerUiModeType == Configuration.UI_MODE_TYPE_DESK ||
            managerUiModeType == Configuration.UI_MODE_TYPE_APPLIANCE
        ) {
            managerUiModeType
        } else {
            configUiModeType
        }

        @Suppress("DEPRECATION")
        val hasLeanback = pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
            pm.hasSystemFeature(PackageManager.FEATURE_TELEVISION)

        val hasPcFeature = pm.hasSystemFeature(FEATURE_PC)
        val isChromeOsArc = pm.hasSystemFeature(FEATURE_CHROMIUM_ARC) ||
            pm.hasSystemFeature(FEATURE_CHROMIUM_ARC_DM)

        val hasTouchscreen = config.touchscreen != Configuration.TOUCHSCREEN_NOTOUCH &&
            (config.touchscreen == Configuration.TOUCHSCREEN_FINGER ||
                config.touchscreen == Configuration.TOUCHSCREEN_STYLUS ||
                pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN))

        val hasDpadNavigation = config.navigation == Configuration.NAVIGATION_DPAD ||
            hasLeanback

        val hasQwertyKeyboard = config.keyboard == Configuration.KEYBOARD_QWERTY

        return classifyFormFactor(
            uiModeType = effectiveUiModeType,
            hasLeanbackFeature = hasLeanback,
            hasPcFeature = hasPcFeature,
            isChromeOsArc = isChromeOsArc,
            hasTouchscreen = hasTouchscreen,
            hasDpadNavigation = hasDpadNavigation,
            hasQwertyKeyboard = hasQwertyKeyboard,
            screenWidthDp = config.screenWidthDp.coerceAtLeast(0),
            screenHeightDp = config.screenHeightDp.coerceAtLeast(0),
            smallestScreenWidthDp = config.smallestScreenWidthDp.coerceAtLeast(0)
        )
    }

    fun classifyFormFactor(
        uiModeType: Int,
        hasLeanbackFeature: Boolean,
        hasPcFeature: Boolean,
        isChromeOsArc: Boolean,
        hasTouchscreen: Boolean,
        hasDpadNavigation: Boolean,
        hasQwertyKeyboard: Boolean,
        screenWidthDp: Int,
        screenHeightDp: Int,
        smallestScreenWidthDp: Int
    ): DeviceAnalysisReport {
        val reasons = mutableListOf<String>()

        val isTvByUiMode = uiModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
            uiModeType == Configuration.UI_MODE_TYPE_APPLIANCE
        val isTvByDpad = !hasTouchscreen && hasDpadNavigation
        val isTv = isTvByUiMode || hasLeanbackFeature || isTvByDpad

        val isPcByUiMode = uiModeType == Configuration.UI_MODE_TYPE_DESK
        val isPcByHardware = hasPcFeature || isChromeOsArc
        val isPcByDesktopScreen = (hasQwertyKeyboard && screenWidthDp >= 840) ||
            (smallestScreenWidthDp >= 720 && (!hasTouchscreen || hasQwertyKeyboard))
        val isComputer = !isTv && (isPcByUiMode || isPcByHardware || isPcByDesktopScreen)

        val formFactor = when {
            isTv -> {
                if (isTvByUiMode) reasons.add("UI Mode TV/Smart TV detectado")
                if (hasLeanbackFeature) reasons.add("Sistema Android TV / Leanback activo")
                if (isTvByDpad) reasons.add("Control D-Pad sin pantalla táctil")
                DeviceFormFactor.TV
            }
            isComputer -> {
                if (isPcByHardware) reasons.add("Entorno PC / Chromebook / Emulador desktop")
                if (isPcByUiMode) reasons.add("Modo escritorio (UI_MODE_TYPE_DESK)")
                if (isPcByDesktopScreen) reasons.add("Teclado QWERTY y pantalla amplia (${screenWidthDp}dp)")
                DeviceFormFactor.COMPUTER
            }
            else -> {
                if (hasTouchscreen) reasons.add("Pantalla táctil portátil")
                reasons.add("Perfil móvil compacto (${screenWidthDp}x${screenHeightDp}dp)")
                DeviceFormFactor.PHONE
            }
        }

        return DeviceAnalysisReport(
            formFactor = formFactor,
            uiModeType = uiModeType,
            hasLeanbackFeature = hasLeanbackFeature,
            hasPcFeature = hasPcFeature,
            isChromeOsArc = isChromeOsArc,
            hasTouchscreen = hasTouchscreen,
            hasDpadNavigation = hasDpadNavigation,
            hasQwertyKeyboard = hasQwertyKeyboard,
            screenWidthDp = screenWidthDp,
            screenHeightDp = screenHeightDp,
            smallestScreenWidthDp = smallestScreenWidthDp,
            detectionReasons = reasons
        )
    }
}

@Composable
fun rememberDeviceAnalysisReport(refreshTick: Int = 0): DeviceAnalysisReport {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(
        context,
        refreshTick,
        configuration.uiMode,
        configuration.screenWidthDp,
        configuration.screenHeightDp,
        configuration.smallestScreenWidthDp,
        configuration.touchscreen,
        configuration.navigation,
        configuration.keyboard
    ) {
        DeviceFormFactorAnalyzer.analyze(context)
    }
}
