package com.example.smartsearch

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.CatalogSortMode
import com.example.model.CatalogYearFilter
import com.example.model.SeriesGenre

enum class SmartMediaType(val labelEs: String) {
    ALL("Todo"),
    MOVIE("Películas"),
    SERIES("Series"),
    ANIME("Anime")
}

enum class SmartSourceStatus(val labelEs: String) {
    AVAILABLE("Disponible"),
    CHECKING("Verificando fuentes…"),
    UNAVAILABLE("Sin fuente disponible"),
    PROVIDER_ERROR("Error de proveedor")
}

data class SmartPlaybackSource(
    val id: String,
    val label: String,
    val streamUrl: String,
    val fallbackUrl: String? = null,
    val formatLabel: String = "MP4",
    val providerName: String,
    val qualityLabel: String = "HD",
    val isAuthorized: Boolean = true
)

data class SmartSearchEpisode(
    val id: String,
    val season: Int,
    val episodeNumber: Int,
    val title: String,
    val description: String,
    val durationLabel: String,
    val durationSeconds: Long,
    val playbackSource: SmartPlaybackSource? = null
)

data class SmartSearchSeason(
    val seasonNumber: Int,
    val title: String,
    val episodeCount: Int,
    val yearLabel: String = ""
)

data class SmartSearchItem(
    val canonicalKey: String,
    val id: String,
    val title: String,
    val originalTitle: String? = null,
    val mediaType: SmartMediaType,
    val year: Int,
    val ratingLabel: String,
    val genres: List<String>,
    val mappedGenre: SeriesGenre = SeriesGenre.ALL,
    val synopsis: String,
    val posterUrl: String? = null,
    val bannerUrl: String? = null,
    @DrawableRes val fallbackResId: Int = R.drawable.img_hero_cosmos,
    val seasonsCount: Int = 1,
    val seasons: List<SmartSearchSeason> = emptyList(),
    val episodes: List<SmartSearchEpisode> = emptyList(),
    val playbackSources: List<SmartPlaybackSource> = emptyList(),
    val sourceStatus: SmartSourceStatus = SmartSourceStatus.UNAVAILABLE,
    val sourceErrorMessage: String? = null,
    val providerBadges: List<String> = emptyList(),
    val archiveIdentifier: String? = null,
    val tvmazeShowId: Int? = null,
    val malAnimeId: Int? = null,
    val officialInfoUrl: String? = null,
    val matchScore: Int = 0
) {
    val hasPlayableSource: Boolean
        get() = playbackSources.any { it.isAuthorized && it.streamUrl.isNotBlank() } ||
            episodes.any { it.playbackSource?.isAuthorized == true && !it.playbackSource.streamUrl.isBlank() }
}

data class SmartSearchSuggestion(
    val query: String,
    val title: String,
    val subtitle: String,
    val mediaType: SmartMediaType,
    val isRecent: Boolean = false
)

data class SmartProviderDiagnostic(
    val providerName: String,
    val succeeded: Boolean,
    val resultCount: Int = 0,
    val errorMessage: String? = null
)

data class SmartSearchFilters(
    val mediaType: SmartMediaType = SmartMediaType.ALL,
    val genre: SeriesGenre = SeriesGenre.ALL,
    val yearFilter: CatalogYearFilter = CatalogYearFilter.ALL,
    val sortMode: CatalogSortMode = CatalogSortMode.FEATURED,
    val onlyPlayable: Boolean = false
)

data class SmartSearchPageData(
    val query: String,
    val mediaType: SmartMediaType,
    val page: Int,
    val items: List<SmartSearchItem>,
    val hasMorePages: Boolean,
    val providerDiagnostics: List<SmartProviderDiagnostic>,
    val fromCache: Boolean = false,
    val responseTimeMs: Long = 0L
)

data class SmartSearchUiState(
    val query: String = "",
    val filters: SmartSearchFilters = SmartSearchFilters(),
    val items: List<SmartSearchItem> = emptyList(),
    val suggestions: List<SmartSearchSuggestion> = emptyList(),
    val recentQueries: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val currentPage: Int = 1,
    val hasMorePages: Boolean = false,
    val fromCache: Boolean = false,
    val lastLatencyMs: Long = 0L,
    val providerDiagnostics: List<SmartProviderDiagnostic> = emptyList(),
    val errorMessage: String? = null,
    val selectedItem: SmartSearchItem? = null,
    val isResolvingDetail: Boolean = false
)
