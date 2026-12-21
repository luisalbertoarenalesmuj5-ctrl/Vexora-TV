package com.example.smartsearch

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.tvFocusHighlight
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StudioSignalGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

internal const val PLUTO_TV_HOME_URL = "https://pluto.tv/es"
internal const val PLEX_FREE_HOME_URL = "https://watch.plex.tv"
internal const val CRUNCHYROLL_HOME_URL = "https://www.crunchyroll.com/es/"
internal const val YOUTUBE_FREE_MOVIES_HOME_URL =
    "https://www.youtube.com/results?search_query=peliculas+completas+gratis+oficiales+espa%C3%B1ol"

private val CrunchyrollOrange = Color(0xFFFF6D00)

internal fun buildPlutoTvUrl(): String = PLUTO_TV_HOME_URL

internal fun buildPlexFreeSearchUrl(query: String): String {
    val clean = query.trim()
    if (clean.isEmpty()) return PLEX_FREE_HOME_URL
    val encoded = URLEncoder.encode(clean, StandardCharsets.UTF_8.name())
    return "https://watch.plex.tv/search?query=$encoded"
}

internal fun buildYouTubeFreeMoviesSearchUrl(query: String): String {
    val clean = query.trim()
    if (clean.isEmpty()) return YOUTUBE_FREE_MOVIES_HOME_URL
    val encoded = URLEncoder.encode(
        "$clean película completa gratis oficial español",
        StandardCharsets.UTF_8.name()
    )
    return "https://www.youtube.com/results?search_query=$encoded"
}

internal fun buildCrunchyrollSearchUrl(query: String): String {
    val clean = query.trim()
    if (clean.isEmpty()) return CRUNCHYROLL_HOME_URL
    val encoded = URLEncoder.encode(clean, StandardCharsets.UTF_8.name())
    return "https://www.crunchyroll.com/es/search?q=$encoded"
}

internal enum class OfficialFreePlatform(
    val id: String,
    val title: String,
    val subtitle: String,
    val chipLabel: String,
    val accent: Color,
    val icon: ImageVector,
    val urlForQuery: (String) -> String
) {
    PLUTO_TV(
        id = "pluto_tv",
        title = "Pluto TV",
        subtitle = "Cine y series gratis",
        chipLabel = "Pluto TV",
        accent = VexoraCyan,
        icon = Icons.Filled.LiveTv,
        urlForQuery = { buildPlutoTvUrl() }
    ),
    PLEX_FREE(
        id = "plex_free",
        title = "Plex Free",
        subtitle = "Películas bajo demanda",
        chipLabel = "Plex Free",
        accent = VexoraAmber,
        icon = Icons.Filled.Movie,
        urlForQuery = ::buildPlexFreeSearchUrl
    ),
    YOUTUBE_FREE(
        id = "youtube_free",
        title = "YouTube",
        subtitle = "Películas gratis",
        chipLabel = "YouTube",
        accent = VexoraLiveRed,
        icon = Icons.Filled.PlayArrow,
        urlForQuery = ::buildYouTubeFreeMoviesSearchUrl
    ),
    CRUNCHYROLL(
        id = "crunchyroll",
        title = "Crunchyroll",
        subtitle = "Anime oficial",
        chipLabel = "Crunchyroll",
        accent = CrunchyrollOrange,
        icon = Icons.Filled.PlayArrow,
        urlForQuery = ::buildCrunchyrollSearchUrl
    )
}

/**
 * Discovery section featuring official free-streaming platforms that open
 * strictly inside VEXORA TV's built-in HTTPS browser.
 */
@Composable
internal fun SeekeeFreePlatformsSection(
    query: String,
    onOpenPlatformUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("seekee_free_platforms_section"),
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
                            Brush.verticalGradient(listOf(StudioSignalGreen, VexoraCyan))
                        )
                )
                Text(
                    text = "Gratis y oficial",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StudioSignalGreen.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, StudioSignalGreen.copy(alpha = 0.42f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = StudioSignalGreen,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "En la app",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = StudioSignalGreen
                    )
                }
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(OfficialFreePlatform.entries, key = { "free_plat_${it.id}" }) { platform ->
                Surface(
                    onClick = { onOpenPlatformUrl(platform.urlForQuery(query)) },
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurfaceElevated.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, platform.accent.copy(alpha = 0.52f)),
                    modifier = Modifier
                        .width(156.dp)
                        .minimumInteractiveComponentSize()
                        .tvFocusHighlight(RoundedCornerShape(18.dp))
                        .testTag("seekee_free_platform_${platform.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(platform.accent.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = platform.icon,
                                contentDescription = null,
                                tint = platform.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = platform.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = platform.subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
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

/**
 * Compact chip row for jumping from a movie/series query or detail sheet directly
 * into official free-streaming platforms inside the built-in browser.
 */
@Composable
internal fun SeekeeFreePlatformChipsRow(
    query: String,
    onOpenPlatformUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("seekee_free_platform_chips")
    ) {
        items(OfficialFreePlatform.entries, key = { "free_chip_${it.id}" }) { platform ->
            Surface(
                onClick = { onOpenPlatformUrl(platform.urlForQuery(query)) },
                shape = RoundedCornerShape(14.dp),
                color = ObsidianBg.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, platform.accent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .tvFocusHighlight(RoundedCornerShape(14.dp))
                    .testTag("seekee_free_chip_${platform.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = platform.icon,
                        contentDescription = null,
                        tint = platform.accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = platform.chipLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
