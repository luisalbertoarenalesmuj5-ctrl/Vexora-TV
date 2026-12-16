package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ChannelCategory(val labelEs: String) {
    ALL("Todos"),
    GUATEMALA_IPTV("Guatemala IPTV"),
    LIGA_GUATEMALA("Liga Guatemala"),
    USA_IPTV("EE. UU. IPTV"),
    HORROR("Terror y Suspenso"),
    SERIES("Series IPTV"),
    MOVIES("Cine"),
    SPORTS("Deportes"),
    ESPN_PRO("ESPN PRO"),
    SPANISH_LEAGUE("Liga Española"),
    CHAMPIONS_LEAGUE("Champions IPTV"),
    NEWS("Noticias"),
    DOCUMENTARY("Documentales"),
    ENTERTAINMENT("Entretenimiento"),
    MUSIC("Música")
}

enum class FootballLeagueFilter(val labelEs: String) {
    ALL("Todas las ligas"),
    LALIGA("LaLiga España"),
    LIGA_GT("Liga Guatemala"),
    USA_SPORTS("EE. UU. y MLS"),
    CHAMPIONS("Champions League"),
    PREMIER("Premier League"),
    BUNDESLIGA("Bundesliga"),
    SERIE_A("Serie A"),
    LIGUE_1("Ligue 1"),
    LIGA_MX("Liga MX")
}

enum class SeriesGenre(val labelEs: String) {
    ALL("Todas"),
    MOVIES("Películas"),
    HORROR("Terror"),
    SCI_FI("Ciencia Ficción"),
    ANIMATION("Animación"),
    MYSTERY("Misterio y Cine"),
    ACTION("Acción"),
    COMEDY("Comedia"),
    THRILLER("Suspenso"),
    NATURE("Naturaleza"),
    DOCUMENTARY("Ciencia y Doc")
}

data class TvChannel(
    val id: String,
    val number: String,
    val name: String,
    val category: ChannelCategory,
    val country: String,
    val language: String,
    val streamUrl: String,
    val fallbackStreamUrl: String? = null,
    val logoUrl: String? = null,
    val currentProgram: String,
    val isLive: Boolean = true,
    val isCustom: Boolean = false,
    val playlistId: String? = null,
    val countryCode: String = "all"
)

data class Episode(
    val id: String,
    val seriesId: String,
    val season: Int,
    val episodeNumber: Int,
    val title: String,
    val description: String,
    val durationLabel: String,
    val durationSeconds: Long,
    val streamUrl: String,
    val fallbackStreamUrl: String? = null
)

data class TvSeries(
    val id: String,
    val title: String,
    val genre: SeriesGenre,
    val year: Int,
    val ratingLabel: String,
    val creator: String,
    val synopsis: String,
    @DrawableRes val posterResId: Int,
    @DrawableRes val bannerResId: Int,
    val episodes: List<Episode>,
    val posterUrl: String? = null,
    val bannerUrl: String? = null,
    val archiveIdentifier: String? = null,
    val episodesLoaded: Boolean = true,
    val countryCode: String = "all"
)

data class CustomPlaylist(
    val id: String,
    val name: String,
    val sourceUrl: String,
    val channelCount: Int,
    val addedAt: Long
)

data class WatchProgress(
    val itemId: String,
    val itemType: String, // "CHANNEL" or "EPISODE"
    val seriesId: String?,
    val title: String,
    val subtitle: String,
    val streamUrl: String,
    val positionMs: Long,
    val durationMs: Long,
    val lastWatchedAt: Long
)

data class EpgProgramSlot(
    val id: String,
    val channelId: String,
    val timeRangeLabel: String,
    val title: String,
    val categoryLabel: String,
    val description: String,
    val isLiveNow: Boolean = false,
    val progressFraction: Float = 0f
)

data class SubtitleTrackOption(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val languageCode: String?,
    val isSelected: Boolean
)

data class SportsEventItem(
    val id: String,
    val title: String,
    val competition: String,
    val leagueFilter: FootballLeagueFilter,
    val homeTeam: String,
    val awayTeam: String,
    val scheduleDateLabel: String,
    val timeLabel: String,
    val venue: String,
    val broadcasterLabel: String,
    val statusLabel: String,
    val scoreOrNote: String,
    val channelCategoryHint: ChannelCategory = ChannelCategory.SPORTS,
    val directStreamUrl: String? = null,
    val isLiveNow: Boolean = false,
    val isAdminPublished: Boolean = false
)

data class BannerPromoItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val ctaLabel: String,
    val targetType: String = "SERIES", // "SERIES" | "CHANNEL" | "SPORTS" | "MOVIES"
    val targetId: String = "",
    val imageUrl: String? = null
)

data class AnnouncementItem(
    val id: String,
    val title: String,
    val body: String,
    val category: String = "NOVEDAD", // "NOVEDAD" | "DEPORTES" | "SISTEMA"
    val dateLabel: String = "Hoy",
    val pinned: Boolean = false
)

enum class AvatarPreset(val id: String, val labelEs: String) {
    VEXORA_CROWN("crown", "Corona VIP"),
    CYBER_BOLT("bolt", "Rayo Azul"),
    CINEMA_DIRECTOR("cinema", "Cine 4K"),
    SPORTS_STAR("sports", "Campeón"),
    GALAXY_NEBULA("nebula", "Galaxia")
}

data class UserPersonalizationSettings(
    val avatarPresetId: String = AvatarPreset.VEXORA_CROWN.id,
    val customAvatarUri: String? = null,
    val preferredLanguageCode: String = "es",
    val notificationsUpdates: Boolean = true,
    val notificationsNewReleases: Boolean = true,
    val notificationsSports: Boolean = true,
    val parentalControlEnabled: Boolean = false,
    val parentalPinHash: String = "",
    val parentalSessionUnlocked: Boolean = false
)

data class AdminManagedRole(
    val userId: String,
    val email: String,
    val displayName: String,
    val role: String = "USER", // "USER" | "MODERATOR" | "ADMIN"
    val canManageCatalog: Boolean = false,
    val canManageSports: Boolean = false,
    val suspended: Boolean = false
)

val TvSeries.isMovieCatalogItem: Boolean
    get() = id.startsWith("mov_") ||
        genre == SeriesGenre.MOVIES ||
        (episodes.size <= 1 && !id.startsWith("ser_") && !id.startsWith("ia_ser_"))

val TvSeries.isSeriesCatalogItem: Boolean
    get() = !isMovieCatalogItem || id.startsWith("ser_") || episodes.size > 1

val TvSeries.seasonNumbers: List<Int>
    get() = episodes.map { it.season.coerceAtLeast(1) }.distinct().sorted().ifEmpty { listOf(1) }

enum class SearchContentScope(val labelEs: String) {
    ALL("Todo"),
    MOVIES("Películas"),
    SERIES("Series"),
    LIVE_TV("TV en Vivo")
}

enum class CatalogYearFilter(val labelEs: String) {
    ALL("Todos los años"),
    RECENT_2020_PLUS("2020 - Hoy"),
    ERA_2000_2019("2000 - 2019"),
    ERA_1980_1999("1980 - 1999"),
    CLASSIC_PRE_1980("Clásicos <1980");

    fun matchesYear(year: Int): Boolean = when (this) {
        ALL -> true
        RECENT_2020_PLUS -> year >= 2020
        ERA_2000_2019 -> year in 2000..2019
        ERA_1980_1999 -> year in 1980..1999
        CLASSIC_PRE_1980 -> year in 1..1979
    }
}

enum class CatalogSortMode(val labelEs: String) {
    FEATURED("Destacados"),
    NEWEST("Más recientes"),
    ALPHABETICAL("A - Z")
}

val WatchProgress.progressFraction: Float
    get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

val WatchProgress.isCompletedVod: Boolean
    get() = itemType != "CHANNEL" && durationMs > 60_000L && positionMs >= (durationMs * 0.95).toLong()

val WatchProgress.resumablePositionMs: Long
    get() = when {
        itemType == "CHANNEL" -> 0L
        isCompletedVod -> 0L
        positionMs < 3_000L -> 0L
        else -> positionMs
    }

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudFavorite(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "CHANNEL",
    val title: String = "",
    val subtitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudWatchHistory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "CHANNEL",
    val seriesId: String? = null,
    val title: String = "",
    val subtitle: String = "",
    val streamUrl: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPlaylist(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val sourceUrl: String = "",
    val channelCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudUserPreferences(
    @DocumentId val id: String = "",
    val userId: String = "",
    val avatarPresetId: String = "crown",
    val customAvatarUri: String? = null,
    val preferredLanguageCode: String = "es",
    val notificationsUpdates: Boolean = true,
    val notificationsNewReleases: Boolean = true,
    val notificationsSports: Boolean = true,
    val parentalControlEnabled: Boolean = false,
    val parentalPinHash: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAdminRole(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val role: String = "ADMIN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudUserPermission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = "USER",
    val canManageCatalog: Boolean = false,
    val canManageSports: Boolean = false,
    val suspended: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAdminCatalogItem(
    @DocumentId val id: String = "",
    val createdBy: String = "",
    val itemType: String = "CHANNEL", // "CHANNEL" | "MOVIE" | "SERIES" | "EPISODE" | "CATEGORY" | "SPORT"
    val title: String = "",
    val subtitle: String = "",
    val categoryOrGenre: String = "",
    val streamUrl: String = "",
    val imageUrl: String = "",
    val year: Long = 2026L,
    val ratingLabel: String = "HD",
    val seasonNumber: Long = 1L,
    val episodeNumber: Long = 1L,
    val parentSeriesId: String = "",
    val competitionOrCountry: String = "Internacional",
    val scheduleLabel: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBannerPromo(
    @DocumentId val id: String = "",
    val createdBy: String = "",
    val title: String = "",
    val subtitle: String = "",
    val badgeText: String = "ESTRENO VIP",
    val ctaLabel: String = "Ver Ahora",
    val targetType: String = "SERIES",
    val targetId: String = "",
    val imageUrl: String = "",
    val priority: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAnnouncement(
    @DocumentId val id: String = "",
    val createdBy: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "NOVEDAD",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
