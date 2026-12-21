package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.data.VexoraSessionCatalogStore
import com.example.model.SeriesGenre
import com.example.smartsearch.ArchiveOrgSmartProvider
import com.example.smartsearch.JikanAnimeSmartProvider
import com.example.smartsearch.SmartContentProvider
import com.example.smartsearch.SmartMediaType
import com.example.smartsearch.SmartPlaybackSource
import com.example.smartsearch.SmartProviderSearchResult
import com.example.smartsearch.SmartSearchCache
import com.example.smartsearch.SmartSearchDeduplicator
import com.example.smartsearch.SmartSearchEpisode
import com.example.smartsearch.SmartSearchFilters
import com.example.smartsearch.SmartSearchItem
import com.example.smartsearch.SmartSearchPageData
import com.example.smartsearch.SmartSearchSeason
import com.example.smartsearch.SmartSearchSuggestion
import com.example.smartsearch.SmartSearchUiState
import com.example.smartsearch.SmartSourceStatus
import com.example.smartsearch.TvMazeSmartProvider
import com.example.smartsearch.VexoraSmartSearchRepository
import com.example.smartsearch.VexoraSmartSearchScreen
import com.example.ui.theme.VexoraTvTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VexoraSmartSearchTest {

    @get:Rule
    val composeRule = createComposeRule()

    @After
    fun tearDown() {
        VexoraSessionCatalogStore.reset()
    }

    @Test
    fun deduplicator_mergesCrossProviderDuplicatesAndPreservesAuthorizedStream() {
        val tvmazeOnly = SmartSearchItem(
            canonicalKey = SmartSearchDeduplicator.buildCanonicalKey(SmartMediaType.SERIES, "Horizonte Orbital", 2024),
            id = "tvmaze_101",
            title = "Horizonte Orbital",
            mediaType = SmartMediaType.SERIES,
            year = 2024,
            ratingLabel = "★ 8.4",
            genres = listOf("Sci-Fi", "Drama"),
            mappedGenre = SeriesGenre.SCI_FI,
            synopsis = "Sinopsis extendida oficial de Horizonte Orbital con tripulación espacial.",
            posterUrl = "https://static.tvmaze.com/uploads/images/medium_portrait/101.jpg",
            seasonsCount = 2,
            seasons = listOf(SmartSearchSeason(1, "T1", 10), SmartSearchSeason(2, "T2", 8)),
            sourceStatus = SmartSourceStatus.UNAVAILABLE,
            providerBadges = listOf("TVMaze"),
            tvmazeShowId = 101
        )
        val archivePlayable = SmartSearchItem(
            canonicalKey = SmartSearchDeduplicator.buildCanonicalKey(SmartMediaType.SERIES, "Horizonte Orbital [HD]", 0),
            id = "smart_ia_horizonte",
            title = "Horizonte Orbital [HD]",
            mediaType = SmartMediaType.SERIES,
            year = 0,
            ratingLabel = "CC / Abierto",
            genres = listOf("Ciencia Ficción"),
            mappedGenre = SeriesGenre.SCI_FI,
            synopsis = "Corta.",
            posterUrl = "https://archive.org/services/img/horizonte",
            playbackSources = listOf(
                SmartPlaybackSource(
                    id = "src_ia_1",
                    label = "Archive.org HD",
                    streamUrl = "https://archive.org/download/horizonte/ep1.mp4",
                    formatLabel = "MP4",
                    providerName = "Archive.org",
                    isAuthorized = true
                )
            ),
            sourceStatus = SmartSourceStatus.AVAILABLE,
            providerBadges = listOf("Archive.org"),
            archiveIdentifier = "horizonte"
        )

        val merged = SmartSearchDeduplicator.mergeItems(listOf(tvmazeOnly, archivePlayable))
        assertEquals(1, merged.size)
        val item = merged.first()
        assertTrue(item.hasPlayableSource)
        assertEquals(SmartSourceStatus.AVAILABLE, item.sourceStatus)
        assertEquals("https://static.tvmaze.com/uploads/images/medium_portrait/101.jpg", item.posterUrl)
        assertTrue(item.synopsis.contains("oficial"))
        assertEquals(2024, item.year)
        assertEquals(2, item.seasonsCount)
        assertEquals(listOf("TVMaze", "Archive.org"), item.providerBadges)
    }

    @Test
    fun cache_honorsTtlExpirationAndLruEviction() {
        var fakeTime = 1_000L
        val cache = SmartSearchCache(
            maxSearchEntries = 2,
            searchTtlMs = 5_000L,
            timeProvider = { fakeTime }
        )
        val pageA = SmartSearchPageData("cosmos", SmartMediaType.ALL, 1, emptyList(), false, emptyList())
        val pageB = SmartSearchPageData("cyber", SmartMediaType.ANIME, 1, emptyList(), false, emptyList())
        val pageC = SmartSearchPageData("terror", SmartMediaType.MOVIE, 1, emptyList(), false, emptyList())

        cache.putSearchPage("cosmos", SmartMediaType.ALL, 1, pageA)
        cache.putSearchPage("cyber", SmartMediaType.ANIME, 1, pageB)

        val hitA = cache.getSearchPage("cosmos", SmartMediaType.ALL, 1)
        assertNotNull(hitA)
        assertTrue(hitA!!.fromCache)

        // Adding C should evict least-recently-used (cyber)
        cache.putSearchPage("terror", SmartMediaType.MOVIE, 1, pageC)
        assertNull(cache.getSearchPage("cyber", SmartMediaType.ANIME, 1))
        assertNotNull(cache.getSearchPage("cosmos", SmartMediaType.ALL, 1))

        // Advance beyond TTL -> expires
        fakeTime += 6_000L
        assertNull(cache.getSearchPage("cosmos", SmartMediaType.ALL, 1))
    }

    @Test
    fun archiveOrgParser_parsesAuthorizedDocsAndMetadataFiles() {
        val provider = ArchiveOrgSmartProvider()
        val searchJson = """
            {
              "response": {
                "numFound": 25,
                "docs": [
                  {
                    "identifier": "night_living_1968",
                    "title": "Night of the Living Dead",
                    "description": "<p>Classic open film</p>",
                    "year": "1968",
                    "collection": ["feature_films"],
                    "subject": ["Horror", "Thriller"]
                  },
                  {
                    "identifier": "spam_yify_rip",
                    "title": "Bad YIFY 1080p",
                    "description": "yify rip",
                    "year": "2020"
                  }
                ]
              }
            }
        """.trimIndent()

        val result = provider.parseArchiveSearchJson(searchJson, "Night", SmartMediaType.MOVIE, page = 1, rows = 10)
        assertTrue(result.succeeded)
        assertTrue(result.hasMorePages)
        assertEquals(1, result.items.size)
        val item = result.items.first()
        assertEquals("Night of the Living Dead", item.title)
        assertTrue(item.hasPlayableSource)

        val filesJson = """
            {
              "result": [
                {"name": "night_of_the_living_dead_hd.mp4", "length": "5760"},
                {"name": "_thumbs.mp4", "length": "10"}
              ]
            }
        """.trimIndent()
        val detailed = provider.parseArchiveMetadataFiles(item, "night_living_1968", filesJson)
        assertEquals(1, detailed.episodes.size)
        assertEquals(
            "https://archive.org/download/night_living_1968/night_of_the_living_dead_hd.mp4",
            detailed.playbackSources.first().streamUrl
        )
    }

    @Test
    fun tvMazeAndJikanParsers_extractPostersSeasonsAndEpisodesWithoutFabricatingStreams() {
        val tvMaze = TvMazeSmartProvider()
        val tvSearchJson = """
            [
              {
                "score": 1.0,
                "show": {
                  "id": 82,
                  "url": "https://www.tvmaze.com/shows/82/game-of-cosmos",
                  "name": "Game of Cosmos",
                  "type": "Scripted",
                  "genres": ["Drama", "Science-Fiction"],
                  "premiered": "2021-04-01",
                  "rating": {"average": 8.9},
                  "image": {
                    "medium": "http://static.tvmaze.com/uploads/images/medium_portrait/82.jpg",
                    "original": "http://static.tvmaze.com/uploads/images/original_untouched/82.jpg"
                  },
                  "summary": "<p>Epic space saga.</p>"
                }
              }
            ]
        """.trimIndent()
        val tvResult = tvMaze.parseTvMazeSearchJson(tvSearchJson, "Cosmos", page = 1)
        assertEquals(1, tvResult.items.size)
        val showItem = tvResult.items.first()
        assertFalse(showItem.hasPlayableSource)
        assertEquals("https://static.tvmaze.com/uploads/images/medium_portrait/82.jpg", showItem.posterUrl)
        assertEquals(2021, showItem.year)

        val tvDetailsJson = """
            {
              "id": 82,
              "_embedded": {
                "seasons": [{"number": 1, "name": "Temporada 1", "episodeOrder": 2, "premiereDate": "2021-04-01"}],
                "episodes": [
                  {"id": 501, "season": 1, "number": 1, "name": "Pilot", "runtime": 48, "summary": "<p>First contact.</p>"},
                  {"id": 502, "season": 1, "number": 2, "name": "Orbit", "runtime": 50, "summary": "<p>Orbital jump.</p>"}
                ]
              }
            }
        """.trimIndent()
        val tvDetailed = tvMaze.parseTvMazeDetailsJson(showItem, tvDetailsJson)
        assertEquals(2, tvDetailed.episodes.size)
        assertEquals(1, tvDetailed.seasonsCount)

        val jikan = JikanAnimeSmartProvider()
        val jikanJson = """
            {
              "pagination": {"has_next_page": true},
              "data": [
                {
                  "mal_id": 20,
                  "url": "https://myanimelist.net/anime/20/Naruto",
                  "title": "Naruto",
                  "title_english": "Naruto",
                  "title_japanese": "ナルト",
                  "type": "TV",
                  "episodes": 220,
                  "score": 8.0,
                  "year": 2002,
                  "images": {
                    "jpg": {
                      "image_url": "https://cdn.myanimelist.net/images/anime/13/17405.jpg",
                      "large_image_url": "https://cdn.myanimelist.net/images/anime/13/17405l.jpg"
                    }
                  },
                  "genres": [{"name": "Action"}, {"name": "Adventure"}],
                  "synopsis": "A young ninja seeks recognition."
                }
              ]
            }
        """.trimIndent()
        val animeResult = jikan.parseJikanSearchJson(jikanJson, "Naruto", SmartMediaType.ANIME)
        assertTrue(animeResult.hasMorePages)
        assertEquals(1, animeResult.items.size)
        val anime = animeResult.items.first()
        assertEquals(SmartMediaType.ANIME, anime.mediaType)
        assertEquals("https://cdn.myanimelist.net/images/anime/13/17405l.jpg", anime.posterUrl)
        assertFalse(anime.hasPlayableSource)
    }

    @Test
    fun repository_coordinatesProvidersCachesDeduplicatesAndRegistersForPlayback() = runBlocking {
        val fakeCatalog = object : SmartContentProvider {
            override val providerName = "Local"
            override suspend fun search(query: String, mediaType: SmartMediaType, page: Int): SmartProviderSearchResult {
                val item = SmartSearchItem(
                    canonicalKey = SmartSearchDeduplicator.buildCanonicalKey(SmartMediaType.MOVIE, "Cosmos Odyssey", 2024),
                    id = "local_cosmos",
                    title = "Cosmos Odyssey",
                    mediaType = SmartMediaType.MOVIE,
                    year = 2024,
                    ratingLabel = "4K",
                    genres = listOf("Documental"),
                    mappedGenre = SeriesGenre.DOCUMENTARY,
                    synopsis = "Viaje espacial.",
                    playbackSources = listOf(
                        SmartPlaybackSource("s1", "Stream HD", "https://example.com/cosmos.mp4", providerName = "Vexora", isAuthorized = true)
                    ),
                    sourceStatus = SmartSourceStatus.AVAILABLE,
                    providerBadges = listOf("Vexora")
                )
                return SmartProviderSearchResult(providerName, listOf(item), hasMorePages = false, succeeded = true)
            }
        }
        val failingProvider = object : SmartContentProvider {
            override val providerName = "Jikan Anime"
            override suspend fun search(query: String, mediaType: SmartMediaType, page: Int): SmartProviderSearchResult {
                return SmartProviderSearchResult(providerName, emptyList(), succeeded = false, errorMessage = "Timeout simulado")
            }
        }
        val metadataOnlyProvider = object : SmartContentProvider {
            override val providerName = "TVMaze"
            override suspend fun search(query: String, mediaType: SmartMediaType, page: Int): SmartProviderSearchResult {
                val noStream = SmartSearchItem(
                    canonicalKey = SmartSearchDeduplicator.buildCanonicalKey(SmartMediaType.SERIES, "Commercial Show", 2025),
                    id = "tvmaze_999",
                    title = "Commercial Show",
                    mediaType = SmartMediaType.SERIES,
                    year = 2025,
                    ratingLabel = "★ 9.0",
                    genres = listOf("Drama"),
                    synopsis = "Solo ficha oficial.",
                    sourceStatus = SmartSourceStatus.UNAVAILABLE,
                    providerBadges = listOf("TVMaze"),
                    tvmazeShowId = 999
                )
                return SmartProviderSearchResult(providerName, listOf(noStream), hasMorePages = true, succeeded = true)
            }
        }

        val repo = VexoraSmartSearchRepository(
            catalogProvider = fakeCatalog,
            archiveProvider = metadataOnlyProvider,
            tvMazeProvider = metadataOnlyProvider,
            jikanProvider = failingProvider
        )

        val firstPage = repo.search("Cosmos", SmartSearchFilters(), page = 1)
        assertFalse(firstPage.fromCache)
        assertTrue(firstPage.hasMorePages)
        assertEquals(2, firstPage.items.size)
        assertTrue(firstPage.providerDiagnostics.any { !it.succeeded && it.providerName == "Jikan Anime" })

        val secondCallCached = repo.search("Cosmos", SmartSearchFilters(), page = 1)
        assertTrue(secondCallCached.fromCache)

        // Playable item registers into VexoraSessionCatalogStore cleanly
        val playable = firstPage.items.first { it.hasPlayableSource }
        val registration = repo.registerForPlayback(playable)
        assertNotNull(registration)
        assertTrue(VexoraSessionCatalogStore.smartSearchSeriesFlow.value.any { it.id == registration!!.first })

        // Unavailable item honestly resolves as UNAVAILABLE with error message
        val unavailable = firstPage.items.first { !it.hasPlayableSource }
        val resolvedUnavailable = repo.resolveDetailsAndSources(unavailable)
        assertEquals(SmartSourceStatus.UNAVAILABLE, resolvedUnavailable.sourceStatus)
        assertFalse(resolvedUnavailable.hasPlayableSource)
        assertNotNull(resolvedUnavailable.sourceErrorMessage)
    }

    @Test
    fun smartSearchUi_supportsInstantSearchDetailModalPlaybackAndHonestNoSourceError() {
        val playableItem = SmartSearchItem(
            canonicalKey = "MOVIE:cosmos:2024",
            id = "smart_cosmos_1",
            title = "Cosmos Odyssey",
            mediaType = SmartMediaType.MOVIE,
            year = 2024,
            ratingLabel = "4K",
            genres = listOf("Ciencia"),
            synopsis = "Exploración espacial autorizada.",
            playbackSources = listOf(
                SmartPlaybackSource("src_1", "Archive.org HD", "https://example.com/cosmos.mp4", providerName = "Archive.org", isAuthorized = true)
            ),
            sourceStatus = SmartSourceStatus.AVAILABLE,
            providerBadges = listOf("Archive.org")
        )
        val unavailableItem = SmartSearchItem(
            canonicalKey = "ANIME:naruto:2002",
            id = "mal_20",
            title = "Naruto",
            mediaType = SmartMediaType.ANIME,
            year = 2002,
            ratingLabel = "★ 8.0",
            genres = listOf("Action"),
            synopsis = "Ficha oficial sin stream público.",
            sourceStatus = SmartSourceStatus.UNAVAILABLE,
            sourceErrorMessage = "No existen fuentes de reproducción autorizadas disponibles para \"Naruto\".",
            providerBadges = listOf("Jikan Anime"),
            malAnimeId = 20
        )

        var typedQuery = ""
        var selectedMediaType: SmartMediaType? = null
        var selectedScope: com.example.model.SearchContentScope? = null
        var loadedMore = false
        var playedItem: SmartSearchItem? = null
        var retriedSources = false

        val uiStateHolder = mutableStateOf(
            SmartSearchUiState(
                query = "",
                items = listOf(playableItem, unavailableItem),
                suggestions = listOf(
                    SmartSearchSuggestion("Naruto", "Naruto", "Anime", SmartMediaType.ANIME)
                ),
                hasMorePages = true,
                currentPage = 1,
                selectedItem = unavailableItem
            )
        )

        composeRule.setContent {
            val currentState by uiStateHolder
            VexoraTvTheme {
                VexoraSmartSearchScreen(
                    smartState = currentState,
                    liveChannels = emptyList(),
                    favoriteIds = emptySet(),
                    activeScope = com.example.model.SearchContentScope.ALL,
                    onQueryChange = { typedQuery = it },
                    onSubmitQuery = { typedQuery = it },
                    onSelectScope = { selectedScope = it },
                    onSelectMediaType = { selectedMediaType = it },
                    onSelectGenre = {},
                    onSelectYearFilter = {},
                    onSelectSortMode = {},
                    onToggleOnlyPlayable = {},
                    onClearFilters = {},
                    onLoadNextPage = { loadedMore = true },
                    onRetrySearch = {},
                    onOpenItem = {},
                    onPlayItemDirect = { playedItem = it },
                    onCloseDetail = { uiStateHolder.value = uiStateHolder.value.copy(selectedItem = null) },
                    onRetryDetailSources = { retriedSources = true },
                    onPlayDetailSource = { _, _ -> },
                    onPlayDetailEpisode = { _, _ -> },
                    onPlayChannel = {},
                    onToggleFavoriteChannel = {},
                    onBackClick = {}
                )
            }
        }

        composeRule.waitForIdle()
        // Unavailable detail modal shows honest error and working retry button
        composeRule.onNodeWithTag("smart_search_detail_view").assertIsDisplayed()
        composeRule.onNodeWithTag("smart_detail_no_source_error").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("smart_detail_retry_sources_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(retriedSources)

        // Close detail view via back button and test main search bar, type chips, play CTA, and pagination
        composeRule.onNodeWithTag("smart_detail_back_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("smart_search_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("search_input_field").performTextInput("Cosmos")
        composeRule.waitForIdle()
        assertEquals("Cosmos", typedQuery)

        composeRule.onNodeWithTag("smart_type_row")
            .performScrollToNode(hasTestTag("smart_type_anime"))
        composeRule.onNodeWithTag("smart_type_anime").performClick()
        composeRule.waitForIdle()
        assertEquals(SmartMediaType.ANIME, selectedMediaType)
        assertEquals(com.example.model.SearchContentScope.SERIES, selectedScope)

        composeRule.onNodeWithTag("smart_results_grid")
            .performScrollToNode(hasTestTag("smart_play_btn_smart_cosmos_1"))
        composeRule.onNodeWithTag("smart_play_btn_smart_cosmos_1").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("smart_cosmos_1", playedItem?.id)

        composeRule.onNodeWithTag("smart_results_grid")
            .performScrollToNode(hasTestTag("smart_load_more_button"))
        composeRule.onNodeWithTag("smart_load_more_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(loadedMore)
    }

    @Test
    fun googleSearchUrlBuilder_buildsCleanSpanishSearchUrls() {
        assertEquals(
            "https://www.google.com/?hl=es",
            com.example.smartsearch.buildGoogleSearchUrl("   ", SmartMediaType.ALL)
        )
        assertEquals(
            "https://www.google.com/search?hl=es&q=Dune+pel%C3%ADcula",
            com.example.smartsearch.buildGoogleSearchUrl("Dune", SmartMediaType.MOVIE)
        )
        assertEquals(
            "https://www.google.com/search?hl=es&q=Dark+serie",
            com.example.smartsearch.buildGoogleSearchUrl("Dark", SmartMediaType.SERIES)
        )
        assertEquals(
            "https://www.google.com/search?hl=es&q=Naruto+anime",
            com.example.smartsearch.buildGoogleSearchUrl("Naruto", SmartMediaType.ANIME)
        )
        assertEquals(
            "https://www.google.com/search?hl=es&q=Batman+pelicula",
            com.example.smartsearch.buildGoogleSearchUrl("Batman pelicula", SmartMediaType.MOVIE)
        )
    }

    @Test
    fun safeInAppBrowserUrlHelpers_enforceHttpsAndCleanHostLabel() {
        assertTrue(com.example.smartsearch.isDirectWebUrl("google.com"))
        assertTrue(com.example.smartsearch.isDirectWebUrl("https://www.archive.org/details/movies"))
        assertFalse(com.example.smartsearch.isDirectWebUrl("pelicula gratis"))

        assertEquals(
            "https://example.com/movie",
            com.example.smartsearch.normalizeWebUrl("http://example.com/movie")
        )
        assertEquals(
            "https://example.com/test",
            com.example.smartsearch.sanitizeSafeHttpsUrl("http://example.com/test")
        )
        assertEquals(
            "https://www.google.com/?hl=es",
            com.example.smartsearch.sanitizeSafeHttpsUrl("javascript:alert(1)")
        )
        assertFalse(com.example.smartsearch.isAllowedInAppScheme("file:///etc/passwd"))
        assertFalse(com.example.smartsearch.isAllowedInAppScheme("javascript:void(0)"))
        assertFalse(com.example.smartsearch.isAllowedInAppScheme("content://media/external"))
        assertTrue(com.example.smartsearch.isAllowedInAppScheme("https://www.google.com/?hl=es"))
        assertEquals(
            "google.com",
            com.example.smartsearch.formatCleanHostLabel("https://www.google.com/?hl=es&zx=123456")
        )
    }

    @Test
    fun cinemaIndexProvider_isDeduplicatedAndSearchableWithoutFabricatingStreams() = runBlocking {
        val entries = com.example.smartsearch.VexoraCinemaIndexCatalog.entries
        assertTrue("Expected large deduplicated cinema index", entries.size >= 150)
        val keys = entries.map {
            SmartSearchDeduplicator.buildCanonicalKey(SmartMediaType.MOVIE, it.title, it.year)
        }
        assertEquals("Cinema index must not contain duplicates", keys.size, keys.distinct().size)

        val provider = com.example.smartsearch.VexoraCinemaIndexProvider()
        val godfather = provider.search("El Padrino", SmartMediaType.MOVIE, page = 1)
        assertTrue(godfather.succeeded)
        assertTrue(godfather.items.any { it.title == "El Padrino" && it.year == 1972 })
        assertTrue(godfather.items.all { !it.hasPlayableSource && !it.officialInfoUrl.isNullOrBlank() })

        val kurosawa = provider.search("Kurosawa", SmartMediaType.MOVIE, page = 1)
        assertTrue(kurosawa.items.size >= 8)
        assertTrue(kurosawa.items.any { it.title == "Rashomon" })

        val seriesFiltered = provider.search("El Padrino", SmartMediaType.SERIES, page = 1)
        assertTrue(seriesFiltered.items.isEmpty())
    }

    @Test
    fun netflixAndWhereToWatchBuilders_returnSafeOfficialHttpsUrls() {
        assertEquals(
            "https://www.netflix.com/",
            com.example.smartsearch.buildNetflixSearchUrl("   ")
        )
        assertEquals(
            "https://www.netflix.com/search?q=Avengers+Doomsday",
            com.example.smartsearch.buildNetflixSearchUrl("Avengers Doomsday")
        )
        assertEquals(
            "https://www.google.com/search?hl=es&q=Interstellar+2014+d%C3%B3nde+ver+streaming",
            com.example.smartsearch.buildWhereToWatchSearchUrl("Interstellar", 2014)
        )
        assertTrue(com.example.smartsearch.isAllowedInAppScheme(com.example.smartsearch.buildNetflixSearchUrl("Matrix")))
    }

    @Test
    fun officialFreePlatforms_returnSafeHttpsUrlsAndPublicDomainWaveIsUnique() {
        val pluto = com.example.smartsearch.buildPlutoTvUrl()
        val plex = com.example.smartsearch.buildPlexFreeSearchUrl("Sherlock Holmes")
        val yt = com.example.smartsearch.buildYouTubeFreeMoviesSearchUrl("Nosferatu")
        val crunchy = com.example.smartsearch.buildCrunchyrollSearchUrl("Naruto")

        assertEquals("https://pluto.tv/es", pluto)
        assertEquals("https://watch.plex.tv/search?query=Sherlock+Holmes", plex)
        assertTrue(yt.startsWith("https://www.youtube.com/results?search_query=Nosferatu"))
        assertEquals("https://www.crunchyroll.com/es/search?q=Naruto", crunchy)

        listOf(pluto, plex, yt, crunchy).forEach { url ->
            assertTrue("Expected safe HTTPS scheme for $url", com.example.smartsearch.isAllowedInAppScheme(url))
        }

        val extra = com.example.data.CatalogPublicDomainWave.extraItems
        assertTrue("Expected expanded public domain catalog", extra.size >= 30)
        assertEquals("Duplicate IDs found", extra.size, extra.map { it.id }.distinct().size)
        assertEquals(
            "Duplicate archive identifiers found",
            extra.size,
            extra.mapNotNull { it.archiveIdentifier }.distinct().size
        )
    }
}
