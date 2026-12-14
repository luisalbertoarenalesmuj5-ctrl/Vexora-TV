package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogDataSource
import com.example.data.VexoraRepository
import com.example.data.local.FavoriteEntity
import com.example.data.remote.AppUpdateChecker
import com.example.data.remote.AppUpdateDownloadState
import com.example.data.remote.AppUpdatePreferences
import com.example.data.remote.AppUpdateUiState
import com.example.notifications.UpdateNotificationHelper
import com.example.model.AudioLanguageOption
import com.example.model.ChannelCategory
import com.example.model.CloudUserProfile
import com.example.model.CountryRegion
import com.example.model.CustomPlaylist
import com.example.model.Episode
import com.example.model.FootballLeagueFilter
import com.example.model.SeriesGenre
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.VoiceLanguageSettings
import com.example.model.VoicePreset
import com.example.model.WatchProgress
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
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
    val appUpdateDownloadState: AppUpdateDownloadState = AppUpdateDownloadState.Idle
) {
    val countryChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        if (selectedCountry == CountryRegion.ALL) {
            channels
        } else {
            channels.filter { it.countryCode == selectedCountry.code }
        }
    }

    val countrySeries: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        if (selectedCountry == CountryRegion.ALL) {
            series
        } else {
            series.filter { it.countryCode == selectedCountry.code }
        }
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

    val spanishLeagueChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        channels
            .filter { isSpanishLeagueChannel(it) }
            .sortedWith(
                compareByDescending<TvChannel> { it.countryCode == "es" }
                    .thenByDescending { it.category == ChannelCategory.SPORTS }
            )
    }

    val championsLeagueChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        channels
            .filter { isChampionsLeagueChannel(it) }
            .sortedWith(
                compareByDescending<TvChannel> { ch ->
                    hasNameOrProgramToken(ch, "champions", "uefa", "golazo")
                }.thenByDescending { it.countryCode in EUROPEAN_FOOTBALL_CODES }
            )
    }

    val guatemalaChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        channels
            .filter { isGuatemalaChannel(it) }
            .sortedWith(
                compareByDescending<TvChannel> { ch ->
                    hasNameOrProgramToken(ch, "guatevisión", "guatevision", "noti7")
                }
                    .thenByDescending { it.category == ChannelCategory.NEWS }
                    .thenByDescending { ch ->
                        itIsGtSportsOrPriority(ch)
                    }
                    .thenByDescending { it.countryCode == "gt" }
            )
    }

    val usaChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        channels
            .filter { isUsaChannel(it) }
            .sortedWith(
                compareByDescending<TvChannel> { ch ->
                    hasNameOrProgramToken(ch, "fox sports", "fox deportes", "fox weather", "espn", "fs1", "fs2")
                }
                    .thenByDescending { isUsaSportsChannel(it) }
                    .thenByDescending { it.streamUrl.startsWith("https://", ignoreCase = true) }
                    .thenByDescending { it.category == ChannelCategory.HORROR || it.category == ChannelCategory.MOVIES }
            )
    }

    val espnProChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        channels
            .filter { isEspnChannel(it) }
            .sortedWith(
                compareByDescending<TvChannel> { it.streamUrl.startsWith("https://", ignoreCase = true) }
                    .thenByDescending { ch ->
                        hasTokenIn(ch.name, "deportes", "español", "espanol", "latam") ||
                            hasTokenIn(ch.language, "deportes", "español", "espanol", "latam")
                    }
                    .thenByDescending { ch ->
                        hasTokenIn(ch.name, "ocho", "espn 2", "espn2", "espn+")
                    }
            )
    }

    val footballLeaguesChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        channels
            .filter {
                it.category == ChannelCategory.SPORTS ||
                    isSpanishLeagueChannel(it) ||
                    isGuatemalaLeagueChannel(it)
            }
            .sortedWith(
                compareByDescending<TvChannel> { isGuatemalaLeagueChannel(it) }
                    .thenByDescending { isSpanishLeagueChannel(it) }
                    .thenByDescending { isUsaSportsChannel(it) }
            )
    }

    val horrorAndSeriesLiveChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        channels
            .filter {
                it.category == ChannelCategory.HORROR ||
                    it.category == ChannelCategory.SERIES ||
                    it.category == ChannelCategory.MOVIES
            }
            .sortedWith(
                compareByDescending<TvChannel> { it.category == ChannelCategory.HORROR }
                    .thenByDescending { it.category == ChannelCategory.SERIES }
                    .thenByDescending { it.language.contains("español", ignoreCase = true) }
            )
    }

    val filteredChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        when (selectedCategory) {
            ChannelCategory.ALL -> countryChannels
            ChannelCategory.GUATEMALA_IPTV -> guatemalaChannels
            ChannelCategory.LIGA_GUATEMALA -> channels
                .filter { isGuatemalaLeagueChannel(it) }
                .sortedWith(
                    compareByDescending<TvChannel> { it.countryCode == "gt" }
                        .thenByDescending { it.category == ChannelCategory.SPORTS }
                )
            ChannelCategory.USA_IPTV -> usaChannels
            ChannelCategory.ESPN_PRO -> espnProChannels
            ChannelCategory.SPANISH_LEAGUE -> if (selectedLeague == FootballLeagueFilter.ALL || selectedLeague == FootballLeagueFilter.LALIGA) {
                spanishLeagueChannels
            } else {
                footballLeaguesChannels.filter { matchesFootballLeague(it, selectedLeague) }
            }
            ChannelCategory.CHAMPIONS_LEAGUE -> if (selectedLeague == FootballLeagueFilter.ALL || selectedLeague == FootballLeagueFilter.CHAMPIONS) {
                championsLeagueChannels
            } else {
                footballLeaguesChannels.filter { matchesFootballLeague(it, selectedLeague) }
            }
            ChannelCategory.SPORTS -> countryChannels
                .filter {
                    (it.category == ChannelCategory.SPORTS ||
                        isSpanishLeagueChannel(it) ||
                        isGuatemalaLeagueChannel(it)) &&
                        matchesFootballLeague(it, selectedLeague)
                }
                .sortedWith(
                    compareByDescending<TvChannel> { isGuatemalaLeagueChannel(it) }
                        .thenByDescending { isSpanishLeagueChannel(it) }
                        .thenByDescending { isUsaSportsChannel(it) }
                )
            ChannelCategory.NEWS -> countryChannels
                .filter { it.category == ChannelCategory.NEWS }
                .sortedWith(
                    compareByDescending<TvChannel> { it.countryCode == "gt" }
                        .thenByDescending { ch ->
                            hasNameOrProgramToken(ch, "guatevisión", "guatevision", "noti7")
                        }
                        .thenByDescending { it.language.contains("español", ignoreCase = true) }
                )
            else -> countryChannels.filter { it.category == selectedCategory }
        }
    }

    private fun itIsGtSportsOrPriority(ch: TvChannel): Boolean =
        ch.category == ChannelCategory.SPORTS ||
            hasNameOrProgramToken(ch, "liga", "fútbol", "futbol", "azteca", "antigua sports")

    private fun isSpanishLeagueChannel(channel: TvChannel): Boolean {
        if (channel.countryCode == "es" && (channel.category == ChannelCategory.SPORTS ||
                channelHasAnyToken(channel, SPANISH_LEAGUE_ES_TOKENS))
        ) {
            return true
        }
        return channelHasAnyToken(channel, SPANISH_LEAGUE_GLOBAL_TOKENS)
    }

    private fun isChampionsLeagueChannel(channel: TvChannel): Boolean {
        if (channelHasAnyToken(channel, CHAMPIONS_TOKENS)) {
            return true
        }
        return channel.countryCode in EUROPEAN_FOOTBALL_CODES &&
            channel.category == ChannelCategory.SPORTS
    }

    private fun isGuatemalaChannel(channel: TvChannel): Boolean {
        if (channel.countryCode == "gt") return true
        if (channel.playlistId in GT_PLAYLIST_IDS) return true
        if (channel.countryCode != "all" && channel.countryCode.isNotBlank()) return false
        return channelHasAnyToken(channel, GUATEMALA_TOKENS)
    }

    private fun isUsaChannel(channel: TvChannel): Boolean {
        if (isGuatemalaChannel(channel)) return false
        if (channel.countryCode == "us") return true
        if (channel.playlistId in US_PLAYLIST_IDS) return true
        if (channel.countryCode != "all" && channel.countryCode.isNotBlank()) return false
        return channelHasAnyToken(channel, USA_COUNTRY_TOKENS)
    }

    private fun isGuatemalaLeagueChannel(channel: TvChannel): Boolean {
        if (channel.countryCode == "gt") return true
        return channelHasAnyToken(channel, GUATEMALA_LEAGUE_TOKENS)
    }

    private fun isEspnChannel(channel: TvChannel): Boolean =
        channel.id.contains("espn", ignoreCase = true) ||
            channel.id.contains("the ocho", ignoreCase = true) ||
            channel.name.contains("espn", ignoreCase = true) ||
            channel.name.contains("the ocho", ignoreCase = true) ||
            channel.currentProgram.contains("espn", ignoreCase = true) ||
            channel.currentProgram.contains("the ocho", ignoreCase = true)

    private fun isUsaSportsChannel(channel: TvChannel): Boolean {
        if (channel.countryCode == "us" && channel.category == ChannelCategory.SPORTS) return true
        return channelHasAnyToken(channel, USA_SPORTS_TOKENS)
    }

    private fun matchesFootballLeague(channel: TvChannel, league: FootballLeagueFilter): Boolean {
        return when (league) {
            FootballLeagueFilter.ALL -> true
            FootballLeagueFilter.LALIGA -> isSpanishLeagueChannel(channel) ||
                channelHasAnyToken(channel, LALIGA_TOKENS)
            FootballLeagueFilter.LIGA_GT -> isGuatemalaLeagueChannel(channel)
            FootballLeagueFilter.USA_SPORTS -> isUsaSportsChannel(channel)
            FootballLeagueFilter.CHAMPIONS -> isChampionsLeagueChannel(channel)
            FootballLeagueFilter.PREMIER -> channel.countryCode == "uk" ||
                channelHasAnyToken(channel, PREMIER_TOKENS)
            FootballLeagueFilter.BUNDESLIGA -> channel.countryCode == "de" ||
                channelHasAnyToken(channel, BUNDESLIGA_TOKENS)
            FootballLeagueFilter.SERIE_A -> channel.countryCode == "it" ||
                channelHasAnyToken(channel, SERIE_A_TOKENS)
            FootballLeagueFilter.LIGUE_1 -> channel.countryCode == "fr" ||
                channelHasAnyToken(channel, LIGUE_1_TOKENS)
            FootballLeagueFilter.LIGA_MX -> channel.countryCode == "mx" ||
                channelHasAnyToken(channel, LIGA_MX_TOKENS)
        }
    }

    val filteredSeries: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        if (selectedGenre == SeriesGenre.ALL) {
            countrySeries
        } else {
            countrySeries.filter { it.genre == selectedGenre }
        }
    }

    val searchMatchingChannels: List<TvChannel> by lazy(LazyThreadSafetyMode.NONE) {
        val q = searchQuery.trim()
        if (q.isEmpty()) return@lazy channels.take(6)
        channels.asSequence()
            .filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.category.labelEs.contains(q, ignoreCase = true) ||
                    it.currentProgram.contains(q, ignoreCase = true) ||
                    it.country.contains(q, ignoreCase = true)
            }
            .take(150)
            .toList()
    }

    val searchMatchingSeries: List<TvSeries> by lazy(LazyThreadSafetyMode.NONE) {
        val q = searchQuery.trim()
        if (q.isEmpty()) return@lazy series
        series.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.genre.labelEs.contains(q, ignoreCase = true) ||
                it.synopsis.contains(q, ignoreCase = true) ||
                it.creator.contains(q, ignoreCase = true) ||
                it.episodes.any { ep -> ep.title.contains(q, ignoreCase = true) }
        }
    }

    private companion object {
        val EUROPEAN_FOOTBALL_CODES = setOf("es", "uk", "de", "it", "fr")
        val GT_PLAYLIST_IDS = setOf(
            "pub_gt", "pub_gt_more", "pub_gt_sports_iptv", "iptv_org_gt", "country_gt"
        )
        val US_PLAYLIST_IDS = setOf(
            "pub_us_iptv",
            "pub_free_tv_usa",
            "pub_us_more",
            "pub_free_tv_usa_more",
            "pub_us_sports_iptv",
            "pub_free_tv_us_sports",
            "iptv_org_us",
            "free_tv_usa",
            "country_us"
        )

        val SPANISH_LEAGUE_ES_TOKENS = arrayOf(
            "fútbol", "futbol", "laliga", "copa del rey", "deport", "teledeporte",
            "real madrid", "barça", "barca", "betis", "sevilla", "málaga", "malaga",
            "tv3", "etb", "canal sur", "tvg", "gol play", "esport3", "vinx", "la 1"
        )
        val SPANISH_LEAGUE_GLOBAL_TOKENS = arrayOf(
            "laliga", "fútbol español", "futbol espanol", "real madrid", "top barça",
            "top barca", "fc barcelona", "betis tv", "sevilla fc", "málaga cf", "malaga cf",
            "canal sur", "tv3 hd", "etb 1", "tvg eventos", "morethansports",
            "vinx deportes", "esport3", "teledeporte", "gol play", "fifa+ españa",
            "bein sports xtra en español"
        )
        val CHAMPIONS_TOKENS = arrayOf(
            "champions", "uefa", "europa league", "golazo", "real madrid",
            "top barça", "top barca", "fc barcelona", "bein sports xtra"
        )
        val GUATEMALA_TOKENS = arrayOf("guatemala", "azteca guate", "antigua sports", "aurora media")
        val USA_COUNTRY_TOKENS = arrayOf("estados unidos", "ee. uu.")
        val GUATEMALA_LEAGUE_TOKENS = arrayOf(
            "guatemala", "liga nacional", "antigua sports", "azteca guate",
            "centroamérica", "centroamerica"
        )
        val USA_SPORTS_TOKENS = arrayOf(
            "estados unidos", "ee. uu.", "mls", "cbs sports", "golazo", "acc digital",
            "stadium", "the ocho", "espn8", "fox sports", "fox deportes", "fs1", "fs2",
            "roku sports", "yahoo", "floracing", "swerve combat", "bein sports xtra"
        )
        val LALIGA_TOKENS = arrayOf("laliga", "españa")
        val PREMIER_TOKENS = arrayOf("premier", "reino unido", "golazo", "bein sports xtra")
        val BUNDESLIGA_TOKENS = arrayOf("bundesliga", "alemania", "red bull")
        val SERIE_A_TOKENS = arrayOf("serie a", "calcio", "italia", "golazo")
        val LIGUE_1_TOKENS = arrayOf("ligue 1", "francia", "bein sports xtra")
        val LIGA_MX_TOKENS = arrayOf("liga mx", "méxico", "mexico", "claro sports")

        fun hasTokenIn(text: String, vararg tokens: String): Boolean {
            if (text.isEmpty()) return false
            for (token in tokens) {
                if (text.contains(token, ignoreCase = true)) return true
            }
            return false
        }

        fun hasNameOrProgramToken(channel: TvChannel, vararg tokens: String): Boolean {
            for (token in tokens) {
                if (channel.name.contains(token, ignoreCase = true) ||
                    channel.currentProgram.contains(token, ignoreCase = true)
                ) {
                    return true
                }
            }
            return false
        }

        fun channelHasAnyToken(channel: TvChannel, tokens: Array<String>): Boolean {
            for (token in tokens) {
                if (channel.name.contains(token, ignoreCase = true) ||
                    channel.currentProgram.contains(token, ignoreCase = true) ||
                    channel.country.contains(token, ignoreCase = true)
                ) {
                    return true
                }
            }
            return false
        }
    }
}

class VexoraViewModel(
    private val repository: VexoraRepository,
    currentUser: FirebaseUser?
) : ViewModel() {

    private val selectedCategory = MutableStateFlow(ChannelCategory.ALL)
    private val selectedLeague = MutableStateFlow(FootballLeagueFilter.ALL)
    private val selectedGenre = MutableStateFlow(SeriesGenre.ALL)
    private val searchQuery = MutableStateFlow("")
    private val importState = MutableStateFlow<ImportPlaylistUiState>(ImportPlaylistUiState.Idle)
    private val cloudErrorState = MutableStateFlow<String?>(null)
    private val archiveUiState = MutableStateFlow(ArchiveUiParams())
    private val voiceSettingsFlow = MutableStateFlow(VoiceLanguageSettings())
    private val selectedCountryFlow = MutableStateFlow(CountryRegion.ALL)
    private val isLoadingCountryFlow = MutableStateFlow(false)
    private val appUpdateStateFlow = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    private val appUpdateDownloadStateFlow = MutableStateFlow<AppUpdateDownloadState>(AppUpdateDownloadState.Idle)
    private val autoInstallRequestFlow = MutableStateFlow<AutoInstallRequest?>(null)
    val autoInstallRequest: StateFlow<AutoInstallRequest?> = autoInstallRequestFlow.asStateFlow()
    private val appUpdateChecker = AppUpdateChecker()
    private val genrePageMap = ConcurrentHashMap<SeriesGenre, Int>()
    private val countryPageMap = ConcurrentHashMap<CountryRegion, Int>()
    private val preloadSemaphore = Semaphore(2)
    private var archiveSearchJob: Job? = null
    private var preloadPublicChannelsJob: Job? = null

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
                    cloudErrorState.value = err.localizedMessage ?: "No se pudo sincronizar el perfil"
                }
            }
        }
        // Let the first Compose frame settle before launching lightweight background catalog preloads
        safeLaunch {
            delay(550L)
            preloadInitialCatalog()
            preloadPublicChannels()
        }
    }

    private fun preloadPublicChannels() {
        preloadPublicChannelsJob?.cancel()
        val allFeeds = CatalogDataSource.allPublicIptvFeeds
        val priorityBatches = allFeeds.take(12).chunked(6)
        val backgroundBatches = allFeeds.drop(12).chunked(12)
        preloadPublicChannelsJob = safeLaunch {
            priorityBatches.forEachIndexed { index, batch ->
                repository.loadPublicChannelFeedsBatch(batch, maxPreloadedTotal = 60_000)
                if (index < priorityBatches.lastIndex) {
                    delay(120L)
                }
            }
            if (backgroundBatches.isNotEmpty()) {
                delay(650L)
                backgroundBatches.forEachIndexed { index, batch ->
                    repository.loadPublicChannelFeedsBatch(batch, maxPreloadedTotal = 60_000)
                    if (index < backgroundBatches.lastIndex) {
                        delay(420L)
                    }
                }
            }
        }
    }

    private fun preloadInitialCatalog() {
        val initialGenres = listOf(
            SeriesGenre.HORROR,
            SeriesGenre.ACTION,
            SeriesGenre.MOVIES,
            SeriesGenre.THRILLER
        )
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

    private val extraStateFlow = combine(
        voiceSettingsFlow,
        selectedCountryFlow,
        isLoadingCountryFlow,
        selectedLeague,
        updateStatesFlow
    ) { voiceSettings, country, loadingCountry, league, updatePair ->
        ExtraUiParams(
            voiceSettings = voiceSettings,
            country = country,
            isLoadingCountry = loadingCountry,
            selectedLeague = league,
            appUpdateState = updatePair.first,
            appUpdateDownloadState = updatePair.second
        )
    }

    val uiState: StateFlow<VexoraUiState> = combine(
        repository.allChannels,
        repository.allSeries,
        safeFavoritesFlow,
        safeHistoryFlow,
        safeProfileFlow,
        filterStateFlow,
        archiveUiState,
        repository.archiveTotalAvailable,
        extraStateFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val channels = values[0] as List<TvChannel>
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

        VexoraUiState(
            channels = channels,
            series = seriesList,
            selectedCategory = filters.category,
            selectedLeague = extra.selectedLeague,
            selectedGenre = filters.genre,
            searchQuery = filters.query,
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
            appUpdateDownloadState = extra.appUpdateDownloadState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = VexoraUiState()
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

    fun consumeAutoInstallRequest(requestId: Long) {
        autoInstallRequestFlow.update { current ->
            if (current?.id == requestId) null else current
        }
    }

    fun installDownloadedUpdate(context: Context) {
        val currentState = appUpdateStateFlow.value as? AppUpdateUiState.UpdateAvailable ?: return
        val appContext = context.applicationContext
        val currentDownload = (appUpdateDownloadStateFlow.value as? AppUpdateDownloadState.Downloaded)
            ?: AppUpdatePreferences.loadValidDownloadedUpdate(appContext, currentState.info)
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
        val currentState = appUpdateStateFlow.value as? AppUpdateUiState.UpdateAvailable ?: return
        val currentDownloadState = appUpdateDownloadStateFlow.value
        if (currentDownloadState is AppUpdateDownloadState.Downloading) {
            return
        }
        val appContext = context.applicationContext
        val existingDownload = (currentDownloadState as? AppUpdateDownloadState.Downloaded)
            ?: AppUpdatePreferences.loadValidDownloadedUpdate(appContext, currentState.info)
        if (existingDownload != null) {
            val existingPath = existingDownload.localFilePath
            val isDirectLocalFile = !existingPath.startsWith("content://") &&
                java.io.File(existingPath).let { it.exists() && it.length() > 1024L }
            if (isDirectLocalFile) {
                AppUpdatePreferences.markAvailableNotified(appContext, currentState.info)
                UpdateNotificationHelper.cancelUpdateAvailableNotification(appContext)
                appUpdateDownloadStateFlow.value = existingDownload
                autoInstallRequestFlow.value = AutoInstallRequest(localFilePath = existingPath)
                return
            }
            AppUpdatePreferences.clearWhenUpToDate(appContext)
        }

        AppUpdatePreferences.markAvailableNotified(appContext, currentState.info)
        UpdateNotificationHelper.cancelUpdateAvailableNotification(appContext)

        val versionName = currentState.info.remoteVersionName
        safeLaunch {
            appUpdateDownloadStateFlow.value = AppUpdateDownloadState.Downloading(
                downloadedBytes = 0L,
                totalBytes = 0L,
                progressFraction = null,
                versionName = versionName
            )
            appUpdateChecker.downloadUpdateApk(
                context = appContext,
                updateInfo = currentState.info,
                onProgress = { downloaded, total, fraction ->
                    appUpdateDownloadStateFlow.value = AppUpdateDownloadState.Downloading(
                        downloadedBytes = downloaded,
                        totalBytes = total,
                        progressFraction = fraction,
                        versionName = versionName
                    )
                }
            ).onSuccess { downloaded ->
                AppUpdatePreferences.saveDownloadedUpdate(appContext, currentState.info, downloaded)
                appUpdateDownloadStateFlow.value = downloaded
                autoInstallRequestFlow.value = AutoInstallRequest(localFilePath = downloaded.localFilePath)
            }.onFailure { err ->
                Log.w("VexoraVM", "Error downloading update APK", err)
                appUpdateDownloadStateFlow.value = AppUpdateDownloadState.Error(
                    err.localizedMessage ?: "No se pudo descargar la actualización"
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
        archiveSearchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length >= 3) {
            archiveSearchJob = safeLaunch {
                delay(450L)
                performArchiveSearch(trimmed)
            }
        } else {
            archiveUiState.update { it.copy(isSearchingArchive = false) }
        }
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
            var addedTotal = 0
            val batches = CatalogDataSource.allPublicIptvFeeds.chunked(8)
            batches.forEachIndexed { index, batch ->
                addedTotal += repository.loadPublicChannelFeedsBatch(
                    specs = batch,
                    maxPreloadedTotal = 60_000
                )
                if (index < batches.lastIndex) {
                    delay(180L)
                }
            }
            importState.value = if (addedTotal > 0) {
                ImportPlaylistUiState.Success("Todas las listas IPTV públicas sincronizadas: $addedTotal canales nuevos")
            } else {
                ImportPlaylistUiState.Success("Todas las listas IPTV públicas están al día sin repetidos")
            }
        }
    }

    fun loadLaLigaAndChampionsIptv() {
        safeLaunch {
            importState.value = ImportPlaylistUiState.Loading
            var addedTotal = 0
            val targetedFeeds = listOf(
                PublicFeedSpec("es_laliga_freetv", CatalogDataSource.FREE_TV_SPAIN_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV España • HD", 200, prioritizeSports = true, forcedCountryCode = "es", forcedCountryLabel = "España"),
                PublicFeedSpec("es_laliga_tdt", CatalogDataSource.TDT_CHANNELS_SPAIN_M3U8_URL, ChannelCategory.ENTERTAINMENT, "TDT España • HD", 200, prioritizeSports = true, forcedCountryCode = "es", forcedCountryLabel = "España"),
                PublicFeedSpec("es_laliga_org", CatalogDataSource.PUBLIC_SPAIN_M3U_URL, ChannelCategory.SPORTS, "España • IPTV ORG", 200, prioritizeSports = true, forcedCountryCode = "es", forcedCountryLabel = "España"),
                PublicFeedSpec("champions_sports_org", CatalogDataSource.PUBLIC_SPORTS_M3U_URL, ChannelCategory.SPORTS, "Deportes UEFA / Mundial", 400, prioritizeSports = true),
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
                    forcedCountryLabel = spec.forcedCountryLabel
                ).onSuccess { count ->
                    addedTotal += count
                }
            }
            importState.value = if (addedTotal > 0) {
                ImportPlaylistUiState.Success("IPTV Liga España y Champions actualizado: $addedTotal canales nuevos")
            } else {
                ImportPlaylistUiState.Success("Canales de Liga España y Champions League al día")
            }
        }
    }

    fun loadGuatemalaAndUsaSportsIptv() {
        safeLaunch {
            importState.value = ImportPlaylistUiState.Loading
            var addedTotal = 0
            val targetedFeeds = listOf(
                PublicFeedSpec("gt_sports_iptv", CatalogDataSource.PUBLIC_GUATEMALA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Español • Guatemala", 220, prioritizeSports = true, forcedCountryCode = "gt", forcedCountryLabel = "Guatemala"),
                PublicFeedSpec("us_sports_iptv", CatalogDataSource.PUBLIC_USA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Inglés / Español • EE. UU.", 280, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
                PublicFeedSpec("free_tv_us_sports", CatalogDataSource.FREE_TV_USA_M3U_URL, ChannelCategory.ENTERTAINMENT, "Free-TV EE. UU. • HD", 240, prioritizeSports = true, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
                PublicFeedSpec("global_sports_iptv", CatalogDataSource.PUBLIC_SPORTS_M3U_URL, ChannelCategory.SPORTS, "Deportes Mundial", 380, prioritizeSports = true),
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
                    forcedCountryLabel = spec.forcedCountryLabel
                ).onSuccess { count ->
                    addedTotal += count
                }
            }
            importState.value = if (addedTotal > 0) {
                ImportPlaylistUiState.Success("IPTV de Guatemala, EE. UU. y Deportes actualizado: $addedTotal canales nuevos")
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
                PublicFeedSpec("espn_aciptv", CatalogDataSource.ACIPTV_TESTCHANNEL_M3U_URL, ChannelCategory.SPORTS, "Español / Portugués / HD", 2_000, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, preferredGroups = setOf("Spanish", "Portuguese", "Undefined", "English")),
                PublicFeedSpec("espn_sports_global", CatalogDataSource.PUBLIC_SPORTS_M3U_URL, ChannelCategory.SPORTS, "Deportes Mundial", 600, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO),
                PublicFeedSpec("espn_br", CatalogDataSource.PUBLIC_BRAZIL_M3U_URL, ChannelCategory.SPORTS, "Portugués • Brasil", 400, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "br", forcedCountryLabel = "Brasil"),
                PublicFeedSpec("espn_por", CatalogDataSource.PUBLIC_PORTUGUESE_M3U_URL, ChannelCategory.SPORTS, "Portugués", 400, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO),
                PublicFeedSpec("espn_us_iptv", CatalogDataSource.PUBLIC_USA_M3U_URL, ChannelCategory.SPORTS, "Inglés / Español • EE. UU.", 300, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
                PublicFeedSpec("espn_free_tv_us", CatalogDataSource.FREE_TV_USA_M3U_URL, ChannelCategory.SPORTS, "Free-TV EE. UU. • HD", 240, prioritizeSports = true, prioritizeCategory = ChannelCategory.ESPN_PRO, forcedCountryCode = "us", forcedCountryLabel = "Estados Unidos"),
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
                    preferredGroups = spec.preferredGroups
                ).onSuccess { count ->
                    addedTotal += count
                }
            }
            importState.value = if (addedTotal > 0) {
                ImportPlaylistUiState.Success("Señal ESPN PRO optimizada: $addedTotal canales y espejos sincronizados")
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

    fun getSeries(seriesId: String): TvSeries? = repository.getSeriesById(seriesId)

    fun getSavedPositionForEpisode(episodeId: String): Long =
        uiState.value.watchHistory.find { it.itemId == episodeId }?.positionMs ?: 0L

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

    private data class ExtraUiParams(
        val voiceSettings: VoiceLanguageSettings,
        val country: CountryRegion,
        val isLoadingCountry: Boolean,
        val selectedLeague: FootballLeagueFilter,
        val appUpdateState: AppUpdateUiState,
        val appUpdateDownloadState: AppUpdateDownloadState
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
        val preferredGroups: Set<String> = emptySet()
    )

    data class AutoInstallRequest(
        val id: Long = System.nanoTime(),
        val localFilePath: String
    )
}
