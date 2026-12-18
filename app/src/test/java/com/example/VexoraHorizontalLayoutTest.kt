package com.example

import android.content.Context
import android.media.AudioManager
import android.view.WindowManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import com.example.ui.startup.StartupBatchOutcome
import com.example.ui.startup.StartupCatalogBackend
import com.example.ui.startup.StartupLocalSnapshot
import com.example.ui.startup.StartupMediaOutcome
import com.example.ui.startup.VexoraStartupCoordinator
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w854dp-h480dp-land")
class VexoraHorizontalLayoutTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    private val startupOverrideRule = object : TestWatcher() {
        override fun starting(description: Description) {
            com.example.data.VexoraSessionCatalogStore.reset()
            VexoraStartupCoordinator.backendOverride = object : StartupCatalogBackend {
                override fun hasInternetConnection(context: Context): Boolean = true
                override suspend fun initializeLocalEngine(context: Context) = StartupLocalSnapshot(60, 40)
                override suspend fun checkServerConnectivity(context: Context) = true
                override suspend fun loadChannelBatch(context: Context, batchIndex: Int, totalBatches: Int) =
                    StartupBatchOutcome(true, 100 + batchIndex * 25)
                override suspend fun loadMediaGenreStep(context: Context, stepIndex: Int, totalSteps: Int) =
                    StartupMediaOutcome(true, 45 + stepIndex * 5)
                override suspend fun prepareCategoriesAndContent(context: Context) = 24
            }
        }

        override fun finished(description: Description) {
            VexoraStartupCoordinator.backendOverride = null
            com.example.data.VexoraSessionCatalogStore.reset()
        }
    }

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(startupOverrideRule).around(composeRule)

    @Test
    fun landscapeDashboard_rendersDockedSideMenuTopSearchHeroAndBento() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("guest_mode_button").assertIsDisplayed().performClick()

        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodes(hasTestTag("startup_loading_screen")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("startup_loading_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("startup_progress_bar").assertIsDisplayed()

        composeRule.waitUntil(timeoutMillis = 6_000L) {
            composeRule.onAllNodes(hasTestTag("home_screen")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_channels").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_movies").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_sports").assertIsDisplayed()
        composeRule.onNodeWithTag("top_search_button").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_play_button").assertIsDisplayed()

        composeRule.onNodeWithTag("home_feed_list")
            .performScrollToNode(hasTestTag("home_bento_showcase"))
        composeRule.onNodeWithTag("home_bento_showcase").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_movies").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("movies_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("movies_spotlight_card").assertIsDisplayed()
        composeRule.onNodeWithTag("movies_sort_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("movies_feed_grid").performScrollToIndex(8)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("movies_scroll_top_button").assertIsDisplayed()
        composeRule.onNodeWithTag("movies_scroll_top_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("movies_search_input").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_series").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("series_sort_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_feed_grid").performScrollToIndex(8)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_scroll_top_button").assertIsDisplayed()
        composeRule.onNodeWithTag("series_scroll_top_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_search_input").assertIsDisplayed()
        val firstSeriesId = com.example.data.CatalogDataSource.curatedSeries.first().id
        composeRule.onNodeWithTag("series_feed_grid")
            .performScrollToNode(hasTestTag("series_card_$firstSeriesId"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_card_$firstSeriesId").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_detail_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("series_play_first_button").assertIsDisplayed()
        composeRule.onNodeWithTag("series_detail_back_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_channels").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("live_tv_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("live_tv_feed_grid").performScrollToIndex(12)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("live_tv_scroll_top_button").assertIsDisplayed()
        composeRule.onNodeWithTag("live_tv_scroll_top_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_sports").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sports_screen").assertIsDisplayed()

        // Verify landscape player preserves the device's lowered volume instead of forcing 200%
        val audioManager = composeRule.activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val loweredVol = (maxVol * 0.4f).toInt().coerceIn(1, maxVol)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, loweredVol, 0)
        val expectedInitialPct = ((loweredVol.toFloat() / maxVol.toFloat()) * 100f).toInt()

        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_feed_list")
            .performScrollToNode(hasTestTag("hero_play_button"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hero_play_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("video_player_screen").assertIsDisplayed()
        assertEquals(
            WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE,
            composeRule.activity.window.attributes.screenBrightness
        )
        assertEquals(loweredVol, audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
        composeRule.onNodeWithTag("player_onscreen_brightness_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("player_onscreen_volume_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("player_brightness_max_button").assertTextContains("100%")
        composeRule.onNodeWithTag("player_volume_max_button").assertTextContains("${expectedInitialPct}%")
        composeRule.onNodeWithTag("player_volume_minus_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_volume_max_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_volume_max_button").assertTextContains("200%")
        composeRule.onNodeWithTag("player_brightness_max_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1.0f, composeRule.activity.window.attributes.screenBrightness)
        composeRule.runOnUiThread {
            composeRule.activity.onWindowFocusChanged(false)
        }
        composeRule.waitForIdle()
        assertEquals(
            WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE,
            composeRule.activity.window.attributes.screenBrightness
        )
        composeRule.runOnUiThread {
            composeRule.activity.onWindowFocusChanged(true)
        }
        composeRule.waitForIdle()
        if (composeRule.onAllNodes(hasTestTag("player_brightness_max_button")).fetchSemanticsNodes().isEmpty()) {
            composeRule.onNodeWithTag("video_player_screen").performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("player_brightness_max_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_lock_button").performClick()
        var lastUnlockStageTapMs = 0L
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            val unlockNodes = composeRule.onAllNodes(hasTestTag("player_unlock_button")).fetchSemanticsNodes()
            if (unlockNodes.isEmpty()) {
                val now = System.currentTimeMillis()
                if (now - lastUnlockStageTapMs >= 500L) {
                    lastUnlockStageTapMs = now
                    composeRule.onNodeWithTag("video_player_screen").performClick()
                }
            }
            composeRule.onAllNodes(hasTestTag("player_unlock_button")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_unlock_button").performClick()
        var lastBackStageTapMs = 0L
        composeRule.waitUntil(timeoutMillis = 4_000L) {
            val backNodes = composeRule.onAllNodes(hasTestTag("player_back_button")).fetchSemanticsNodes()
            if (backNodes.isEmpty()) {
                val unlockNodes = composeRule.onAllNodes(hasTestTag("player_unlock_button")).fetchSemanticsNodes()
                val now = System.currentTimeMillis()
                if (unlockNodes.isNotEmpty() && now - lastBackStageTapMs >= 450L) {
                    lastBackStageTapMs = now
                    composeRule.onNodeWithTag("player_unlock_button").performClick()
                } else if (unlockNodes.isEmpty() && now - lastBackStageTapMs >= 500L) {
                    lastBackStageTapMs = now
                    composeRule.onNodeWithTag("video_player_screen").performClick()
                }
            }
            composeRule.onAllNodes(hasTestTag("player_back_button")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("player_back_button").performClick()
        composeRule.waitForIdle()
        assertEquals(
            WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE,
            composeRule.activity.window.attributes.screenBrightness
        )
    }
}
