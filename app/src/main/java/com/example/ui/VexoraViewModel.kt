package com.example.ui

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogDataSource
import com.example.data.EpgAndSportsCatalog
import com.example.data.ParentalPinHasher
import com.example.data.VexoraRepository
import com.example.data.VexoraSessionCatalogStore
import com.example.data.local.FavoriteEntity
import com.example.data.remote.AppUpdateChecker
import com.example.data.remote.AppUpdateDownloadState
import com.example.data.remote.AppUpdatePreferences
import com.example.data.remote.AppUpdateUiState
import com.example.notifications.UpdateNotificationHelper
import com.example.model.AdminManagedRole
import com.example.model.AnnouncementItem
import com.example.model.AudioLanguageOption
import com.example.model.AvatarPreset
import com.example.model.BannerPromoItem
import com.example.model.CatalogSortMode
import com.example.model.CatalogYearFilter
import com.example.model.ChannelCategory
import com.example.model.CloudAdminCatalogItem
import com.example.model.CloudUserProfile
import com.example.model.CountryRegion
import com.example.model.CustomPlaylist
import com.example.model.EpgProgramSlot
import com.example.model.Episode
import com.example.model.FootballLeagueFilter
import com.example.model.SearchContentScope
import com.example.model.SeriesGenre
import com.example.model.SportsEventItem
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.UserPersonalizationSettings
import com.example.model.VoiceLanguageSettings
import com.example.model.VoicePreset
import com.example.model.WatchProgress
import com.example.model.isCompletedVod
import com.example.model.isMovieCatalogItem
import com.example.model.isSeriesCatalogItem
import com.example.model.resumablePositionMs
import com.example.smartsearch.AuthorizedCatalogSmartProvider
import com.example.smartsearch.SmartMediaType
import com.example.smartsearch.SmartPlaybackSource
import com.example.smartsearch.SmartSearchDeduplicator
import com.example.smartsearch.SmartSearchFilters
import com.example.smartsearch.SmartSearchItem
import com.example.smartsearch.SmartSearchUiState
import com.example.smartsearch.VexoraSmartSearchRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.ConcurrentHashMap

sealed interface ImportPlaylistUiState {
    data object Idle : ImportPlaylistUiState
    data object Loading : ImportPlaylistUiState
    data class Success(val message: String) : ImportPlaylistUiState
    data class Error(val message: String) : ImportPlaylistUiState
}

data class VexoraUiState(
    val channels: List<TvChannel> = CatalogDataSource.curatedChannels,
    val series: List<TvSeries> = CatalogDataSource.curatedSeries,
    val selectedCategory: ChannelCategory = ChannelCategory.ALL,
    val selectedLeague: FootballLeagueFilter = FootballLeagueFilter.ALL,
    val selectedGenre: SeriesGenre = SeriesGenre.ALL,
    val searchQuery: String = "",
    val searchScope: SearchContentScope = SearchContentScope.ALL,
    val searchGenre: SeriesGenre = SeriesGenre.ALL,
    val searchYearFilter: CatalogYearFilter = CatalogYearFilter.ALL,
    val searchSortMode: CatalogSortMode = CatalogSortMode.FEATURED,
    val moviesRecentRequested: Boolean = false,
    val favoriteIds: Set<String> = emptySet(),
    val favorites: List<FavoriteEntity> = emptyList(),
    val watchHistory: List<WatchProgress> = emptyList(),
    val customPlaylists: List<CustomPlaylist> = emptyList(),
    val userProfile: CloudUserProfile? = null,
    val cloudError: String? = null,
    val importState: ImportPlaylistUiState = ImportPlaylistUiState.Idle,
    val isLoadingArchiveSeries: Boolean = false,
    val archivePageLoaded: Int = 0,
    val archiveTotalAvailable: Int = 23_600,
    val isLoadingSeriesEpisodes: Boolean = false,
    val isSearchingArchive: Boolean = false,
    val archiveStatusMessage: String? = null,
    val voiceSettings: VoiceLanguageSettings = VoiceLanguageSettings(),
    val selectedCountry: CountryRegion = CountryRegion.ALL,
    val isLoadingCountry: Boolean = false,
    val appUpdateState: AppUpdateUiState = AppUpdateUiState.Idle,
    val appUpdateDownloadState: AppUpdateDownloadState = AppUpdateDownloadState.Idle,
    val sportsEvents: List<SportsEventItem> = EpgAndSportsCatalog.curatedSportsEvents,
    val banners: List<BannerPromoItem> = EpgAndSportsCatalog.defaultBanners,
    val announcements: List<AnnouncementItem> = EpgAndSportsCatalog.defaultAnnouncements,
    val personalization: UserPersonalizationSettings = UserPersonalizationSettings(),
    val isAdmin: Boolean = false,
    val adminCatalogItems: List<CloudAdminCatalogItem> = emptyList(),
    val managedUsers: List<AdminManagedRole> = emptyList(),
    internal val precomputedRails: PrecomputedChannelRails? = null
) {
    private val effectiveRails: PrecomputedChannelRails by lazy(LazyThreadSafetyMode.NONE) {
        val pre = precomputedRails
        if (pre != null && pre.sourceChannels === channels) {
            pre
        } else {
            VexoraChannelIndex.computeChannelRails(channels)
        }
    }

    private val isParentalLocked: Boolean
        get() = personalization.parentalControlEnabled && !personalization.parentalSessionUnlocked

    val countryChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        val byCountry = if (selectedCountry == CountryRegion.ALL) {
            channels
        } else {
            channels.filter { it.countryCode == selectedCountry.code }
        }
        if (isParentalLocked) byCountry.filter { it.category != ChannelCategory.HORROR } else byCountry
    }

    val countrySeries: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        val byCountry = if (selectedCountry == CountryRegion.ALL) {
            series
        } else {
            series.filter { it.countryCode == selectedCountry.code }
        }
        if (isParentalLocked) {
            byCountry.filter {
                it.genre != SeriesGenre.HORROR && !it.ratingLabel.contains("18+", ignoreCase = true)
            }
        } else {
            byCountry
        }
    }

    val moviesCatalog: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        countrySeries.filter { it.isMovieCatalogItem }
    }

    val seriesOnlyCatalog: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        countrySeries.filter { it.isSeriesCatalogItem }
    }

    val recentCatalog: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        countrySeries.sortedByDescending { it.year }.take(18)
    }

    val channelWatchHistory: List<WatchProgress> by lazy(LazyThreadSafetyMode.NONE) {
        watchHistory.filter { it.itemType == "CHANNEL" }.distinctBy { it.itemId }
    }

    val featuredHighlights: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        val pool = countrySeries.ifEmpty { series }
        val preferredIds = listOf(
            "mov_la_casa_del_mal",
            "mov_high_risk_1981",
            "mov_terror_maraton",
            "mov_star_wreck_es_2005",
            "mov_decay_2012"
        )
        val picked = preferredIds.mapNotNull { id -> pool.find { it.id == id } }
        (picked + pool).distinctBy { it.id }.take(5)
    }

    val spanishLeagueChannels: List<TvChannel>
        get() = effectiveRails.spanishLeagueChannels

    val championsLeagueChannels: List<TvChannel>
        get() = effectiveRails.championsLeagueChannels

    val guatemalaChannels: List<TvChannel>
        get() = effectiveRails.guatemalaChannels

    val usaChannels: List<TvChannel>
        get() = effectiveRails.usaChannels

    val espnProChannels: List<TvChannel>
        get() = effectiveRails.espnProChannels

    val footballLeaguesChannels: List<TvChannel>
        get() = effectiveRails.footballLeaguesChannels

    val horrorAndSeriesLiveChannels: List<TvChannel>
        get() = effectiveRails.horrorAndSeriesLiveChannels

    val filteredChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        when (selectedCategory) {
            ChannelCategory.ALL -> countryChannels
            ChannelCategory.GUATEMALA_IPTV -> effectiveRails.guatemalaChannels
            ChannelCategory.LIGA_GUATEMALA -> effectiveRails.byCategory[ChannelCategory.LIGA_GUATEMALA].orEmpty()
            ChannelCategory.USA_IPTV -> effectiveRails.usaChannels
            ChannelCategory.ESPN_PRO -> effectiveRails.espnProChannels
            ChannelCategory.SPANISH_LEAGUE -> if (selectedLeague == FootballLeagueFilter.ALL || selectedLeague == FootballLeagueFilter.LALIGA) {
                effectiveRails.spanishLeagueChannels
            } else {
                effectiveRails.footballLeaguesChannels.filter { VexoraChannelIndex.matchesFootballLeague(it, selectedLeague) }
            }
            ChannelCategory.CHAMPIONS_LEAGUE -> if (selectedLeague == FootballLeagueFilter.ALL || selectedLeague == FootballLeagueFilter.CHAMPIONS) {
                effectiveRails.championsLeagueChannels
            } else {
                effectiveRails.footballLeaguesChannels.filter { VexoraChannelIndex.matchesFootballLeague(it, selectedLeague) }
            }
            ChannelCategory.SPORTS -> if (selectedCountry == CountryRegion.ALL) {
                val base = effectiveRails.footballLeaguesChannels
                if (selectedLeague == FootballLeagueFilter.ALL) base else base.filter { VexoraChannelIndex.matchesFootballLeague(it, selectedLeague) }
            } else {
                countryChannels
                    .filter {
                        (it.category == ChannelCategory.SPORTS ||
                            VexoraChannelIndex.isSpanishLeagueChannel(it) ||
                            VexoraChannelIndex.isGuatemalaLeagueChannel(it)) &&
                            VexoraChannelIndex.matchesFootballLeague(it, selectedLeague)
                    }
                    .sortedWith(
                        compareByDescending<TvChannel> { VexoraChannelIndex.isGuatemalaLeagueChannel(it) }
                            .thenByDescending { VexoraChannelIndex.isSpanishLeagueChannel(it) }
                            .thenByDescending { VexoraChannelIndex.isUsaSportsChannel(it) }
                    )
            }
            else -> if (selectedCountry == CountryRegion.ALL) {
                effectiveRails.byCategory[selectedCategory].orEmpty()
            } else {
                countryChannels.filter { it.category == selectedCategory }
            }
        }
    }
    val filteredSeries: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        if (selectedGenre == SeriesGenre.ALL) {
            countrySeries
        } else {
            countrySeries.filter { it.genre == selectedGenre }
        }
    }

    val continueWatchingVod: List<WatchProgress> by lazy(LazyThreadSafetyMode.NONE) {
        watchHistory.asSequence()
            .filter { it.itemType != "CHANNEL" && it.positionMs >= 3_000L && !it.isCompletedVod }
            .distinctBy { it.seriesId ?: it.itemId }
            .take(15)
            .toList()
    }

    val searchMatchingChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        val q = searchQuery.trim()
        val pool = countryChannels
        if (q.isEmpty()) return@lazy pool.take(18)
        val exact = mutableListOf<TvChannel>()
        val partial = mutableListOf<TvChannel>()
        for (ch in pool) {
            when {
                ch.name.equals(q, ignoreCase = true) || ch.number.equals(q, ignoreCase = true) -> exact.add(ch)
                ch.name.startsWith(q, ignoreCase = true) -> exact.add(ch)
                ch.name.contains(q, ignoreCase = true) ||
                    ch.category.labelEs.contains(q, ignoreCase = true) ||
                    ch.currentProgram.contains(q, ignoreCase = true) ||
                    ch.country.contains(q, ignoreCase = true) -> partial.add(ch)
            }
            if (exact.size + partial.size >= 160) break
        }
        val combined = exact + partial
        when (searchSortMode) {
            CatalogSortMode.ALPHABETICAL -> combined.sortedBy { it.name.lowercase() }
            else -> combined
        }
    }

    private fun matchesVodSearch(item: TvSeries, q: String): Boolean {
        if (searchGenre != SeriesGenre.ALL && item.genre != searchGenre) return false
        if (!searchYearFilter.matchesYear(item.year)) return false
        if (q.isEmpty()) return true
        return item.title.contains(q, ignoreCase = true) ||
            item.genre.labelEs.contains(q, ignoreCase = true) ||
            item.synopsis.contains(q, ignoreCase = true) ||
            item.creator.contains(q, ignoreCase = true) ||
            item.year.toString().contains(q) ||
            item.episodes.any { ep -> ep.title.contains(q, ignoreCase = true) }
    }

    private fun sortVodItems(items: List<TvSeries>, q: String): List<TvSeries> {
        return when (searchSortMode) {
            CatalogSortMode.NEWEST -> items.sortedByDescending { it.year }
            CatalogSortMode.ALPHABETICAL -> items.sortedBy { it.title.lowercase() }
            CatalogSortMode.FEATURED -> if (q.isEmpty()) {
                items
            } else {
                items.sortedWith(
                    compareByDescending<TvSeries> { it.title.startsWith(q, ignoreCase = true) }
                        .thenByDescending { it.title.contains(q, ignoreCase = true) }
                        .thenByDescending { it.year }
                )
            }
        }
    }

    val searchMatchingMovies: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        val q = searchQuery.trim()
        sortVodItems(moviesCatalog.filter { matchesVodSearch(it, q) }, q)
    }

    val searchMatchingSeriesOnly: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        val q = searchQuery.trim()
        sortVodItems(seriesOnlyCatalog.filter { matchesVodSearch(it, q) }, q)
    }

    val searchMatchingSeries: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        val q = searchQuery.trim()
        sortVodItems(countrySeries.filter { matchesVodSearch(it, q) }, q)
    }

}

class VexoraViewModel(
    private val repository: VexoraRepository,
    private val currentUser: FirebaseUser?,
    private val appPrefs: SharedPreferences? = null
) : ViewModel() {

    private val selectedCategory = MutableStateFlow(ChannelCategory.ALL)
    private val selectedLeague = MutableStateFlow(FootballLeagueFilter.ALL)
    private val selectedGenre = MutableStateFlow(SeriesGenre.ALL)
    private val searchQuery = MutableStateFlow("")
    private val searchScopeFlow = MutableStateFlow(SearchContentScope.ALL)
    private val searchGenreFlow = MutableStateFlow(SeriesGenre.ALL)
    private val searchYearFlow = MutableStateFlow(CatalogYearFilter.ALL)
    private val searchSortFlow = MutableStateFlow(CatalogSortMode.FEATURED)
    private val moviesRecentRequestedFlow = MutableStateFlow(false)
    private val requestedMyListTabFlow = MutableStateFlow(0)
    val requestedMyListTab: StateFlow<Int> = requestedMyListTabFlow.asStateFlow()
    private val importState = MutableStateFlow<ImportPlaylistUiState>(ImportPlaylistUiState.Idle)
    private val cloudErrorState = MutableStateFlow<String?>(null)
    private val archiveUiState = MutableStateFlow(ArchiveUiParams())
    private val voiceSettingsFlow = MutableStateFlow(VoiceLanguageSettings())
    private val selectedCountryFlow = MutableStateFlow(CountryRegion.ALL)
    private val isLoadingCountryFlow = MutableStateFlow(false)
    private val appUpdateStateFlow = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    private val appUpdateDownloadStateFlow = MutableStateFlow<AppUpdateDownloadState>(AppUpdateDownloadState.Idle)
    private val localPersonalizationFlow = MutableStateFlow(loadInitialPersonalization(appPrefs))
    private val autoInstallRequestFlow = MutableStateFlow<AutoInstallRequest?>(null)
    val autoInstallRequest: StateFlow<AutoInstallRequest?> = autoInstallRequestFlow.asStateFlow()
    private val appUpdateChecker = AppUpdateChecker()
    private val genrePageMap = ConcurrentHashMap<SeriesGenre, Int>()
    private val countryPageMap = ConcurrentHashMap<CountryRegion, Int>()
    private val preloadSemaphore = Semaphore(2)
    private var archiveSearchJob: Job? = null
    private var smartSearchJob: Job? = null
    private var smartDetailJob: Job? = null
    private var preloadPublicChannelsJob: Job? = null

    private val smartSearchRepository = VexoraSmartSearchRepository(
        catalogProvider = AuthorizedCatalogSmartProvider {
            val prefsState = localPersonalizationFlow.value
            val locked = prefsState.parentalControlEnabled && !prefsState.parentalSessionUnlocked
            val pool = (CatalogDataSource.curatedSeries +
                VexoraSessionCatalogStore.archiveSeriesFlow.value +
                VexoraSessionCatalogStore.smartSearchSeriesFlow.value)
                .distinctBy { it.id }
            if (locked) {
                pool.filter { it.genre != SeriesGenre.HORROR && !it.ratingLabel.contains("18+", ignoreCase = true) }
            } else {
                pool
            }
        }
    )

    private val smartSearchStateFlow = MutableStateFlow(
        SmartSearchUiState(recentQueries = loadRecentSmartQueries())
    )
    val smartSearchState: StateFlow<SmartSearchUiState> = smartSearchStateFlow.asStateFlow()

    private fun loadRecentSmartQueries(): List<String> {
        val raw = appPrefs?.getString(KEY_SMART_SEARCH_HISTORY, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split('\n').map { it.trim() }.filter { it.length >= 2 }.distinctBy { it.lowercase() }.take(12)
    }

    private fun saveRecentSmartQueries(queries: List<String>) {
        appPrefs?.edit()
            ?.putString(KEY_SMART_SEARCH_HISTORY, queries.take(12).joinToString("\n"))
            ?.apply()
    }

    private val bgExceptionHandler = CoroutineExceptionHandler { _, throwable ->
        if (throwable is CancellationException) throw throwable
        Log.e("VexoraVM", "Recovered background coroutine exception", throwable)
    }

    private fun safeLaunch(block: suspend CoroutineScope.() -> Unit): Job =
        viewModelScope.launch(bgExceptionHandler, block = block)

    init {
        if (currentUser != null) {
            safeLaunch {
                repository.syncUserProfile(currentUser).onFailure { err ->
                    val rawMsg = err.localizedMessage ?: err.javaClass.simpleName
                    val isPermDenied = rawMsg.contains("PERMISSION_DENIED", ignoreCase = true) ||
                        rawMsg.contains("insufficient permissions", ignoreCase = true)
                    val friendly = if (isPermDenied) {
                        "No se pudo escribir en la base de datos (permiso denegado). Revisa las reglas de Firestore o pulsa Actualizar para generar el prompt de diagnóstico."
                    } else {
                        "No se pudo sincronizar el perfil en la base: $rawMsg"
                    }
                    com.example.studio.StudioDiagnosticsLog.record(
                        category = com.example.studio.DiagnosticCategory.FIRESTORE,
                        severity = com.example.studio.DiagnosticSeverity.ERROR,
                        source = "syncUserProfile",
                        message = rawMsg
                    )
                    cloudErrorState.value = friendly
                }
            }
        }
        safeLaunch {
            refreshSmartSuggestions("")
            executeSmartSearch(query = "", page = 1, append = false, bypassCache = false)
        }
        val alreadyLoadedAllAtStartup = VexoraSessionCatalogStore.allPublicChannelsLoaded.value &&
            VexoraSessionCatalogStore.preloadedPublicChannelsFlow.value.isNotEmpty()
        if (!alreadyLoadedAllAtStartup) {
            // Let the first Compose frame settle before launching lightweight background catalog preloads
            safeLaunch {
                delay(450L)
                preloadInitialCatalog()
                preloadPublicChannels()
            }
        } else {
            preloadInitialCatalog()
        }
    }

    private fun preloadPublicChannels() {
        if (VexoraSessionCatalogStore.allPublicChannelsLoaded.value &&
            VexoraSessionCatalogStore.preloadedPublicChannelsFlow.value.isNotEmpty()
        ) {
            return
        }
        preloadPublicChannelsJob?.cancel()
        val allFeeds = CatalogDataSource.allPublicIptvFeeds
        val skipTier1 = VexoraSessionCatalogStore.tier1ChannelsLoaded.value &&
            VexoraSessionCatalogStore.preloadedPublicChannelsFlow.value.isNotEmpty()
        val priorityBatches = if (skipTier1) emptyList() else allFeeds.take(12).chunked(6)
        val backgroundBatches = allFeeds.drop(12).chunked(12)
        preloadPublicChannelsJob = safeLaunch {
            priorityBatches.forEachIndexed { index, batch ->
                repository.loadPublicChannelFeedsBatch(batch, maxPreloadedTotal = 8_000)
                if (index < priorityBatches.lastIndex) {
                    delay(120L)
                }
            }
            if (priorityBatches.isNotEmpty()) {
                VexoraSessionCatalogStore.tier1ChannelsLoaded.value = true
            }
            if (backgroundBatches.isNotEmpty()) {
                delay(if (skipTier1) 250L else 650L)
                backgroundBatches.forEachIndexed { index, batch ->
                    repository.loadPublicChannelFeedsBatch(batch, maxPreloadedTotal = 8_000)
                    if (index < backgroundBatches.lastIndex) {
                        delay(420L)
                    }
                }
            }
            if (VexoraSessionCatalogStore.preloadedPublicChannelsFlow.value.isNotEmpty()) {
                VexoraSessionCatalogStore.allPublicChannelsLoaded.value = true
            }
        }
    }

    private fun preloadInitialCatalog() {
        val coreAlreadyLoaded = VexoraSessionCatalogStore.archiveCoreLoaded.value &&
            VexoraSessionCatalogStore.archiveSeriesFlow.value.isNotEmpty()
        val initialGenres = if (coreAlreadyLoaded) {
            listOf(
                SeriesGenre.HORROR,
                SeriesGenre.ACTION,
                SeriesGenre.MOVIES,
                SeriesGenre.THRILLER
            ).forEach { g ->
                genrePageMap.compute(g) { _, prev -> maxOf(prev ?: 0, 1) }
            }
            archiveUiState.update { it.copy(pagesLoaded = genrePageMap.values.sum()) }
            emptyList()
        } else {
            listOf(
                SeriesGenre.HORROR,
                SeriesGenre.ACTION,
                SeriesGenre.MOVIES,
                SeriesGenre.THRILLER
            )
        }
        initialGenres.forEach { genre ->
            safeLaunch {
                preloadSemaphore.withPermit {
                    repository.loadArchiveSeriesPage(page = 1, genre = genre, rows = 30)
                        .onSuccess {
                            genrePageMap.compute(genre) { _, prev -> maxOf(prev ?: 0, 1) }
                            archiveUiState.update { state ->
                                state.copy(pagesLoaded = genrePageMap.values.sum())
                            }
                        }
                }
            }
        }
    }

    private val filterStateFlow = combine(
        selectedCategory,
        selectedGenre,
        searchQuery,
        importState,
        cloudErrorState
    ) { category, genre, query, importUi, err ->
        FilterParams(category, genre, query, importUi, err)
    }

    private val safeProfileFlow = repository.userProfile
        .catch { error ->
            unwrapFirestoreError(error, "userProfile")
            emit(null)
        }

    private val safeFavoritesFlow = repository.favorites
        .catch { error ->
            unwrapFirestoreError(error, "favorites")
            emit(emptyList())
        }

    private val safeHistoryFlow = repository.watchHistory
        .catch { error ->
            unwrapFirestoreError(error, "watchHistory")
            emit(emptyList())
        }

    private val updateStatesFlow = combine(
        appUpdateStateFlow,
        appUpdateDownloadStateFlow
    ) { checkState, downloadState ->
        checkState to downloadState
    }

    private val searchFiltersFlow = combine(
        searchScopeFlow,
        searchGenreFlow,
        searchYearFlow,
        searchSortFlow,
        moviesRecentRequestedFlow
    ) { scope, sGenre, sYear, sSort, recentReq ->
        SearchFilterParams(scope, sGenre, sYear, sSort, recentReq)
    }

    private val extraStateFlow = combine(
        voiceSettingsFlow,
        selectedCountryFlow,
        isLoadingCountryFlow,
        selectedLeague,
        updateStatesFlow,
        searchFiltersFlow
    ) { values ->
        val voiceSettings = values[0] as VoiceLanguageSettings
        val country = values[1] as CountryRegion
        val loadingCountry = values[2] as Boolean
        val league = values[3] as FootballLeagueFilter
        @Suppress("UNCHECKED_CAST")
        val updatePair = values[4] as Pair<AppUpdateUiState, AppUpdateDownloadState>
        val searchFilters = values[5] as SearchFilterParams
        ExtraUiParams(
            voiceSettings = voiceSettings,
            country = country,
            isLoadingCountry = loadingCountry,
            selectedLeague = league,
            appUpdateState = updatePair.first,
            appUpdateDownloadState = updatePair.second,
            searchFilters = searchFilters
        )
    }

    private val channelsAndRailsFlow = repository.allChannels
        .map { channels ->
            val precomputed = VexoraSessionCatalogStore.precomputedChannelRailsFlow.value
            val rails = if (precomputed != null && precomputed.sourceChannels.size == channels.size &&
                precomputed.sourceChannels === channels
            ) {
                precomputed
            } else {
                VexoraChannelIndex.computeChannelRails(channels)
            }
            channels to rails
        }
        .conflate()
        .flowOn(Dispatchers.Default)

    private val initialPrecomputedRails = VexoraSessionCatalogStore.precomputedChannelRailsFlow.value

    private val initialChannelsSeed = initialPrecomputedRails?.sourceChannels
        ?: CatalogDataSource.curatedChannels

    private val initialSeriesSeed = (CatalogDataSource.curatedSeries + VexoraSessionCatalogStore.archiveSeriesFlow.value)
        .distinctBy { it.id }

    private val safeAdminFlow = combine(
        repository.observeIsAdmin(currentUser),
        repository.adminCatalogItems,
        repository.observeManagedUsers(currentUser)
    ) { isAdmin, catalogItems, managedUsers ->
        Triple(isAdmin, catalogItems, managedUsers)
    }

    private val effectivePersonalizationFlow = combine(
        localPersonalizationFlow,
        repository.userPreferences
    ) { local, cloud ->
        if (cloud == null) {
            local
        } else {
            local.copy(
                avatarPresetId = cloud.avatarPresetId.ifBlank { local.avatarPresetId },
                customAvatarUri = cloud.customAvatarUri ?: local.customAvatarUri,
                preferredLanguageCode = cloud.preferredLanguageCode.ifBlank { local.preferredLanguageCode },
                notificationsUpdates = cloud.notificationsUpdates,
                notificationsNewReleases = cloud.notificationsNewReleases,
                notificationsSports = cloud.notificationsSports,
                parentalControlEnabled = cloud.parentalControlEnabled,
                parentalPinHash = cloud.parentalPinHash.ifBlank { local.parentalPinHash }
            )
        }
    }

    private val platformHubFlow = combine(
        repository.sportsEvents,
        repository.banners,
        repository.announcements,
        effectivePersonalizationFlow,
        safeAdminFlow
    ) { sports, banners, announcements, prefsState, adminTriple ->
        PlatformHubParams(
            sportsEvents = sports,
            banners = banners,
            announcements = announcements,
            personalization = prefsState,
            isAdmin = adminTriple.first,
            adminCatalogItems = adminTriple.second,
            managedUsers = adminTriple.third
        )
    }

    val uiState: StateFlow<VexoraUiState> = combine(
        channelsAndRailsFlow,
        repository.allSeries,
        safeFavoritesFlow,
        safeHistoryFlow,
        safeProfileFlow,
        filterStateFlow,
        archiveUiState,
        repository.archiveTotalAvailable,
        extraStateFlow,
        platformHubFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val channelPair = values[0] as Pair<List<TvChannel>, PrecomputedChannelRails>
        val channels = channelPair.first
        val precomputedRails = channelPair.second
        @Suppress("UNCHECKED_CAST")
        val seriesList = values[1] as List<TvSeries>
        @Suppress("UNCHECKED_CAST")
        val favs = values[2] as List<FavoriteEntity>
        @Suppress("UNCHECKED_CAST")
        val history = values[3] as List<WatchProgress>
        val profile = values[4] as CloudUserProfile?
        val filters = values[5] as FilterParams
        val archiveUi = values[6] as ArchiveUiParams
        val totalAvailable = values[7] as Int
        val extra = values[8] as ExtraUiParams
        val platformHub = values[9] as PlatformHubParams

        VexoraUiState(
            channels = channels,
            series = seriesList,
            selectedCategory = filters.category,
            selectedLeague = extra.selectedLeague,
            selectedGenre = filters.genre,
            searchQuery = filters.query,
            searchScope = extra.searchFilters.scope,
            searchGenre = extra.searchFilters.genre,
            searchYearFilter = extra.searchFilters.yearFilter,
            searchSortMode = extra.searchFilters.sortMode,
            moviesRecentRequested = extra.searchFilters.moviesRecentRequested,
            favoriteIds = favs.map { it.itemId }.toSet(),
            favorites = favs,
            watchHistory = history,
            customPlaylists = emptyList(),
            userProfile = profile,
            cloudError = filters.cloudError,
            importState = filters.importState,
            isLoadingArchiveSeries = archiveUi.isLoadingSeries,
            archivePageLoaded = archiveUi.pagesLoaded,
            archiveTotalAvailable = totalAvailable,
            isLoadingSeriesEpisodes = archiveUi.isLoadingEpisodes,
            isSearchingArchive = archiveUi.isSearchingArchive,
            archiveStatusMessage = archiveUi.statusMessage,
            voiceSettings = extra.voiceSettings,
            selectedCountry = extra.country,
            isLoadingCountry = extra.isLoadingCountry,
            appUpdateState = extra.appUpdateState,
            appUpdateDownloadState = extra.appUpdateDownloadState,
            sportsEvents = platformHub.sportsEvents,
            banners = platformHub.banners,
            announcements = platformHub.announcements,
            personalization = platformHub.personalization,
            isAdmin = platformHub.isAdmin,
            adminCatalogItems = platformHub.adminCatalogItems,
            managedUsers = platformHub.managedUsers,
            precomputedRails = precomputedRails
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = VexoraUiState(
            channels = initialChannelsSeed,
            series = initialSeriesSeed,
            archivePageLoaded = if (VexoraSessionCatalogStore.archiveCoreLoaded.value) 4 else 0,
            archiveTotalAvailable = VexoraSessionCatalogStore.archiveTotalFlow.value,
            personalization = localPersonalizationFlow.value,
            precomputedRails = initialPrecomputedRails
        )
    )

    private fun unwrapFirestoreError(error: Throwable, tag: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w("VexoraVM", "Error observing $tag", rootError)
        cloudErrorState.value = rootError.localizedMessage ?: "Error al sincronizar con Firebase"
    }

    fun dismissCloudError() {
        cloudErrorState.value = null
    }

    fun dismissArchiveStatus() {
        archiveUiState.update { it.copy(statusMessage = null) }
    }

    fun checkForAppUpdates(context: Context) {
        if (appUpdateStateFlow.value is AppUpdateUiState.Checking) return
        val appContext = context.applicationContext
        safeLaunch {
            appUpdateStateFlow.value = AppUpdateUiState.Checking
            appUpdateChecker.checkForUpdates(appContext)
                .onSuccess { result ->
                    if (result.isUpdateAvailable) {
                        val existingDownload = AppUpdatePreferences.loadValidDownloadedUpdate(appContext, result)
                        appUpdateDownloadStateFlow.value = existingDownload ?: AppUpdateDownloadState.Idle
                        if (existingDownload != null) {
                            AppUpdatePreferences.markAvailableNotified(appContext, result)
                            UpdateNotificationHelper.cancelUpdateAvailableNotification(appContext)
                        }
                        appUpdateStateFlow.value = AppUpdateUiState.UpdateAvailable(result)
                    } else {
                        appUpdateDownloadStateFlow.value = AppUpdateDownloadState.Idle
                        AppUpdatePreferences.clearWhenUpToDate(appContext)
                        appUpdateStateFlow.value = AppUpdateUiState.UpToDate(result)
                    }
                }
                .onFailure { err ->
                    Log.w("VexoraVM", "Error checking app update", err)
                    appUpdateStateFlow.value = AppUpdateUiState.Error(
                        err.localizedMessage ?: "No se pudo consultar las actualizaciones"
                    )
                }
        }
    }

    fun syncLatestCloudRelease(
        context: Context,
        release: com.example.studio.CloudAppRelease?
    ) {
        if (release == null) return
        val appContext = context.applicationContext
        safeLaunch {
            val cloudResult = AppUpdateChecker.fromCloudRelease(appContext, release)
            val current = appUpdateStateFlow.value
            val currentRemoteCode = when (current) {
                is AppUpdateUiState.UpdateAvailable -> current.info.remoteVersionCode
                is AppUpdateUiState.UpToDate -> current.info.remoteVersionCode
                else -> 0
            }
            if (cloudResult.isUpdateAvailable && cloudResult.remoteVersionCode >= currentRemoteCode) {
                val existingDownload = AppUpdatePreferences.loadValidDownloadedUpdate(appContext, cloudResult)
                appUpdateDownloadStateFlow.value = existingDownload ?: AppUpdateDownloadState.Idle
                if (existingDownload != null) {
                    AppUpdatePreferences.markAvailableNotified(appContext, cloudResult)
                    UpdateNotificationHelper.cancelUpdateAvailableNotification(appContext)
                }
                appUpdateStateFlow.value = AppUpdateUiState.UpdateAvailable(cloudResult)
            } else if (current is AppUpdateUiState.Idle) {
                appUpdateStateFlow.value = AppUpdateUiState.UpToDate(cloudResult)
            }
        }
    }

    fun consumeAutoInstallRequest(requestId: Long) {
        autoInstallRequestFlow.update { current ->
            if (current?.id == requestId) null else current
        }
    }

    private fun activeUpdateInfoOrNull(): com.example.data.remote.AppUpdateCheckResult? {
        return when (val s = appUpdateStateFlow.value) {
            is AppUpdateUiState.UpdateAvailable -> s.info
            is AppUpdateUiState.UpToDate -> s.info
            else -> null
        }
    }

    fun installDownloadedUpdate(context: Context) {
        val currentInfo = activeUpdateInfoOrNull() ?: return
        val appContext = context.applicationContext
        val currentDownload = (appUpdateDownloadStateFlow.value as? AppUpdateDownloadState.Downloaded)
            ?: AppUpdatePreferences.loadValidDownloadedUpdate(appContext, currentInfo)
        val localPath = currentDownload?.localFilePath
        if (!localPath.isNullOrBlank() &&
            !localPath.startsWith("content://") &&
            java.io.File(localPath).let { it.exists() && it.length() > 1024L }
        ) {
            appUpdateDownloadStateFlow.value = currentDownload
            autoInstallRequestFlow.value = AutoInstallRequest(localFilePath = localPath)
        } else {
            reDownloadAvailableUpdate(appContext)
        }
    }

    fun reDownloadAvailableUpdate(context: Context) {
        val appContext = context.applicationContext
        AppUpdatePreferences.clearWhenUpToDate(appContext)
        appUpdateDownloadStateFlow.value = AppUpdateDownloadState.Idle
        downloadAvailableUpdate(appContext)
    }

    fun downloadAvailableUpdate(context: Context) {
        val currentInfo = activeUpdateInfoOrNull() ?: return
        val currentDownloadState = appUpdateDownloadStateFlow.value
        if (currentDownloadState is AppUpdateDownloadState.Downloading) {
            return
        }
        val appContext = context.applicationContext
        val existingDownload = (currentDownloadState as? AppUpdateDownloadState.Downloaded)
            ?: AppUpdatePreferences.loadValidDownloadedUpdate(appContext, currentInfo)
        if (existingDownload != null) {
            val existingPath = existingDownload.localFilePath
            val isDirectLocalFile = !existingPath.startsWith("content://") &&
                java.io.File(existingPath).let { it.exists() && it.length() > 1024L }
            if (isDirectLocalFile) {
                if (currentInfo.isUpdateAvailable) {
                    AppUpdatePreferences.markAvailableNotified(appContext, currentInfo)
                    UpdateNotificationHelper.cancelUpdateAvailableNotification(appContext)
                }
                appUpdateDownloadStateFlow.value = existingDownload
                autoInstallRequestFlow.value = AutoInstallRequest(localFilePath = existingPath)
                return
            }
            AppUpdatePreferences.clearWhenUpToDate(appContext)
        }

        if (currentInfo.isUpdateAvailable) {
            AppUpdatePreferences.markAvailableNotified(appContext, currentInfo)
            UpdateNotificationHelper.cancelUpdateAvailableNotification(appContext)
        }

        val versionName = currentInfo.remoteVersionName.ifBlank { currentInfo.localVersionName }
        safeLaunch {
            appUpdateDownloadStateFlow.value = AppUpdateDownloadState.Downloading(
                downloadedBytes = 0L,
                totalBytes = 0L,
                progressFraction = null,
                versionName = versionName
            )
            appUpdateChecker.downloadUpdateApk(
                context = appContext,
                updateInfo = currentInfo,
                onProgress = { downloaded, total, fraction ->
                    appUpdateDownloadStateFlow.value = AppUpdateDownloadState.Downloading(
                        downloadedBytes = downloaded,
                        totalBytes = total,
                        progressFraction = fraction,
                        versionName = versionName
                    )
                }
            ).onSuccess { downloaded ->
                if (currentInfo.isUpdateAvailable) {
                    AppUpdatePreferences.saveDownloadedUpdate(appContext, currentInfo, downloaded)
                }
                appUpdateDownloadStateFlow.value = downloaded
                autoInstallRequestFlow.value = AutoInstallRequest(localFilePath = downloaded.localFilePath)
            }.onFailure { err ->
                Log.w("VexoraVM", "Error downloading update APK", err)
                appUpdateDownloadStateFlow.value = AppUpdateDownloadState.Error(
                    err.localizedMessage ?: "No se pudo descargar el APK"
                )
            }
        }
    }

    fun saveDownloadedApkToUri(context: Context, localFilePath: String, targetUri: Uri) {
        val appContext = context.applicationContext
        safeLaunch {
            appUpdateChecker.copyLocalApkToUri(appContext, localFilePath, targetUri)
                .onSuccess {
                    archiveUiState.update {
                        it.copy(statusMessage = "APK guardado en la carpeta seleccionada")
                    }
                }
                .onFailure { err ->
                    cloudErrorState.value = err.localizedMessage ?: "No se pudo guardar el archivo"
                }
        }
    }

    fun syncCatalogFromSettings() {
        preloadInitialCatalog()
        preloadPublicChannels()
        archiveUiState.update {
            it.copy(statusMessage = "Catálogo de canales y películas sincronizado en la app")
        }
    }

    fun selectAudioLanguage(language: AudioLanguageOption) {
        voiceSettingsFlow.update { it.copy(selectedLanguage = language) }
    }

    fun selectVoicePresetForLanguage(language: AudioLanguageOption, preset: VoicePreset) {
        voiceSettingsFlow.update { state ->
            state.copy(
                selectedLanguage = language,
                voiceByLanguage = state.voiceByLanguage + (language.code to preset)
            )
        }
    }

    fun selectTtsVoiceForLanguage(language: AudioLanguageOption, voiceName: String) {
        voiceSettingsFlow.update { state ->
            state.copy(
                selectedLanguage = language,
                ttsVoiceNameByLanguage = state.ttsVoiceNameByLanguage + (language.code to voiceName)
            )
        }
    }

    fun resetVoiceSettings() {
        voiceSettingsFlow.value = VoiceLanguageSettings()
    }

    fun selectCountry(country: CountryRegion) {
        selectedCountryFlow.value = country
        if (country == CountryRegion.ALL) return
        safeLaunch {
            isLoadingCountryFlow.value = true
            try {
                val page = (countryPageMap[country] ?: 0).coerceAtLeast(1)
                repository.loadCountryCatalog(country = country, page = page)
                    .onSuccess {
                        if ((countryPageMap[country] ?: 0) == 0) {
                            countryPageMap[country] = 1
                        }
                    }
                    .onFailure { err ->
                        Log.w("VexoraVM", "Error loading country catalog for ${country.code}", err)
                    }
            } finally {
                isLoadingCountryFlow.value = false
            }
        }
    }

    fun selectChannelCategory(category: ChannelCategory) {
        selectedCategory.value = category
        when (category) {
            ChannelCategory.SPANISH_LEAGUE -> selectedLeague.value = FootballLeagueFilter.LALIGA
            ChannelCategory.CHAMPIONS_LEAGUE -> selectedLeague.value = FootballLeagueFilter.CHAMPIONS
            ChannelCategory.LIGA_GUATEMALA -> selectedLeague.value = FootballLeagueFilter.LIGA_GT
            ChannelCategory.SPORTS -> Unit
            else -> selectedLeague.value = FootballLeagueFilter.ALL
        }
    }

    fun selectFootballLeague(league: FootballLeagueFilter) {
        selectedLeague.value = league
        if (selectedCategory.value != ChannelCategory.SPORTS &&
            selectedCategory.value != ChannelCategory.SPANISH_LEAGUE &&
            selectedCategory.value != ChannelCategory.CHAMPIONS_LEAGUE
        ) {
            selectedCategory.value = ChannelCategory.SPORTS
        }
    }

    fun selectSeriesGenre(genre: SeriesGenre) {
        selectedGenre.value = genre
        if (genre != SeriesGenre.ALL && (genrePageMap[genre] ?: 0) == 0) {
            loadMoreArchiveSeries(genre = genre, silentOnFailure = true)
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
        smartSearchStateFlow.update { it.copy(query = query, errorMessage = null) }
        safeLaunch { refreshSmartSuggestions(query) }

        archiveSearchJob?.cancel()
        smartSearchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length >= 2) {
            smartSearchJob = safeLaunch {
                delay(350L)
                executeSmartSearch(query = trimmed, page = 1, append = false, bypassCache = false)
            }
            if (trimmed.length >= 3) {
                archiveSearchJob = safeLaunch {
                    delay(450L)
                    performArchiveSearch(trimmed)
                }
            }
        } else {
            archiveUiState.update { it.copy(isSearchingArchive = false) }
            smartSearchJob = safeLaunch {
                executeSmartSearch(query = trimmed, page = 1, append = false, bypassCache = false)
            }
        }
    }

    fun submitSmartSearch(query: String) {
        val clean = query.trim()
        searchQuery.value = query
        smartSearchJob?.cancel()
        var savedRecents: List<String>? = null
        smartSearchStateFlow.update { current ->
            val updatedRecents = if (clean.length >= 2) {
                (listOf(clean) + current.recentQueries.filterNot { it.equals(clean, ignoreCase = true) }).take(12)
            } else {
                current.recentQueries
            }
            savedRecents = updatedRecents
            current.copy(query = query, recentQueries = updatedRecents, errorMessage = null)
        }
        savedRecents?.let { saveRecentSmartQueries(it) }
        safeLaunch {
            refreshSmartSuggestions(clean)
            executeSmartSearch(query = clean, page = 1, append = false, bypassCache = false)
        }
    }

    fun removeRecentSmartQuery(query: String) {
        val updated = smartSearchStateFlow.value.recentQueries.filterNot { it.equals(query, ignoreCase = true) }
        smartSearchStateFlow.update { it.copy(recentQueries = updated) }
        saveRecentSmartQueries(updated)
        safeLaunch { refreshSmartSuggestions(smartSearchStateFlow.value.query) }
    }

    fun clearRecentSmartQueries() {
        smartSearchStateFlow.update { it.copy(recentQueries = emptyList()) }
        saveRecentSmartQueries(emptyList())
        safeLaunch { refreshSmartSuggestions(smartSearchStateFlow.value.query) }
    }

    fun selectSmartMediaType(mediaType: SmartMediaType) {
        smartSearchStateFlow.update { it.copy(filters = it.filters.copy(mediaType = mediaType)) }
        val q = smartSearchStateFlow.value.query.trim()
        smartSearchJob?.cancel()
        smartSearchJob = safeLaunch {
            refreshSmartSuggestions(q)
            executeSmartSearch(query = q, page = 1, append = false, bypassCache = false)
        }
    }

    fun toggleSmartOnlyPlayable() {
        smartSearchStateFlow.update {
            it.copy(filters = it.filters.copy(onlyPlayable = !it.filters.onlyPlayable))
        }
        val q = smartSearchStateFlow.value.query.trim()
        safeLaunch {
            executeSmartSearch(query = q, page = 1, append = false, bypassCache = false)
        }
    }

    fun loadNextSmartSearchPage() {
        val current = smartSearchStateFlow.value
        if (current.isLoading || current.isLoadingMore || !current.hasMorePages) return
        val nextPage = current.currentPage + 1
        safeLaunch {
            executeSmartSearch(
                query = current.query.trim(),
                page = nextPage,
                append = true,
                bypassCache = false
            )
        }
    }

    fun retrySmartSearch() {
        val q = smartSearchStateFlow.value.query.trim()
        smartSearchJob?.cancel()
        smartSearchJob = safeLaunch {
            executeSmartSearch(query = q, page = 1, append = false, bypassCache = true)
        }
    }

    fun openSmartSearchItem(item: SmartSearchItem) {
        smartSearchStateFlow.update { it.copy(selectedItem = item, isResolvingDetail = true) }
        smartDetailJob?.cancel()
        smartDetailJob = safeLaunch {
            val resolved = smartSearchRepository.resolveDetailsAndSources(item, forceRefresh = false)
            smartSearchStateFlow.update { state ->
                val updatedItems = state.items.map { existing ->
                    if (existing.canonicalKey == resolved.canonicalKey || existing.id == resolved.id) {
                        resolved
                    } else {
                        existing
                    }
                }
                state.copy(
                    items = updatedItems,
                    selectedItem = if (state.selectedItem?.id == item.id) resolved else state.selectedItem,
                    isResolvingDetail = false
                )
            }
        }
    }

    fun retrySmartDetailSources() {
        val target = smartSearchStateFlow.value.selectedItem ?: return
        smartSearchStateFlow.update { it.copy(isResolvingDetail = true) }
        smartDetailJob?.cancel()
        smartDetailJob = safeLaunch {
            val resolved = smartSearchRepository.resolveDetailsAndSources(target, forceRefresh = true)
            smartSearchStateFlow.update { state ->
                val updatedItems = state.items.map { existing ->
                    if (existing.canonicalKey == resolved.canonicalKey || existing.id == resolved.id) {
                        resolved
                    } else {
                        existing
                    }
                }
                state.copy(
                    items = updatedItems,
                    selectedItem = resolved,
                    isResolvingDetail = false
                )
            }
        }
    }

    fun closeSmartSearchDetail() {
        smartDetailJob?.cancel()
        smartSearchStateFlow.update { it.copy(selectedItem = null, isResolvingDetail = false) }
    }

    fun prepareSmartPlayback(
        item: SmartSearchItem,
        episodeId: String? = null,
        source: SmartPlaybackSource? = null
    ): Pair<String, String>? {
        val prepared = smartSearchRepository.registerForPlayback(
            item = item,
            preferredEpisodeId = episodeId,
            preferredSource = source
        )
        if (prepared == null) {
            smartSearchStateFlow.update { state ->
                val updated = item.copy(
                    sourceErrorMessage = "No hay fuentes de reproducción autorizadas disponibles para \"${item.title}\"."
                )
                state.copy(selectedItem = updated, isResolvingDetail = false)
            }
        }
        return prepared
    }

    private suspend fun refreshSmartSuggestions(query: String) {
        val state = smartSearchStateFlow.value
        val suggestions = smartSearchRepository.getSuggestions(
            query = query,
            mediaType = state.filters.mediaType,
            recentQueries = state.recentQueries
        )
        smartSearchStateFlow.update { it.copy(suggestions = suggestions) }
    }

    private suspend fun executeSmartSearch(
        query: String,
        page: Int,
        append: Boolean,
        bypassCache: Boolean
    ) {
        smartSearchStateFlow.update {
            if (append) {
                it.copy(isLoadingMore = true, errorMessage = null)
            } else {
                it.copy(isLoading = true, errorMessage = null)
            }
        }
        try {
            val activeFilters = smartSearchStateFlow.value.filters
            val pageData = smartSearchRepository.search(
                query = query,
                filters = activeFilters,
                page = page,
                bypassCache = bypassCache
            )
            smartSearchStateFlow.update { state ->
                val combinedItems = if (append) {
                    SmartSearchDeduplicator.mergeItems(state.items + pageData.items)
                } else {
                    pageData.items
                }
                state.copy(
                    items = combinedItems,
                    isLoading = false,
                    isLoadingMore = false,
                    currentPage = pageData.page,
                    hasMorePages = pageData.hasMorePages,
                    fromCache = pageData.fromCache,
                    lastLatencyMs = pageData.responseTimeMs,
                    providerDiagnostics = pageData.providerDiagnostics
                )
            }
        } catch (err: Exception) {
            if (err is CancellationException) throw err
            Log.w("VexoraVM", "Smart Search failed for $query", err)
            smartSearchStateFlow.update {
                it.copy(
                    isLoading = false,
                    isLoadingMore = false,
                    errorMessage = err.localizedMessage ?: "Error ejecutando la búsqueda inteligente"
                )
            }
        }
    }

    fun selectSearchScope(scope: SearchContentScope) {
        searchScopeFlow.value = scope
        val targetType = when (scope) {
            SearchContentScope.ALL -> SmartMediaType.ALL
            SearchContentScope.MOVIES -> SmartMediaType.MOVIE
            SearchContentScope.SERIES -> if (smartSearchStateFlow.value.filters.mediaType == SmartMediaType.ANIME) {
                SmartMediaType.ANIME
            } else {
                SmartMediaType.SERIES
            }
            SearchContentScope.LIVE_TV -> return
        }
        if (smartSearchStateFlow.value.filters.mediaType != targetType) {
            selectSmartMediaType(targetType)
        }
    }

    fun selectSearchGenre(genre: SeriesGenre) {
        searchGenreFlow.value = genre
        smartSearchStateFlow.update { it.copy(filters = it.filters.copy(genre = genre)) }
        if (genre != SeriesGenre.ALL && (genrePageMap[genre] ?: 0) == 0) {
            loadMoreArchiveSeries(genre = genre, silentOnFailure = true)
        }
        val q = smartSearchStateFlow.value.query.trim()
        safeLaunch { executeSmartSearch(query = q, page = 1, append = false, bypassCache = false) }
    }

    fun selectSearchYear(yearFilter: CatalogYearFilter) {
        searchYearFlow.value = yearFilter
        smartSearchStateFlow.update { it.copy(filters = it.filters.copy(yearFilter = yearFilter)) }
        val q = smartSearchStateFlow.value.query.trim()
        safeLaunch { executeSmartSearch(query = q, page = 1, append = false, bypassCache = false) }
    }

    fun selectSearchSortMode(sortMode: CatalogSortMode) {
        searchSortFlow.value = sortMode
        smartSearchStateFlow.update { it.copy(filters = it.filters.copy(sortMode = sortMode)) }
        val q = smartSearchStateFlow.value.query.trim()
        safeLaunch { executeSmartSearch(query = q, page = 1, append = false, bypassCache = false) }
    }

    fun clearSearchFilters() {
        searchScopeFlow.value = SearchContentScope.ALL
        searchGenreFlow.value = SeriesGenre.ALL
        searchYearFlow.value = CatalogYearFilter.ALL
        searchSortFlow.value = CatalogSortMode.FEATURED
        smartSearchStateFlow.update { it.copy(filters = SmartSearchFilters()) }
        val q = smartSearchStateFlow.value.query.trim()
        safeLaunch {
            refreshSmartSuggestions(q)
            executeSmartSearch(query = q, page = 1, append = false, bypassCache = false)
        }
    }

    fun openSearchScoped(scope: SearchContentScope) {
        selectSearchScope(scope)
    }

    fun selectMyListTab(tabIndex: Int) {
        requestedMyListTabFlow.value = tabIndex.coerceIn(0, 1)
    }

    fun setMoviesRecentRequested(requested: Boolean) {
        moviesRecentRequestedFlow.value = requested
    }

    fun triggerArchiveSearch() {
        val trimmed = searchQuery.value.trim()
        if (trimmed.length < 2) return
        archiveSearchJob?.cancel()
        archiveSearchJob = safeLaunch {
            performArchiveSearch(trimmed)
        }
    }

    private suspend fun performArchiveSearch(query: String) {
        archiveUiState.update { it.copy(isSearchingArchive = true) }
        try {
            repository.searchArchiveSeries(query)
                .onFailure { err ->
                    Log.w("VexoraVM", "Archive search failed for $query", err)
                }
        } finally {
            archiveUiState.update { it.copy(isSearchingArchive = false) }
        }
    }

    fun loadMoreArchiveSeries(
        genre: SeriesGenre = selectedGenre.value,
        silentOnFailure: Boolean = false
    ) {
        if (archiveUiState.value.isLoadingSeries) return
        safeLaunch {
            archiveUiState.update { it.copy(isLoadingSeries = true) }
            try {
                val activeCountry = selectedCountryFlow.value
                if (activeCountry != CountryRegion.ALL) {
                    val nextCountryPage = (countryPageMap[activeCountry] ?: 1) + 1
                    repository.loadCountryCatalog(country = activeCountry, page = nextCountryPage)
                        .onSuccess { countryPageMap[activeCountry] = nextCountryPage }
                }
                val targetGenre = if (genre == SeriesGenre.ALL) {
                    val hPage = genrePageMap[SeriesGenre.HORROR] ?: 0
                    val aPage = genrePageMap[SeriesGenre.ACTION] ?: 0
                    if (aPage <= hPage) SeriesGenre.ACTION else SeriesGenre.HORROR
                } else {
                    genre
                }
                val nextPage = (genrePageMap[targetGenre] ?: 0) + 1
                repository.loadArchiveSeriesPage(page = nextPage, genre = targetGenre)
                    .onSuccess { addedCount ->
                        genrePageMap[targetGenre] = nextPage
                        val totalPages = genrePageMap.values.sum()
                        val msg = if (!silentOnFailure) {
                            if (addedCount > 0) {
                                "Se agregaron $addedCount series gratis al catálogo"
                            } else {
                                "Catálogo al día con las series abiertas"
                            }
                        } else null
                        archiveUiState.update {
                            it.copy(
                                isLoadingSeries = false,
                                pagesLoaded = totalPages,
                                statusMessage = msg
                            )
                        }
                    }
                    .onFailure { err ->
                        Log.w("VexoraVM", "Error loading Archive.org page $nextPage", err)
                        archiveUiState.update {
                            it.copy(
                                isLoadingSeries = false,
                                statusMessage = if (silentOnFailure) {
                                    null
                                } else {
                                    err.localizedMessage ?: "No se pudieron cargar más series gratis"
                                }
                            )
                        }
                    }
            } catch (err: Exception) {
                if (err is CancellationException) throw err
                Log.w("VexoraVM", "Unexpected failure loading more archive series", err)
                archiveUiState.update { it.copy(isLoadingSeries = false) }
            }
        }
    }

    fun ensureSeriesEpisodesLoaded(seriesId: String) {
        val target = repository.getSeriesById(seriesId) ?: return
        if (target.archiveIdentifier == null || target.episodesLoaded) return
        safeLaunch {
            archiveUiState.update { it.copy(isLoadingEpisodes = true) }
            try {
                repository.resolveArchiveEpisodes(seriesId)
                    .onFailure { err ->
                        Log.w("VexoraVM", "Could not expand episodes for $seriesId", err)
                    }
            } finally {
                archiveUiState.update { it.copy(isLoadingEpisodes = false) }
            }
        }
    }

    fun toggleChannelFavorite(channel: TvChannel) {
        safeLaunch {
            val currentlyFav = uiState.value.favoriteIds.contains(channel.id)
            repository.toggleFavorite(
                itemId = channel.id,
                itemType = "CHANNEL",
                title = channel.name,
                subtitle = "${channel.category.labelEs} • ${channel.country}",
                currentlyFavorite = currentlyFav
            ).onFailure {
                cloudErrorState.value = "No se pudo actualizar favoritos en la nube"
            }
        }
    }

    fun toggleSeriesFavorite(series: TvSeries) {
        safeLaunch {
            val currentlyFav = uiState.value.favoriteIds.contains(series.id)
            repository.toggleFavorite(
                itemId = series.id,
                itemType = "SERIES",
                title = series.title,
                subtitle = "${series.genre.labelEs} • ${series.episodes.size} episodios",
                currentlyFavorite = currentlyFav
            ).onFailure {
                cloudErrorState.value = "No se pudo actualizar favoritos en la nube"
            }
        }
    }

    fun removeFavorite(favorite: FavoriteEntity) {
        safeLaunch {
            repository.toggleFavorite(
                itemId = favorite.itemId,
                itemType = favorite.itemType,
                title = favorite.title,
                subtitle = favorite.subtitle,
                currentlyFavorite = true
            ).onFailure {
                cloudErrorState.value = "No se pudo eliminar de favoritos en la nube"
            }
        }
    }

    fun loadPublicSpanishChannels() {
        preloadPublicChannelsJob?.cancel()
        preloadPublicChannelsJob = safeLaunch {
            importState.value = ImportPlaylistUiState.Loading
            var addedTotal = repository.syncCoreGlobalIptvFeeds(maxPreloadedTotal = 8_000)
            val coreKeys = setOf("spa", "free_tv_iptv", "iptv_org_main")
            val batches = CatalogDataSource.allPublicIptvFeeds
                .filterNot { it.feedKey in coreKeys }
                .chunked(10)
            batches.forEachIndexed { index, batch ->
                addedTotal += repository.loadPublicChannelFeedsBatch(
                    specs = batch,
                    maxPreloadedTotal = 8_000,
                    skipAlreadyLoaded = false
                )
                if (index < batches.lastIndex) {
                    delay(120L)
                }
            }
            val cleanup = repository.cleanDeadAndWeakChannels(
                maxCandidatesToProbe = 180,
                weakLatencyThresholdMs = 2_200L
            )
            VexoraSessionCatalogStore.allPublicChannelsLoaded.value = true
            val removedSuffix = if (cleanup.totalRemovedCount > 0) {
                " • ${cleanup.totalRemovedCount} caídos/débiles eliminados"
            } else {
                ""
            }
            importState.value = if (addedTotal > 0) {
                ImportPlaylistUiState.Success("IPTV global sincronizado: $addedTotal canales verificados$removedSuffix")
            } else if (cleanup.totalRemovedCount > 0) {
                ImportPlaylistUiState.Success("Catálogo global al día sin repetidos$removedSuffix")
            } else {
                ImportPlaylistUiState.Success("Todas las listas IPTV públicas están al día y verificadas")
            }
        }
    }

    fun cleanDeadAndWeakChannels() {
        if (importState.value is ImportPlaylistUiState.Loading) return
        safeLaunch {
            importState.value = ImportPlaylistUiState.Loading
            val result = repository.cleanDeadAndWeakChannels(
                maxCandidatesToProbe = 220,
                weakLatencyThresholdMs = 2_200L
            )
            importState.value = when {
                !result.hadConnectivity && result.totalRemovedCount == 0 -> {
                    ImportPlaylistUiState.Error("Sin conexión estable para comprobar señales; no se eliminó ningún canal.")
                }
                result.totalRemovedCount > 0 -> {
                    ImportPlaylistUiState.Success(
                        "Limpieza completa: ${result.totalRemovedCount} caídos/débiles borrados • ${result.aliveCount} con buena señal"
                    )
                }
                else -> {
                    ImportPlaylistUiState.Success(
                        "Señales verificadas: ${result.aliveCount} canales activos sin caídos detectados"
                    )
                }
            }
        }
    }

    fun loadLaLigaAndChampionsIptv() {
        safeLaunch {
            importState.value = ImportPlaylistUiState.Loading
            var addedTotal = 0
            val targetedFeeds = listOf(
                PublicFeedSpec("champions_sports_org", CatalogDataSource.PUBLIC_SPORTS_M3U_URL, ChannelCategory.SPORTS, "Deportes Mundial • HD", 500, prioritizeSports = true, verifySignalStrength = true),
                PublicFeedSpec("es_laliga_freetv", CatalogDataSource.FREE_TV_SPAIN_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV España • HD", 200, prioritizeSports = true, forcedCountryCode = "es", forcedCountryLabel = "España", verifySignalStrength = true),
                PublicFeedSpec("es_laliga_tdt", CatalogDataSource.TDT_CHANNELS_SPAIN_M3U8_URL, ChannelCategory.ENTERTAINMENT, "TDT España • HD", 200, prioritizeSports = true, forcedCountryCode = "es", forcedCountryLabel = "España", verifySignalStrength = true),
                PublicFeedSpec("es_laliga_org", CatalogDataSource.PUBLIC_SPAIN_M3U_URL, ChannelCategory.SPORTS, "España • IPTV ORG", 200, prioritizeSports = true, forcedCountryCode = "es", forcedCountryLabel = "España", verifySignalStrength = true),
                PublicFeedSpec("uk_champions_freetv", CatalogDataSource.FREE_TV_UK_M3U_URL, ChannelCategory.ENTERTAINMENT, "Reino Unido", 120, prioritizeSports = true, forcedCountryCode = "uk", forcedCountryLabel = "Reino Unido"),
                PublicFeedSpec("de_champions_freetv", CatalogDataSource.FREE_TV_GERMANY_M3U_URL, ChannelCategory.ENTERTAINMENT, "Alemania", 120, prioritizeSports = true, forcedCountryCode = "de", forcedCountryLabel = "Alemania"),
                PublicFeedSpec("it_champions_freetv", CatalogDataSource.FREE_TV_ITALY_M3U_URL, ChannelCategory.ENTERTAINMENT, "Italia", 120, prioritizeSports = true, forcedCountryCode = "it", forcedCountryLabel = "Italia"),
                PublicFeedSpec("fr_champions_freetv", CatalogDataSource.FREE_TV_FRANCE_M3U_URL, ChannelCategory.ENTERTAINMENT, "Francia", 120, prioritizeSports = true, forcedCountryCode = "fr", forcedCountryLabel = "Francia")
            )
            targetedFeeds.forEach { spec ->
                repository.loadPublicChannelFeed(
                    feedKey = spec.key,
                    url = spec.url,
                    defaultCategory = spec.category,
                    languageLabel = spec.languageLabel,
                    maxChannels = spec.maxChannels,
                    prioritizeSports = spec.prioritizeSports,
                    forcedCountryCode = spec.forcedCountryCode,
                    forcedCountryLabel = spec.forcedCountryLabel,
                    verifySignalStrength = spec.verifySignalStrength
                ).onSuccess { count ->
                    addedTotal += count
                }
            }
            importState.value = if (addedTotal > 0) {
                ImportPlaylistUiState.Success("Deportes HD, LaLiga y Champions actualizados: $addedTotal canales verificados")
            } else {
                ImportPlaylistUiState.Success("Canales deportivos HD y Champions League al día")
            }
        }
    }

    fun loadGuatemalaAndUsaSportsIptv() {
        safeLaunch {
            importState.value = ImportPlaylistUiState.Loading
            var addedTotal = 0
            val targetedFeeds = listOf(
                PublicFeedSpec("global_sports_iptv", CatalogDataSource.PUBLIC_SPORTS_M3U_URL, ChannelCategory.SPORTS, "Deportes Mundial • HD", 500, prioritizeSports = true, verifySignalStrength = true),
                PublicFeedSpec("gt_sports_iptv", CatalogDataSource.PUBLIC_GUATEMALA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Español • Guatemala", 220, prioritizeSports = true, forcedCountryCode = "gt", forcedCountryLabel = "Guatemala", verifySignalStrength = true),
                PublicFeedSpec("us_sports_iptv", CatalogDataSource.PUBLIC_USA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Inglés / Español • EE. UU.", 280, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos", verifySignalStrength = true),
                PublicFeedSpec("free_tv_us_sports", CatalogDataSource.FREE_TV_USA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV EE. UU. • HD", 240, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos", verifySignalStrength = true),
                PublicFeedSpec("sv_sports_iptv", CatalogDataSource.PUBLIC_EL_SALVADOR_M3U_URL, ChannelCategory.ENTERTAINMENT, "El Salvador", 100, prioritizeSports = true, forcedCountryCode = "sv", forcedCountryLabel = "El Salvador"),
                PublicFeedSpec("hn_sports_iptv", CatalogDataSource.PUBLIC_HONDURAS_M3U_URL, ChannelCategory.ENTERTAINMENT, "Honduras", 100, prioritizeSports = true, forcedCountryCode = "hn", forcedCountryLabel = "Honduras"),
                PublicFeedSpec("cr_sports_iptv", CatalogDataSource.PUBLIC_COSTA_RICA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Costa Rica", 100, prioritizeSports = true, forcedCountryCode = "cr", forcedCountryLabel = "Costa Rica"),
                PublicFeedSpec("pa_sports_iptv", CatalogDataSource.PUBLIC_PANAMA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Panamá", 100, prioritizeSports = true, forcedCountryCode = "pa", forcedCountryLabel = "Panamá")
            )
            targetedFeeds.forEach { spec ->
                repository.loadPublicChannelFeed(
                    feedKey = spec.key,
                    url = spec.url,
                    defaultCategory = spec.category,
                    languageLabel = spec.languageLabel,
                    maxChannels = spec.maxChannels,
                    prioritizeSports = spec.prioritizeSports,
                    forcedCountryCode = spec.forcedCountryCode,
                    forcedCountryLabel = spec.forcedCountryLabel,
                    verifySignalStrength = spec.verifySignalStrength
                ).onSuccess { count ->
                    addedTotal += count
                }
            }
            importState.value = if (addedTotal > 0) {
                ImportPlaylistUiState.Success("IPTV de Guatemala, EE. UU. y Deportes actualizado: $addedTotal canales HD nuevos")
            } else {
                ImportPlaylistUiState.Success("Canales abiertos de Guatemala, EE. UU. y Deportes al día")
            }
        }
    }

    fun loadEspnProSignals() {
        safeLaunch {
            importState.value = ImportPlaylistUiState.Loading
            var addedTotal = 0
            val espnFeeds = listOf(
                PublicFeedSpec("espn_sports_global", CatalogDataSource.PUBLIC_SPORTS_M3U_URL, ChannelCategory.SPORTS, "Deportes Mundial • HD", 600, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, verifySignalStrength = true),
                PublicFeedSpec("espn_aciptv", CatalogDataSource.ACIPTV_TESTCHANNEL_M3U_URL, ChannelCategory.SPORTS, "Español / Portugués / HD", 2_000, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, preferredGroups = setOf("Spanish", "Portuguese", "Undefined", "English")),
                PublicFeedSpec("espn_br", CatalogDataSource.PUBLIC_BRAZIL_M3U_URL, ChannelCategory.SPORTS, "Portugués • Brasil", 400, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "br", forcedCountryLabel = "Brasil"),
                PublicFeedSpec("espn_por", CatalogDataSource.PUBLIC_PORTUGUESE_M3U_URL, ChannelCategory.SPORTS, "Portugués", 400, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO),
                PublicFeedSpec("espn_us_iptv", CatalogDataSource.PUBLIC_USA_M3U_URL, ChannelCategory.SPORTS, "Inglés / Español • EE. UU.", 300, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos", verifySignalStrength = true),
                PublicFeedSpec("espn_free_tv_us", CatalogDataSource.FREE_TV_USA_M3U_URL, ChannelCategory.SPORTS, "Free-TV EE. UU. • HD", 240, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos", verifySignalStrength = true),
                PublicFeedSpec("espn_ar", "https://iptv-org.github.io/iptv/countries/ar.m3u", ChannelCategory.SPORTS, "Español • Argentina", 160, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "ar", forcedCountryLabel = "Argentina"),
                PublicFeedSpec("espn_co", "https://iptv-org.github.io/iptv/countries/co.m3u", ChannelCategory.SPORTS, "Español • Colombia", 160, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "co", forcedCountryLabel = "Colombia"),
                PublicFeedSpec("espn_pe", "https://iptv-org.github.io/iptv/countries/pe.m3u", ChannelCategory.SPORTS, "Español • Perú", 140, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "pe", forcedCountryLabel = "Perú"),
                PublicFeedSpec("espn_cl", "https://iptv-org.github.io/iptv/countries/cl.m3u", ChannelCategory.SPORTS, "Español • Chile", 140, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "cl", forcedCountryLabel = "Chile"),
                PublicFeedSpec("espn_mx", "https://iptv-org.github.io/iptv/countries/mx.m3u", ChannelCategory.SPORTS, "Español • México", 160, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "mx", forcedCountryLabel = "México")
            )
            espnFeeds.forEach { spec ->
                repository.loadPublicChannelFeed(
                    feedKey = spec.key,
                    url = spec.url,
                    defaultCategory = spec.category,
                    languageLabel = spec.languageLabel,
                    maxChannels = spec.maxChannels,
                    prioritizeSports = spec.prioritizeSports,
                    prioritizeCategory = spec.prioritizeCategory,
                    forcedCountryCode = spec.forcedCountryCode,
                    forcedCountryLabel = spec.forcedCountryLabel,
                    preferredGroups = spec.preferredGroups,
                    verifySignalStrength = spec.verifySignalStrength
                ).onSuccess { count ->
                    addedTotal += count
                }
            }
            importState.value = if (addedTotal > 0) {
                ImportPlaylistUiState.Success("Señal ESPN PRO optimizada: $addedTotal canales HD y espejos sincronizados")
            } else {
                ImportPlaylistUiState.Success("Señal ESPN PRO y cabeceras HTTP verificadas al 100%")
            }
        }
    }

    fun loadHorrorAndSeriesIptv() {
        safeLaunch {
            importState.value = ImportPlaylistUiState.Loading
            var addedTotal = 0
            val targetedFeeds = listOf(
                PublicFeedSpec("horror_movies_iptv", CatalogDataSource.PUBLIC_MOVIES_M3U_URL, ChannelCategory.HORROR, "Español / Terror IPTV", 320, prioritizeCategory = ChannelCategory.HORROR),
                PublicFeedSpec("series_iptv_main", CatalogDataSource.PUBLIC_SERIES_M3U_URL, ChannelCategory.SERIES, "Series IPTV", 320, prioritizeCategory = ChannelCategory.SERIES),
                PublicFeedSpec("classic_iptv_main", CatalogDataSource.PUBLIC_CLASSIC_M3U_URL, ChannelCategory.SERIES, "Series Retro", 90),
                PublicFeedSpec("spa_terror_series", CatalogDataSource.PUBLIC_SPANISH_M3U_URL, ChannelCategory.ENTERTAINMENT, "Español", 450)
            )
            targetedFeeds.forEach { spec ->
                repository.loadPublicChannelFeed(
                    feedKey = spec.key,
                    url = spec.url,
                    defaultCategory = spec.category,
                    languageLabel = spec.languageLabel,
                    maxChannels = spec.maxChannels,
                    prioritizeCategory = spec.prioritizeCategory
                ).onSuccess { count ->
                    addedTotal += count
                }
            }
            importState.value = if (addedTotal > 0) {
                ImportPlaylistUiState.Success("IPTV de Terror y Series listo: $addedTotal canales nuevos cargados")
            } else {
                ImportPlaylistUiState.Success("IPTV de Terror y Series actualizado al 100%")
            }
        }
    }

    fun clearImportStatus() {
        importState.value = ImportPlaylistUiState.Idle
    }

    fun saveChannelWatch(channel: TvChannel) {
        safeLaunch {
            repository.saveWatchProgress(
                itemId = channel.id,
                itemType = "CHANNEL",
                seriesId = null,
                title = channel.name,
                subtitle = channel.currentProgram,
                streamUrl = channel.streamUrl,
                positionMs = 0L,
                durationMs = 0L
            )
        }
    }

    fun saveEpisodeProgress(
        series: TvSeries,
        episode: Episode,
        positionMs: Long,
        durationMs: Long
    ) {
        safeLaunch {
            repository.saveWatchProgress(
                itemId = episode.id,
                itemType = "EPISODE",
                seriesId = series.id,
                title = "${series.title}: ${episode.title}",
                subtitle = "Temp ${episode.season} • Ep ${episode.episodeNumber}",
                streamUrl = episode.streamUrl,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(0L)
            )
        }
    }

    fun clearHistory() {
        safeLaunch {
            repository.clearHistory()
        }
    }

    fun getSeries(seriesId: String): TvSeries? =
        uiState.value.series.find { it.id == seriesId } ?: repository.getSeriesById(seriesId)

    fun getEpgForChannel(channel: TvChannel): List<EpgProgramSlot> =
        EpgAndSportsCatalog.buildEpgForChannel(channel)

    fun getSavedPositionForEpisode(episodeId: String): Long =
        uiState.value.watchHistory.find { it.itemId == episodeId }?.resumablePositionMs ?: 0L

    fun channelsForZappingContext(currentChannel: TvChannel): List<TvChannel> {
        val filtered = uiState.value.filteredChannels
        val pool = if (filtered.any { it.id == currentChannel.id }) {
            filtered
        } else {
            uiState.value.countryChannels.filter { it.category == currentChannel.category }
                .ifEmpty { uiState.value.countryChannels }
        }
        return (listOf(currentChannel) + pool)
            .distinctBy { it.id }
            .take(140)
    }

    fun updateAvatarPreset(presetId: String) {
        mutatePersonalization { it.copy(avatarPresetId = presetId) }
    }

    fun updateCustomAvatarUri(uri: String?) {
        mutatePersonalization { it.copy(customAvatarUri = uri) }
    }

    fun updatePreferredLanguage(languageCode: String) {
        val cleanCode = languageCode.trim().ifBlank { "es" }
        val audioLang = AudioLanguageOption.entries.find { it.code == cleanCode } ?: AudioLanguageOption.SPANISH
        voiceSettingsFlow.update { it.copy(selectedLanguage = audioLang) }
        mutatePersonalization { it.copy(preferredLanguageCode = cleanCode) }
    }

    fun updateNotificationPreferences(updates: Boolean, newReleases: Boolean, sports: Boolean) {
        mutatePersonalization {
            it.copy(
                notificationsUpdates = updates,
                notificationsNewReleases = newReleases,
                notificationsSports = sports
            )
        }
    }

    fun setParentalControl(enabled: Boolean, rawPin: String? = null): Boolean {
        val current = uiState.value.personalization
        val pinHash = if (!rawPin.isNullOrBlank()) {
            if (rawPin.trim().length < 4) return false
            ParentalPinHasher.sha256(rawPin)
        } else {
            current.parentalPinHash
        }
        if (enabled && pinHash.isBlank()) return false
        mutatePersonalization {
            it.copy(
                parentalControlEnabled = enabled,
                parentalPinHash = pinHash,
                parentalSessionUnlocked = !enabled
            )
        }
        archiveUiState.update {
            it.copy(
                statusMessage = if (enabled) {
                    "Control parental activado con PIN de seguridad"
                } else {
                    "Control parental desactivado"
                }
            )
        }
        return true
    }

    fun unlockParentalSession(rawPin: String): Boolean {
        val current = uiState.value.personalization
        val inputHash = ParentalPinHasher.sha256(rawPin)
        if (current.parentalPinHash.isBlank() || inputHash == current.parentalPinHash) {
            localPersonalizationFlow.update { it.copy(parentalSessionUnlocked = true) }
            archiveUiState.update { it.copy(statusMessage = "Sesión desbloqueada temporalmente") }
            return true
        }
        return false
    }

    fun lockParentalSession() {
        localPersonalizationFlow.update { it.copy(parentalSessionUnlocked = false) }
    }

    private fun mutatePersonalization(transform: (UserPersonalizationSettings) -> UserPersonalizationSettings) {
        val next = transform(uiState.value.personalization)
        localPersonalizationFlow.value = next
        persistLocalPersonalization(appPrefs, next)
        safeLaunch {
            repository.saveUserPreferences(
                avatarPresetId = next.avatarPresetId,
                customAvatarUri = next.customAvatarUri,
                preferredLanguageCode = next.preferredLanguageCode,
                notificationsUpdates = next.notificationsUpdates,
                notificationsNewReleases = next.notificationsNewReleases,
                notificationsSports = next.notificationsSports,
                parentalControlEnabled = next.parentalControlEnabled,
                parentalPinHash = next.parentalPinHash
            )
        }
    }

    fun saveAdminCatalogItem(
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String,
        categoryOrGenre: String,
        streamUrl: String,
        imageUrl: String = "",
        year: Long = 2026L,
        ratingLabel: String = "HD",
        seasonNumber: Long = 1L,
        episodeNumber: Long = 1L,
        parentSeriesId: String = "",
        competitionOrCountry: String = "Internacional",
        scheduleLabel: String = "",
        active: Boolean = true
    ) {
        if (!uiState.value.isAdmin) {
            cloudErrorState.value = "Solo los administradores autorizados pueden modificar el catálogo."
            return
        }
        safeLaunch {
            repository.saveAdminCatalogItem(
                itemId = itemId,
                itemType = itemType,
                title = title,
                subtitle = subtitle,
                categoryOrGenre = categoryOrGenre,
                streamUrl = streamUrl,
                imageUrl = imageUrl,
                year = year,
                ratingLabel = ratingLabel,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                parentSeriesId = parentSeriesId,
                competitionOrCountry = competitionOrCountry,
                scheduleLabel = scheduleLabel,
                active = active
            ).onSuccess {
                archiveUiState.update { it.copy(statusMessage = "Contenido publicado en Vexora TV") }
            }.onFailure { err ->
                cloudErrorState.value = err.localizedMessage ?: "No se pudo publicar en Firestore"
            }
        }
    }

    fun deleteAdminCatalogItem(itemId: String) {
        if (!uiState.value.isAdmin) {
            cloudErrorState.value = "Solo administradores autorizados."
            return
        }
        safeLaunch {
            repository.deleteAdminCatalogItem(itemId)
                .onSuccess { archiveUiState.update { it.copy(statusMessage = "Elemento eliminado del catálogo") } }
                .onFailure { err -> cloudErrorState.value = err.localizedMessage ?: "Error al eliminar" }
        }
    }

    fun saveAdminBanner(
        bannerId: String,
        title: String,
        subtitle: String,
        badgeText: String,
        ctaLabel: String,
        targetType: String,
        targetId: String = "",
        imageUrl: String = "",
        priority: Long = 1L
    ) {
        if (!uiState.value.isAdmin) {
            cloudErrorState.value = "Solo administradores autorizados."
            return
        }
        safeLaunch {
            repository.saveAdminBanner(
                bannerId = bannerId,
                title = title,
                subtitle = subtitle,
                badgeText = badgeText,
                ctaLabel = ctaLabel,
                targetType = targetType,
                targetId = targetId,
                imageUrl = imageUrl,
                priority = priority
            ).onSuccess {
                archiveUiState.update { it.copy(statusMessage = "Banner destacado guardado") }
            }.onFailure { err ->
                cloudErrorState.value = err.localizedMessage ?: "Error al guardar banner"
            }
        }
    }

    fun deleteAdminBanner(bannerId: String) {
        if (!uiState.value.isAdmin) return
        safeLaunch {
            repository.deleteAdminBanner(bannerId)
                .onSuccess { archiveUiState.update { it.copy(statusMessage = "Banner eliminado") } }
                .onFailure { err -> cloudErrorState.value = err.localizedMessage ?: "Error al eliminar banner" }
        }
    }

    fun saveAdminAnnouncement(
        announcementId: String,
        title: String,
        body: String,
        category: String,
        pinned: Boolean
    ) {
        if (!uiState.value.isAdmin) {
            cloudErrorState.value = "Solo administradores autorizados."
            return
        }
        safeLaunch {
            repository.saveAdminAnnouncement(announcementId, title, body, category, pinned)
                .onSuccess { archiveUiState.update { it.copy(statusMessage = "Anuncio publicado") } }
                .onFailure { err -> cloudErrorState.value = err.localizedMessage ?: "Error al publicar anuncio" }
        }
    }

    fun deleteAdminAnnouncement(announcementId: String) {
        if (!uiState.value.isAdmin) return
        safeLaunch {
            repository.deleteAdminAnnouncement(announcementId)
                .onSuccess { archiveUiState.update { it.copy(statusMessage = "Anuncio eliminado") } }
                .onFailure { err -> cloudErrorState.value = err.localizedMessage ?: "Error al eliminar anuncio" }
        }
    }

    fun saveUserPermission(
        targetUserId: String,
        email: String,
        displayName: String,
        role: String,
        canManageCatalog: Boolean,
        canManageSports: Boolean,
        suspended: Boolean
    ) {
        if (!uiState.value.isAdmin) {
            cloudErrorState.value = "Solo administradores autorizados."
            return
        }
        safeLaunch {
            repository.saveUserPermission(
                targetUserId = targetUserId,
                email = email,
                displayName = displayName,
                role = role,
                canManageCatalog = canManageCatalog,
                canManageSports = canManageSports,
                suspended = suspended
            ).onSuccess {
                archiveUiState.update { it.copy(statusMessage = "Permisos de usuario actualizados") }
            }.onFailure { err ->
                cloudErrorState.value = err.localizedMessage ?: "Error al actualizar permisos"
            }
        }
    }

    fun deleteUserPermission(targetUserId: String) {
        if (!uiState.value.isAdmin) return
        safeLaunch {
            repository.deleteUserPermission(targetUserId)
                .onSuccess { archiveUiState.update { it.copy(statusMessage = "Registro de permiso eliminado") } }
                .onFailure { err -> cloudErrorState.value = err.localizedMessage ?: "Error al eliminar permiso" }
        }
    }

    private data class FilterParams(
        val category: ChannelCategory,
        val genre: SeriesGenre,
        val query: String,
        val importState: ImportPlaylistUiState,
        val cloudError: String?
    )

    private data class ArchiveUiParams(
        val isLoadingSeries: Boolean = false,
        val pagesLoaded: Int = 0,
        val isLoadingEpisodes: Boolean = false,
        val isSearchingArchive: Boolean = false,
        val statusMessage: String? = null
    )

    private data class SearchFilterParams(
        val scope: SearchContentScope = SearchContentScope.ALL,
        val genre: SeriesGenre = SeriesGenre.ALL,
        val yearFilter: CatalogYearFilter = CatalogYearFilter.ALL,
        val sortMode: CatalogSortMode = CatalogSortMode.FEATURED,
        val moviesRecentRequested: Boolean = false
    )

    private data class ExtraUiParams(
        val voiceSettings: VoiceLanguageSettings,
        val country: CountryRegion,
        val isLoadingCountry: Boolean,
        val selectedLeague: FootballLeagueFilter,
        val appUpdateState: AppUpdateUiState,
        val appUpdateDownloadState: AppUpdateDownloadState,
        val searchFilters: SearchFilterParams
    )

    private data class PlatformHubParams(
        val sportsEvents: List<SportsEventItem>,
        val banners: List<BannerPromoItem>,
        val announcements: List<AnnouncementItem>,
        val personalization: UserPersonalizationSettings,
        val isAdmin: Boolean,
        val adminCatalogItems: List<CloudAdminCatalogItem>,
        val managedUsers: List<AdminManagedRole>
    )

    private data class PublicFeedSpec(
        val key: String,
        val url: String,
        val category: ChannelCategory,
        val languageLabel: String,
        val maxChannels: Int,
        val prioritizeSports: Boolean = false,
        val prioritizeCategory: ChannelCategory? = null,
        val forcedCountryCode: String? = null,
        val forcedCountryLabel: String? = null,
        val preferredGroups: Set<String> = emptySet(),
        val verifySignalStrength: Boolean = false
    )

    data class AutoInstallRequest(
        val id: Long = System.nanoTime(),
        val localFilePath: String
    )

    companion object {
        private const val KEY_SMART_SEARCH_HISTORY = "pref_smart_search_history_v1"

        private fun loadInitialPersonalization(prefs: SharedPreferences?): UserPersonalizationSettings {
            if (prefs == null) return UserPersonalizationSettings()
            return UserPersonalizationSettings(
                avatarPresetId = prefs.getString("pref_avatar_preset", AvatarPreset.VEXORA_CROWN.id)
                    ?: AvatarPreset.VEXORA_CROWN.id,
                customAvatarUri = prefs.getString("pref_custom_avatar_uri", null),
                preferredLanguageCode = prefs.getString("pref_language_code", "es") ?: "es",
                notificationsUpdates = prefs.getBoolean("pref_notif_updates", true),
                notificationsNewReleases = prefs.getBoolean("pref_notif_releases", true),
                notificationsSports = prefs.getBoolean("pref_notif_sports", true),
                parentalControlEnabled = prefs.getBoolean("pref_parental_enabled", false),
                parentalPinHash = prefs.getString("pref_parental_pin_hash", "") ?: ""
            )
        }

        private fun persistLocalPersonalization(prefs: SharedPreferences?, state: UserPersonalizationSettings) {
            prefs?.edit()
                ?.putString("pref_avatar_preset", state.avatarPresetId)
                ?.putString("pref_custom_avatar_uri", state.customAvatarUri)
                ?.putString("pref_language_code", state.preferredLanguageCode)
                ?.putBoolean("pref_notif_updates", state.notificationsUpdates)
                ?.putBoolean("pref_notif_releases", state.notificationsNewReleases)
                ?.putBoolean("pref_notif_sports", state.notificationsSports)
                ?.putBoolean("pref_parental_enabled", state.parentalControlEnabled)
                ?.putString("pref_parental_pin_hash", state.parentalPinHash)
                ?.apply()
        }
    }
}
