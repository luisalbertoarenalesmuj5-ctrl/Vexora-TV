package com.example.data

import android.app.ActivityManager
import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.BehindLiveWindowException
import androidx.media3.exoplayer.upstream.DefaultAllocator
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import com.example.model.ChannelCategory
import com.example.model.TvChannel
import java.net.URI
import java.net.URLDecoder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min

data class StreamRequestHeaders(
    val userAgent: String? = null,
    val referrer: String? = null,
    val origin: String? = null
) {
    fun isEmpty(): Boolean =
        userAgent.isNullOrBlank() && referrer.isNullOrBlank() && origin.isNullOrBlank()
}

enum class SignalTier(val labelEs: String) {
    PRIMARY("Señal Principal HD"),
    MIRROR("Espejo Oficial CDN"),
    HEADER_ALT("Perfil Compatible"),
    PROTOCOL_ALT("Protocolo Alterno"),
    FAMILY_BACKUP("Respaldo Red PRO"),
    CATEGORY_BACKUP("Respaldo Continuo")
}

data class SignalCandidate(
    val url: String,
    val tier: SignalTier,
    val label: String,
    val headers: StreamRequestHeaders? = null
)

object StreamResilienceEngine {

    const val MIRROR_DELIMITER = "||"
    const val DEFAULT_MOBILE_USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
    const val LIBVLC_USER_AGENT = "VLC/3.0.18 LibVLC/3.0.18"
    const val APPLE_HLS_USER_AGENT =
        "AppleCoreMedia/1.0.0.21A329 (iPhone; U; CPU OS 17_0 like Mac OS X)"
    private const val LIVE_MANIFEST_RETRY_COUNT = 3
    private const val LIVE_MEDIA_RETRY_COUNT = 5

    private val ipv4Regex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")
    private val foxWordRegex = Regex("""\bfox\b""", RegexOption.IGNORE_CASE)
    private val streamHeadersRegistry = ConcurrentHashMap<String, StreamRequestHeaders>()

    private val deadOrWeakStreamFragments = listOf(
        "ch1-tva.duin.dev",
        "stream.digitalgt.com",
        "stream.oursnetworktv.com",
        "guastream.com:3695",
        "ntv1.akamaized.net/hls/live/2014075",
        "cph-p2p-msl.akamaized.net/hls/live/2000341",
        "rbmn-live.akamaized.net/hls/live/590964",
        "30a-tv.com/feeds/pzaz"
    )

    private val categoryReliableBackups: Map<ChannelCategory, List<String>> = mapOf(
        ChannelCategory.NEWS to listOf(
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            "https://live.france24.com/hls/live/2037220-b/F24_ES_HI_HLS/master_5000.m3u8",
            "https://rtvelivestream.rtve.es/rtvesec/24h/24h_main_dvr.m3u8",
            "https://mdstrm.com/live-stream-playlist/69f8df22a762c9b1ab3eabca.m3u8",
            "https://cdn.streamhispanatv.net:3390/live/sastvgtlive.m3u8"
        ),
        ChannelCategory.GUATEMALA_IPTV to listOf(
            "https://mdstrm.com/live-stream-playlist/69f8df22a762c9b1ab3eabca.m3u8",
            "https://cdn.streamhispanatv.net:3390/live/sastvgtlive.m3u8",
            "https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8",
            "https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8",
            "https://azt-mun.otteravision.com/azt/mun/mun.m3u8",
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8"
        ),
        ChannelCategory.LIGA_GUATEMALA to listOf(
            "https://183.giatvcdn.com/giatv/giatv-worldtvgt/worldtvgt/playlist.m3u8",
            "https://cdn.streamhispanatv.net:3409/live/soltvlive.m3u8",
            "https://mdstrm.com/live-stream-playlist/69f8df22a762c9b1ab3eabca.m3u8",
            "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8"
        ),
        ChannelCategory.USA_IPTV to listOf(
            "https://247wlive.foxweather.com/stream/index.m3u8",
            "https://linear417-gb-hls1-prd-ak.cdn.skycdp.com/100e/Content/HLS_001_1080_30/Live/channel(skynews)/index_1080-30.m3u8",
            "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            "https://live.france24.com/hls/live/2037218-b/F24_EN_HI_HLS/master_5000.m3u8",
            "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8"
        ),
        ChannelCategory.ESPN_PRO to listOf(
            "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            "https://rmtv.akamaized.net/hls/live/2043153/rmtv-es-web/master.m3u8",
            "https://directes-tv-int.3catdirectes.cat/live-content/esport3-hls/master.m3u8",
            "https://multimedia.eitb.eus/live-content/etb1hd-hls/master.m3u8",
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8"
        ),
        ChannelCategory.SPORTS to listOf(
            "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            "https://rmtv.akamaized.net/hls/live/2043153/rmtv-es-web/master.m3u8",
            "https://directes-tv-int.3catdirectes.cat/live-content/esport3-hls/master.m3u8",
            "https://multimedia.eitb.eus/live-content/etb1hd-hls/master.m3u8",
            "https://mts1.iptv-playoutcenter.de/mts/mts-web/playlist.m3u8",
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8"
        ),
        ChannelCategory.SPANISH_LEAGUE to listOf(
            "https://rmtv.akamaized.net/hls/live/2043153/rmtv-es-web/master.m3u8",
            "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            "https://directes-tv-int.3catdirectes.cat/live-content/esport3-hls/master.m3u8",
            "https://directes-tv-int-dev.3catdirectes.cat/live-content/tv3-uhd-cmaf/master.m3u8",
            "https://multimedia.eitb.eus/live-content/etb1hd-hls/master.m3u8",
            "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8"
        ),
        ChannelCategory.CHAMPIONS_LEAGUE to listOf(
            "https://rmtv.akamaized.net/hls/live/2043153/rmtv-es-web/master.m3u8",
            "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            "https://directes-tv-int.3catdirectes.cat/live-content/esport3-hls/master.m3u8",
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8"
        ),
        ChannelCategory.DOCUMENTARY to listOf(
            "https://rtvelivestream.rtve.es/rtvesec/la2/la2_main.m3u8",
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            "https://streaming.rtvc.gov.co/TV_Senal_Colombia_live/smil:live.smil/playlist.m3u8",
            "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8"
        ),
        ChannelCategory.HORROR to listOf(
            "https://stmv6.voxtvhd.com.br/cineterror/cineterror/playlist.m3u8",
            "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
            "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8"
        ),
        ChannelCategory.SERIES to listOf(
            "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8",
            "https://rtvelivestream.rtve.es/rtvesec/la1/la1_main_dvr.m3u8",
            "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        ),
        ChannelCategory.MOVIES to listOf(
            "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8",
            "https://rtvelivestream.rtve.es/rtvesec/la2/la2_main.m3u8",
            "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8",
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        ),
        ChannelCategory.MUSIC to listOf(
            "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        ),
        ChannelCategory.ENTERTAINMENT to listOf(
            "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8",
            "https://rtvelivestream.rtve.es/rtvesec/la1/la1_main_dvr.m3u8",
            "https://streaming.rtvc.gov.co/TV_Senal_Colombia_live/smil:live.smil/playlist.m3u8",
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8"
        ),
        ChannelCategory.ALL to listOf(
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8",
            "https://live.france24.com/hls/live/2037220-b/F24_ES_HI_HLS/master_5000.m3u8",
            "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8"
        )
    )

    init {
        registerStreamHeaders(
            "https://stmv6.voxtvhd.com.br/cineaccion/cineaccion/playlist.m3u8",
            StreamRequestHeaders(referrer = "https://xtrematv.com/?p=1434", origin = "https://xtrematv.com")
        )
        registerStreamHeaders(
            "https://stmv6.voxtvhd.com.br/cineterror/cineterror/playlist.m3u8",
            StreamRequestHeaders(referrer = "https://xtrematv.com/", origin = "https://xtrematv.com")
        )
    }

    fun registerStreamHeaders(url: String, headers: StreamRequestHeaders) {
        if (url.isBlank() || headers.isEmpty()) return
        if (streamHeadersRegistry.size > 1_200) {
            streamHeadersRegistry.clear()
        }
        val exact = url.trim()
        streamHeadersRegistry[exact] = headers
        val normalized = ChannelDeduplicator.normalizeStreamUrl(exact)
        if (normalized.isNotEmpty()) {
            streamHeadersRegistry[normalized] = headers
        }
    }

    fun resolveHeadersForUrl(url: String): StreamRequestHeaders? {
        val exact = url.trim()
        if (exact.isEmpty()) return null
        streamHeadersRegistry[exact]?.let { return it }
        val normalized = ChannelDeduplicator.normalizeStreamUrl(exact)
        return if (normalized.isNotEmpty()) streamHeadersRegistry[normalized] else null
    }

    internal fun clearStreamHeadersForTesting() {
        streamHeadersRegistry.clear()
    }

    fun parsePipeStreamHeadersAndCleanUrl(rawLine: String): Pair<String, StreamRequestHeaders?> {
        val trimmed = rawLine.trim()
        val pipeIdx = trimmed.indexOf('|')
        if (pipeIdx < 0) return trimmed to null
        val cleanUrl = trimmed.substring(0, pipeIdx).trim()
        val rawHeaderPart = trimmed.substring(pipeIdx + 1).trim()
        if (rawHeaderPart.isEmpty()) return cleanUrl to null

        var userAgent: String? = null
        var referrer: String? = null
        var origin: String? = null

        rawHeaderPart.split("&", "|").forEach { token ->
            val eqIdx = token.indexOf('=')
            if (eqIdx <= 0) return@forEach
            val key = token.substring(0, eqIdx).trim().lowercase()
            val rawVal = token.substring(eqIdx + 1).trim().trim('"')
            val decoded = if ('%' in rawVal) {
                runCatching { URLDecoder.decode(rawVal, "UTF-8") }.getOrDefault(rawVal).trim()
            } else {
                rawVal
            }
            if (decoded.isNotBlank()) {
                when (key) {
                    "user-agent", "http-user-agent" -> userAgent = decoded
                    "referer", "referrer", "http-referrer", "http-referer" -> referrer = decoded
                    "origin", "http-origin" -> origin = decoded
                }
            }
        }
        val headers = StreamRequestHeaders(
            userAgent = userAgent,
            referrer = referrer,
            origin = origin
        ).takeUnless { it.isEmpty() }
        return cleanUrl to headers
    }

    fun isKnownDeadOrWeakStream(url: String): Boolean {
        val lower = url.trim().lowercase()
        if (lower.isEmpty()) return true
        if (deadOrWeakStreamFragments.any { it in lower }) return true
        val pathOnly = lower.substringBefore('?').substringBefore('|')
        return pathOnly.endsWith(".mp3") ||
            pathOnly.endsWith(".aac") ||
            pathOnly.endsWith(".ogg") ||
            pathOnly.endsWith(".flac") ||
            pathOnly.endsWith(".pls")
    }

    fun isLikelyFastAdSlateUrl(url: String): Boolean {
        val lower = url.trim().lowercase()
        return "jmp2.uk/plu-" in lower ||
            "d1jzu95oc8fgt3.cloudfront.net" in lower ||
            "d3b6q2ou5kp8ke.cloudfront.net" in lower ||
            "d3ialx0k0mla2a.cloudfront.net" in lower ||
            "d7vulbd7rxo7j.cloudfront.net" in lower ||
            "dc1644a9jazgj.cloudfront.net" in lower ||
            ".amagi.tv" in lower ||
            ".wurl.com" in lower ||
            ".mediatailor." in lower
    }

    fun isRawIpOrCustomPort(url: String): Boolean {
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return false
        val host = uri.host?.trim().orEmpty()
        val port = uri.port
        val hasCustomPort = port > 0 && port != 80 && port != 443
        val isRawIp = host.isNotEmpty() && (ipv4Regex.matches(host) || ':' in host)
        return isRawIp || hasCustomPort
    }

    fun isEspnFamilyChannel(channel: TvChannel): Boolean {
        val text = "${channel.name} ${channel.id} ${channel.currentProgram}".lowercase()
        return "espn" in text || "the ocho" in text
    }

    fun isFoxFamilyChannel(channel: TvChannel): Boolean {
        val text = "${channel.name} ${channel.id} ${channel.currentProgram}".lowercase()
        return "fox sports" in text ||
            "fox news" in text ||
            "fox weather" in text ||
            "fox deportes" in text ||
            "fox soul" in text ||
            "fox business" in text ||
            "livenow" in text ||
            "fs1" in text ||
            "fs2" in text ||
            foxWordRegex.containsMatchIn(text)
    }

    fun parseMirrorUrls(packedFallback: String?): List<String> {
        if (packedFallback.isNullOrBlank()) return emptyList()
        return packedFallback
            .split(MIRROR_DELIMITER, "\n", " ; ")
            .mapNotNull { raw ->
                val (clean, pipeHeaders) = parsePipeStreamHeadersAndCleanUrl(raw)
                if (!clean.startsWith("http://", ignoreCase = true) &&
                    !clean.startsWith("https://", ignoreCase = true)
                ) {
                    return@mapNotNull null
                }
                if (pipeHeaders != null) {
                    registerStreamHeaders(clean, pipeHeaders)
                }
                clean
            }
            .distinct()
    }

    fun mergeBackupUrls(primaryUrl: String, existingFallback: String?, additionalUrls: List<String>): String? {
        val (cleanPrimary, primaryPipeHeaders) = parsePipeStreamHeadersAndCleanUrl(primaryUrl)
        if (primaryPipeHeaders != null) {
            registerStreamHeaders(cleanPrimary, primaryPipeHeaders)
        }
        val primaryNorm = ChannelDeduplicator.normalizeStreamUrl(cleanPrimary)
        val seenNorms = HashSet<String>().apply {
            if (primaryNorm.isNotEmpty()) add(primaryNorm)
        }
        val merged = mutableListOf<String>()
        val allCandidates = parseMirrorUrls(existingFallback) + additionalUrls
        for (raw in allCandidates) {
            val (trimmed, pipeHeaders) = parsePipeStreamHeadersAndCleanUrl(raw)
            if (!trimmed.startsWith("http://", ignoreCase = true) &&
                !trimmed.startsWith("https://", ignoreCase = true)
            ) {
                continue
            }
            if (pipeHeaders != null) {
                registerStreamHeaders(trimmed, pipeHeaders)
            }
            val norm = ChannelDeduplicator.normalizeStreamUrl(trimmed)
            if (norm.isNotEmpty() && seenNorms.add(norm)) {
                merged.add(trimmed)
            }
        }
        return if (merged.isEmpty()) null else merged.take(12).joinToString(MIRROR_DELIMITER)
    }

    private data class CandidateKey(
        val url: String,
        val ua: String,
        val ref: String
    )

    fun buildCandidateSignalList(
        primaryStreamUrl: String,
        fallbackStreamUrl: String?,
        allChannels: List<TvChannel> = emptyList(),
        currentItemId: String = "",
        isChannel: Boolean = true
    ): List<SignalCandidate> {
        val candidates = mutableListOf<SignalCandidate>()
        val seenKeys = HashSet<CandidateKey>()

        fun addCandidate(
            rawUrl: String?,
            tier: SignalTier,
            label: String,
            explicitHeaders: StreamRequestHeaders? = null
        ) {
            val clean = rawUrl?.trim().orEmpty()
            if (clean.isEmpty()) return
            val resolvedHeaders = explicitHeaders ?: resolveHeadersForUrl(clean)
            val key = CandidateKey(
                url = clean,
                ua = resolvedHeaders?.userAgent.orEmpty(),
                ref = resolvedHeaders?.referrer.orEmpty()
            )
            if (seenKeys.add(key)) {
                candidates.add(
                    SignalCandidate(
                        url = clean,
                        tier = tier,
                        label = label,
                        headers = resolvedHeaders
                    )
                )
            }
        }

        val cleanPrimary = primaryStreamUrl.trim()
        val primaryHeaders = resolveHeadersForUrl(cleanPrimary)

        // 1. Primary stream (carrying extracted M3U headers when provided)
        addCandidate(cleanPrimary, SignalTier.PRIMARY, "Señal principal", primaryHeaders)

        // 2. Real explicit CDN mirrors & merged mirrors (health-ranked, HTTPS promoted first)
        val orderedExplicitMirrors = parseMirrorUrls(fallbackStreamUrl)
            .sortedWith(
                compareByDescending<String> { HostHealthTracker.reliabilityScore(it) }
                    .thenByDescending { it.startsWith("https://", ignoreCase = true) }
            )
        orderedExplicitMirrors.forEachIndexed { idx, mirrorUrl ->
            addCandidate(
                mirrorUrl,
                SignalTier.MIRROR,
                if (idx == 0) "Señal de respaldo" else "Espejo CDN #${idx + 1}"
            )
        }

        val currentChannel = if (isChannel && allChannels.isNotEmpty()) {
            allChannels.firstOrNull { it.id == currentItemId }
                ?: allChannels.firstOrNull {
                    ChannelDeduplicator.normalizeStreamUrl(it.streamUrl) ==
                        ChannelDeduplicator.normalizeStreamUrl(cleanPrimary)
                }
        } else {
            null
        }

        // 3. Peer channels with matching canonical name (HTTPS prioritized)
        if (currentChannel != null) {
            val targetCanonical = ChannelDeduplicator.canonicalNameKey(currentChannel.name)
            if (!ChannelDeduplicator.isGenericPlaceholderName(targetCanonical)) {
                allChannels.filter {
                    it.id != currentChannel.id &&
                        ChannelDeduplicator.canonicalNameKey(it.name) == targetCanonical
                }
                    .sortedByDescending { it.streamUrl.startsWith("https://", ignoreCase = true) }
                    .forEach { peer ->
                        addCandidate(peer.streamUrl, SignalTier.MIRROR, "Espejo ${peer.country}")
                        parseMirrorUrls(peer.fallbackStreamUrl).forEach { peerBackup ->
                            addCandidate(peerBackup, SignalTier.MIRROR, "Espejo alternativo")
                        }
                    }
            }
        }

        // 4. Header-rotation retry on primary with LibVLC & Apple HLS UA for strict IPTV / Akamai origin servers
        if (isChannel && cleanPrimary.isNotEmpty()) {
            if (primaryHeaders?.userAgent != LIBVLC_USER_AGENT) {
                addCandidate(
                    cleanPrimary,
                    SignalTier.HEADER_ALT,
                    "Perfil compatible VLC",
                    StreamRequestHeaders(
                        userAgent = LIBVLC_USER_AGENT,
                        referrer = primaryHeaders?.referrer,
                        origin = primaryHeaders?.origin
                    )
                )
            }
            if (primaryHeaders?.userAgent != APPLE_HLS_USER_AGENT) {
                addCandidate(
                    cleanPrimary,
                    SignalTier.HEADER_ALT,
                    "Perfil compatible Apple HLS",
                    StreamRequestHeaders(
                        userAgent = APPLE_HLS_USER_AGENT,
                        referrer = primaryHeaders?.referrer,
                        origin = primaryHeaders?.origin
                    )
                )
            }
        }

        // 5. Protocol alternate ONLY for valid domain hosts without custom non-80/443 ports
        if (cleanPrimary.isNotEmpty() && !isRawIpOrCustomPort(cleanPrimary)) {
            if (cleanPrimary.startsWith("http://", ignoreCase = true)) {
                addCandidate(
                    "https://" + cleanPrimary.substring(7),
                    SignalTier.PROTOCOL_ALT,
                    "Conexión segura HTTPS",
                    primaryHeaders
                )
            } else if (isChannel && cleanPrimary.startsWith("https://", ignoreCase = true)) {
                addCandidate(
                    "http://" + cleanPrimary.substring(8),
                    SignalTier.PROTOCOL_ALT,
                    "Ruta directa alterna",
                    primaryHeaders
                )
            }
        }

        // 6. ESPN & FOX Cross-Family Failover before falling back to generic broadcasts
        if (isChannel && currentChannel != null && isEspnFamilyChannel(currentChannel)) {
            allChannels.filter {
                it.id != currentChannel.id && isEspnFamilyChannel(it)
            }.sortedWith(
                compareByDescending<TvChannel> { it.streamUrl.startsWith("https://", ignoreCase = true) }
                    .thenByDescending { "deportes" in it.name.lowercase() || "español" in it.language.lowercase() }
                    .thenByDescending { "ocho" in it.name.lowercase() }
            ).take(6).forEach { espnPeer ->
                addCandidate(
                    espnPeer.streamUrl,
                    SignalTier.FAMILY_BACKUP,
                    "ESPN Alt • ${espnPeer.name.take(20)}"
                )
            }
        } else if (isChannel && currentChannel != null && isFoxFamilyChannel(currentChannel)) {
            allChannels.filter {
                it.id != currentChannel.id && isFoxFamilyChannel(it)
            }.sortedWith(
                compareByDescending<TvChannel> { it.streamUrl.startsWith("https://", ignoreCase = true) }
                    .thenByDescending {
                        val t = it.name.lowercase()
                        "sports" in t || "deportes" in t || "livenow" in t || "weather" in t
                    }
                    .thenByDescending { !it.fallbackStreamUrl.isNullOrBlank() }
            ).take(6).forEach { foxPeer ->
                addCandidate(
                    foxPeer.streamUrl,
                    SignalTier.FAMILY_BACKUP,
                    "FOX Alt • ${foxPeer.name.take(20)}"
                )
            }
        }

        // 7. Category-matched continuous open broadcast fallbacks (health-ranked)
        if (isChannel) {
            val backupCategory = when {
                currentChannel != null && isEspnFamilyChannel(currentChannel) -> ChannelCategory.ESPN_PRO
                currentChannel != null -> currentChannel.category
                else -> ChannelCategory.ALL
            }
            val catBackups = (categoryReliableBackups[backupCategory]
                ?: categoryReliableBackups[ChannelCategory.ALL].orEmpty())
                .sortedByDescending { HostHealthTracker.reliabilityScore(it) }
            catBackups.forEachIndexed { idx, backupUrl ->
                addCandidate(
                    backupUrl,
                    SignalTier.CATEGORY_BACKUP,
                    "Emisión continua #${idx + 1}"
                )
            }
        }

        return candidates
    }

    fun isLowRamDevice(context: Context): Boolean = runCatching {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return false
        am.isLowRamDevice || am.memoryClass <= 128
    }.getOrDefault(false)

    @OptIn(UnstableApi::class)
    fun createLiveTvLoadControl(
        isChannel: Boolean,
        isLowRamDevice: Boolean = false
    ): DefaultLoadControl = createUltraProLoadControl(
        isChannel = isChannel,
        isLowRamDevice = isLowRamDevice,
        stabilityMode = SignalStabilityMode.BALANCED
    )

    @OptIn(UnstableApi::class)
    fun createUltraProLoadControl(
        isChannel: Boolean,
        isLowRamDevice: Boolean = false,
        stabilityMode: SignalStabilityMode = SignalStabilityMode.BALANCED
    ): DefaultLoadControl {
        val rawMin = if (isChannel) stabilityMode.minBufferChannelMs else stabilityMode.minBufferVodMs
        val rawMax = if (isChannel) stabilityMode.maxBufferChannelMs else stabilityMode.maxBufferVodMs
        val rawStart = if (isChannel) stabilityMode.startBufferChannelMs else stabilityMode.startBufferVodMs
        val rawRebuffer = if (isChannel) stabilityMode.rebufferChannelMs else stabilityMode.rebufferVodMs

        val minBufferMs = if (isLowRamDevice) (rawMin * 0.7).toInt().coerceAtLeast(3_000) else rawMin
        val maxBufferMs = if (isLowRamDevice) (rawMax * 0.6).toInt().coerceAtLeast(minBufferMs + 2_000) else rawMax
        val targetBytes = if (isLowRamDevice) {
            (stabilityMode.targetBufferBytes / 2).coerceAtLeast(4 * 1024 * 1024)
        } else {
            stabilityMode.targetBufferBytes
        }
        val allocator = DefaultAllocator(true, C.DEFAULT_BUFFER_SEGMENT_SIZE)
        return DefaultLoadControl.Builder()
            .setAllocator(allocator)
            .setBufferDurationsMs(
                minBufferMs,
                maxBufferMs,
                rawStart,
                rawRebuffer
            )
            .setTargetBufferBytes(targetBytes)
            .setPrioritizeTimeOverSizeThresholds(if (isLowRamDevice) false else stabilityMode.prioritizeTimeOverSize)
            .setBackBuffer(if (isLowRamDevice) 750 else if (stabilityMode == SignalStabilityMode.ANTI_CUT_PRO) 3_000 else 1_500, false)
            .build()
    }

    @OptIn(UnstableApi::class)
    fun createUltraProHlsMediaSourceFactory(
        dataSourceFactory: DataSource.Factory
    ): HlsMediaSource.Factory =
        HlsMediaSource.Factory(dataSourceFactory)
            .setAllowChunklessPreparation(true)
            .setLoadErrorHandlingPolicy(createLoadErrorHandlingPolicy())

    @OptIn(UnstableApi::class)
    fun createResilientHttpDataSourceFactory(
        headersProvider: () -> StreamRequestHeaders? = { null }
    ): DataSource.Factory {
        return DataSource.Factory {
            val headers = headersProvider()
            val ua = headers?.userAgent?.takeIf { it.isNotBlank() } ?: DEFAULT_MOBILE_USER_AGENT
            val props = HashMap<String, String>().apply {
                put("Connection", "keep-alive")
                put("Accept", "*/*")
                headers?.referrer?.takeIf { it.isNotBlank() }?.let { put("Referer", it) }
                headers?.origin?.takeIf { it.isNotBlank() }?.let { put("Origin", it) }
            }
            DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setKeepPostFor302Redirects(true)
                .setConnectTimeoutMs(6_000)
                .setReadTimeoutMs(8_500)
                .setUserAgent(ua)
                .setDefaultRequestProperties(props)
                .createDataSource()
        }
    }

    @OptIn(UnstableApi::class)
    fun createLoadErrorHandlingPolicy(): LoadErrorHandlingPolicy {
        return object : DefaultLoadErrorHandlingPolicy(LIVE_MEDIA_RETRY_COUNT) {
            override fun getMinimumLoadableRetryCount(dataType: Int): Int {
                return when (dataType) {
                    C.DATA_TYPE_MANIFEST -> LIVE_MANIFEST_RETRY_COUNT
                    C.DATA_TYPE_MEDIA,
                    C.DATA_TYPE_MEDIA_PROGRESSIVE_LIVE -> LIVE_MEDIA_RETRY_COUNT
                    else -> 3
                }
            }

            override fun getRetryDelayMsFor(loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo): Long {
                val exception = loadErrorInfo.exception
                if (exception is HttpDataSource.InvalidResponseCodeException) {
                    val code = exception.responseCode
                    // Fail fast on dead manifests or blocked auth/geo responses so player switches mirror in <1s
                    if (code == 401 || code == 403 || code == 404 || code == 410 || code == 451) {
                        return C.TIME_UNSET
                    }
                    if ((code == 429 || code >= 500) && loadErrorInfo.errorCount >= 2) {
                        return C.TIME_UNSET
                    }
                }
                val attempt = (loadErrorInfo.errorCount - 1).coerceAtLeast(0)
                return min(300L * (1L shl min(attempt, 3)), 2_500L)
            }

            override fun getFallbackSelectionFor(
                fallbackOptions: LoadErrorHandlingPolicy.FallbackOptions,
                loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo
            ): LoadErrorHandlingPolicy.FallbackSelection? {
                if (fallbackOptions.isFallbackAvailable(LoadErrorHandlingPolicy.FALLBACK_TYPE_LOCATION)) {
                    return LoadErrorHandlingPolicy.FallbackSelection(
                        LoadErrorHandlingPolicy.FALLBACK_TYPE_LOCATION,
                        5_000L
                    )
                }
                if (fallbackOptions.isFallbackAvailable(LoadErrorHandlingPolicy.FALLBACK_TYPE_TRACK)) {
                    return LoadErrorHandlingPolicy.FallbackSelection(
                        LoadErrorHandlingPolicy.FALLBACK_TYPE_TRACK,
                        5_000L
                    )
                }
                return null
            }
        }
    }

    fun isLikelyHlsUrl(url: String): Boolean {
        val lower = url.lowercase()
        return ".m3u8" in lower ||
            "/hls" in lower ||
            "playlist" in lower ||
            "chunklist" in lower ||
            "format=hls" in lower
    }

    fun createPlayerAudioAttributes(): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

    fun buildResilientMediaItem(
        url: String,
        isChannel: Boolean,
        forceHlsMime: Boolean = false
    ): MediaItem {
        val builder = MediaItem.Builder().setUri(url)
        if (forceHlsMime || isLikelyHlsUrl(url)) {
            builder.setMimeType(MimeTypes.APPLICATION_M3U8)
        }
        if (isChannel) {
            builder.setLiveConfiguration(
                MediaItem.LiveConfiguration.Builder()
                    .setTargetOffsetMs(10_000L)
                    .setMinOffsetMs(4_000L)
                    .setMaxOffsetMs(26_000L)
                    .setMinPlaybackSpeed(0.97f)
                    .setMaxPlaybackSpeed(1.03f)
                    .build()
            )
        }
        return builder.build()
    }

    @OptIn(UnstableApi::class)
    fun isBehindLiveWindowError(error: PlaybackException): Boolean {
        if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
            return true
        }
        var cause: Throwable? = error.cause
        var depth = 0
        while (cause != null && depth < 6) {
            if (cause is BehindLiveWindowException) return true
            cause = cause.cause
            depth++
        }
        return false
    }

    fun hasNetworkConnection(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE)
            as? android.net.ConnectivityManager ?: return true
        val activeNetwork = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
