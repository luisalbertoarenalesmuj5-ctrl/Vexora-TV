package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.ui.VexoraUiState
import com.example.ui.components.ChannelCard
import com.example.ui.components.SeriesPosterCard
import com.example.ui.components.VexoraAmbientGlowBackdrop
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraViolet

@Composable
fun SearchScreen(
    uiState: VexoraUiState,
    onQueryChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavoriteChannel: (TvChannel) -> Unit,
    onOpenSeries: (TvSeries) -> Unit,
    onTriggerArchiveSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val channels = uiState.searchMatchingChannels
    val series = uiState.searchMatchingSeries
    val quickTags = remember {
        listOf(
            "Terror",
            "Acción",
            "LaLiga",
            "Champions",
            "Premier",
            "Bundesliga",
            "Serie A",
            "Ligue 1",
            "Liga MX",
            "Real Madrid",
            "Cine",
            "Animación"
        )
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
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
                placeholder = { Text("Buscar series, canales o Archive.org…") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = VexoraCyan)
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Limpiar búsqueda", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VexoraCyan,
                    unfocusedBorderColor = DividerSubtle,
                    focusedContainerColor = ObsidianSurfaceElevated,
                    unfocusedContainerColor = ObsidianSurfaceElevated,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_input_field")
            )
        }

        // Quick Search Suggestion Pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickTags) { tag ->
                FilterChip(
                    selected = uiState.searchQuery.equals(tag, ignoreCase = true),
                    onClick = { onQueryChange(tag) },
                    label = { Text(tag) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VexoraCyan,
                        selectedLabelColor = ObsidianBg,
                        containerColor = ObsidianSurfaceElevated,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = uiState.searchQuery.equals(tag, ignoreCase = true),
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (series.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Series (${series.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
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
                                Text("Buscar en Archive.org", color = VexoraCyan)
                            }
                        }
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(series, key = { it.id }) { item ->
                            SeriesPosterCard(
                                series = item,
                                onClick = { onOpenSeries(item) },
                                modifier = Modifier.width(148.dp)
                            )
                        }
                    }
                }
            }

            if (channels.isNotEmpty()) {
                item {
                    Text(
                        text = "Canales en vivo (${channels.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
                items(channels, key = { it.id }) { channel ->
                    ChannelCard(
                        channel = channel,
                        isFavorite = uiState.favoriteIds.contains(channel.id),
                        onPlayClick = { onPlayChannel(channel) },
                        onFavoriteClick = { onToggleFavoriteChannel(channel) }
                    )
                }
            }

            if (series.isEmpty() && channels.isEmpty() && !uiState.isSearchingArchive) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 16.dp)
                    ) {
                        Text(
                            text = "No encontramos resultados locales para \"${uiState.searchQuery}\".",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                        if (uiState.searchQuery.trim().length >= 2) {
                            OutlinedButton(
                                onClick = onTriggerArchiveSearch,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("Buscar \"${uiState.searchQuery.trim()}\" en Archive.org", color = VexoraCyan)
                            }
                        }
                    }
                }
            }
        }
    }
    }
}
