package com.example.data

import com.example.R
import com.example.model.CountryRegion
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class ArchivePageResult(
    val items: List<TvSeries>,
    val totalAvailable: Int
)

class ArchiveCatalogFetcher {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val blockedKeywords = setOf(
        "sex", "nude", "naked", "porn", "xxx", "adult", "erotic",
        "molester", "child", "bloody", "fetish", "strip", "playboy", "hentai",
        "reefer", "marihuana", "cocaine", "drug", "goofyrip", "prostitut",
        "virgin", "lust", "slaughter", "massacre", "torture", "cannibal",
        "rape", "incest", "suicide", "gore", "hbo", "nazi"
    )

    suspend fun fetchPublicDomainSeriesPage(
        page: Int,
        genreFilter: SeriesGenre = SeriesGenre.ALL,
        rows: Int = 100
    ): Result<ArchivePageResult> = withContext(Dispatchers.IO) {
        runCatching {
            val collectionQuery = when (genreFilter) {
                SeriesGenre.MOVIES -> "(collection:(feature_films OR opensource_movies) AND (language:Spanish OR language:spa OR title:(Spanish OR subtitulada OR castellano) OR (licenseurl:http* AND year:[1970 TO 2026]))) OR collection:(feature_films OR comedy_films)"
                SeriesGenre.HORROR -> "(collection:(SciFi_Horror OR feature_films OR opensource_movies) AND (subject:horror OR subject:zombie OR subject:vampire OR title:horror OR title:terror OR title:ghost OR title:zombie) AND (year:[1970 TO 2026] OR language:Spanish OR title:(Spanish OR subtitulada)) AND licenseurl:http*) OR (collection:SciFi_Horror OR (collection:feature_films AND (subject:horror OR subject:vampire OR subject:zombie OR title:horror OR title:terror OR title:ghost)))"
                SeriesGenre.ANIMATION -> "collection:(more_animation OR animationandcartoons)"
                SeriesGenre.COMEDY -> "collection:(comedy_films OR more_animation)"
                SeriesGenre.DOCUMENTARY, SeriesGenre.NATURE -> "collection:(nasa OR science)"
                SeriesGenre.MYSTERY -> "collection:(SciFi_Horror OR feature_films)"
                SeriesGenre.CLASSICS, SeriesGenre.ACTION -> "collection:(classic_tv OR feature_films OR silent_films)"
                SeriesGenre.SCI_FI -> "collection:(SciFi_Horror OR nasa OR classic_tv)"
                SeriesGenre.ALL -> "collection:(feature_films OR SciFi_Horror OR opensource_movies OR classic_tv OR more_animation OR animationandcartoons OR nasa OR comedy_films)"
            }
            val fullQuery = "$collectionQuery AND mediatype:movies AND (format:MPEG4 OR format:h.264)"
            executeArchiveSearch(query = fullQuery, page = page, rows = rows, forcedGenre = genreFilter)
        }
    }

    suspend fun searchPublicDomainSeries(
        searchTerm: String,
        rows: Int = 35
    ): Result<ArchivePageResult> = withContext(Dispatchers.IO) {
        runCatching {
            val sanitized = searchTerm
                .replace(Regex("[\"'():]"), " ")
                .trim()
            if (sanitized.length < 2) return@runCatching ArchivePageResult(emptyList(), 0)
            val fullQuery = "title:(\"$sanitized\") AND collection:(feature_films OR SciFi_Horror OR classic_tv OR more_animation OR animationandcartoons OR nasa OR silent_films OR comedy_films) AND mediatype:movies AND (format:MPEG4 OR format:h.264)"
            executeArchiveSearch(query = fullQuery, page = 1, rows = rows, forcedGenre = SeriesGenre.ALL)
        }
    }

    suspend fun fetchCountrySeriesPage(
        country: CountryRegion,
        page: Int = 1,
        rows: Int = 40
    ): Result<ArchivePageResult> = withContext(Dispatchers.IO) {
        runCatching {
            if (country == CountryRegion.ALL) {
                return@runCatching ArchivePageResult(emptyList(), 0)
            }
            val baseCollections = "collection:(feature_films OR SciFi_Horror OR classic_tv OR more_animation OR silent_films OR comedy_films)"
            val primaryQuery = "${country.archiveQueryHint} AND $baseCollections AND mediatype:movies AND (format:MPEG4 OR format:h.264)"
            val primary = executeArchiveSearch(
                query = primaryQuery,
                page = page,
                rows = rows,
                forcedGenre = SeriesGenre.ALL,
                countryCode = country.code
            )
            if (primary.items.size >= 15 || page > 1) {
                primary
            } else {
                val fallbackQuery = "$baseCollections AND mediatype:movies AND (format:MPEG4 OR format:h.264)"
                val extra = executeArchiveSearch(
                    query = fallbackQuery,
                    page = (country.ordinal % 5) + page,
                    rows = rows,
                    forcedGenre = SeriesGenre.ALL,
                    countryCode = country.code
                )
                val combined = (primary.items + extra.items).distinctBy { it.id }
                ArchivePageResult(
                    items = combined,
                    totalAvailable = maxOf(primary.totalAvailable, extra.totalAvailable)
                )
            }
        }
    }

    private fun executeArchiveSearch(
        query: String,
        page: Int,
        rows: Int,
        forcedGenre: SeriesGenre,
        countryCode: String = "all"
    ): ArchivePageResult {
        val encodedQ = encodeParam(query)
        val url = "https://archive.org/advancedsearch.php?q=$encodedQ" +
            "&fl[]=identifier&fl[]=title&fl[]=description&fl[]=year&fl[]=collection" +
            "&sort[]=downloads+desc&rows=$rows&page=$page&output=json"

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Error HTTP ${response.code} al consultar Archive.org")
            }
            val body = response.body?.string()
                ?: throw IllegalStateException("Respuesta vacía del catálogo abierto")

            val root = JSONObject(body)
            val responseObj = root.optJSONObject("response")
            val totalAvailable = responseObj?.optInt("numFound", 0) ?: 0
            val docs = responseObj?.optJSONArray("docs") ?: return ArchivePageResult(emptyList(), totalAvailable)

            return ArchivePageResult(
                items = parseArchiveDocs(docs, forcedGenre, countryCode),
                totalAvailable = totalAvailable
            )
        }
    }

    private fun parseArchiveDocs(
        docs: JSONArray,
        forcedGenre: SeriesGenre,
        countryCode: String = "all"
    ): List<TvSeries> {
        val results = mutableListOf<TvSeries>()
        for (i in 0 until docs.length()) {
            val doc = docs.optJSONObject(i) ?: continue
            val identifier = doc.optString("identifier").trim()
            val title = doc.optString("title").trim()
            if (identifier.isBlank() || title.isBlank()) continue

            val rawDesc = doc.optString("description", "")
                .replace(Regex("<[^>]*>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()

            val lowerCheck = "$identifier $title ${rawDesc.take(120)}".lowercase()
            if (blockedKeywords.any { it in lowerCheck }) continue

            val synopsis = rawDesc.take(220).ifBlank {
                "Película o serie de dominio público disponible gratis en Archive.org."
            }
            val year = doc.optString("year", "1960")
                .take(4)
                .toIntOrNull() ?: 1960

            val genre = if (forcedGenre != SeriesGenre.ALL) {
                forcedGenre
            } else {
                inferGenre(doc.opt("collection")?.toString().orEmpty(), title)
            }

            val fallbackArt = when (genre) {
                SeriesGenre.SCI_FI, SeriesGenre.DOCUMENTARY -> R.drawable.img_hero_cosmos
                SeriesGenre.ANIMATION -> R.drawable.img_series_cyber
                SeriesGenre.NATURE, SeriesGenre.ACTION -> R.drawable.img_series_nature
                else -> R.drawable.img_series_retro
            }

            val poster = "https://archive.org/services/img/$identifier"
            val seriesId = "ia_${identifier.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}"

            results.add(
                TvSeries(
                    id = seriesId,
                    title = title.take(70),
                    genre = genre,
                    year = year,
                    ratingLabel = if (genre == SeriesGenre.HORROR) "Terror • Gratis" else "Gratis • Archivo",
                    creator = "Archive.org • Dominio Público",
                    synopsis = synopsis,
                    posterResId = fallbackArt,
                    bannerResId = fallbackArt,
                    posterUrl = poster,
                    bannerUrl = poster,
                    archiveIdentifier = identifier,
                    episodesLoaded = false,
                    countryCode = countryCode,
                    episodes = listOf(
                        Episode(
                            id = "${seriesId}_ep_1",
                            seriesId = seriesId,
                            season = 1,
                            episodeNumber = 1,
                            title = "$title (Completa)",
                            description = synopsis,
                            durationLabel = "Completa",
                            durationSeconds = 2400L,
                            streamUrl = "https://archive.org/download/$identifier/${encodeSegment(identifier)}_512kb.mp4",
                            fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                        )
                    )
                )
            )
        }
        return results
    }

    suspend fun fetchEpisodesForItem(
        seriesId: String,
        identifier: String,
        fallbackTitle: String
    ): Result<List<Episode>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("https://archive.org/metadata/${encodeSegment(identifier)}/files")
                .header("User-Agent", USER_AGENT)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Error HTTP ${response.code} cargando video")
                }
                val body = response.body?.string() ?: "{}"
                val files = JSONObject(body).optJSONArray("result")
                    ?: return@use emptyList()

                val allMp4Names = mutableListOf<Pair<String, Long>>()
                for (i in 0 until files.length()) {
                    val obj = files.optJSONObject(i) ?: continue
                    val name = obj.optString("name", "")
                    if (!name.lowercase().endsWith(".mp4")) continue
                    if (name.startsWith("_")) continue
                    val lengthSec = obj.optString("length", "0").toDoubleOrNull()?.toLong() ?: 0L
                    allMp4Names.add(name to lengthSec)
                }

                val nonIa = allMp4Names.filter { !it.first.endsWith(".ia.mp4") }
                    .ifEmpty { allMp4Names }
                val non512 = nonIa.filter { !it.first.endsWith("_512kb.mp4") }
                    .ifEmpty { nonIa }

                val grouped = non512
                    .sortedBy { it.first }
                    .take(50)

                if (grouped.isEmpty()) {
                    throw IllegalStateException("No se encontraron videos MP4 reproducibles en este título")
                }

                grouped.mapIndexed { idx, (fileName, lengthSec) ->
                    val cleanEpTitle = fileName
                        .substringAfterLast('/')
                        .removeSuffix(".mp4")
                        .removeSuffix("_512kb")
                        .replace('_', ' ')
                        .trim()
                        .ifBlank { "$fallbackTitle - Parte ${idx + 1}" }

                    val encodedFile = fileName.split('/').joinToString("/") { encodeSegment(it) }
                    val durLabel = if (lengthSec >= 3600L) {
                        "${lengthSec / 3600}h ${(lengthSec % 3600) / 60}m"
                    } else if (lengthSec >= 60L) {
                        "${lengthSec / 60} min"
                    } else {
                        "HD"
                    }

                    Episode(
                        id = "${seriesId}_ep_${idx + 1}",
                        seriesId = seriesId,
                        season = 1,
                        episodeNumber = idx + 1,
                        title = cleanEpTitle.take(80),
                        description = "Título completo en dominio público (Archive.org)",
                        durationLabel = durLabel,
                        durationSeconds = lengthSec.coerceAtLeast(180L),
                        streamUrl = "https://archive.org/download/$identifier/$encodedFile",
                        fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                    )
                }
            }
        }
    }

    private fun inferGenre(collectionRaw: String, title: String): SeriesGenre {
        val text = "$collectionRaw $title".lowercase()
        return when {
            "scifi_horror" in text || "zombie" in text || "haunted" in text ||
                "dracula" in text || "frankenstein" in text || "phantom" in text ||
                "nosferatu" in text || "terror" in text || "ghost" in text -> SeriesGenre.HORROR
            "nasa" in text || "space" in text || "science" in text || "apollo" in text -> SeriesGenre.DOCUMENTARY
            "animation" in text || "cartoon" in text || "popeye" in text || "bosko" in text -> SeriesGenre.ANIMATION
            "comedy" in text || "chaplin" in text || "keaton" in text || "stooges" in text -> SeriesGenre.COMEDY
            "feature_films" in text -> SeriesGenre.MOVIES
            "scifi" in text || "sci-fi" in text || "planet" in text || "flash" in text -> SeriesGenre.SCI_FI
            "noir" in text || "mystery" in text || "sherlock" in text || "dragnet" in text -> SeriesGenre.MYSTERY
            "ranger" in text || "action" in text || "western" in text || "cisco" in text -> SeriesGenre.ACTION
            else -> SeriesGenre.CLASSICS
        }
    }

    private fun encodeParam(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun encodeSegment(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
    }
}
