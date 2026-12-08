package com.example.data

import com.example.data.local.CustomChannelEntity
import com.example.model.ChannelCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.UUID
import java.util.concurrent.TimeUnit

data class M3uParseOutput(
    val channels: List<CustomChannelEntity>,
    val extraMirrorsByCanonicalName: Map<String, List<String>> = emptyMap()
)

class M3uPlaylistFetcher {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchAndParse(
        playlistId: String,
        url: String,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false
    ): Result<List<CustomChannelEntity>> =
        fetchAndParseWithMirrors(playlistId, url, maxChannels, skipGeoBlocked, prioritizeSports)
            .map { it.channels }

    suspend fun fetchAndParseWithMirrors(
        playlistId: String,
        url: String,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false
    ): Result<M3uParseOutput> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(url.trim())
                .header("User-Agent", "VexoraTV/1.0 Android")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Error HTTP ${response.code} al cargar la lista")
                }
                val body = response.body?.string()
                    ?: throw IllegalStateException("La lista M3U está vacía")

                val parsed = parseM3uContentWithMirrors(
                    playlistId = playlistId,
                    content = body,
                    maxChannels = maxChannels,
                    skipGeoBlocked = skipGeoBlocked,
                    prioritizeSports = prioritizeSports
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
        prioritizeSports: Boolean = false
    ): List<CustomChannelEntity> = parseM3uContentWithMirrors(
        playlistId = playlistId,
        content = content,
        maxChannels = maxChannels,
        skipGeoBlocked = skipGeoBlocked,
        prioritizeSports = prioritizeSports
    ).channels

    internal fun parseM3uContentWithMirrors(
        playlistId: String,
        content: String,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false
    ): M3uParseOutput {
        val prioritized = mutableListOf<CustomChannelEntity>()
        val secondary = mutableListOf<CustomChannelEntity>()
        val seenUrls = HashSet<String>()
        val seenNames = HashSet<String>()
        val extraMirrors = mutableMapOf<String, MutableList<String>>()
        val lines = content.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()

        var pendingName: String? = null
        var pendingLogo: String? = null
        var pendingGroup: String? = null
        var pendingCountry: String? = null
        var pendingTvgId: String? = null

        var index = 0
        while (index < lines.size && (prioritizeSports || prioritized.size < maxChannels)) {
            val line = lines[index]
            if (line.startsWith("#EXTINF", ignoreCase = true)) {
                pendingLogo = extractAttribute(line, "tvg-logo")
                pendingGroup = extractAttribute(line, "group-title")
                pendingCountry = extractAttribute(line, "tvg-country")
                pendingTvgId = extractAttribute(line, "tvg-id")
                val commaIdx = line.lastIndexOf(',')
                val titleFromComma = if (commaIdx >= 0 && commaIdx + 1 < line.length) {
                    line.substring(commaIdx + 1).trim()
                } else {
                    ""
                }
                pendingName = titleFromComma.ifBlank {
                    extractAttribute(line, "tvg-name") ?: "Canal ${prioritized.size + secondary.size + 1}"
                }
            } else if (!line.startsWith("#")) {
                if (line.startsWith("http://", ignoreCase = true) ||
                    line.startsWith("https://", ignoreCase = true)
                ) {
                    val isGeoBlocked = pendingName?.contains("[Geo-blocked]", ignoreCase = true) == true
                    val normalizedUrl = ChannelDeduplicator.normalizeStreamUrl(line)
                    val channelNum = (600 + prioritized.size + secondary.size + 1).toString()
                    val cleanName = ChannelDeduplicator.cleanDisplayName(
                        pendingName ?: "Canal $channelNum"
                    ).ifBlank { "Canal $channelNum" }
                    val canonicalName = ChannelDeduplicator.canonicalNameKey(cleanName)
                    val isUniqueName = ChannelDeduplicator.isGenericPlaceholderName(canonicalName) ||
                        canonicalName !in seenNames

                    if ((!skipGeoBlocked || !isGeoBlocked) && normalizedUrl !in seenUrls) {
                        if (isUniqueName) {
                            seenUrls.add(normalizedUrl)
                            if (!ChannelDeduplicator.isGenericPlaceholderName(canonicalName)) {
                                seenNames.add(canonicalName)
                            }
                            val category = mapGroupToCategory(pendingGroup)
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
                                "laliga" in lowerName ||
                                "champions" in lowerName ||
                                "premier" in lowerName ||
                                "bundesliga" in lowerName ||
                                "serie a" in lowerName ||
                                "ligue 1" in lowerName ||
                                "liga mx" in lowerName ||
                                "fifa" in lowerName ||
                                "madrid" in lowerName ||
                                "barca" in lowerName ||
                                "betis" in lowerName ||
                                "teledeporte" in lowerName ||
                                "esport3" in lowerName ||
                                "bein" in lowerName ||
                                "claro sports" in lowerName
                            val resolvedEntity = if (matchesSportsName && category != ChannelCategory.SPORTS) {
                                entity.copy(categoryName = ChannelCategory.SPORTS.name)
                            } else {
                                entity
                            }
                            val isPriority = !prioritizeSports ||
                                resolvedEntity.categoryName == ChannelCategory.SPORTS.name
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
            }
            index++
        }
        val finalChannels = if (prioritizeSports) {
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
        val regex = Regex("""$key="([^"]*)"""", RegexOption.IGNORE_CASE)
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
            "mx" -> "México"
            "es" -> "España"
            "ar" -> "Argentina"
            "co" -> "Colombia"
            "cl" -> "Chile"
            "pe" -> "Perú"
            "us" -> "Estados Unidos"
            "uk", "gb" -> "Reino Unido"
            "fr" -> "Francia"
            "de" -> "Alemania"
            "it" -> "Italia"
            "br" -> "Brasil"
            else -> null
        }
    }

    private fun mapGroupToCategory(group: String?): ChannelCategory {
        val g = group?.lowercase().orEmpty()
        return when {
            "news" in g || "notic" in g -> ChannelCategory.NEWS
            "movie" in g || "cine" in g || "film" in g || "classic" in g -> ChannelCategory.MOVIES
            "doc" in g || "scien" in g || "cultur" in g || "educat" in g -> ChannelCategory.DOCUMENTARY
            "sport" in g || "deport" in g || "football" in g || "futbol" in g ||
                "fútbol" in g || "soccer" in g -> ChannelCategory.SPORTS
            "music" in g || "músic" in g -> ChannelCategory.MUSIC
            "entertain" in g || "entreten" in g || "general" in g ||
                "kid" in g || "anim" in g || "comedy" in g || "family" in g -> ChannelCategory.ENTERTAINMENT
            else -> ChannelCategory.ENTERTAINMENT
        }
    }
}
