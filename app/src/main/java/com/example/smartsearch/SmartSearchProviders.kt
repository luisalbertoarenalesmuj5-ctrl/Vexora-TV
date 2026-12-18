package com.example.smartsearch

import com.example.R
import com.example.data.CatalogDataSource
import com.example.data.VexoraNetworkTuning
import com.example.data.VexoraSessionCatalogStore
import com.example.model.SeriesGenre
import com.example.model.TvSeries
import com.example.model.isMovieCatalogItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class SmartProviderSearchResult(
    val providerName: String,
    val items: List<SmartSearchItem>,
    val hasMorePages: Boolean = false,
    val succeeded: Boolean = true,
    val errorMessage: String? = null
)

interface SmartContentProvider {
    val providerName: String
    suspend fun search(query: String, mediaType: SmartMediaType, page: Int): SmartProviderSearchResult
    suspend fun loadDetails(item: SmartSearchItem): SmartSearchItem = item
}

/**
 * Searches authorized Vexora catalog items (curated catalog, Archive session items, admin/personal media)
 * with zero network latency.
 */
class AuthorizedCatalogSmartProvider(
    private val catalogProvider: () -> List<TvSeries> = {
        (CatalogDataSource.curatedSeries +
            VexoraSessionCatalogStore.archiveSeriesFlow.value +
            VexoraSessionCatalogStore.smartSearchSeriesFlow.value)
            .distinctBy { it.id }
    }
) : SmartContentProvider {

    override val providerName: String = "Vexora Catálogo"

    override suspend fun search(
        query: String,
        mediaType: SmartMediaType,
        page: Int
    ): SmartProviderSearchResult = withContext(Dispatchers.Default) {
        val cleanQuery = query.trim()
        val normQuery = SmartSearchDeduplicator.normalizeTitle(cleanQuery)
        val pool = catalogProvider()

        val matched = pool.mapNotNull { series ->
            val detectedType = inferMediaType(series)
            if (mediaType != SmartMediaType.ALL && detectedType != mediaType) return@mapNotNull null

            val score = if (cleanQuery.isEmpty()) {
                40
            } else {
                scoreMatch(series, cleanQuery, normQuery)
            }
            if (cleanQuery.isNotEmpty() && score <= 0) return@mapNotNull null

            series.toSmartSearchItem(detectedType = detectedType, matchScore = score)
        }.sortedWith(
            compareByDescending<SmartSearchItem> { it.matchScore }
                .thenByDescending { it.hasPlayableSource }
                .thenByDescending { it.year }
        )

        val pageSize = 24
        val fromIndex = ((page - 1) * pageSize).coerceAtLeast(0)
        val slice = if (fromIndex < matched.size) {
            matched.subList(fromIndex, minOf(fromIndex + pageSize, matched.size))
        } else {
            emptyList()
        }

        SmartProviderSearchResult(
            providerName = providerName,
            items = slice,
            hasMorePages = fromIndex + pageSize < matched.size,
            succeeded = true
        )
    }

    private fun inferMediaType(series: TvSeries): SmartMediaType {
        val lower = "${series.title} ${series.genre.labelEs} ${series.synopsis}".lowercase()
        return when {
            series.genre == SeriesGenre.ANIMATION &&
                ("anime" in lower || "manga" in lower || "cyber" in lower || "tokio" in lower || "tokyo" in lower || "mecha" in lower) -> SmartMediaType.ANIME
            series.isMovieCatalogItem -> SmartMediaType.MOVIE
            else -> SmartMediaType.SERIES
        }
    }

    private fun scoreMatch(series: TvSeries, rawQuery: String, normQuery: String): Int {
        val normTitle = SmartSearchDeduplicator.normalizeTitle(series.title)
        return when {
            series.title.equals(rawQuery, ignoreCase = true) || normTitle == normQuery -> 120
            series.title.startsWith(rawQuery, ignoreCase = true) || normTitle.startsWith(normQuery) -> 95
            series.title.contains(rawQuery, ignoreCase = true) || normTitle.contains(normQuery) -> 80
            series.genre.labelEs.contains(rawQuery, ignoreCase = true) -> 60
            series.synopsis.contains(rawQuery, ignoreCase = true) ||
                series.creator.contains(rawQuery, ignoreCase = true) -> 45
            series.episodes.any { it.title.contains(rawQuery, ignoreCase = true) } -> 35
            else -> 0
        }
    }

    private fun TvSeries.toSmartSearchItem(
        detectedType: SmartMediaType,
        matchScore: Int
    ): SmartSearchItem {
        val validEpisodes = episodes.map { ep ->
            val src = if (ep.streamUrl.startsWith("https://", ignoreCase = true) ||
                ep.streamUrl.startsWith("http://", ignoreCase = true) ||
                ep.streamUrl.startsWith("content://", ignoreCase = true)
            ) {
                SmartPlaybackSource(
                    id = "src_${ep.id}",
                    label = if (episodes.size <= 1) "Stream Vexora HD" else "T${ep.season}E${ep.episodeNumber} • ${ep.title}",
                    streamUrl = ep.streamUrl,
                    fallbackUrl = ep.fallbackStreamUrl,
                    formatLabel = if (ep.streamUrl.contains(".m3u8", ignoreCase = true)) "HLS" else "MP4",
                    providerName = if (archiveIdentifier != null) "Archive.org" else "Vexora Oficial",
                    qualityLabel = ep.durationLabel.ifBlank { "HD" },
                    isAuthorized = true
                )
            } else {
                null
            }
            SmartSearchEpisode(
                id = ep.id,
                season = ep.season.coerceAtLeast(1),
                episodeNumber = ep.episodeNumber.coerceAtLeast(1),
                title = ep.title,
                description = ep.description,
                durationLabel = ep.durationLabel,
                durationSeconds = ep.durationSeconds,
                playbackSource = src
            )
        }
        val seasonNums = validEpisodes.map { it.season }.distinct().sorted().ifEmpty { listOf(1) }
        val seasonList = seasonNums.map { sNum ->
            val count = validEpisodes.count { it.season == sNum }
            SmartSearchSeason(
                seasonNumber = sNum,
                title = "Temporada $sNum",
                episodeCount = count,
                yearLabel = year.toString()
            )
        }
        val topSources = validEpisodes.mapNotNull { it.playbackSource }.take(4)

        return SmartSearchItem(
            canonicalKey = SmartSearchDeduplicator.buildCanonicalKey(detectedType, title, year),
            id = id,
            title = title,
            mediaType = detectedType,
            year = year,
            ratingLabel = ratingLabel,
            genres = listOf(genre.labelEs),
            mappedGenre = genre,
            synopsis = synopsis,
            posterUrl = posterUrl,
            bannerUrl = bannerUrl ?: posterUrl,
            fallbackResId = posterResId,
            seasonsCount = seasonList.size,
            seasons = seasonList,
            episodes = validEpisodes,
            playbackSources = topSources,
            sourceStatus = if (topSources.isNotEmpty()) SmartSourceStatus.AVAILABLE else SmartSourceStatus.UNAVAILABLE,
            sourceErrorMessage = if (topSources.isEmpty()) "Sin stream directo en este registro." else null,
            providerBadges = listOf(if (archiveIdentifier != null) "Archive.org" else "Vexora"),
            archiveIdentifier = archiveIdentifier,
            matchScore = matchScore
        )
    }
}

/**
 * Authorized Internet Archive provider (Public Domain & Creative Commons licenses only).
 */
class ArchiveOrgSmartProvider(
    private val baseUrl: String = "https://archive.org",
    private val client: OkHttpClient = defaultSmartSearchHttpClient()
) : SmartContentProvider {

    override val providerName: String = "Archive.org"

    private val blockedKeywords = setOf(
        "sex", "nude", "naked", "porn", "xxx", "adult", "erotic", "hentai",
        "yify", "brrip", "bdrip", "webrip", "web-dl", "hdrip", "dvdrip",
        "rarbg", "cinecalidad", "yts.", "pelismegahd", "tiktok"
    )

    override suspend fun search(
        query: String,
        mediaType: SmartMediaType,
        page: Int
    ): SmartProviderSearchResult = withContext(Dispatchers.IO) {
        val clean = query.replace(Regex("[\"'():]"), " ").trim()
        if (clean.length < 2) {
            return@withContext SmartProviderSearchResult(providerName, emptyList(), hasMorePages = false, succeeded = true)
        }
        val licenseScope = "(licenseurl:*creativecommons* OR licenseurl:*publicdomain*)"
        val mediaScope = when (mediaType) {
            SmartMediaType.ANIME -> "(subject:(animation OR anime OR cartoon) OR collection:(more_animation OR animationandcartoons))"
            SmartMediaType.SERIES -> "(subject:(series OR television OR serial OR episode) OR collection:(television OR classic_tv))"
            SmartMediaType.MOVIE -> "(subject:(feature OR film OR thriller OR horror OR action OR sci-fi) OR collection:(feature_films OR opensource_movies))"
            SmartMediaType.ALL -> "mediatype:movies"
        }
        val luceneQuery = "(title:(\"$clean\") OR subject:(\"$clean\")) AND $mediaScope AND $licenseScope AND mediatype:movies AND (format:MPEG4 OR format:h.264) -identifier:TikTok* -identifier:youtube*"
        val rows = 10
        val url = "${baseUrl.trimEnd('/')}/advancedsearch.php?q=${encodeParam(luceneQuery)}" +
            "&fl[]=identifier&fl[]=title&fl[]=description&fl[]=year&fl[]=collection&fl[]=subject" +
            "&sort[]=downloads+desc&rows=$rows&page=$page&output=json"

        runCatching {
            val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext SmartProviderSearchResult(
                        providerName = providerName,
                        items = emptyList(),
                        succeeded = false,
                        errorMessage = "Archive.org respondió HTTP ${resp.code}"
                    )
                }
                val body = resp.body?.string().orEmpty()
                val parsed = parseArchiveSearchJson(body, query, mediaType, page, rows)
                parsed
            }
        }.getOrElse { err ->
            SmartProviderSearchResult(
                providerName = providerName,
                items = emptyList(),
                succeeded = false,
                errorMessage = err.localizedMessage ?: "No se pudo conectar con Archive.org"
            )
        }
    }

    internal fun parseArchiveSearchJson(
        jsonBody: String,
        query: String,
        requestedType: SmartMediaType,
        page: Int,
        rows: Int
    ): SmartProviderSearchResult {
        val root = JSONObject(jsonBody)
        val responseObj = root.optJSONObject("response")
        val numFound = responseObj?.optInt("numFound", 0) ?: 0
        val docs = responseObj?.optJSONArray("docs") ?: JSONArray()
        val normQuery = SmartSearchDeduplicator.normalizeTitle(query)
        val out = mutableListOf<SmartSearchItem>()
        val baseClean = baseUrl.trimEnd('/')

        for (i in 0 until docs.length()) {
            val doc = docs.optJSONObject(i) ?: continue
            val identifier = doc.optString("identifier").trim()
            val title = doc.optString("title").trim()
            if (identifier.isBlank() || title.isBlank()) continue

            val rawDesc = doc.optString("description", "")
                .replace(Regex("<[^>]*>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            val safetyCheck = "$identifier $title ${rawDesc.take(120)}".lowercase()
            if (blockedKeywords.any { it in safetyCheck }) continue

            val year = doc.optString("year", "0").take(4).toIntOrNull() ?: 0
            val subjectStr = doc.opt("subject")?.toString().orEmpty()
            val collectionStr = doc.opt("collection")?.toString().orEmpty()
            val detectedType = inferType(requestedType, "$subjectStr $collectionStr $title")
            val mappedGenre = inferGenre("$subjectStr $collectionStr $title")
            val poster = "$baseClean/services/img/$identifier"
            val itemId = "smart_ia_${identifier.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}"
            val defaultStream = "$baseClean/download/$identifier/${encodeSegment(identifier)}_512kb.mp4"
            val src = SmartPlaybackSource(
                id = "src_${itemId}_default",
                label = "Archive.org • Licencia Abierta",
                streamUrl = defaultStream,
                formatLabel = "MP4",
                providerName = providerName,
                qualityLabel = "Dominio Público / CC",
                isAuthorized = true
            )
            val normTitle = SmartSearchDeduplicator.normalizeTitle(title)
            val score = when {
                normTitle == normQuery -> 110
                normTitle.startsWith(normQuery) -> 90
                normTitle.contains(normQuery) -> 72
                else -> 50
            }
            val synopsis = rawDesc.take(360).ifBlank {
                "Contenido audiovisual autorizado en dominio público o Creative Commons en Archive.org."
            }
            out.add(
                SmartSearchItem(
                    canonicalKey = SmartSearchDeduplicator.buildCanonicalKey(detectedType, title, year),
                    id = itemId,
                    title = title.take(90),
                    mediaType = detectedType,
                    year = year,
                    ratingLabel = "CC / Abierto",
                    genres = listOf(mappedGenre.labelEs),
                    mappedGenre = mappedGenre,
                    synopsis = synopsis,
                    posterUrl = poster,
                    bannerUrl = poster,
                    fallbackResId = fallbackArtworkFor(mappedGenre),
                    seasonsCount = 1,
                    seasons = listOf(SmartSearchSeason(1, "Temporada 1", 1, if (year > 0) year.toString() else "")),
                    episodes = listOf(
                        SmartSearchEpisode(
                            id = "${itemId}_ep_1",
                            season = 1,
                            episodeNumber = 1,
                            title = "$title (Completa)",
                            description = synopsis,
                            durationLabel = "MP4",
                            durationSeconds = 2400L,
                            playbackSource = src
                        )
                    ),
                    playbackSources = listOf(src),
                    sourceStatus = SmartSourceStatus.AVAILABLE,
                    providerBadges = listOf(providerName),
                    archiveIdentifier = identifier,
                    officialInfoUrl = "$baseClean/details/$identifier",
                    matchScore = score
                )
            )
        }
        return SmartProviderSearchResult(
            providerName = providerName,
            items = out,
            hasMorePages = (page * rows) < numFound,
            succeeded = true
        )
    }

    override suspend fun loadDetails(item: SmartSearchItem): SmartSearchItem = withContext(Dispatchers.IO) {
        val identifier = item.archiveIdentifier ?: return@withContext item
        val url = "${baseUrl.trimEnd('/')}/metadata/${encodeSegment(identifier)}/files"
        runCatching {
            val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext item
                val body = resp.body?.string().orEmpty()
                parseArchiveMetadataFiles(item, identifier, body)
            }
        }.getOrDefault(item)
    }

    internal fun parseArchiveMetadataFiles(
        item: SmartSearchItem,
        identifier: String,
        filesJson: String
    ): SmartSearchItem {
        val files = JSONObject(filesJson).optJSONArray("result") ?: return item
        val mp4s = mutableListOf<Pair<String, Long>>()
        for (i in 0 until files.length()) {
            val f = files.optJSONObject(i) ?: continue
            val name = f.optString("name", "")
            if (!name.lowercase().endsWith(".mp4") || name.startsWith("_")) continue
            val lengthSec = f.optString("length", "0").toDoubleOrNull()?.toLong() ?: 0L
            mp4s.add(name to lengthSec)
        }
        val preferred = mp4s.filter { !it.first.endsWith(".ia.mp4") }.ifEmpty { mp4s }
            .filter { !it.first.endsWith("_512kb.mp4") }.ifEmpty { mp4s }
            .sortedBy { it.first }
            .take(36)

        if (preferred.isEmpty()) {
            return item.copy(
                playbackSources = emptyList(),
                sourceStatus = SmartSourceStatus.UNAVAILABLE,
                sourceErrorMessage = "No se hallaron archivos MP4 autorizados en Archive.org para este registro."
            )
        }

        val baseClean = baseUrl.trimEnd('/')
        val episodes = preferred.mapIndexed { idx, (fileName, lenSec) ->
            val encodedFile = fileName.split('/').joinToString("/") { encodeSegment(it) }
            val streamUrl = "$baseClean/download/$identifier/$encodedFile"
            val cleanTitle = fileName.substringAfterLast('/')
                .removeSuffix(".mp4")
                .removeSuffix("_512kb")
                .replace('_', ' ')
                .trim()
                .ifBlank { "${item.title} • Parte ${idx + 1}" }
            val durLabel = when {
                lenSec >= 3600L -> "${lenSec / 3600}h ${(lenSec % 3600) / 60}m"
                lenSec >= 60L -> "${lenSec / 60} min"
                else -> "HD"
            }
            val src = SmartPlaybackSource(
                id = "src_${item.id}_$idx",
                label = if (preferred.size == 1) "Archive.org HD (MP4)" else cleanTitle.take(40),
                streamUrl = streamUrl,
                formatLabel = "MP4",
                providerName = providerName,
                qualityLabel = durLabel,
                isAuthorized = true
            )
            SmartSearchEpisode(
                id = "${item.id}_ep_${idx + 1}",
                season = 1,
                episodeNumber = idx + 1,
                title = cleanTitle.take(80),
                description = "Fuente oficial de dominio público / Creative Commons en Archive.org.",
                durationLabel = durLabel,
                durationSeconds = lenSec.coerceAtLeast(180L),
                playbackSource = src
            )
        }
        val sources = episodes.mapNotNull { it.playbackSource }.take(5)
        return item.copy(
            episodes = episodes,
            playbackSources = sources,
            seasons = listOf(SmartSearchSeason(1, "Temporada 1", episodes.size, if (item.year > 0) item.year.toString() else "")),
            seasonsCount = 1,
            sourceStatus = SmartSourceStatus.AVAILABLE,
            sourceErrorMessage = null
        )
    }

    private fun inferType(requested: SmartMediaType, text: String): SmartMediaType {
        if (requested != SmartMediaType.ALL) return requested
        val lower = text.lowercase()
        return when {
            "anime" in lower || "animation" in lower || "cartoon" in lower -> SmartMediaType.ANIME
            "television" in lower || "series" in lower || "episode" in lower -> SmartMediaType.SERIES
            else -> SmartMediaType.MOVIE
        }
    }

    private fun inferGenre(text: String): SeriesGenre {
        val lower = text.lowercase()
        return when {
            "horror" in lower || "terror" in lower || "zombie" in lower || "ghost" in lower -> SeriesGenre.HORROR
            "animation" in lower || "anime" in lower || "cartoon" in lower -> SeriesGenre.ANIMATION
            "sci-fi" in lower || "scifi" in lower || "space" in lower -> SeriesGenre.SCI_FI
            "comedy" in lower -> SeriesGenre.COMEDY
            "action" in lower -> SeriesGenre.ACTION
            "mystery" in lower -> SeriesGenre.MYSTERY
            "thriller" in lower || "suspense" in lower -> SeriesGenre.THRILLER
            "science" in lower || "documentary" in lower || "nasa" in lower -> SeriesGenre.DOCUMENTARY
            else -> SeriesGenre.MOVIES
        }
    }
}

/**
 * Authorized TVMaze REST API provider for series metadata, posters, synopses, seasons & episodes.
 * Free public API, no key required. Never fabricates video URLs.
 */
class TvMazeSmartProvider(
    private val baseUrl: String = "https://api.tvmaze.com",
    private val client: OkHttpClient = defaultSmartSearchHttpClient()
) : SmartContentProvider {

    override val providerName: String = "TVMaze"

    override suspend fun search(
        query: String,
        mediaType: SmartMediaType,
        page: Int
    ): SmartProviderSearchResult = withContext(Dispatchers.IO) {
        if (mediaType == SmartMediaType.MOVIE || mediaType == SmartMediaType.ANIME) {
            return@withContext SmartProviderSearchResult(providerName, emptyList(), hasMorePages = false, succeeded = true)
        }
        val clean = query.trim()
        if (clean.length < 2) {
            return@withContext SmartProviderSearchResult(providerName, emptyList(), hasMorePages = false, succeeded = true)
        }
        val url = "${baseUrl.trimEnd('/')}/search/shows?q=${encodeParam(clean)}"
        runCatching {
            val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext SmartProviderSearchResult(
                        providerName = providerName,
                        items = emptyList(),
                        succeeded = false,
                        errorMessage = "TVMaze respondió HTTP ${resp.code}"
                    )
                }
                val body = resp.body?.string().orEmpty()
                parseTvMazeSearchJson(body, clean, page)
            }
        }.getOrElse { err ->
            SmartProviderSearchResult(
                providerName = providerName,
                items = emptyList(),
                succeeded = false,
                errorMessage = err.localizedMessage ?: "No se pudo consultar TVMaze"
            )
        }
    }

    internal fun parseTvMazeSearchJson(
        jsonBody: String,
        query: String,
        page: Int
    ): SmartProviderSearchResult {
        val arr = JSONArray(jsonBody)
        val normQuery = SmartSearchDeduplicator.normalizeTitle(query)
        val all = mutableListOf<SmartSearchItem>()
        for (i in 0 until arr.length()) {
            val entry = arr.optJSONObject(i) ?: continue
            val show = entry.optJSONObject("show") ?: continue
            val id = show.optInt("id", -1)
            val name = show.optString("name").trim()
            if (id <= 0 || name.isBlank()) continue

            val typeStr = show.optString("type", "")
            val genresJson = show.optJSONArray("genres") ?: JSONArray()
            val genres = (0 until genresJson.length()).mapNotNull { genresJson.optString(it).takeIf { g -> g.isNotBlank() } }
            val isAnime = typeStr.equals("Animation", ignoreCase = true) && "Anime" in genres
            val mediaType = if (isAnime) SmartMediaType.ANIME else SmartMediaType.SERIES

            val year = show.optString("premiered", "").take(4).toIntOrNull() ?: 0
            val ratingAvg = show.optJSONObject("rating")?.optDouble("average")
            val ratingLabel = if (ratingAvg != null && !ratingAvg.isNaN() && ratingAvg > 0.0) {
                "★ ${String.format("%.1f", ratingAvg)}"
            } else {
                "TVMaze"
            }
            val imageObj = show.optJSONObject("image")
            val poster = imageObj?.optString("medium")?.ifBlank { null }?.replace("http://", "https://")
                ?: imageObj?.optString("original")?.ifBlank { null }?.replace("http://", "https://")
            val banner = imageObj?.optString("original")?.ifBlank { null }?.replace("http://", "https://") ?: poster
            val synopsis = stripHtml(show.optString("summary", ""))
                .ifBlank { "Serie indexada oficialmente en TVMaze. Consulta temporadas y episodios." }

            val normTitle = SmartSearchDeduplicator.normalizeTitle(name)
            val score = when {
                normTitle == normQuery -> 112
                normTitle.startsWith(normQuery) -> 88
                normTitle.contains(normQuery) -> 70
                else -> 55
            }
            val mappedGenre = mapTvMazeGenre(genres)
            all.add(
                SmartSearchItem(
                    canonicalKey = SmartSearchDeduplicator.buildCanonicalKey(mediaType, name, year),
                    id = "tvmaze_$id",
                    title = name,
                    mediaType = mediaType,
                    year = year,
                    ratingLabel = ratingLabel,
                    genres = genres.ifEmpty { listOf("Series") },
                    mappedGenre = mappedGenre,
                    synopsis = synopsis,
                    posterUrl = poster,
                    bannerUrl = banner,
                    fallbackResId = fallbackArtworkFor(mappedGenre),
                    seasonsCount = 1,
                    sourceStatus = SmartSourceStatus.UNAVAILABLE,
                    sourceErrorMessage = "Ficha verificada por TVMaze. Verifica disponibilidad de stream autorizado.",
                    providerBadges = listOf(providerName),
                    tvmazeShowId = id,
                    officialInfoUrl = show.optString("url").takeIf { it.isNotBlank() },
                    matchScore = score
                )
            )
        }
        val pageSize = 10
        val start = ((page - 1) * pageSize).coerceAtLeast(0)
        val slice = if (start < all.size) all.subList(start, minOf(start + pageSize, all.size)) else emptyList()
        return SmartProviderSearchResult(
            providerName = providerName,
            items = slice,
            hasMorePages = start + pageSize < all.size,
            succeeded = true
        )
    }

    override suspend fun loadDetails(item: SmartSearchItem): SmartSearchItem = withContext(Dispatchers.IO) {
        val showId = item.tvmazeShowId ?: return@withContext item
        val url = "${baseUrl.trimEnd('/')}/shows/$showId?embed[]=seasons&embed[]=episodes"
        runCatching {
            val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext item
                val body = resp.body?.string().orEmpty()
                parseTvMazeDetailsJson(item, body)
            }
        }.getOrDefault(item)
    }

    internal fun parseTvMazeDetailsJson(item: SmartSearchItem, jsonBody: String): SmartSearchItem {
        val root = JSONObject(jsonBody)
        val embedded = root.optJSONObject("_embedded") ?: return item
        val seasonsArr = embedded.optJSONArray("seasons") ?: JSONArray()
        val episodesArr = embedded.optJSONArray("episodes") ?: JSONArray()

        val seasons = mutableListOf<SmartSearchSeason>()
        for (i in 0 until seasonsArr.length()) {
            val s = seasonsArr.optJSONObject(i) ?: continue
            val num = s.optInt("number", i + 1).coerceAtLeast(1)
            val epOrder = s.optInt("episodeOrder", 0)
            val name = s.optString("name").trim().ifBlank { "Temporada $num" }
            val yearLabel = s.optString("premiereDate", "").take(4)
            seasons.add(SmartSearchSeason(num, name, epOrder, yearLabel))
        }

        val episodes = mutableListOf<SmartSearchEpisode>()
        for (i in 0 until episodesArr.length()) {
            val ep = episodesArr.optJSONObject(i) ?: continue
            val epId = ep.optInt("id", i + 1)
            val seasonNum = ep.optInt("season", 1).coerceAtLeast(1)
            val epNum = ep.optInt("number", i + 1).coerceAtLeast(1)
            val epName = ep.optString("name").trim().ifBlank { "Episodio $epNum" }
            val summary = stripHtml(ep.optString("summary", ""))
                .ifBlank { "Episodio $epNum de la temporada $seasonNum." }
            val runtimeMin = ep.optInt("runtime", 45).coerceAtLeast(1)
            episodes.add(
                SmartSearchEpisode(
                    id = "tvmaze_ep_$epId",
                    season = seasonNum,
                    episodeNumber = epNum,
                    title = epName,
                    description = summary,
                    durationLabel = "$runtimeMin min",
                    durationSeconds = runtimeMin * 60L,
                    playbackSource = null
                )
            )
        }

        val normalizedSeasons = if (seasons.isNotEmpty()) {
            seasons.map { season ->
                val actualCount = episodes.count { it.season == season.seasonNumber }
                if (season.episodeCount == 0 && actualCount > 0) season.copy(episodeCount = actualCount) else season
            }
        } else {
            episodes.map { it.season }.distinct().sorted().map { sNum ->
                SmartSearchSeason(sNum, "Temporada $sNum", episodes.count { it.season == sNum })
            }
        }

        return item.copy(
            seasonsCount = normalizedSeasons.size.coerceAtLeast(item.seasonsCount),
            seasons = normalizedSeasons,
            episodes = if (item.episodes.any { it.playbackSource != null }) item.episodes else episodes
        )
    }

    private fun mapTvMazeGenre(genres: List<String>): SeriesGenre {
        val joined = genres.joinToString(" ").lowercase()
        return when {
            "anime" in joined -> SeriesGenre.ANIMATION
            "horror" in joined -> SeriesGenre.HORROR
            "science-fiction" in joined || "sci-fi" in joined -> SeriesGenre.SCI_FI
            "action" in joined || "adventure" in joined -> SeriesGenre.ACTION
            "comedy" in joined -> SeriesGenre.COMEDY
            "mystery" in joined -> SeriesGenre.MYSTERY
            "thriller" in joined || "crime" in joined -> SeriesGenre.THRILLER
            "nature" in joined -> SeriesGenre.NATURE
            "documentary" in joined -> SeriesGenre.DOCUMENTARY
            else -> SeriesGenre.ALL
        }
    }
}

/**
 * Authorized Jikan v4 (MyAnimeList) REST API provider for anime metadata, posters, synopses,
 * seasons/episodes count, and episode lists. Never fabricates pirated streams.
 */
class JikanAnimeSmartProvider(
    private val baseUrl: String = "https://api.jikan.moe/v4",
    private val client: OkHttpClient = defaultSmartSearchHttpClient()
) : SmartContentProvider {

    override val providerName: String = "Jikan Anime"

    override suspend fun search(
        query: String,
        mediaType: SmartMediaType,
        page: Int
    ): SmartProviderSearchResult = withContext(Dispatchers.IO) {
        if (mediaType == SmartMediaType.SERIES) {
            return@withContext SmartProviderSearchResult(providerName, emptyList(), hasMorePages = false, succeeded = true)
        }
        val clean = query.trim()
        if (clean.length < 2) {
            return@withContext SmartProviderSearchResult(providerName, emptyList(), hasMorePages = false, succeeded = true)
        }
        val typeFilter = if (mediaType == SmartMediaType.MOVIE) "&type=movie" else ""
        val url = "${baseUrl.trimEnd('/')}/anime?q=${encodeParam(clean)}&page=$page&limit=10&sfw=true$typeFilter"
        runCatching {
            val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (resp.code == 429) {
                    return@withContext SmartProviderSearchResult(
                        providerName = providerName,
                        items = emptyList(),
                        succeeded = false,
                        errorMessage = "Límite temporal de Jikan Anime (HTTP 429). Intenta de nuevo en unos segundos."
                    )
                }
                if (!resp.isSuccessful) {
                    return@withContext SmartProviderSearchResult(
                        providerName = providerName,
                        items = emptyList(),
                        succeeded = false,
                        errorMessage = "Jikan Anime respondió HTTP ${resp.code}"
                    )
                }
                val body = resp.body?.string().orEmpty()
                parseJikanSearchJson(body, clean, mediaType)
            }
        }.getOrElse { err ->
            SmartProviderSearchResult(
                providerName = providerName,
                items = emptyList(),
                succeeded = false,
                errorMessage = err.localizedMessage ?: "No se pudo consultar Jikan Anime"
            )
        }
    }

    internal fun parseJikanSearchJson(
        jsonBody: String,
        query: String,
        requestedType: SmartMediaType
    ): SmartProviderSearchResult {
        val root = JSONObject(jsonBody)
        val hasNext = root.optJSONObject("pagination")?.optBoolean("has_next_page", false) ?: false
        val data = root.optJSONArray("data") ?: JSONArray()
        val normQuery = SmartSearchDeduplicator.normalizeTitle(query)
        val out = mutableListOf<SmartSearchItem>()

        for (i in 0 until data.length()) {
            val obj = data.optJSONObject(i) ?: continue
            val malId = obj.optInt("mal_id", -1)
            val titleDefault = obj.optString("title").trim()
            val titleEnglish = obj.optString("title_english").trim().takeIf { it.isNotBlank() && it != "null" }
            val titleJapanese = obj.optString("title_japanese").trim().takeIf { it.isNotBlank() && it != "null" }
            val displayTitle = titleEnglish ?: titleDefault
            if (malId <= 0 || displayTitle.isBlank()) continue

            val typeRaw = obj.optString("type", "TV")
            val itemMediaType = when {
                requestedType == SmartMediaType.MOVIE || typeRaw.equals("Movie", ignoreCase = true) -> SmartMediaType.MOVIE
                else -> SmartMediaType.ANIME
            }
            if (requestedType == SmartMediaType.MOVIE && !typeRaw.equals("Movie", ignoreCase = true)) continue

            val year = obj.optInt("year", 0).takeIf { it > 1900 }
                ?: obj.optJSONObject("aired")?.optJSONObject("prop")?.optJSONObject("from")?.optInt("year", 0)
                ?: 0

            val scoreVal = obj.optDouble("score")
            val ratingLabel = if (!scoreVal.isNaN() && scoreVal > 0.0) {
                "★ ${String.format("%.1f", scoreVal)}"
            } else {
                typeRaw.ifBlank { "Anime" }
            }

            val jpgObj = obj.optJSONObject("images")?.optJSONObject("jpg")
            val poster = jpgObj?.optString("large_image_url")?.ifBlank { null }
                ?: jpgObj?.optString("image_url")?.ifBlank { null }

            val genresArr = obj.optJSONArray("genres") ?: JSONArray()
            val genres = (0 until genresArr.length()).mapNotNull { idx ->
                genresArr.optJSONObject(idx)?.optString("name")?.takeIf { it.isNotBlank() }
            }.ifEmpty { listOf("Anime") }

            val epCount = obj.optInt("episodes", 0).coerceAtLeast(0)
            val synopsis = obj.optString("synopsis", "")
                .replace(Regex("\\s+"), " ")
                .trim()
                .ifBlank { "Ficha oficial de anime en MyAnimeList (Jikan API)." }

            val normDisplay = SmartSearchDeduplicator.normalizeTitle(displayTitle)
            val normDefault = SmartSearchDeduplicator.normalizeTitle(titleDefault)
            val matchScore = when {
                normDisplay == normQuery || normDefault == normQuery -> 115
                normDisplay.startsWith(normQuery) || normDefault.startsWith(normQuery) -> 92
                normDisplay.contains(normQuery) || normDefault.contains(normQuery) -> 76
                else -> 54
            }

            out.add(
                SmartSearchItem(
                    canonicalKey = SmartSearchDeduplicator.buildCanonicalKey(itemMediaType, displayTitle, year),
                    id = "mal_$malId",
                    title = displayTitle,
                    originalTitle = if (titleDefault != displayTitle) titleDefault else titleJapanese,
                    mediaType = itemMediaType,
                    year = year,
                    ratingLabel = ratingLabel,
                    genres = genres,
                    mappedGenre = SeriesGenre.ANIMATION,
                    synopsis = synopsis,
                    posterUrl = poster,
                    bannerUrl = poster,
                    fallbackResId = R.drawable.img_series_cyber,
                    seasonsCount = 1,
                    seasons = listOf(
                        SmartSearchSeason(
                            seasonNumber = 1,
                            title = if (itemMediaType == SmartMediaType.MOVIE) "Película" else "Temporada 1",
                            episodeCount = epCount.coerceAtLeast(1),
                            yearLabel = if (year > 0) year.toString() else ""
                        )
                    ),
                    sourceStatus = SmartSourceStatus.UNAVAILABLE,
                    sourceErrorMessage = "Metadatos verificados en Jikan/MAL. Verifica si existe fuente autorizada abierta.",
                    providerBadges = listOf(providerName),
                    malAnimeId = malId,
                    officialInfoUrl = obj.optString("url").takeIf { it.isNotBlank() },
                    matchScore = matchScore
                )
            )
        }
        return SmartProviderSearchResult(
            providerName = providerName,
            items = out,
            hasMorePages = hasNext,
            succeeded = true
        )
    }

    override suspend fun loadDetails(item: SmartSearchItem): SmartSearchItem = withContext(Dispatchers.IO) {
        val malId = item.malAnimeId ?: return@withContext item
        val url = "${baseUrl.trimEnd('/')}/anime/$malId/episodes"
        runCatching {
            val req = Request.Builder().url(url).header("User-Agent", USER_AGENT).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext item
                val body = resp.body?.string().orEmpty()
                parseJikanEpisodesJson(item, body)
            }
        }.getOrDefault(item)
    }

    internal fun parseJikanEpisodesJson(item: SmartSearchItem, jsonBody: String): SmartSearchItem {
        val data = JSONObject(jsonBody).optJSONArray("data") ?: return item
        val eps = mutableListOf<SmartSearchEpisode>()
        for (i in 0 until data.length()) {
            val ep = data.optJSONObject(i) ?: continue
            val malEpId = ep.optInt("mal_id", i + 1)
            val title = ep.optString("title").trim().ifBlank { "Episodio $malEpId" }
            val aired = ep.optString("aired", "").take(10)
            eps.add(
                SmartSearchEpisode(
                    id = "mal_${item.malAnimeId}_ep_$malEpId",
                    season = 1,
                    episodeNumber = malEpId,
                    title = title,
                    description = if (aired.isNotBlank()) "Emitido: $aired" else "Episodio $malEpId",
                    durationLabel = "24 min",
                    durationSeconds = 1440L,
                    playbackSource = null
                )
            )
        }
        if (eps.isEmpty()) return item
        return item.copy(
            episodes = if (item.episodes.any { it.playbackSource != null }) item.episodes else eps,
            seasons = listOf(
                SmartSearchSeason(
                    seasonNumber = 1,
                    title = "Temporada 1",
                    episodeCount = eps.size,
                    yearLabel = if (item.year > 0) item.year.toString() else ""
                )
            )
        )
    }
}

internal fun defaultSmartSearchHttpClient(): OkHttpClient = OkHttpClient.Builder()
    .dns(VexoraNetworkTuning.ipv4FirstDns)
    .connectionPool(VexoraNetworkTuning.createWifiConnectionPool(8))
    .connectTimeout(7, TimeUnit.SECONDS)
    .readTimeout(10, TimeUnit.SECONDS)
    .callTimeout(14, TimeUnit.SECONDS)
    .retryOnConnectionFailure(true)
    .followRedirects(true)
    .build()

private const val USER_AGENT =
    "VexoraTV-SmartSearch/1.0 (Android; Authorized Public APIs)"

private fun encodeParam(value: String): String = URLEncoder.encode(value, "UTF-8")

private fun encodeSegment(value: String): String =
    URLEncoder.encode(value, "UTF-8").replace("+", "%20")

private fun stripHtml(raw: String): String =
    raw.replace(Regex("<[^>]*>"), " ")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#039;", "'")
        .replace(Regex("\\s+"), " ")
        .trim()

private fun fallbackArtworkFor(genre: SeriesGenre): Int = when (genre) {
    SeriesGenre.SCI_FI, SeriesGenre.DOCUMENTARY -> R.drawable.img_hero_cosmos
    SeriesGenre.ANIMATION -> R.drawable.img_series_cyber
    SeriesGenre.NATURE, SeriesGenre.ACTION -> R.drawable.img_series_nature
    else -> R.drawable.img_series_retro
}
