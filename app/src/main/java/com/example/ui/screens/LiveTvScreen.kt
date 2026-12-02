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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ChannelCategory
import com.example.model.TvChannel
import com.example.ui.ImportPlaylistUiState
import com.example.ui.VexoraUiState
import com.example.ui.components.ChannelCard
import com.example.ui.components.VexoraTopBar
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraViolet

@Composable
fun LiveTvScreen(
    uiState: VexoraUiState,
    userEmail: String?,
    userPhotoUrl: String?,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onSelectCategory: (ChannelCategory) -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (TvChannel) -> Unit,
    onLoadPublicChannels: () -> Unit,
    onOpenImportM3u: () -> Unit,
    onCountryClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("live_tv_screen")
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

        if (uiState.isLoadingCountry) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = VexoraCyan,
                trackColor = ObsidianSurfaceElevated
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onLoadPublicChannels,
                enabled = uiState.importState !is ImportPlaylistUiState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("load_public_channels_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudDownload,
                    contentDescription = null,
                    tint = ObsidianBg,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (uiState.importState is ImportPlaylistUiState.Loading) {
                        "Cargando…"
                    } else {
                        "Más canales IPTV"
                    },
                    color = ObsidianBg,
                    maxLines = 1
                )
            }

            OutlinedButton(
                onClick = onOpenImportM3u,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, VexoraViolet),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("open_m3u_dialog_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                    contentDescription = null,
                    tint = VexoraViolet,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Lista M3U", color = TextPrimary)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ChannelCategory.entries) { category ->
                val selected = uiState.selectedCategory == category
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(category) },
                    label = { Text(category.labelEs) },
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
                    modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                )
            }
        }

        val channels = uiState.filteredChannels
        Text(
            text = "${channels.size} canales en vivo gratis • ${uiState.selectedCountry.labelEs}",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )
        if (channels.isEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(1.dp, DividerSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "No hay canales en esta categoría",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Carga la lista pública en español o cambia el filtro de categoría.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 900.dp -> 3
                    maxWidth >= 600.dp -> 2
                    else -> 1
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(channels, key = { it.id }) { channel ->
                        ChannelCard(
                            channel = channel,
                            isFavorite = uiState.favoriteIds.contains(channel.id),
                            onPlayClick = { onPlayChannel(channel) },
                            onFavoriteClick = { onToggleFavorite(channel) }
                        )
                    }
                }
            }
        }
    }
}
