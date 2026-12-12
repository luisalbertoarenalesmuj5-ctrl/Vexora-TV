package com.example.data

import com.example.data.local.CustomChannelEntity
import com.example.model.ChannelCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.UUID
import java.util.concurrent.TimeUnit

data class M3uParseOutput(
    val channels: List<CustomChannelEntity>,
    val extraMirrorsByCanonicalName: Map<String, List<String>> = emptyMap()
)

class M3uPlaylistFetcher {

    companion object {
        private const val MAX_M3U_BYTES = 5 * 1024 * 1024L
        private const val MAX_SCANNED_CHANNELS_PRIORITY = 6_000

        private val sharedDispatcher = Dispatcher().apply {
            maxRequests = 8
            maxRequestsPerHost = 3
        }

        private val sharedClient = OkHttpClient.Builder()
            .dispatcher(sharedDispatcher)
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(16, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()

        private val attrLogoRegex = Regex("""tvg-logo="([^"]*)"""", RegexOption.IGNORE_CASE)
        private val attrGroupRegex = Regex("""group-title="([^"]*)"""", RegexOption.IGNORE_CASE)
        private val attrCountryRegex = Regex("""tvg-country="([^"]*)"""", RegexOption.IGNORE_CASE)
        private val attrTvgIdRegex = Regex("""tvg-id="([^"]*)"""", RegexOption.IGNORE_CASE)
        private val attrTvgNameRegex = Regex("""tvg-name="([^"]*)"""", RegexOption.IGNORE_CASE)
        private val attrHttpUaRegex = Regex("""http-user-agent="([^"]*)"""", RegexOption.IGNORE_CASE)
        private val attrHttpRefRegex = Regex("""http-referr?er="([^"]*)"""", RegexOption.IGNORE_CASE)

        private val attributeRegexMap = mapOf(
            "tvg-logo" to attrLogoRegex,
            "group-title" to attrGroupRegex,
            "tvg-country" to attrCountryRegex,
            "tvg-id" to attrTvgIdRegex,
            "tvg-name" to attrTvgNameRegex,
            "http-user-agent" to attrHttpUaRegex,
            "http-referrer" to attrHttpRefRegex
        )
    }

    suspend fun fetchAndParse(
        playlistId: String,
        url: String,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false,
        prioritizeCategory: ChannelCategory? = null
    ): Result<List<CustomChannelEntity>> =
        fetchAndParseWithMirrors(playlistId, url, maxChannels, skipGeoBlocked, prioritizeSports, prioritizeCategory)
            .map { it.channels }

    suspend fun fetchAndParseWithMirrors(
        playlistId: String,
        url: String,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false,
        prioritizeCategory: ChannelCategory? = null
    ): Result<M3uParseOutput> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(url.trim())
                .header("User-Agent", "VexoraTV/1.0 Android")
                .build()

            sharedClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Error HTTP ${response.code} al cargar la lista")
                }
                val rawBody = response.body
                    ?: throw IllegalStateException("La lista M3U está vacía")
                val source = rawBody.source()
                var bytesRead = 0L
                val lineSequence = sequence {
                    while (bytesRead < MAX_M3U_BYTES) {
                        val rawLine = source.readUtf8Line() ?: break
                        bytesRead += rawLine.length + 1L
                        val trimmed = rawLine.trim()
                        if (trimmed.isNotEmpty()) {
                            yield(trimmed)
                        }
                    }
                }

                val parsed = parseM3uSequenceWithMirrors(
                    playlistId = playlistId,
                    lines = lineSequence,
                    maxChannels = maxChannels,
                    skipGeoBlocked = skipGeoBlocked,
                    prioritizeSports = prioritizeSports,
                    prioritizeCategory = prioritizeCategory
                )
                if (parsed.channels.isEmpty()) {
                    throw IllegalStateException("No se encontraron canales válidos en la lista M3U")
                }
                parsed
            }
        }
    }

    internal fun parseM3uContent(
        playlistId: String,
        content: String,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false,
        prioritizeCategory: ChannelCategory? = null
    ): List<CustomChannelEntity> = parseM3uContentWithMirrors(
        playlistId = playlistId,
        content = content,
        maxChannels = maxChannels,
        skipGeoBlocked = skipGeoBlocked,
        prioritizeSports = prioritizeSports,
        prioritizeCategory = prioritizeCategory
    ).channels

    internal fun parseM3uContentWithMirrors(
        playlistId: String,
        content: String,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false,
        prioritizeCategory: ChannelCategory? = null
    ): M3uParseOutput = parseM3uSequenceWithMirrors(
        playlistId = playlistId,
        lines = content.lineSequence().map { it.trim() }.filter { it.isNotEmpty() },
        maxChannels = maxChannels,
        skipGeoBlocked = skipGeoBlocked,
        prioritizeSports = prioritizeSports,
        prioritizeCategory = prioritizeCategory
    )

    private fun parseM3uSequenceWithMirrors(
        playlistId: String,
        lines: Sequence<String>,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false,
        prioritizeCategory: ChannelCategory? = null
    ): M3uParseOutput {
        val hasPriorityMode = prioritizeSports || prioritizeCategory != null
        val prioritized = mutableListOf<CustomChannelEntity>()
        val secondary = mutableListOf<CustomChannelEntity>()
        val seenUrls = HashSet<String>()
        val seenNames = HashSet<String>()
        val extraMirrors = mutableMapOf<String, MutableList<String>>()

        var pendingName: String? = null
        var pendingLogo: String? = null
        var pendingGroup: String? = null
        var pendingCountry: String? = null
        var pendingTvgId: String? = null
        var pendingUserAgent: String? = null
        var pendingReferrer: String? = null
        var pendingOrigin: String? = null

        var scannedStreams = 0
        val iterator = lines.iterator()
        while (iterator.hasNext() &&
            if (hasPriorityMode) {
                prioritized.size < maxChannels && scannedStreams < MAX_SCANNED_CHANNELS_PRIORITY
            } else {
                prioritized.size < maxChannels
            }
        ) {
            val line = iterator.next()
            if (line.startsWith("#EXTINF", ignoreCase = true)) {
                pendingLogo = extractAttribute(line, "tvg-logo")
                pendingGroup = extractAttribute(line, "group-title")
                pendingCountry = extractAttribute(line, "tvg-country")
                pendingTvgId = extractAttribute(line, "tvg-id")
                pendingUserAgent = extractAttribute(line, "http-user-agent")?.takeIf { it.isNotBlank() }
                pendingReferrer = extractAttribute(line, "http-referrer")?.takeIf { it.isNotBlank() }
                pendingOrigin = null
                val commaIdx = line.lastIndexOf(',')
                val titleFromComma = if (commaIdx >= 0 && commaIdx + 1 < line.length) {
                    line.substring(commaIdx + 1).trim()
                } else {
                    ""
                }
                pendingName = titleFromComma.ifBlank {
                    extractAttribute(line, "tvg-name") ?: "Canal ${prioritized.size + secondary.size + 1}"
                }
            } else if (line.startsWith("#EXTVLCOPT:", ignoreCase = true)) {
                val opt = line.substringAfter(":", "").trim()
                val lowerOpt = opt.lowercase()
                when {
                    lowerOpt.startsWith("http-user-agent=") -> {
                        pendingUserAgent = opt.substringAfter("=").trim().trim('"').takeIf { it.isNotBlank() }
                    }
                    lowerOpt.startsWith("http-referrer=") || lowerOpt.startsWith("http-referer=") -> {
                        pendingReferrer = opt.substringAfter("=").trim().trim('"').takeIf { it.isNotBlank() }
                    }
                    lowerOpt.startsWith("http-origin=") -> {
                        pendingOrigin = opt.substringAfter("=").trim().trim('"').takeIf { it.isNotBlank() }
                    }
                }
            } else if (line.startsWith("#KODIPROP:inputstream.adaptive.stream_headers=", ignoreCase = true)) {
                val rawParams = line.substringAfter("=", "")
                rawParams.split("&").forEach { pair ->
                    val k = pair.substringBefore("=").trim().lowercase()
                    val rawV = pair.substringAfter("=", "").trim().trim('"')
                    val v = runCatching { java.net.URLDecoder.decode(rawV, "UTF-8") }
                        .getOrDefault(rawV)
                        .trim()
                    if (v.isNotBlank()) {
                        when (k) {
                            "user-agent" -> pendingUserAgent = v
                            "referer", "referrer" -> pendingReferrer = v
                            "origin" -> pendingOrigin = v
                        }
                    }
                }
            } else if (!line.startsWith("#")) {
                scannedStreams++
                if (line.startsWith("http://", ignoreCase = true) ||
                    line.startsWith("https://", ignoreCase = true)
                ) {
                    val requestHeaders = StreamRequestHeaders(
                        userAgent = pendingUserAgent,
                        referrer = pendingReferrer,
                        origin = pendingOrigin
                    )
                    if (!requestHeaders.isEmpty()) {
                        StreamResilienceEngine.registerStreamHeaders(line, requestHeaders)
                    }
                    val isGeoBlocked = pendingName?.contains("[Geo-blocked]", ignoreCase = true) == true
                    val hasUnresolvedMacros = "[DEVICE_ID]" in line ||
                        "[IP]" in line ||
                        "[UA]" in line ||
                        "[APP_BUNDLE]" in line
                    val normalizedUrl = ChannelDeduplicator.normalizeStreamUrl(line)
                    val channelNum = (600 + prioritized.size + secondary.size + 1).toString()
                    val cleanName = ChannelDeduplicator.cleanDisplayName(
                        pendingName ?: "Canal $channelNum"
                    ).ifBlank { "Canal $channelNum" }
                    val canonicalName = ChannelDeduplicator.canonicalNameKey(cleanName)
                    val isUniqueName = ChannelDeduplicator.isGenericPlaceholderName(canonicalName) ||
                        canonicalName !in seenNames

                    if (!hasUnresolvedMacros && (!skipGeoBlocked || !isGeoBlocked) && normalizedUrl !in seenUrls) {
                        if (isUniqueName) {
                            seenUrls.add(normalizedUrl)
                            if (!ChannelDeduplicator.isGenericPlaceholderName(canonicalName)) {
                                seenNames.add(canonicalName)
                            }
                            val category = mapGroupToCategory(pendingGroup, cleanName)
                            val resolvedCountry = pendingCountry?.takeIf { it.isNotBlank() }
                                ?: inferCountryLabelFromTvgId(pendingTvgId)
                                ?: "Global"
                            val entity = CustomChannelEntity(
                                id = "m3u_${playlistId}_${UUID.randomUUID().toString().take(8)}",
                                playlistId = playlistId,
                                number = channelNum,
                                name = cleanName,
                                categoryName = category.name,
                                country = resolvedCountry,
                                language = "Multilingüe / Español",
                                streamUrl = line,
                                logoUrl = pendingLogo?.takeIf { it.startsWith("http") }
                            )
                            val lowerName = entity.name.lowercase()
                            val matchesSportsName = "sport" in lowerName ||
                                "deport" in lowerName ||
                                "futbol" in lowerName ||
                                "fútbol" in lowerName ||
                                "football" in lowerName ||
                                "soccer" in lowerName ||
                                "gol" in lowerName ||
                                "golazo" in lowerName ||
                                "laliga" in lowerName ||
                                "liga nacional" in lowerName ||
                                "liga guate" in lowerName ||
                                "antigua sports" in lowerName ||
                                "tigo sports" in lowerName ||
                                "champions" in lowerName ||
                                "uefa" in lowerName ||
                                "europa league" in lowerName ||
                                "premier" in lowerName ||
                                "bundesliga" in lowerName ||
                                "serie a" in lowerName ||
                                "ligue 1" in lowerName ||
                                "liga mx" in lowerName ||
                                "fifa" in lowerName ||
                                "madrid" in lowerName ||
                                "barca" in lowerName ||
                                "barça" in lowerName ||
                                "barcelona" in lowerName ||
                                "sevilla" in lowerName ||
                                "atleti" in lowerName ||
                                "vinx" in lowerName ||
                                "rfef" in lowerName ||
                                "betis" in lowerName ||
                                "teledeporte" in lowerName ||
                                "esport3" in lowerName ||
                                "bein" in lowerName ||
                                "claro sports" in lowerName ||
                                "cbs sports" in lowerName ||
                                "fox sports" in lowerName ||
                                "fox deportes" in lowerName ||
                                "fs1" in lowerName ||
                                "fs2" in lowerName ||
                                "nbc sports" in lowerName ||
                                "espn" in lowerName ||
                                "the ocho" in lowerName ||
                                "stadium" in lowerName ||
                                "tudn" in lowerName ||
                                "acc digital" in lowerName ||
                                "mls" in lowerName ||
                                "nfl" in lowerName ||
                                "mlb" in lowerName ||
                                "nba" in lowerName ||
                                "nhl" in lowerName
                            val resolvedEntity = if (matchesSportsName && category != ChannelCategory.SPORTS) {
                                entity.copy(categoryName = ChannelCategory.SPORTS.name)
                            } else {
                                entity
                            }
                            val isFoxSignal = "fox" in lowerName || "livenow" in lowerName
                            val isPriority = when {
                                prioritizeCategory == ChannelCategory.ESPN_PRO ->
                                    "espn" in lowerName || "the ocho" in lowerName
                                prioritizeCategory != null ->
                                    resolvedEntity.categoryName == prioritizeCategory.name ||
                                        isFoxSignal ||
                                        (prioritizeCategory == ChannelCategory.HORROR &&
                                            resolvedEntity.categoryName == ChannelCategory.MOVIES.name &&
                                            ("pluto" in lowerName || "amc" in lowerName || "cine" in lowerName || "runtime" in lowerName))
                                prioritizeSports -> resolvedEntity.categoryName == ChannelCategory.SPORTS.name || isFoxSignal
                                else -> true
                            }
                            if (isPriority) {
                                if (prioritized.size < maxChannels) {
                                    prioritized.add(resolvedEntity)
                                }
                            } else if (secondary.size < maxChannels) {
                                secondary.add(resolvedEntity)
                            }
                        } else if (!ChannelDeduplicator.isGenericPlaceholderName(canonicalName)) {
                            // Retain alternate stream quality / mirror URL inside same playlist!
                            seenUrls.add(normalizedUrl)
                            extraMirrors.getOrPut(canonicalName) { mutableListOf() }.add(line)
                        }
                    }
                }
                pendingName = null
                pendingLogo = null
                pendingGroup = null
                pendingCountry = null
                pendingTvgId = null
                pendingUserAgent = null
                pendingReferrer = null
                pendingOrigin = null
            }
        }
        val finalChannels = if (hasPriorityMode) {
            (prioritized + secondary).take(maxChannels)
        } else {
            prioritized
        }
        return M3uParseOutput(
            channels = finalChannels,
            extraMirrorsByCanonicalName = extraMirrors
        )
    }

    private fun extractAttribute(line: String, key: String): String? {
        val regex = attributeRegexMap[key.lowercase()]
            ?: Regex("""${Regex.escape(key)}="([^"]*)"""", RegexOption.IGNORE_CASE)
        return regex.find(line)?.groupValues?.getOrNull(1)?.trim()
    }

    private fun inferCountryLabelFromTvgId(tvgId: String?): String? {
        val code = tvgId
            ?.substringAfter('.', "")
            ?.substringBefore('@')
            ?.lowercase()
            ?.trim()
            ?: return null
        return when (code) {
            "gt" -> "Guatemala"
            "sv" -> "El Salvador"
            "hn" -> "Honduras"
            "cr" -> "Costa Rica"
            "pa" -> "Panamá"
            "ni" -> "Nicaragua"
            "do" -> "Rep. Dominicana"
            "mx" -> "México"
            "es" -> "España"
            "ar" -> "Argentina"
            "co" -> "Colombia"
            "cl" -> "Chile"
            "pe" -> "Perú"
            "ec" -> "Ecuador"
            "uy" -> "Uruguay"
            "py" -> "Paraguay"
            "ve" -> "Venezuela"
            "us" -> "Estados Unidos"
            "ca" -> "Canadá"
            "uk", "gb" -> "Reino Unido"
            "fr" -> "Francia"
            "de" -> "Alemania"
            "it" -> "Italia"
            "pt" -> "Portugal"
            "br" -> "Brasil"
            "jp" -> "Japón"
            "kr" -> "Corea del Sur"
            "in" -> "India"
            "au" -> "Australia"
            "za" -> "Sudáfrica / África"
            else -> null
        }
    }

    private fun mapGroupToCategory(group: String?, channelName: String? = null): ChannelCategory {
        val g = group?.lowercase().orEmpty()
        val n = channelName?.lowercase().orEmpty()
        val combined = "$g $n"
        return when {
            "horror" in combined || "terror" in combined || "gore" in combined ||
                "slasher" in combined || "zombi" in combined || "psycho" in combined ||
                "thriller" in combined || "suspens" in combined || "ultratumba" in combined ||
                "scream" in combined || "fright" in combined || "scary" in combined ||
                "haunt" in combined || "ghost" in combined || "crimen" in combined ||
                "crime" in combined || "misterio" in combined || "mystery" in combined ->
                ChannelCategory.HORROR
            "series" in g || "novela" in n || "k-drama" in n || "pluto tv series" in n ||
                "serie " in n || "series" in n || "star trek" in n || "andromeda" in n ||
                "comisario" in n || "midsomer" in n || "csi" in n || "blue bloods" in n ||
                "drama" in combined || "classic" in g ->
                ChannelCategory.SERIES
            "news" in combined || "notic" in combined || "guatevision" in n || "prensa" in n -> ChannelCategory.NEWS
            "movie" in g || "cine" in combined || "film" in combined ||
                "pelic" in combined || "pelíc" in combined || "runtime" in n ->
                ChannelCategory.MOVIES
            "doc" in g || "scien" in g || "cultur" in g || "educat" in g ->
                ChannelCategory.DOCUMENTARY
            "sport" in g || "deport" in g || "football" in g || "futbol" in g ||
                "fútbol" in g || "soccer" in g ->
                ChannelCategory.SPORTS
            "music" in g || "músic" in g -> ChannelCategory.MUSIC
            "entertain" in g || "entreten" in g || "general" in g ||
                "kid" in g || "anim" in g || "comedy" in g || "family" in g ->
                ChannelCategory.ENTERTAINMENT
            else -> ChannelCategory.ENTERTAINMENT
        }
    }
}
