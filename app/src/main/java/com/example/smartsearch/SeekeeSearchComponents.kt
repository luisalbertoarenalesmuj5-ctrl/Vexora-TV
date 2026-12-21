package com.example.smartsearch

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.NorthWest
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.theme.VexoraViolet

/**
 * Seekee-inspired obsidian/violet/electric-blue header that expands when discovering
 * and smoothly collapses when the user starts typing a movie, series, or anime query.
 */
@Composable
internal fun SeekeeHeroHeader(
    isDiscoveryMode: Boolean,
    lastLatencyMs: Long,
    fromCache: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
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

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = VexoraViolet.copy(alpha = 0.16f),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(VexoraElectricBlue, VexoraViolet, VexoraCyan))
                ),
                modifier = Modifier.testTag("smart_search_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = VexoraCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "VEXORA SEEK",
                        style = MaterialTheme.typography.labelMedium.copy(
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
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianBg.copy(alpha = 0.72f),
                    border = BorderStroke(
                        1.dp,
                        if (fromCache) StudioSignalGreen.copy(alpha = 0.55f) else VexoraElectricBlue.copy(alpha = 0.45f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = if (fromCache) StudioSignalGreen else VexoraCyan,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (fromCache) "Caché • ${lastLatencyMs}ms" else "${lastLatencyMs}ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (fromCache) StudioSignalGreen else TextSecondary
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isDiscoveryMode,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 4.dp)
            ) {
                Text(
                    text = "Busca como Seekee",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        brush = Brush.horizontalGradient(
                            listOf(VexoraCyan, TextPrimary, VexoraViolet)
                        )
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Películas, series, anime y TV en fuentes autorizadas",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Glowing Seekee-style pill search input with submit button, clear icon,
 * optional real voice search trigger, and expandable filters toggle.
 */
@Composable
internal fun SeekeeSearchPillBar(
    query: String,
    placeholderText: String,
    hasActiveFilters: Boolean,
    showFiltersPanel: Boolean,
    voiceAvailable: Boolean,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: () -> Unit,
    onVoiceClick: () -> Unit,
    onToggleFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderBrush = if (isFocused || query.isNotEmpty()) {
        Brush.horizontalGradient(listOf(VexoraCyan, VexoraElectricBlue, VexoraViolet))
    } else {
        Brush.horizontalGradient(
            listOf(
                VexoraElectricBlue.copy(alpha = 0.72f),
                VexoraViolet.copy(alpha = 0.62f)
            )
        )
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = ObsidianBg.copy(alpha = 0.92f),
            border = BorderStroke(if (isFocused) 1.6.dp else 1.2.dp, borderBrush),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    interactionSource = interactionSource,
                    placeholder = {
                        Text(
                            text = placeholderText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = TextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = VexoraCyan
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { onQueryChange("") },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("search_clear_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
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
                                        tint = VexoraCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitQuery() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = VexoraCyan
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_input_field")
                )

                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(VexoraElectricBlue, VexoraViolet))
                        )
                        .tvFocusHighlight(CircleShape)
                        .clickable(onClick = onSubmitQuery)
                        .testTag("seekee_search_submit_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Buscar ahora",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (showFiltersPanel || hasActiveFilters) {
                VexoraElectricBlue.copy(alpha = 0.24f)
            } else {
                ObsidianBg.copy(alpha = 0.85f)
            },
            border = BorderStroke(
                1.dp,
                if (showFiltersPanel || hasActiveFilters) VexoraCyan else DividerSubtle
            )
        ) {
            IconButton(
                onClick = onToggleFilters,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .tvFocusHighlight(RoundedCornerShape(16.dp))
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

internal const val GOOGLE_HOME_ES_URL = "https://www.google.com/?hl=es"
internal const val NETFLIX_HOME_URL = "https://www.netflix.com/"

/**
 * Builds a clean official Google Search URL in Spanish (stripping transient session tokens)
 * tailored to Movies, Series, or Anime when the user searches from VEXORA SEEK.
 */
internal fun buildGoogleSearchUrl(
    query: String,
    mediaType: SmartMediaType
): String {
    val clean = query.trim()
    if (clean.isEmpty()) return GOOGLE_HOME_ES_URL
    val lower = clean.lowercase()
    val suffix = when (mediaType) {
        SmartMediaType.MOVIE -> if (lower.contains("pelicula") || lower.contains("película")) "" else " película"
        SmartMediaType.SERIES -> if (lower.contains("serie")) "" else " serie"
        SmartMediaType.ANIME -> if (lower.contains("anime")) "" else " anime"
        SmartMediaType.ALL -> ""
    }
    val encoded = URLEncoder.encode(clean + suffix, StandardCharsets.UTF_8.name())
    return "https://www.google.com/search?hl=es&q=$encoded"
}

/**
 * Builds an official Netflix web search URL so users can look up movies/series
 * inside VEXORA TV's built-in HTTPS browser.
 */
internal fun buildNetflixSearchUrl(query: String): String {
    val clean = query.trim()
    if (clean.isEmpty()) return NETFLIX_HOME_URL
    val encoded = URLEncoder.encode(clean, StandardCharsets.UTF_8.name())
    return "https://www.netflix.com/search?q=$encoded"
}

/**
 * Builds a clean Spanish Google "dónde ver" streaming availability query.
 */
internal fun buildWhereToWatchSearchUrl(
    query: String,
    year: Int = 0
): String {
    val clean = query.trim()
    if (clean.isEmpty()) return GOOGLE_HOME_ES_URL
    val terms = buildString {
        append(clean)
        if (year in 1900..2100) append(" $year")
        append(" dónde ver streaming")
    }
    val encoded = URLEncoder.encode(terms, StandardCharsets.UTF_8.name())
    return "https://www.google.com/search?hl=es&q=$encoded"
}

/**
 * Seekee-style rounded icon shortcut row for jumping directly into
 * Movies, Series, Anime, Live TV, or Google Search (ES) while preserving all smart_type_* tags.
 */
@Composable
internal fun SeekeeQuickShortcutTiles(
    activeScope: SearchContentScope,
    activeMediaType: SmartMediaType,
    liveChannelCount: Int,
    onSelectScope: (SearchContentScope) -> Unit,
    onSelectMediaType: (SmartMediaType) -> Unit,
    onOpenGoogleSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showLiveOnly = activeScope == SearchContentScope.LIVE_TV
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_type_row")
    ) {
        items(SmartMediaType.entries, key = { "mt_${it.name}" }) { mt ->
            val selected = !showLiveOnly && activeMediaType == mt
            val accent = when (mt) {
                SmartMediaType.ALL -> VexoraCyan
                SmartMediaType.MOVIE -> VexoraElectricBlue
                SmartMediaType.SERIES -> VexoraViolet
                SmartMediaType.ANIME -> StudioSignalGreen
            }
            val icon = when (mt) {
                SmartMediaType.ALL -> Icons.Filled.AutoAwesome
                SmartMediaType.MOVIE -> Icons.Filled.Movie
                SmartMediaType.SERIES -> Icons.Filled.Tv
                SmartMediaType.ANIME -> Icons.Filled.PlayArrow
            }
            SeekeeShortcutTile(
                label = mt.labelEs,
                icon = icon,
                accentColor = accent,
                selected = selected,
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
            SeekeeShortcutTile(
                label = "TV ($liveChannelCount)",
                icon = Icons.Filled.LiveTv,
                accentColor = VexoraAmber,
                selected = showLiveOnly,
                onClick = { onSelectScope(SearchContentScope.LIVE_TV) },
                testTag = "search_scope_live_tv"
            )
        }
        item(key = "mt_google_web") {
            SeekeeShortcutTile(
                label = "Google",
                icon = Icons.Filled.Public,
                accentColor = VexoraCyan,
                selected = false,
                onClick = onOpenGoogleSearch,
                testTag = "seekee_google_shortcut_tile"
            )
        }
    }
}

@Composable
private fun SeekeeShortcutTile(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.24f) else ObsidianBg.copy(alpha = 0.72f),
        label = "seekee_tile_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor else DividerSubtle,
        label = "seekee_tile_border"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .tvFocusHighlight(RoundedCornerShape(16.dp))
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accentColor.copy(alpha = if (selected) 0.34f else 0.16f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) TextPrimary else accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) TextPrimary else TextSecondary,
                maxLines = 1
            )
        }
    }
}

/**
 * Vertical Seekee-style autocomplete card shown while typing a query, allowing
 * one-tap search submission, filling the suggestion, or searching Google (ES).
 */
@Composable
internal fun SeekeeInstantAutocompleteCard(
    query: String,
    mediaType: SmartMediaType,
    suggestions: List<SmartSearchSuggestion>,
    onSubmitSuggestion: (String) -> Unit,
    onFillSuggestion: (String) -> Unit,
    onOpenGoogleSearch: () -> Unit,
    onOpenNetflixSearch: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurfaceElevated.copy(alpha = 0.96f),
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(
                listOf(VexoraElectricBlue.copy(alpha = 0.55f), VexoraViolet.copy(alpha = 0.55f))
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("smart_suggestions_strip")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            suggestions.take(5).forEachIndexed { idx, suggestion ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { onSubmitSuggestion(suggestion.query) }
                        .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                        .testTag("smart_suggestion_${suggestion.query.lowercase().replace(" ", "_")}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = when {
                            suggestion.isRecent -> Icons.Filled.History
                            suggestion.mediaType == SmartMediaType.MOVIE -> Icons.Filled.Movie
                            suggestion.mediaType == SmartMediaType.SERIES -> Icons.Filled.Tv
                            else -> Icons.Filled.AutoAwesome
                        },
                        contentDescription = null,
                        tint = if (suggestion.isRecent) VexoraAmber else VexoraCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = suggestion.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (suggestion.subtitle.isNotBlank()) {
                            Text(
                                text = suggestion.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = { onFillSuggestion(suggestion.query) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NorthWest,
                            contentDescription = "Usar sugerencia",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                HorizontalDivider(
                    color = DividerSubtle.copy(alpha = 0.55f),
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }

            // Direct in-app Web Search (ES) action row inside autocomplete dropdown
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenGoogleSearch)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("seekee_google_search_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Public,
                    contentDescription = null,
                    tint = VexoraCyan,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (query.isBlank()) {
                            "Buscar en la web dentro de la app"
                        } else {
                            "Buscar \"$query\" aquí en la app"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = VexoraCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when (mediaType) {
                            SmartMediaType.MOVIE -> "Navegador integrado • filtro película"
                            SmartMediaType.SERIES -> "Navegador integrado • filtro serie"
                            SmartMediaType.ANIME -> "Navegador integrado • filtro anime"
                            SmartMediaType.ALL -> "Navegador integrado • sin salir de VEXORA"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir en navegador integrado",
                    tint = VexoraCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (onOpenNetflixSearch != null) {
                HorizontalDivider(
                    color = DividerSubtle.copy(alpha = 0.55f),
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenNetflixSearch)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("seekee_netflix_search_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = com.example.ui.theme.VexoraLiveRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (query.isBlank()) {
                                "Abrir Netflix oficial en la app"
                            } else {
                                "Buscar \"$query\" en Netflix"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "netflix.com • navegador integrado seguro",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Buscar en Netflix",
                        tint = com.example.ui.theme.VexoraLiveRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact card to launch the current movie/series query in the integrated in-app browser
 * (official Netflix search or Google ES "dónde ver").
 */
@Composable
internal fun SeekeeGoogleSearchBanner(
    query: String,
    mediaType: SmartMediaType,
    onOpenGoogleSearch: () -> Unit,
    onOpenNetflixSearch: (() -> Unit)? = null,
    onOpenInAppUrl: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(VexoraElectricBlue.copy(alpha = 0.65f), VexoraCyan.copy(alpha = 0.55f)))
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("seekee_google_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(VexoraElectricBlue.copy(alpha = 0.22f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = null,
                        tint = VexoraCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (query.isBlank()) "Buscar dónde ver (ES)" else "Buscar \"$query\" en la web",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when (mediaType) {
                            SmartMediaType.MOVIE -> "Encuentra dónde verla en plataformas oficiales dentro de la app"
                            SmartMediaType.SERIES -> "Explora series oficiales dentro de la app"
                            SmartMediaType.ANIME -> "Explora anime oficial en Crunchyroll o la web"
                            SmartMediaType.ALL -> "Navegador integrado seguro dentro de la app"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenGoogleSearch,
                    border = BorderStroke(1.dp, VexoraCyan),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .tvFocusHighlight(RoundedCornerShape(12.dp))
                        .testTag("seekee_google_banner_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = VexoraCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Dónde ver", color = VexoraCyan, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                if (onOpenNetflixSearch != null) {
                    OutlinedButton(
                        onClick = onOpenNetflixSearch,
                        border = BorderStroke(1.dp, com.example.ui.theme.VexoraLiveRed.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .tvFocusHighlight(RoundedCornerShape(12.dp))
                            .testTag("seekee_netflix_banner_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = com.example.ui.theme.VexoraLiveRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Netflix", color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
            if (onOpenInAppUrl != null) {
                SeekeeFreePlatformChipsRow(
                    query = query,
                    onOpenPlatformUrl = onOpenInAppUrl
                )
            }
        }
    }
}

/**
 * Horizontal Seekee-style vertical poster carousel for discovering Movies or Series quickly.
 */
@Composable
internal fun SeekeePosterCarouselSection(
    title: String,
    accentColor: Color,
    items: List<SmartSearchItem>,
    onSeeAll: () -> Unit,
    onOpenItem: (SmartSearchItem) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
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
                        .background(accentColor)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            TextButton(
                onClick = onSeeAll,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Ver todo", color = accentColor, fontWeight = FontWeight.SemiBold)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { "seek_car_${testTag}_${it.id}" }) { item ->
                SeekeePosterTile(
                    item = item,
                    accentColor = accentColor,
                    onClick = { onOpenItem(item) }
                )
            }
        }
    }
}

@Composable
private fun SeekeePosterTile(
    item: SmartSearchItem,
    accentColor: Color,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .width(126.dp)
            .tvFocusHighlight(RoundedCornerShape(16.dp))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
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
                            .size(320, 480)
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
                                listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.90f)
                                )
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(bottomEnd = 10.dp),
                    color = if (item.hasPlayableSource) {
                        StudioSignalGreen.copy(alpha = 0.88f)
                    } else {
                        ObsidianBg.copy(alpha = 0.82f)
                    },
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = if (item.hasPlayableSource) "HD" else "FICHA",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        ),
                        color = if (item.hasPlayableSource) ObsidianBg else VexoraAmber,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 7.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = VexoraAmber,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = item.ratingLabel.ifBlank { if (item.year > 0) item.year.toString() else "HD" },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        if (item.year > 0) append(item.year)
                        if (item.mediaType != SmartMediaType.MOVIE && item.seasonsCount > 0) {
                            if (isNotEmpty()) append(" • ")
                            append("${item.seasonsCount} temp.")
                        } else if (item.genres.isNotEmpty()) {
                            if (isNotEmpty()) append(" • ")
                            append(item.genres.first())
                        }
                    }.ifBlank { item.mediaType.labelEs },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
