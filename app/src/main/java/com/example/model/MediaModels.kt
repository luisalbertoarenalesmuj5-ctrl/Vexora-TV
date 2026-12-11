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
