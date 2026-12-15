package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ChannelCategory
import com.example.model.FootballLeagueFilter
import com.example.model.SportsEventItem
import com.example.model.TvChannel
import com.example.ui.ImportPlaylistUiState
import com.example.ui.VexoraChannelIndex
import com.example.ui.VexoraUiState
import com.example.ui.components.CompactLiveChannelTile
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.VexoraAmbientGlowBackdrop
import com.example.ui.components.VexoraTopBar
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet

@Composable
fun SportsScreen(
    uiState: VexoraUiState,
    userEmail: String?,
    userPhotoUrl: String?,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onOpenChannelCategory: (ChannelCategory) -> Unit,
    onSyncSportsIptv: () -> Unit,
    onCountryClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedLeague by remember { mutableStateOf(FootballLeagueFilter.ALL) }
    val isSyncing = uiState.importState is ImportPlaylistUiState.Loading

    val filteredEvents = remember(uiState.sportsEvents, selectedLeague) {
        if (selectedLeague == FootballLeagueFilter.ALL) {
            uiState.sportsEvents
        } else {
            uiState.sportsEvents.filter {
                it.leagueFilter == selectedLeague || it.leagueFilter == FootballLeagueFilter.ALL
            }
        }
    }

    val liveSportsChannels = remember(uiState.footballLeaguesChannels, selectedLeague) {
        val pool = uiState.footballLeaguesChannels
        val matching = if (selectedLeague == FootballLeagueFilter.ALL) {
            pool
        } else {
            pool.filter { VexoraChannelIndex.matchesFootballLeague(it, selectedLeague) }
        }
        matching.ifEmpty { pool }.distinctBy { it.id }.take(24)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("sports_screen")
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

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(
                            1.2.dp,
                            Brush.horizontalGradient(listOf(VexoraViolet, VexoraCyan, VexoraAmber))
                        )
                    ) {
                        Row(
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = VexoraCyan.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.55f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.SportsSoccer,
                                        contentDescription = null,
                                        tint = VexoraCyan,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Centro Deportivo Vexora TV",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Fútbol en vivo • Calendario • Próximos encuentros • ${uiState.footballLeaguesChannels.size} señales",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VexoraAmber,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = onSyncSportsIptv,
                                enabled = !isSyncing,
                                colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sports_sync_iptv_button")
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = ObsidianBg
                                    )
                                } else {
                                    Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(if (isSyncing) "Sync…" else "Sync", color = ObsidianBg)
                            }
                        }
                    }
                }

                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(FootballLeagueFilter.entries, key = { it.name }) { league ->
                            val selected = selectedLeague == league
                            FilterChip(
                                selected = selected,
                                onClick = { selectedLeague = league },
                                label = { Text(league.labelEs) },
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
                                modifier = Modifier.testTag("sports_league_chip_${league.name.lowercase()}")
                            )
                        }
                    }
                }

                // Quick direct category shortcuts
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            OutlinedButton(
                                onClick = { onOpenChannelCategory(ChannelCategory.ESPN_PRO) },
                                border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("sports_open_espn_pro")
                            ) {
                                Text("ESPN Señal PRO", color = TextPrimary)
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = { onOpenChannelCategory(ChannelCategory.SPANISH_LEAGUE) },
                                border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("sports_open_laliga")
                            ) {
                                Text("LaLiga España", color = TextPrimary)
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = { onOpenChannelCategory(ChannelCategory.CHAMPIONS_LEAGUE) },
                                border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("sports_open_champions")
                            ) {
                                Text("UEFA Champions", color = TextPrimary)
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = { onOpenChannelCategory(ChannelCategory.LIGA_GUATEMALA) },
                                border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("sports_open_ligagt")
                            ) {
                                Text("Liga Guatemala", color = TextPrimary)
                            }
                        }
                    }
                }

                // Live Sports Channels Rail
                if (liveSportsChannels.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Canales Deportivos En Vivo",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                LivePulseBadge(label = "${liveSportsChannels.size} SEÑALES")
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(liveSportsChannels, key = { "spch_${it.id}" }) { channel ->
                                    CompactLiveChannelTile(
                                        channel = channel,
                                        onClick = { onPlayChannel(channel) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Calendar / Fixtures / Match Guide Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = VexoraCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Calendario, Próximos Encuentros y Guía",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }

                items(filteredEvents, key = { it.id }) { event ->
                    SportsEventCard(
                        event = event,
                        onTuneClick = {
                            val directUrl = event.directStreamUrl?.takeIf { it.isNotBlank() }
                            if (directUrl != null) {
                                onPlayChannel(
                                    TvChannel(
                                        id = "sport_ev_${event.id}",
                                        number = "LIVE",
                                        name = event.title,
                                        category = event.channelCategoryHint,
                                        country = "Deportes",
                                        language = "ES",
                                        streamUrl = directUrl,
                                        currentProgram = "${event.homeTeam} vs ${event.awayTeam} • ${event.timeLabel}",
                                        isLive = event.isLiveNow
                                    )
                                )
                            } else {
                                onOpenChannelCategory(event.channelCategoryHint)
                            }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SportsEventCard(
    event: SportsEventItem,
    onTuneClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sports_event_${event.id}"),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            1.dp,
            if (event.isLiveNow) {
                Brush.horizontalGradient(listOf(VexoraLiveRed.copy(alpha = 0.7f), VexoraCyan.copy(alpha = 0.6f)))
            } else {
                Brush.horizontalGradient(listOf(VexoraViolet.copy(alpha = 0.45f), DividerSubtle))
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.competition,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = VexoraCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (event.isLiveNow) {
                    LivePulseBadge(label = event.statusLabel)
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VexoraViolet.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = event.statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = VexoraAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = "${event.homeTeam} vs ${event.awayTeam}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = TextPrimary
            )

            Text(
                text = event.scoreOrNote,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, DividerSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = VexoraAmber, modifier = Modifier.size(15.dp))
                        Text(
                            text = "${event.scheduleDateLabel} • ${event.timeLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Stadium, contentDescription = null, tint = VexoraCyan, modifier = Modifier.size(15.dp))
                        Text(
                            text = event.venue,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.LiveTv, contentDescription = null, tint = VexoraViolet, modifier = Modifier.size(15.dp))
                        Text(
                            text = "Transmisión: ${event.broadcasterLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan
                        )
                    }
                }
            }

            Button(
                onClick = onTuneClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (event.isLiveNow) VexoraCyan else VexoraViolet
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("sports_tune_${event.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = if (event.isLiveNow) ObsidianBg else TextPrimary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (!event.directStreamUrl.isNullOrBlank()) {
                        "Sintonizar En Vivo"
                    } else {
                        "Ver canales de ${event.channelCategoryHint.labelEs}"
                    },
                    color = if (event.isLiveNow) ObsidianBg else TextPrimary
                )
            }
        }
    }
}
