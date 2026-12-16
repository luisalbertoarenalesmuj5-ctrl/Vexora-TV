package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.model.TvSeries
import com.example.model.WatchProgress
import com.example.model.progressFraction
import com.example.model.seasonNumbers
import com.example.ui.VexoraUiState
import com.example.ui.components.ChannelCard
import com.example.ui.components.VexoraAmbientGlowBackdrop
import com.example.ui.components.tvFocusHighlight
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraViolet

@Composable
fun SearchScreen(
    uiState: VexoraUiState,
    onQueryChange: (String) -> Unit,
    onSelectScope: (SearchContentScope) -> Unit = {},
    onSelectGenre: (SeriesGenre) -> Unit = {},
    onSelectYearFilter: (CatalogYearFilter) -> Unit = {},
    onSelectSortMode: (CatalogSortMode) -> Unit = {},
    onClearFilters: () -> Unit = {},
    onBackClick: () -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavoriteChannel: (TvChannel) -> Unit,
    onOpenSeries: (TvSeries) -> Unit,
    onPlayVodDirect: (TvSeries) -> Unit = onOpenSeries,
    onTriggerArchiveSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val channels = uiState.searchMatchingChannels
    val movies = uiState.searchMatchingMovies
    val seriesOnly = uiState.searchMatchingSeriesOnly
    var showFiltersPanel by remember { mutableStateOf(true) }

    val progressBySeriesOrItem = remember(uiState.watchHistory) {
        uiState.watchHistory.associateBy { it.seriesId ?: it.itemId }
    }

    val hasActiveVodFilters = uiState.searchGenre != SeriesGenre.ALL ||
        uiState.searchYearFilter != CatalogYearFilter.ALL ||
        uiState.searchSortMode != CatalogSortMode.FEATURED

    val showMoviesSection = uiState.searchScope == SearchContentScope.ALL || uiState.searchScope == SearchContentScope.MOVIES
    val showSeriesSection = uiState.searchScope == SearchContentScope.ALL || uiState.searchScope == SearchContentScope.SERIES
    val showChannelsSection = uiState.searchScope == SearchContentScope.ALL || uiState.searchScope == SearchContentScope.LIVE_TV

    val visibleMovies = if (showMoviesSection) movies else emptyList()
    val visibleSeries = if (showSeriesSection) seriesOnly else emptyList()
    val visibleChannels = if (showChannelsSection) channels else emptyList()

    val quickTags = remember(uiState.searchScope) {
        when (uiState.searchScope) {
            SearchContentScope.LIVE_TV -> listOf("LaLiga", "Champions", "ESPN", "Noticias", "Deportes", "Terror", "Guatemala")
            SearchContentScope.SERIES -> listOf("Sci-Fi", "Terror", "Misterio", "Acción", "Animación", "Clásico")
            SearchContentScope.MOVIES -> listOf("Acción", "Terror", "Sci-Fi", "Suspenso", "Comedia", "Cine")
            SearchContentScope.ALL -> listOf("Terror", "Acción", "LaLiga", "Champions", "Sci-Fi", "Cine", "Animación", "Guatemala")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("search_screen")
    ) {
        VexoraAmbientGlowBackdrop(
            primaryGlow = VexoraCyan,
            secondaryGlow = VexoraViolet
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Modern Top Search Header
            Surface(
                color = ObsidianSurfaceElevated.copy(alpha = 0.92f),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(VexoraCyan.copy(alpha = 0.45f), VexoraViolet.copy(alpha = 0.45f)))
                ),
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .tvFocusHighlight(shape = RoundedCornerShape(12.dp))
                                .testTag("search_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = TextPrimary
                            )
                        }

                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onQueryChange,
                            placeholder = {
                                Text(
                                    when (uiState.searchScope) {
                                        SearchContentScope.MOVIES -> "Buscar películas por título, género o año…"
                                        SearchContentScope.SERIES -> "Buscar series, temporadas o episodios…"
                                        SearchContentScope.LIVE_TV -> "Buscar canal en vivo, liga o país…"
                                        SearchContentScope.ALL -> "Buscar películas, series, canales o Archive.org…"
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null, tint = VexoraCyan)
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onQueryChange("") },
                                        modifier = Modifier.testTag("search_clear_button")
                                    ) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Limpiar búsqueda", tint = TextSecondary)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VexoraCyan,
                                unfocusedBorderColor = DividerSubtle,
                                focusedContainerColor = ObsidianBg.copy(alpha = 0.88f),
                                unfocusedContainerColor = ObsidianBg.copy(alpha = 0.72f),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_input_field")
                        )

                        IconButton(
                            onClick = { showFiltersPanel = !showFiltersPanel },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .tvFocusHighlight(shape = RoundedCornerShape(12.dp))
                                .testTag("search_filters_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FilterList,
                                contentDescription = "Mostrar u ocultar filtros",
                                tint = if (showFiltersPanel || hasActiveVodFilters) VexoraCyan else TextSecondary
                            )
                        }
                    }

                    // Scope Tabs (Todo / Películas / Series / TV en Vivo)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(SearchContentScope.entries, key = { it.name }) { scope ->
                            val selected = uiState.searchScope == scope
                            val countSuffix = when (scope) {
                                SearchContentScope.MOVIES -> " (${movies.size})"
                                SearchContentScope.SERIES -> " (${seriesOnly.size})"
                                SearchContentScope.LIVE_TV -> " (${channels.size})"
                                SearchContentScope.ALL -> ""
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectScope(scope) },
                                label = { Text("${scope.labelEs}$countSuffix") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VexoraCyan,
                                    selectedLabelColor = ObsidianBg,
                                    containerColor = ObsidianBg,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = DividerSubtle,
                                    selectedBorderColor = VexoraCyan
                                ),
                                modifier = Modifier.testTag("search_scope_${scope.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Expandable Genre / Year / Sort Filter Strip
            AnimatedVisibility(visible = showFiltersPanel && uiState.searchScope != SearchContentScope.LIVE_TV) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(SeriesGenre.entries, key = { "sg_${it.name}" }) { genre ->
                            val selected = uiState.searchGenre == genre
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
                            val selected = uiState.searchYearFilter == yr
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
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = DividerSubtle,
                                    selectedBorderColor = VexoraAmber
                                ),
                                modifier = Modifier.testTag("search_year_${yr.name.lowercase()}")
                            )
                        }
                        items(CatalogSortMode.entries, key = { "ss_${it.name}" }) { sortMode ->
                            val selected = uiState.searchSortMode == sortMode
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
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = DividerSubtle,
                                    selectedBorderColor = VexoraCyan
                                ),
                                modifier = Modifier.testTag("search_sort_${sortMode.name.lowercase()}")
                            )
                        }
                        if (hasActiveVodFilters) {
                            item(key = "clear_filters_btn") {
                                TextButton(onClick = onClearFilters) {
                                    Text("Limpiar filtros", color = VexoraCyan)
                                }
                            }
                        }
                    }
                }
            }

            // Quick Search Suggestion Pills
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickTags, key = { "qt_$it" }) { tag ->
                    val isTagActive = uiState.searchQuery.equals(tag, ignoreCase = true)
                    FilterChip(
                        selected = isTagActive,
                        onClick = { onQueryChange(if (isTagActive) "" else tag) },
                        label = { Text(tag) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VexoraCyan,
                            selectedLabelColor = ObsidianBg,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isTagActive,
                            borderColor = DividerSubtle,
                            selectedBorderColor = VexoraCyan
                        ),
                        modifier = Modifier.testTag("search_quick_${tag.lowercase().replace(" ", "_")}")
                    )
                }
            }

            if (uiState.isSearchingArchive) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = VexoraCyan
                    )
                    Text(
                        text = "Buscando más títulos gratis en Archive.org…",
                        style = MaterialTheme.typography.labelMedium,
                        color = VexoraCyan
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (visibleMovies.isNotEmpty()) {
                    item(key = "movies_section_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Movie, contentDescription = null, tint = VexoraCyan, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "Películas (${visibleMovies.size})",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                            if (uiState.searchQuery.trim().length >= 2 && !uiState.isSearchingArchive) {
                                OutlinedButton(
                                    onClick = onTriggerArchiveSearch,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudDownload,
                                        contentDescription = null,
                                        tint = VexoraCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Archive.org", color = VexoraCyan)
                                }
                            }
                        }
                    }

                    items(visibleMovies.take(40), key = { "smov_${it.id}" }) { movie ->
                        VodSearchRichCard(
                            item = movie,
                            isSeriesCard = false,
                            watchProgress = progressBySeriesOrItem[movie.id],
                            onPlayDirect = { onPlayVodDirect(movie) },
                            onOpenDetails = { onOpenSeries(movie) },
                            modifier = Modifier.testTag("search_movie_card_${movie.id}")
                        )
                    }
                }

                if (visibleSeries.isNotEmpty()) {
                    item(key = "series_section_header") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = if (visibleMovies.isNotEmpty()) 6.dp else 0.dp)
                        ) {
                            Icon(Icons.Filled.Tv, contentDescription = null, tint = VexoraViolet, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Series (${visibleSeries.size})",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                    }

                    items(visibleSeries.take(40), key = { "sser_${it.id}" }) { seriesItem ->
                        VodSearchRichCard(
                            item = seriesItem,
                            isSeriesCard = true,
                            watchProgress = progressBySeriesOrItem[seriesItem.id],
                            onPlayDirect = { onPlayVodDirect(seriesItem) },
                            onOpenDetails = { onOpenSeries(seriesItem) },
                            modifier = Modifier.testTag("search_series_card_${seriesItem.id}")
                        )
                    }
                }

                if (visibleChannels.isNotEmpty()) {
                    item(key = "channels_section_header") {
                        Text(
                            text = "Canales en vivo (${visibleChannels.size})",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            modifier = Modifier.padding(top = if (visibleMovies.isNotEmpty() || visibleSeries.isNotEmpty()) 6.dp else 0.dp)
                        )
                    }
                    items(visibleChannels, key = { "sch_${it.id}" }) { channel ->
                        ChannelCard(
                            channel = channel,
                            isFavorite = uiState.favoriteIds.contains(channel.id),
                            onPlayClick = { onPlayChannel(channel) },
                            onFavoriteClick = { onToggleFavoriteChannel(channel) }
                        )
                    }
                }

                if (visibleMovies.isEmpty() && visibleSeries.isEmpty() && visibleChannels.isEmpty() && !uiState.isSearchingArchive) {
                    item(key = "search_empty_state") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianSurfaceElevated,
                            border = BorderStroke(1.dp, DividerSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Text(
                                    text = if (uiState.searchQuery.isBlank()) {
                                        "No hay resultados para los filtros activos."
                                    } else {
                                        "No encontramos resultados locales para \"${uiState.searchQuery}\"."
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextSecondary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (hasActiveVodFilters) {
                                        OutlinedButton(
                                            onClick = onClearFilters,
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text("Limpiar filtros", color = VexoraAmber)
                                        }
                                    }
                                    if (uiState.searchQuery.trim().length >= 2) {
                                        Button(
                                            onClick = onTriggerArchiveSearch,
                                            colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text("Buscar en Archive.org", color = ObsidianBg)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VodSearchRichCard(
    item: TvSeries,
    isSeriesCard: Boolean,
    watchProgress: WatchProgress?,
    onPlayDirect: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val durationLabel = remember(item.episodes) {
        item.episodes.firstOrNull()?.durationLabel.orEmpty()
    }
    val seasonsCount = remember(item.episodes) { item.seasonNumbers.size.coerceAtLeast(1) }
    val accent = if (isSeriesCard) VexoraViolet else VexoraCyan
    val progressRatio = watchProgress?.progressFraction ?: 0f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .tvFocusHighlight(shape = RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenDetails),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            1.15.dp,
            Brush.horizontalGradient(
                listOf(accent.copy(alpha = 0.55f), DividerSubtle)
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .width(92.dp)
                    .aspectRatio(3f / 4f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = item.posterResId),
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
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = item.genre.labelEs.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent,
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
                    if (isSeriesCard) {
                        Text(
                            text = "• $seasonsCount temp. • ${item.episodes.size} ep.",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                            maxLines = 1
                        )
                    } else if (durationLabel.isNotBlank()) {
                        Text(
                            text = "• $durationLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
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
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = VexoraAmber, modifier = Modifier.size(13.dp))
                    Text(
                        text = item.ratingLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraAmber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = item.synopsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (progressRatio > 0f && progressRatio < 0.95f) {
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = VexoraCyan,
                        trackColor = ObsidianBg
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Button(
                        onClick = onPlayDirect,
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = if (isSeriesCard) TextPrimary else ObsidianBg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (progressRatio > 0f && progressRatio < 0.95f) "Continuar" else "Ver",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isSeriesCard) TextPrimary else ObsidianBg
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenDetails,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DividerSubtle),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isSeriesCard) "Episodios" else "Ficha",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
