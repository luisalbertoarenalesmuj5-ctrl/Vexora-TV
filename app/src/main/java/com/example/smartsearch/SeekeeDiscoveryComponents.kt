package com.example.smartsearch

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.model.SearchContentScope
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

/**
 * Returns true if the input looks like a direct http(s) URL or bare domain (e.g. google.com).
 */
internal fun isDirectWebUrl(input: String): Boolean {
    val clean = input.trim()
    if (clean.isEmpty() || clean.contains(' ')) return false
    if (clean.startsWith("https://", ignoreCase = true) || clean.startsWith("http://", ignoreCase = true)) {
        return clean.length > 10
    }
    return clean.matches(Regex("^[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)+(/.*)?$"))
}

internal fun normalizeWebUrl(input: String): String {
    val clean = input.trim()
    val hasExplicitScheme = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").containsMatchIn(clean)
    return when {
        clean.startsWith("https://", ignoreCase = true) -> clean
        clean.startsWith("http://", ignoreCase = true) -> "https://" + clean.substring(7)
        hasExplicitScheme -> clean
        else -> "https://$clean"
    }
}

private val RankOrange = Color(0xFFF97316)

private val QuickExploreTags = listOf(
    "Hitchcock",
    "Kurosawa",
    "Cine Japonés",
    "Ciencia ficción",
    "Terror",
    "Noir",
    "Aventura",
    "Comedia",
    "Cine Mudo"
)

/**
 * Refined Seekee-inspired top bar with Back button, "Buscar" heading,
 * glowing VEXORA SEEK badge, optional latency pill, and filters toggle.
 */
@Composable
internal fun SeekeeMinimalTopBar(
    lastLatencyMs: Long,
    fromCache: Boolean,
    showFiltersPanel: Boolean,
    hasActiveFilters: Boolean,
    onBackClick: () -> Unit,
    onToggleFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .tvFocusHighlight(CircleShape)
                .testTag("search_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = TextPrimary
            )
        }

        Text(
            text = "Buscar",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = TextPrimary
        )

        Spacer(modifier = Modifier.width(6.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = VexoraViolet.copy(alpha = 0.2f),
            border = BorderStroke(
                1.dp,
                Brush.horizontalGradient(listOf(VexoraElectricBlue, VexoraViolet, VexoraCyan))
            ),
            modifier = Modifier.testTag("smart_search_badge")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = VexoraCyan,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "SEEK",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.9.sp
                    ),
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (lastLatencyMs > 0L) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (fromCache) StudioSignalGreen.copy(alpha = 0.45f) else DividerSubtle
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = if (fromCache) StudioSignalGreen else VexoraCyan,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "${lastLatencyMs}ms",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (fromCache) StudioSignalGreen else TextSecondary
                    )
                }
            }
        }

        Surface(
            shape = CircleShape,
            color = if (showFiltersPanel || hasActiveFilters) VexoraElectricBlue.copy(alpha = 0.2f) else Color.Transparent,
            border = if (showFiltersPanel || hasActiveFilters) BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.65f)) else null
        ) {
            IconButton(
                onClick = onToggleFilters,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .tvFocusHighlight(CircleShape)
                    .testTag("search_filters_toggle")
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = "Mostrar u ocultar filtros",
                    tint = if (showFiltersPanel || hasActiveFilters) VexoraCyan else TextSecondary
                )
            }
        }
    }
}

/**
 * Compact horizontal trending/quick-search chips to make discovery feel responsive and inviting.
 */
@Composable
internal fun SeekeeQuickExploreChips(
    onSelectTag: (String) -> Unit,
    onOpenInAppGoogle: () -> Unit,
    onOpenInAppNetflix: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("seekee_quick_explore_row")
    ) {
        if (onOpenInAppNetflix != null) {
            item(key = "quick_netflix_official") {
                Surface(
                    onClick = onOpenInAppNetflix,
                    shape = RoundedCornerShape(20.dp),
                    color = VexoraLiveRed.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .tvFocusHighlight(RoundedCornerShape(20.dp))
                        .testTag("seekee_quick_netflix_chip")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(16.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(VexoraLiveRed)
                        ) {
                            Text(
                                text = "N",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                ),
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Netflix",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        item(key = "quick_web_es") {
            Surface(
                onClick = onOpenInAppGoogle,
                shape = RoundedCornerShape(20.dp),
                color = VexoraElectricBlue.copy(alpha = 0.16f),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(VexoraCyan.copy(alpha = 0.7f), VexoraElectricBlue.copy(alpha = 0.7f)))
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .tvFocusHighlight(RoundedCornerShape(20.dp))
                    .testTag("seekee_quick_web_chip")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = null,
                        tint = VexoraCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Web ES",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }
        items(QuickExploreTags, key = { "qtag_$it" }) { tag ->
            Surface(
                onClick = { onSelectTag(tag) },
                shape = RoundedCornerShape(20.dp),
                color = ObsidianSurfaceElevated,
                border = BorderStroke(1.dp, DividerSubtle.copy(alpha = 0.8f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .tvFocusHighlight(RoundedCornerShape(20.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = VexoraViolet,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Polished Search History block ("Historial" + "Historial completo >") inside a sleek subtle card.
 */
@Composable
internal fun SeekeeHistorySection(
    recentQueries: List<String>,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSelectQuery: (String) -> Unit,
    onRemoveQuery: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (recentQueries.isEmpty()) return
    val visibleItems = if (expanded) recentQueries else recentQueries.take(3)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("seekee_history_section"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Historial",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (expanded) {
                    TextButton(
                        onClick = onClearAll,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("seekee_history_clear_all")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = null,
                            tint = VexoraAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Borrar", color = VexoraAmber, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleExpanded)
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("seekee_history_toggle")
                ) {
                    Text(
                        text = if (expanded) "Mostrar menos" else "Ver todo",
                        style = MaterialTheme.typography.labelLarge,
                        color = VexoraCyan
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = VexoraCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ObsidianSurface.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, DividerSubtle.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                visibleItems.forEachIndexed { idx, query ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectQuery(query) }
                            .padding(start = 14.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = VexoraViolet.copy(alpha = 0.85f),
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = query,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = TextPrimary.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onRemoveQuery(query) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("seekee_history_remove_${query.lowercase().replace(" ", "_")}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Quitar $query del historial",
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (idx < visibleItems.lastIndex) {
                        HorizontalDivider(
                            color = DividerSubtle.copy(alpha = 0.4f),
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Underline tabs row preserving smart_type_row and smart_type_* tags.
 */
@Composable
internal fun SeekeeRankingTabsRow(
    activeScope: SearchContentScope,
    activeMediaType: SmartMediaType,
    liveChannelCount: Int,
    onSelectScope: (SearchContentScope) -> Unit,
    onSelectMediaType: (SmartMediaType) -> Unit,
    modifier: Modifier = Modifier
) {
    val showLiveOnly = activeScope == SearchContentScope.LIVE_TV
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_type_row")
    ) {
        items(SmartMediaType.entries, key = { "mt_${it.name}" }) { mt ->
            val selected = !showLiveOnly && activeMediaType == mt
            val label = when (mt) {
                SmartMediaType.ALL -> "Para ti"
                SmartMediaType.MOVIE -> "Películas"
                SmartMediaType.SERIES -> "Series"
                SmartMediaType.ANIME -> "Anime"
            }
            SeekeeUnderlineTab(
                label = label,
                selected = selected,
                accentColor = when (mt) {
                    SmartMediaType.MOVIE -> VexoraElectricBlue
                    SmartMediaType.SERIES -> VexoraViolet
                    SmartMediaType.ANIME -> VexoraCyan
                    SmartMediaType.ALL -> VexoraCyan
                },
                onClick = {
                    val mappedScope = when (mt) {
                        SmartMediaType.ALL -> SearchContentScope.ALL
                        SmartMediaType.MOVIE -> SearchContentScope.MOVIES
                        SmartMediaType.SERIES -> SearchContentScope.SERIES
                        SmartMediaType.ANIME -> SearchContentScope.SERIES
                    }
                    onSelectScope(mappedScope)
                    onSelectMediaType(mt)
                },
                testTag = "smart_type_${mt.name.lowercase()}"
            )
        }
        item(key = "mt_live_tv") {
            SeekeeUnderlineTab(
                label = "TV ($liveChannelCount)",
                selected = showLiveOnly,
                accentColor = VexoraAmber,
                onClick = { onSelectScope(SearchContentScope.LIVE_TV) },
                testTag = "search_scope_live_tv"
            )
        }
    }
}

@Composable
private fun SeekeeUnderlineTab(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val textColor by animateColorAsState(
        targetValue = if (selected) TextPrimary else TextMuted,
        label = "seekee_tab_color"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
            ),
            color = textColor,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 30.dp else 0.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (selected) accentColor else Color.Transparent)
        )
    }
}

/**
 * Premium Seekee-inspired "Ranking popular" card featuring glowing gradient border,
 * clean underline tabs, and sharply framed ranked poster rows.
 */
@Composable
internal fun SeekeeRankingPopularCard(
    items: List<SmartSearchItem>,
    activeScope: SearchContentScope,
    activeMediaType: SmartMediaType,
    liveChannelCount: Int,
    onSelectScope: (SearchContentScope) -> Unit,
    onSelectMediaType: (SmartMediaType) -> Unit,
    onOpenItem: (SmartSearchItem) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.verticalGradient(listOf(VexoraCyan, VexoraViolet))
                        )
                )
                Text(
                    text = "Ranking popular",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onSeeAll)
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .testTag("seekee_ranking_see_all")
            ) {
                Text(
                    text = "Ver Todo",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = VexoraCyan
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = VexoraCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            border = BorderStroke(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        VexoraCyan.copy(alpha = 0.34f),
                        VexoraViolet.copy(alpha = 0.24f),
                        DividerSubtle.copy(alpha = 0.45f)
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianSurfaceElevated.copy(alpha = 0.96f),
                            ObsidianSurface.copy(alpha = 0.94f)
                        )
                    )
                )
                .testTag("seekee_ranking_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SeekeeRankingTabsRow(
                    activeScope = activeScope,
                    activeMediaType = activeMediaType,
                    liveChannelCount = liveChannelCount,
                    onSelectScope = onSelectScope,
                    onSelectMediaType = onSelectMediaType
                )

                val rankedItems = items.take(8)
                if (rankedItems.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rankedItems.forEachIndexed { index, item ->
                            SeekeeRankedItemRow(
                                rank = index + 1,
                                item = item,
                                onClick = { onOpenItem(item) }
                            )
                            if (index < rankedItems.lastIndex) {
                                HorizontalDivider(
                                    color = DividerSubtle.copy(alpha = 0.28f),
                                    modifier = Modifier.padding(start = 74.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun SeekeeRankedItemRow(
    rank: Int,
    item: SmartSearchItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val badgeColor = when (rank) {
        1 -> VexoraLiveRed
        2 -> RankOrange
        3 -> VexoraAmber
        4 -> VexoraElectricBlue
        else -> VexoraViolet
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tvFocusHighlight(RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("seekee_rank_item_$rank"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Poster with luminous thin frame & crisp rank badge
        Box(
            modifier = Modifier
                .width(62.dp)
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianSurface)
        ) {
            Image(
                painter = painterResource(id = item.fallbackResId),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (!item.posterUrl.isNullOrBlank()) {
                val req = remember(item.posterUrl, context) {
                    ImageRequest.Builder(context)
                        .data(item.posterUrl)
                        .size(200, 266)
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
                            listOf(Color.Transparent, Color.Transparent, ObsidianBg.copy(alpha = 0.55f))
                        )
                    )
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(24.dp)
                    .clip(RoundedCornerShape(bottomEnd = 10.dp))
                    .background(badgeColor)
            ) {
                Text(
                    text = rank.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    ),
                    color = if (rank == 3) ObsidianBg else Color.White
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val metaParts = buildList {
                if (item.year > 0) add(item.year.toString())
                if (item.ratingLabel.isNotBlank()) add(item.ratingLabel)
                addAll(item.genres.take(2))
            }
            if (metaParts.isNotEmpty()) {
                Text(
                    text = metaParts.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (item.mediaType) {
                        SmartMediaType.MOVIE -> VexoraElectricBlue.copy(alpha = 0.18f)
                        SmartMediaType.SERIES -> VexoraViolet.copy(alpha = 0.2f)
                        SmartMediaType.ANIME -> VexoraCyan.copy(alpha = 0.18f)
                        SmartMediaType.ALL -> ObsidianSurfaceElevated
                    }
                ) {
                    Text(
                        text = when (item.mediaType) {
                            SmartMediaType.MOVIE -> "Película"
                            SmartMediaType.SERIES -> "Serie TV"
                            SmartMediaType.ANIME -> "Anime"
                            SmartMediaType.ALL -> "Título"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = when (item.mediaType) {
                            SmartMediaType.MOVIE -> VexoraElectricBlue
                            SmartMediaType.SERIES -> VexoraViolet
                            SmartMediaType.ANIME -> VexoraCyan
                            SmartMediaType.ALL -> TextSecondary
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                if (item.hasPlayableSource) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(StudioSignalGreen)
                        )
                        Text(
                            text = "Disponible",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = StudioSignalGreen
                        )
                    }
                } else if (item.seasonsCount > 0 && item.mediaType != SmartMediaType.MOVIE) {
                    Text(
                        text = "${item.seasonsCount} temp.",
                        style = MaterialTheme.typography.labelSmall,
                        color = VexoraCyan
                    )
                }
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextMuted.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
        )
    }
}

/**
 * Clean, modern floating pill search dock with NO ugly raw URL bar:
 * Input ("Buscar película, serie o URL…") + Clear/Mic + in-app "Web" globe trigger +
 * gradient "Buscar" / "Ir" button pinned above IME/navigation bars.
 */
@Composable
internal fun SeekeeBottomSearchDock(
    query: String,
    placeholderText: String,
    voiceAvailable: Boolean,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onOpenInAppWebClick: () -> Unit,
    onVoiceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val directUrl = remember(query) { isDirectWebUrl(query) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.92f), ObsidianBg)
                )
            )
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = ObsidianSurfaceElevated.copy(alpha = 0.98f),
            border = BorderStroke(
                width = if (isFocused || directUrl) 1.5.dp else 1.1.dp,
                brush = Brush.horizontalGradient(
                    if (isFocused || directUrl) {
                        listOf(VexoraCyan, VexoraElectricBlue, VexoraViolet)
                    } else {
                        listOf(VexoraElectricBlue.copy(alpha = 0.55f), VexoraViolet.copy(alpha = 0.5f))
                    }
                )
            ),
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Compact in-app browser globe trigger (opens Google ES INSIDE the app)
                IconButton(
                    onClick = onOpenInAppWebClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .tvFocusHighlight(CircleShape)
                        .testTag("seekee_google_shortcut_tile")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(VexoraElectricBlue.copy(alpha = 0.18f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = "Abrir buscador web dentro de la app",
                            tint = VexoraCyan,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholderText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        interactionSource = interactionSource,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                        cursorBrush = SolidColor(VexoraCyan),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input_field")
                    )
                }

                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("search_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Limpiar búsqueda",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else if (voiceAvailable) {
                    IconButton(
                        onClick = onVoiceClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("seekee_voice_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Buscar por voz",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Gradient Search / Go pill button
                Surface(
                    onClick = onSubmit,
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(listOf(VexoraElectricBlue, VexoraViolet))
                        )
                        .tvFocusHighlight(RoundedCornerShape(24.dp))
                        .testTag("seekee_search_submit_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = if (directUrl) Icons.Filled.Public else Icons.Filled.Search,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (directUrl) "Ir" else "Buscar",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
