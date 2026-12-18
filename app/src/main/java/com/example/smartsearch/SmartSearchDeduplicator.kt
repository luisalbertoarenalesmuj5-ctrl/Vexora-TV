package com.example.smartsearch

import com.example.model.SeriesGenre
import java.text.Normalizer

/**
 * Normalizes titles across providers (Vexora catalog, Archive.org, TVMaze, Jikan)
 * and merges duplicate matches into a single enriched cinematic entry,
 * always preserving verified playable sources over metadata-only duplicates.
 */
object SmartSearchDeduplicator {

    private val diacriticsRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val bracketTagRegex = Regex("\\[[^\\]]*]|\\([^)]*\\)")
    private val nonAlnumRegex = Regex("[^a-z0-9\\s]")
    private val multiSpaceRegex = Regex("\\s+")
    private val trailingEditionRegex = Regex("\\b(complete|completa|hd|4k|uhd|tv|series|serie|pelicula|film|movie|season\\s*\\d+|s\\d+e\\d+)\\b")

    fun normalizeTitle(raw: String): String {
        val decomposed = Normalizer.normalize(raw, Normalizer.Form.NFD)
        val noAccents = diacriticsRegex.replace(decomposed, "")
        val noTags = bracketTagRegex.replace(noAccents, " ").lowercase()
        val cleaned = nonAlnumRegex.replace(noTags, " ")
        val stripped = trailingEditionRegex.replace(cleaned, " ")
        return multiSpaceRegex.replace(stripped, " ").trim()
    }

    fun buildCanonicalKey(
        mediaType: SmartMediaType,
        title: String,
        year: Int
    ): String {
        val normTitle = normalizeTitle(title).ifBlank { title.trim().lowercase() }
        val effectiveYear = if (year in 1900..2100) year.toString() else "unknown"
        return "${mediaType.name}:$normTitle:$effectiveYear"
    }

    fun mergeItems(items: List<SmartSearchItem>): List<SmartSearchItem> {
        if (items.size <= 1) return items
        val buckets = LinkedHashMap<String, SmartSearchItem>(items.size)
        // Secondary index by (mediaType, normalizedTitle) so items where one provider
        // omits the release year still collapse cleanly without leaving duplicates.
        val titleFallbackKeys = HashMap<String, String>(items.size)

        for (candidate in items) {
            val normTitle = normalizeTitle(candidate.title)
            val fallbackIndexKey = "${candidate.mediaType.name}:$normTitle"
            val yearlessMatchKey = if (normTitle.isNotBlank()) titleFallbackKeys[fallbackIndexKey] else null

            val targetKey = when {
                buckets.containsKey(candidate.canonicalKey) -> candidate.canonicalKey
                yearlessMatchKey != null -> {
                    val existing = buckets[yearlessMatchKey]
                    if (existing != null && shouldCollapseSameTitle(existing, candidate)) {
                        yearlessMatchKey
                    } else {
                        candidate.canonicalKey
                    }
                }
                else -> candidate.canonicalKey
            }

            val existing = buckets[targetKey]
            if (existing == null) {
                buckets[targetKey] = candidate
                if (normTitle.isNotBlank()) {
                    titleFallbackKeys.putIfAbsent(fallbackIndexKey, targetKey)
                }
            } else {
                buckets[targetKey] = mergePair(existing, candidate)
            }
        }
        return buckets.values.toList()
    }

    private fun shouldCollapseSameTitle(a: SmartSearchItem, b: SmartSearchItem): Boolean {
        if (a.year <= 0 || b.year <= 0) return true
        return kotlin.math.abs(a.year - b.year) <= 1
    }

    private fun mergePair(primary: SmartSearchItem, secondary: SmartSearchItem): SmartSearchItem {
        val mergedSources = (primary.playbackSources + secondary.playbackSources)
            .distinctBy { it.streamUrl.trim() }
            .sortedByDescending { it.isAuthorized }

        val mergedEpisodes = (primary.episodes + secondary.episodes)
            .distinctBy { "${it.season}:${it.episodeNumber}:${normalizeTitle(it.title)}" }
            .sortedWith(compareBy<SmartSearchEpisode> { it.season }.thenBy { it.episodeNumber })

        val mergedSeasons = (primary.seasons + secondary.seasons)
            .distinctBy { it.seasonNumber }
            .sortedBy { it.seasonNumber }

        val mergedGenres = (primary.genres + secondary.genres)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

        val mergedBadges = (primary.providerBadges + secondary.providerBadges)
            .distinct()

        val bestPoster = pickRichestUrl(primary.posterUrl, secondary.posterUrl)
        val bestBanner = pickRichestUrl(primary.bannerUrl, secondary.bannerUrl) ?: bestPoster
        val bestSynopsis = listOf(primary.synopsis, secondary.synopsis)
            .filter { it.isNotBlank() }
            .maxByOrNull { it.length }
            .orEmpty()

        val hasPlayable = mergedSources.any { it.isAuthorized && it.streamUrl.isNotBlank() } ||
            mergedEpisodes.any { it.playbackSource?.isAuthorized == true && it.playbackSource.streamUrl.isNotBlank() }

        val bestStatus = when {
            hasPlayable -> SmartSourceStatus.AVAILABLE
            primary.sourceStatus == SmartSourceStatus.CHECKING ||
                secondary.sourceStatus == SmartSourceStatus.CHECKING -> SmartSourceStatus.CHECKING
            primary.sourceStatus == SmartSourceStatus.PROVIDER_ERROR &&
                secondary.sourceStatus == SmartSourceStatus.PROVIDER_ERROR -> SmartSourceStatus.PROVIDER_ERROR
            else -> SmartSourceStatus.UNAVAILABLE
        }

        val resolvedYear = when {
            primary.year in 1900..2100 -> primary.year
            secondary.year in 1900..2100 -> secondary.year
            else -> maxOf(primary.year, secondary.year)
        }

        val resolvedGenre = if (primary.mappedGenre != SeriesGenre.ALL) primary.mappedGenre else secondary.mappedGenre
        val resolvedOriginalTitle = primary.originalTitle?.takeIf { it.isNotBlank() } ?: secondary.originalTitle
        val resolvedSeasonsCount = maxOf(
            primary.seasonsCount,
            secondary.seasonsCount,
            mergedSeasons.size,
            mergedEpisodes.maxOfOrNull { it.season } ?: 1
        ).coerceAtLeast(1)

        // Keep stable ID that prefers a playable local/archive ID when available
        val preferredId = if (primary.hasPlayableSource || !secondary.hasPlayableSource) {
            primary.id
        } else {
            secondary.id
        }

        return primary.copy(
            id = preferredId,
            originalTitle = resolvedOriginalTitle,
            year = resolvedYear,
            ratingLabel = primary.ratingLabel.takeIf { it.isNotBlank() && it != "Sin rating" }
                ?: secondary.ratingLabel,
            genres = mergedGenres,
            mappedGenre = resolvedGenre,
            synopsis = bestSynopsis,
            posterUrl = bestPoster,
            bannerUrl = bestBanner,
            seasonsCount = resolvedSeasonsCount,
            seasons = mergedSeasons,
            episodes = mergedEpisodes,
            playbackSources = mergedSources,
            sourceStatus = bestStatus,
            sourceErrorMessage = if (hasPlayable) null else (primary.sourceErrorMessage ?: secondary.sourceErrorMessage),
            providerBadges = mergedBadges,
            archiveIdentifier = primary.archiveIdentifier ?: secondary.archiveIdentifier,
            tvmazeShowId = primary.tvmazeShowId ?: secondary.tvmazeShowId,
            malAnimeId = primary.malAnimeId ?: secondary.malAnimeId,
            officialInfoUrl = primary.officialInfoUrl ?: secondary.officialInfoUrl,
            matchScore = maxOf(primary.matchScore, secondary.matchScore)
        )
    }

    private fun pickRichestUrl(a: String?, b: String?): String? {
        val cleanA = a?.trim()?.takeIf { it.startsWith("http", ignoreCase = true) }
        val cleanB = b?.trim()?.takeIf { it.startsWith("http", ignoreCase = true) }
        if (cleanA == null) return cleanB
        if (cleanB == null) return cleanA
        // Prefer dedicated poster hosts (TVMaze / MyAnimeList CDN) over generic archive thumbnail if both exist
        val aIsMetadataCdn = "tvmaze" in cleanA || "myanimelist" in cleanA
        val bIsMetadataCdn = "tvmaze" in cleanB || "myanimelist" in cleanB
        return if (bIsMetadataCdn && !aIsMetadataCdn) cleanB else cleanA
    }
}
