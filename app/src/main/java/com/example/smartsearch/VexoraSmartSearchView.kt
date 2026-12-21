package com.example.smartsearch

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.model.CatalogSortMode
import com.example.model.CatalogYearFilter
import com.example.model.SearchContentScope
import com.example.model.SeriesGenre
import com.example.model.TvChannel
import com.example.ui.components.ChannelCard
import com.example.ui.components.VexoraAmbientGlowBackdrop
import com.example.ui.components.tvFocusHighlight
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StudioSignalGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet

@Composable
fun VexoraSmartSearchScreen(
    smartState: SmartSearchUiState,
    liveChannels: List<TvChannel>,
    favoriteIds: Set<String>,
    activeScope: SearchContentScope,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit,
    onSelectScope: (SearchContentScope) -> Unit,
    onSelectMediaType: (SmartMediaType) -> Unit,
    onSelectGenre: (SeriesGenre) -> Unit,
    onSelectYearFilter: (CatalogYearFilter) -> Unit,
    onSelectSortMode: (CatalogSortMode) -> Unit,
    onToggleOnlyPlayable: () -> Unit,
    onClearFilters: () -> Unit,
    onLoadNextPage: () -> Unit,
    onRetrySearch: () -> Unit,
    onOpenItem: (SmartSearchItem) -> Unit,
    onPlayItemDirect: (SmartSearchItem) -> Unit,
    onCloseDetail: () -> Unit,
    onRetryDetailSources: () -> Unit,
    onPlayDetailSource: (SmartSearchItem, SmartPlaybackSource) -> Unit,
    onPlayDetailEpisode: (SmartSearchItem, SmartSearchEpisode) -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavoriteChannel: (TvChannel) -> Unit,
    onBackClick: () -> Unit,
    onRemoveRecentQuery: (String) -> Unit = {},
    onClearRecentQueries: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showFiltersPanel by remember { mutableStateOf(false) }
    var expandHistory by remember { mutableStateOf(false) }
    var inAppBrowserUrl by remember { mutableStateOf<String?>(null) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    fun openGoogleSearch(overrideQuery: String = smartState.query) {
        keyboardController?.hide()
        inAppBrowserUrl = buildGoogleSearchUrl(overrideQuery, smartState.filters.mediaType)
    }

    fun openWhereToWatchSearch(title: String = smartState.query, year: Int = 0) {
        keyboardController?.hide()
        inAppBrowserUrl = buildWhereToWatchSearchUrl(title, year)
    }

    fun openNetflixSearch(overrideQuery: String = smartState.query) {
        keyboardController?.hide()
        inAppBrowserUrl = buildNetflixSearchUrl(overrideQuery)
    }

    fun handleVisitOrUrl(raw: String) {
        keyboardController?.hide()
        val target = if (isDirectWebUrl(raw)) {
            sanitizeSafeHttpsUrl(raw)
        } else {
            buildGoogleSearchUrl(raw, smartState.filters.mediaType)
        }
        inAppBrowserUrl = target
    }

    val speechIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Busca películas, series o anime")
        }
    }
    val voiceAvailable = remember(context, speechIntent) {
        runCatching { speechIntent.resolveActivity(context.packageManager) != null }.getOrDefault(false)
    }
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                onQueryChange(spoken)
                onSubmitQuery(spoken)
            }
        }
    }

    val showLiveChannelsOnly = activeScope == SearchContentScope.LIVE_TV
    val showLiveChannelsRail = (activeScope == SearchContentScope.ALL || activeScope == SearchContentScope.LIVE_TV) &&
        liveChannels.isNotEmpty()
    val hasActiveExtraFilters = smartState.filters.genre != SeriesGenre.ALL ||
        smartState.filters.yearFilter != CatalogYearFilter.ALL ||
        smartState.filters.sortMode != CatalogSortMode.FEATURED ||
        smartState.filters.onlyPlayable
    val isDiscoveryMode = !showLiveChannelsOnly &&
        smartState.query.isBlank() &&
        smartState.filters.mediaType == SmartMediaType.ALL &&
        !hasActiveExtraFilters

    val discoveryMovies = remember(smartState.items) {
        smartState.items.filter { it.mediaType == SmartMediaType.MOVIE }.take(12)
    }
    val discoverySeries = remember(smartState.items) {
        smartState.items.filter {
            it.mediaType == SmartMediaType.SERIES || it.mediaType == SmartMediaType.ANIME
        }.take(12)
    }

    val showRankingMode = !showLiveChannelsOnly && smartState.query.isBlank()

    val failedProviders = remember(smartState.providerDiagnostics) {
        smartState.providerDiagnostics.filter { !it.succeeded && !it.errorMessage.isNullOrBlank() }
    }

    val placeholderText = when {
        showLiveChannelsOnly -> "Buscar canal en vivo o URL…"
        smartState.filters.mediaType == SmartMediaType.MOVIE -> "Buscar película o URL…"
        smartState.filters.mediaType == SmartMediaType.SERIES -> "Buscar serie o URL…"
        smartState.filters.mediaType == SmartMediaType.ANIME -> "Buscar anime o URL…"
        else -> "Buscar película, serie o URL…"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("search_screen")
    ) {
        VexoraAmbientGlowBackdrop(
            primaryGlow = VexoraElectricBlue,
            secondaryGlow = VexoraViolet
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            SeekeeMinimalTopBar(
                lastLatencyMs = smartState.lastLatencyMs,
                fromCache = smartState.fromCache,
                showFiltersPanel = showFiltersPanel,
                hasActiveFilters = hasActiveExtraFilters,
                onBackClick = onBackClick,
                onToggleFilters = { showFiltersPanel = !showFiltersPanel }
            )

            // When typing or browsing Live TV, keep underline category tabs accessible directly below top bar
            if (!showRankingMode) {
                Surface(
                    color = ObsidianBg.copy(alpha = 0.85f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    SeekeeRankingTabsRow(
                        activeScope = activeScope,
                        activeMediaType = smartState.filters.mediaType,
                        liveChannelCount = liveChannels.size,
                        onSelectScope = onSelectScope,
                        onSelectMediaType = onSelectMediaType
                    )
                }
            }

            // Expandable Filters Strip
            AnimatedVisibility(visible = showFiltersPanel && !showLiveChannelsOnly) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .testTag("smart_filters_panel")
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "only_playable_filter") {
                            val selected = smartState.filters.onlyPlayable
                            FilterChip(
                                selected = selected,
                                onClick = onToggleOnlyPlayable,
                                leadingIcon = {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                },
                                label = { Text("Solo con stream") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StudioSignalGreen.copy(alpha = 0.25f),
                                    selectedLabelColor = StudioSignalGreen,
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = DividerSubtle,
                                    selectedBorderColor = StudioSignalGreen
                                ),
                                modifier = Modifier.testTag("smart_only_playable_chip")
                            )
                        }
                        items(SeriesGenre.entries, key = { "sg_${it.name}" }) { genre ->
                            val selected = smartState.filters.genre == genre
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectGenre(genre) },
                                label = { Text(genre.labelEs) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VexoraViolet,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = DividerSubtle,
                                    selectedBorderColor = VexoraViolet
                                ),
                                modifier = Modifier.testTag("search_genre_${genre.name.lowercase()}")
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(CatalogYearFilter.entries, key = { "sy_${it.name}" }) { yr ->
                            val selected = smartState.filters.yearFilter == yr
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectYearFilter(yr) },
                                label = { Text(yr.labelEs) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VexoraAmber,
                                    selectedLabelColor = ObsidianBg,
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("search_year_${yr.name.lowercase()}")
                            )
                        }
                        items(CatalogSortMode.entries, key = { "ss_${it.name}" }) { sortMode ->
                            val selected = smartState.filters.sortMode == sortMode
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSortMode(sortMode) },
                                label = { Text("Orden: ${sortMode.labelEs}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VexoraCyan,
                                    selectedLabelColor = ObsidianBg,
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("search_sort_${sortMode.name.lowercase()}")
                            )
                        }
                        if (hasActiveExtraFilters) {
                            item(key = "clear_filters_btn") {
                                TextButton(onClick = onClearFilters) {
                                    Text("Limpiar filtros", color = VexoraCyan)
                                }
                            }
                        }
                    }
                }
            }

            // Seekee-style Instant Suggestions dropdown while typing
            if (smartState.suggestions.isNotEmpty() && !showLiveChannelsOnly && smartState.query.isNotBlank()) {
                SeekeeInstantAutocompleteCard(
                    query = smartState.query,
                    mediaType = smartState.filters.mediaType,
                    suggestions = smartState.suggestions,
                    onSubmitSuggestion = { q ->
                        keyboardController?.hide()
                        onSubmitQuery(q)
                    },
                    onFillSuggestion = { q ->
                        onQueryChange(q)
                    },
                    onOpenGoogleSearch = { openGoogleSearch() },
                    onOpenNetflixSearch = { openNetflixSearch() }
                )
            }

            if (smartState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = VexoraCyan,
                    trackColor = VexoraViolet.copy(alpha = 0.25f)
                )
            }

            // Main Results List / Adaptive Responsive Grid
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val columns = when {
                    maxWidth >= 980.dp -> 3
                    maxWidth >= 620.dp -> 2
                    else -> 1
                }
                val chunkedSmartItems = remember(smartState.items, columns) {
                    smartState.items.chunked(columns)
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .animateContentSize()
                        .testTag("smart_results_grid")
                ) {
                    // Provider Diagnostics / Partial API Error Banner
                    if (failedProviders.isNotEmpty() && !showLiveChannelsOnly) {
                        item(key = "provider_diagnostics_banner") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianSurfaceElevated,
                                border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("smart_error_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = VexoraAmber)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Aviso de proveedores externos",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = failedProviders.joinToString(" • ") {
                                                "${it.providerName}: ${it.errorMessage}"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onRetrySearch,
                                        border = BorderStroke(1.dp, VexoraCyan),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("smart_retry_button")
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = VexoraCyan, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reintentar", color = VexoraCyan)
                                    }
                                }
                            }
                        }
                    }

                    if (!showLiveChannelsOnly) {
                        if (showRankingMode) {
                            item(key = "seekee_quick_explore") {
                                SeekeeQuickExploreChips(
                                    onSelectTag = { tag ->
                                        keyboardController?.hide()
                                        onQueryChange(tag)
                                        onSubmitQuery(tag)
                                    },
                                    onOpenInAppGoogle = { openGoogleSearch() },
                                    onOpenInAppNetflix = { openNetflixSearch() }
                                )
                            }
                            item(key = "seekee_free_platforms_section") {
                                SeekeeFreePlatformsSection(
                                    query = smartState.query,
                                    onOpenPlatformUrl = { url ->
                                        keyboardController?.hide()
                                        inAppBrowserUrl = sanitizeSafeHttpsUrl(url)
                                    }
                                )
                            }
                        }
                        if (showRankingMode && smartState.recentQueries.isNotEmpty()) {
                            item(key = "seekee_history_section") {
                                SeekeeHistorySection(
                                    recentQueries = smartState.recentQueries,
                                    expanded = expandHistory,
                                    onToggleExpanded = { expandHistory = !expandHistory },
                                    onSelectQuery = { q ->
                                        keyboardController?.hide()
                                        onQueryChange(q)
                                        onSubmitQuery(q)
                                    },
                                    onRemoveQuery = onRemoveRecentQuery,
                                    onClearAll = onClearRecentQueries
                                )
                            }
                        }
                        if (showRankingMode) {
                            item(key = "seekee_ranking_popular_card") {
                                SeekeeRankingPopularCard(
                                    items = smartState.items,
                                    activeScope = activeScope,
                                    activeMediaType = smartState.filters.mediaType,
                                    liveChannelCount = liveChannels.size,
                                    onSelectScope = onSelectScope,
                                    onSelectMediaType = onSelectMediaType,
                                    onOpenItem = onOpenItem,
                                    onSeeAll = {
                                        if (smartState.filters.mediaType == SmartMediaType.ALL) {
                                            onSelectScope(SearchContentScope.MOVIES)
                                            onSelectMediaType(SmartMediaType.MOVIE)
                                        }
                                    }
                                )
                            }
                        }
                        if (smartState.items.isNotEmpty()) {
                            item(key = "smart_results_header") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = when {
                                            showRankingMode -> "Explorar catálogo (${smartState.items.size})"
                                            smartState.filters.mediaType == SmartMediaType.MOVIE -> "Películas (${smartState.items.size})"
                                            smartState.filters.mediaType == SmartMediaType.SERIES -> "Series (${smartState.items.size})"
                                            smartState.filters.mediaType == SmartMediaType.ANIME -> "Anime (${smartState.items.size})"
                                            else -> "Resultados inteligentes (${smartState.items.size})"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    if (smartState.providerDiagnostics.isNotEmpty()) {
                                        val activeProviders = smartState.providerDiagnostics
                                            .filter { it.succeeded && it.resultCount > 0 }
                                            .joinToString(" • ") { it.providerName }
                                        if (activeProviders.isNotBlank()) {
                                            Text(
                                                text = activeProviders,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = VexoraCyan,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            items(chunkedSmartItems, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { item ->
                                        SmartSearchCinematicCard(
                                            item = item,
                                            onOpenDetail = { onOpenItem(item) },
                                            onPlayOrResolve = {
                                                if (item.hasPlayableSource) onPlayItemDirect(item) else onOpenItem(item)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(columns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            if (smartState.hasMorePages) {
                                item(key = "smart_pagination_footer") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        OutlinedButton(
                                            onClick = onLoadNextPage,
                                            enabled = !smartState.isLoadingMore,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(
                                                1.2.dp,
                                                Brush.horizontalGradient(listOf(VexoraElectricBlue, VexoraViolet))
                                            ),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .tvFocusHighlight(RoundedCornerShape(14.dp))
                                                .testTag("smart_load_more_button")
                                        ) {
                                            if (smartState.isLoadingMore) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = VexoraCyan
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text("Cargando página ${smartState.currentPage + 1}…", color = TextPrimary)
                                            } else {
                                                Text(
                                                    text = "Cargar más resultados (Pág. ${smartState.currentPage + 1})",
                                                    color = VexoraCyan,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (!smartState.isLoading && !showLiveChannelsRail) {
                            item(key = "smart_empty_state") {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = ObsidianSurfaceElevated,
                                    border = BorderStroke(1.dp, DividerSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = if (smartState.query.isBlank()) {
                                                "Explora películas, series y anime en fuentes autorizadas."
                                            } else {
                                                "No encontramos coincidencias para \"${smartState.query}\"."
                                            },
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = TextSecondary
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            if (hasActiveExtraFilters) {
                                                OutlinedButton(
                                                    onClick = onClearFilters,
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Text("Limpiar filtros", color = VexoraAmber)
                                                }
                                            }
                                            Button(
                                                onClick = onRetrySearch,
                                                colors = ButtonDefaults.buttonColors(containerColor = VexoraElectricBlue),
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Text("Buscar de nuevo", color = Color.White)
                                            }
                                        }
                                        SeekeeGoogleSearchBanner(
                                            query = smartState.query,
                                            mediaType = smartState.filters.mediaType,
                                            onOpenGoogleSearch = { openWhereToWatchSearch(smartState.query) },
                                            onOpenNetflixSearch = { openNetflixSearch() },
                                            onOpenInAppUrl = { url -> inAppBrowserUrl = sanitizeSafeHttpsUrl(url) }
                                        )
                                    }
                                }
                            }
                        }

                        if (smartState.query.isNotBlank() && smartState.items.isNotEmpty()) {
                            item(key = "seekee_google_results_banner") {
                                SeekeeGoogleSearchBanner(
                                    query = smartState.query,
                                    mediaType = smartState.filters.mediaType,
                                    onOpenGoogleSearch = { openWhereToWatchSearch(smartState.query) },
                                    onOpenNetflixSearch = { openNetflixSearch() },
                                    onOpenInAppUrl = { url -> inAppBrowserUrl = sanitizeSafeHttpsUrl(url) }
                                )
                            }
                        }
                    }

                    if (showLiveChannelsRail) {
                        item(key = "channels_section_header") {
                            Text(
                                text = "Canales en vivo (${liveChannels.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(liveChannels.take(40), key = { "sch_${it.id}" }) { channel ->
                            ChannelCard(
                                channel = channel,
                                isFavorite = favoriteIds.contains(channel.id),
                                onPlayClick = { onPlayChannel(channel) },
                                onFavoriteClick = { onToggleFavoriteChannel(channel) }
                            )
                        }
                    }
                }
            }

            // Sleek floating bottom search dock opening Google ES & URLs right inside the app
            SeekeeBottomSearchDock(
                query = smartState.query,
                placeholderText = placeholderText,
                voiceAvailable = voiceAvailable,
                onQueryChange = onQueryChange,
                onSubmit = {
                    keyboardController?.hide()
                    if (isDirectWebUrl(smartState.query)) {
                        handleVisitOrUrl(smartState.query)
                    } else {
                        onSubmitQuery(smartState.query)
                    }
                },
                onOpenInAppWebClick = { handleVisitOrUrl(smartState.query) },
                onVoiceClick = {
                    runCatching { voiceLauncher.launch(speechIntent) }
                }
            )
        }

        // Full Detail Modal / Sheet when a title is selected
        AnimatedVisibility(
            visible = smartState.selectedItem != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val selected = smartState.selectedItem
            if (selected != null) {
                SmartSearchDetailOverlay(
                    item = selected,
                    isResolvingDetail = smartState.isResolvingDetail,
                    onClose = onCloseDetail,
                    onRetrySources = onRetryDetailSources,
                    onPlaySource = { src -> onPlayDetailSource(selected, src) },
                    onPlayEpisode = { ep -> onPlayDetailEpisode(selected, ep) },
                    onOpenInAppUrl = { url -> inAppBrowserUrl = sanitizeSafeHttpsUrl(url) },
                    onOpenNetflixSearch = { openNetflixSearch(selected.title) }
                )
            }
        }

        // In-app WebView Browser Overlay (Google ES & URLs stay inside VEXORA TV)
        AnimatedVisibility(
            visible = inAppBrowserUrl != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val browserUrl = inAppBrowserUrl
            if (browserUrl != null) {
                SeekeeInAppBrowserOverlay(
                    initialUrl = browserUrl,
                    onClose = { inAppBrowserUrl = null }
                )
            }
        }
    }
}

@Composable
private fun SmartSearchCinematicCard(
    item: SmartSearchItem,
    onOpenDetail: () -> Unit,
    onPlayOrResolve: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val typeAccent = when (item.mediaType) {
        SmartMediaType.ANIME -> VexoraCyan
        SmartMediaType.SERIES -> VexoraViolet
        else -> VexoraElectricBlue
    }
    val statusColor = if (item.hasPlayableSource) StudioSignalGreen else VexoraAmber

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .tvFocusHighlight(shape = RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenDetail)
            .testTag("smart_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            1.2.dp,
            Brush.horizontalGradient(listOf(typeAccent.copy(alpha = 0.68f), DividerSubtle))
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Cinematic Poster
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, typeAccent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .width(96.dp)
                    .aspectRatio(3f / 4f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = item.fallbackResId),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (!item.posterUrl.isNullOrBlank()) {
                        val req = remember(item.posterUrl, context) {
                            ImageRequest.Builder(context)
                                .data(item.posterUrl)
                                .size(240, 320)
                                .precision(Precision.INEXACT)
                                .bitmapConfig(Bitmap.Config.RGB_565)
                                .build()
                        }
                        AsyncImage(
                            model = req,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(bottomEnd = 8.dp),
                        color = ObsidianBg.copy(alpha = 0.85f),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = item.mediaType.labelEs.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = typeAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = statusColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (item.hasPlayableSource) "FUENTE HD" else "FICHA OFICIAL",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (item.year > 0) {
                        Text(
                            text = item.year.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = VexoraAmber
                        )
                    }
                    if (item.seasonsCount > 0 && item.mediaType != SmartMediaType.MOVIE) {
                        Text(
                            text = "• ${item.seasonsCount} temp.",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                            maxLines = 1
                        )
                    }
                }

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = VexoraAmber, modifier = Modifier.size(13.dp))
                    Text(
                        text = item.ratingLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraAmber,
                        maxLines = 1
                    )
                    val genreSummary = item.genres.take(2).joinToString(" • ")
                    if (genreSummary.isNotBlank()) {
                        Text(
                            text = "• $genreSummary",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = item.synopsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (item.providerBadges.isNotEmpty()) {
                    Text(
                        text = item.providerBadges.joinToString(" + "),
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Button(
                        onClick = onPlayOrResolve,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (item.hasPlayableSource) VexoraElectricBlue else VexoraViolet
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("smart_play_btn_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (item.hasPlayableSource) Icons.Filled.PlayArrow else Icons.Filled.Search,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (item.hasPlayableSource) "Reproducir" else "Buscar fuente",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenDetail,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DividerSubtle),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("smart_detail_btn_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Ficha",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
