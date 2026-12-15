package com.example.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries
import com.example.model.WatchProgress
import com.example.model.seasonNumbers
import com.example.ui.components.SeriesPosterCard
import com.example.ui.components.VexoraAmbientGlowBackdrop
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet

@Composable
fun SeriesDetailScreen(
    series: TvSeries,
    isFavorite: Boolean,
    watchHistory: List<WatchProgress>,
    isLoadingEpisodes: Boolean = false,
    similarSeries: List<TvSeries> = emptyList(),
    onSeriesOpened: (String) -> Unit = {},
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlayEpisode: (Episode) -> Unit,
    onOpenSeries: (TvSeries) -> Unit = {},
    modifier: Modifier = Modifier
) {
    LaunchedEffect(series.id) {
        onSeriesOpened(series.id)
    }

    val historyByEpisode = remember(watchHistory) { watchHistory.associateBy { it.itemId } }
    val lastWatchedEpisode = remember(watchHistory, series.id, series.episodes) {
        watchHistory.firstOrNull { it.seriesId == series.id }
            ?.let { progress -> series.episodes.find { it.id == progress.itemId } }
    }
    val primaryEpisode = lastWatchedEpisode ?: series.episodes.firstOrNull()
    val availableSeasons = remember(series.episodes) { series.seasonNumbers }
    var selectedSeason by remember(series.id) { mutableStateOf<Int?>(null) }
    val visibleEpisodes = remember(series.episodes, selectedSeason) {
        val unique = series.episodes.distinctBy { it.id }
        val season = selectedSeason
        if (season == null) unique else unique.filter { it.season.coerceAtLeast(1) == season }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("series_detail_screen")
    ) {
        VexoraAmbientGlowBackdrop(
            primaryGlow = VexoraCyan,
            secondaryGlow = VexoraViolet
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideCinema = maxWidth >= 600.dp
            val portraitHeroHeight = if (maxHeight < 560.dp) 240.dp else 330.dp

            if (isWideCinema) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Cinematic Showcase Pane
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = ObsidianSurfaceElevated.copy(alpha = 0.92f),
                        border = BorderStroke(
                            1.2.dp,
                            Brush.verticalGradient(listOf(VexoraCyan.copy(alpha = 0.65f), VexoraViolet.copy(alpha = 0.55f)))
                        ),
                        modifier = Modifier
                            .weight(0.44f)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SeriesHeroHeader(
                                series = series,
                                isFavorite = isFavorite,
                                heroHeight = 190.dp,
                                applyStatusBarsPadding = false,
                                onBackClick = onBackClick,
                                onToggleFavorite = onToggleFavorite
                            )
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SeriesMetadataAndActions(
                                    series = series,
                                    primaryEpisode = primaryEpisode,
                                    lastWatchedEpisode = lastWatchedEpisode,
                                    isFavorite = isFavorite,
                                    isLoadingEpisodes = isLoadingEpisodes,
                                    onToggleFavorite = onToggleFavorite,
                                    onPlayEpisode = onPlayEpisode
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }

                    // Right Episodes + Similar Series Pane
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.56f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            EpisodesHeaderAndSeasons(
                                series = series,
                                visibleEpisodesCount = visibleEpisodes.size,
                                availableSeasons = availableSeasons,
                                selectedSeason = selectedSeason,
                                isLoadingEpisodes = isLoadingEpisodes,
                                horizontalPadding = 0.dp,
                                onSelectSeason = { selectedSeason = it }
                            )
                        }
                        items(visibleEpisodes, key = { it.id }) { episode ->
                            EpisodeRowCard(
                                episode = episode,
                                progress = historyByEpisode[episode.id],
                                onClick = { onPlayEpisode(episode) }
                            )
                        }
                        if (similarSeries.isNotEmpty()) {
                            item {
                                SimilarSeriesRail(
                                    similarSeries = similarSeries,
                                    horizontalPadding = 0.dp,
                                    onOpenSeries = onOpenSeries
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        SeriesHeroHeader(
                            series = series,
                            isFavorite = isFavorite,
                            heroHeight = portraitHeroHeight,
                            applyStatusBarsPadding = true,
                            onBackClick = onBackClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SeriesMetadataAndActions(
                            series = series,
                            primaryEpisode = primaryEpisode,
                            lastWatchedEpisode = lastWatchedEpisode,
                            isFavorite = isFavorite,
                            isLoadingEpisodes = isLoadingEpisodes,
                            onToggleFavorite = onToggleFavorite,
                            onPlayEpisode = onPlayEpisode
                        )
                    }
                }
                item {
                    EpisodesHeaderAndSeasons(
                        series = series,
                        visibleEpisodesCount = visibleEpisodes.size,
                        availableSeasons = availableSeasons,
                        selectedSeason = selectedSeason,
                        isLoadingEpisodes = isLoadingEpisodes,
                        horizontalPadding = 16.dp,
                        onSelectSeason = { selectedSeason = it }
                    )
                }
                items(visibleEpisodes, key = { it.id }) { episode ->
                    EpisodeRowCard(
                        episode = episode,
                        progress = historyByEpisode[episode.id],
                        onClick = { onPlayEpisode(episode) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                if (similarSeries.isNotEmpty()) {
                    item {
                        SimilarSeriesRail(
                            similarSeries = similarSeries,
                            horizontalPadding = 16.dp,
                            onOpenSeries = onOpenSeries
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun SeriesHeroHeader(
    series: TvSeries,
    isFavorite: Boolean,
    heroHeight: androidx.compose.ui.unit.Dp,
    applyStatusBarsPadding: Boolean,
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight)
    ) {
        Image(
            painter = painterResource(id = series.bannerResId),
            contentDescription = series.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (!series.bannerUrl.isNullOrBlank()) {
            val context = LocalContext.current
            val bannerRequest = remember(series.bannerUrl, context) {
                ImageRequest.Builder(context)
                    .data(series.bannerUrl)
                    .size(720, 420)
                    .precision(Precision.INEXACT)
                    .bitmapConfig(Bitmap.Config.RGB_565)
                    .build()
            }
            AsyncImage(
                model = bannerRequest,
                contentDescription = series.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to ObsidianBg.copy(alpha = 0.72f),
                            0.32f to Color.Transparent,
                            0.68f to ObsidianBg.copy(alpha = 0.78f),
                            1.0f to ObsidianBg
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .let { if (applyStatusBarsPadding) it.statusBarsPadding() else it }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = ObsidianBg.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, DividerSubtle)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("series_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = TextPrimary
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = ObsidianBg.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, DividerSubtle)
            ) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("series_detail_fav_button")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar en Favoritos",
                        tint = if (isFavorite) VexoraLiveRed else TextPrimary
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = VexoraCyan.copy(alpha = 0.16f),
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(VexoraCyan.copy(alpha = 0.65f), VexoraViolet.copy(alpha = 0.45f))
                        )
                    )
                ) {
                    Text(
                        text = "PRO ULTRA • GRATIS",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "${series.genre.labelEs} • ${series.year} • ${series.episodes.size} ep.",
                    style = MaterialTheme.typography.labelMedium,
                    color = VexoraAmber,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = series.title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SeriesMetadataAndActions(
    series: TvSeries,
    primaryEpisode: Episode?,
    lastWatchedEpisode: Episode?,
    isFavorite: Boolean,
    isLoadingEpisodes: Boolean,
    onToggleFavorite: () -> Unit,
    onPlayEpisode: (Episode) -> Unit
) {
    Text(
        text = "Producción: ${series.creator} • ${series.ratingLabel}",
        style = MaterialTheme.typography.labelLarge,
        color = VexoraCyan
    )
    Text(
        text = series.synopsis,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (primaryEpisode != null) {
            val isResolvingStream = !series.episodesLoaded && isLoadingEpisodes
            val isSingleMovie = series.episodes.size == 1 &&
                (series.genre == SeriesGenre.MOVIES || series.genre == SeriesGenre.HORROR)
            val playLabel = when {
                isResolvingStream -> "Cargando video…"
                lastWatchedEpisode != null -> "Continuar T${primaryEpisode.season} E${primaryEpisode.episodeNumber}"
                isSingleMovie -> "Ver Película"
                else -> "Reproducir Ep. 1"
            }
            Button(
                onClick = { onPlayEpisode(primaryEpisode) },
                colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("series_play_first_button")
            ) {
                if (isResolvingStream) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = ObsidianBg
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = ObsidianBg
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(playLabel, color = ObsidianBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        OutlinedButton(
            onClick = onToggleFavorite,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (isFavorite) VexoraCyan else DividerSubtle),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("series_toggle_list_button")
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Check else Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = if (isFavorite) VexoraCyan else TextPrimary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isFavorite) "En Favoritos" else "Favoritos",
                color = if (isFavorite) VexoraCyan else TextPrimary
            )
        }
    }
}

@Composable
private fun EpisodesHeaderAndSeasons(
    series: TvSeries,
    visibleEpisodesCount: Int,
    availableSeasons: List<Int>,
    selectedSeason: Int?,
    isLoadingEpisodes: Boolean,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onSelectSeason: (Int?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Episodios ($visibleEpisodesCount)",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            if (isLoadingEpisodes) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = VexoraCyan
                    )
                    Text(
                        text = "Cargando Archive.org…",
                        style = MaterialTheme.typography.labelMedium,
                        color = VexoraCyan
                    )
                }
            }
        }

        if (availableSeasons.size > 1 || series.episodes.size > 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("series_season_tabs")
            ) {
                item {
                    val allSelected = selectedSeason == null
                    FilterChip(
                        selected = allSelected,
                        onClick = { onSelectSeason(null) },
                        label = { Text("Todas (${series.episodes.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VexoraCyan,
                            selectedLabelColor = ObsidianBg,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = allSelected,
                            borderColor = DividerSubtle,
                            selectedBorderColor = VexoraCyan
                        ),
                        modifier = Modifier.testTag("season_chip_all")
                    )
                }
                items(availableSeasons, key = { "season_$it" }) { seasonNum ->
                    val isSelected = selectedSeason == seasonNum
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectSeason(seasonNum) },
                        label = { Text("Temporada $seasonNum") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VexoraViolet,
                            selectedLabelColor = TextPrimary,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = DividerSubtle,
                            selectedBorderColor = VexoraViolet
                        ),
                        modifier = Modifier.testTag("season_chip_$seasonNum")
                    )
                }
            }
        }
    }
}

@Composable
private fun SimilarSeriesRail(
    similarSeries: List<TvSeries>,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onOpenSeries: (TvSeries) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Text(
            text = "Títulos similares gratis",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = horizontalPadding)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(similarSeries.distinctBy { it.id }, key = { "sim_${it.id}" }) { other ->
                SeriesPosterCard(
                    series = other,
                    onClick = { onOpenSeries(other) },
                    modifier = Modifier.width(148.dp)
                )
            }
        }
    }
}

@Composable
private fun EpisodeRowCard(
    episode: Episode,
    progress: WatchProgress?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressRatio = if (progress != null && progress.durationMs > 0L) {
        (progress.positionMs.toFloat() / progress.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("episode_card_${episode.id}"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            1.dp,
            if (progressRatio > 0f) VexoraCyan.copy(alpha = 0.48f) else DividerSubtle
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = VexoraViolet.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.6f)),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Reproducir ${episode.title}",
                            tint = VexoraCyan
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "T${episode.season} • Episodio ${episode.episodeNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            color = VexoraCyan
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (progressRatio >= 0.85f) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Episodio visto",
                                    tint = VexoraCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Visto",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraCyan
                                )
                            }
                            Text(
                                text = episode.durationLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = episode.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = episode.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (progressRatio > 0f) {
                LinearProgressIndicator(
                    progress = { progressRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = VexoraCyan,
                    trackColor = ObsidianSurfaceElevated
                )
            }
        }
    }
}
