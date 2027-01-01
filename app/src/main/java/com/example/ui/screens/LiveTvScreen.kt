package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Whatshot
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.example.data.ChannelLogoResolver
import com.example.data.EpgAndSportsCatalog
import com.example.model.ChannelCategory
import com.example.model.FootballLeagueFilter
import com.example.model.TvChannel
import com.example.ui.ImportPlaylistUiState
import com.example.ui.VexoraUiState
import com.example.ui.components.ChannelCard
import com.example.ui.components.ChannelLogoBadge
import com.example.ui.components.LivePulseBadge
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

private enum class HorrorSubFilter(val labelEs: String) {
    ALL("Todo Terror"),
    SPANISH("En Español"),
    GORE_ZOMBIES("Gore y Zombis"),
    SUSPENSE_CRIME("Suspenso y Crimen")
}

private enum class SeriesSubFilter(val labelEs: String) {
    ALL("Todas"),
    SPANISH("En Español"),
    ACTION_CRIME("Acción y Crimen"),
    SCIFI_RETRO("Sci-Fi y Retro")
}

private val LATAM_ESPN_CODES = setOf("ar", "co", "mx", "pe", "cl", "gt")

private fun chMatchesAny(ch: TvChannel, vararg tokens: String): Boolean {
    for (token in tokens) {
        if (ch.name.contains(token, ignoreCase = true) ||
            ch.currentProgram.contains(token, ignoreCase = true) ||
            ch.language.contains(token, ignoreCase = true)
        ) {
            return true
        }
    }
    return false
}

private enum class UsaSubFilter(val labelEs: String) {
    ALL("Todo EE. UU."),
    SPORTS("Deportes y MLS"),
    HORROR_MOVIES("Cine y Terror"),
    SERIES_NEWS("Series y Noticias")
}

private enum class EspnSubFilter(val labelEs: String) {
    ALL("Todo ESPN"),
    LATAM_ES("Deportes / LATAM"),
    USA_OCHO("EE. UU. / Ocho")
}

@Composable
fun LiveTvScreen(
    uiState: VexoraUiState,
    userEmail: String?,
    userPhotoUrl: String?,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onSelectCategory: (ChannelCategory) -> Unit,
    onSelectLeague: (FootballLeagueFilter) -> Unit = {},
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (TvChannel) -> Unit,
    onLoadPublicChannels: () -> Unit,
    onCleanDeadChannels: () -> Unit = {},
    onLoadHorrorSeriesIptv: () -> Unit = {},
    onLoadSportsIptv: () -> Unit = {},
    onLoadLaLigaChampionsIptv: () -> Unit = onLoadSportsIptv,
    onLoadEspnProIptv: () -> Unit = onLoadSportsIptv,
    onCountryClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var horrorSubFilter by remember { mutableStateOf(HorrorSubFilter.ALL) }
    var seriesSubFilter by remember { mutableStateOf(SeriesSubFilter.ALL) }
    var usaSubFilter by remember { mutableStateOf(UsaSubFilter.ALL) }
    var espnSubFilter by remember { mutableStateOf(EspnSubFilter.ALL) }
    var showEpgGuide by remember { mutableStateOf(false) }
    var epgSearchQuery by remember { mutableStateOf("") }
    val isSyncing = uiState.importState is ImportPlaylistUiState.Loading
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val showScrollToTop by remember {
        derivedStateOf { gridState.firstVisibleItemIndex >= 2 }
    }

    LaunchedEffect(uiState.selectedCategory) {
        if (gridState.firstVisibleItemIndex > 1) {
            gridState.scrollToItem(0)
        }
    }

    val channels = remember(
        uiState.selectedCategory,
        uiState.filteredChannels,
        usaSubFilter,
        horrorSubFilter,
        seriesSubFilter,
        espnSubFilter
    ) {
        val source = uiState.filteredChannels
        val filtered = when (uiState.selectedCategory) {
            ChannelCategory.USA_IPTV -> when (usaSubFilter) {
                UsaSubFilter.ALL -> source
                UsaSubFilter.SPORTS -> source.filter { ch ->
                    ch.category == ChannelCategory.SPORTS ||
                        chMatchesAny(ch, "golazo", "acc", "fifa", "bein", "mls", "sport", "stadium")
                }
                UsaSubFilter.HORROR_MOVIES -> source.filter { ch ->
                    ch.category == ChannelCategory.HORROR ||
                        ch.category == ChannelCategory.MOVIES ||
                        chMatchesAny(ch, "horror", "terror", "movie", "cine", "cinema", "fright", "scream")
                }
                UsaSubFilter.SERIES_NEWS -> source.filter { ch ->
                    ch.category == ChannelCategory.SERIES ||
                        ch.category == ChannelCategory.NEWS ||
                        ch.category == ChannelCategory.DOCUMENTARY ||
                        chMatchesAny(ch, "news", "noticia", "series", "pbs", "nasa")
                }
            }
            ChannelCategory.HORROR -> when (horrorSubFilter) {
                HorrorSubFilter.ALL -> source
                HorrorSubFilter.SPANISH -> source.filter { ch ->
                    chMatchesAny(ch, "español") ||
                        ch.country.contains("latam", ignoreCase = true) ||
                        ch.country.contains("españa", ignoreCase = true)
                }
                HorrorSubFilter.GORE_ZOMBIES -> source.filter { ch ->
                    chMatchesAny(ch, "gore", "zombi", "ultratumba", "xtrema", "scream", "fright")
                }
                HorrorSubFilter.SUSPENSE_CRIME -> source.filter { ch ->
                    chMatchesAny(ch, "suspens", "crimen", "psycho", "thriller", "mister", "haunt")
                }
            }
            ChannelCategory.SERIES -> when (seriesSubFilter) {
                SeriesSubFilter.ALL -> source
                SeriesSubFilter.SPANISH -> source.filter { ch ->
                    chMatchesAny(ch, "español") || ch.country.contains("españa", ignoreCase = true)
                }
                SeriesSubFilter.ACTION_CRIME -> source.filter { ch ->
                    chMatchesAny(ch, "acción", "accion", "crimen", "mister", "midsomer", "comisario")
                }
                SeriesSubFilter.SCIFI_RETRO -> source.filter { ch ->
                    chMatchesAny(ch, "sci-fi", "scifi", "retro", "andromeda", "k-drama", "clásic", "classic")
                }
            }
            ChannelCategory.ESPN_PRO -> when (espnSubFilter) {
                EspnSubFilter.ALL -> source
                EspnSubFilter.LATAM_ES -> source.filter { ch ->
                    ch.countryCode in LATAM_ESPN_CODES ||
                        chMatchesAny(ch, "deportes", "español", "espanol", "latam")
                }
                EspnSubFilter.USA_OCHO -> source.filter { ch ->
                    ch.countryCode == "us" ||
                        chMatchesAny(ch, "ocho", "espn8", "espn 2", "espn2", "ee. uu.", "estados unidos")
                }
            }
            else -> source
        }
        if (filtered.size <= 1 || uiState.selectedCategory == ChannelCategory.ALL || filtered.size > 2_500) {
            filtered
        } else {
            filtered.distinctBy { it.id }
        }
    }

    val activeRegionText = when (uiState.selectedCategory) {
        ChannelCategory.GUATEMALA_IPTV -> "Guatemala Exclusivo"
        ChannelCategory.LIGA_GUATEMALA -> "Liga Guatemala"
        ChannelCategory.USA_IPTV -> "EE. UU. Exclusivo"
        ChannelCategory.ESPN_PRO -> "ESPN Señal PRO"
        ChannelCategory.SPANISH_LEAGUE -> "Liga Española"
        ChannelCategory.CHAMPIONS_LEAGUE -> "Champions y Europa"
        else -> uiState.selectedCountry.labelEs
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("live_tv_screen")
    ) {
        VexoraAmbientGlowBackdrop(
            primaryGlow = VexoraCyan,
            secondaryGlow = VexoraAmber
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

        if (uiState.isLoadingCountry) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = VexoraCyan,
                trackColor = ObsidianSurfaceElevated
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val columns = when {
                maxWidth >= 900.dp -> 3
                maxWidth >= 560.dp -> 2
                else -> 1
            }

            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .testTag("live_tv_feed_grid")
            ) {
                item(key = "livetv_header_pro_ultra", span = { GridItemSpan(maxLineSpan) }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            shape = RoundedCornerShape(16.dp),
            color = ObsidianSurfaceElevated,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(VexoraCyan.copy(alpha = 0.55f), DividerSubtle, VexoraAmber.copy(alpha = 0.4f))
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                VexoraCyan.copy(alpha = 0.12f),
                                ObsidianSurfaceElevated
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexoraCyan.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.LiveTv,
                                contentDescription = null,
                                tint = VexoraCyan,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Centro de Emisión PRO ULTRA",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "IPTV global verificado • ${uiState.channels.size} canales activos",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onLoadPublicChannels,
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("load_public_channels_button")
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = ObsidianBg
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = null,
                                tint = ObsidianBg,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSyncing) "Verificando…" else "Sync IPTV Global",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onCleanDeadChannels,
                        enabled = !isSyncing,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clean_dead_channels_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CleaningServices,
                            contentDescription = "Limpiar canales caídos",
                            tint = VexoraAmber,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Limpiar caídos",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = VexoraAmber,
                            maxLines = 1
                        )
                    }
                }
                val currentImport = uiState.importState
                AnimatedVisibility(
                    visible = currentImport is ImportPlaylistUiState.Success || currentImport is ImportPlaylistUiState.Error,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val isError = currentImport is ImportPlaylistUiState.Error
                    val message = when (currentImport) {
                        is ImportPlaylistUiState.Success -> currentImport.message
                        is ImportPlaylistUiState.Error -> currentImport.message
                        else -> ""
                    }
                    val accent = if (isError) VexoraAmber else VexoraCyan
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("iptv_sync_status_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = message,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
                } // end item livetv_header_pro_ultra

                item(key = "livetv_header_categories", span = { GridItemSpan(maxLineSpan) }) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("category_chips_row")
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
                } // end item livetv_header_categories

                if (uiState.selectedCategory == ChannelCategory.GUATEMALA_IPTV ||
                    uiState.selectedCategory == ChannelCategory.LIGA_GUATEMALA ||
                    uiState.selectedCategory == ChannelCategory.USA_IPTV ||
                    uiState.selectedCategory == ChannelCategory.ESPN_PRO ||
                    uiState.selectedCategory == ChannelCategory.SPANISH_LEAGUE ||
                    uiState.selectedCategory == ChannelCategory.CHAMPIONS_LEAGUE ||
                    uiState.selectedCategory == ChannelCategory.SPORTS ||
                    uiState.selectedCategory == ChannelCategory.HORROR ||
                    uiState.selectedCategory == ChannelCategory.SERIES
                ) {
                    item(key = "livetv_header_category_extras", span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (uiState.selectedCategory == ChannelCategory.GUATEMALA_IPTV) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("guatemala_iptv_banner"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(VexoraCyan.copy(alpha = 0.7f), VexoraAmber.copy(alpha = 0.55f))
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VexoraCyan.copy(alpha = 0.16f),
                                    ObsidianSurfaceElevated,
                                    VexoraAmber.copy(alpha = 0.1f)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexoraCyan.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.55f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Public,
                                contentDescription = null,
                                tint = VexoraCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "IPTV Exclusivo de Guatemala • Sin mezcla",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Canales abiertos y señales de Guatemala aparte de las otras listas",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraAmber,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onLoadSportsIptv,
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("guatemala_load_iptv_button")
                    ) {
                        Text(
                            text = if (isSyncing) "Sync…" else "Sync GT",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBg,
                            maxLines = 1
                        )
                    }
                }
            }
        } else if (uiState.selectedCategory == ChannelCategory.LIGA_GUATEMALA) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("liga_guatemala_banner"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(VexoraAmber.copy(alpha = 0.72f), VexoraCyan.copy(alpha = 0.65f))
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VexoraAmber.copy(alpha = 0.16f),
                                    ObsidianSurfaceElevated,
                                    VexoraCyan.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexoraAmber.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.55f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.SportsSoccer,
                                contentDescription = null,
                                tint = VexoraAmber,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Liga Guatemala y Fútbol Chapín",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "TV Azteca Guate, selección, Centroamérica y resúmenes deportivos",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onLoadSportsIptv,
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraAmber),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("liga_gt_load_iptv_button")
                    ) {
                        Text(
                            text = if (isSyncing) "Sync…" else "Sync GT",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBg,
                            maxLines = 1
                        )
                    }
                }
            }
        } else if (uiState.selectedCategory == ChannelCategory.USA_IPTV) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(UsaSubFilter.entries) { sub ->
                    val selected = usaSubFilter == sub
                    FilterChip(
                        selected = selected,
                        onClick = { usaSubFilter = sub },
                        label = { Text(sub.labelEs) },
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
                        modifier = Modifier.testTag("usa_subfilter_${sub.name.lowercase()}")
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("usa_iptv_banner"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(VexoraViolet.copy(alpha = 0.68f), VexoraCyan.copy(alpha = 0.68f))
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VexoraViolet.copy(alpha = 0.16f),
                                    ObsidianSurfaceElevated,
                                    VexoraCyan.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexoraViolet.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.55f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Public,
                                contentDescription = null,
                                tint = VexoraCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "IPTV Exclusivo de Estados Unidos • FAST HD",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Deportes EE. UU., cine, terror y noticias en sección dedicada",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraAmber,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onLoadSportsIptv,
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("usa_load_iptv_button")
                    ) {
                        Text(
                            text = if (isSyncing) "Sync…" else "Sync US",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBg,
                            maxLines = 1
                        )
                    }
                }
            }
        } else if (uiState.selectedCategory == ChannelCategory.ESPN_PRO) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(EspnSubFilter.entries) { sub ->
                    val selected = espnSubFilter == sub
                    FilterChip(
                        selected = selected,
                        onClick = { espnSubFilter = sub },
                        label = { Text(sub.labelEs) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VexoraLiveRed,
                            selectedLabelColor = TextPrimary,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = DividerSubtle,
                            selectedBorderColor = VexoraLiveRed
                        ),
                        modifier = Modifier.testTag("espn_subfilter_${sub.name.lowercase()}")
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("espn_pro_banner"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(VexoraLiveRed.copy(alpha = 0.85f), VexoraAmber.copy(alpha = 0.72f))
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VexoraLiveRed.copy(alpha = 0.2f),
                                    ObsidianSurfaceElevated,
                                    VexoraAmber.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexoraLiveRed.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.65f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.SportsSoccer,
                                contentDescription = null,
                                tint = VexoraLiveRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Centro ESPN PRO • Señal Anti-Cortes",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Espejos automáticos, cabeceras VLC/Referer, watchdogs 6s y cambio de calidad HD",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraAmber,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onLoadEspnProIptv,
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraLiveRed),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("espn_load_iptv_button")
                    ) {
                        Text(
                            text = if (isSyncing) "Sync…" else "Sync ESPN",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        } else if (uiState.selectedCategory == ChannelCategory.SPANISH_LEAGUE) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("laliga_spain_banner"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(VexoraAmber.copy(alpha = 0.72f), VexoraLiveRed.copy(alpha = 0.65f))
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VexoraAmber.copy(alpha = 0.16f),
                                    ObsidianSurfaceElevated,
                                    VexoraLiveRed.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexoraAmber.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, VexoraAmber.copy(alpha = 0.55f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.SportsSoccer,
                                contentDescription = null,
                                tint = VexoraAmber,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Liga Española y Clubes • IPTV TDT",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Real Madrid TV, Top Barça, TV3 HD, Canal Sur, ETB 1, Teledeporte",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraAmber,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onLoadLaLigaChampionsIptv,
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraAmber),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("laliga_load_iptv_button")
                    ) {
                        Text(
                            text = if (isSyncing) "Sync…" else "Sync ES",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBg,
                            maxLines = 1
                        )
                    }
                }
            }
        } else if (uiState.selectedCategory == ChannelCategory.CHAMPIONS_LEAGUE) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("champions_iptv_banner"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(VexoraCyan.copy(alpha = 0.75f), VexoraViolet.copy(alpha = 0.75f))
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VexoraCyan.copy(alpha = 0.16f),
                                    ObsidianSurfaceElevated,
                                    VexoraViolet.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexoraCyan.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.55f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.SportsSoccer,
                                contentDescription = null,
                                tint = VexoraCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "UEFA Champions y Fútbol Europeo • IPTV",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "CBS Sports Golazo, Real Madrid TV, Top Barça, DAZN FAST y Europa",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onLoadLaLigaChampionsIptv,
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("champions_load_iptv_button")
                    ) {
                        Text(
                            text = if (isSyncing) "Sync…" else "Sync EU",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBg,
                            maxLines = 1
                        )
                    }
                }
            }
        } else if (uiState.selectedCategory == ChannelCategory.SPORTS) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FootballLeagueFilter.entries) { league ->
                    val selected = uiState.selectedLeague == league
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLeague(league) },
                        label = { Text(league.labelEs) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VexoraAmber,
                            selectedLabelColor = ObsidianBg,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = DividerSubtle,
                            selectedBorderColor = VexoraAmber
                        ),
                        modifier = Modifier.testTag("league_chip_${league.name.lowercase()}")
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("sports_leagues_banner"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(VexoraCyan.copy(alpha = 0.65f), VexoraAmber.copy(alpha = 0.65f))
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VexoraCyan.copy(alpha = 0.14f),
                                    ObsidianSurfaceElevated,
                                    VexoraAmber.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexoraCyan.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.SportsSoccer,
                                contentDescription = null,
                                tint = VexoraCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Deportes Mundial HD • LaLiga y Champions",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Lista Sports IPTV verificada • Liga Guatemala • EE. UU. • Premier • Liga MX",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraAmber,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onLoadLaLigaChampionsIptv,
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraAmber),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sports_load_iptv_button")
                    ) {
                        Text(
                            text = if (isSyncing) "Sync…" else "Sync HD",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBg,
                            maxLines = 1
                        )
                    }
                }
            }
        } else if (uiState.selectedCategory == ChannelCategory.HORROR) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HorrorSubFilter.entries) { sub ->
                    val selected = horrorSubFilter == sub
                    FilterChip(
                        selected = selected,
                        onClick = { horrorSubFilter = sub },
                        label = { Text(sub.labelEs) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VexoraLiveRed,
                            selectedLabelColor = TextPrimary,
                            containerColor = ObsidianSurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = DividerSubtle,
                            selectedBorderColor = VexoraLiveRed
                        ),
                        modifier = Modifier.testTag("horror_subfilter_${sub.name.lowercase()}")
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("horror_iptv_banner"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(VexoraLiveRed.copy(alpha = 0.72f), VexoraAmber.copy(alpha = 0.6f))
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VexoraLiveRed.copy(alpha = 0.16f),
                                    ObsidianSurfaceElevated,
                                    VexoraAmber.copy(alpha = 0.1f)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexoraLiveRed.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.55f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Whatshot,
                                contentDescription = null,
                                tint = VexoraLiveRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Cine de Terror y Suspenso 24/7 • IPTV",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Gore • Zombis • Paranormal • Crimen • En Español y HD",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraAmber,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onLoadHorrorSeriesIptv,
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraLiveRed),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("horror_load_iptv_button")
                    ) {
                        Text(
                            text = if (isSyncing) "Sync…" else "Más IPTV",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        } else if (uiState.selectedCategory == ChannelCategory.SERIES) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SeriesSubFilter.entries) { sub ->
                    val selected = seriesSubFilter == sub
                    FilterChip(
                        selected = selected,
                        onClick = { seriesSubFilter = sub },
                        label = { Text(sub.labelEs) },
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
                        modifier = Modifier.testTag("series_subfilter_${sub.name.lowercase()}")
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("series_iptv_banner"),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(VexoraCyan.copy(alpha = 0.65f), VexoraViolet.copy(alpha = 0.65f))
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    VexoraViolet.copy(alpha = 0.16f),
                                    ObsidianSurfaceElevated,
                                    VexoraCyan.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VexoraViolet.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.55f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Movie,
                                contentDescription = null,
                                tint = VexoraCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Series 24/7 en Español y HD • IPTV",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Drama • Acción • Crimen • Sci-Fi • K-Drama • Clásicos TV",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraCyan,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onLoadHorrorSeriesIptv,
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("series_load_iptv_button")
                    ) {
                        Text(
                            text = if (isSyncing) "Sync…" else "Más IPTV",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBg,
                            maxLines = 1
                        )
                    }
                }
            }
        }
                        } // end Column extras
                    } // end item livetv_header_category_extras
                }

                item(key = "livetv_header_counter_epg", span = { GridItemSpan(maxLineSpan) }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${channels.size} canales en vivo gratis • $activeRegionText",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = showEpgGuide,
                onClick = { showEpgGuide = !showEpgGuide },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                },
                label = { Text(if (showEpgGuide) "Ocultar EPG" else "Guía EPG") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = VexoraViolet,
                    selectedLabelColor = TextPrimary,
                    selectedLeadingIconColor = TextPrimary,
                    containerColor = ObsidianSurfaceElevated,
                    labelColor = VexoraCyan,
                    iconColor = VexoraCyan
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = showEpgGuide,
                    borderColor = VexoraCyan.copy(alpha = 0.45f),
                    selectedBorderColor = VexoraViolet
                ),
                modifier = Modifier.testTag("epg_toggle_button")
            )
        }
                } // end item livetv_header_counter_epg

        if (uiState.channelWatchHistory.isNotEmpty()) {
            item(key = "livetv_header_history", span = { GridItemSpan(maxLineSpan) }) {
            val recentWatched = remember(uiState.channelWatchHistory) {
                uiState.channelWatchHistory.take(8)
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("channel_history_row")
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = VexoraAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Recientes:",
                            style = MaterialTheme.typography.labelSmall,
                            color = VexoraAmber
                        )
                    }
                }
                items(recentWatched, key = { "hist_ch_${it.itemId}" }) { progress ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(1.dp, DividerSubtle),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val resolved = uiState.channels.find { it.id == progress.itemId }
                                    ?: TvChannel(
                                        id = progress.itemId,
                                        number = "HIST",
                                        name = progress.title,
                                        category = ChannelCategory.ENTERTAINMENT,
                                        country = "Historial",
                                        language = "ES",
                                        streamUrl = progress.streamUrl,
                                        currentProgram = progress.subtitle
                                    )
                                onPlayChannel(resolved)
                            }
                            .testTag("history_channel_chip_${progress.itemId}")
                    ) {
                        Text(
                            text = progress.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            }
        }

        if (showEpgGuide && channels.isNotEmpty()) {
            item(key = "livetv_header_epg_panel", span = { GridItemSpan(maxLineSpan) }) {
            val epgEntries = remember(channels, epgSearchQuery) {
                EpgAndSportsCatalog.buildCategoryEpgGrid(
                    channels = channels,
                    query = epgSearchQuery,
                    limit = 80
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
                    .testTag("epg_panel")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Guía horaria (${epgEntries.size} señales)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = VexoraCyan,
                        maxLines = 1
                    )
                    OutlinedTextField(
                        value = epgSearchQuery,
                        onValueChange = { epgSearchQuery = it },
                        placeholder = { Text("Filtrar canal o programa…", maxLines = 1) },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = VexoraCyan, modifier = Modifier.size(16.dp))
                        },
                        trailingIcon = {
                            if (epgSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { epgSearchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Limpiar guía", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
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
                            .testTag("epg_search_input")
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(epgEntries, key = { "epg_${it.first.id}" }) { (ch, slots) ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianSurfaceElevated,
                            border = BorderStroke(1.dp, VexoraViolet.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .width(292.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onPlayChannel(ch) }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ChannelLogoBadge(
                                        channel = ch,
                                        modifier = Modifier.size(34.dp),
                                        cornerRadius = 9.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${ch.number} • ${ChannelLogoResolver.cleanDisplayName(ch.name)}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = VexoraCyan,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = ch.category.labelEs,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VexoraAmber,
                                            maxLines = 1
                                        )
                                    }
                                    LivePulseBadge(label = "AHORA")
                                }

                                val roleTags = listOf("AHORA", "SIGUIENTE", "MÁS TARDE")
                                slots.take(3).forEachIndexed { idx, slot ->
                                    val roleTag = roleTags.getOrElse(idx) { "LUEGO" }
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = roleTag,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (slot.isLiveNow) VexoraCyan else VexoraAmber
                                            )
                                            Text(
                                                text = "${slot.timeRangeLabel} • ${slot.title}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (slot.isLiveNow) FontWeight.Bold else FontWeight.Normal
                                                ),
                                                color = if (slot.isLiveNow) TextPrimary else TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (slot.isLiveNow) {
                                            LinearProgressIndicator(
                                                progress = { slot.progressFraction },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(3.dp)
                                                    .clip(RoundedCornerShape(2.dp)),
                                                color = VexoraCyan,
                                                trackColor = ObsidianBg
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        }

        if (channels.isEmpty()) {
            item(key = "livetv_empty_channels", span = { GridItemSpan(maxLineSpan) }) {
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
                        text = "Prueba otra liga de fútbol o presiona Sync IPTV para cargar listas de Guatemala y EE. UU.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
            }
        } else {
            itemsIndexed(
                items = channels,
                key = { _, ch -> ch.id },
                contentType = { _, _ -> "channel_card" }
            ) { indexInChannels, channel ->
                val col = indexInChannels % columns
                val (startPad, endPad) = when (columns) {
                    1 -> 16.dp to 16.dp
                    2 -> if (col == 0) 16.dp to 6.dp else 6.dp to 16.dp
                    else -> when (col) {
                        0 -> 16.dp to 4.dp
                        1 -> 10.dp to 10.dp
                        else -> 4.dp to 16.dp
                    }
                }
                ChannelCard(
                    channel = channel,
                    isFavorite = uiState.favoriteIds.contains(channel.id),
                    onPlayClick = { onPlayChannel(channel) },
                    onFavoriteClick = { onToggleFavorite(channel) },
                    modifier = Modifier.padding(start = startPad, end = endPad)
                )
            }
        }
            } // end LazyVerticalGrid

            androidx.compose.animation.AnimatedVisibility(
                visible = showScrollToTop,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                SmallFloatingActionButton(
                    onClick = { scope.launch { gridState.animateScrollToItem(0) } },
                    containerColor = VexoraCyan,
                    contentColor = ObsidianBg,
                    modifier = Modifier.testTag("live_tv_scroll_top_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = "Volver arriba en TV en Vivo"
                    )
                }
            }
        }
    }
    }
}
