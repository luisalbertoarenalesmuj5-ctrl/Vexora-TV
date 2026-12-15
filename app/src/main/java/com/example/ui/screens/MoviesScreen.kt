package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    var onlyFavorites by remember { mutableStateOf(false) }

    val filteredMovies = remember(
        uiState.moviesCatalog,
        activeFilter,
        onlyFavorites,
        uiState.favoriteIds
    ) {
        uiState.moviesCatalog.asSequence()
            .filter { movie ->
                activeFilter.genre == null || movie.genre == activeFilter.genre
            }
            .filter { movie ->
                !onlyFavorites || movie.id in uiState.favoriteIds
            }
            .distinctBy { it.id }
            .toList()
    }

    val spotlightMovie = remember(filteredMovies, uiState.moviesCatalog) {
        filteredMovies.firstOrNull() ?: uiState.moviesCatalog.firstOrNull()
    }

    val recommendedRail = remember(uiState.moviesCatalog) {
        uiState.moviesCatalog.sortedByDescending { it.year }.take(10)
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Catálogo de Películas (${filteredMovies.size})",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Cine HD • Sinopsis • Géneros • Año y clasificación",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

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
                    label = { Text("Favoritas") },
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

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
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
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 900.dp -> 4
                    maxWidth >= 600.dp -> 3
                    else -> 2
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (spotlightMovie != null) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ObsidianSurfaceElevated,
                                border = BorderStroke(
                                    1.2.dp,
                                    Brush.horizontalGradient(listOf(VexoraViolet, VexoraCyan))
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenMovie(spotlightMovie) }
                                    .testTag("movies_spotlight_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    VexoraViolet.copy(alpha = 0.22f),
                                                    ObsidianSurfaceElevated,
                                                    VexoraCyan.copy(alpha = 0.14f)
                                                )
                                            )
                                        )
                                        .padding(16.dp),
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
                                            text = "RECOMENDADA • ${spotlightMovie.genre.labelEs.uppercase()} • ${spotlightMovie.year} • ${spotlightMovie.ratingLabel}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = VexoraAmber,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = spotlightMovie.title,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = spotlightMovie.synopsis,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { onPlayMovieFirst(spotlightMovie) },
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
                                                containerColor = VexoraViolet.copy(alpha = 0.35f)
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
                            }
                        }
                    }

                    if (recommendedRail.isNotEmpty() && activeFilter == MovieHubFilter.ALL && !onlyFavorites) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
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
                        item(span = { GridItemSpan(maxLineSpan) }) {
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

                    item(span = { GridItemSpan(maxLineSpan) }) {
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
            }
        }
    }
}
