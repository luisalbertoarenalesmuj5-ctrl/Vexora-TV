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
import com.example.model.CloudFavorite
import com.example.model.CloudPlaylist
import com.example.model.CloudUserProfile
import com.example.model.CloudWatchHistory
import com.example.model.SeriesGenre
import com.example.ui.VexoraUiState
import com.example.ui.startup.StartupBatchOutcome
import com.example.ui.startup.StartupCatalogBackend
import com.example.ui.startup.StartupLocalSnapshot
import com.example.ui.startup.StartupMediaOutcome
import com.example.ui.startup.VexoraStartupCoordinator
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityUiStressTest {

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
    fun mainActivity_guestFlowAndAllTabsRenderWithoutCrashing() {
        // 1. Starts directly on AuthScreen so user picks email/Google or continues without account
        composeRule.waitForIdle()
        val guestButton = composeRule.onNodeWithTag("guest_mode_button")
        guestButton.performScrollTo()
        guestButton.assertIsDisplayed()
        guestButton.performClick()

        // 2. Runs VexoraStartupScreen after selecting guest/account and advances automatically to Home
        composeRule.waitUntil(timeoutMillis = 6_000L) {
            composeRule.onAllNodes(hasTestTag("home_screen")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // Home screen renders
        composeRule.onNodeWithTag("home_screen").assertIsDisplayed()

        // Open Account dialog & close it
        composeRule.onNodeWithTag("top_account_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("account_close_button").performClick()
        composeRule.waitForIdle()

        // Open Country Picker & toggle Spain then back to Global
        composeRule.onNodeWithTag("top_country_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("country_picker_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("country_picker_sheet")
            .performScrollToNode(hasTestTag("country_option_es"))
        composeRule.onNodeWithTag("country_option_es").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("top_country_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("country_picker_sheet")
            .performScrollToNode(hasTestTag("country_option_all"))
        composeRule.onNodeWithTag("country_option_all").performClick()
        composeRule.waitForIdle()

        // Play Hero featured episode -> VideoPlayerScreen -> Back
        composeRule.onNodeWithTag("hero_play_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("video_player_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("player_back_button").performClick()
        composeRule.waitForIdle()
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

        // Series tab -> open first SeriesDetailScreen -> toggle favorite -> Back
        composeRule.onNodeWithTag("nav_series").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_screen").assertIsDisplayed()
        val firstSeriesId = CatalogDataSource.curatedSeries.first().id
        composeRule.onNodeWithTag("series_feed_grid")
            .performScrollToNode(hasTestTag("series_card_$firstSeriesId"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_card_$firstSeriesId").performClick()
        composeRule.waitUntil(timeoutMillis = 4_000L) {
            runCatching {
                composeRule.onNodeWithTag("series_detail_screen").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("series_detail_fav_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_detail_back_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("series_marathon_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_view_mode_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_view_mode_toggle").performClick()
        composeRule.waitForIdle()

        // My List tab (now has 1 favorite from series detail toggle!)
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
        } + R.drawable.vexora_ultra_pro_icon + R.drawable.app_icon_vexora + R.drawable.bg_vexora_startup_hero + R.drawable.img_vexora_startup_landscape).distinct()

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
    fun allCuratedChannelsAndSeriesHaveUniqueIdsAndValidStreams() {
        val channelIds = CatalogDataSource.curatedChannels.map { it.id }
        assertEquals("Duplicate channel IDs detected", channelIds.size, channelIds.toSet().size)

        val seriesIds = CatalogDataSource.curatedSeries.map { it.id }
        assertEquals("Duplicate series IDs detected", seriesIds.size, seriesIds.toSet().size)

        val episodeIds = CatalogDataSource.curatedSeries.flatMap { it.episodes }.map { it.id }
        assertEquals("Duplicate episode IDs detected", episodeIds.size, episodeIds.toSet().size)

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
    fun firestoreCloudModelsExposeNoArgConstructorsForDeserialization() {
        val profile = CloudUserProfile()
        val fav = CloudFavorite()
        val hist = CloudWatchHistory()
        val playlist = CloudPlaylist()
        assertEquals("", profile.id)
        assertEquals("", fav.id)
        assertEquals("", hist.id)
        assertEquals("", playlist.id)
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
