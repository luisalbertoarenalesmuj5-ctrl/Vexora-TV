package com.example.data

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.source.BehindLiveWindowException
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import com.example.model.ChannelCategory
import com.example.model.TvChannel
import kotlin.math.min

enum class SignalTier(val labelEs: String) {
    PRIMARY("Señal Principal HD"),
    PROTOCOL_ALT("Protocolo Alterno"),
    MIRROR("Espejo Oficial CDN"),
    CATEGORY_BACKUP("Respaldo Continuo")
}

data class SignalCandidate(
    val url: String,
    val tier: SignalTier,
    val label: String
)

object StreamResilienceEngine {

    const val MIRROR_DELIMITER = "||"
    private const val LIVE_MIN_RETRY_COUNT = 8

    private val categoryReliableBackups: Map<ChannelCategory, List<String>> = mapOf(
        ChannelCategory.NEWS to listOf(
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            "https://live.france24.com/hls/live/2037220-b/F24_ES_HI_HLS/master_5000.m3u8",
            "https://rtvelivestream.rtve.es/rtvesec/24h/24h_main_dvr.m3u8"
        ),
        ChannelCategory.GUATEMALA_IPTV to listOf(
            "https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8"
        ),
        ChannelCategory.LIGA_GUATEMALA to listOf(
            "https://dc1644a9jazgj.cloudfront.net/beIN_Sports_Xtra_Espanol.m3u8",
            "https://6c849fb3.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/TEctbXhfRklGQVBsdXNTcGFuaXNoLTFfSExT/playlist.m3u8"
        ),
        ChannelCategory.USA_IPTV to listOf(
            "https://jmp2.uk/plu-63a0e33a45264d000850ed7e.m3u8",
            "https://bein-xtra-bein.amagi.tv/playlist.m3u8",
            "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8"
        ),
        ChannelCategory.SPORTS to listOf(
            "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8",
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8"
        ),
        ChannelCategory.SPANISH_LEAGUE to listOf(
            "https://rmtv.akamaized.net/hls/live/2043153/rmtv-es-web/master.m3u8",
            "https://amg17560-fcb-amg17560c2-samsung-es-9803.playouts.now.amagi.tv/ts-eu-w1-n2/playlist/amg17560-fcbarcelona-topbarcaspanish-samsunges/playlist.m3u8",
            "https://rtvelivestream.rtve.es/rtvesec/tdp/tdp_main.m3u8",
            "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8"
        ),
        ChannelCategory.CHAMPIONS_LEAGUE to listOf(
            "https://jmp2.uk/plu-63a0e33a45264d000850ed7e.m3u8",
            "https://dai.google.com/linear/hls/event/7f3Wv6f7QEKfQna22jHqLQ/master.m3u8",
            "https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8",
            "https://rmtv.akamaized.net/hls/live/2043153/rmtv-es-web/master.m3u8"
        ),
        ChannelCategory.DOCUMENTARY to listOf(
            "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8",
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8"
        ),
        ChannelCategory.HORROR to listOf(
            "https://jmp2.uk/plu-5d8d180092e97a5e107638d3.m3u8",
            "https://jmp2.uk/plu-66b0dfa1d512590008bfa7fd.m3u8",
            "https://jmp2.uk/plu-5ddc4e8bcbb9010009b4e84f.m3u8"
        ),
        ChannelCategory.SERIES to listOf(
            "https://jmp2.uk/plu-5dcde1317578340009b751d0.m3u8",
            "https://jmp2.uk/plu-6479ff1c17f5e10008ad2797.m3u8",
            "https://amg00793-amg00793c40-rakuten-es-5444.playouts.now.amagi.tv/playlist.m3u8"
        ),
        ChannelCategory.MOVIES to listOf(
            "https://run-rt-uh-roku.otteravision.com/run/rt_uh/rt_uh.m3u8",
            "https://jmp2.uk/plu-5dcde437229eff00091b6c30.m3u8",
            "https://jmp2.uk/plu-5dcb62e63d4d8f0009f36881.m3u8"
        ),
        ChannelCategory.MUSIC to listOf(
            "https://cph-p2p-msl.akamaized.net/hls/live/2000341/test/master.m3u8",
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        ),
        ChannelCategory.ENTERTAINMENT to listOf(
            "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8",
            "https://jmp2.uk/plu-5dcde1317578340009b751d0.m3u8",
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8"
        ),
        ChannelCategory.ALL to listOf(
            "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8",
            "https://rtvelivestream-rtveplayplus.rtve.es/rtvesec/int/star_main_1080.m3u8",
            "https://run-rt-uh-roku.otteravision.com/run/rt_uh/rt_uh.m3u8"
        )
    )

    fun parseMirrorUrls(packedFallback: String?): List<String> {
        if (packedFallback.isNullOrBlank()) return emptyList()
        return packedFallback
            .split(MIRROR_DELIMITER, "\n", " ; ")
            .map { it.trim() }
            .filter { it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true) }
            .distinct()
    }

    fun mergeBackupUrls(primaryUrl: String, existingFallback: String?, additionalUrls: List<String>): String? {
        val primaryNorm = ChannelDeduplicator.normalizeStreamUrl(primaryUrl)
        val seenNorms = HashSet<String>().apply {
            if (primaryNorm.isNotEmpty()) add(primaryNorm)
        }
        val merged = mutableListOf<String>()
        val allCandidates = parseMirrorUrls(existingFallback) + additionalUrls
        for (raw in allCandidates) {
            val trimmed = raw.trim()
            if (!trimmed.startsWith("http://", ignoreCase = true) &&
                !trimmed.startsWith("https://", ignoreCase = true)
            ) {
                continue
            }
            val norm = ChannelDeduplicator.normalizeStreamUrl(trimmed)
            if (norm.isNotEmpty() && seenNorms.add(norm)) {
                merged.add(trimmed)
            }
        }
        return if (merged.isEmpty()) null else merged.take(6).joinToString(MIRROR_DELIMITER)
    }

    fun buildCandidateSignalList(
        primaryStreamUrl: String,
        fallbackStreamUrl: String?,
        allChannels: List<TvChannel> = emptyList(),
        currentItemId: String = "",
        isChannel: Boolean = true
    ): List<SignalCandidate> {
        val candidates = mutableListOf<SignalCandidate>()
        val seenExactUrls = HashSet<String>()

        fun addCandidate(rawUrl: String?, tier: SignalTier, label: String) {
            val clean = rawUrl?.trim().orEmpty()
            if (clean.isEmpty()) return
            if (seenExactUrls.add(clean)) {
                candidates.add(SignalCandidate(url = clean, tier = tier, label = label))
            }
        }

        // 1. Primary stream
        addCandidate(primaryStreamUrl, SignalTier.PRIMARY, "Señal principal")

        // 2. Alternate protocol variant (e.g., https -> http or http -> https for IPTV servers with TLS glitches)
        val cleanPrimary = primaryStreamUrl.trim()
        if (cleanPrimary.startsWith("http://", ignoreCase = true)) {
            addCandidate(
                "https://" + cleanPrimary.substring(7),
                SignalTier.PROTOCOL_ALT,
                "Conexión segura HTTPS"
            )
        } else if (isChannel && cleanPrimary.startsWith("https://", ignoreCase = true)) {
            addCandidate(
                "http://" + cleanPrimary.substring(8),
                SignalTier.PROTOCOL_ALT,
                "Ruta directa alterna"
            )
        }

        // 3. Packed explicit fallback & merged CDN mirrors on the channel/episode
        parseMirrorUrls(fallbackStreamUrl).forEachIndexed { idx, mirrorUrl ->
            addCandidate(
                mirrorUrl,
                SignalTier.MIRROR,
                if (idx == 0) "Señal de respaldo" else "Espejo CDN #${idx + 1}"
            )
        }

        // 4. Live channel mirrors sharing the same canonical channel name across lists
        if (isChannel && allChannels.isNotEmpty()) {
            val currentChannel = allChannels.firstOrNull { it.id == currentItemId }
                ?: allChannels.firstOrNull {
                    ChannelDeduplicator.normalizeStreamUrl(it.streamUrl) ==
                        ChannelDeduplicator.normalizeStreamUrl(cleanPrimary)
                }

            if (currentChannel != null) {
                val targetCanonical = ChannelDeduplicator.canonicalNameKey(currentChannel.name)
                if (!ChannelDeduplicator.isGenericPlaceholderName(targetCanonical)) {
                    allChannels.filter {
                        it.id != currentChannel.id &&
                            ChannelDeduplicator.canonicalNameKey(it.name) == targetCanonical
                    }.forEach { peer ->
                        addCandidate(peer.streamUrl, SignalTier.MIRROR, "Espejo ${peer.country}")
                        parseMirrorUrls(peer.fallbackStreamUrl).forEach { peerBackup ->
                            addCandidate(peerBackup, SignalTier.MIRROR, "Espejo alternativo")
                        }
                    }
                }

                // 5. Category-matched continuous open broadcast fallbacks (never leaves live screen dead)
                val catBackups = categoryReliableBackups[currentChannel.category]
                    ?: categoryReliableBackups[ChannelCategory.ALL].orEmpty()
                catBackups.forEachIndexed { idx, backupUrl ->
                    addCandidate(
                        backupUrl,
                        SignalTier.CATEGORY_BACKUP,
                        "Emisión continua #${idx + 1}"
                    )
                }
            } else {
                categoryReliableBackups[ChannelCategory.ALL].orEmpty().forEachIndexed { idx, backupUrl ->
                    addCandidate(
                        backupUrl,
                        SignalTier.CATEGORY_BACKUP,
                        "Emisión continua #${idx + 1}"
                    )
                }
            }
        }

        return candidates
    }

    @OptIn(UnstableApi::class)
    fun createLiveTvLoadControl(isChannel: Boolean): DefaultLoadControl {
        return DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                if (isChannel) 15_000 else 20_000, // Min buffer before steady stall protection
                if (isChannel) 60_000 else 65_000, // Deep anti-cut buffer ceiling
                if (isChannel) 1_500 else 2_000,   // Fast initial channel lock-in
                if (isChannel) 3_000 else 4_000    // Quick recovery after rebuffer
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .setBackBuffer(10_000, true)
            .build()
    }

    @OptIn(UnstableApi::class)
    fun createResilientHttpDataSourceFactory(): DefaultHttpDataSource.Factory {
        return DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setKeepPostFor302Redirects(true)
            .setConnectTimeoutMs(20_000)
            .setReadTimeoutMs(25_000)
            .setUserAgent(
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
            )
            .setDefaultRequestProperties(
                mapOf(
                    "Connection" to "keep-alive",
                    "Accept" to "*/*"
                )
            )
    }

    @OptIn(UnstableApi::class)
    fun createLoadErrorHandlingPolicy(): LoadErrorHandlingPolicy {
        return object : DefaultLoadErrorHandlingPolicy(LIVE_MIN_RETRY_COUNT) {
            override fun getMinimumLoadableRetryCount(dataType: Int): Int {
                return when (dataType) {
                    C.DATA_TYPE_MANIFEST,
                    C.DATA_TYPE_MEDIA,
                    C.DATA_TYPE_MEDIA_PROGRESSIVE_LIVE -> LIVE_MIN_RETRY_COUNT
                    else -> 6
                }
            }

            override fun getRetryDelayMsFor(loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo): Long {
                val exception = loadErrorInfo.exception
                if (exception is HttpDataSource.InvalidResponseCodeException) {
                    // Only abort immediately on hard permanent auth/gone status codes
                    if (exception.responseCode == 401 ||
                        exception.responseCode == 403 ||
                        exception.responseCode == 410
                    ) {
                        return C.TIME_UNSET
                    }
                }
                val attempt = (loadErrorInfo.errorCount - 1).coerceAtLeast(0)
                return min(400L * (1L shl min(attempt, 4)), 5_000L)
            }

            override fun getFallbackSelectionFor(
                fallbackOptions: LoadErrorHandlingPolicy.FallbackOptions,
                loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo
            ): LoadErrorHandlingPolicy.FallbackSelection? {
                if (fallbackOptions.isFallbackAvailable(LoadErrorHandlingPolicy.FALLBACK_TYPE_LOCATION)) {
                    return LoadErrorHandlingPolicy.FallbackSelection(
                        LoadErrorHandlingPolicy.FALLBACK_TYPE_LOCATION,
                        10_000L
                    )
                }
                if (fallbackOptions.isFallbackAvailable(LoadErrorHandlingPolicy.FALLBACK_TYPE_TRACK)) {
                    return LoadErrorHandlingPolicy.FallbackSelection(
                        LoadErrorHandlingPolicy.FALLBACK_TYPE_TRACK,
                        8_000L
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
                    .setTargetOffsetMs(8_000L)
                    .setMinOffsetMs(4_000L)
                    .setMaxOffsetMs(25_000L)
                    .setMinPlaybackSpeed(0.97f)
                    .setMaxPlaybackSpeed(1.04f)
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
