package com.example.data

import com.example.R
import com.example.model.Episode
import com.example.model.SeriesGenre
import com.example.model.TvSeries
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class ArchiveCatalogFetcher {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val blockedKeywords = setOf(
        "sex", "nude", "naked", "porn", "xxx", "adult", "erotic",
        "molester", "bloody", "fetish", "strip", "playboy", "hentai"
    )

    suspend fun fetchPublicDomainSeriesPage(
        page: Int,
        genreFilter: SeriesGenre = SeriesGenre.ALL,
        rows: Int = 24
    ): Result<List<TvSeries>> = withContext(Dispatchers.IO) {
        runCatching {
            val collectionQuery = when (genreFilter) {
                SeriesGenre.ANIMATION -> "collection:(more_animation OR animationandcartoons)"
                SeriesGenre.COMEDY -> "collection:(comedy_films OR more_animation)"
                SeriesGenre.DOCUMENTARY, SeriesGenre.NATURE -> "collection:(nasa OR science)"
                SeriesGenre.MYSTERY -> "collection:(film_noir OR mystery OR feature_films)"
                SeriesGenre.CLASSICS, SeriesGenre.ACTION -> "collection:(classic_tv OR silent_films)"
                SeriesGenre.SCI_FI -> "collection:(SciFi_Horror OR nasa)"
                SeriesGenre.ALL -> "collection:(classic_tv OR more_animation OR nasa OR silent_films OR comedy_films)"
            }
            val fullQuery = "$collectionQuery AND mediatype:movies AND (format:MPEG4 OR format:h.264)"
            val encodedQ = encodeParam(fullQuery)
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
                val docs = root.optJSONObject("response")?.optJSONArray("docs")
                    ?: return@use emptyList()

                val results = mutableListOf<TvSeries>()
                for (i in 0 until docs.length()) {
                    val doc = docs.optJSONObject(i) ?: continue
                    val identifier = doc.optString("identifier").trim()
                    val title = doc.optString("title").trim()
                    if (identifier.isBlank() || title.isBlank()) continue

                    val lowerCheck = "$identifier $title".lowercase()
                    if (blockedKeywords.any { it in lowerCheck }) continue

                    val rawDesc = doc.optString("description", "")
                        .replace(Regex("<[^>]*>"), " ")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                    val synopsis = rawDesc.take(220).ifBlank {
                        "Serie o película de dominio público disponible gratis en el archivo abierto de Vexora TV."
                    }
                    val year = doc.optString("year", "1960")
                        .take(4)
                        .toIntOrNull() ?: 1960

                    val genre = if (genreFilter != SeriesGenre.ALL) {
                        genreFilter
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
                            ratingLabel = "Gratis • Archivo",
                            creator = "Internet Archive • Dominio Público",
                            synopsis = synopsis,
                            posterResId = fallbackArt,
                            bannerResId = fallbackArt,
                            posterUrl = poster,
                            bannerUrl = poster,
                            archiveIdentifier = identifier,
                            episodesLoaded = false,
                            episodes = listOf(
                                Episode(
                                    id = "${seriesId}_ep_1",
                                    seriesId = seriesId,
                                    season = 1,
                                    episodeNumber = 1,
                                    title = "$title (Episodio 1)",
                                    description = synopsis,
                                    durationLabel = "Completo",
                                    durationSeconds = 900L,
                                    streamUrl = "https://archive.org/download/$identifier/${encodeSegment(identifier)}_512kb.mp4",
                                    fallbackStreamUrl = "https://cdn.theoplayer.com/video/sintel/nosubs.m3u8"
                                )
                            )
                        )
                    )
                }
                results
            }
        }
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
                    throw IllegalStateException("Error HTTP ${response.code} cargando episodios")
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

                // Prefer clean non-.ia.mp4 unless only .ia.mp4 exist, and deduplicate _512kb vs HD
                val primaryFiles = allMp4Names.filter { !it.first.endsWith(".ia.mp4") }
                    .ifEmpty { allMp4Names }

                val grouped = primaryFiles
                    .sortedBy { it.first }
                    .take(40)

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
                        .ifBlank { "$fallbackTitle - Episodio ${idx + 1}" }

                    val encodedFile = fileName.split('/').joinToString("/") { encodeSegment(it) }
                    val durLabel = if (lengthSec >= 60L) {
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
                        description = "Episodio ${idx + 1} • Dominio público en Archive.org",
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
            "nasa" in text || "space" in text || "science" in text || "apollo" in text -> SeriesGenre.DOCUMENTARY
            "animation" in text || "cartoon" in text || "popeye" in text || "bosko" in text -> SeriesGenre.ANIMATION
            "comedy" in text || "chaplin" in text || "keaton" in text -> SeriesGenre.COMEDY
            "scifi" in text || "sci-fi" in text || "planet" in text || "robot" in text -> SeriesGenre.SCI_FI
            "noir" in text || "mystery" in text || "sherlock" in text || "horror" in text -> SeriesGenre.MYSTERY
            "ranger" in text || "action" in text || "western" in text || "bonanza" in text -> SeriesGenre.ACTION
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
