package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.progressFraction
import com.example.data.local.FavoriteEntity
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.WatchProgress
import com.example.ui.VexoraUiState
import com.example.ui.components.ChannelLogoBadge
import com.example.ui.components.VexoraAmbientGlowBackdrop
import com.example.ui.components.VexoraTopBar
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet

@Composable
fun MyListScreen(
    uiState: VexoraUiState,
    userEmail: String?,
    userPhotoUrl: String?,
    requestedTab: Int = 0,
    onSelectTab: (Int) -> Unit = {},
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onOpenFavoriteChannel: (TvChannel) -> Unit,
    onOpenFavoriteSeries: (TvSeries) -> Unit,
    onRemoveFavorite: (FavoriteEntity) -> Unit,
    onResumeHistory: (WatchProgress) -> Unit,
    onClearHistory: () -> Unit,
    onExploreChannels: () -> Unit,
    onCountryClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(requestedTab.coerceIn(0, 1)) }
    LaunchedEffect(requestedTab) {
        selectedTab = requestedTab.coerceIn(0, 1)
    }
    val tabs = listOf("Favoritos", "Historial")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("my_list_screen")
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

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            tabs.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = selectedTab == index,
                    onClick = {
                        selectedTab = index
                        onSelectTab(index)
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = VexoraCyan,
                        activeContentColor = ObsidianBg,
                        inactiveContainerColor = ObsidianSurfaceElevated,
                        inactiveContentColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("mylist_tab_$index")
                ) {
                    Text(label, maxLines = 1)
                }
            }
        }

        when (selectedTab) {
            0 -> FavoritesTabContent(
                favorites = uiState.favorites,
                channels = uiState.channels,
                series = uiState.series,
                onOpenChannel = onOpenFavoriteChannel,
                onOpenSeries = onOpenFavoriteSeries,
                onRemoveFavorite = onRemoveFavorite,
                onExploreChannels = onExploreChannels
            )
            else -> HistoryTabContent(
                continueWatching = uiState.continueWatchingVod,
                history = uiState.watchHistory,
                onResumeHistory = onResumeHistory,
                onClearHistory = onClearHistory,
                onExploreChannels = onExploreChannels
            )
        }
    }
    }
}

@Composable
private fun FavoritesTabContent(
    favorites: List<FavoriteEntity>,
    channels: List<TvChannel>,
    series: List<TvSeries>,
    onOpenChannel: (TvChannel) -> Unit,
    onOpenSeries: (TvSeries) -> Unit,
    onRemoveFavorite: (FavoriteEntity) -> Unit,
    onExploreChannels: () -> Unit
) {
    if (favorites.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Filled.BookmarkBorder,
            title = "Tu lista está vacía",
            subtitle = "Guarda tus canales en vivo y series favoritas para acceder al instante.",
            actionLabel = "Explorar canales gratis",
            onActionClick = onExploreChannels
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(favorites.distinctBy { it.itemId }, key = { it.itemId }) { fav ->
                val matchedChannel = if (fav.itemType == "CHANNEL") {
                    channels.find { it.id == fav.itemId }
                } else {
                    null
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (fav.itemType == "CHANNEL") {
                                matchedChannel?.let(onOpenChannel)
                            } else {
                                series.find { it.id == fav.itemId }?.let(onOpenSeries)
                            }
                        }
                        .testTag("favorite_item_${fav.itemId}"),
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(
                                if (fav.itemType == "CHANNEL") VexoraCyan.copy(alpha = 0.45f) else VexoraViolet.copy(alpha = 0.45f),
                                DividerSubtle
                            )
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (matchedChannel != null) {
                            ChannelLogoBadge(
                                channel = matchedChannel,
                                modifier = Modifier.size(48.dp),
                                cornerRadius = 11.dp
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(11.dp),
                                color = ObsidianSurface,
                                border = BorderStroke(1.dp, DividerSubtle),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (fav.itemType == "CHANNEL") Icons.Filled.LiveTv else Icons.Filled.Movie,
                                        contentDescription = null,
                                        tint = if (fav.itemType == "CHANNEL") VexoraCyan else VexoraViolet
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = fav.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = fav.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { onRemoveFavorite(fav) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("remove_fav_${fav.itemId}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Eliminar favorito",
                                tint = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryTabContent(
    continueWatching: List<WatchProgress>,
    history: List<WatchProgress>,
    onResumeHistory: (WatchProgress) -> Unit,
    onClearHistory: () -> Unit,
    onExploreChannels: () -> Unit
) {
    if (history.isEmpty() && continueWatching.isEmpty()) {
        EmptyStateCard(
            icon = Icons.Filled.History,
            title = "Sin historial reciente",
            subtitle = "Lo que reproduzcas aparecerá aquí para retomarlo cuando quieras.",
            actionLabel = "Ver canales ahora",
            onActionClick = onExploreChannels
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (continueWatching.isNotEmpty()) {
                item(key = "continue_watching_header") {
                    Text(
                        text = "Continuar viendo (${continueWatching.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = VexoraCyan
                    )
                }
                items(continueWatching, key = { "cw_${it.itemId}" }) { item ->
                    val resumeLabel = remember(item.positionMs, item.durationMs) {
                        val posMin = (item.positionMs / 60_000L)
                        val posSec = (item.positionMs / 1000L) % 60L
                        val durPart = if (item.durationMs > 0L) {
                            val dMin = item.durationMs / 60_000L
                            val dSec = (item.durationMs / 1000L) % 60L
                            " / %02d:%02d".format(dMin, dSec)
                        } else {
                            ""
                        }
                        "Reanudar en %02d:%02d%s".format(posMin, posSec, durPart)
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onResumeHistory(item) }
                            .testTag("continue_watching_${item.itemId}"),
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(
                            1.1.dp,
                            Brush.horizontalGradient(
                                listOf(VexoraCyan.copy(alpha = 0.65f), VexoraViolet.copy(alpha = 0.45f))
                            )
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = VexoraCyan.copy(alpha = 0.16f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = "Continuar",
                                            tint = VexoraCyan
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${item.subtitle} • $resumeLabel",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = VexoraCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (item.progressFraction > 0f) {
                                LinearProgressIndicator(
                                    progress = { item.progressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = VexoraCyan,
                                    trackColor = ObsidianBg
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Historial reciente",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    TextButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("clear_history_button")
                    ) {
                        Text("Limpiar historial", color = VexoraLiveRed)
                    }
                }
            }
            items(history.distinctBy { it.itemId }, key = { it.itemId }) { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onResumeHistory(item) }
                        .testTag("history_item_${item.itemId}"),
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(VexoraCyan.copy(alpha = 0.35f), DividerSubtle)
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = VexoraCyan
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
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

@Composable
private fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String,
    onActionClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ObsidianSurfaceElevated,
            border = BorderStroke(1.dp, DividerSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = VexoraCyan,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onActionClick,
                    colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(actionLabel, color = ObsidianBg)
                }
            }
        }
    }
}
