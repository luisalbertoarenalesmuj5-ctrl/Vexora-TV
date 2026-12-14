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
        .dns(VexoraNetworkTuning.ipv4FirstDns)
        .connectionPool(VexoraNetworkTuning.createWifiConnectionPool(6))
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .followRedirects(true)
        .build()

    private val blockedKeywords = setOf(
        "sex", "nude", "naked", "porn", "xxx", "adult", "erotic",
        "molester", "child", "bloody", "fetish", "strip", "playboy", "hentai",
        "reefer", "marihuana", "cocaine", "drug", "goofyrip", "prostitut",
        "virgin", "lust", "slaughter", "massacre", "torture", "cannibal",
        "rape", "incest", "suicide", "gore", "hbo", "nazi",
        "18+", "adults only", "rated x", "succubus",
        "yify", "brrip", "bdrip", "webrip", "web-dl", "hdrip", "dvdrip",
        "rarbg", "cinecalidad", "x265", "x264", "hevc", "tiktok", "alex jones",
        "yts.", "bluray", "hindi.aac", "pelismegahd", "burlesque", "titten",
        "stahlgewitter", "desade", "sensual", "365 days", "jurassic"
    )

    suspend fun fetchPublicDomainSeriesPage(
        page: Int,
        genreFilter: SeriesGenre = SeriesGenre.ALL,
        rows: Int = 100
    ): Result<ArchivePageResult> = withContext(Dispatchers.IO) {
        runCatching {
            val collectionQuery = when (genreFilter) {
                SeriesGenre.MOVIES -> "(subject:(thriller OR action OR sci-fi OR mystery OR horror OR adventure OR drama) OR title:(horror OR terror OR thriller OR mystery OR sci-fi OR spanish OR subtitulada)) AND year:[1975 TO 2026] AND (licenseurl:*creativecommons* OR licenseurl:*publicdomain*) -identifier:TikTok* -identifier:youtube*"
                SeriesGenre.HORROR -> MODERN_HORROR_QUERY
                SeriesGenre.ANIMATION -> "collection:(more_animation OR animationandcartoons OR opensource_movies) AND year:[1975 TO 2026] -identifier:TikTok* -identifier:youtube*"
                SeriesGenre.COMEDY -> "(collection:(comedy_films OR opensource_movies) AND year:[1975 TO 2026] AND (licenseurl:*creativecommons* OR licenseurl:*publicdomain*)) -identifier:TikTok* -identifier:youtube*"
                SeriesGenre.DOCUMENTARY, SeriesGenre.NATURE -> "collection:(nasa OR science OR opensource_movies) AND (licenseurl:*creativecommons* OR licenseurl:*publicdomain*) -identifier:TikTok*"
                SeriesGenre.MYSTERY, SeriesGenre.THRILLER -> "(subject:(thriller OR suspense OR mystery OR crime OR horror) OR title:(thriller OR suspense OR mystery OR nightmare OR ghost)) AND year:[1975 TO 2026] AND (licenseurl:*creativecommons* OR licenseurl:*publicdomain*) -identifier:TikTok* -identifier:youtube*"
                SeriesGenre.ACTION -> MODERN_ACTION_QUERY
                SeriesGenre.SCI_FI -> "(subject:(sci-fi OR space OR cyber OR future OR horror) AND year:[1975 TO 2026] AND (licenseurl:*creativecommons* OR licenseurl:*publicdomain*)) -identifier:TikTok* -identifier:youtube*"
                SeriesGenre.ALL -> MODERN_HORROR_QUERY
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
            val fullQuery = "title:(\"$sanitized\") AND year:[1975 TO 2026] AND (licenseurl:*creativecommons* OR licenseurl:*publicdomain*) AND mediatype:movies AND (format:MPEG4 OR format:h.264) -identifier:TikTok* -identifier:youtube*"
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
            val baseCollections = "(licenseurl:*creativecommons* OR licenseurl:*publicdomain*) AND year:[1975 TO 2026] -identifier:TikTok* -identifier:youtube*"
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
                val fallbackQuery = "$MODERN_HORROR_QUERY AND mediatype:movies AND (format:MPEG4 OR format:h.264)"
                val extra = executeArchiveSearch(
                    query = fallbackQuery,
                    page = (country.ordinal % 8) + page,
                    rows = rows,
                    forcedGenre = SeriesGenre.HORROR,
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
            if ("clásico" in lowerCheck || "clasico" in lowerCheck || "silent film" in lowerCheck) continue

            val year = doc.optString("year", "2008")
                .take(4)
                .toIntOrNull() ?: 2008
            if (year < 1973) continue

            val synopsis = rawDesc.take(220).ifBlank {
                "Película de acceso abierto disponible gratis en Archive.org."
            }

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
                    creator = "Archive.org • Licencia Abierta",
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
                "horror" in text || "terror" in text || "ghost" in text ||
                "vampire" in text || "demon" in text || "halloween" in text -> SeriesGenre.HORROR
            "nasa" in text || "space" in text || "science" in text || "apollo" in text -> SeriesGenre.DOCUMENTARY
            "animation" in text || "cartoon" in text -> SeriesGenre.ANIMATION
            "comedy" in text -> SeriesGenre.COMEDY
            "feature_films" in text -> SeriesGenre.MOVIES
            "scifi" in text || "sci-fi" in text || "planet" in text -> SeriesGenre.SCI_FI
            "mystery" in text || "sherlock" in text || "dragnet" in text -> SeriesGenre.MYSTERY
            "thriller" in text || "suspense" in text -> SeriesGenre.THRILLER
            "ranger" in text || "action" in text || "western" in text -> SeriesGenre.ACTION
            else -> SeriesGenre.THRILLER
        }
    }

    private fun encodeParam(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun encodeSegment(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"

        const val MODERN_HORROR_QUERY =
            "(subject:(horror OR terror OR thriller OR suspense OR zombie OR vampire OR ghost OR supernatural OR slasher OR demon OR paranormal OR scary OR occult OR monster OR werewolf OR halloween OR \"horror film\") OR title:(horror OR terror OR zombie OR dead OR demon OR ghost OR haunt OR nightmare OR halloween OR vampire OR thriller OR witch OR exorcist OR scream OR evil OR devil OR phantom OR dracula OR curse OR creature OR mummy OR frankenstein)) AND year:[1975 TO 2026] AND (licenseurl:*creativecommons* OR licenseurl:*publicdomain*) -identifier:TikTok* -identifier:youtube*"

        const val MODERN_ACTION_QUERY =
            "(subject:(action OR \"martial arts\" OR kung fu OR spy OR espionage OR thriller OR sci-fi OR adventure OR superhero OR zombie) OR title:(action OR ninja OR kung fu OR commando OR assassin OR mercenary OR agent OR strike OR mission OR vengeance OR warrior OR hunter OR fury)) AND year:[1975 TO 2026] AND (licenseurl:*creativecommons* OR licenseurl:*publicdomain*) -identifier:TikTok* -identifier:youtube*"
    }
}
