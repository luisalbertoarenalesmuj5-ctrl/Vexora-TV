package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.VexoraStartupScreen
import com.example.ui.startup.StartupBatchOutcome
import com.example.ui.startup.StartupCatalogBackend
import com.example.ui.startup.StartupLocalSnapshot
import com.example.ui.startup.StartupMediaOutcome
import com.example.ui.startup.VexoraStartupCoordinator
import com.example.ui.startup.VexoraStartupUiState
import com.example.ui.theme.VexoraTvTheme
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VexoraStartupLoadingTest {

    @get:Rule
    val composeRule = createComposeRule()

    @After
    fun tearDown() {
        VexoraStartupCoordinator.backendOverride = null
    }

    @Test
    fun startupSequence_failsHonestlyWhenNoInternetAndNeverClaimsLoaded() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        VexoraStartupCoordinator.backendOverride = object : StartupCatalogBackend {
            override fun hasInternetConnection(context: Context) = false
            override suspend fun initializeLocalEngine(context: Context) = StartupLocalSnapshot(0, 0)
            override suspend fun checkServerConnectivity(context: Context) = false
            override suspend fun loadChannelBatch(context: Context, batchIndex: Int, totalBatches: Int) =
                StartupBatchOutcome(false, 0)
            override suspend fun loadMediaGenreStep(context: Context, stepIndex: Int, totalSteps: Int) =
                StartupMediaOutcome(false, 0)
            override suspend fun prepareCategoriesAndContent(context: Context) = 0
        }

        val updates = mutableListOf<VexoraStartupUiState>()
        var completed = false
        VexoraStartupCoordinator.runStartupSequence(
            context = context,
            onStateUpdate = { updates.add(it) },
            onReady = { completed = true }
        )

        assertFalse("Must not auto-enter when offline", completed)
        val last = updates.last()
        assertTrue("Final state must be an error", last.isError)
        assertEquals(0, last.channelsLoaded)
        assertTrue(last.progress < 0.3f)
        assertTrue(last.errorTitle.orEmpty().contains("Internet", ignoreCase = true))
    }

    @Test
    fun startupSequence_failsWhenAllServerChannelAndMediaRequestsFail() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        VexoraStartupCoordinator.backendOverride = object : StartupCatalogBackend {
            override fun hasInternetConnection(context: Context) = true
            override suspend fun initializeLocalEngine(context: Context) = StartupLocalSnapshot(0, 20)
            override suspend fun checkServerConnectivity(context: Context) = true
            override suspend fun loadChannelBatch(context: Context, batchIndex: Int, totalBatches: Int) =
                StartupBatchOutcome(false, 0)
            override suspend fun loadMediaGenreStep(context: Context, stepIndex: Int, totalSteps: Int) =
                StartupMediaOutcome(false, 20)
            override suspend fun prepareCategoriesAndContent(context: Context) = 10
        }

        val updates = mutableListOf<VexoraStartupUiState>()
        var completed = false
        VexoraStartupCoordinator.runStartupSequence(
            context = context,
            onStateUpdate = { updates.add(it) },
            onReady = { completed = true }
        )

        assertFalse("Must not pretend channels are loaded when all remote fetches failed", completed)
        val last = updates.last()
        assertTrue(last.isError)
        assertEquals(0, last.channelsLoaded)
    }

    @Test
    fun startupSequence_advancesRealProgressAndMessagesThenEntersHome() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        VexoraStartupCoordinator.backendOverride = object : StartupCatalogBackend {
            override fun hasInternetConnection(context: Context) = true
            override suspend fun initializeLocalEngine(context: Context) = StartupLocalSnapshot(45, 50)
            override suspend fun checkServerConnectivity(context: Context) = true
            override suspend fun loadChannelBatch(context: Context, batchIndex: Int, totalBatches: Int) =
                StartupBatchOutcome(true, 200 + (batchIndex + 1) * 120)
            override suspend fun loadMediaGenreStep(context: Context, stepIndex: Int, totalSteps: Int) =
                StartupMediaOutcome(true, 50 + (stepIndex + 1) * 15)
            override suspend fun prepareCategoriesAndContent(context: Context) = 24
        }

        val updates = mutableListOf<VexoraStartupUiState>()
        var completed = false
        VexoraStartupCoordinator.runStartupSequence(
            context = context,
            onStateUpdate = { updates.add(it) },
            onReady = { completed = true }
        )

        assertTrue("Should complete and enter main screen", completed)
        val messages = updates.map { it.statusMessage }
        assertTrue(messages.contains("Iniciando VEXORA TV..."))
        assertTrue(messages.contains("Conectando con el servidor..."))
        assertTrue(messages.contains("Cargando canales..."))
        assertTrue(messages.contains("Preparando películas y series..."))
        assertTrue(messages.contains("Cargando categorías y contenido..."))
        assertTrue(messages.contains("¡VEXORA TV está lista!"))

        // Progress must climb monotonically from start to 100%
        val progresses = updates.map { it.progressPercent }
        assertEquals(progresses.sorted(), progresses)
        assertEquals(100, progresses.last())
    }

    @Test
    fun startupScreen_offlineErrorShowsRetryAndRecoversWhenBackOnline() {
        var online = false
        VexoraStartupCoordinator.backendOverride = object : StartupCatalogBackend {
            override fun hasInternetConnection(context: Context) = online
            override suspend fun initializeLocalEngine(context: Context) = StartupLocalSnapshot(45, 50)
            override suspend fun checkServerConnectivity(context: Context) = online
            override suspend fun loadChannelBatch(context: Context, batchIndex: Int, totalBatches: Int) =
                StartupBatchOutcome(online, if (online) 400 + batchIndex * 100 else 0)
            override suspend fun loadMediaGenreStep(context: Context, stepIndex: Int, totalSteps: Int) =
                StartupMediaOutcome(online, if (online) 70 + stepIndex * 10 else 50)
            override suspend fun prepareCategoriesAndContent(context: Context) = 24
        }

        var enteredHome = false
        composeRule.setContent {
            VexoraTvTheme {
                VexoraStartupScreen(
                    onStartupComplete = { enteredHome = true }
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodes(hasTestTag("startup_retry_button")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("startup_error_card").assertIsDisplayed()
        composeRule.onNodeWithTag("startup_retry_button").assertIsDisplayed()
        assertFalse(enteredHome)

        // Restore Internet and click Retry
        online = true
        composeRule.onNodeWithTag("startup_retry_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            enteredHome
        }
        assertTrue("App must enter main screen after successful retry", enteredHome)
    }

    @Test
    fun startupSequence_completesAllTenChannelBatchesAndAllMediaStepsBeforeOnReady() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val seenChannelBatches = mutableListOf<Int>()
        val seenMediaSteps = mutableListOf<Int>()
        var preparedBeforeReady = false
        var completed = false

        VexoraStartupCoordinator.backendOverride = object : StartupCatalogBackend {
            override fun hasInternetConnection(context: Context) = true
            override suspend fun initializeLocalEngine(context: Context) = StartupLocalSnapshot(45, 50)
            override suspend fun checkServerConnectivity(context: Context) = true
            override suspend fun loadChannelBatch(context: Context, batchIndex: Int, totalBatches: Int): StartupBatchOutcome {
                assertFalse("All channel batches must run before onReady", completed)
                seenChannelBatches.add(batchIndex)
                return StartupBatchOutcome(true, 500 + (batchIndex + 1) * 500)
            }
            override suspend fun loadMediaGenreStep(context: Context, stepIndex: Int, totalSteps: Int): StartupMediaOutcome {
                assertFalse("All media steps must run before onReady", completed)
                seenMediaSteps.add(stepIndex)
                return StartupMediaOutcome(true, 60 + (stepIndex + 1) * 20)
            }
            override suspend fun prepareCategoriesAndContent(context: Context): Int {
                preparedBeforeReady = true
                return 24
            }
        }

        VexoraStartupCoordinator.runStartupSequence(
            context = context,
            onStateUpdate = {},
            onReady = {
                assertTrue("Categories must be prepared before onReady", preparedBeforeReady)
                completed = true
            }
        )

        assertTrue(completed)
        assertEquals((0 until 10).toList(), seenChannelBatches)
        assertEquals((0 until 4).toList(), seenMediaSteps)
    }

    @Test
    fun precomputedChannelRails_preservesExactFilteredCategoriesWithoutRecomputation() {
        val channels = com.example.data.CatalogDataSource.curatedChannels
        val rails = com.example.ui.VexoraChannelIndex.computeChannelRails(channels)
        val uncachedState = com.example.ui.VexoraUiState(channels = channels)
        val precomputedState = com.example.ui.VexoraUiState(
            channels = channels,
            precomputedRails = rails
        )

        assertEquals(uncachedState.guatemalaChannels, precomputedState.guatemalaChannels)
        assertEquals(uncachedState.usaChannels, precomputedState.usaChannels)
        assertEquals(uncachedState.espnProChannels, precomputedState.espnProChannels)
        assertEquals(uncachedState.spanishLeagueChannels, precomputedState.spanishLeagueChannels)
        assertEquals(uncachedState.championsLeagueChannels, precomputedState.championsLeagueChannels)
        assertEquals(uncachedState.filteredChannels, precomputedState.filteredChannels)
        assertTrue(
            "Precomputed rails must return identical cached list reference in O(1)",
            precomputedState.guatemalaChannels === rails.guatemalaChannels
        )
    }
}
