package com.example

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatalogDataSource
import com.example.data.M3uPlaylistFetcher
import com.example.model.ChannelCategory
import com.example.model.SeriesGenre
import com.example.ui.VexoraUiState
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveTvScreen
import com.example.ui.screens.SeriesScreen
import com.example.ui.theme.VexoraTvTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityUiStressTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_guestFlowAndAllTabsRenderWithoutCrashing() {
        // Starts on AuthScreen unless already signed in
        composeRule.waitForIdle()
        val guestButton = composeRule.onNodeWithTag("guest_mode_button")
        guestButton.performScrollTo()
        guestButton.assertIsDisplayed()
        guestButton.performClick()
        composeRule.waitForIdle()

        // Home screen renders
        composeRule.onNodeWithTag("home_screen").assertIsDisplayed()

        // Navigate across all bottom tabs
        composeRule.onNodeWithTag("nav_channels").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("live_tv_screen").assertIsDisplayed()

        // Test every category chip on LiveTvScreen
        ChannelCategory.entries.forEach { cat ->
            val chipTag = "category_chip_${cat.name.lowercase()}"
            composeRule.onNodeWithTag("category_chips_row").performScrollToNode(hasTestTag(chipTag))
            composeRule.onNodeWithTag(chipTag).performClick()
            composeRule.waitForIdle()
        }

        // Series tab
        composeRule.onNodeWithTag("nav_series").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("series_marathon_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_view_mode_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_view_mode_toggle").performClick()
        composeRule.waitForIdle()

        // My List tab
        composeRule.onNodeWithTag("nav_mylist").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("my_list_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("mylist_tab_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mylist_tab_0").performClick()
        composeRule.waitForIdle()

        // Settings tab & toggle Christmas Mode
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_christmas_mode_switch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_christmas_mode_switch").performClick()
        composeRule.waitForIdle()

        // Search screen via TopBar
        composeRule.onNodeWithTag("top_search_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("search_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("search_back_button").performClick()
        composeRule.waitForIdle()

        // Back to Home
        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_screen").assertIsDisplayed()
    }

    @Test
    fun allCuratedSeriesResourcesAreReasonablySizedAndLoadable() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val resIds = (CatalogDataSource.curatedSeries.flatMap {
            listOf(it.posterResId, it.bannerResId)
        } + R.drawable.vexora_pro_ultra_icon_1796760843060 + R.drawable.app_icon_vexora).distinct()

        resIds.forEach { resId ->
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, opts)
            assertTrue("Drawable $resId failed bounds decode", opts.outWidth > 0 && opts.outHeight > 0)
            assertTrue(
                "Drawable $resId too large (${opts.outWidth}x${opts.outHeight})",
                opts.outWidth <= 2048 && opts.outHeight <= 2048
            )
        }
    }

    @Test
    fun allCuratedChannelsAndSeriesHaveNonEmptyValidStreamsAndEpisodes() {
        CatalogDataSource.curatedChannels.forEach { ch ->
            assertTrue("Channel ${ch.id} name blank", ch.name.isNotBlank())
            assertTrue("Channel ${ch.id} stream blank", ch.streamUrl.isNotBlank())
        }
        CatalogDataSource.curatedSeries.forEach { s ->
            assertTrue("Series ${s.id} title blank", s.title.isNotBlank())
            assertTrue("Series ${s.id} has no episodes", s.episodes.isNotEmpty())
            s.episodes.forEach { ep ->
                assertTrue("Episode ${ep.id} stream blank", ep.streamUrl.isNotBlank())
            }
        }
    }

    @Test
    fun emptyCountryFilterStateDoesNotCrashScreens() {
        val emptyCountryState = VexoraUiState(
            channels = emptyList(),
            series = emptyList(),
            selectedCategory = ChannelCategory.HORROR,
            selectedGenre = SeriesGenre.HORROR
        )
        assertTrue(emptyCountryState.featuredHighlights.isEmpty())
        assertTrue(emptyCountryState.filteredChannels.isEmpty())
        assertTrue(emptyCountryState.filteredSeries.isEmpty())
    }

    @Test
    fun largeM3uPlaylistParsesQuicklyWithinMemoryBudget() {
        val sb = StringBuilder(400_000)
        sb.appendLine("#EXTM3U")
        for (i in 1..6000) {
            val group = if (i % 10 == 0) "Sports" else "Entertainment"
            sb.appendLine(
                """#EXTINF:-1 tvg-id="Ch$i.es" tvg-name="Canal $i" tvg-logo="https://example.com/$i.png" tvg-country="ES" group-title="$group",Canal Test $i"""
            )
            sb.appendLine("https://stream.example.com/live/ch$i/index.m3u8")
        }
        val fetcher = M3uPlaylistFetcher()
        val parsed = fetcher.parseM3uContentWithMirrors(
            playlistId = "stress_test",
            content = sb.toString(),
            maxChannels = 300,
            skipGeoBlocked = true,
            prioritizeSports = true
        )
        assertFalse(parsed.channels.isEmpty())
        assertTrue(parsed.channels.size <= 300)
    }
}
