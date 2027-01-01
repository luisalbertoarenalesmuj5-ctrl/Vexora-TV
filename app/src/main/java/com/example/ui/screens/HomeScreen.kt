package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Bitmap
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R
import com.example.data.remote.AppUpdateCheckResult
import com.example.data.remote.AppUpdateDownloadState
import com.example.data.remote.AppUpdateUiState
import com.example.model.ChannelCategory
import com.example.model.FootballLeagueFilter
import com.example.model.SeriesGenre
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.WatchProgress
import com.example.ui.VexoraUiState
import com.example.ui.components.ChannelLogoBadge
import com.example.ui.components.ChristmasHolidayShowcaseCard
import com.example.ui.components.CompactLiveChannelTile
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.SeriesPosterCard
import com.example.ui.components.TopTrendingSeriesCard
import com.example.ui.components.VexoraAmbientGlowBackdrop
import com.example.ui.components.VexoraTopBar
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.LocalChristmasMode
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.delay

private data class HomeSeriesBuckets(
    val horrorCinema: List<TvSeries>,
    val actionCinema: List<TvSeries>,
    val goodMovies: List<TvSeries>,
    val thrillerAndMystery: List<TvSeries>,
    val sciFiOnly: List<TvSeries>,
    val animationComedyDoc: List<TvSeries>,
    val newlyExpandedCollection: List<TvSeries>,
    val archiveDiscoveries: List<TvSeries>,
    val marathonSeries: List<TvSeries>,
    val top10Series: List<TvSeries>
)

@Composable
fun HomeScreen(
    uiState: VexoraUiState,
    userEmail: String?,
    userPhotoUrl: String?,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onOpenSeries: (TvSeries) -> Unit,
    onPlayFeaturedFirstEpisode: (TvSeries) -> Unit,
    onToggleFeaturedFavorite: (TvSeries) -> Unit,
    onContinueWatchingClick: (WatchProgress) -> Unit,
    onSeeAllChannels: () -> Unit,
    onSeeAllSeries: (SeriesGenre?) -> Unit,
    onOpenFootballLeague: (FootballLeagueFilter) -> Unit = {},
    onOpenSportsChannels: () -> Unit = {},
    onOpenChannelCategory: (ChannelCategory) -> Unit = {},
    onLoadMoreSeries: () -> Unit,
    onCountryClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onOpenUpdates: () -> Unit = {},
    onDownloadUpdate: () -> Unit = {},
    onOpenMoviesHub: () -> Unit = {},
    onOpenSportsHub: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenAdminPanel: () -> Unit = {},
    onOpenFavorites: () -> Unit = {},
    studioConfig: com.example.studio.CloudStudioConfig? = null,
    onCheckForUpdates: () -> Unit = {},
    onOpenAdminUpdatePrompt: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isChristmas = LocalChristmasMode.current
    val highlights = uiState.featuredHighlights
    val pagerState = rememberPagerState(pageCount = { highlights.size.coerceAtLeast(1) })

    LaunchedEffect(pagerState, highlights.size) {
        if (highlights.size > 1) {
            while (true) {
                delay(6_000L)
                if (!pagerState.isScrollInProgress) {
                    val next = (pagerState.currentPage + 1) % highlights.size
                    pagerState.animateScrollToPage(next)
                }
            }
        }
    }

    val activeSeries = uiState.countrySeries
    val activeChannels = uiState.countryChannels

    val seriesRails = remember(activeSeries) {
        val horror = ArrayList<TvSeries>()
        val action = ArrayList<TvSeries>()
        val movies = ArrayList<TvSeries>()
        val thriller = ArrayList<TvSeries>()
        val scifi = ArrayList<TvSeries>()
        val animDoc = ArrayList<TvSeries>()
        val expanded = ArrayList<TvSeries>()
        val archive = ArrayList<TvSeries>()
        val marathon = ArrayList<TvSeries>()
        val top10 = ArrayList<TvSeries>(10)
        val seenTopIds = HashSet<String>(16)

        for (item in activeSeries) {
            if (top10.size < 10 && seenTopIds.add(item.id)) {
                top10.add(item)
            }
            when (item.genre) {
                SeriesGenre.HORROR -> horror.add(item)
                SeriesGenre.ACTION -> if (item.year >= 1973) action.add(item)
                SeriesGenre.MOVIES -> movies.add(item)
                SeriesGenre.THRILLER, SeriesGenre.MYSTERY -> thriller.add(item)
                SeriesGenre.SCI_FI -> scifi.add(item)
                SeriesGenre.ANIMATION, SeriesGenre.COMEDY,
                SeriesGenre.DOCUMENTARY, SeriesGenre.NATURE -> animDoc.add(item)
                else -> Unit
            }
            if (item.id.startsWith("mov_ultra_") || item.id.startsWith("ser_ultra_") ||
                item.id.startsWith("mov_ultra2_") || item.id.startsWith("ser_ultra2_") ||
                item.id.startsWith("mov_mega_") || item.id.startsWith("ser_mega_") ||
                item.id.startsWith("mov_exp_") || item.id.startsWith("ser_exp_")
            ) {
                expanded.add(item)
            }
            if (item.id.startsWith("ia_")) archive.add(item)
            if (item.episodes.size >= 5) marathon.add(item)
        }
        // Order expanded newest-added Ultra & Mega items first
        expanded.sortByDescending {
            it.id.startsWith("mov_mega_") || it.id.startsWith("ser_mega_") ||
                it.id.startsWith("mov_ultra2_") || it.id.startsWith("ser_ultra2_") ||
                it.id.startsWith("mov_ultra_") || it.id.startsWith("ser_ultra_")
        }
        action.sortByDescending {
            it.id.startsWith("mov_mega_") || it.id.startsWith("mov_ultra2_") || it.id.startsWith("mov_ultra_")
        }
        horror.sortByDescending {
            it.id.startsWith("mov_mega_") || it.id.startsWith("mov_ultra2_") || it.id.startsWith("mov_ultra_") ||
                it.id.startsWith("ser_ultra_")
        }

        HomeSeriesBuckets(
            horrorCinema = horror,
            actionCinema = action,
            goodMovies = movies,
            thrillerAndMystery = thriller,
            sciFiOnly = scifi,
            animationComedyDoc = animDoc,
            newlyExpandedCollection = expanded,
            archiveDiscoveries = archive,
            marathonSeries = marathon,
            top10Series = top10
        )
    }
    val horrorCinema = seriesRails.horrorCinema
    val actionCinema = seriesRails.actionCinema
    val goodMovies = seriesRails.goodMovies
    val thrillerAndMystery = seriesRails.thrillerAndMystery
    val sciFiOnly = seriesRails.sciFiOnly
    val animationComedyDoc = seriesRails.animationComedyDoc
    val newlyExpandedCollection = seriesRails.newlyExpandedCollection
    val archiveDiscoveries = seriesRails.archiveDiscoveries
    val marathonSeries = seriesRails.marathonSeries
    val top10Series = seriesRails.top10Series

    val watchHistoryUnique = remember(uiState.watchHistory) {
        uiState.watchHistory.asSequence().distinctBy { it.itemId }.take(8).toList()
    }
    val guatemalaRailChannels = remember(uiState.guatemalaChannels) {
        uiState.guatemalaChannels.asSequence().distinctBy { it.id }.take(20).toList()
    }
    val usaRailChannels = remember(uiState.usaChannels) {
        uiState.usaChannels.asSequence().distinctBy { it.id }.take(12).toList()
    }
    val espnRailChannels = remember(uiState.espnProChannels) {
        uiState.espnProChannels.asSequence().distinctBy { it.id }.take(12).toList()
    }
    val laLigaAndChampionsRail = remember(uiState.spanishLeagueChannels, uiState.championsLeagueChannels) {
        (uiState.spanishLeagueChannels.asSequence() + uiState.championsLeagueChannels.asSequence())
            .distinctBy { it.id }
            .take(14)
            .toList()
    }
    val footballRailChannels = remember(uiState.footballLeaguesChannels) {
        uiState.footballLeaguesChannels.asSequence().distinctBy { it.id }.take(14).toList()
    }
    val horrorAndSeriesRail = remember(uiState.horrorAndSeriesLiveChannels) {
        uiState.horrorAndSeriesLiveChannels.asSequence().distinctBy { it.id }.take(14).toList()
    }
    val generalRailChannels = remember(activeChannels, uiState.selectedCountry, uiState.guatemalaChannels, uiState.usaChannels) {
        if (uiState.selectedCountry.code == "all") {
            val separatedIds = HashSet<String>(
                uiState.guatemalaChannels.size + uiState.usaChannels.size + 16
            )
            for (ch in uiState.guatemalaChannels) separatedIds.add(ch.id)
            for (ch in uiState.usaChannels) separatedIds.add(ch.id)
            val filtered = activeChannels.asSequence()
                .filterNot { it.id in separatedIds }
                .distinctBy { it.id }
                .take(14)
                .toList()
            filtered.ifEmpty { activeChannels.asSequence().distinctBy { it.id }.take(14).toList() }
        } else {
            activeChannels.asSequence().distinctBy { it.id }.take(14).toList()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("home_screen")
    ) {
        val isCompactLandscape = maxHeight < 480.dp
        val heroHeight = when {
            maxHeight < 460.dp -> 192.dp
            maxHeight < 650.dp -> 212.dp
            else -> 256.dp
        }

        VexoraAmbientGlowBackdrop(
            primaryGlow = VexoraCyan,
            secondaryGlow = VexoraViolet
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_feed_list"),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactLandscape) 12.dp else 16.dp)
        ) {
            // Top Search & Telemetry Bar cleanly positioned above the Hero Banner
            item {
                VexoraTopBar(
                    onSearchClick = onSearchClick,
                    onAccountClick = onAccountClick,
                    userEmail = userEmail,
                    userPhotoUrl = userPhotoUrl,
                    selectedCountry = uiState.selectedCountry,
                    onCountryClick = onCountryClick,
                    onSettingsClick = onSettingsClick
                )
            }

            // Rounded Cinematic Hero Banner ("VEXORA TV — Tu Plataforma de Streaming Premium")
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    tonalElevation = 4.dp,
                    color = ObsidianSurface,
                    border = BorderStroke(
                        width = 1.1.dp,
                        brush = Brush.linearGradient(
                            if (isChristmas) {
                                listOf(VexoraAmber.copy(alpha = 0.9f), Color.White.copy(alpha = 0.16f), VexoraLiveRed.copy(alpha = 0.72f))
                            } else {
                                listOf(VexoraCyan.copy(alpha = 0.85f), Color.White.copy(alpha = 0.18f), VexoraViolet.copy(alpha = 0.72f))
                            }
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .height(heroHeight)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (highlights.isNotEmpty()) {
                            HorizontalPager(
                                state = pagerState,
                                key = { idx -> highlights.getOrNull(idx)?.id ?: "hero_$idx" },
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                val featured = highlights.getOrNull(page) ?: highlights.firstOrNull() ?: return@HorizontalPager
                                val isFeaturedFav = uiState.favoriteIds.contains(featured.id)

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable { onOpenSeries(featured) }
                                ) {
                                    val context = LocalContext.current
                                    Image(
                                        painter = painterResource(
                                            id = if (page == 0) R.drawable.bg_vexora_startup_hero else featured.bannerResId
                                        ),
                                        contentDescription = featured.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (page > 0 && !featured.bannerUrl.isNullOrBlank()) {
                                        val bannerRequest = remember(featured.bannerUrl, context) {
                                            ImageRequest.Builder(context)
                                                .data(featured.bannerUrl)
                                                .size(720, 420)
                                                .precision(Precision.INEXACT)
                                                .bitmapConfig(Bitmap.Config.RGB_565)
                                                .build()
                                        }
                                        AsyncImage(
                                            model = bannerRequest,
                                            contentDescription = featured.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        ObsidianBg.copy(alpha = 0.25f),
                                                        VexoraViolet.copy(alpha = 0.22f),
                                                        ObsidianBg.copy(alpha = 0.88f)
                                                    )
                                                )
                                            )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(
                                                        ObsidianBg.copy(alpha = 0.62f),
                                                        Color.Transparent,
                                                        ObsidianBg.copy(alpha = 0.45f)
                                                    )
                                                )
                                            )
                                    )

                                    if (page == 0) {
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .fillMaxWidth()
                                                .padding(
                                                    start = 18.dp,
                                                    end = 18.dp,
                                                    top = if (isCompactLandscape) 6.dp else 14.dp,
                                                    bottom = if (isCompactLandscape) 24.dp else 22.dp
                                                ),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(if (isCompactLandscape) 4.dp else 7.dp)
                                        ) {
                                            if (!isCompactLandscape) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = ObsidianBg.copy(alpha = 0.72f),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        Brush.horizontalGradient(listOf(VexoraCyan, VexoraViolet))
                                                    )
                                                ) {
                                                    Text(
                                                        text = if (isChristmas) {
                                                            "ESPECIAL NAVIDAD • ${featured.title}"
                                                        } else {
                                                            "ESTRENO DESTACADO • ${featured.title}"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = VexoraCyan,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }

                                            val liveTitle = studioConfig?.heroTitle?.trim().takeUnless { it.isNullOrBlank() }
                                            if (liveTitle != null && !liveTitle.equals("VEXORA TV", ignoreCase = true)) {
                                                Text(
                                                    text = liveTitle,
                                                    fontSize = if (isCompactLandscape) 26.sp else 34.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White,
                                                    letterSpacing = 1.2.sp,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            } else {
                                                Text(
                                                    text = buildAnnotatedString {
                                                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Black)) {
                                                            append("VEXORA ")
                                                        }
                                                        withStyle(SpanStyle(color = VexoraViolet, fontWeight = FontWeight.Black)) {
                                                            append("TV")
                                                        }
                                                    },
                                                    fontSize = if (isCompactLandscape) 26.sp else 34.sp,
                                                    letterSpacing = 1.4.sp,
                                                    textAlign = TextAlign.Center
                                                )
                                            }

                                            Text(
                                                text = studioConfig?.heroBadgeText?.takeIf { it.isNotBlank() }
                                                    ?: "TU PLATAFORMA DE STREAMING PREMIUM",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 0.6.sp
                                                ),
                                                color = Color.White,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Text(
                                                text = studioConfig?.heroSubtitle?.takeIf { it.isNotBlank() }
                                                    ?: "Películas • Series • Deportes • TV en Vivo y Mucho Más...",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(top = 2.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = Color.Transparent,
                                                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.7f)),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(
                                                            Brush.horizontalGradient(listOf(VexoraViolet, VexoraElectricBlue))
                                                        )
                                                        .clickable { onPlayFeaturedFirstEpisode(featured) }
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("hero_play_button")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.PlayArrow,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text(
                                                            text = studioConfig?.heroCtaLabel?.takeIf { it.isNotBlank() } ?: "Ver Ahora",
                                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                            color = Color.White
                                                        )
                                                    }
                                                }

                                                OutlinedButton(
                                                    onClick = { onToggleFeaturedFavorite(featured) },
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        containerColor = ObsidianBg.copy(alpha = 0.56f),
                                                        contentColor = if (isFeaturedFav) VexoraCyan else TextPrimary
                                                    ),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isFeaturedFav) VexoraCyan else Color.White.copy(alpha = 0.28f)
                                                    ),
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("hero_favorite_button")
                                                ) {
                                                    Icon(
                                                        imageVector = if (isFeaturedFav) Icons.Filled.Check else Icons.Filled.Add,
                                                        contentDescription = null,
                                                        tint = if (isFeaturedFav) VexoraCyan else TextPrimary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = if (isFeaturedFav) "En Lista" else "Favoritos",
                                                        color = if (isFeaturedFav) VexoraCyan else TextPrimary
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .fillMaxWidth()
                                                .padding(
                                                    start = 16.dp,
                                                    end = 16.dp,
                                                    bottom = if (isCompactLandscape) 26.dp else 34.dp
                                                ),
                                            verticalArrangement = Arrangement.spacedBy(if (isCompactLandscape) 4.dp else 8.dp)
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = ObsidianBg.copy(alpha = 0.78f),
                                                    border = BorderStroke(
                                                        1.1.dp,
                                                        Brush.horizontalGradient(listOf(VexoraCyan, VexoraViolet, VexoraAmber))
                                                    )
                                                ) {
                                                    Text(
                                                        text = "ULTRA PRO • 4K STREAM",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                        color = Color(0xFFE6F9FF),
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "${featured.genre.labelEs} • ${featured.year}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = VexoraAmber
                                                )
                                            }

                                            Text(
                                                text = featured.title,
                                                style = (if (isCompactLandscape) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium)
                                                    .copy(fontWeight = FontWeight.ExtraBold),
                                                color = TextPrimary,
                                                maxLines = if (isCompactLandscape) 1 else 2,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Text(
                                                text = featured.synopsis,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = if (isCompactLandscape) 1 else 2,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Button(
                                                    onClick = { onPlayFeaturedFirstEpisode(featured) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = VexoraViolet),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("hero_play_button")
                                                ) {
                                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Ver Ahora", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                                }

                                                OutlinedButton(
                                                    onClick = { onToggleFeaturedFavorite(featured) },
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        containerColor = ObsidianBg.copy(alpha = 0.56f),
                                                        contentColor = if (isFeaturedFav) VexoraCyan else TextPrimary
                                                    ),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isFeaturedFav) VexoraCyan else Color.White.copy(alpha = 0.28f)
                                                    ),
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("hero_favorite_button")
                                                ) {
                                                    Icon(
                                                        imageVector = if (isFeaturedFav) Icons.Filled.Check else Icons.Filled.Add,
                                                        contentDescription = null,
                                                        tint = if (isFeaturedFav) VexoraCyan else TextPrimary
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isFeaturedFav) "En Favoritos" else "Favoritos",
                                                        color = if (isFeaturedFav) VexoraCyan else TextPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Carousel Page Dots Capsule
                        Surface(
                            shape = CircleShape,
                            color = ObsidianBg.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(highlights.size) { index ->
                                    val active = pagerState.currentPage == index
                                    val dotWidth = animateDpAsState(
                                        targetValue = if (active) 22.dp else 6.dp,
                                        animationSpec = tween(220),
                                        label = "hero_dot_width_$index"
                                    ).value
                                    Box(
                                        modifier = Modifier
                                            .height(6.dp)
                                            .width(dotWidth)
                                            .clip(CircleShape)
                                            .background(
                                                if (active) {
                                                    Brush.horizontalGradient(listOf(VexoraCyan, VexoraViolet))
                                                } else {
                                                    Brush.horizontalGradient(
                                                        listOf(TextSecondary.copy(alpha = 0.36f), TextSecondary.copy(alpha = 0.36f))
                                                    )
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }

        // Maintenance Notice configured live in VEXORA TV STUDIO
        if (studioConfig?.maintenanceNoticeEnabled == true && studioConfig.maintenanceNoticeText.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VexoraAmber.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_maintenance_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = VexoraAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = studioConfig.maintenanceNoticeText,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Official ACTUALIZAR VEXORA TV bar (Location 1 of 2: Home Screen)
        // Compact single-row pill bar when idle/up-to-date; expands cleanly when an update is available/downloading.
        val updateState = uiState.appUpdateState
        item {
            HomeOfficialUpdateButtonCard(
                updateState = updateState,
                downloadState = uiState.appUpdateDownloadState,
                isAdmin = uiState.isAdmin,
                onOpenAdminUpdatePrompt = onOpenAdminUpdatePrompt,
                onCheckForUpdates = onCheckForUpdates,
                onOpenUpdates = onOpenUpdates,
                onDownloadClick = onDownloadUpdate,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 1. Películas Recomendadas (just like reference dashboard)
        if ((studioConfig?.showMoviesRail != false) && uiState.moviesCatalog.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Películas Recomendadas",
                    actionLabel = "Ver Todas",
                    onActionClick = onOpenMoviesHub,
                    seriesList = uiState.moviesCatalog,
                    keyPrefix = "mrec",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_recommended_movies_button"
                )
            }
        }

        // 2. Series Populares
        if ((studioConfig?.showSeriesRail != false) && uiState.seriesOnlyCatalog.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Series Populares",
                    actionLabel = "Ver Todas",
                    onActionClick = { onSeeAllSeries(SeriesGenre.ALL) },
                    seriesList = uiState.seriesOnlyCatalog,
                    keyPrefix = "spop",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_popular_series_button"
                )
            }
        }

        // 3. Signature 3-Card Bento Showcase: Deportes Destacados | TV en Vivo (EN VIVO) | Últimos Estrenos
        val showBentoShowcase = (studioConfig?.showSportsRail != false) || (studioConfig?.showLiveTvRail != false)
        if (showBentoShowcase) {
            item {
                VexoraBottomBentoShowcase(
                    channels = activeChannels,
                    recentReleases = uiState.recentCatalog,
                    onOpenSportsHub = onOpenSportsHub,
                    onOpenFootballLeague = onOpenFootballLeague,
                    onOpenLiveTv = onSeeAllChannels,
                    onPlayChannel = onPlayChannel,
                    onOpenMoviesHub = onOpenMoviesHub,
                    onOpenSeries = onOpenSeries
                )
            }
        }

        // Pinned Announcement / News Strip (Admin & System)
        val pinnedAnnouncement = uiState.announcements.firstOrNull { it.pinned } ?: uiState.announcements.firstOrNull()
        if (pinnedAnnouncement != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_announcement_banner"),
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(listOf(VexoraViolet.copy(alpha = 0.65f), VexoraCyan.copy(alpha = 0.55f)))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(VexoraViolet.copy(alpha = 0.16f), ObsidianSurfaceElevated)
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Campaign,
                            contentDescription = null,
                            tint = VexoraAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${pinnedAnnouncement.category} • ${pinnedAnnouncement.title}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = pinnedAnnouncement.body,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 4-Tile Quick Access Hub: Películas, Series, Deportes, TV en Vivo
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickHubTile(
                    label = "Películas",
                    sublabel = "${uiState.moviesCatalog.size} HD",
                    icon = Icons.Filled.Movie,
                    accent = VexoraCyan,
                    onClick = onOpenMoviesHub,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_hub_movies")
                )
                QuickHubTile(
                    label = "Series",
                    sublabel = "${uiState.seriesOnlyCatalog.size} títulos",
                    icon = Icons.Filled.Tv,
                    accent = VexoraViolet,
                    onClick = { onSeeAllSeries(SeriesGenre.ALL) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_hub_series")
                )
                QuickHubTile(
                    label = "Deportes",
                    sublabel = "${uiState.sportsEvents.size} eventos",
                    icon = Icons.Filled.SportsSoccer,
                    accent = VexoraLiveRed,
                    onClick = onOpenSportsHub,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_hub_sports")
                )
                QuickHubTile(
                    label = "TV Vivo",
                    sublabel = "${activeChannels.size} canales",
                    icon = Icons.Filled.LiveTv,
                    accent = VexoraAmber,
                    onClick = onSeeAllChannels,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_hub_livetv")
                )
            }
        }

        // Quick Genre & Platform Shortcuts Pills
        item {
            val quickGenres = remember { SeriesGenre.entries.filter { it != SeriesGenre.ALL } }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenProfile,
                        leadingIcon = {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = VexoraCyan, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Mi Perfil") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = false,
                            borderColor = VexoraCyan.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.testTag("home_quick_profile_chip")
                    )
                }
                if (uiState.isAdmin) {
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onOpenAdminPanel,
                            leadingIcon = {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = VexoraAmber, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("VEXORA TV STUDIO") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = VexoraViolet.copy(alpha = 0.25f),
                                labelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = false,
                                borderColor = VexoraAmber.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.testTag("home_quick_admin_chip")
                        )
                    }
                }
                items(quickGenres, key = { it.name }) { genre ->
                    FilterChip(
                        selected = false,
                        onClick = { onSeeAllSeries(genre) },
                        label = { Text(genre.labelEs) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = false,
                            borderColor = DividerSubtle
                        ),
                        modifier = Modifier.testTag("home_quick_genre_${genre.name.lowercase()}")
                    )
                }
            }
        }

        // Festive Christmas Showcase Card when Modo Navideño is active
        if (isChristmas) {
            item {
                ChristmasHolidayShowcaseCard(
                    onExploreCatalogClick = { onSeeAllSeries(SeriesGenre.ANIMATION) },
                    onCustomizeSettingsClick = onSettingsClick,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Continue Watching rail (cloud-synced)
        if (uiState.watchHistory.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Continuar viendo",
                        actionLabel = null,
                        onActionClick = {}
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(watchHistoryUnique, key = { it.itemId }, contentType = { "continue_card" }) { item ->
                            ContinueWatchingCard(
                                progress = item,
                                onClick = { onContinueWatchingClick(item) }
                            )
                        }
                    }
                }
            }
        }

        // Favorites Quick Rail
        if (uiState.favorites.isNotEmpty()) {
            val favSeriesAndChannels = uiState.favorites.mapNotNull { fav ->
                activeSeries.find { it.id == fav.itemId }
            }.distinctBy { it.id }.take(10)
            if (favSeriesAndChannels.isNotEmpty()) {
                item {
                    SeriesRailSection(
                        title = "Tus Favoritos (${uiState.favorites.size})",
                        actionLabel = "Ver lista",
                        onActionClick = onOpenFavorites,
                        seriesList = favSeriesAndChannels,
                        keyPrefix = "fav",
                        onOpenSeries = onOpenSeries,
                        actionTestTag = "see_favorites_rail_button"
                    )
                }
            }
        }

        // Últimos Estrenos / Contenido Recientemente Agregado
        if (uiState.recentCatalog.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Últimos Estrenos y Recientes",
                    actionLabel = "Explorar",
                    onActionClick = { onSeeAllSeries(SeriesGenre.ALL) },
                    seriesList = uiState.recentCatalog,
                    keyPrefix = "rec",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_recent_releases_button"
                )
            }
        }

        // Deportes Destacados (Calendario & Hub)
        if (uiState.sportsEvents.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Deportes Destacados • Calendario",
                        actionLabel = "Hub Deportes",
                        onActionClick = onOpenSportsHub,
                        actionTestTag = "see_sports_hub_button"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.sportsEvents.take(6), key = { "hsport_${it.id}" }) { ev ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianSurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (ev.isLiveNow) VexoraLiveRed.copy(alpha = 0.65f) else VexoraViolet.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .width(236.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenSportsHub() }
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = ev.competition,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexoraCyan,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (ev.isLiveNow) {
                                            LivePulseBadge(label = "VIVO")
                                        }
                                    }
                                    Text(
                                        text = "${ev.homeTeam} vs ${ev.awayTeam}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ev.scheduleDateLabel} • ${ev.timeLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VexoraAmber,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Trending Series (Ranked #1..#10)
        if (activeSeries.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = if (uiState.selectedCountry.code == "all") {
                            "Top 10 Series Gratis"
                        } else {
                            "Destacado en ${uiState.selectedCountry.labelEs}"
                        },
                        actionLabel = "Ver las ${activeSeries.size}",
                        onActionClick = { onSeeAllSeries(SeriesGenre.ALL) },
                        actionTestTag = "see_top_series_button"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(top10Series, key = { _, s -> "top_${s.id}" }, contentType = { _, _ -> "top_series_card" }) { idx, series ->
                            TopTrendingSeriesCard(
                                rank = idx + 1,
                                series = series,
                                onClick = { onOpenSeries(series) }
                            )
                        }
                    }
                }
            }
        }

        // Binge-worthy Marathon Series (+5 episodes)
        if (marathonSeries.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Maratones (+5 Episodios)",
                    actionLabel = "Ver todas",
                    onActionClick = { onSeeAllSeries(SeriesGenre.ALL) },
                    seriesList = marathonSeries,
                    keyPrefix = "mar",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_marathon_series_button"
                )
            }
        }

        // Cine de Terror (Sin Clásicos)
        if (horrorCinema.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Terror Sin Clásicos",
                    actionLabel = "Ver terror",
                    onActionClick = { onSeeAllSeries(SeriesGenre.HORROR) },
                    seriesList = horrorCinema,
                    keyPrefix = "hor",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_horror_button"
                )
            }
        }

        // Cine de Acción (Sin Clásicos)
        if (actionCinema.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Acción Sin Clásicos",
                    actionLabel = "Ver acción",
                    onActionClick = { onSeeAllSeries(SeriesGenre.ACTION) },
                    seriesList = actionCinema,
                    keyPrefix = "act",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_action_button"
                )
            }
        }

        // Nuevas Películas y Series Agregadas
        if (newlyExpandedCollection.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Estrenos y Joyas en Catálogo",
                    actionLabel = "Ver catálogo",
                    onActionClick = { onSeeAllSeries(SeriesGenre.ALL) },
                    seriesList = newlyExpandedCollection,
                    keyPrefix = "exp",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_expanded_movies_button"
                )
            }
        }

        // Películas Buenas Gratis
        if (goodMovies.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Películas Buenas Gratis",
                    actionLabel = "Ver cine",
                    onActionClick = { onSeeAllSeries(SeriesGenre.MOVIES) },
                    seriesList = goodMovies,
                    keyPrefix = "mov",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_movies_button"
                )
            }
        }

        // IPTV Solo Guatemala y Liga Nacional (sección separada)
        val guatemalaChannels = uiState.guatemalaChannels
        if (guatemalaChannels.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "IPTV Solo Guatemala y Liga Nacional",
                        actionLabel = "Abrir Guatemala",
                        onActionClick = { onOpenChannelCategory(ChannelCategory.GUATEMALA_IPTV) },
                        actionTestTag = "see_guatemala_iptv_button"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenChannelCategory(ChannelCategory.GUATEMALA_IPTV) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Public,
                                        contentDescription = null,
                                        tint = VexoraCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Guatemala IPTV") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraCyan.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.testTag("home_iptv_guatemala_chip")
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenChannelCategory(ChannelCategory.LIGA_GUATEMALA) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.SportsSoccer,
                                        contentDescription = null,
                                        tint = VexoraAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Liga Guatemala") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraAmber.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.testTag("home_iptv_liga_gt_chip")
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenChannelCategory(ChannelCategory.NEWS) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.LiveTv,
                                        contentDescription = null,
                                        tint = VexoraCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Noticias GT") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraCyan.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.testTag("home_iptv_noticias_gt_chip")
                            )
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(guatemalaRailChannels, key = { "gt_${it.id}" }, contentType = { "channel_tile" }) { channel ->
                            CompactLiveChannelTile(
                                channel = channel,
                                onClick = { onPlayChannel(channel) }
                            )
                        }
                    }
                }
            }
        }

        // IPTV Solo Estados Unidos (sección separada)
        val usaChannels = uiState.usaChannels
        if (usaChannels.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "IPTV Solo Estados Unidos",
                        actionLabel = "Abrir EE. UU.",
                        onActionClick = { onOpenChannelCategory(ChannelCategory.USA_IPTV) },
                        actionTestTag = "see_usa_iptv_button"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenChannelCategory(ChannelCategory.USA_IPTV) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Public,
                                        contentDescription = null,
                                        tint = VexoraViolet,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("EE. UU. IPTV") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraViolet.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.testTag("home_iptv_usa_chip")
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenFootballLeague(FootballLeagueFilter.USA_SPORTS) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.SportsSoccer,
                                        contentDescription = null,
                                        tint = VexoraAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Deportes EE. UU.") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraAmber.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.testTag("home_iptv_usa_sports_chip")
                            )
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(usaRailChannels, key = { "us_${it.id}" }, contentType = { "channel_tile" }) { channel ->
                            CompactLiveChannelTile(
                                channel = channel,
                                onClick = { onPlayChannel(channel) }
                            )
                        }
                    }
                }
            }
        }

        // ESPN en Vivo • Señal PRO (con espejos, cabeceras y selector HD)
        val espnChannels = uiState.espnProChannels
        if (espnChannels.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "ESPN en Vivo • Señal PRO",
                        actionLabel = "Abrir ESPN PRO",
                        onActionClick = { onOpenChannelCategory(ChannelCategory.ESPN_PRO) },
                        actionTestTag = "see_espn_pro_button"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenChannelCategory(ChannelCategory.ESPN_PRO) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.SportsSoccer,
                                        contentDescription = null,
                                        tint = VexoraLiveRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Todo ESPN PRO") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraLiveRed.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier.testTag("home_iptv_espn_pro_chip")
                            )
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(espnRailChannels, key = { "espn_${it.id}" }, contentType = { "channel_tile" }) { channel ->
                            CompactLiveChannelTile(
                                channel = channel,
                                onClick = { onPlayChannel(channel) }
                            )
                        }
                    }
                }
            }
        }

        // IPTV Solo Liga España y UEFA Champions League (sección separada)
        if (laLigaAndChampionsRail.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "IPTV Liga España y Champions",
                        actionLabel = "Ver Liga ES",
                        onActionClick = { onOpenChannelCategory(ChannelCategory.SPANISH_LEAGUE) },
                        actionTestTag = "see_laliga_champions_button"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenChannelCategory(ChannelCategory.SPANISH_LEAGUE) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.SportsSoccer,
                                        contentDescription = null,
                                        tint = VexoraAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Liga Española") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraAmber.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.testTag("home_iptv_laliga_chip")
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenChannelCategory(ChannelCategory.CHAMPIONS_LEAGUE) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.SportsSoccer,
                                        contentDescription = null,
                                        tint = VexoraCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Champions IPTV") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraCyan.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.testTag("home_iptv_champions_chip")
                            )
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(laLigaAndChampionsRail, key = { "es_ucl_${it.id}" }, contentType = { "channel_tile" }) { channel ->
                            CompactLiveChannelTile(
                                channel = channel,
                                onClick = { onPlayChannel(channel) }
                            )
                        }
                    }
                }
            }
        }

        // Fútbol, LaLiga Española y Ligas Europeas / MX (IPTV ORG)
        val footballChannels = uiState.footballLeaguesChannels
        if (footballChannels.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Fútbol, Guatemala y EE. UU. • IPTV",
                        actionLabel = "Ver ligas",
                        onActionClick = onOpenSportsChannels,
                        actionTestTag = "see_sports_leagues_button"
                    )
                    val leagueFilters = remember { FootballLeagueFilter.entries.filter { it != FootballLeagueFilter.ALL } }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(leagueFilters, key = { it.name }) { league ->
                            FilterChip(
                                selected = false,
                                onClick = { onOpenFootballLeague(league) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.SportsSoccer,
                                        contentDescription = null,
                                        tint = VexoraAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(league.labelEs) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraCyan.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.testTag("home_league_chip_${league.name.lowercase()}")
                            )
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(footballRailChannels, key = { "foot_${it.id}" }, contentType = { "channel_tile" }) { channel ->
                            CompactLiveChannelTile(
                                channel = channel,
                                onClick = { onPlayChannel(channel) }
                            )
                        }
                    }
                }
            }
        }

        // TV en Vivo: Terror y Series IPTV
        val horrorAndSeriesChannels = uiState.horrorAndSeriesLiveChannels
        if (horrorAndSeriesChannels.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "TV en Vivo: Terror y Series IPTV",
                        actionLabel = "Ver terror y series",
                        onActionClick = { onOpenChannelCategory(ChannelCategory.HORROR) },
                        actionTestTag = "see_horror_series_iptv_button"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenChannelCategory(ChannelCategory.HORROR) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Whatshot,
                                        contentDescription = null,
                                        tint = VexoraLiveRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Terror IPTV") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraLiveRed.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.testTag("home_iptv_horror_chip")
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenChannelCategory(ChannelCategory.SERIES) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Tv,
                                        contentDescription = null,
                                        tint = VexoraCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Series IPTV") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraCyan.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.testTag("home_iptv_series_chip")
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onOpenChannelCategory(ChannelCategory.MOVIES) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Movie,
                                        contentDescription = null,
                                        tint = VexoraAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Cine HD IPTV") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = VexoraAmber.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.testTag("home_iptv_movies_chip")
                            )
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(horrorAndSeriesRail, key = { "hs_${it.id}" }, contentType = { "channel_tile" }) { channel ->
                            CompactLiveChannelTile(
                                channel = channel,
                                onClick = { onPlayChannel(channel) }
                            )
                        }
                    }
                }
            }
        }

        // Live Channels Rail (general world/Latino channels, separated from GT & US dedicated rails)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = if (uiState.selectedCountry.code == "all") {
                        "Otros canales en vivo gratis"
                    } else {
                        "Canales de ${uiState.selectedCountry.labelEs}"
                    },
                    actionLabel = "Ver todos",
                    onActionClick = onSeeAllChannels,
                    actionTestTag = "see_all_channels_button"
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(generalRailChannels, key = { it.id }, contentType = { "channel_tile" }) { channel ->
                        CompactLiveChannelTile(
                            channel = channel,
                            onClick = { onPlayChannel(channel) }
                        )
                    }
                }
            }
        }

        // Spotlight 1: Suspenso, Crimen y Misterio
        if (thrillerAndMystery.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Suspenso y Misterio",
                    actionLabel = "Ver más",
                    onActionClick = { onSeeAllSeries(SeriesGenre.THRILLER) },
                    seriesList = thrillerAndMystery,
                    keyPrefix = "thr",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_thriller_button"
                )
            }
        }

        // Spotlight 2: Ciencia Ficción
        if (sciFiOnly.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Ciencia Ficción",
                    actionLabel = "Ver más",
                    onActionClick = { onSeeAllSeries(SeriesGenre.SCI_FI) },
                    seriesList = sciFiOnly,
                    keyPrefix = "sci",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_scifi_button"
                )
            }
        }

        // Spotlight 3: Animación, Comedia y Ciencia
        if (animationComedyDoc.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Animación, Comedia y Ciencia",
                    actionLabel = "Explorar",
                    onActionClick = { onSeeAllSeries(SeriesGenre.ANIMATION) },
                    seriesList = animationComedyDoc,
                    keyPrefix = "ani",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_all_series_button"
                )
            }
        }

        // Dynamic Archive.org Discoveries Rail
        if (archiveDiscoveries.isNotEmpty()) {
            item {
                SeriesRailSection(
                    title = "Archivo Abierto (${archiveDiscoveries.size} títulos)",
                    actionLabel = "Catálogo",
                    onActionClick = { onSeeAllSeries(SeriesGenre.ALL) },
                    seriesList = archiveDiscoveries,
                    keyPrefix = "arc",
                    onOpenSeries = onOpenSeries,
                    actionTestTag = "see_archive_series_button"
                )
            }
        }

        // Archive.org Infinite Series Discovery CTA Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VexoraCyan.copy(alpha = 0.14f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = VexoraCyan
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Explorar +23,000 películas de terror y acción",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Más de ${uiState.archiveTotalAvailable} películas de terror, acción y series modernas (${uiState.series.size} cargadas).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    Button(
                        onClick = onLoadMoreSeries,
                        enabled = !uiState.isLoadingArchiveSeries,
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_load_more_series_button")
                    ) {
                        if (uiState.isLoadingArchiveSeries) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = ObsidianBg
                            )
                        } else {
                            Text("+ Series", color = ObsidianBg)
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun HomeOfficialUpdateButtonCard(
    updateState: AppUpdateUiState,
    downloadState: AppUpdateDownloadState,
    isAdmin: Boolean = false,
    onOpenAdminUpdatePrompt: (() -> Unit)? = null,
    onCheckForUpdates: () -> Unit,
    onOpenUpdates: () -> Unit,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isChecking = updateState is AppUpdateUiState.Checking
    val isAvailable = updateState is AppUpdateUiState.UpdateAvailable
    val isDownloading = downloadState is AppUpdateDownloadState.Downloading
    val isDownloaded = downloadState is AppUpdateDownloadState.Downloaded
    val expanded = isAvailable || isDownloading || isDownloaded
    val accentColor = when {
        isDownloaded -> com.example.ui.theme.StudioSignalGreen
        isAvailable -> VexoraAmber
        else -> VexoraElectricBlue
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(220))
            .testTag("home_official_update_card"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceElevated.copy(alpha = 0.94f),
        border = BorderStroke(
            width = if (expanded) 1.25.dp else 1.dp,
            brush = Brush.horizontalGradient(
                if (expanded) listOf(VexoraViolet, accentColor, VexoraCyan)
                else listOf(DividerSubtle, VexoraCyan.copy(alpha = 0.45f), VexoraViolet.copy(alpha = 0.45f))
            )
        )
    ) {
        if (!expanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                ObsidianSurfaceElevated,
                                VexoraViolet.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = VexoraCyan.copy(alpha = 0.14f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = null,
                            tint = VexoraCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            updateState is AppUpdateUiState.UpToDate -> "Al día • v${updateState.info.localVersionName}"
                            isChecking -> "Consultando servidor…"
                            else -> "Actualizaciones oficiales"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isAdmin) "Admin • Prompt de mejora o APK" else "Verificación SHA-256",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAdmin) VexoraAmber else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val canDownloadCurrentApk = updateState is AppUpdateUiState.UpToDate && (
                    updateState.info.apkDownloadUrl.isNotBlank() ||
                        updateState.info.fallbackApkDownloadUrl.isNotBlank() ||
                        updateState.info.rawRepoApkDownloadUrl.isNotBlank()
                    )
                if (canDownloadCurrentApk && !isChecking) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = VexoraCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onDownloadClick)
                            .testTag("home_download_current_apk_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = "Descargar APK oficial",
                                tint = VexoraCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Button(
                    enabled = !isChecking,
                    onClick = {
                        if (isAdmin && onOpenAdminUpdatePrompt != null) {
                            onOpenAdminUpdatePrompt()
                        } else {
                            onCheckForUpdates()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAdmin) VexoraAmber else VexoraElectricBlue,
                        contentColor = if (isAdmin) ObsidianBg else Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_official_update_button")
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = if (isAdmin) "ACTUALIZAR • PROMPT" else "ACTUALIZAR VEXORA TV",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.2.sp
                            ),
                            color = if (isAdmin) ObsidianBg else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                VexoraViolet.copy(alpha = 0.18f),
                                ObsidianSurfaceElevated,
                                accentColor.copy(alpha = 0.16f)
                            )
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.16f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when {
                                    isDownloaded -> Icons.Filled.DownloadDone
                                    else -> Icons.Filled.NotificationsActive
                                },
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                isDownloaded -> "Vexora TV v${downloadState.versionName} lista para instalar"
                                isDownloading -> {
                                    val pct = downloadState.progressFraction?.let { " ${(it * 100).toInt()}%" }.orEmpty()
                                    "Descargando v${downloadState.versionName}$pct"
                                }
                                isAvailable -> "Nueva versión v${updateState.info.remoteVersionName} disponible"
                                else -> "ACTUALIZAR VEXORA TV"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                isAvailable -> updateState.info.changelog.ifBlank { "Mejoras de rendimiento y estabilidad oficial." }
                                else -> "Verificando integridad y firma oficial SHA-256"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (isDownloading) {
                    val frac = downloadState.progressFraction
                    if (frac != null) {
                        LinearProgressIndicator(
                            progress = { frac },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(999.dp)),
                            color = VexoraCyan,
                            trackColor = ObsidianSurface
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(999.dp)),
                            color = VexoraCyan,
                            trackColor = ObsidianSurface
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        enabled = !isDownloading,
                        onClick = {
                            when {
                                isDownloaded -> onDownloadClick()
                                isAvailable -> onDownloadClick()
                                else -> onOpenUpdates()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("home_official_update_button")
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Filled.DownloadDone else Icons.Filled.SystemUpdate,
                            contentDescription = null,
                            tint = if (isAvailable) ObsidianBg else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isDownloaded) "INSTALAR AHORA" else "ACTUALIZAR VEXORA TV",
                            color = if (isAvailable) ObsidianBg else Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isAdmin && onOpenAdminUpdatePrompt != null) {
                        OutlinedButton(
                            onClick = onOpenAdminUpdatePrompt,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.75f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_update_admin_prompt_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Generar prompt de mejora",
                                tint = VexoraAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Prompt",
                                color = VexoraAmber,
                                maxLines = 1
                            )
                        }
                    } else if (isAvailable) {
                        OutlinedButton(
                            onClick = onOpenUpdates,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, DividerSubtle),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_update_details_button")
                        ) {
                            Text(
                                text = "Detalles",
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickHubTile(
    label: String,
    sublabel: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            width = 1.15.dp,
            brush = Brush.verticalGradient(
                listOf(accent.copy(alpha = 0.78f), DividerSubtle)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.18f), ObsidianSurfaceElevated)
                    )
                )
                .padding(horizontal = 8.dp, vertical = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.22f),
                border = BorderStroke(1.1.dp, accent.copy(alpha = 0.58f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SeriesRailSection(
    title: String,
    actionLabel: String?,
    onActionClick: () -> Unit,
    seriesList: List<TvSeries>,
    keyPrefix: String,
    onOpenSeries: (TvSeries) -> Unit,
    actionTestTag: String? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = title,
            actionLabel = actionLabel,
            onActionClick = onActionClick,
            actionTestTag = actionTestTag
        )
        val uniqueSeries = remember(seriesList) { seriesList.distinctBy { it.id }.take(20) }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uniqueSeries, key = { "${keyPrefix}_${it.id}" }, contentType = { "series_card" }) { series ->
                SeriesPosterCard(
                    series = series,
                    onClick = { onOpenSeries(series) },
                    modifier = Modifier.width(156.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String?,
    onActionClick: () -> Unit,
    actionTestTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(VexoraCyan, VexoraViolet)))
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null) {
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.7f)),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(listOf(VexoraViolet, VexoraElectricBlue))
                    )
                    .clickable(onClick = onActionClick)
                    .minimumInteractiveComponentSize()
                    .let { if (actionTestTag != null) it.testTag(actionTestTag) else it }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VexoraBottomBentoShowcase(
    channels: List<TvChannel>,
    recentReleases: List<TvSeries>,
    onOpenSportsHub: () -> Unit,
    onOpenFootballLeague: (FootballLeagueFilter) -> Unit,
    onOpenLiveTv: () -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onOpenMoviesHub: () -> Unit,
    onOpenSeries: (TvSeries) -> Unit
) {
    val livePreviewChannels = remember(channels) {
        val sportsFirst = channels.filter {
            it.category == ChannelCategory.SPORTS ||
                it.category == ChannelCategory.ESPN_PRO ||
                it.category == ChannelCategory.SPANISH_LEAGUE ||
                it.category == ChannelCategory.CHAMPIONS_LEAGUE
        }
        (sportsFirst + channels).distinctBy { it.id }.take(4)
    }
    val latestFour = remember(recentReleases) { recentReleases.distinctBy { it.id }.take(4) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("home_bento_showcase")
    ) {
        val wideBento = maxWidth >= 440.dp

        val sportsCard: @Composable (Modifier) -> Unit = { mod ->
            BentoContainerCard(
                title = "Deportes Destacados",
                icon = Icons.Filled.SportsSoccer,
                iconTint = VexoraCyan,
                accentBorder = VexoraViolet,
                onHeaderClick = onOpenSportsHub,
                modifier = mod
            ) {
                val leagues = listOf(
                    FootballLeagueFilter.LALIGA to "LaLiga",
                    FootballLeagueFilter.CHAMPIONS to "UCL",
                    FootballLeagueFilter.PREMIER to "Premier",
                    FootballLeagueFilter.BUNDESLIGA to "Bundesliga",
                    FootballLeagueFilter.SERIE_A to "Serie A",
                    FootballLeagueFilter.LIGA_GT to "Liga GT"
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        leagues.take(3).forEach { (league, short) ->
                            BentoLeaguePill(
                                label = short,
                                onClick = { onOpenFootballLeague(league) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        leagues.drop(3).forEach { (league, short) ->
                            BentoLeaguePill(
                                label = short,
                                onClick = { onOpenFootballLeague(league) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        val liveTvCard: @Composable (Modifier) -> Unit = { mod ->
            BentoContainerCard(
                title = "TV en Vivo",
                icon = Icons.Filled.LiveTv,
                iconTint = VexoraCyan,
                accentBorder = VexoraCyan,
                liveTag = "EN VIVO",
                onHeaderClick = onOpenLiveTv,
                modifier = mod
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    livePreviewChannels.forEach { ch ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianBg,
                            border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onPlayChannel(ch) }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                ChannelLogoBadge(
                                    channel = ch,
                                    modifier = Modifier.size(28.dp),
                                    cornerRadius = 8.dp
                                )
                                Text(
                                    text = ch.name,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        val latestCard: @Composable (Modifier) -> Unit = { mod ->
            BentoContainerCard(
                title = "Últimos Estrenos",
                icon = Icons.Filled.Star,
                iconTint = VexoraAmber,
                accentBorder = VexoraViolet,
                onHeaderClick = onOpenMoviesHub,
                modifier = mod
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    latestFour.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianBg,
                            border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenSeries(item) }
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    painter = painterResource(id = item.posterResId),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.85f))
                                            )
                                        )
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(horizontal = 3.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (wideBento) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                sportsCard(Modifier.weight(1.1f))
                liveTvCard(Modifier.weight(1f))
                latestCard(Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                sportsCard(Modifier.fillMaxWidth())
                liveTvCard(Modifier.fillMaxWidth())
                latestCard(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun BentoContainerCard(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    accentBorder: Color,
    onHeaderClick: () -> Unit,
    modifier: Modifier = Modifier,
    liveTag: String? = null,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0A081A),
        border = BorderStroke(
            1.15.dp,
            Brush.horizontalGradient(listOf(accentBorder.copy(alpha = 0.8f), VexoraCyan.copy(alpha = 0.55f)))
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onHeaderClick)
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (liveTag != null) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = VexoraLiveRed
                        ) {
                            Text(
                                text = liveTag,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = title,
                    tint = VexoraCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
            content()
        }
    }
}

@Composable
private fun BentoLeaguePill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.45f)),
        modifier = modifier
            .height(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ContinueWatchingCard(
    progress: WatchProgress,
    onClick: () -> Unit
) {
    val ratio = if (progress.durationMs > 0L) {
        (progress.positionMs.toFloat() / progress.durationMs.toFloat()).coerceIn(0.05f, 1f)
    } else {
        0f
    }

    Surface(
        modifier = Modifier
            .width(220.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("continue_card_${progress.itemId}"),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(VexoraCyan.copy(alpha = 0.4f), DividerSubtle))
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (progress.itemType == "CHANNEL") {
                    LivePulseBadge()
                } else {
                    Text(
                        text = "EPISODIO",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraViolet
                    )
                }
                Icon(
                    imageVector = if (progress.itemType == "CHANNEL") Icons.Filled.LiveTv else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = VexoraCyan,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = progress.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = progress.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (ratio > 0f) {
                LinearProgressIndicator(
                    progress = { ratio },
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
