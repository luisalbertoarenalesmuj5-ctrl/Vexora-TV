package com.example.ui.screens

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.model.CatalogYearFilter
import com.example.model.ChannelCategory
import com.example.model.SeriesGenre
import com.example.model.TvSeries
import com.example.ui.VexoraUiState
import com.example.ui.components.SeriesPosterCard
import com.example.ui.components.VexoraAmbientGlowBackdrop
import com.example.ui.components.VexoraTopBar
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet

private enum class SeriesSortOrder(val labelEs: String) {
    DEFAULT("Destacadas"),
    MOST_EPISODES("+ Episodios"),
    NEWEST("Recientes"),
    TITLE_AZ("A-Z")
}

@Composable
fun SeriesScreen(
    uiState: VexoraUiState,
    userEmail: String?,
    userPhotoUrl: String?,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onSelectGenre: (SeriesGenre) -> Unit,
    onOpenSeries: (TvSeries) -> Unit,
    onLoadMoreSeries: () -> Unit,
    onOpenIptvChannels: (ChannelCategory) -> Unit = {},
    onCountryClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var groupByGenreMode by remember { mutableStateOf(false) }
    var onlyMarathonSeries by remember { mutableStateOf(false) }
    var sortOrder by remember { mutableStateOf(SeriesSortOrder.DEFAULT) }
    var inlineQuery by remember { mutableStateOf("") }
    var yearFilter by remember { mutableStateOf(CatalogYearFilter.ALL) }
    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val showScrollToTop by remember {
        derivedStateOf {
            if (groupByGenreMode) listState.firstVisibleItemIndex >= 2 else gridState.firstVisibleItemIndex >= 1
        }
    }

    val displayedSeries = remember(
        uiState.seriesOnlyCatalog,
        uiState.selectedGenre,
        inlineQuery,
        yearFilter,
        onlyMarathonSeries,
        sortOrder
    ) {
        val q = inlineQuery.trim()
        val base = uiState.seriesOnlyCatalog.asSequence()
            .filter { uiState.selectedGenre == SeriesGenre.ALL || it.genre == uiState.selectedGenre }
            .filter { yearFilter.matchesYear(it.year) }
            .filter {
                q.isEmpty() ||
                    it.title.contains(q, ignoreCase = true) ||
                    it.synopsis.contains(q, ignoreCase = true) ||
                    it.genre.labelEs.contains(q, ignoreCase = true) ||
                    it.year.toString().contains(q)
            }
            .filter { !onlyMarathonSeries || it.episodes.size >= 5 }
            .toList()
        when (sortOrder) {
            SeriesSortOrder.DEFAULT -> base
            SeriesSortOrder.MOST_EPISODES -> base.sortedByDescending { it.episodes.size }
            SeriesSortOrder.NEWEST -> base.sortedByDescending { it.year }
            SeriesSortOrder.TITLE_AZ -> base.sortedBy { it.title }
        }
    }

    val shouldAutoLoadMore by remember {
        derivedStateOf {
            val layoutInfo = gridState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 6 && lastVisible >= totalItems - 6
        }
    }

    LaunchedEffect(shouldAutoLoadMore, uiState.isLoadingArchiveSeries, groupByGenreMode, onlyMarathonSeries) {
        if (shouldAutoLoadMore && !uiState.isLoadingArchiveSeries && !groupByGenreMode && !onlyMarathonSeries) {
            onLoadMoreSeries()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("series_screen")
    ) {
        VexoraAmbientGlowBackdrop(
            primaryGlow = VexoraCyan,
            secondaryGlow = VexoraViolet
        )

        Column(modifier = Modifier.fillMaxSize()) {
        VexoraTopBar(
            onSearchClick = onSearchClick,
            onAccountClick = onAccountClick,
            userEmail = userEmail,
            userPhotoUrl = userPhotoUrl,
            selectedCountry = uiState.selectedCountry,
            onCountryClick = onCountryClick,
            onSettingsClick = onSettingsClick
        )

        if (uiState.isLoadingCountry) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = VexoraCyan,
                trackColor = ObsidianSurfaceElevated
            )
        }

        val inlineSearchSection: @Composable (Modifier) -> Unit = { mod ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(1.dp, DividerSubtle),
                modifier = mod
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = VexoraCyan, modifier = Modifier.size(18.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (inlineQuery.isEmpty()) {
                            Text(
                                text = "Buscar serie por título, género o año…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = inlineQuery,
                            onValueChange = { inlineQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                            cursorBrush = SolidColor(VexoraCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("series_search_input")
                        )
                    }
                    if (inlineQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { inlineQuery = "" },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.Filled.Clear,
                                contentDescription = "Limpiar búsqueda de series",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        val catalogHeaderSection: @Composable (Modifier) -> Unit = { mod ->
            BoxWithConstraints(modifier = mod.fillMaxWidth()) {
                val isUltraCompact = maxWidth < 400.dp
                val isCompactHeader = maxWidth < 520.dp
                val totalEps = remember(displayedSeries) {
                    displayedSeries.sumOf { it.episodes.size }
                }
                val headerTitle: @Composable (Modifier) -> Unit = { titleMod ->
                    Column(modifier = titleMod) {
                        Text(
                            text = if (isUltraCompact) {
                                "Series (${displayedSeries.size}) • $totalEps ep."
                            } else {
                                "Catálogo de Series (${displayedSeries.size})"
                            },
                            style = if (isCompactHeader) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!isUltraCompact) {
                            Text(
                                text = "$totalEps episodios por temporada • Maratones HD",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                val headerChips: @Composable () -> Unit = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = sortOrder != SeriesSortOrder.DEFAULT,
                            onClick = {
                                sortOrder = when (sortOrder) {
                                    SeriesSortOrder.DEFAULT -> SeriesSortOrder.MOST_EPISODES
                                    SeriesSortOrder.MOST_EPISODES -> SeriesSortOrder.NEWEST
                                    SeriesSortOrder.NEWEST -> SeriesSortOrder.TITLE_AZ
                                    SeriesSortOrder.TITLE_AZ -> SeriesSortOrder.DEFAULT
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Sort,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(sortOrder.labelEs, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VexoraCyan,
                                selectedLabelColor = ObsidianBg,
                                selectedLeadingIconColor = ObsidianBg,
                                containerColor = ObsidianSurfaceElevated,
                                labelColor = TextSecondary,
                                iconColor = VexoraCyan
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = sortOrder != SeriesSortOrder.DEFAULT,
                                borderColor = DividerSubtle,
                                selectedBorderColor = VexoraCyan
                            ),
                            modifier = Modifier.testTag("series_sort_toggle")
                        )

                        FilterChip(
                            selected = onlyMarathonSeries,
                            onClick = { onlyMarathonSeries = !onlyMarathonSeries },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.PlaylistPlay,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("+5 Ep.", maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VexoraAmber,
                                selectedLabelColor = ObsidianBg,
                                selectedLeadingIconColor = ObsidianBg,
                                containerColor = ObsidianSurfaceElevated,
                                labelColor = TextSecondary,
                                iconColor = VexoraAmber
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = onlyMarathonSeries,
                                borderColor = DividerSubtle,
                                selectedBorderColor = VexoraAmber
                            ),
                            modifier = Modifier.testTag("series_marathon_toggle")
                        )

                        FilterChip(
                            selected = groupByGenreMode,
                            onClick = { groupByGenreMode = !groupByGenreMode },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (groupByGenreMode) Icons.Filled.GridView else Icons.Filled.ViewAgenda,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(if (groupByGenreMode) "Grid" else "Géneros", maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VexoraViolet,
                                selectedLabelColor = TextPrimary,
                                selectedLeadingIconColor = TextPrimary,
                                containerColor = ObsidianSurfaceElevated,
                                labelColor = TextSecondary,
                                iconColor = VexoraCyan
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = groupByGenreMode,
                                borderColor = DividerSubtle,
                                selectedBorderColor = VexoraViolet
                            ),
                            modifier = Modifier.testTag("series_view_mode_toggle")
                        )
                    }
                }

                if (isCompactHeader) {
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        headerTitle(Modifier.fillMaxWidth())
                        headerChips()
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        headerTitle(Modifier.weight(1f))
                        headerChips()
                    }
                }
            }
        }

        val genreYearChipsRow: @Composable (PaddingValues) -> Unit = { pad ->
            LazyRow(
                contentPadding = pad,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SeriesGenre.entries, key = { it.name }) { genre ->
                    val selected = uiState.selectedGenre == genre
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectGenre(genre) },
                        label = { Text(genre.labelEs) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VexoraCyan,
                            selectedLabelColor = ObsidianBg,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = DividerSubtle,
                            selectedBorderColor = VexoraCyan
                        ),
                        modifier = Modifier.testTag("genre_chip_${genre.name.lowercase()}")
                    )
                }
                items(CatalogYearFilter.entries.filter { it != CatalogYearFilter.ALL }, key = { "syr_${it.name}" }) { yr ->
                    val selected = yearFilter == yr
                    FilterChip(
                        selected = selected,
                        onClick = { yearFilter = if (selected) CatalogYearFilter.ALL else yr },
                        label = { Text(yr.labelEs) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VexoraAmber,
                            selectedLabelColor = ObsidianBg,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = DividerSubtle,
                            selectedBorderColor = VexoraAmber
                        ),
                        modifier = Modifier.testTag("series_year_${yr.name.lowercase()}")
                    )
                }
            }
        }

        val iptvBannerItem: @Composable (Modifier) -> Unit = { bannerMod ->
            Surface(
                modifier = bannerMod
                    .fillMaxWidth()
                    .testTag("series_to_iptv_banner"),
                shape = RoundedCornerShape(14.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(VexoraLiveRed.copy(alpha = 0.55f), DividerSubtle, VexoraCyan.copy(alpha = 0.55f))
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LiveTv,
                        contentDescription = "Canales IPTV en vivo",
                        tint = VexoraCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "IPTV 24/7 en vivo:",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = false,
                        onClick = { onOpenIptvChannels(ChannelCategory.HORROR) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Whatshot,
                                contentDescription = null,
                                tint = VexoraLiveRed,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        label = { Text("Terror IPTV", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianBg,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = false,
                            borderColor = VexoraLiveRed.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("series_open_horror_iptv")
                    )
                    FilterChip(
                        selected = false,
                        onClick = { onOpenIptvChannels(ChannelCategory.SERIES) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.LiveTv,
                                contentDescription = null,
                                tint = VexoraCyan,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        label = { Text("Series IPTV", maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianBg,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = false,
                            borderColor = VexoraCyan.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("series_open_series_iptv")
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
        if (groupByGenreMode) {
            val grouped = remember(uiState.seriesOnlyCatalog, inlineQuery, yearFilter, onlyMarathonSeries) {
                val q = inlineQuery.trim()
                val buckets = LinkedHashMap<SeriesGenre, ArrayList<TvSeries>>()
                val seenPerGenre = LinkedHashMap<SeriesGenre, HashSet<String>>()
                for (item in uiState.seriesOnlyCatalog) {
                    if (item.genre == SeriesGenre.ALL) continue
                    if (!yearFilter.matchesYear(item.year)) continue
                    if (q.isNotEmpty() &&
                        !item.title.contains(q, ignoreCase = true) &&
                        !item.synopsis.contains(q, ignoreCase = true)
                    ) {
                        continue
                    }
                    if (onlyMarathonSeries && item.episodes.size < 5) continue
                    val seen = seenPerGenre.getOrPut(item.genre) { HashSet() }
                    if (seen.add(item.id)) {
                        buckets.getOrPut(item.genre) { ArrayList() }.add(item)
                    }
                }
                SeriesGenre.entries.mapNotNull { genre ->
                    val list = buckets[genre]
                    if (list != null && list.isNotEmpty()) genre to list else null
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "series_list_search") {
                    inlineSearchSection(Modifier.padding(horizontal = 16.dp))
                }
                item(key = "series_list_header") {
                    catalogHeaderSection(Modifier.padding(horizontal = 16.dp))
                }
                items(grouped, key = { it.first.name }) { (genre, list) ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "${genre.labelEs} (${list.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(list, key = { "grp_${genre.name}_${it.id}" }, contentType = { "series_poster" }) { series ->
                                SeriesPosterCard(
                                    series = series,
                                    onClick = { onOpenSeries(series) },
                                    modifier = Modifier.width(156.dp)
                                )
                            }
                        }
                    }
                }
                item(key = "series_list_iptv") {
                    iptvBannerItem(Modifier.padding(horizontal = 16.dp))
                }
                item(key = "series_list_load_more") {
                    LoadMoreArchiveSeriesCard(
                        totalSeriesCount = uiState.series.size,
                        isLoading = uiState.isLoadingArchiveSeries,
                        onLoadMore = onLoadMoreSeries,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        } else {
            val uniqueDisplayedSeries = remember(displayedSeries) {
                if (displayedSeries.size <= 1) displayedSeries else displayedSeries.distinctBy { it.id }
            }
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 900.dp -> 5
                    maxWidth >= 600.dp -> 4
                    maxWidth >= 420.dp -> 3
                    else -> 2
                }
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .testTag("series_feed_grid")
                ) {
                    item(key = "series_grid_top_controls", span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            inlineSearchSection(Modifier.padding(bottom = 4.dp))
                            catalogHeaderSection(Modifier)
                            genreYearChipsRow(PaddingValues(0.dp))
                        }
                    }
                    items(uniqueDisplayedSeries, key = { it.id }, contentType = { "series_poster" }) { series ->
                        SeriesPosterCard(
                            series = series,
                            onClick = { onOpenSeries(series) }
                        )
                    }
                    item(key = "series_grid_iptv", span = { GridItemSpan(maxLineSpan) }) {
                        iptvBannerItem(Modifier.padding(top = 4.dp))
                    }
                    item(key = "series_grid_load_more", span = { GridItemSpan(maxLineSpan) }) {
                        LoadMoreArchiveSeriesCard(
                            totalSeriesCount = uiState.series.size,
                            isLoading = uiState.isLoadingArchiveSeries,
                            onLoadMore = onLoadMoreSeries,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }

        androidx.compose.animation.AnimatedVisibility(
            visible = showScrollToTop,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            SmallFloatingActionButton(
                onClick = {
                    scope.launch {
                        if (groupByGenreMode) listState.animateScrollToItem(0) else gridState.animateScrollToItem(0)
                    }
                },
                containerColor = VexoraCyan,
                contentColor = ObsidianBg,
                modifier = Modifier.testTag("series_scroll_top_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = "Volver arriba en Series"
                )
            }
        }
        }
    }
    }
}

@Composable
private fun LoadMoreArchiveSeriesCard(
    totalSeriesCount: Int,
    isLoading: Boolean,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(VexoraCyan.copy(alpha = 0.65f), VexoraViolet.copy(alpha = 0.5f))
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(VexoraCyan.copy(alpha = 0.08f), ObsidianSurfaceElevated)
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Catálogo Cine & Series (${totalSeriesCount} de +${totalSeriesCount.coerceAtLeast(23_600)} títulos)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Text(
                text = "Desliza hacia abajo o pulsa el botón para cargar +100 películas de terror, acción, cine y series gratis.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Button(
                onClick = onLoadMore,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("series_load_more_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = ObsidianBg
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cargando más terror y acción…", color = ObsidianBg)
                } else {
                    Icon(
                        imageVector = Icons.Filled.CloudDownload,
                        contentDescription = null,
                        tint = ObsidianBg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cargar +100 de terror y acción gratis", color = ObsidianBg)
                }
            }
        }
    }
}
