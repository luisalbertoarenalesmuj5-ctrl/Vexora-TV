package com.example.smartsearch

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartSearchDetailOverlay(
    item: SmartSearchItem,
    isResolvingDetail: Boolean,
    onClose: () -> Unit,
    onRetrySources: () -> Unit,
    onPlaySource: (SmartPlaybackSource) -> Unit,
    onPlayEpisode: (SmartSearchEpisode) -> Unit,
    onOpenInAppUrl: ((String) -> Unit)? = null,
    onOpenNetflixSearch: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val availableSeasons = remember(item.seasons, item.episodes) {
        val fromSeasons = item.seasons.map { it.seasonNumber }
        val fromEpisodes = item.episodes.map { it.season }
        (fromSeasons + fromEpisodes).distinct().sorted().ifEmpty { listOf(1) }
    }
    var selectedSeason by remember(item.id) { mutableStateOf<Int?>(null) }
    val visibleEpisodes = remember(item.episodes, selectedSeason) {
        val s = selectedSeason
        if (s == null) item.episodes else item.episodes.filter { it.season == s }
    }

    val typeAccent = when (item.mediaType) {
        SmartMediaType.ANIME -> VexoraCyan
        SmartMediaType.SERIES -> VexoraViolet
        else -> VexoraElectricBlue
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("smart_search_detail_view")
    ) {
        VexoraAmbientGlowBackdrop(
            primaryGlow = typeAccent,
            secondaryGlow = VexoraViolet
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "detail_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                ) {
                    Image(
                        painter = painterResource(id = item.fallbackResId),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    val backdropUrl = item.bannerUrl ?: item.posterUrl
                    if (!backdropUrl.isNullOrBlank()) {
                        val req = remember(backdropUrl, context) {
                            ImageRequest.Builder(context)
                                .data(backdropUrl)
                                .size(720, 420)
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
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to ObsidianBg.copy(alpha = 0.65f),
                                        0.4f to ObsidianBg.copy(alpha = 0.25f),
                                        0.78f to ObsidianBg.copy(alpha = 0.85f),
                                        1.0f to ObsidianBg
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianSurface,
                            border = BorderStroke(1.4.dp, typeAccent.copy(alpha = 0.75f)),
                            modifier = Modifier
                                .width(98.dp)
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
                                    AsyncImage(
                                        model = item.posterUrl,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = typeAccent.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, typeAccent.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = item.mediaType.labelEs.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = VexoraCyan,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                if (item.year > 0) {
                                    Text(
                                        text = item.year.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = VexoraAmber
                                    )
                                }
                                if (item.ratingLabel.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = VexoraAmber,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = item.ratingLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = VexoraAmber
                                        )
                                    }
                                }
                            }

                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (!item.originalTitle.isNullOrBlank()) {
                                Text(
                                    text = item.originalTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = "${item.seasonsCount} temp. • ${maxOf(item.episodes.size, item.seasons.sumOf { it.episodeCount }).coerceAtLeast(1)} ep.",
                                style = MaterialTheme.typography.labelMedium,
                                color = VexoraCyan
                            )
                        }
                    }
                }
            }

            item(key = "detail_genres_synopsis") {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (item.genres.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item.genres.forEach { g ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ObsidianSurfaceElevated,
                                    border = BorderStroke(1.dp, DividerSubtle)
                                ) {
                                    Text(
                                        text = g,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = item.synopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            item(key = "detail_sources_section") {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Fuentes autorizadas",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        if (isResolvingDetail) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = VexoraCyan
                                )
                                Text(
                                    text = "Buscando fuentes…",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraCyan
                                )
                            }
                        }
                    }

                    if (item.hasPlayableSource) {
                        val primarySource = item.playbackSources.firstOrNull { it.isAuthorized }
                            ?: item.episodes.firstNotNullOfOrNull { it.playbackSource }

                        if (primarySource != null) {
                            Button(
                                onClick = { onPlaySource(primarySource) },
                                colors = ButtonDefaults.buttonColors(containerColor = VexoraElectricBlue),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .tvFocusHighlight(RoundedCornerShape(14.dp))
                                    .testTag("smart_detail_play_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Reproducir ahora (${primarySource.formatLabel} • ${primarySource.providerName})",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        item.playbackSources.forEach { src ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianSurfaceElevated,
                                border = BorderStroke(1.dp, StudioSignalGreen.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .tvFocusHighlight(RoundedCornerShape(14.dp))
                                    .clickable { onPlaySource(src) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Fuente autorizada",
                                        tint = StudioSignalGreen
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = src.label,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${src.providerName} • ${src.formatLabel} • ${src.qualityLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexoraCyan
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Reproducir fuente ${src.label}",
                                        tint = VexoraCyan
                                    )
                                }
                            }
                        }
                    } else if (!isResolvingDetail) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianSurfaceElevated,
                            border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("smart_detail_no_source_error")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = VexoraLiveRed
                                    )
                                    Text(
                                        text = "Sin fuentes de reproducción disponibles",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                }
                                Text(
                                    text = item.sourceErrorMessage
                                        ?: "No se encontraron enlaces autorizados o de dominio público para reproducir este título en Vexora TV.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                    val stackButtons = maxWidth < 400.dp
                                    if (stackButtons) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = onRetrySources,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, VexoraCyan),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("smart_detail_retry_sources_button")
                                            ) {
                                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = VexoraCyan, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Buscar fuentes autorizadas", color = VexoraCyan)
                                            }
                                            if (onOpenNetflixSearch != null) {
                                                OutlinedButton(
                                                    onClick = onOpenNetflixSearch,
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.85f)),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("smart_detail_netflix_button")
                                                ) {
                                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = VexoraLiveRed, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Buscar en Netflix", color = TextPrimary, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            if (!item.officialInfoUrl.isNullOrBlank()) {
                                                OutlinedButton(
                                                    onClick = {
                                                        val target = item.officialInfoUrl
                                                        if (onOpenInAppUrl != null) {
                                                            onOpenInAppUrl(target)
                                                        } else {
                                                            runCatching { uriHandler.openUri(target) }
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, VexoraViolet),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("smart_detail_official_link_button")
                                                ) {
                                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = VexoraViolet, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(
                                                        text = if (onOpenInAppUrl != null) "Buscar aquí en la web" else "Ver ficha oficial",
                                                        color = TextPrimary
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedButton(
                                                onClick = onRetrySources,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, VexoraCyan),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("smart_detail_retry_sources_button")
                                            ) {
                                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = VexoraCyan, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Buscar fuentes autorizadas", color = VexoraCyan)
                                            }
                                            if (onOpenNetflixSearch != null) {
                                                OutlinedButton(
                                                    onClick = onOpenNetflixSearch,
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.85f)),
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("smart_detail_netflix_button")
                                                ) {
                                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = VexoraLiveRed, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Netflix", color = TextPrimary, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            if (!item.officialInfoUrl.isNullOrBlank()) {
                                                OutlinedButton(
                                                    onClick = {
                                                        val target = item.officialInfoUrl
                                                        if (onOpenInAppUrl != null) {
                                                            onOpenInAppUrl(target)
                                                        } else {
                                                            runCatching { uriHandler.openUri(target) }
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, VexoraViolet),
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("smart_detail_official_link_button")
                                                ) {
                                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = VexoraViolet, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(
                                                        text = if (onOpenInAppUrl != null) "Buscar aquí en la web" else "Ver ficha oficial",
                                                        color = TextPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                if (onOpenInAppUrl != null) {
                                    Text(
                                        text = "Opciones gratuitas y oficiales en la app:",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextMuted
                                    )
                                    SeekeeFreePlatformChipsRow(
                                        query = item.title,
                                        onOpenPlatformUrl = onOpenInAppUrl
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (item.seasons.isNotEmpty() || item.episodes.isNotEmpty()) {
                item(key = "detail_seasons_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Temporadas y episodios (${visibleEpisodes.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        if (availableSeasons.size > 1) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedSeason == null,
                                        onClick = { selectedSeason = null },
                                        label = { Text("Todas") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = VexoraCyan,
                                            selectedLabelColor = ObsidianBg,
                                            containerColor = ObsidianSurfaceElevated,
                                            labelColor = TextSecondary
                                        )
                                    )
                                }
                                items(availableSeasons, key = { "ds_$it" }) { sNum ->
                                    FilterChip(
                                        selected = selectedSeason == sNum,
                                        onClick = { selectedSeason = sNum },
                                        label = { Text("Temporada $sNum") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = VexoraViolet,
                                            selectedLabelColor = TextPrimary,
                                            containerColor = ObsidianSurfaceElevated,
                                            labelColor = TextSecondary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                items(visibleEpisodes.take(60), key = { "dep_${it.id}" }) { ep ->
                    val canPlayEp = ep.playbackSource?.isAuthorized == true &&
                        !ep.playbackSource.streamUrl.isBlank()
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (canPlayEp) VexoraCyan.copy(alpha = 0.45f) else DividerSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .let { mod ->
                                if (canPlayEp) mod.clickable { onPlayEpisode(ep) } else mod
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (canPlayEp) VexoraElectricBlue.copy(alpha = 0.22f) else ObsidianSurface,
                                border = BorderStroke(1.dp, if (canPlayEp) VexoraCyan else DividerSubtle),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (canPlayEp) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Reproducir ${ep.title}", tint = VexoraCyan)
                                    } else {
                                        Text(
                                            text = "${ep.episodeNumber}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "T${ep.season} • Ep. ${ep.episodeNumber} — ${ep.title}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = ep.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = ep.durationLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (canPlayEp) VexoraCyan else TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Pinned top bar so back navigation stays reachable even after scrolling down
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = ObsidianBg.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, DividerSubtle)
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .tvFocusHighlight(CircleShape)
                        .testTag("smart_detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver al buscador",
                        tint = TextPrimary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianBg.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, typeAccent.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = VexoraCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = item.providerBadges.joinToString(" • ").ifBlank { "Vexora" },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
