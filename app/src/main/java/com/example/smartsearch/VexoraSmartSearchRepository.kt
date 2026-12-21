package com.example.smartsearch

import com.example.data.CatalogDataSource
import com.example.data.VexoraSessionCatalogStore
import com.example.model.CatalogSortMode
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Coordinates authorized content APIs, caching, deduplication, pagination,
 * detail/source resolution, and conversion into VEXORA TV's native ExoPlayer model.
 */
class VexoraSmartSearchRepository(
    private val catalogProvider: SmartContentProvider = AuthorizedCatalogSmartProvider(),
    private val archiveProvider: SmartContentProvider = ArchiveOrgSmartProvider(),
    private val tvMazeProvider: SmartContentProvider = TvMazeSmartProvider(),
    private val jikanProvider: SmartContentProvider = JikanAnimeSmartProvider(),
    private val cinemaIndexProvider: SmartContentProvider = VexoraCinemaIndexProvider(),
    val cache: SmartSearchCache = SmartSearchCache(),
    private val timeProvider: () -> Long = { System.currentTimeMillis() }
) {

    suspend fun getSuggestions(
        query: String,
        mediaType: SmartMediaType,
        recentQueries: List<String>
    ): List<SmartSearchSuggestion> = withContext(Dispatchers.Default) {
        val clean = query.trim()
        if (clean.isEmpty()) {
            val recents = recentQueries.take(4).map { q ->
                SmartSearchSuggestion(
                    query = q,
                    title = q,
                    subtitle = "Búsqueda reciente",
                    mediaType = mediaType,
                    isRecent = true
                )
            }
            val trending = listOf(
                SmartSearchSuggestion("Horizonte", "Horizonte Orbital", "Serie • Ciencia Ficción", SmartMediaType.SERIES),
                SmartSearchSuggestion("Cosmos", "Cosmos Odyssey", "Documental / Serie HD", SmartMediaType.SERIES),
                SmartSearchSuggestion("Cyber", "Cyber Neon", "Animación / Anime", SmartMediaType.ANIME),
                SmartSearchSuggestion("La Casa", "La Casa del Mal", "Película • Terror", SmartMediaType.MOVIE),
                SmartSearchSuggestion("Sherlock", "Sherlock Holmes", "Misterio • Dominio Público", SmartMediaType.MOVIE),
                SmartSearchSuggestion("Naruto", "Naruto", "Anime • Ficha y episodios", SmartMediaType.ANIME)
            ).filter { mediaType == SmartMediaType.ALL || it.mediaType == mediaType }
            return@withContext (recents + trending).distinctBy { it.query.lowercase() }.take(8)
        }

        cache.getSuggestions(clean, mediaType)?.let { cached ->
            val matchingRecents = recentQueries
                .filter { it.contains(clean, ignoreCase = true) }
                .take(2)
                .map { SmartSearchSuggestion(it, it, "Búsqueda reciente", mediaType, isRecent = true) }
            return@withContext (matchingRecents + cached).distinctBy { it.query.lowercase() }.take(8)
        }

        val localResult = catalogProvider.search(clean, mediaType, page = 1)
        val indexResult = if (mediaType == SmartMediaType.ALL || mediaType == SmartMediaType.MOVIE) {
            cinemaIndexProvider.search(clean, mediaType, page = 1)
        } else {
            null
        }
        val localSuggestions = localResult.items.take(5).map { item ->
            SmartSearchSuggestion(
                query = item.title,
                title = item.title,
                subtitle = buildString {
                    append(item.mediaType.labelEs)
                    if (item.year > 0) append(" • ${item.year}")
                    if (item.hasPlayableSource) append(" • Disponible")
                },
                mediaType = item.mediaType
            )
        }
        val indexSuggestions = indexResult?.items?.take(4)?.map { item ->
            SmartSearchSuggestion(
                query = item.title,
                title = item.title,
                subtitle = buildString {
                    append("Índice")
                    if (item.year > 0) append(" • ${item.year}")
                    item.genres.lastOrNull()?.let { append(" • $it") }
                },
                mediaType = item.mediaType
            )
        }.orEmpty()
        val cachedPageSuggestions = cache.getSearchPage(clean, mediaType, page = 1)
            ?.items
            ?.take(4)
            ?.map { item ->
                SmartSearchSuggestion(
                    query = item.title,
                    title = item.title,
                    subtitle = "${item.mediaType.labelEs} • ${item.providerBadges.firstOrNull() ?: "Vexora"}",
                    mediaType = item.mediaType
                )
            }
            .orEmpty()

        val combined = (localSuggestions + indexSuggestions + cachedPageSuggestions)
            .distinctBy { it.title.lowercase() }
            .take(8)

        cache.putSuggestions(clean, mediaType, combined)
        combined
    }

    suspend fun search(
        query: String,
        filters: SmartSearchFilters,
        page: Int = 1,
        bypassCache: Boolean = false
    ): SmartSearchPageData = withContext(Dispatchers.Default) {
        val startedAt = timeProvider()
        val cleanQuery = query.trim()

        if (!bypassCache) {
            cache.getSearchPage(cleanQuery, filters.mediaType, page)?.let { cached ->
                val filteredCached = applyLocalFiltersAndSort(cached.items, cleanQuery, filters)
                return@withContext cached.copy(
                    items = filteredCached,
                    fromCache = true,
                    responseTimeMs = (timeProvider() - startedAt).coerceAtLeast(1L)
                )
            }
        }

        val providers = selectProvidersFor(cleanQuery, filters.mediaType)
        val providerResults = supervisorScope {
            providers.map { provider ->
                async {
                    val timeoutMs = if (provider === catalogProvider || provider === cinemaIndexProvider) 3_000L else 9_000L
                    withTimeoutOrNull(timeoutMs) {
                        provider.search(cleanQuery, filters.mediaType, page)
                    } ?: SmartProviderSearchResult(
                        providerName = provider.providerName,
                        items = emptyList(),
                        hasMorePages = false,
                        succeeded = false,
                        errorMessage = "${provider.providerName} tardó demasiado en responder."
                    )
                }
            }.awaitAll()
        }

        val rawItems = providerResults.flatMap { it.items }
        val deduplicated = SmartSearchDeduplicator.mergeItems(rawItems)
        val hasMore = providerResults.any { it.hasMorePages }
        val diagnostics = providerResults.map { res ->
            SmartProviderDiagnostic(
                providerName = res.providerName,
                succeeded = res.succeeded,
                resultCount = res.items.size,
                errorMessage = res.errorMessage
            )
        }
        val elapsed = (timeProvider() - startedAt).coerceAtLeast(1L)
        val rawPage = SmartSearchPageData(
            query = cleanQuery,
            mediaType = filters.mediaType,
            page = page,
            items = deduplicated,
            hasMorePages = hasMore,
            providerDiagnostics = diagnostics,
            fromCache = false,
            responseTimeMs = elapsed
        )
        cache.putSearchPage(cleanQuery, filters.mediaType, page, rawPage)

        rawPage.copy(
            items = applyLocalFiltersAndSort(deduplicated, cleanQuery, filters)
        )
    }

    suspend fun resolveDetailsAndSources(
        item: SmartSearchItem,
        forceRefresh: Boolean = false
    ): SmartSearchItem = withContext(Dispatchers.Default) {
        if (!forceRefresh) {
            cache.getDetail(item.canonicalKey)?.let { cached ->
                if (cached.episodes.isNotEmpty() || cached.hasPlayableSource) {
                    return@withContext cached
                }
            }
        }

        var resolved = item

        // 1. Load metadata details (seasons, episodes, full archive MP4 files)
        if (resolved.tvmazeShowId != null) {
            resolved = withTimeoutOrNull(7_000L) { tvMazeProvider.loadDetails(resolved) } ?: resolved
        }
        if (resolved.malAnimeId != null) {
            resolved = withTimeoutOrNull(7_000L) { jikanProvider.loadDetails(resolved) } ?: resolved
        }
        if (resolved.archiveIdentifier != null) {
            resolved = withTimeoutOrNull(8_000L) { archiveProvider.loadDetails(resolved) } ?: resolved
        }

        // 2. If still no authorized stream attached, cross-check authorized Vexora & Archive.org by normalized title
        if (!resolved.hasPlayableSource) {
            val targetNorm = SmartSearchDeduplicator.normalizeTitle(resolved.title)
            val candidateMatches = supervisorScope {
                val localDeferred = async {
                    catalogProvider.search(resolved.title, SmartMediaType.ALL, page = 1).items
                }
                val archiveDeferred = async {
                    withTimeoutOrNull(7_000L) {
                        archiveProvider.search(resolved.title, resolved.mediaType, page = 1).items
                    }.orEmpty()
                }
                localDeferred.await() + archiveDeferred.await()
            }.filter { candidate ->
                val candNorm = SmartSearchDeduplicator.normalizeTitle(candidate.title)
                candNorm == targetNorm && candidate.hasPlayableSource
            }

            if (candidateMatches.isNotEmpty()) {
                val detailedMatch = candidateMatches.first().let { match ->
                    if (match.archiveIdentifier != null) {
                        withTimeoutOrNull(7_000L) { archiveProvider.loadDetails(match) } ?: match
                    } else {
                        match
                    }
                }
                resolved = SmartSearchDeduplicator.mergeItems(listOf(resolved, detailedMatch)).first()
            }
        }

        val finalItem = if (resolved.hasPlayableSource) {
            resolved.copy(
                sourceStatus = SmartSourceStatus.AVAILABLE,
                sourceErrorMessage = null
            )
        } else {
            resolved.copy(
                sourceStatus = SmartSourceStatus.UNAVAILABLE,
                sourceErrorMessage = "No existen fuentes de reproducción autorizadas disponibles para \"${resolved.title}\". " +
                    "Los datos mostrados (póster, sinopsis, temporadas) corresponden a su ficha oficial."
            )
        }

        cache.putDetail(finalItem)
        finalItem
    }

    /**
     * Converts a verified playable SmartSearchItem into a TvSeries and registers it
     * in VexoraSessionCatalogStore so VideoPlayerScreen plays it natively with resume/resilience.
     */
    fun registerForPlayback(
        item: SmartSearchItem,
        preferredEpisodeId: String? = null,
        preferredSource: SmartPlaybackSource? = null
    ): Pair<String, String>? {
        val playableEpisodes = buildPlayableEpisodes(item, preferredSource)
        if (playableEpisodes.isEmpty()) return null

        val seriesId = if (item.id.startsWith("smart_")) item.id else "smart_${item.id}"
        val tvSeries = TvSeries(
            id = seriesId,
            title = item.title,
            genre = resolveSeriesGenre(item),
            year = item.year.takeIf { it in 1900..2100 } ?: 2024,
            ratingLabel = item.ratingLabel.ifBlank { "HD" },
            creator = item.providerBadges.joinToString(" • ").ifBlank { "Vexora Smart Search" },
            synopsis = item.synopsis.ifBlank { "Contenido verificado en VEXORA SMART SEARCH." },
            posterResId = item.fallbackResId,
            bannerResId = item.fallbackResId,
            posterUrl = item.posterUrl,
            bannerUrl = item.bannerUrl ?: item.posterUrl,
            archiveIdentifier = item.archiveIdentifier,
            episodesLoaded = true,
            episodes = playableEpisodes.map { it.copy(seriesId = seriesId) }
        )

        VexoraSessionCatalogStore.smartSearchSeriesFlow.update { current ->
            (listOf(tvSeries) + current.filterNot { it.id == seriesId }).take(50)
        }

        val targetEpId = if (preferredEpisodeId != null && tvSeries.episodes.any { it.id == preferredEpisodeId }) {
            preferredEpisodeId
        } else {
            tvSeries.episodes.first().id
        }
        return seriesId to targetEpId
    }

    private fun buildPlayableEpisodes(
        item: SmartSearchItem,
        preferredSource: SmartPlaybackSource?
    ): List<Episode> {
        val seriesId = if (item.id.startsWith("smart_")) item.id else "smart_${item.id}"
        if (preferredSource != null && preferredSource.isAuthorized && preferredSource.streamUrl.isNotBlank()) {
            val single = Episode(
                id = "${seriesId}_src_${preferredSource.id}",
                seriesId = seriesId,
                season = 1,
                episodeNumber = 1,
                title = item.title,
                description = item.synopsis,
                durationLabel = preferredSource.qualityLabel,
                durationSeconds = 3600L,
                streamUrl = preferredSource.streamUrl,
                fallbackStreamUrl = preferredSource.fallbackUrl
            )
            val rest = item.episodes.mapNotNull { ep ->
                val src = ep.playbackSource ?: return@mapNotNull null
                if (!src.isAuthorized || src.streamUrl.isBlank()) return@mapNotNull null
                Episode(
                    id = ep.id,
                    seriesId = seriesId,
                    season = ep.season.coerceAtLeast(1),
                    episodeNumber = ep.episodeNumber.coerceAtLeast(1),
                    title = ep.title,
                    description = ep.description,
                    durationLabel = ep.durationLabel,
                    durationSeconds = ep.durationSeconds,
                    streamUrl = src.streamUrl,
                    fallbackStreamUrl = src.fallbackUrl
                )
            }
            return (listOf(single) + rest).distinctBy { it.streamUrl }
        }

        val fromEpisodes = item.episodes.mapNotNull { ep ->
            val src = ep.playbackSource ?: return@mapNotNull null
            if (!src.isAuthorized || src.streamUrl.isBlank()) return@mapNotNull null
            Episode(
                id = ep.id,
                seriesId = seriesId,
                season = ep.season.coerceAtLeast(1),
                episodeNumber = ep.episodeNumber.coerceAtLeast(1),
                title = ep.title,
                description = ep.description,
                durationLabel = ep.durationLabel,
                durationSeconds = ep.durationSeconds,
                streamUrl = src.streamUrl,
                fallbackStreamUrl = src.fallbackUrl
            )
        }
        if (fromEpisodes.isNotEmpty()) return fromEpisodes

        return item.playbackSources
            .filter { it.isAuthorized && it.streamUrl.isNotBlank() }
            .mapIndexed { idx, src ->
                Episode(
                    id = "${seriesId}_ep_${idx + 1}",
                    seriesId = seriesId,
                    season = 1,
                    episodeNumber = idx + 1,
                    title = if (idx == 0) item.title else "${item.title} (${src.label})",
                    description = item.synopsis,
                    durationLabel = src.qualityLabel,
                    durationSeconds = 3600L,
                    streamUrl = src.streamUrl,
                    fallbackStreamUrl = src.fallbackUrl
                )
            }
    }

    private fun resolveSeriesGenre(item: SmartSearchItem): SeriesGenre {
        if (item.mappedGenre != SeriesGenre.ALL) return item.mappedGenre
        return when (item.mediaType) {
            SmartMediaType.ANIME -> SeriesGenre.ANIMATION
            SmartMediaType.MOVIE -> SeriesGenre.MOVIES
            else -> SeriesGenre.ACTION
        }
    }

    private fun selectProvidersFor(
        query: String,
        mediaType: SmartMediaType
    ): List<SmartContentProvider> {
        if (query.length < 2) {
            return when (mediaType) {
                SmartMediaType.ALL, SmartMediaType.MOVIE -> listOf(catalogProvider, cinemaIndexProvider)
                else -> listOf(catalogProvider)
            }
        }
        return when (mediaType) {
            SmartMediaType.ALL -> listOf(catalogProvider, cinemaIndexProvider, archiveProvider, tvMazeProvider, jikanProvider)
            SmartMediaType.MOVIE -> listOf(catalogProvider, cinemaIndexProvider, archiveProvider, jikanProvider)
            SmartMediaType.SERIES -> listOf(catalogProvider, archiveProvider, tvMazeProvider)
            SmartMediaType.ANIME -> listOf(catalogProvider, jikanProvider, archiveProvider)
        }
    }

    internal fun applyLocalFiltersAndSort(
        items: List<SmartSearchItem>,
        query: String,
        filters: SmartSearchFilters
    ): List<SmartSearchItem> {
        val filtered = items.filter { item ->
            val matchesType = filters.mediaType == SmartMediaType.ALL || item.mediaType == filters.mediaType
            val matchesGenre = filters.genre == SeriesGenre.ALL ||
                item.mappedGenre == filters.genre ||
                item.genres.any { it.contains(filters.genre.labelEs, ignoreCase = true) }
            val matchesYear = if (item.year <= 0) {
                filters.yearFilter == com.example.model.CatalogYearFilter.ALL
            } else {
                filters.yearFilter.matchesYear(item.year)
            }
            val matchesPlayable = !filters.onlyPlayable || item.hasPlayableSource
            matchesType && matchesGenre && matchesYear && matchesPlayable
        }

        return when (filters.sortMode) {
            CatalogSortMode.NEWEST -> filtered.sortedByDescending { it.year }
            CatalogSortMode.ALPHABETICAL -> filtered.sortedBy { it.title.lowercase() }
            CatalogSortMode.FEATURED -> filtered.sortedWith(
                compareByDescending<SmartSearchItem> { it.hasPlayableSource }
                    .thenByDescending { it.matchScore }
                    .thenByDescending {
                        if (query.isNotBlank()) it.title.startsWith(query, ignoreCase = true) else false
                    }
                    .thenByDescending { it.year }
            )
        }
    }
}
