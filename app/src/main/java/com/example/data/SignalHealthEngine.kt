package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

/**
 * Real buffering and adaptive-bitrate profiles for VEXORA TV's Ultra PRO player.
 */
enum class SignalStabilityMode(
    val id: String,
    val labelEs: String,
    val shortLabelEs: String,
    val descEs: String,
    val minBufferChannelMs: Int,
    val maxBufferChannelMs: Int,
    val startBufferChannelMs: Int,
    val rebufferChannelMs: Int,
    val minBufferVodMs: Int,
    val maxBufferVodMs: Int,
    val startBufferVodMs: Int,
    val rebufferVodMs: Int,
    val targetBufferBytes: Int,
    val prioritizeTimeOverSize: Boolean,
    val minDurationForQualityIncreaseMs: Int,
    val minDurationToRetainAfterDiscardMs: Int,
    val bandwidthFraction: Float
) {
    LOW_LATENCY(
        id = "low_latency",
        labelEs = "Baja latencia",
        shortLabelEs = "Rápido",
        descEs = "Cambio de canal instantáneo en Wi-Fi rápido",
        minBufferChannelMs = 3_500,
        maxBufferChannelMs = 9_000,
        startBufferChannelMs = 350,
        rebufferChannelMs = 750,
        minBufferVodMs = 5_000,
        maxBufferVodMs = 14_000,
        startBufferVodMs = 600,
        rebufferVodMs = 1_100,
        targetBufferBytes = 8 * 1024 * 1024,
        prioritizeTimeOverSize = false,
        minDurationForQualityIncreaseMs = 1_500,
        minDurationToRetainAfterDiscardMs = 8_000,
        bandwidthFraction = 0.85f
    ),
    BALANCED(
        id = "balanced",
        labelEs = "Equilibrado HD",
        shortLabelEs = "HD Pro",
        descEs = "Inicio rápido con búfer estable para HD",
        minBufferChannelMs = 6_000,
        maxBufferChannelMs = 16_000,
        startBufferChannelMs = 500,
        rebufferChannelMs = 1_100,
        minBufferVodMs = 9_000,
        maxBufferVodMs = 22_000,
        startBufferVodMs = 800,
        rebufferVodMs = 1_600,
        targetBufferBytes = 12 * 1024 * 1024,
        prioritizeTimeOverSize = true,
        minDurationForQualityIncreaseMs = 2_500,
        minDurationToRetainAfterDiscardMs = 12_000,
        bandwidthFraction = 0.80f
    ),
    ANTI_CUT_PRO(
        id = "anti_cut_pro",
        labelEs = "Anti-cortes PRO",
        shortLabelEs = "Anti-cortes",
        descEs = "Búfer reforzado que absorbe caídas de red",
        minBufferChannelMs = 12_000,
        maxBufferChannelMs = 30_000,
        startBufferChannelMs = 1_200,
        rebufferChannelMs = 2_200,
        minBufferVodMs = 15_000,
        maxBufferVodMs = 45_000,
        startBufferVodMs = 1_500,
        rebufferVodMs = 2_800,
        targetBufferBytes = 18 * 1024 * 1024,
        prioritizeTimeOverSize = true,
        minDurationForQualityIncreaseMs = 5_000,
        minDurationToRetainAfterDiscardMs = 18_000,
        bandwidthFraction = 0.72f
    );

    companion object {
        const val PREFS_NAME = "vexora_signal_pro_prefs"
        private const val KEY_STABILITY_MODE = "stability_mode"

        fun fromId(raw: String?): SignalStabilityMode =
            entries.firstOrNull { it.id == raw } ?: BALANCED

        fun readFromPrefs(prefs: SharedPreferences): SignalStabilityMode =
            fromId(prefs.getString(KEY_STABILITY_MODE, BALANCED.id))

        fun saveToPrefs(prefs: SharedPreferences, mode: SignalStabilityMode) {
            prefs.edit().putString(KEY_STABILITY_MODE, mode.id).apply()
        }
    }
}

enum class SignalTierGrade(val labelEs: String) {
    ULTRA_PRO("ULTRA PRO"),
    HD_STABLE("ESTABLE HD"),
    MEDIUM("MEDIA"),
    RECOVERING("RECUPERANDO")
}

data class SignalTelemetrySnapshot(
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val videoBitrateBps: Int = 0,
    val estimatedBandwidthBps: Long = 0L,
    val frameRate: Float = 0f,
    val videoCodecLabel: String = "—",
    val bufferAheadMs: Long = 0L,
    val droppedFrames: Int = 0,
    val rebufferCount: Int = 0,
    val liveOffsetMs: Long = -1L,
    val startupLatencyMs: Long = -1L,
    val networkTypeLabel: String = "Wi-Fi",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isRecovering: Boolean = false,
    val activeMirrorIndex: Int = 0,
    val totalMirrors: Int = 1
) {
    val qualityScore: Int
        get() = computeSignalQualityScore(this)

    val grade: SignalTierGrade
        get() = when {
            isRecovering -> SignalTierGrade.RECOVERING
            qualityScore >= 85 -> SignalTierGrade.ULTRA_PRO
            qualityScore >= 65 -> SignalTierGrade.HD_STABLE
            qualityScore >= 40 -> SignalTierGrade.MEDIUM
            else -> SignalTierGrade.RECOVERING
        }

    val resolutionLabel: String
        get() = when {
            videoHeight >= 2000 || videoWidth >= 3800 -> "4K"
            videoHeight >= 1000 || videoWidth >= 1900 -> "1080p"
            videoHeight >= 700 || videoWidth >= 1200 -> "720p"
            videoHeight >= 460 || videoWidth >= 800 -> "480p"
            videoHeight > 0 -> "${videoHeight}p"
            else -> "AUTO"
        }

    val bitrateLabel: String
        get() {
            val bps = if (videoBitrateBps > 0) videoBitrateBps.toLong() else estimatedBandwidthBps
            if (bps <= 0L) return "—"
            val mbps = bps / 1_000_000.0
            return if (mbps >= 1.0) {
                String.format(java.util.Locale.US, "%.1f Mbps", mbps)
            } else {
                "${(bps / 1000L).coerceAtLeast(1L)} kbps"
            }
        }

    val bufferLabel: String
        get() {
            if (bufferAheadMs <= 0L) return "0.0 s"
            return String.format(java.util.Locale.US, "%.1f s", bufferAheadMs / 1000.0)
        }

    val liveOffsetLabel: String
        get() {
            if (liveOffsetMs < 0L) return "—"
            return String.format(java.util.Locale.US, "%.1f s", liveOffsetMs / 1000.0)
        }

    val fpsLabel: String
        get() = if (frameRate > 1f) "${frameRate.roundToInt()} fps" else "—"
}

/**
 * Pure scoring function computing a real 0–100 signal quality index from live ExoPlayer metrics.
 */
fun computeSignalQualityScore(snapshot: SignalTelemetrySnapshot): Int {
    if (snapshot.networkTypeLabel == "Sin red") return 0
    if (snapshot.isRecovering) return 22

    var score = 45
    // Resolution contribution
    score += when {
        snapshot.videoHeight >= 1000 -> 22
        snapshot.videoHeight >= 700 -> 17
        snapshot.videoHeight >= 460 -> 11
        snapshot.videoHeight > 0 -> 7
        else -> 4
    }
    // Buffer health contribution
    score += when {
        snapshot.bufferAheadMs >= 8_000L -> 20
        snapshot.bufferAheadMs >= 4_000L -> 15
        snapshot.bufferAheadMs >= 2_000L -> 9
        snapshot.bufferAheadMs >= 800L -> 4
        else -> -8
    }
    // Bandwidth contribution
    val effectiveBps = if (snapshot.estimatedBandwidthBps > 0L) {
        snapshot.estimatedBandwidthBps
    } else {
        snapshot.videoBitrateBps.toLong()
    }
    score += when {
        effectiveBps >= 5_000_000L -> 13
        effectiveBps >= 2_500_000L -> 9
        effectiveBps >= 1_200_000L -> 5
        effectiveBps > 0L -> 1
        else -> 3
    }
    // Penalties for real playback instability
    if (snapshot.isBuffering) score -= 22
    score -= (snapshot.rebufferCount * 7).coerceAtMost(28)
    score -= when {
        snapshot.droppedFrames >= 60 -> 14
        snapshot.droppedFrames >= 20 -> 8
        snapshot.droppedFrames >= 8 -> 4
        else -> 0
    }
    return score.coerceIn(0, 100)
}

fun formatCodecLabel(mimeType: String?): String {
    val lower = mimeType?.lowercase().orEmpty()
    return when {
        "av01" in lower || "av1" in lower -> "AV1"
        "hevc" in lower || "h265" in lower -> "H.265"
        "avc" in lower || "h264" in lower -> "H.264"
        "vp9" in lower || "vp09" in lower -> "VP9"
        "vp8" in lower -> "VP8"
        "mpeg2" in lower -> "MPEG-2"
        lower.isBlank() -> "—"
        else -> lower.substringAfter('/').uppercase().take(8)
    }
}

fun detectNetworkTypeLabel(context: Context): String {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return "Red"
    val active = cm.activeNetwork ?: return "Sin red"
    val caps = cm.getNetworkCapabilities(active) ?: return "Sin red"
    if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return "Sin red"
    return when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Móvil"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
        else -> "Red"
    }
}

/**
 * Thread-safe session-scoped host reliability memory so mirror failover automatically
 * prioritizes healthy, fast CDN hosts and deprioritizes hosts that recently failed.
 */
object HostHealthTracker {
    private const val NEUTRAL_SCORE = 50
    private const val FAILURE_COOLDOWN_MS = 5 * 60 * 1000L
    private const val MAX_HOSTS = 400

    private data class HostStats(
        val successes: Int = 0,
        val failures: Int = 0,
        val avgLatencyMs: Long = 0L,
        val lastFailureMs: Long = 0L,
        val lastSuccessMs: Long = 0L
    )

    private val hostStatsMap = ConcurrentHashMap<String, HostStats>()

    private fun extractHost(url: String): String? = runCatching {
        val uri = URI(url.trim())
        uri.host?.lowercase()?.takeIf { it.isNotBlank() }
    }.getOrNull()

    fun recordSuccess(url: String, latencyMs: Long = -1L, nowMs: Long = System.currentTimeMillis()) {
        val host = extractHost(url) ?: return
        if (hostStatsMap.size > MAX_HOSTS) hostStatsMap.clear()
        hostStatsMap.compute(host) { _, prev ->
            val current = prev ?: HostStats()
            val newSuccesses = (current.successes + 1).coerceAtMost(50)
            val newAvg = when {
                latencyMs <= 0L -> current.avgLatencyMs
                current.avgLatencyMs <= 0L -> latencyMs
                else -> ((current.avgLatencyMs * 3L) + latencyMs) / 4L
            }
            current.copy(
                successes = newSuccesses,
                avgLatencyMs = newAvg,
                lastSuccessMs = nowMs
            )
        }
    }

    fun recordFailure(url: String, nowMs: Long = System.currentTimeMillis()) {
        val host = extractHost(url) ?: return
        if (hostStatsMap.size > MAX_HOSTS) hostStatsMap.clear()
        hostStatsMap.compute(host) { _, prev ->
            val current = prev ?: HostStats()
            current.copy(
                failures = (current.failures + 1).coerceAtMost(50),
                lastFailureMs = nowMs
            )
        }
    }

    /**
     * Returns 0..100 health score. Untested hosts return exactly NEUTRAL_SCORE (50)
     * so default candidate ordering is preserved until real measurements exist.
     */
    fun reliabilityScore(url: String, nowMs: Long = System.currentTimeMillis()): Int {
        val host = extractHost(url) ?: return NEUTRAL_SCORE
        val stats = hostStatsMap[host] ?: return NEUTRAL_SCORE
        val recentFailureActive = stats.lastFailureMs > 0L && (nowMs - stats.lastFailureMs) < FAILURE_COOLDOWN_MS
        var score = NEUTRAL_SCORE
        score += (stats.successes * 8).coerceAtMost(35)
        if (recentFailureActive) {
            score -= (stats.failures * 18).coerceAtMost(45)
        } else {
            score -= (stats.failures * 4).coerceAtMost(15)
        }
        if (stats.avgLatencyMs > 0L) {
            score += when {
                stats.avgLatencyMs <= 450L -> 15
                stats.avgLatencyMs <= 1_100L -> 8
                stats.avgLatencyMs <= 2_200L -> 0
                else -> -8
            }
        }
        return score.coerceIn(0, 100)
    }

    fun measuredLatencyMs(url: String): Long? {
        val host = extractHost(url) ?: return null
        return hostStatsMap[host]?.avgLatencyMs?.takeIf { it > 0L }
    }

    fun clear() {
        hostStatsMap.clear()
    }
}

data class MirrorProbeResult(
    val candidateIndex: Int,
    val url: String,
    val reachable: Boolean,
    val latencyMs: Long,
    val httpCode: Int
)

/**
 * Lightweight bounded parallel CDN prober using IPv4-first DNS to find the
 * fastest reachable authorized mirror for the active channel or movie.
 */
object ParallelMirrorProber {
    private const val MAX_PROBED_CANDIDATES = 6

    private val probeClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .dns(VexoraNetworkTuning.ipv4FirstDns)
            .connectionPool(VexoraNetworkTuning.createWifiConnectionPool(maxIdle = 6))
            .connectTimeout(2_400L, TimeUnit.MILLISECONDS)
            .readTimeout(2_400L, TimeUnit.MILLISECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(false)
            .build()
    }

    suspend fun probeCandidates(
        candidates: List<SignalCandidate>,
        maxCount: Int = MAX_PROBED_CANDIDATES
    ): List<MirrorProbeResult> = withContext(Dispatchers.IO) {
        val indexedTargets = candidates
            .mapIndexed { idx, candidate -> idx to candidate }
            .filter { (_, c) ->
                c.url.startsWith("https://", ignoreCase = true) ||
                    c.url.startsWith("http://", ignoreCase = true)
            }
            .take(maxCount)

        coroutineScope {
            indexedTargets.map { (idx, candidate) ->
                async { probeSingle(idx, candidate) }
            }.map { it.await() }
        }
    }

    private fun probeSingle(index: Int, candidate: SignalCandidate): MirrorProbeResult {
        val startNanos = System.nanoTime()
        val headers = candidate.headers
        val ua = headers?.userAgent?.takeIf { it.isNotBlank() }
            ?: StreamResilienceEngine.DEFAULT_MOBILE_USER_AGENT

        fun buildRequest(useRangeGet: Boolean): Request.Builder {
            val builder = Request.Builder()
                .url(candidate.url)
                .header("User-Agent", ua)
                .header("Accept", "*/*")
            headers?.referrer?.takeIf { it.isNotBlank() }?.let { builder.header("Referer", it) }
            headers?.origin?.takeIf { it.isNotBlank() }?.let { builder.header("Origin", it) }
            return if (useRangeGet) {
                builder.get().header("Range", "bytes=0-512")
            } else {
                builder.head()
            }
        }

        return runCatching {
            val headCode = probeClient.newCall(buildRequest(useRangeGet = false).build())
                .execute().use { it.code }
            val finalCode = if (headCode == 405 || headCode == 403 || headCode == 400 || headCode == 501) {
                probeClient.newCall(buildRequest(useRangeGet = true).build())
                    .execute().use { it.code }
            } else {
                headCode
            }
            val elapsedMs = ((System.nanoTime() - startNanos) / 1_000_000L).coerceAtLeast(1L)
            val ok = finalCode in 200..399
            if (ok) {
                HostHealthTracker.recordSuccess(candidate.url, elapsedMs)
            } else if (finalCode >= 400) {
                HostHealthTracker.recordFailure(candidate.url)
            }
            MirrorProbeResult(
                candidateIndex = index,
                url = candidate.url,
                reachable = ok,
                latencyMs = elapsedMs,
                httpCode = finalCode
            )
        }.getOrElse {
            val elapsedMs = ((System.nanoTime() - startNanos) / 1_000_000L).coerceAtLeast(1L)
            HostHealthTracker.recordFailure(candidate.url)
            MirrorProbeResult(
                candidateIndex = index,
                url = candidate.url,
                reachable = false,
                latencyMs = elapsedMs,
                httpCode = -1
            )
        }
    }

    /**
     * Picks the fastest reachable mirror index from probe results, or null if none succeeded.
     */
    fun pickFastestReachableIndex(results: List<MirrorProbeResult>): Int? =
        results
            .filter { it.reachable }
            .minWithOrNull(compareBy<MirrorProbeResult> { it.latencyMs }.thenBy { it.candidateIndex })
            ?.candidateIndex
}
