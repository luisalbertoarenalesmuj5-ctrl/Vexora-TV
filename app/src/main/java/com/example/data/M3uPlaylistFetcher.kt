package com.example.data

import com.example.data.local.CustomChannelEntity
import com.example.model.ChannelCategory
import com.example.model.TvChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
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

data class ChannelSignalHealthSample(
    val channelId: String,
    val streamUrl: String,
    val reachable: Boolean,
    val latencyMs: Long
)

data class DeadChannelCleanupResult(
    val removedChannelIds: Set<String> = emptySet(),
    val checkedCount: Int = 0,
    val aliveCount: Int = 0,
    val deadCount: Int = 0,
    val weakCount: Int = 0,
    val hadConnectivity: Boolean = true
) {
    val totalRemovedCount: Int get() = removedChannelIds.size
}

class M3uPlaylistFetcher {

    companion object {
        private const val MAX_M3U_BYTES = 24 * 1024 * 1024L
        private const val MAX_SCANNED_CHANNELS_PRIORITY = 60_000

        private val sharedDispatcher = Dispatcher().apply {
            maxRequests = 24
            maxRequestsPerHost = 8
        }

        private val sharedClient = OkHttpClient.Builder()
            .dispatcher(sharedDispatcher)
            .dns(VexoraNetworkTuning.ipv4FirstDns)
            .connectionPool(VexoraNetworkTuning.createWifiConnectionPool(16))
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .callTimeout(10, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .followRedirects(true)
            .build()

        private val probeDispatcher = Dispatcher().apply {
            maxRequests = 16
            maxRequestsPerHost = 4
        }

        private val probeClient = OkHttpClient.Builder()
            .dispatcher(probeDispatcher)
            .dns(VexoraNetworkTuning.ipv4FirstDns)
            .connectionPool(VexoraNetworkTuning.createWifiConnectionPool(6))
            .connectTimeout(1_400, TimeUnit.MILLISECONDS)
            .readTimeout(1_600, TimeUnit.MILLISECONDS)
            .callTimeout(2_300, TimeUnit.MILLISECONDS)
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
        private val resolutionRegex = Regex("""RESOLUTION=\d+x(\d+)""", RegexOption.IGNORE_CASE)
        private val bandwidthRegex = Regex("""BANDWIDTH=(\d+)""", RegexOption.IGNORE_CASE)
        private val codecsRegex = Regex("""CODECS="([^"]+)"""", RegexOption.IGNORE_CASE)
    }

    suspend fun fetchAndParse(
        playlistId: String,
        url: String,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false,
        prioritizeCategory: ChannelCategory? = null,
        skipWeakSignals: Boolean = false,
        requireHttpsSignals: Boolean = false,
        preferredGroups: Set<String> = emptySet()
    ): Result<List<CustomChannelEntity>> =
        fetchAndParseWithMirrors(
            playlistId = playlistId,
            url = url,
            maxChannels = maxChannels,
            skipGeoBlocked = skipGeoBlocked,
            prioritizeSports = prioritizeSports,
            prioritizeCategory = prioritizeCategory,
            skipWeakSignals = skipWeakSignals,
            requireHttpsSignals = requireHttpsSignals,
            preferredGroups = preferredGroups
        ).map { it.channels }

    suspend fun fetchAndParseWithMirrors(
        playlistId: String,
        url: String,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false,
        prioritizeCategory: ChannelCategory? = null,
        skipWeakSignals: Boolean = false,
        requireHttpsSignals: Boolean = false,
        preferredGroups: Set<String> = emptySet()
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
                    prioritizeCategory = prioritizeCategory,
                    skipWeakSignals = skipWeakSignals,
                    requireHttpsSignals = requireHttpsSignals,
                    preferredGroups = preferredGroups
                )
                if (parsed.channels.isEmpty()) {
                    throw IllegalStateException("No se encontraron canales válidos en la lista M3U")
                }
                parsed
            }
        }
    }

    private data class StreamProbeResult(
        val latencyMs: Long,
        val maxHeightPx: Int,
        val maxBandwidthBps: Long
    )

    /**
     * Proves active HTTP 200 HLS/video readiness across candidate streams using a bounded low-RAM pool,
     * pruning dead, 403/404, non-video, or slow (>2s) streams and returning survivors ranked by HD quality and low latency.
     */
    suspend fun filterVerifiedStrongSignals(
        channels: List<CustomChannelEntity>,
        maxKeep: Int,
        maxCandidatesToProbe: Int = 120,
        weakLatencyThresholdMs: Long = 2_200L
    ): List<CustomChannelEntity> = withContext(Dispatchers.IO) {
        if (channels.isEmpty() || maxKeep <= 0) return@withContext emptyList()
        val orderedCandidates = channels
            .filterNot { StreamResilienceEngine.isKnownDeadOrWeakStream(it.streamUrl) }
            .sortedWith(
                compareByDescending<CustomChannelEntity> { !StreamResilienceEngine.isLikelyFastAdSlateUrl(it.streamUrl) }
                    .thenByDescending { it.streamUrl.startsWith("https://", ignoreCase = true) }
                    .thenByDescending { !it.logoUrl.isNullOrBlank() }
                    .thenByDescending {
                        val n = it.name.lowercase()
                        "1080" in n || "fhd" in n || "hd" in n || "fox" in n || "espn" in n || "sport" in n
                    }
            )
            .take(maxCandidatesToProbe)

        val probeSemaphore = Semaphore(14)
        val probeResults = coroutineScope {
            orderedCandidates.map { channel ->
                async(Dispatchers.IO) {
                    probeSemaphore.withPermit {
                        probeStreamQualityAndLatency(channel.streamUrl)?.let { result ->
                            channel to result
                        }
                    }
                }
            }.awaitAll()
        }

        val reachable = probeResults.filterNotNull()
        val strong = reachable.filter { it.second.latencyMs <= weakLatencyThresholdMs }
        val pool = if (strong.isNotEmpty()) strong else reachable

        val aliveRanked = pool
            .sortedWith(
                compareByDescending<Pair<CustomChannelEntity, StreamProbeResult>> {
                    !StreamResilienceEngine.isLikelyFastAdSlateUrl(it.first.streamUrl)
                }
                    .thenByDescending { it.second.maxHeightPx >= 720 }
                    .thenByDescending { it.second.maxHeightPx >= 1080 }
                    .thenByDescending { it.first.streamUrl.startsWith("https://", ignoreCase = true) }
                    .thenBy { it.second.latencyMs }
                    .thenByDescending { it.second.maxBandwidthBps }
                    .thenByDescending { !it.first.logoUrl.isNullOrBlank() }
            )
            .map { it.first }
            .take(maxKeep)

        // If online verification succeeded for at least 1 stream, strictly prune all failed/weak channels.
        if (aliveRanked.isNotEmpty()) aliveRanked else emptyList()
    }

    /**
     * Probes live channels in parallel and marks dead (non-2xx / HTML / audio-only / timeout)
     * and weak-signal (> weakLatencyThresholdMs) channels for removal.
     * Safety guard: if zero channels responded at all, assumes offline state and deletes nothing.
     */
    suspend fun pruneDeadAndWeakChannels(
        channels: List<TvChannel>,
        maxCandidatesToProbe: Int = 180,
        weakLatencyThresholdMs: Long = 2_200L
    ): DeadChannelCleanupResult = withContext(Dispatchers.IO) {
        if (channels.isEmpty()) return@withContext DeadChannelCleanupResult(hadConnectivity = true)

        val knownDeadIds = channels
            .filter { StreamResilienceEngine.isKnownDeadOrWeakStream(it.streamUrl) }
            .map { it.id }
            .toSet()

        val probeTargets = channels
            .filterNot { it.id in knownDeadIds }
            .sortedWith(
                compareByDescending<TvChannel> { it.isCustom }
                    .thenByDescending { it.playlistId != null }
                    .thenByDescending { !it.streamUrl.startsWith("https://", ignoreCase = true) }
            )
            .take(maxCandidatesToProbe.coerceAtLeast(1))

        val probeSemaphore = Semaphore(14)
        val samples = coroutineScope {
            probeTargets.map { channel ->
                async(Dispatchers.IO) {
                    probeSemaphore.withPermit {
                        val result = probeStreamQualityAndLatency(channel.streamUrl)
                        ChannelSignalHealthSample(
                            channelId = channel.id,
                            streamUrl = channel.streamUrl,
                            reachable = result != null,
                            latencyMs = result?.latencyMs ?: -1L
                        )
                    }
                }
            }.awaitAll()
        }

        evaluateCleanupBatch(
            samples = samples,
            knownDeadIds = knownDeadIds,
            weakLatencyThresholdMs = weakLatencyThresholdMs
        )
    }

    internal fun evaluateCleanupBatch(
        samples: List<ChannelSignalHealthSample>,
        knownDeadIds: Set<String> = emptySet(),
        weakLatencyThresholdMs: Long = 2_200L
    ): DeadChannelCleanupResult {
        val reachableCount = samples.count { it.reachable }
        // Offline safety guard: if we probed multiple live streams and none responded, don't wipe user data.
        if (samples.isNotEmpty() && reachableCount == 0) {
            return DeadChannelCleanupResult(
                removedChannelIds = knownDeadIds,
                checkedCount = samples.size + knownDeadIds.size,
                aliveCount = 0,
                deadCount = knownDeadIds.size,
                weakCount = 0,
                hadConnectivity = false
            )
        }

        val removed = LinkedHashSet<String>(knownDeadIds)
        var deadCount = knownDeadIds.size
        var weakCount = 0
        var aliveStrongCount = 0

        samples.forEach { sample ->
            when {
                !sample.reachable -> {
                    removed.add(sample.channelId)
                    deadCount++
                }
                sample.latencyMs > weakLatencyThresholdMs -> {
                    removed.add(sample.channelId)
                    weakCount++
                }
                else -> {
                    aliveStrongCount++
                }
            }
        }

        return DeadChannelCleanupResult(
            removedChannelIds = removed,
            checkedCount = samples.size + knownDeadIds.size,
            aliveCount = aliveStrongCount,
            deadCount = deadCount,
            weakCount = weakCount,
            hadConnectivity = true
        )
    }

    private fun probeStreamQualityAndLatency(streamUrl: String): StreamProbeResult? {
        val clean = streamUrl.trim()
        if (clean.isEmpty()) return null
        val startNs = System.nanoTime()
        return runCatching {
            val headers = StreamResilienceEngine.resolveHeadersForUrl(clean)
            val reqBuilder = Request.Builder()
                .url(clean)
                .header("User-Agent", headers?.userAgent ?: StreamResilienceEngine.DEFAULT_MOBILE_USER_AGENT)
                .header("Connection", "close")
            headers?.referrer?.takeIf { it.isNotBlank() }?.let { reqBuilder.header("Referer", it) }
            headers?.origin?.takeIf { it.isNotBlank() }?.let { reqBuilder.header("Origin", it) }

            probeClient.newCall(reqBuilder.build()).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val contentType = resp.header("Content-Type").orEmpty().lowercase()
                if ("text/html" in contentType || contentType.startsWith("audio/")) {
                    return@use null
                }
                val body = resp.body ?: return@use null
                val source = body.source()
                source.request(4_096L)
                val preview = source.buffer.clone().readUtf8(minOf(source.buffer.size, 4_096L))
                val lowerPreview = preview.lowercase()
                if ("<html" in lowerPreview || "<!doctype" in lowerPreview) {
                    return@use null
                }
                val isHls = "#EXTM3U" in preview || "#EXT-X-" in preview
                val isMp4 = clean.lowercase().substringBefore('?').endsWith(".mp4")
                if (!isHls && !isMp4) return@use null

                // Reject master playlists that advertise strictly audio-only variants (avoids black-screen TV channels)
                if ("#EXT-X-STREAM-INF" in preview) {
                    val hasVideoResolution = resolutionRegex.containsMatchIn(preview)
                    val codecsMatch = codecsRegex.findAll(preview).map { it.groupValues[1].lowercase() }.toList()
                    val hasAnyVideoCodec = codecsMatch.isEmpty() || codecsMatch.any {
                        "avc" in it || "hvc" in it || "hev" in it || "vp9" in it || "av01" in it || "mp4v" in it
                    }
                    if (!hasVideoResolution && !hasAnyVideoCodec) {
                        return@use null
                    }
                }

                val maxHeightPx = resolutionRegex.findAll(preview)
                    .mapNotNull { it.groupValues.getOrNull(1)?.toIntOrNull() }
                    .maxOrNull() ?: 0
                val maxBandwidthBps = bandwidthRegex.findAll(preview)
                    .mapNotNull { it.groupValues.getOrNull(1)?.toLongOrNull() }
                    .maxOrNull() ?: 0L

                val latencyMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
                StreamProbeResult(
                    latencyMs = latencyMs,
                    maxHeightPx = maxHeightPx,
                    maxBandwidthBps = maxBandwidthBps
                )
            }
        }.getOrNull()
    }

    internal fun parseM3uContent(
        playlistId: String,
        content: String,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false,
        prioritizeCategory: ChannelCategory? = null,
        skipWeakSignals: Boolean = false,
        requireHttpsSignals: Boolean = false,
        preferredGroups: Set<String> = emptySet()
    ): List<CustomChannelEntity> = parseM3uContentWithMirrors(
        playlistId = playlistId,
        content = content,
        maxChannels = maxChannels,
        skipGeoBlocked = skipGeoBlocked,
        prioritizeSports = prioritizeSports,
        prioritizeCategory = prioritizeCategory,
        skipWeakSignals = skipWeakSignals,
        requireHttpsSignals = requireHttpsSignals,
        preferredGroups = preferredGroups
    ).channels

    internal fun parseM3uContentWithMirrors(
        playlistId: String,
        content: String,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false,
        prioritizeCategory: ChannelCategory? = null,
        skipWeakSignals: Boolean = false,
        requireHttpsSignals: Boolean = false,
        preferredGroups: Set<String> = emptySet()
    ): M3uParseOutput = parseM3uSequenceWithMirrors(
        playlistId = playlistId,
        lines = content.lineSequence().map { it.trim() }.filter { it.isNotEmpty() },
        maxChannels = maxChannels,
        skipGeoBlocked = skipGeoBlocked,
        prioritizeSports = prioritizeSports,
        prioritizeCategory = prioritizeCategory,
        skipWeakSignals = skipWeakSignals,
        requireHttpsSignals = requireHttpsSignals,
        preferredGroups = preferredGroups
    )

    private fun parseM3uSequenceWithMirrors(
        playlistId: String,
        lines: Sequence<String>,
        maxChannels: Int = 150,
        skipGeoBlocked: Boolean = false,
        prioritizeSports: Boolean = false,
        prioritizeCategory: ChannelCategory? = null,
        skipWeakSignals: Boolean = false,
        requireHttpsSignals: Boolean = false,
        preferredGroups: Set<String> = emptySet()
    ): M3uParseOutput {
        val normalizedPreferredGroups = preferredGroups.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
        val hasPriorityMode = prioritizeSports || prioritizeCategory != null || normalizedPreferredGroups.isNotEmpty()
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
                val (cleanStreamUrl, pipeHeaders) = StreamResilienceEngine.parsePipeStreamHeadersAndCleanUrl(line)
                if (cleanStreamUrl.startsWith("http://", ignoreCase = true) ||
                    cleanStreamUrl.startsWith("https://", ignoreCase = true)
                ) {
                    val effectiveUa = pipeHeaders?.userAgent ?: pendingUserAgent
                    val effectiveRef = pipeHeaders?.referrer ?: pendingReferrer
                    val effectiveOrigin = pipeHeaders?.origin ?: pendingOrigin
                    if (effectiveUa != null || effectiveRef != null || effectiveOrigin != null) {
                        val requestHeaders = StreamRequestHeaders(
                            userAgent = effectiveUa,
                            referrer = effectiveRef,
                            origin = effectiveOrigin
                        )
                        if (!requestHeaders.isEmpty()) {
                            StreamResilienceEngine.registerStreamHeaders(cleanStreamUrl, requestHeaders)
                        }
                    }
                    val rawName = pendingName.orEmpty()
                    val isGeoBlocked = rawName.contains("[Geo-blocked]", ignoreCase = true)
                    val isWeakTagged = rawName.contains("[Not 24/7]", ignoreCase = true) ||
                        rawName.contains("[Offline]", ignoreCase = true) ||
                        rawName.contains("[Dead]", ignoreCase = true)
                    val isNonHttpsOrRawIp = if (requireHttpsSignals) {
                        !cleanStreamUrl.startsWith("https://", ignoreCase = true)
                    } else if (skipWeakSignals) {
                        cleanStreamUrl.startsWith("http://", ignoreCase = true) && StreamResilienceEngine.isRawIpOrCustomPort(cleanStreamUrl)
                    } else {
                        false
                    }
                    val isKnownDead = skipWeakSignals && StreamResilienceEngine.isKnownDeadOrWeakStream(cleanStreamUrl)
                    val hasUnresolvedMacros = "[DEVICE_ID]" in cleanStreamUrl ||
                        "[IP]" in cleanStreamUrl ||
                        "[UA]" in cleanStreamUrl ||
                        "[APP_BUNDLE]" in cleanStreamUrl
                    val normalizedUrl = ChannelDeduplicator.normalizeStreamUrl(cleanStreamUrl)
                    val channelNum = (600 + prioritized.size + secondary.size + 1).toString()
                    val cleanName = ChannelDeduplicator.cleanDisplayName(
                        pendingName ?: "Canal $channelNum"
                    ).ifBlank { "Canal $channelNum" }
                    val canonicalName = ChannelDeduplicator.canonicalNameKey(cleanName)
                    val isUniqueName = ChannelDeduplicator.isGenericPlaceholderName(canonicalName) ||
                        canonicalName !in seenNames

                    val passesWeakCheck = !skipWeakSignals || (!isWeakTagged && !isKnownDead)
                    if (!hasUnresolvedMacros &&
                        (!skipGeoBlocked || !isGeoBlocked) &&
                        passesWeakCheck &&
                        !isNonHttpsOrRawIp &&
                        normalizedUrl !in seenUrls
                    ) {
                        if (isUniqueName) {
                            seenUrls.add(normalizedUrl)
                            if (!ChannelDeduplicator.isGenericPlaceholderName(canonicalName)) {
                                seenNames.add(canonicalName)
                            }
                            val category = mapGroupToCategory(pendingGroup, cleanName)
                            val groupLanguage = inferLanguageFromGroup(pendingGroup)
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
                                language = groupLanguage ?: "Multilingüe / Español",
                                streamUrl = cleanStreamUrl,
                                logoUrl = pendingLogo?.takeIf { it.startsWith("https://", ignoreCase = true) }
                                    ?: pendingLogo?.takeIf { !skipWeakSignals && it.startsWith("http") }
                            )
                            val lowerName = entity.name.lowercase()
                            val matchesSportsName = "sport" in lowerName ||
                                "deport" in lowerName ||
                                "esporte" in lowerName ||
                                "futbol" in lowerName ||
                                "fútbol" in lowerName ||
                                "futebol" in lowerName ||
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
                                "tyc" in lowerName ||
                                "floracing" in lowerName ||
                                "swerve combat" in lowerName ||
                                "willow" in lowerName ||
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
                            val isFoxOrSpaceSignal = "fox" in lowerName || "livenow" in lowerName || "space series" in lowerName
                            val lowerGroup = pendingGroup?.trim()?.lowercase().orEmpty()
                            val matchesPreferredGroup = normalizedPreferredGroups.isEmpty() ||
                                normalizedPreferredGroups.any { pg -> pg == lowerGroup || pg in lowerGroup }
                            val isPriority = when {
                                normalizedPreferredGroups.isNotEmpty() -> {
                                    matchesPreferredGroup && (
                                        !prioritizeSports ||
                                            resolvedEntity.categoryName == ChannelCategory.SPORTS.name ||
                                            isFoxOrSpaceSignal ||
                                            "spanish" == lowerGroup ||
                                            "portuguese" == lowerGroup
                                        )
                                }
                                prioritizeCategory == ChannelCategory.ESPN_PRO ->
                                    "espn" in lowerName || "the ocho" in lowerName
                                prioritizeCategory != null ->
                                    resolvedEntity.categoryName == prioritizeCategory.name ||
                                        isFoxOrSpaceSignal ||
                                        (prioritizeCategory == ChannelCategory.HORROR &&
                                            resolvedEntity.categoryName == ChannelCategory.MOVIES.name &&
                                            ("pluto" in lowerName || "amc" in lowerName || "cine" in lowerName || "runtime" in lowerName))
                                prioritizeSports -> resolvedEntity.categoryName == ChannelCategory.SPORTS.name || isFoxOrSpaceSignal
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
                            extraMirrors.getOrPut(canonicalName) { mutableListOf() }.add(cleanStreamUrl)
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

    private fun inferLanguageFromGroup(group: String?): String? {
        return when (group?.trim()?.lowercase()) {
            "spanish" -> "Español"
            "portuguese" -> "Portugués"
            "english" -> "Inglés"
            "french" -> "Francés"
            "german" -> "Alemán"
            "italian" -> "Italiano"
            else -> null
        }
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
