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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FavoriteEntity
import com.example.model.CustomPlaylist
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.WatchProgress
import com.example.ui.VexoraUiState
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
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onOpenFavoriteChannel: (TvChannel) -> Unit,
    onOpenFavoriteSeries: (TvSeries) -> Unit,
    onRemoveFavorite: (FavoriteEntity) -> Unit,
    onResumeHistory: (WatchProgress) -> Unit,
    onClearHistory: () -> Unit,
    onOpenImportM3u: () -> Unit,
    onDeletePlaylist: (CustomPlaylist) -> Unit,
    onExploreChannels: () -> Unit,
    onCountryClick: () -> Unit = {},
    onOpenAddPersonalMedia: () -> Unit = {},
    onPlayPersonalMedia: (TvSeries) -> Unit = {},
    onDeletePersonalMedia: (String) -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Favoritos", "Historial", "Listas", "Propia")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("my_list_screen")
    ) {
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
                    onClick = { selectedTab = index },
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
            1 -> HistoryTabContent(
                history = uiState.watchHistory,
                onResumeHistory = onResumeHistory,
                onClearHistory = onClearHistory,
                onExploreChannels = onExploreChannels
            )
            2 -> PlaylistsTabContent(
                playlists = uiState.customPlaylists,
                onOpenImportM3u = onOpenImportM3u,
                onDeletePlaylist = onDeletePlaylist
            )
            else -> OwnMediaTabContent(
                personalMedia = uiState.personalMedia,
                onAddPersonalMedia = onOpenAddPersonalMedia,
                onPlayPersonalMedia = onPlayPersonalMedia,
                onDeletePersonalMedia = onDeletePersonalMedia
            )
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
            items(favorites, key = { it.itemId }) { fav ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (fav.itemType == "CHANNEL") {
                                channels.find { it.id == fav.itemId }?.let(onOpenChannel)
                            } else {
                                series.find { it.id == fav.itemId }?.let(onOpenSeries)
                            }
                        }
                        .testTag("favorite_item_${fav.itemId}"),
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, DividerSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianSurfaceElevated,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (fav.itemType == "CHANNEL") Icons.Filled.LiveTv else Icons.Filled.Movie,
                                    contentDescription = null,
                                    tint = if (fav.itemType == "CHANNEL") VexoraCyan else VexoraViolet
                                )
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
    history: List<WatchProgress>,
    onResumeHistory: (WatchProgress) -> Unit,
    onClearHistory: () -> Unit,
    onExploreChannels: () -> Unit
) {
    if (history.isEmpty()) {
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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("clear_history_button")
                    ) {
                        Text("Limpiar historial", color = VexoraLiveRed)
                    }
                }
            }
            items(history, key = { it.itemId }) { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onResumeHistory(item) }
                        .testTag("history_item_${item.itemId}"),
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, DividerSubtle)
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
private fun PlaylistsTabContent(
    playlists: List<CustomPlaylist>,
    onOpenImportM3u: () -> Unit,
    onDeletePlaylist: (CustomPlaylist) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = onOpenImportM3u,
            colors = ButtonDefaults.buttonColors(containerColor = VexoraViolet),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .minimumInteractiveComponentSize()
                .testTag("mylist_add_m3u_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Agregar lista M3U o catálogo IPTV-org")
        }

        if (playlists.isEmpty()) {
            EmptyStateCard(
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                title = "Sin listas M3U personalizadas",
                subtitle = "Importa listas IPTV gratuitas en español o cualquier URL .m3u.",
                actionLabel = "Importar lista",
                onActionClick = onOpenImportM3u
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(playlists, key = { it.id }) { playlist ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianSurface,
                        border = BorderStroke(1.dp, DividerSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = playlist.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${playlist.channelCount} canales • ${playlist.sourceUrl}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onDeletePlaylist(playlist) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("delete_playlist_${playlist.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Eliminar lista",
                                    tint = VexoraLiveRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnMediaTabContent(
    personalMedia: List<TvSeries>,
    onAddPersonalMedia: () -> Unit,
    onPlayPersonalMedia: (TvSeries) -> Unit,
    onDeletePersonalMedia: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = onAddPersonalMedia,
            colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .minimumInteractiveComponentSize()
                .testTag("mylist_add_own_media_button")
        ) {
            Icon(
                imageVector = Icons.Filled.VideoFile,
                contentDescription = null,
                tint = ObsidianBg
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Agregar película o video propio", color = ObsidianBg)
        }

        if (personalMedia.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Filled.VideoFile,
                title = "Tu biblioteca propia está vacía",
                subtitle = "Carga tus propias copias personales guardadas en tu dispositivo o enlaces .mp4 / .m3u8 propios.",
                actionLabel = "Agregar video propio",
                onActionClick = onAddPersonalMedia
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(personalMedia, key = { it.id }) { media ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onPlayPersonalMedia(media) }
                            .testTag("own_media_item_${media.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianSurface,
                        border = BorderStroke(1.dp, DividerSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianSurfaceElevated,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = VexoraCyan
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = media.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${media.genre.labelEs} • ${media.synopsis}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onDeletePersonalMedia(media.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("delete_own_media_${media.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Eliminar video propio",
                                    tint = VexoraLiveRed
                                )
                            }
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
