package com.example.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.model.CatalogYearFilter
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

private enum class MovieHubFilter(val labelEs: String, val genre: SeriesGenre?) {
    ALL("Todas", null),
    RECOMMENDED("Recomendadas", SeriesGenre.MOVIES),
    ACTION("Acción", SeriesGenre.ACTION),
    HORROR("Terror", SeriesGenre.HORROR),
    SCI_FI("Sci-Fi", SeriesGenre.SCI_FI),
    THRILLER("Suspenso", SeriesGenre.THRILLER),
    MYSTERY("Misterio", SeriesGenre.MYSTERY),
    COMEDY("Comedia", SeriesGenre.COMEDY),
    ANIMATION("Animación", SeriesGenre.ANIMATION)
}

private enum class MovieSortOrder(val labelEs: String) {
    FEATURED("Destacadas"),
    NEWEST("Recientes"),
    TITLE_AZ("A-Z")
}

@Composable
fun MoviesScreen(
    uiState: VexoraUiState,
    userEmail: String?,
    userPhotoUrl: String?,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onOpenMovie: (TvSeries) -> Unit,
    onPlayMovieFirst: (TvSeries) -> Unit,
    onLoadMoreMovies: () -> Unit,
    onOpenFavoritesTab: () -> Unit = {},
    onCountryClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableStateOf(MovieHubFilter.ALL) }
    var yearFilter by remember { mutableStateOf(CatalogYearFilter.ALL) }
    var inlineQuery by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf(if (uiState.moviesRecentRequested) MovieSortOrder.NEWEST else MovieSortOrder.FEATURED) }
    var onlyFavorites by remember { mutableStateOf(false) }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val showScrollToTop by remember {
        derivedStateOf { gridState.firstVisibleItemIndex >= 1 }
    }

    LaunchedEffect(uiState.moviesRecentRequested) {
        if (uiState.moviesRecentRequested) {
            sortOrder = MovieSortOrder.NEWEST
        }
    }

    val filteredMovies = remember(
        uiState.moviesCatalog,
        activeFilter,
        yearFilter,
        inlineQuery,
        sortOrder,
        onlyFavorites,
        uiState.favoriteIds
    ) {
        val q = inlineQuery.trim()
        val base = uiState.moviesCatalog.asSequence()
            .filter { movie ->
                activeFilter.genre == null || movie.genre == activeFilter.genre
            }
            .filter { movie ->
                yearFilter.matchesYear(movie.year)
            }
            .filter { movie ->
                q.isEmpty() ||
                    movie.title.contains(q, ignoreCase = true) ||
                    movie.synopsis.contains(q, ignoreCase = true) ||
                    movie.genre.labelEs.contains(q, ignoreCase = true) ||
                    movie.year.toString().contains(q)
            }
            .filter { movie ->
                !onlyFavorites || movie.id in uiState.favoriteIds
            }
            .distinctBy { it.id }
            .toList()
        when (sortOrder) {
            MovieSortOrder.FEATURED -> base
            MovieSortOrder.NEWEST -> base.sortedByDescending { it.year }
            MovieSortOrder.TITLE_AZ -> base.sortedBy { it.title }
        }
    }

    val spotlightMovie = remember(filteredMovies, uiState.moviesCatalog) {
        filteredMovies.firstOrNull() ?: uiState.moviesCatalog.firstOrNull()
    }

    val recommendedRail = remember(uiState.moviesCatalog) {
        uiState.moviesCatalog.sortedByDescending { it.year }.take(16)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("movies_screen")
    ) {
        VexoraAmbientGlowBackdrop(
            primaryGlow = VexoraViolet,
            secondaryGlow = VexoraCyan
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

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val isWideSpotlight = maxWidth >= 540.dp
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
                        .testTag("movies_feed_grid")
                ) {
                    item(key = "movies_grid_top_controls", span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ObsidianSurfaceElevated,
                            border = BorderStroke(1.dp, DividerSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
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
                                            text = "Buscar película por título, género o año…",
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
                                            .testTag("movies_search_input")
                                    )
                                }
                                if (inlineQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { inlineQuery = "" },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            Icons.Filled.Clear,
                                            contentDescription = "Limpiar búsqueda de películas",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val isCompactHeader = maxWidth < 500.dp
                            val headerTitle: @Composable (Modifier) -> Unit = { titleMod ->
                                Column(modifier = titleMod) {
                                    Text(
                                        text = "Catálogo de Películas (${filteredMovies.size})",
                                        style = if (isCompactHeader) MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.headlineMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Cine HD • Sinopsis • Géneros • Año y clasificación",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            val headerChips: @Composable () -> Unit = {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = sortOrder != MovieSortOrder.FEATURED,
                                        onClick = {
                                            sortOrder = when (sortOrder) {
                                                MovieSortOrder.FEATURED -> MovieSortOrder.NEWEST
                                                MovieSortOrder.NEWEST -> MovieSortOrder.TITLE_AZ
                                                MovieSortOrder.TITLE_AZ -> MovieSortOrder.FEATURED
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
                                            selected = sortOrder != MovieSortOrder.FEATURED,
                                            borderColor = DividerSubtle,
                                            selectedBorderColor = VexoraCyan
                                        ),
                                        modifier = Modifier.testTag("movies_sort_toggle")
                                    )

                                    FilterChip(
                                        selected = onlyFavorites,
                                        onClick = { onlyFavorites = !onlyFavorites },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.Favorite,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text("Favoritas", maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = VexoraLiveRed,
                                            selectedLabelColor = TextPrimary,
                                            selectedLeadingIconColor = TextPrimary,
                                            containerColor = ObsidianSurfaceElevated,
                                            labelColor = TextSecondary,
                                            iconColor = VexoraLiveRed
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = onlyFavorites,
                                            borderColor = DividerSubtle,
                                            selectedBorderColor = VexoraLiveRed
                                        ),
                                        modifier = Modifier.testTag("movies_favorites_toggle")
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

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(MovieHubFilter.entries, key = { it.name }) { filter ->
                                val selected = activeFilter == filter
                                FilterChip(
                                    selected = selected,
                                    onClick = { activeFilter = filter },
                                    label = { Text(filter.labelEs) },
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
                                    modifier = Modifier.testTag("movies_filter_${filter.name.lowercase()}")
                                )
                            }
                            items(CatalogYearFilter.entries.filter { it != CatalogYearFilter.ALL }, key = { "yr_${it.name}" }) { yr ->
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
                                    modifier = Modifier.testTag("movies_year_${yr.name.lowercase()}")
                                )
                            }
                        }
                        }
                    }

                    if (spotlightMovie != null) {
                        item(key = "movies_grid_spotlight", span = { GridItemSpan(maxLineSpan) }) {
                            MoviesWidescreenSpotlightCard(
                                movie = spotlightMovie,
                                isWideLayout = isWideSpotlight,
                                onOpenMovie = { onOpenMovie(spotlightMovie) },
                                onPlayNow = { onPlayMovieFirst(spotlightMovie) },
                                onOpenFavoritesTab = onOpenFavoritesTab
                            )
                        }
                    }

                    if (recommendedRail.isNotEmpty() && activeFilter == MovieHubFilter.ALL && !onlyFavorites) {
                        item(key = "movies_grid_recommended", span = { GridItemSpan(maxLineSpan) }) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Últimos Estrenos y Recomendaciones",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(recommendedRail, key = { "mrec_${it.id}" }) { movie ->
                                        SeriesPosterCard(
                                            series = movie,
                                            onClick = { onOpenMovie(movie) },
                                            modifier = Modifier.width(148.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (filteredMovies.isEmpty()) {
                        item(key = "movies_grid_empty", span = { GridItemSpan(maxLineSpan) }) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ObsidianSurfaceElevated,
                                border = BorderStroke(1.dp, DividerSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (onlyFavorites) "Sin películas favoritas aún" else "No hay películas en este filtro",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Cambia el género o carga más películas gratuitas del archivo.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredMovies, key = { "movgrid_${it.id}" }, contentType = { "movie_poster" }) { movie ->
                            SeriesPosterCard(
                                series = movie,
                                onClick = { onOpenMovie(movie) }
                            )
                        }
                    }

                    item(key = "movies_grid_load_more", span = { GridItemSpan(maxLineSpan) }) {
                        Button(
                            onClick = onLoadMoreMovies,
                            enabled = !uiState.isLoadingArchiveSeries,
                            colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .height(48.dp)
                                .testTag("movies_load_more_button")
                        ) {
                            if (uiState.isLoadingArchiveSeries) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = ObsidianBg
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Cargando películas…", color = ObsidianBg)
                            } else {
                                Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = ObsidianBg)
                                Spacer(Modifier.width(8.dp))
                                Text("Cargar más películas gratis", color = ObsidianBg)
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
                        onClick = { scope.launch { gridState.animateScrollToItem(0) } },
                        containerColor = VexoraCyan,
                        contentColor = ObsidianBg,
                        modifier = Modifier.testTag("movies_scroll_top_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowUp,
                            contentDescription = "Volver arriba en Películas"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoviesWidescreenSpotlightCard(
    movie: TvSeries,
    isWideLayout: Boolean,
    onOpenMovie: () -> Unit,
    onPlayNow: () -> Unit,
    onOpenFavoritesTab: () -> Unit
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            1.25.dp,
            Brush.horizontalGradient(listOf(VexoraViolet, VexoraCyan))
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenMovie)
            .testTag("movies_spotlight_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = movie.bannerResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            if (!movie.bannerUrl.isNullOrBlank()) {
                val bgReq = remember(movie.bannerUrl, context) {
                    ImageRequest.Builder(context)
                        .data(movie.bannerUrl)
                        .size(720, 360)
                        .precision(Precision.INEXACT)
                        .bitmapConfig(Bitmap.Config.RGB_565)
                        .build()
                }
                AsyncImage(
                    model = bgReq,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to ObsidianBg.copy(alpha = 0.96f),
                                0.55f to ObsidianBg.copy(alpha = 0.86f),
                                1.0f to ObsidianBg.copy(alpha = 0.62f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Movie,
                            contentDescription = null,
                            tint = VexoraCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "RECOMENDADA • ${movie.genre.labelEs.uppercase()} • ${movie.year} • ${movie.ratingLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = VexoraAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = movie.synopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPlayNow,
                            colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("movies_spotlight_play")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = ObsidianBg)
                            Spacer(Modifier.width(6.dp))
                            Text("Ver Ahora", color = ObsidianBg)
                        }
                        Button(
                            onClick = onOpenFavoritesTab,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VexoraViolet.copy(alpha = 0.42f)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = VexoraAmber)
                            Spacer(Modifier.width(6.dp))
                            Text("Mis Favoritos", color = TextPrimary)
                        }
                    }
                }

                if (isWideLayout) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        border = BorderStroke(
                            1.5.dp,
                            Brush.verticalGradient(listOf(VexoraCyan, VexoraViolet))
                        ),
                        modifier = Modifier
                            .width(106.dp)
                            .aspectRatio(3f / 4f)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = movie.posterResId),
                                contentDescription = movie.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (!movie.posterUrl.isNullOrBlank()) {
                                val posterReq = remember(movie.posterUrl, context) {
                                    ImageRequest.Builder(context)
                                        .data(movie.posterUrl)
                                        .size(280, 380)
                                        .precision(Precision.INEXACT)
                                        .bitmapConfig(Bitmap.Config.RGB_565)
                                        .build()
                                }
                                AsyncImage(
                                    model = posterReq,
                                    contentDescription = movie.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
