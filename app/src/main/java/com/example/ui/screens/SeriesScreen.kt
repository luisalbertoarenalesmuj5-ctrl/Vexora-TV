package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewAgenda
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.SeriesGenre
import com.example.model.TvSeries
import com.example.ui.VexoraUiState
import com.example.ui.components.SeriesPosterCard
import com.example.ui.components.VexoraTopBar
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraViolet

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
    modifier: Modifier = Modifier
) {
    var groupByGenreMode by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("series_screen")
    ) {
        VexoraTopBar(
            onSearchClick = onSearchClick,
            onAccountClick = onAccountClick,
            userEmail = userEmail,
            userPhotoUrl = userPhotoUrl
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
                    text = "Series Gratis (${uiState.filteredSeries.size})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                val totalEps = uiState.filteredSeries.sumOf { it.episodes.size }
                Text(
                    text = "$totalEps episodios listos + archivo infinito Archive.org",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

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
                label = { Text(if (groupByGenreMode) "Cuadrícula" else "Por Género") },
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

        if (!groupByGenreMode) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SeriesGenre.entries) { genre ->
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
            }
        }

        if (groupByGenreMode) {
            val grouped = SeriesGenre.entries
                .filter { it != SeriesGenre.ALL }
                .mapNotNull { genre ->
                    val matching = uiState.series.filter { it.genre == genre }
                    if (matching.isNotEmpty()) genre to matching else null
                }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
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
                            items(list, key = { "grp_${genre.name}_${it.id}" }) { series ->
                                SeriesPosterCard(
                                    series = series,
                                    onClick = { onOpenSeries(series) },
                                    modifier = Modifier.width(156.dp)
                                )
                            }
                        }
                    }
                }
                item {
                    LoadMoreArchiveSeriesCard(
                        totalSeriesCount = uiState.series.size,
                        isLoading = uiState.isLoadingArchiveSeries,
                        onLoadMore = onLoadMoreSeries,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        } else {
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
                    items(uiState.filteredSeries, key = { it.id }) { series ->
                        SeriesPosterCard(
                            series = series,
                            onClick = { onOpenSeries(series) }
                        )
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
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
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Catálogo infinito de Archive.org ($totalSeriesCount series cargadas)",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = "Descubre más series clásicas, animación retro, misterio y documentales 100% gratis.",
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
                    Text("Cargando más series…", color = ObsidianBg)
                } else {
                    Icon(
                        imageVector = Icons.Filled.CloudDownload,
                        contentDescription = null,
                        tint = ObsidianBg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cargar más series gratis (Archive.org)", color = ObsidianBg)
                }
            }
        }
    }
}
