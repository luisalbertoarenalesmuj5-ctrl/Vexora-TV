package com.example.data

import com.example.model.TvChannel
import java.text.Normalizer

object ChannelDeduplicator {

    private val diacriticsRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val bracketTagRegex = Regex("\\[[^\\]]*\\]")
    private val freeTvSymbolsRegex = Regex("[ⓈⓎⒼⒶⒷⒸⒹⒺⒻⒽⒾⒿⓀⓁⓂⓃⓄⓅⓆⓇⓉⓊⓋⓌⓍⓏ]+")
    private val technicalParenTagRegex = Regex(
        "\\(\\s*(?:1080p|720p|576p|540p|480p|360p|240p|2160p|4k|uhd|fhd|full\\s*hd|hd|sd|lq|hq|hevc|h\\.?264|h\\.?265|hls|dash|geo-?blocked|24/7|24x7|not\\s*24/7|alt|backup|mirror|opt(?:ion)?\\s*\\d*|feed\\s*\\d*|stream\\s*\\d*|auto|aac|es|us|uk|gb|mx|ar|co|cl|pe|gt|de|fr|it|pt|br|latam|intl)(?:[\\s,/|\\-]+(?:1080p|720p|480p|hd|sd|fhd|uhd|4k|geo-?blocked|backup|alt|\\d+))*\\s*\\)",
        RegexOption.IGNORE_CASE
    )
    private val wordTechTokenRegex = Regex(
        "\\b(?:1080p|720p|576p|540p|480p|360p|240p|2160p|4k|uhd|fhd|full\\s*hd|hd|sd|lq|hq|hdtv|hevc|h264|h265|hls|dash|backup|mirror|alt|option\\s*\\d*|opt\\s*\\d*)\\b",
        RegexOption.IGNORE_CASE
    )
    private val trailing247Regex = Regex("(?:\\s+|[-|:]\\s*)(?:24/7|24x7)\\s*$", RegexOption.IGNORE_CASE)
    private val nonAlnumRegex = Regex("[^a-z0-9]+")
    private val multiSpaceRegex = Regex("\\s+")
    private val genericPlaceholderRegex = Regex("canal\\d+")

    fun cleanDisplayName(rawName: String): String {
        return rawName
            .replace(bracketTagRegex, " ")
            .replace(freeTvSymbolsRegex, " ")
            .replace(technicalParenTagRegex, " ")
            .replace(multiSpaceRegex, " ")
            .trim()
            .trimEnd('-', '|', ':')
            .trim()
    }

    fun normalizeStreamUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ""
        val noFragment = trimmed.substringBefore('#')
        val normalizedScheme = when {
            noFragment.startsWith("https://", ignoreCase = true) ->
                "http://" + noFragment.substring(8)
            noFragment.startsWith("http://", ignoreCase = true) ->
                "http://" + noFragment.substring(7)
            else -> noFragment
        }
        return normalizedScheme.trimEnd('/')
    }

    fun canonicalNameKey(rawName: String): String {
        val asciiLower = Normalizer.normalize(rawName, Normalizer.Form.NFD)
            .replace(diacriticsRegex, "")
            .lowercase()
        return asciiLower
            .replace(bracketTagRegex, " ")
            .replace(freeTvSymbolsRegex, " ")
            .replace(technicalParenTagRegex, " ")
            .replace(trailing247Regex, " ")
            .replace(wordTechTokenRegex, " ")
            .replace(nonAlnumRegex, "")
    }

    fun isGenericPlaceholderName(canonicalKey: String): Boolean {
        return canonicalKey.isEmpty() || genericPlaceholderRegex.matches(canonicalKey)
    }

    fun deduplicate(channels: List<TvChannel>): List<TvChannel> {
        if (channels.size <= 1) return channels
        val seenIds = HashSet<String>(channels.size)
        val seenUrls = HashSet<String>(channels.size)
        val resultIndexByName = HashMap<String, Int>(channels.size)
        val result = ArrayList<TvChannel>(channels.size)

        for (channel in channels) {
            if (!seenIds.add(channel.id)) {
                continue
            }
            val urlKey = normalizeStreamUrl(channel.streamUrl)
            if (urlKey.isNotEmpty() && !seenUrls.add(urlKey)) {
                continue
            }
            val nameKey = canonicalNameKey(channel.name)
            if (!isGenericPlaceholderName(nameKey)) {
                val existingIdx = resultIndexByName[nameKey]
                if (existingIdx != null) {
                    val existing = result[existingIdx]
                    val incomingMirrors = listOf(channel.streamUrl) +
                        StreamResilienceEngine.parseMirrorUrls(channel.fallbackStreamUrl)

                    // Prefer HTTPS primary stream if existing primary is HTTP and incoming is HTTPS
                    val upgradeToHttps = existing.streamUrl.startsWith("http://", ignoreCase = true) &&
                        channel.streamUrl.startsWith("https://", ignoreCase = true)

                    val newPrimary = if (upgradeToHttps) channel.streamUrl else existing.streamUrl
                    val combinedExtra = if (upgradeToHttps) {
                        listOf(existing.streamUrl) +
                            StreamResilienceEngine.parseMirrorUrls(existing.fallbackStreamUrl) +
                            StreamResilienceEngine.parseMirrorUrls(channel.fallbackStreamUrl)
                    } else {
                        incomingMirrors
                    }
                    val mergedFallback = StreamResilienceEngine.mergeBackupUrls(
                        primaryUrl = newPrimary,
                        existingFallback = if (upgradeToHttps) null else existing.fallbackStreamUrl,
                        additionalUrls = combinedExtra
                    )
                    result[existingIdx] = existing.copy(
                        streamUrl = newPrimary,
                        fallbackStreamUrl = mergedFallback
                    )
                    continue
                }
                resultIndexByName[nameKey] = result.size
            }
            result.add(channel)
        }
        return result
    }
}
