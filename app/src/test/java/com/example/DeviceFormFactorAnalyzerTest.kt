package com.example

import android.app.Application
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.remote.AppUpdateUiState
import com.example.model.CountryRegion
import com.example.model.VoiceLanguageSettings
import com.example.ui.components.SettingsPanelContent
import com.example.ui.components.VexoraTopBar
import com.example.ui.theme.VexoraTvTheme
import com.example.util.DeviceFormFactor
import com.example.util.DeviceFormFactorAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DeviceFormFactorAnalyzerTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun classifyFormFactor_detectsTelevisionComputerAndPhoneAccurately() {
        val tvByUiMode = DeviceFormFactorAnalyzer.classifyFormFactor(
            uiModeType = Configuration.UI_MODE_TYPE_TELEVISION,
            hasLeanbackFeature = false,
            hasPcFeature = false,
            isChromeOsArc = false,
            hasTouchscreen = false,
            hasDpadNavigation = true,
            hasQwertyKeyboard = false,
            screenWidthDp = 960,
            screenHeightDp = 540,
            smallestScreenWidthDp = 540
        )
        assertEquals(DeviceFormFactor.TV, tvByUiMode.formFactor)
        assertEquals("Televisor", tvByUiMode.formFactor.labelEs)
        assertEquals("TV", tvByUiMode.formFactor.badgeLabel)

        val tvByLeanback = DeviceFormFactorAnalyzer.classifyFormFactor(
            uiModeType = Configuration.UI_MODE_TYPE_NORMAL,
            hasLeanbackFeature = true,
            hasPcFeature = false,
            isChromeOsArc = false,
            hasTouchscreen = false,
            hasDpadNavigation = true,
            hasQwertyKeyboard = false,
            screenWidthDp = 1280,
            screenHeightDp = 720,
            smallestScreenWidthDp = 720
        )
        assertEquals(DeviceFormFactor.TV, tvByLeanback.formFactor)

        val computerByPcFeature = DeviceFormFactorAnalyzer.classifyFormFactor(
            uiModeType = Configuration.UI_MODE_TYPE_DESK,
            hasLeanbackFeature = false,
            hasPcFeature = true,
            isChromeOsArc = true,
            hasTouchscreen = true,
            hasDpadNavigation = false,
            hasQwertyKeyboard = true,
            screenWidthDp = 1280,
            screenHeightDp = 800,
            smallestScreenWidthDp = 800
        )
        assertEquals(DeviceFormFactor.COMPUTER, computerByPcFeature.formFactor)
        assertEquals("Computadora", computerByPcFeature.formFactor.labelEs)
        assertEquals("PC", computerByPcFeature.formFactor.badgeLabel)

        val phoneDefault = DeviceFormFactorAnalyzer.classifyFormFactor(
            uiModeType = Configuration.UI_MODE_TYPE_NORMAL,
            hasLeanbackFeature = false,
            hasPcFeature = false,
            isChromeOsArc = false,
            hasTouchscreen = true,
            hasDpadNavigation = false,
            hasQwertyKeyboard = false,
            screenWidthDp = 412,
            screenHeightDp = 915,
            smallestScreenWidthDp = 412
        )
        assertEquals(DeviceFormFactor.PHONE, phoneDefault.formFactor)
        assertEquals("Teléfono", phoneDefault.formFactor.labelEs)
        assertEquals("MÓVIL", phoneDefault.formFactor.badgeLabel)
    }

    @Test
    fun analyzeContext_usesPackageManagerAndConfigurationForRealDeviceReport() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val shadowPm = Shadows.shadowOf(app.packageManager)
        @Suppress("DEPRECATION")
        shadowPm.setSystemFeature(PackageManager.FEATURE_LEANBACK, true)

        val report = DeviceFormFactorAnalyzer.analyze(app)
        assertEquals(DeviceFormFactor.TV, report.formFactor)
        assertTrue(report.hasLeanbackFeature)
        assertTrue(report.detectionReasons.isNotEmpty())
    }

    @Test
    fun topBarAnalyzerPill_andSettingsAnalyzerCard_displayAndOpenDialogCleanly() {
        val sampleTvReport = DeviceFormFactorAnalyzer.classifyFormFactor(
            uiModeType = Configuration.UI_MODE_TYPE_TELEVISION,
            hasLeanbackFeature = true,
            hasPcFeature = false,
            isChromeOsArc = false,
            hasTouchscreen = false,
            hasDpadNavigation = true,
            hasQwertyKeyboard = false,
            screenWidthDp = 960,
            screenHeightDp = 540,
            smallestScreenWidthDp = 540
        )

        composeRule.setContent {
            VexoraTvTheme {
                VexoraTopBar(
                    onSearchClick = {},
                    onAccountClick = {},
                    deviceReport = sampleTvReport
                )
            }
        }

        composeRule.onNodeWithTag("top_device_analyzer_pill").assertIsDisplayed()
        composeRule.onNodeWithText("TV").assertIsDisplayed()
        composeRule.onNodeWithTag("top_device_analyzer_pill").performClick()
        composeRule.onNodeWithTag("device_analyzer_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("device_analyzer_close_button").performClick()
        composeRule.onNodeWithTag("device_analyzer_dialog").assertDoesNotExist()
    }

    @Test
    fun settingsPanelContent_rendersDeviceAnalyzerCardWithReanalyzeAction() {
        composeRule.setContent {
            VexoraTvTheme {
                SettingsPanelContent(
                    keepScreenOn = true,
                    selectedCountry = CountryRegion.ALL,
                    voiceSettings = VoiceLanguageSettings(),
                    appUpdateState = AppUpdateUiState.Idle,
                    onToggleKeepScreenOn = {},
                    onCheckForUpdates = {},
                    onSyncCatalog = {},
                    onSelectCountry = {},
                    onOpenVoiceChanger = {}
                )
            }
        }

        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasTestTag("settings_device_analyzer_card"))
        composeRule.onNodeWithTag("settings_device_analyzer_card").assertIsDisplayed()
        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasTestTag("settings_reanalyze_device_button"))
        composeRule.onNodeWithTag("settings_reanalyze_device_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_reanalyze_device_button").performClick()
        composeRule.onNodeWithTag("settings_device_analyzer_card").assertIsDisplayed()
    }
}
