package com.example

import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.remote.AppUpdateUiState
import com.example.model.CountryRegion
import com.example.model.VoiceLanguageSettings
import com.example.ui.components.CREATOR_TIKTOK_URL
import com.example.ui.components.CREATOR_WHATSAPP_URL
import com.example.ui.components.SettingsPanelContent
import com.example.ui.theme.VexoraTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsTikTokTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun creatorTikTokAndWhatsAppCards_renderInSettingsAndOpenExactLinksOrCopy() {
        val expectedTikTokUrl =
            "https://www.tiktok.com/@luisalbertoarenalesmuj1?_r=1&_t=ZS-9C2oo2MKu4z"
        val expectedWhatsAppUrl =
            "https://chat.whatsapp.com/EQNUA6cvsMd8d8BasBI8pA?s=cl&p=a&iam=2"
        assertEquals(expectedTikTokUrl, CREATOR_TIKTOK_URL)
        assertEquals(expectedWhatsAppUrl, CREATOR_WHATSAPP_URL)

        composeRule.setContent {
            VexoraTvTheme {
                SettingsPanelContent(
                    keepScreenOn = true,
                    christmasModeEnabled = true,
                    snowfallEnabled = true,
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

        val app = ApplicationProvider.getApplicationContext<Application>()
        val cm = app.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        // 1. Scroll to Official Community Showcase & verify TikTok Card
        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasTestTag("settings_community_card"))

        composeRule.onNodeWithTag("settings_community_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Comunidad Oficial").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_tiktok_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Sígueme en TikTok").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_tiktok_follow_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_tiktok_copy_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_tiktok_share_button").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_tiktok_copy_button").performClick()
        assertEquals(expectedTikTokUrl, cm.primaryClip?.getItemAt(0)?.text?.toString())
        composeRule.onNodeWithText("Copiado").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_tiktok_follow_button").performClick()
        val tikTokIntent = Shadows.shadowOf(app).nextStartedActivity
        assertNotNull(tikTokIntent)
        assertEquals(Intent.ACTION_VIEW, tikTokIntent.action)
        assertEquals(expectedTikTokUrl, tikTokIntent.data?.toString())

        // 2. Verify WhatsApp Card
        composeRule.onNodeWithTag("settings_whatsapp_follow_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Grupo oficial de WhatsApp").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_whatsapp_copy_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_whatsapp_share_button").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_whatsapp_copy_button").performClick()
        assertEquals(expectedWhatsAppUrl, cm.primaryClip?.getItemAt(0)?.text?.toString())

        composeRule.onNodeWithTag("settings_whatsapp_follow_button").performClick()
        val whatsAppIntent = Shadows.shadowOf(app).nextStartedActivity
        assertNotNull(whatsAppIntent)
        assertEquals(Intent.ACTION_VIEW, whatsAppIntent.action)
        assertEquals(expectedWhatsAppUrl, whatsAppIntent.data?.toString())
    }
}
