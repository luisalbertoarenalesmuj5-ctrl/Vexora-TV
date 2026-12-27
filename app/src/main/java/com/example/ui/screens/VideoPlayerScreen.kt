package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.media.audiofx.LoudnessEnhancer
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.AdaptiveTrackSelection
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.VexoraApplication
import com.example.data.ChannelDeduplicator
import com.example.data.ChannelLogoResolver
import com.example.data.HostHealthTracker
import com.example.data.MirrorProbeResult
import com.example.data.ParallelMirrorProber
import com.example.data.SignalCandidate
import com.example.data.SignalStabilityMode
import com.example.data.SignalTelemetrySnapshot
import com.example.data.SignalTier
import com.example.data.StreamResilienceEngine
import com.example.data.detectNetworkTypeLabel
import com.example.data.formatCodecLabel
import com.example.model.AudioLanguageOption
import com.example.model.AudioTrackOption
import com.example.model.Episode
import com.example.model.SubtitleTrackOption
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.VoiceLanguageSettings
import com.example.model.VoicePreset
import com.example.model.seasonNumbers
import com.example.ui.components.ChannelLogoBadge
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.OnScreenVerticalControlRail
import com.example.ui.components.SignalLiveBadgePill
import com.example.ui.components.SignalTelemetryPanel
import com.example.ui.components.StabilityModeSelectorRow
import com.example.ui.components.VerticalGestureMeterPill
import com.example.ui.components.VoiceLanguageSheet
import com.example.ui.components.tvFocusHighlight
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.StudioSignalGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet
import com.example.util.DeviceFormFactor
import com.example.util.rememberDeviceAnalysisReport
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class StreamQualityPreset(
    val labelEs: String,
    val descEs: String,
    val maxWidth: Int,
    val maxHeight: Int,
    val maxBitrate: Int
) {
    AUTO_PRO("Auto PRO", "Adaptativo inteligente sin cortes", Int.MAX_VALUE, Int.MAX_VALUE, Int.MAX_VALUE),
    HD_1080("1080p HD", "Máxima nitidez en Wi-Fi / fibra", 1920, 1080, Int.MAX_VALUE),
    HD_720("720p Estable", "Fluido ideal para deportes en vivo", 1280, 720, 3_500_000),
    DATA_480("480p Ligero", "Anti-cortes para datos móviles", 854, 480, 1_500_000)
}

@OptIn(UnstableApi::class)
private data class UltraProPlayerBundle(
    val exoPlayer: ExoPlayer,
    val bandwidthMeter: DefaultBandwidthMeter,
    val hlsMediaSourceFactory: androidx.media3.exoplayer.hls.HlsMediaSource.Factory
)

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    isChannel: Boolean,
    title: String,
    subtitle: String,
    streamUrl: String,
    fallbackStreamUrl: String?,
    initialPositionMs: Long,
    isFavorite: Boolean,
    channelsForZapping: List<TvChannel>,
    seriesForEpisodes: TvSeries?,
    currentItemId: String,
    voiceSettings: VoiceLanguageSettings = VoiceLanguageSettings(),
    onSelectAudioLanguage: (AudioLanguageOption) -> Unit = {},
    onSelectVoicePreset: (AudioLanguageOption, VoicePreset) -> Unit = { _, _ -> },
    onSelectTtsVoice: (AudioLanguageOption, String) -> Unit = { _, _ -> },
    onResetVoiceSettings: () -> Unit = {},
    onBackClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSelectChannel: (TvChannel) -> Unit,
    onSelectEpisode: (Episode) -> Unit,
    onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit,
    keepScreenOnEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hostView = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }
    val deviceReport = rememberDeviceAnalysisReport()

    LaunchedEffect(Unit) {
        VexoraApplication.trimImageMemoryCache(context)
    }

    val compactPeerPool = remember(channelsForZapping, currentItemId, isChannel) {
        if (!isChannel || channelsForZapping.size <= 80) {
            channelsForZapping
        } else {
            val current = channelsForZapping.firstOrNull { it.id == currentItemId }
            val currentCanonical = current?.let { ChannelDeduplicator.canonicalNameKey(it.name) }
            val isEspn = current != null && StreamResilienceEngine.isEspnFamilyChannel(current)
            val isFox = current != null && StreamResilienceEngine.isFoxFamilyChannel(current)
            channelsForZapping.filter { ch ->
                ch.id == currentItemId ||
                    (currentCanonical != null && ChannelDeduplicator.canonicalNameKey(ch.name) == currentCanonical) ||
                    (isEspn && StreamResilienceEngine.isEspnFamilyChannel(ch)) ||
                    (isFox && StreamResilienceEngine.isFoxFamilyChannel(ch))
            }.ifEmpty { channelsForZapping.take(40) }
        }
    }

    val signalCandidates = remember(streamUrl, fallbackStreamUrl, compactPeerPool, currentItemId, isChannel) {
        StreamResilienceEngine.buildCandidateSignalList(
            primaryStreamUrl = streamUrl,
            fallbackStreamUrl = fallbackStreamUrl,
            allChannels = compactPeerPool,
            currentItemId = currentItemId,
            isChannel = isChannel
        )
    }

    var candidateIndex by remember(streamUrl, currentItemId) { mutableIntStateOf(0) }
    var sameCandidateRetries by remember(streamUrl, currentItemId) { mutableIntStateOf(0) }
    var reloadNonce by remember(streamUrl, currentItemId) { mutableIntStateOf(0) }
    var pendingRetryTick by remember(streamUrl, currentItemId) { mutableIntStateOf(0) }
    var forceHlsMime by remember(streamUrl, currentItemId) { mutableStateOf(false) }
    var userPaused by remember(streamUrl, currentItemId) { mutableStateOf(false) }
    var isRecoveringSignal by remember(streamUrl, currentItemId) { mutableStateOf(false) }
    var recoveryHint by remember(streamUrl, currentItemId) { mutableStateOf<String?>(null) }
    var hasRenderedFirstFrame by remember(streamUrl, currentItemId, candidateIndex, reloadNonce) {
        mutableStateOf(false)
    }
    var hasRenderableVideoTrack by remember(streamUrl, currentItemId, candidateIndex, reloadNonce) {
        mutableStateOf(true)
    }
    var pendingSeekPositionMs by remember(currentItemId) {
        mutableLongStateOf(if (!isChannel) initialPositionMs.coerceAtLeast(0L) else 0L)
    }
    var isScrubbing by remember(currentItemId) { mutableStateOf(false) }
    var scrubFraction by remember(currentItemId) { mutableFloatStateOf(0f) }

    val activeCandidate = signalCandidates.getOrNull(candidateIndex)
        ?: SignalCandidate(streamUrl, SignalTier.PRIMARY, "Señal principal")
    val activeUrl = activeCandidate.url
    val usingFallback = candidateIndex > 0

    var isFullscreen by remember { mutableStateOf(false) }
    var zoomToFill by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var controlsLocked by remember { mutableStateOf(false) }
    var controlsInteractionTick by remember { mutableIntStateOf(0) }
    var zappingSearchQuery by remember { mutableStateOf("") }
    var selectedSeasonFilter by remember(seriesForEpisodes?.id) { mutableStateOf<Int?>(null) }
    var showSwitchSheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showSignalProSheet by remember { mutableStateOf(false) }
    var selectedQuality by remember { mutableStateOf(StreamQualityPreset.AUTO_PRO) }
    val coroutineScope = rememberCoroutineScope()
    val signalProPrefs = remember(context) {
        context.getSharedPreferences(SignalStabilityMode.PREFS_NAME, Context.MODE_PRIVATE)
    }
    var stabilityMode by remember {
        mutableStateOf(SignalStabilityMode.readFromPrefs(signalProPrefs))
    }
    var mediaLoadStartMs by remember(activeCandidate, reloadNonce) {
        mutableLongStateOf(android.os.SystemClock.elapsedRealtime())
    }
    var startupLatencyMs by remember(activeCandidate, reloadNonce) {
        mutableLongStateOf(-1L)
    }
    var rebufferCount by remember(streamUrl, currentItemId, candidateIndex) {
        mutableIntStateOf(0)
    }
    var cachedNetworkTypeLabel by remember { mutableStateOf(detectNetworkTypeLabel(context)) }
    var telemetrySnapshot by remember(streamUrl, currentItemId) {
        mutableStateOf(
            SignalTelemetrySnapshot(
                totalMirrors = signalCandidates.size,
                networkTypeLabel = cachedNetworkTypeLabel
            )
        )
    }
    var isProbingMirrors by remember(streamUrl, currentItemId) { mutableStateOf(false) }
    var probeResultsByIndex by remember(streamUrl, currentItemId) {
        mutableStateOf<Map<Int, MirrorProbeResult>>(emptyMap())
    }
    var probeStatusMessage by remember(streamUrl, currentItemId) { mutableStateOf<String?>(null) }
    var audioTracks by remember { mutableStateOf<List<AudioTrackOption>>(emptyList()) }
    var subtitleTracks by remember { mutableStateOf<List<SubtitleTrackOption>>(emptyList()) }
    var subtitlesEnabled by remember { mutableStateOf(true) }
    var autoPlayNext by remember { mutableStateOf(true) }
    val speedOptions = remember { listOf(0.75f, 1.0f, 1.25f, 1.5f) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }

    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    val volumePrefs = remember(context) {
        context.getSharedPreferences(PlayerVolumePreferences.PREFS_NAME, Context.MODE_PRIVATE)
    }
    val isVolumeFixed = remember(audioManager) {
        audioManager?.isVolumeFixed == true
    }
    val windowInfo = LocalWindowInfo.current
    var volumeLevel by remember {
        mutableFloatStateOf(
            PlayerVolumePreferences.readEffectiveVolume(volumePrefs, audioManager)
        )
    }
    var brightnessFraction by remember { mutableFloatStateOf(1.0f) }
    var customBrightnessOverride by remember { mutableStateOf(false) }
    var audioSessionId by remember { mutableIntStateOf(0) }
    var loudnessEnhancer by remember { mutableStateOf<LoudnessEnhancer?>(null) }
    var gestureHudMode by remember { mutableStateOf<String?>(null) }
    var gestureHudTick by remember { mutableIntStateOf(0) }
    var playerContainerWidthPx by remember { mutableIntStateOf(0) }
    var playerContainerHeightPx by remember { mutableIntStateOf(0) }

    fun resetSystemBrightness() {
        customBrightnessOverride = false
        val win = activity?.window
        if (win != null) {
            runCatching {
                val attrs = win.attributes
                if (attrs.screenBrightness != WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE) {
                    attrs.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                    win.attributes = attrs
                }
            }
        }
    }

    fun applyBrightness(target: Float) {
        val clamped = target.coerceIn(0.05f, 1f)
        brightnessFraction = clamped
        customBrightnessOverride = true
        val win = activity?.window
        if (win != null) {
            runCatching {
                val attrs = win.attributes
                attrs.screenBrightness = clamped
                win.attributes = attrs
            }
        }
    }

    fun syncVolumeFromSystem() {
        volumeLevel = PlayerVolumePreferences.readEffectiveVolume(volumePrefs, audioManager)
    }

    fun applyVolume(target: Float) {
        volumeLevel = PlayerVolumePreferences.applyAndPersistVolume(target, volumePrefs, audioManager)
    }

    LaunchedEffect(Unit) {
        // Keep system brightness unlocked (BRIGHTNESS_OVERRIDE_NONE) until the user drags/taps in-player brightness.
        // Never overwrite or raise the user's device volume when opening a channel or movie.
        resetSystemBrightness()
    }

    LaunchedEffect(currentItemId) {
        syncVolumeFromSystem()
    }

    var wasWindowFocused by remember { mutableStateOf(windowInfo.isWindowFocused) }
    LaunchedEffect(windowInfo.isWindowFocused) {
        val focused = windowInfo.isWindowFocused
        if (wasWindowFocused && !focused) {
            resetSystemBrightness()
        } else if (!wasWindowFocused && focused) {
            syncVolumeFromSystem()
        }
        wasWindowFocused = focused
    }

    DisposableEffect(activity, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                resetSystemBrightness()
            } else if (event == Lifecycle.Event.ON_RESUME) {
                syncVolumeFromSystem()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            resetSystemBrightness()
        }
    }

    DisposableEffect(audioSessionId) {
        if (audioSessionId <= 0) {
            onDispose {}
        } else {
            val enhancer = runCatching {
                LoudnessEnhancer(audioSessionId).apply {
                    val gainMb = (((volumeLevel - 1f).coerceIn(0f, 1f)) * 1500f).toInt()
                    setTargetGain(gainMb)
                    enabled = volumeLevel > 1.01f
                }
            }.getOrNull()
            loudnessEnhancer = enhancer
            onDispose {
                loudnessEnhancer = null
                runCatching { enhancer?.release() }
            }
        }
    }

    LaunchedEffect(loudnessEnhancer, volumeLevel) {
        val enhancer = loudnessEnhancer ?: return@LaunchedEffect
        runCatching {
            val boostRatio = (volumeLevel - 1f).coerceIn(0f, 1f)
            enhancer.setTargetGain((boostRatio * 1500f).toInt())
            enhancer.enabled = boostRatio > 0.01f
        }
    }

    LaunchedEffect(gestureHudTick) {
        if (gestureHudTick > 0) {
            delay(1_400L)
            gestureHudMode = null
        }
    }

    val nextEpisode = remember(seriesForEpisodes, currentItemId, isChannel) {
        if (!isChannel && seriesForEpisodes != null) {
            val idx = seriesForEpisodes.episodes.indexOfFirst { it.id == currentItemId }
            if (idx >= 0 && idx + 1 < seriesForEpisodes.episodes.size) {
                seriesForEpisodes.episodes[idx + 1]
            } else null
        } else null
    }
    val currentNextEpisode by rememberUpdatedState(nextEpisode)
    val currentAutoPlayNext by rememberUpdatedState(autoPlayNext)
    val currentOnSelectEpisode by rememberUpdatedState(onSelectEpisode)
    val latestCandidates by rememberUpdatedState(signalCandidates)
    val latestActiveCandidate by rememberUpdatedState(activeCandidate)

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    val playerBundle = remember(stabilityMode, isChannel) {
        val httpDataSourceFactory = StreamResilienceEngine.createResilientHttpDataSourceFactory {
            latestActiveCandidate.headers
        }
        val dataSourceFactory = DefaultDataSource.Factory(context, httpDataSourceFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            .setLoadErrorHandlingPolicy(StreamResilienceEngine.createLoadErrorHandlingPolicy())
        val hlsMediaSourceFactory = StreamResilienceEngine.createUltraProHlsMediaSourceFactory(dataSourceFactory)

        val isLowRam = StreamResilienceEngine.isLowRamDevice(context)
        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)
        val bandwidthMeter = DefaultBandwidthMeter.Builder(context)
            .setInitialBitrateEstimate(4_500_000L)
            .build()
        val trackSelectionFactory = AdaptiveTrackSelection.Factory(
            stabilityMode.minDurationForQualityIncreaseMs,
            10_000,
            stabilityMode.minDurationToRetainAfterDiscardMs,
            stabilityMode.bandwidthFraction
        )
        val trackSelector = DefaultTrackSelector(context, trackSelectionFactory).apply {
            parameters = buildUponParameters()
                .setAllowVideoMixedMimeTypeAdaptiveness(true)
                .setAllowAudioMixedMimeTypeAdaptiveness(true)
                .setAllowVideoNonSeamlessAdaptiveness(true)
                .setExceedRendererCapabilitiesIfNecessary(false)
                .setViewportSizeToPhysicalDisplaySize(context, true)
                .apply {
                    if (isLowRam) {
                        setPreferredVideoMimeTypes(MimeTypes.VIDEO_H264)
                        setMaxVideoSize(1280, 720)
                        setMaxVideoBitrate(3_500_000)
                    } else {
                        setPreferredVideoMimeTypes(MimeTypes.VIDEO_H264, MimeTypes.VIDEO_H265)
                    }
                }
                .build()
        }

        val player = ExoPlayer.Builder(context, renderersFactory)
            .setTrackSelector(trackSelector)
            .setBandwidthMeter(bandwidthMeter)
            .setLoadControl(
                StreamResilienceEngine.createUltraProLoadControl(
                    isChannel = isChannel,
                    isLowRamDevice = isLowRam,
                    stabilityMode = stabilityMode
                )
            )
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(StreamResilienceEngine.createPlayerAudioAttributes(), true)
            .build()
            .apply {
                playWhenReady = true
            }
        UltraProPlayerBundle(
            exoPlayer = player,
            bandwidthMeter = bandwidthMeter,
            hlsMediaSourceFactory = hlsMediaSourceFactory
        )
    }
    val exoPlayer = playerBundle.exoPlayer
    val bandwidthMeter = playerBundle.bandwidthMeter
    val hlsMediaSourceFactory = playerBundle.hlsMediaSourceFactory
    var playerReleased by remember(exoPlayer) { mutableStateOf(false) }

    LaunchedEffect(exoPlayer, volumeLevel, isVolumeFixed, playerReleased) {
        if (playerReleased) return@LaunchedEffect
        val targetPlayerVolume = if (isVolumeFixed) volumeLevel.coerceIn(0f, 1f) else 1f
        runCatching {
            exoPlayer.volume = targetPlayerVolume
        }
    }

    fun switchToNextCandidateOrReload() {
        if (!isChannel) {
            val livePos = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(0L)
            pendingSeekPositionMs = maxOf(pendingSeekPositionMs, livePos)
        }
        val list = latestCandidates
        forceHlsMime = false
        userPaused = false
        if (candidateIndex + 1 < list.size) {
            candidateIndex += 1
            sameCandidateRetries = 0
            isRecoveringSignal = true
            recoveryHint = "Respaldo activo • ${list[candidateIndex].label}"
            errorMessage = null
        } else {
            candidateIndex = 0
            sameCandidateRetries = 0
            isRecoveringSignal = true
            recoveryHint = "Reconectando señal principal…"
            errorMessage = null
            reloadNonce++
        }
    }

    // Smooth 450ms retry backoff so transient socket drops settle cleanly
    LaunchedEffect(pendingRetryTick) {
        if (pendingRetryTick > 0) {
            delay(450L)
            reloadNonce++
        }
    }

    // Load media when player engine, activeCandidate (URL or headers), reloadNonce, or HLS override changes
    LaunchedEffect(exoPlayer, activeCandidate, reloadNonce, forceHlsMime) {
        if (playerReleased) return@LaunchedEffect
        if (activeUrl.isBlank()) {
            isBuffering = false
            errorMessage = "La señal seleccionada no tiene una URL válida."
            return@LaunchedEffect
        }
        mediaLoadStartMs = android.os.SystemClock.elapsedRealtime()
        startupLatencyMs = -1L
        errorMessage = null
        isBuffering = true
        userPaused = false
        runCatching {
            val mediaItem = StreamResilienceEngine.buildResilientMediaItem(
                url = activeUrl,
                isChannel = isChannel,
                forceHlsMime = forceHlsMime
            )
            if (forceHlsMime || StreamResilienceEngine.isLikelyHlsUrl(activeUrl)) {
                exoPlayer.setMediaSource(hlsMediaSourceFactory.createMediaSource(mediaItem))
            } else {
                exoPlayer.setMediaItem(mediaItem)
            }
            val targetResumeMs = maxOf(initialPositionMs, pendingSeekPositionMs)
            if (!isChannel && targetResumeMs > 3_000L) {
                exoPlayer.seekTo(targetResumeMs)
            }
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }.onFailure {
            HostHealthTracker.recordFailure(activeUrl)
            switchToNextCandidateOrReload()
        }
    }

    // Apply playback speed & per-language voice pitch in real time
    val activeVoicePreset = voiceSettings.activeVoicePreset()
    val safePitch = activeVoicePreset.pitch.coerceIn(0.5f, 2.0f)
    val currentPitch by rememberUpdatedState(safePitch)
    val currentSpeedValue by rememberUpdatedState(if (isChannel) 1.0f else playbackSpeed.coerceIn(0.5f, 2.0f))
    val currentTargetLanguage by rememberUpdatedState(voiceSettings.selectedLanguage.code)

    LaunchedEffect(exoPlayer, playbackSpeed, isChannel, safePitch, activeUrl, reloadNonce) {
        if (playerReleased) return@LaunchedEffect
        val speed = if (isChannel) 1.0f else playbackSpeed.coerceIn(0.5f, 2.0f)
        runCatching {
            exoPlayer.playbackParameters = PlaybackParameters(speed, safePitch)
        }
    }

    // Apply preferred audio & subtitle language across multi-audio / captioned streams
    LaunchedEffect(exoPlayer, voiceSettings.selectedLanguage, activeUrl, subtitlesEnabled) {
        if (playerReleased) return@LaunchedEffect
        runCatching {
            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                .buildUpon()
                .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                .setPreferredAudioLanguage(voiceSettings.selectedLanguage.code)
                .setPreferredTextLanguage(voiceSettings.selectedLanguage.code)
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !subtitlesEnabled)
                .build()
        }
    }

    // Apply PRO video quality / bitrate cap dynamically
    LaunchedEffect(exoPlayer, selectedQuality, activeUrl) {
        if (playerReleased) return@LaunchedEffect
        runCatching {
            val builder = exoPlayer.trackSelectionParameters.buildUpon()
            if (selectedQuality == StreamQualityPreset.AUTO_PRO) {
                builder.clearVideoSizeConstraints()
                    .setViewportSizeToPhysicalDisplaySize(context, true)
                    .setForceHighestSupportedBitrate(false)
                    .setMaxVideoBitrate(Int.MAX_VALUE)
            } else {
                builder.setMaxVideoSize(selectedQuality.maxWidth, selectedQuality.maxHeight)
                    .setForceHighestSupportedBitrate(selectedQuality == StreamQualityPreset.HD_1080)
                    .setMaxVideoBitrate(selectedQuality.maxBitrate)
            }
            exoPlayer.trackSelectionParameters = builder.build()
        }
    }

    // Keep screen active during video playback
    DisposableEffect(hostView, keepScreenOnEnabled, isPlaying, isBuffering) {
        val previous = hostView.keepScreenOn
        hostView.keepScreenOn = keepScreenOnEnabled || isPlaying || isBuffering
        onDispose {
            hostView.keepScreenOn = previous
        }
    }

    // Save playback progress and cleanly pause/resume across background lifecycle transitions
    var resumeAfterLifecyclePause by remember { mutableStateOf(false) }
    DisposableEffect(lifecycleOwner, exoPlayer, currentItemId) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    val pos = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(0L)
                    val dur = runCatching { exoPlayer.duration.coerceAtLeast(0L) }.getOrDefault(0L)
                    if (!isChannel && pos > 0L) {
                        pendingSeekPositionMs = pos
                        onSaveProgress(pos, dur)
                    }
                    resumeAfterLifecyclePause = !userPaused && (exoPlayer.isPlaying || exoPlayer.playWhenReady)
                    runCatching { exoPlayer.pause() }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (resumeAfterLifecyclePause && !userPaused && !playerReleased && errorMessage == null) {
                        runCatching { exoPlayer.play() }
                    }
                    resumeAfterLifecyclePause = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Listen to Player events with multi-tier silent self-healing & first-frame tracking
    DisposableEffect(exoPlayer, streamUrl, currentItemId) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
                hasRenderableVideoTrack = true
                isBuffering = false
                isRecoveringSignal = false
                val elapsed = (android.os.SystemClock.elapsedRealtime() - mediaLoadStartMs).coerceAtLeast(1L)
                if (startupLatencyMs <= 0L) {
                    startupLatencyMs = elapsed
                }
                HostHealthTracker.recordSuccess(latestActiveCandidate.url, elapsed)
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    hasRenderedFirstFrame = true
                    hasRenderableVideoTrack = true
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                val videoGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_VIDEO }
                val hasSupportedVideo = videoGroups.any { group ->
                    (0 until group.length).any { idx -> group.isTrackSupported(idx) || group.isTrackSelected(idx) }
                }
                val hasAudioGroups = tracks.groups.any { it.type == C.TRACK_TYPE_AUDIO }
                val hasDecoderVideo = (exoPlayer.videoSize.width > 0 && exoPlayer.videoSize.height > 0) ||
                    exoPlayer.videoFormat != null
                if (hasDecoderVideo || (videoGroups.isNotEmpty() && hasSupportedVideo)) {
                    hasRenderableVideoTrack = true
                    if (hasDecoderVideo) {
                        hasRenderedFirstFrame = true
                    }
                } else if (videoGroups.isNotEmpty()) {
                    hasRenderableVideoTrack = false
                } else if (hasAudioGroups) {
                    hasRenderableVideoTrack = false
                }
                val parsed = extractAudioTracks(tracks)
                audioTracks = parsed
                subtitleTracks = extractSubtitleTracks(tracks)
                val desiredTrack = parsed.firstOrNull {
                    it.languageCode?.lowercase()?.startsWith(currentTargetLanguage) == true
                }
                if (desiredTrack != null && !desiredTrack.isSelected) {
                    val audioGroup = tracks.groups
                        .filter { it.type == C.TRACK_TYPE_AUDIO }
                        .getOrNull(desiredTrack.groupIndex)
                    if (audioGroup != null) {
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                            .buildUpon()
                            .setOverrideForType(
                                TrackSelectionOverride(audioGroup.mediaTrackGroup, desiredTrack.trackIndex)
                            )
                            .build()
                    }
                }
            }

            override fun onAudioSessionIdChanged(newAudioSessionId: Int) {
                if (newAudioSessionId > 0) {
                    audioSessionId = newAudioSessionId
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_BUFFERING && hasRenderedFirstFrame && !userPaused) {
                    rebufferCount += 1
                }
                if (playbackState == Player.STATE_READY) {
                    if (exoPlayer.audioSessionId > 0) {
                        audioSessionId = exoPlayer.audioSessionId
                    }
                    val hasDecoderVideo = (exoPlayer.videoSize.width > 0 && exoPlayer.videoSize.height > 0) ||
                        exoPlayer.videoFormat != null
                    if (hasDecoderVideo) {
                        hasRenderedFirstFrame = true
                        hasRenderableVideoTrack = true
                    }
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    errorMessage = null
                    sameCandidateRetries = 0
                    isRecoveringSignal = false
                    recoveryHint = null
                    exoPlayer.playbackParameters = PlaybackParameters(currentSpeedValue, currentPitch)
                } else if (playbackState == Player.STATE_ENDED) {
                    if (isChannel) {
                        // Live broadcast unexpectedly signaled ENDED -> smoothly reconnect live edge or next mirror
                        switchToNextCandidateOrReload()
                    } else {
                        val dur = exoPlayer.duration.coerceAtLeast(durationMs)
                        if (dur > 0L) {
                            onSaveProgress(dur, dur)
                        }
                        val next = currentNextEpisode
                        if (currentAutoPlayNext && next != null) {
                            currentOnSelectEpisode(next)
                        }
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) {
                    isBuffering = false
                    isRecoveringSignal = false
                    val hasDecoderVideo = (exoPlayer.videoSize.width > 0 && exoPlayer.videoSize.height > 0) ||
                        exoPlayer.videoFormat != null
                    if (hasDecoderVideo) {
                        hasRenderedFirstFrame = true
                        hasRenderableVideoTrack = true
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                com.example.studio.StudioDiagnosticsLog.record(
                    category = com.example.studio.DiagnosticCategory.PLAYBACK,
                    severity = com.example.studio.DiagnosticSeverity.ERROR,
                    source = if (isChannel) "IPTV" else "VOD",
                    message = "${error.errorCodeName}: ${error.localizedMessage ?: "Error de reproducción"}"
                )
                if (!isChannel) {
                    val livePos = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(0L)
                    pendingSeekPositionMs = maxOf(pendingSeekPositionMs, livePos)
                }
                // 1. Live window drift: recover silently at the live edge
                if (isChannel && StreamResilienceEngine.isBehindLiveWindowError(error)) {
                    isRecoveringSignal = true
                    recoveryHint = "Sincronizando emisión en vivo…"
                    errorMessage = null
                    exoPlayer.seekToDefaultPosition()
                    exoPlayer.prepare()
                    exoPlayer.playWhenReady = true
                    return
                }
                HostHealthTracker.recordFailure(latestActiveCandidate.url)

                // 2. Extensionless/tokenized IPTV URLs: retry with explicit HLS MIME type before switching mirrors
                if (isChannel && !forceHlsMime && (
                        error.errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED ||
                            error.errorCode == PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED
                        )
                ) {
                    forceHlsMime = true
                    isRecoveringSignal = true
                    recoveryHint = "Adaptando formato HLS…"
                    errorMessage = null
                    return
                }

                // 3. Quick silent retry on current URL once with 450ms backoff before rotating CDN mirror
                if (sameCandidateRetries < 1) {
                    sameCandidateRetries += 1
                    isRecoveringSignal = true
                    recoveryHint = "Estabilizando señal…"
                    errorMessage = null
                    pendingRetryTick += 1
                    return
                }

                // 4. Auto-rotate seamlessly to protocol variant / CDN mirror / category backup
                val candidates = latestCandidates
                if (candidateIndex + 1 < candidates.size) {
                    val nextIndex = candidateIndex + 1
                    val nextCandidate = candidates[nextIndex]
                    candidateIndex = nextIndex
                    sameCandidateRetries = 0
                    forceHlsMime = false
                    isRecoveringSignal = true
                    recoveryHint = "Cambiando a ${nextCandidate.label}…"
                    isBuffering = true
                    errorMessage = null
                } else {
                    isRecoveringSignal = false
                    recoveryHint = null
                    isBuffering = false
                    controlsLocked = false
                    errorMessage = "No se pudo estabilizar la señal en este momento (${error.errorCodeName})."
                }
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            playerReleased = true
            runCatching {
                val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                if (!isChannel && pos > 0L) {
                    pendingSeekPositionMs = maxOf(pendingSeekPositionMs, pos)
                }
                onSaveProgress(pos, exoPlayer.duration.coerceAtLeast(0L))
            }
            runCatching { exoPlayer.removeListener(listener) }
            runCatching { exoPlayer.clearVideoSurface() }
            runCatching { exoPlayer.stop() }
            runCatching { exoPlayer.release() }
            VexoraApplication.trimImageMemoryCache(context)
        }
    }

    // Unified Live TV & VOD Frame Freeze / Black-Screen / Buffering Watchdog
    LaunchedEffect(activeCandidate, reloadNonce, isChannel, currentItemId) {
        var lastObservedPosMs = -1L
        var stalledSeconds = 0
        var blackScreenSeconds = 0
        while (true) {
            delay(1_000L)
            val posMs = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(0L)
            val playerPlaying = runCatching { exoPlayer.isPlaying }.getOrDefault(false)
            val playbackState = runCatching { exoPlayer.playbackState }.getOrDefault(Player.STATE_IDLE)
            if (!userPaused && errorMessage == null && !isScrubbing && playbackState != Player.STATE_ENDED) {
                val hasActiveVideoOutput = runCatching {
                    (exoPlayer.videoSize.width > 0 && exoPlayer.videoSize.height > 0) ||
                        exoPlayer.videoFormat != null
                }.getOrDefault(false)
                if (hasActiveVideoOutput && !hasRenderedFirstFrame) {
                    hasRenderedFirstFrame = true
                    hasRenderableVideoTrack = true
                }
                val isAdvancing = playerPlaying && lastObservedPosMs >= 0L && posMs > lastObservedPosMs
                if (isAdvancing && hasRenderableVideoTrack && !hasRenderedFirstFrame) {
                    hasRenderedFirstFrame = true
                }
                val blackScreenNoVideo = isChannel &&
                    !hasRenderedFirstFrame &&
                    !hasActiveVideoOutput &&
                    playbackState == Player.STATE_READY
                val frameFrozen = isBuffering || !playerPlaying || (lastObservedPosMs >= 0L && posMs == lastObservedPosMs)
                // Only query ConnectivityManager IPC when actually encountering playback trouble
                val hasNetwork = if (blackScreenNoVideo || frameFrozen) {
                    StreamResilienceEngine.hasNetworkConnection(context)
                } else {
                    true
                }
                if (blackScreenNoVideo) {
                    blackScreenSeconds++
                    if (hasNetwork && ((!hasRenderableVideoTrack && blackScreenSeconds >= 4) || blackScreenSeconds >= 8)) {
                        blackScreenSeconds = 0
                        stalledSeconds = 0
                        recoveryHint = "Sin imagen • Buscando señal HD…"
                        switchToNextCandidateOrReload()
                        lastObservedPosMs = posMs
                        continue
                    }
                } else {
                    blackScreenSeconds = 0
                }

                if (frameFrozen) {
                    stalledSeconds++
                    if (isChannel) {
                        if (stalledSeconds == 2 && hasNetwork) {
                            runCatching { exoPlayer.seekToDefaultPosition() }
                        } else if (stalledSeconds >= 4 && hasNetwork) {
                            stalledSeconds = 0
                            val list = latestCandidates
                            if (candidateIndex + 1 < list.size) {
                                val nextIndex = candidateIndex + 1
                                candidateIndex = nextIndex
                                sameCandidateRetries = 0
                                forceHlsMime = false
                                isRecoveringSignal = true
                                recoveryHint = "Señal lenta • ${list[nextIndex].label}"
                            } else {
                                isRecoveringSignal = true
                                recoveryHint = "Refrescando señal en vivo…"
                                runCatching {
                                    exoPlayer.seekToDefaultPosition()
                                    exoPlayer.prepare()
                                    exoPlayer.playWhenReady = true
                                }
                            }
                        }
                    } else {
                        if (stalledSeconds == 4 && hasNetwork) {
                            pendingSeekPositionMs = maxOf(pendingSeekPositionMs, posMs)
                            isRecoveringSignal = true
                            recoveryHint = "Re-sincronizando reproducción…"
                            runCatching {
                                if (posMs > 1_000L) exoPlayer.seekTo(posMs)
                                exoPlayer.prepare()
                                exoPlayer.playWhenReady = true
                            }
                        } else if (stalledSeconds >= 7 && hasNetwork) {
                            stalledSeconds = 0
                            pendingSeekPositionMs = maxOf(pendingSeekPositionMs, posMs)
                            switchToNextCandidateOrReload()
                        }
                    }
                } else {
                    stalledSeconds = 0
                }
            } else {
                stalledSeconds = 0
                blackScreenSeconds = 0
            }
            lastObservedPosMs = posMs
        }
    }

    // Auto-resume playback automatically when device connectivity returns after a drop
    DisposableEffect(context, exoPlayer) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            onDispose {}
        } else {
            var disposed = false
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    if (disposed) return
                    val label = detectNetworkTypeLabel(context)
                    hostView.post {
                        if (disposed || !hostView.isAttachedToWindow) return@post
                        cachedNetworkTypeLabel = label
                        val idle = runCatching { exoPlayer.playbackState == Player.STATE_IDLE }.getOrDefault(false)
                        if (errorMessage != null || idle) {
                            errorMessage = null
                            isRecoveringSignal = true
                            recoveryHint = "Red recuperada • Conectando…"
                            reloadNonce += 1
                        }
                    }
                }

                override fun onLost(network: Network) {
                    if (disposed) return
                    val label = detectNetworkTypeLabel(context)
                    hostView.post {
                        if (disposed || !hostView.isAttachedToWindow) return@post
                        cachedNetworkTypeLabel = label
                    }
                }

                override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                    if (disposed) return
                    val validated = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    val label = when {
                        !networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) -> "Sin red"
                        networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                        networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                        networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Móvil"
                        networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
                        else -> "Red"
                    }
                    hostView.post {
                        if (disposed || !hostView.isAttachedToWindow) return@post
                        if (cachedNetworkTypeLabel != label) cachedNetworkTypeLabel = label
                        if (validated && (errorMessage != null || (isRecoveringSignal && isBuffering))) {
                            errorMessage = null
                            recoveryHint = "Señal de red validada • Estabilizando…"
                            runCatching {
                                if (isChannel) exoPlayer.seekToDefaultPosition()
                                exoPlayer.prepare()
                                exoPlayer.playWhenReady = true
                            }
                        }
                    }
                }
            }
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            runCatching { cm.registerNetworkCallback(request, callback) }
            onDispose {
                disposed = true
                runCatching { cm.unregisterNetworkCallback(callback) }
            }
        }
    }

    // Poll position & telemetry only while HUD/sheet is visible (zero hidden-HUD recompositions on Android 15)
    LaunchedEffect(exoPlayer, currentItemId, controlsVisible, showSignalProSheet) {
        var tick = 0
        while (true) {
            val posNow = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(currentPositionMs)
            val dur = runCatching { exoPlayer.duration }.getOrDefault(-1L)
            if (!isChannel && posNow > 0L) {
                pendingSeekPositionMs = maxOf(pendingSeekPositionMs, posNow)
            }
            val hudVisible = controlsVisible || showSignalProSheet
            if (hudVisible) {
                if (!isScrubbing && currentPositionMs != posNow) {
                    currentPositionMs = posNow
                }
                if (dur > 0L && durationMs != dur) durationMs = dur
                runCatching {
                    val videoSize = exoPlayer.videoSize
                    val videoFormat = exoPlayer.videoFormat
                    val bufferedPos = exoPlayer.bufferedPosition.coerceAtLeast(0L)
                    val bufferAhead = (bufferedPos - posNow).coerceAtLeast(0L)
                    val dropped = exoPlayer.videoDecoderCounters?.droppedBufferCount ?: 0
                    val liveOffset = if (isChannel) exoPlayer.currentLiveOffset.takeIf { it >= 0L } ?: -1L else -1L
                    val estBps = runCatching { bandwidthMeter.bitrateEstimate }.getOrDefault(0L)
                    val updated = SignalTelemetrySnapshot(
                        videoWidth = if (videoSize.width > 0) videoSize.width else (videoFormat?.width?.coerceAtLeast(0) ?: 0),
                        videoHeight = if (videoSize.height > 0) videoSize.height else (videoFormat?.height?.coerceAtLeast(0) ?: 0),
                        videoBitrateBps = videoFormat?.bitrate?.coerceAtLeast(0) ?: 0,
                        estimatedBandwidthBps = estBps.coerceAtLeast(0L),
                        frameRate = videoFormat?.frameRate?.takeIf { it > 0f } ?: 0f,
                        videoCodecLabel = formatCodecLabel(videoFormat?.sampleMimeType ?: videoFormat?.codecs),
                        bufferAheadMs = bufferAhead,
                        droppedFrames = dropped,
                        rebufferCount = rebufferCount,
                        liveOffsetMs = liveOffset,
                        startupLatencyMs = startupLatencyMs,
                        networkTypeLabel = cachedNetworkTypeLabel,
                        isPlaying = exoPlayer.isPlaying,
                        isBuffering = isBuffering,
                        isRecovering = isRecoveringSignal,
                        activeMirrorIndex = candidateIndex,
                        totalMirrors = latestCandidates.size.coerceAtLeast(1)
                    )
                    if (updated != telemetrySnapshot) {
                        telemetrySnapshot = updated
                    }
                }
            }
            tick++
            if (tick % 5 == 0 && !isChannel && posNow > 0L) {
                onSaveProgress(posNow, if (dur > 0L) dur else durationMs)
            }
            delay(if (hudVisible) 1_000L else 2_500L)
        }
    }

    // Auto-hide overlay controls
    LaunchedEffect(controlsVisible, isPlaying, errorMessage, controlsInteractionTick, controlsLocked) {
        if (controlsVisible && (isPlaying || controlsLocked) && errorMessage == null) {
            delay(4000L)
            controlsVisible = false
        }
    }

    // Handle fullscreen orientation: phones use vertical with bottom controls when not fullscreen,
    // and switch to horizontal landscape when activating fullscreen.
    val isPhoneFormFactor = deviceReport.formFactor == DeviceFormFactor.PHONE && deviceReport.smallestScreenWidthDp < 600
    DisposableEffect(isFullscreen, isPhoneFormFactor) {
        val window = activity?.window
        if (activity != null && window != null) {
            runCatching {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (isFullscreen) {
                    activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    controller.hide(WindowInsetsCompat.Type.systemBars())
                } else {
                    activity.requestedOrientation = if (isPhoneFormFactor) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    }
                    controller.show(WindowInsetsCompat.Type.navigationBars())
                    if (isPhoneFormFactor) {
                        controller.show(WindowInsetsCompat.Type.statusBars())
                    } else {
                        controller.hide(WindowInsetsCompat.Type.statusBars())
                    }
                }
            }
        }
        onDispose {
            if (activity != null && activity.window != null) {
                runCatching {
                    activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                    controller.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    controller.show(WindowInsetsCompat.Type.navigationBars())
                    controller.hide(WindowInsetsCompat.Type.statusBars())
                }
            }
        }
    }

    val signalBadgeText = when {
        isRecoveringSignal -> recoveryHint ?: "Estabilizando señal…"
        activeCandidate.tier == SignalTier.PRIMARY -> "SEÑAL PRO ESTABLE"
        activeCandidate.tier == SignalTier.MIRROR -> "ESPEJO CDN ACTIVO"
        activeCandidate.tier == SignalTier.HEADER_ALT -> "PERFIL COMPATIBLE"
        activeCandidate.tier == SignalTier.PROTOCOL_ALT -> "SEÑAL ALTERNA ESTABLE"
        activeCandidate.tier == SignalTier.FAMILY_BACKUP -> "RESPALDO RED PRO"
        else -> "RESPALDO CONTINUO"
    }

    fun zapRelativeChannel(delta: Int) {
        if (!isChannel || channelsForZapping.size <= 1) return
        val currentIdx = channelsForZapping.indexOfFirst { it.id == currentItemId }
        val base = if (currentIdx >= 0) currentIdx else 0
        val nextIdx = (base + delta + channelsForZapping.size) % channelsForZapping.size
        onSelectChannel(channelsForZapping[nextIdx])
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.MediaPlayPause, Key.Spacebar -> {
                        if (exoPlayer.isPlaying) {
                            userPaused = true
                            exoPlayer.pause()
                        } else {
                            userPaused = false
                            exoPlayer.play()
                        }
                        controlsVisible = true
                        true
                    }
                    Key.MediaPlay -> {
                        userPaused = false
                        exoPlayer.play()
                        controlsVisible = true
                        true
                    }
                    Key.MediaPause -> {
                        userPaused = true
                        exoPlayer.pause()
                        controlsVisible = true
                        true
                    }
                    Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
                        if (!controlsVisible) {
                            controlsVisible = true
                            true
                        } else {
                            false
                        }
                    }
                    Key.DirectionUp -> {
                        controlsVisible = true
                        false
                    }
                    Key.DirectionDown -> {
                        if (!controlsVisible) {
                            controlsVisible = true
                            true
                        } else {
                            false
                        }
                    }
                    Key.MediaRewind, Key.DirectionLeft -> {
                        if (!isChannel) {
                            exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
                            controlsVisible = true
                            true
                        } else if (!controlsVisible) {
                            controlsVisible = true
                            true
                        } else {
                            false
                        }
                    }
                    Key.MediaFastForward, Key.DirectionRight -> {
                        if (!isChannel) {
                            val target = exoPlayer.currentPosition + 10_000L
                            exoPlayer.seekTo(if (durationMs > 0L) target.coerceAtMost(durationMs) else target)
                            controlsVisible = true
                            true
                        } else if (!controlsVisible) {
                            controlsVisible = true
                            true
                        } else {
                            false
                        }
                    }
                    Key.ChannelUp, Key.PageUp -> {
                        if (isChannel && channelsForZapping.size > 1) {
                            zapRelativeChannel(1)
                            true
                        } else false
                    }
                    Key.ChannelDown, Key.PageDown -> {
                        if (isChannel && channelsForZapping.size > 1) {
                            zapRelativeChannel(-1)
                            true
                        } else false
                    }
                    Key.F, Key.ZoomIn -> {
                        isFullscreen = !isFullscreen
                        controlsVisible = true
                        true
                    }
                    Key.Menu, Key.Info -> {
                        showSignalProSheet = true
                        true
                    }
                    else -> false
                }
            }
            .testTag("video_player_screen")
    ) {
        val isLandscapeSplit = maxWidth >= 600.dp && maxWidth > maxHeight

        val renderVideoStage: @Composable (Modifier) -> Unit = { stageModifier ->
            Box(
                modifier = stageModifier
                    .background(Color.Black)
                    .onSizeChanged {
                        playerContainerWidthPx = it.width
                        playerContainerHeightPx = it.height
                    }
            ) {
            AndroidView(
                factory = { ctx ->
                    val inflated = runCatching {
                        LayoutInflater.from(ctx).inflate(R.layout.vexora_texture_player_view, null, false) as? PlayerView
                    }.getOrNull()
                    (inflated ?: PlayerView(ctx).apply {
                        useController = false
                        keepScreenOn = true
                        subtitleView?.visibility = android.view.View.VISIBLE
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }).apply {
                        setKeepContentOnPlayerReset(true)
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        player = exoPlayer
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                    view.keepScreenOn = keepScreenOnEnabled || isPlaying || isBuffering
                    view.resizeMode = if (zoomToFill) {
                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    } else {
                        AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                },
                modifier = Modifier.fillMaxSize()
            )


            // Gesture & tap backdrop beneath HUD overlays (left = Brightness 5-100%, right = Volume 0-200%, double-tap ±10s VOD)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentItemId, controlsLocked) {
                        var activeSideIsLeft = true
                        detectVerticalDragGestures(
                            onDragStart = { offset ->
                                if (controlsLocked) return@detectVerticalDragGestures
                                val midX = if (playerContainerWidthPx > 0) playerContainerWidthPx / 2f else size.width / 2f
                                activeSideIsLeft = offset.x < midX
                            },
                            onVerticalDrag = { change, dragAmount ->
                                if (controlsLocked) return@detectVerticalDragGestures
                                change.consume()
                                val spanPx = (playerContainerHeightPx * 0.65f).coerceAtLeast(240f)
                                val delta = -dragAmount / spanPx
                                if (activeSideIsLeft) {
                                    applyBrightness(brightnessFraction + delta)
                                    gestureHudMode = "BRIGHTNESS"
                                } else {
                                    applyVolume(volumeLevel + (delta * 2f))
                                    gestureHudMode = "VOLUME"
                                }
                                gestureHudTick += 1
                            }
                        )
                    }
                    .pointerInput(currentItemId, controlsLocked, isChannel, durationMs) {
                        detectTapGestures(
                            onTap = {
                                controlsVisible = !controlsVisible
                                if (controlsVisible) controlsInteractionTick++
                            },
                            onDoubleTap = { offset ->
                                if (controlsLocked || isChannel) return@detectTapGestures
                                val midX = if (playerContainerWidthPx > 0) playerContainerWidthPx / 2f else size.width / 2f
                                val basePos = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(currentPositionMs)
                                val deltaMs = if (offset.x < midX) -10_000L else 10_000L
                                val rawTarget = (basePos + deltaMs).coerceAtLeast(0L)
                                val clamped = if (durationMs > 0L) rawTarget.coerceAtMost(durationMs) else rawTarget
                                currentPositionMs = clamped
                                pendingSeekPositionMs = clamped
                                runCatching { exoPlayer.seekTo(clamped) }
                                gestureHudMode = if (deltaMs < 0L) "SEEK_BACK" else "SEEK_FWD"
                                gestureHudTick += 1
                                controlsInteractionTick++
                            }
                        )
                    }
            )

            // Non-intrusive Pro Ultra Signal Stabilization Pill while buffering/recovering
            if ((isBuffering || isRecoveringSignal) && errorMessage == null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        color = VexoraCyan,
                        strokeWidth = 3.dp,
                        modifier = Modifier
                            .size(46.dp)
                            .testTag("player_buffering")
                    )
                    if (isRecoveringSignal && !recoveryHint.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ObsidianSurfaceElevated.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SignalCellularAlt,
                                    contentDescription = null,
                                    tint = VexoraCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = recoveryHint ?: "",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Brightness / Volume / Double-tap Seek HUD Pill
            val activeGestureHud = gestureHudMode
            if (activeGestureHud == "BRIGHTNESS" || activeGestureHud == "VOLUME") {
                val isBright = activeGestureHud == "BRIGHTNESS"
                VerticalGestureMeterPill(
                    isBrightness = isBright,
                    value = if (isBright) brightnessFraction else volumeLevel,
                    modifier = Modifier
                        .align(if (isBright) Alignment.CenterStart else Alignment.CenterEnd)
                        .padding(horizontal = 22.dp)
                )
            } else if (activeGestureHud == "SEEK_BACK" || activeGestureHud == "SEEK_FWD") {
                val isBack = activeGestureHud == "SEEK_BACK"
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurfaceElevated.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(if (isBack) Alignment.CenterStart else Alignment.CenterEnd)
                        .padding(horizontal = 28.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isBack) Icons.Filled.Replay10 else Icons.Filled.Forward10,
                            contentDescription = null,
                            tint = VexoraCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isBack) "−10s" else "+10s",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }
            }

            // Custom Vexora TV Pro Ultra Overlay HUD (Top bar remains visible on error so Back/Signal switch stay reachable)
            androidx.compose.animation.AnimatedVisibility(
                visible = (controlsVisible && !controlsLocked) || errorMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.78f),
                                    Color.Black.copy(alpha = 0.16f),
                                    Color.Black.copy(alpha = 0.86f)
                                )
                            )
                        )
                        .padding(12.dp)
                ) {
                    // Top HUD Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                    .testTag("player_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                    tint = Color.White
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier
                                .weight(1.15f)
                                .horizontalScroll(rememberScrollState())
                        ) {
                            SignalLiveBadgePill(
                                telemetry = telemetrySnapshot,
                                onClick = { showSignalProSheet = true },
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            IconButton(
                                onClick = { showSignalProSheet = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                    .testTag("player_quality_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Hd,
                                    contentDescription = "Calidad y Señal PRO",
                                    tint = if (selectedQuality != StreamQualityPreset.AUTO_PRO || usingFallback) {
                                        VexoraAmber
                                    } else {
                                        VexoraCyan
                                    }
                                )
                            }
                            if (isChannel && signalCandidates.size > 1) {
                                IconButton(
                                    onClick = { switchToNextCandidateOrReload() },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                        .testTag("player_switch_signal_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SwapHoriz,
                                        contentDescription = "Cambiar espejo de señal",
                                        tint = if (usingFallback) VexoraAmber else VexoraCyan
                                    )
                                }
                            }
                            IconButton(
                                onClick = { subtitlesEnabled = !subtitlesEnabled },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                    .testTag("player_subtitles_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ClosedCaption,
                                    contentDescription = if (subtitlesEnabled) "Desactivar subtítulos" else "Activar subtítulos",
                                    tint = if (subtitlesEnabled) VexoraCyan else Color.White.copy(alpha = 0.55f)
                                )
                            }
                            IconButton(
                                onClick = { showVoiceSheet = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                    .testTag("player_voice_language_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RecordVoiceOver,
                                    contentDescription = "Cambiador de voz por idioma",
                                    tint = if (activeVoicePreset != VoicePreset.ORIGINAL) VexoraCyan else Color.White
                                )
                            }
                            if (!isChannel) {
                                TextButton(
                                    onClick = {
                                        val nextIdx = (speedOptions.indexOf(playbackSpeed) + 1) % speedOptions.size
                                        playbackSpeed = speedOptions[nextIdx]
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .tvFocusHighlight(shape = RoundedCornerShape(10.dp), focusedScale = 1.06f)
                                        .testTag("player_speed_button")
                                ) {
                                    Text(
                                        text = if (playbackSpeed == 1.0f) "1x" else "${playbackSpeed}x",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (playbackSpeed == 1.0f) Color.White else VexoraCyan
                                    )
                                }
                            }
                            if (nextEpisode != null) {
                                IconButton(
                                    onClick = { onSelectEpisode(nextEpisode) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                        .testTag("player_next_episode_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SkipNext,
                                        contentDescription = "Siguiente episodio",
                                        tint = VexoraCyan
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showSwitchSheet = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                    .testTag("player_switch_list_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                    contentDescription = if (isChannel) "Cambiar canal" else "Ver episodios",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                    .testTag("player_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorito",
                                    tint = if (isFavorite) VexoraLiveRed else Color.White
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                controlsLocked = true
                                controlsVisible = true
                                controlsInteractionTick++
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                .testTag("player_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LockOpen,
                                contentDescription = "Bloquear controles",
                                tint = Color.White
                            )
                        }
                    }

                    // On-screen interactive Brightness (Left) and 0-200% Volume (Right) gesture rails
                    if (errorMessage == null && gestureHudMode == null && (isFullscreen || isLandscapeSplit)) {
                        OnScreenVerticalControlRail(
                            isBrightness = true,
                            value = brightnessFraction,
                            onValueChange = { applyBrightness(it) },
                            onInteraction = { controlsInteractionTick++ },
                            compactMode = !isFullscreen,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 4.dp)
                        )
                        OnScreenVerticalControlRail(
                            isBrightness = false,
                            value = volumeLevel,
                            onValueChange = { applyVolume(it) },
                            onInteraction = { controlsInteractionTick++ },
                            compactMode = !isFullscreen,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 4.dp)
                        )
                    }

                    // Center Transport Row (Live TV supports Prev/Next channel zapping; VOD supports ±10s seek)
                    if (errorMessage == null) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isChannel) {
                            IconButton(
                                onClick = {
                                    val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                    currentPositionMs = target
                                    pendingSeekPositionMs = target
                                    exoPlayer.seekTo(target)
                                    controlsInteractionTick++
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                    .testTag("player_rewind_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Replay10,
                                    contentDescription = "Retroceder 10 segundos",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        } else if (channelsForZapping.size > 1) {
                            IconButton(
                                onClick = { zapRelativeChannel(-1) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                    .testTag("player_prev_channel_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SkipPrevious,
                                    contentDescription = "Canal anterior",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = VexoraCyan.copy(alpha = 0.94f),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .size(58.dp)
                                .tvFocusHighlight(shape = CircleShape, focusColor = Color.White, focusedScale = 1.08f)
                        ) {
                            IconButton(
                                onClick = {
                                    if (exoPlayer.isPlaying) {
                                        userPaused = true
                                        exoPlayer.pause()
                                    } else {
                                        userPaused = false
                                        exoPlayer.play()
                                    }
                                    controlsInteractionTick++
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("player_play_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                                    tint = ObsidianBg,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        if (!isChannel) {
                            IconButton(
                                onClick = {
                                    val rawTarget = exoPlayer.currentPosition + 10_000L
                                    val target = if (durationMs > 0L) rawTarget.coerceAtMost(durationMs) else rawTarget
                                    currentPositionMs = target
                                    pendingSeekPositionMs = target
                                    exoPlayer.seekTo(target)
                                    controlsInteractionTick++
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                    .testTag("player_forward_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Forward10,
                                    contentDescription = "Adelantar 10 segundos",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        } else if (channelsForZapping.size > 1) {
                            IconButton(
                                onClick = { zapRelativeChannel(1) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                    .testTag("player_next_channel_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SkipNext,
                                    contentDescription = "Siguiente canal",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    // Bottom Scrubber / Live Telemetry + Fullscreen Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isChannel) {
                            LivePulseBadge()
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    1.dp,
                                    if (usingFallback) VexoraAmber.copy(alpha = 0.55f) else VexoraCyan.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showSignalProSheet = true }
                                    .testTag("hud_signal_pro_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SignalCellularAlt,
                                        contentDescription = null,
                                        tint = if (usingFallback) VexoraAmber else VexoraCyan,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "$signalBadgeText (${candidateIndex + 1}/${signalCandidates.size}) • ${selectedQuality.labelEs}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            val displayedPosMs = if (isScrubbing && durationMs > 0L) {
                                (scrubFraction * durationMs).toLong()
                            } else {
                                currentPositionMs
                            }
                            Text(
                                text = formatDuration(displayedPosMs),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                            Slider(
                                value = if (isScrubbing) {
                                    scrubFraction.coerceIn(0f, 1f)
                                } else if (durationMs > 0L) {
                                    (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    0f
                                },
                                onValueChange = { fraction ->
                                    if (durationMs > 0L) {
                                        isScrubbing = true
                                        scrubFraction = fraction.coerceIn(0f, 1f)
                                        controlsInteractionTick++
                                    }
                                },
                                onValueChangeFinished = {
                                    if (isScrubbing && durationMs > 0L) {
                                        val newPos = (scrubFraction * durationMs).toLong().coerceAtLeast(0L)
                                        currentPositionMs = newPos
                                        pendingSeekPositionMs = newPos
                                        exoPlayer.seekTo(newPos)
                                        onSaveProgress(newPos, durationMs)
                                    }
                                    isScrubbing = false
                                    controlsInteractionTick++
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = VexoraCyan,
                                    activeTrackColor = VexoraCyan,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_seek_slider")
                            )
                            Text(
                                text = formatDuration(durationMs),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }

                        IconButton(
                            onClick = { zoomToFill = !zoomToFill },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                .testTag("player_resize_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AspectRatio,
                                contentDescription = if (zoomToFill) "Ajustar a pantalla" else "Rellenar pantalla",
                                tint = if (zoomToFill) VexoraCyan else Color.White
                            )
                        }

                        IconButton(
                            onClick = { isFullscreen = !isFullscreen },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .tvFocusHighlight(shape = CircleShape, focusedScale = 1.08f)
                                .testTag("player_fullscreen_button")
                        ) {
                            Icon(
                                imageVector = if (isFullscreen) {
                                    Icons.Filled.FullscreenExit
                                } else {
                                    Icons.Filled.Fullscreen
                                },
                                contentDescription = if (isFullscreen) "Salir de pantalla completa" else "Pantalla completa",
                                tint = Color.White
                            )
                        }
                    }
                    }
                }
            }

            // Error Recovery Overlay (only reached if all retry tiers & mirrors fail)
            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurfaceElevated.copy(alpha = 0.95f),
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(VexoraLiveRed.copy(alpha = 0.7f), VexoraCyan.copy(alpha = 0.5f))
                        )
                    ),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                        .fillMaxWidth(0.92f)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = VexoraLiveRed,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    candidateIndex = 0
                                    sameCandidateRetries = 0
                                    forceHlsMime = false
                                    userPaused = false
                                    errorMessage = null
                                    isBuffering = true
                                    reloadNonce++
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                                modifier = Modifier.testTag("player_retry_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = ObsidianBg)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reintentar", color = ObsidianBg)
                            }
                            if (signalCandidates.size > 1) {
                                OutlinedButton(
                                    onClick = { switchToNextCandidateOrReload() },
                                    border = BorderStroke(1.dp, VexoraViolet),
                                    modifier = Modifier.testTag("player_fallback_button")
                                ) {
                                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = VexoraCyan)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Otra señal", color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            // Lock Overlay Chip placed above HUD in z-order so unlock taps are never shadowed by fade-out
            androidx.compose.animation.AnimatedVisibility(
                visible = controlsVisible && controlsLocked && errorMessage == null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp)
            ) {
                Surface(
                    onClick = {
                        controlsLocked = false
                        controlsVisible = true
                        controlsInteractionTick++
                    },
                    shape = CircleShape,
                    color = ObsidianSurfaceElevated.copy(alpha = 0.94f),
                    border = BorderStroke(1.2.dp, VexoraAmber.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("player_unlock_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = "Desbloquear", tint = VexoraAmber, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Pantalla bloqueada • Tocar para desbloquear",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }
            }
        }

        val renderCompanionPane: @Composable (Modifier) -> Unit = { paneModifier ->
            Column(
                modifier = paneModifier
                    .background(ObsidianBg)
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isChannel) {
                                "$subtitle • $signalBadgeText"
                            } else {
                                subtitle
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isChannel) VexoraCyan.copy(alpha = 0.88f) else TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianSurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (usingFallback || selectedQuality != StreamQualityPreset.AUTO_PRO) {
                                    VexoraAmber.copy(alpha = 0.65f)
                                } else {
                                    VexoraCyan.copy(alpha = 0.5f)
                                }
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showSignalProSheet = true }
                                .minimumInteractiveComponentSize()
                                .testTag("portrait_signal_pro_sheet_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Hd,
                                    contentDescription = "Calidad y Señal PRO",
                                    tint = VexoraCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isChannel) "Señal ${candidateIndex + 1}/${signalCandidates.size}" else selectedQuality.labelEs,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }

                        if (isChannel && signalCandidates.size > 1) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianSurfaceElevated,
                                border = BorderStroke(1.dp, VexoraCyan.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { switchToNextCandidateOrReload() }
                                    .minimumInteractiveComponentSize()
                                    .testTag("portrait_switch_signal_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SwapHoriz,
                                        contentDescription = "Cambiar señal",
                                        tint = VexoraCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Espejo",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (activeVoicePreset != VoicePreset.ORIGINAL) {
                                VexoraViolet.copy(alpha = 0.25f)
                            } else {
                                ObsidianSurface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (activeVoicePreset != VoicePreset.ORIGINAL) VexoraViolet else DividerSubtle
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showVoiceSheet = true }
                                .minimumInteractiveComponentSize()
                                .testTag("portrait_voice_language_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RecordVoiceOver,
                                    contentDescription = "Cambiador de voz",
                                    tint = VexoraCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${voiceSettings.selectedLanguage.shortBadge} • ${activeVoicePreset.labelEs}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (isChannel) {
                            LivePulseBadge()
                        } else if (nextEpisode != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (autoPlayNext) VexoraCyan.copy(alpha = 0.16f) else ObsidianSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (autoPlayNext) VexoraCyan else DividerSubtle
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { autoPlayNext = !autoPlayNext }
                                    .minimumInteractiveComponentSize()
                                    .testTag("player_auto_next_button")
                            ) {
                                Text(
                                    text = if (autoPlayNext) "Auto-sig." else "Manual",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (autoPlayNext) VexoraCyan else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                            TextButton(
                                onClick = { onSelectEpisode(nextEpisode) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("portrait_next_episode_button")
                            ) {
                                Text("Siguiente Ep.", color = VexoraCyan)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.SkipNext,
                                    contentDescription = null,
                                    tint = VexoraCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                val uniqueChannelsForZapping = remember(channelsForZapping, zappingSearchQuery) {
                    val unique = channelsForZapping.distinctBy { it.id }
                    val q = zappingSearchQuery.trim()
                    if (q.isEmpty()) unique else unique.filter {
                        it.name.contains(q, ignoreCase = true) ||
                            it.number.contains(q, ignoreCase = true) ||
                            it.category.labelEs.contains(q, ignoreCase = true)
                    }
                }
                val availableSeasons = remember(seriesForEpisodes) {
                    seriesForEpisodes?.seasonNumbers.orEmpty()
                }
                val uniqueEpisodes = remember(seriesForEpisodes, selectedSeasonFilter) {
                    val eps = seriesForEpisodes?.episodes.orEmpty().distinctBy { it.id }
                    val season = selectedSeasonFilter
                    if (season == null) eps else eps.filter { it.season.coerceAtLeast(1) == season }
                }

                Text(
                    text = if (isChannel) {
                        "Zapping PRO ULTRA • ${uniqueChannelsForZapping.size} canales"
                    } else {
                        "Episodios de la serie (${uniqueEpisodes.size})"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = VexoraCyan,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                if (isChannel && channelsForZapping.size > 3) {
                    OutlinedTextField(
                        value = zappingSearchQuery,
                        onValueChange = { zappingSearchQuery = it },
                        placeholder = { Text("Filtrar canal en zapping…") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = VexoraCyan, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (zappingSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { zappingSearchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Limpiar", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VexoraCyan,
                            unfocusedBorderColor = DividerSubtle,
                            focusedContainerColor = ObsidianSurfaceElevated,
                            unfocusedContainerColor = ObsidianSurfaceElevated,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("player_zapping_search")
                    )
                } else if (!isChannel && availableSeasons.size > 1) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedSeasonFilter == null,
                                onClick = { selectedSeasonFilter = null },
                                label = { Text("Todas") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VexoraCyan,
                                    selectedLabelColor = ObsidianBg,
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                        items(availableSeasons, key = { "p_season_$it" }) { sNum ->
                            FilterChip(
                                selected = selectedSeasonFilter == sNum,
                                onClick = { selectedSeasonFilter = sNum },
                                label = { Text("T$sNum") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VexoraViolet,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = ObsidianSurfaceElevated,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (isChannel) {
                        items(uniqueChannelsForZapping, key = { it.id }) { channel ->
                            val isCurrent = channel.id == currentItemId
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isCurrent) VexoraCyan.copy(alpha = 0.14f) else ObsidianSurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isCurrent) VexoraCyan else DividerSubtle
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectChannel(channel) }
                                    .testTag("zapping_channel_${channel.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    ChannelLogoBadge(
                                        channel = channel,
                                        modifier = Modifier.size(44.dp),
                                        cornerRadius = 11.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = VexoraCyan.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = channel.number,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = VexoraCyan,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = ChannelLogoResolver.cleanDisplayName(channel.name),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Text(
                                            text = channel.currentProgram,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isCurrent) {
                                        LivePulseBadge(label = "VIENDO")
                                    }
                                }
                            }
                        }
                    } else if (seriesForEpisodes != null) {
                        items(uniqueEpisodes, key = { it.id }) { ep ->
                            val isCurrent = ep.id == currentItemId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isCurrent) VexoraCyan.copy(alpha = 0.14f) else ObsidianSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isCurrent) VexoraCyan else DividerSubtle
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectEpisode(ep) }
                                    .testTag("player_episode_${ep.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = if (isCurrent) VexoraCyan else TextSecondary
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "T${ep.season} E${ep.episodeNumber} • ${ep.title}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = ep.durationLabel,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isLandscapeSplit) {
            Row(modifier = Modifier.fillMaxSize()) {
                renderVideoStage(
                    Modifier
                        .weight(if (isFullscreen) 1f else 0.68f)
                        .fillMaxHeight()
                )
                if (!isFullscreen) {
                    renderCompanionPane(
                        Modifier
                            .weight(0.32f)
                            .fillMaxHeight()
                            .statusBarsPadding()
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                renderVideoStage(
                    if (isFullscreen) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .aspectRatio(16f / 9f)
                    }
                )
                if (!isFullscreen) {
                    renderCompanionPane(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        }
    }

    if (showSwitchSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSwitchSheet = false },
            containerColor = ObsidianSurfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (isChannel) "Cambiar canal en vivo" else "Seleccionar episodio",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxHeight(0.55f)
                ) {
                    if (isChannel) {
                        items(channelsForZapping.distinctBy { it.id }, key = { "sheet_ch_${it.id}" }) { channel ->
                            val isCurrent = channel.id == currentItemId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isCurrent) VexoraCyan.copy(alpha = 0.14f) else ObsidianSurface,
                                border = BorderStroke(1.dp, if (isCurrent) VexoraCyan else DividerSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        showSwitchSheet = false
                                        onSelectChannel(channel)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ChannelLogoBadge(
                                        channel = channel,
                                        modifier = Modifier.size(38.dp),
                                        cornerRadius = 10.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${channel.number} • ${channel.name}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isCurrent) VexoraCyan else TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = channel.country,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                    LivePulseBadge(label = if (isCurrent) "VIENDO" else "EN VIVO")
                                }
                            }
                        }
                    } else if (seriesForEpisodes != null) {
                        items(seriesForEpisodes.episodes.distinctBy { it.id }, key = { "sheet_ep_${it.id}" }) { ep ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showSwitchSheet = false
                                        onSelectEpisode(ep)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "T${ep.season} E${ep.episodeNumber} • ${ep.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (ep.id == currentItemId) VexoraCyan else TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = ep.durationLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showVoiceSheet) {
        VoiceLanguageSheet(
            videoTitle = title,
            videoSubtitle = subtitle,
            audioTracks = audioTracks,
            settings = voiceSettings,
            onDismiss = { showVoiceSheet = false },
            onSelectLanguage = onSelectAudioLanguage,
            onSelectVoicePreset = onSelectVoicePreset,
            onSelectTtsVoice = onSelectTtsVoice,
            onSelectAudioTrack = { track ->
                val audioGroup = exoPlayer.currentTracks.groups
                    .filter { it.type == C.TRACK_TYPE_AUDIO }
                    .getOrNull(track.groupIndex)
                if (audioGroup != null) {
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                        .buildUpon()
                        .setOverrideForType(
                            TrackSelectionOverride(audioGroup.mediaTrackGroup, track.trackIndex)
                        )
                        .build()
                }
            },
            onResetAll = onResetVoiceSettings
        )
    }

    if (showSignalProSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSignalProSheet = false },
            containerColor = ObsidianSurfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("signal_pro_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Control de Señal PRO y Calidad",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                if (isChannel) {
                    Button(
                        onClick = {
                            sameCandidateRetries = 0
                            forceHlsMime = true
                            userPaused = false
                            errorMessage = null
                            isRecoveringSignal = true
                            recoveryHint = "Reconectando señal Turbo en vivo…"
                            runCatching { exoPlayer.seekToDefaultPosition() }
                            reloadNonce++
                            showSignalProSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VexoraCyan,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .tvFocusHighlight(shape = RoundedCornerShape(12.dp))
                            .testTag("player_turbo_reconnect_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Reconectar señal Turbo (LIVE)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxHeight(0.68f)
                ) {
                    item(key = "ultra_pro_telemetry_panel") {
                        SignalTelemetryPanel(
                            telemetry = telemetrySnapshot,
                            isChannel = isChannel,
                            stabilityMode = stabilityMode
                        )
                    }
                    item(key = "ultra_pro_stability_modes") {
                        StabilityModeSelectorRow(
                            selectedMode = stabilityMode,
                            onSelectMode = { chosen ->
                                if (chosen != stabilityMode) {
                                    if (!isChannel) {
                                        val livePos = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(0L)
                                        pendingSeekPositionMs = maxOf(pendingSeekPositionMs, livePos)
                                    }
                                    SignalStabilityMode.saveToPrefs(signalProPrefs, chosen)
                                    stabilityMode = chosen
                                    isRecoveringSignal = true
                                    recoveryHint = "Aplicando modo ${chosen.shortLabelEs}…"
                                    reloadNonce++
                                }
                            }
                        )
                    }
                    if (isChannel && signalCandidates.size > 1) {
                        item(key = "ultra_pro_cdn_probe_action") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        if (!isProbingMirrors) {
                                            isProbingMirrors = true
                                            probeStatusMessage = "Analizando ${minOf(signalCandidates.size, 6)} servidores CDN en paralelo…"
                                            coroutineScope.launch {
                                                val results = ParallelMirrorProber.probeCandidates(signalCandidates)
                                                probeResultsByIndex = results.associateBy { it.candidateIndex }
                                                val fastestIdx = ParallelMirrorProber.pickFastestReachableIndex(results)
                                                val reachableCount = results.count { it.reachable }
                                                if (fastestIdx != null) {
                                                    val fastest = results.first { it.candidateIndex == fastestIdx }
                                                    val currentRes = probeResultsByIndex[candidateIndex]
                                                    val shouldSwitch = fastestIdx != candidateIndex && (
                                                        currentRes == null ||
                                                            !currentRes.reachable ||
                                                            fastest.latencyMs + 120L < currentRes.latencyMs
                                                        )
                                                    if (shouldSwitch) {
                                                        candidateIndex = fastestIdx
                                                        sameCandidateRetries = 0
                                                        forceHlsMime = false
                                                        userPaused = false
                                                        errorMessage = null
                                                        isRecoveringSignal = true
                                                        recoveryHint = "Mejor CDN • ${fastest.latencyMs} ms"
                                                        reloadNonce++
                                                        probeStatusMessage = "Cambiado a espejo #${fastestIdx + 1} (${fastest.latencyMs} ms • $reachableCount/${results.size} activos)"
                                                    } else {
                                                        probeStatusMessage = "Señal actual óptima (${fastest.latencyMs} ms • $reachableCount/${results.size} activos)"
                                                    }
                                                } else {
                                                    probeStatusMessage = "Ningún espejo respondió al test. Reintenta en unos segundos."
                                                }
                                                isProbingMirrors = false
                                            }
                                        }
                                    },
                                    enabled = !isProbingMirrors,
                                    border = BorderStroke(1.dp, StudioSignalGreen.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("player_probe_signals_button")
                                ) {
                                    if (isProbingMirrors) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = StudioSignalGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Bolt,
                                            contentDescription = null,
                                            tint = StudioSignalGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isProbingMirrors) "Probando servidores CDN…" else "Optimizar mejor señal (Test CDN)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StudioSignalGreen
                                    )
                                }
                                probeStatusMessage?.let { status ->
                                    Text(
                                        text = status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                    item(key = "adaptive_quality_header") {
                        Text(
                            text = "Calidad de video adaptativa",
                            style = MaterialTheme.typography.titleSmall,
                            color = VexoraCyan,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    items(StreamQualityPreset.entries, key = { "q_${it.name}" }) { preset ->
                        val active = selectedQuality == preset
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) VexoraCyan.copy(alpha = 0.16f) else ObsidianSurface,
                            border = BorderStroke(1.dp, if (active) VexoraCyan else DividerSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedQuality = preset
                                    showSignalProSheet = false
                                }
                                .testTag("quality_preset_${preset.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = preset.labelEs,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) VexoraCyan else TextPrimary
                                    )
                                    Text(
                                        text = preset.descEs,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                if (active) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Calidad seleccionada",
                                        tint = VexoraCyan
                                    )
                                }
                            }
                        }
                    }

                    item(key = "brightness_volume_controls") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianSurface,
                            border = BorderStroke(1.dp, DividerSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val brightPct = (brightnessFraction * 100f).toInt().coerceIn(5, 100)
                                val volPct = kotlin.math.round(volumeLevel * 100f).toInt().coerceIn(0, 200)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Filled.Brightness6, contentDescription = null, tint = VexoraAmber, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = if (customBrightnessOverride) "Brillo ($brightPct%)" else "Brillo (Sistema)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextPrimary
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = !customBrightnessOverride,
                                            onClick = { resetSystemBrightness() },
                                            label = { Text("Sistema") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = VexoraCyan,
                                                selectedLabelColor = ObsidianBg,
                                                containerColor = ObsidianSurfaceElevated,
                                                labelColor = TextSecondary
                                            ),
                                            modifier = Modifier.testTag("player_brightness_system_chip")
                                        )
                                        listOf(0.5f to "50%", 1.0f to "100%").forEach { (preset, label) ->
                                            val active = customBrightnessOverride && kotlin.math.abs(brightnessFraction - preset) < 0.04f
                                            FilterChip(
                                                selected = active,
                                                onClick = { applyBrightness(preset) },
                                                label = { Text(label) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = VexoraAmber,
                                                    selectedLabelColor = ObsidianBg,
                                                    containerColor = ObsidianSurfaceElevated,
                                                    labelColor = TextSecondary
                                                )
                                            )
                                        }
                                    }
                                }
                                Slider(
                                    value = brightnessFraction,
                                    onValueChange = { applyBrightness(it) },
                                    valueRange = 0.05f..1f,
                                    colors = SliderDefaults.colors(thumbColor = VexoraAmber, activeTrackColor = VexoraAmber),
                                    modifier = Modifier.testTag("player_brightness_slider")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = null,
                                            tint = if (volPct > 100) VexoraViolet else VexoraCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (volPct > 100) "Volumen ($volPct% BOOST)" else "Volumen ($volPct%)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (volPct > 100) VexoraCyan else TextPrimary
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(1.0f to "100%", 1.5f to "150%", 2.0f to "200%").forEach { (preset, label) ->
                                            val active = kotlin.math.abs(volumeLevel - preset) < 0.05f
                                            FilterChip(
                                                selected = active,
                                                onClick = { applyVolume(preset) },
                                                label = { Text(label) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = if (preset > 1f) VexoraViolet else VexoraCyan,
                                                    selectedLabelColor = Color.White,
                                                    containerColor = ObsidianSurfaceElevated,
                                                    labelColor = TextSecondary
                                                )
                                            )
                                        }
                                    }
                                }
                                Slider(
                                    value = volumeLevel,
                                    onValueChange = { applyVolume(it) },
                                    valueRange = 0f..2f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = if (volPct > 100) VexoraViolet else VexoraCyan,
                                        activeTrackColor = if (volPct > 100) VexoraViolet else VexoraCyan
                                    ),
                                    modifier = Modifier.testTag("player_volume_slider")
                                )
                            }
                        }
                    }

                    item(key = "subtitles_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Subtítulos (${if (subtitlesEnabled) "Activos" else "Desactivados"})",
                                style = MaterialTheme.typography.titleSmall,
                                color = VexoraViolet
                            )
                            TextButton(
                                onClick = { subtitlesEnabled = !subtitlesEnabled },
                                modifier = Modifier.testTag("sheet_subtitles_toggle")
                            ) {
                                Text(if (subtitlesEnabled) "Desactivar" else "Activar", color = VexoraCyan)
                            }
                        }
                    }

                    if (subtitleTracks.isEmpty()) {
                        item(key = "subtitles_empty") {
                            Text(
                                text = "Este stream usa subtítulos automáticos cuando están incrustados en la señal.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        items(subtitleTracks, key = { "sub_${it.groupIndex}_${it.trackIndex}" }) { sub ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (sub.isSelected && subtitlesEnabled) VexoraViolet.copy(alpha = 0.22f) else ObsidianSurface,
                                border = BorderStroke(1.dp, if (sub.isSelected && subtitlesEnabled) VexoraViolet else DividerSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        subtitlesEnabled = true
                                        val textGroup = exoPlayer.currentTracks.groups
                                            .filter { it.type == C.TRACK_TYPE_TEXT }
                                            .getOrNull(sub.groupIndex)
                                        if (textGroup != null) {
                                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                                .buildUpon()
                                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                                .setOverrideForType(
                                                    TrackSelectionOverride(textGroup.mediaTrackGroup, sub.trackIndex)
                                                )
                                                .build()
                                        }
                                        showSignalProSheet = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(sub.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    if (sub.isSelected && subtitlesEnabled) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = VexoraCyan)
                                    }
                                }
                            }
                        }
                    }

                    if (isChannel && signalCandidates.isNotEmpty()) {
                        item(key = "mirrors_header") {
                            Text(
                                text = "Fuentes y espejos disponibles (${signalCandidates.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = VexoraAmber,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(
                            signalCandidates.mapIndexed { idx, candidate -> idx to candidate },
                            key = { (idx, _) -> "cand_$idx" }
                        ) { (idx, candidate) ->
                            val isCurrentCandidate = idx == candidateIndex
                            val isHttps = candidate.url.startsWith("https://", ignoreCase = true)
                            val hasCustomHeaders = candidate.headers?.isEmpty() == false
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCurrentCandidate) VexoraCyan.copy(alpha = 0.14f) else ObsidianSurface,
                                border = BorderStroke(1.dp, if (isCurrentCandidate) VexoraCyan else DividerSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        candidateIndex = idx
                                        sameCandidateRetries = 0
                                        forceHlsMime = false
                                        userPaused = false
                                        errorMessage = null
                                        isRecoveringSignal = true
                                        recoveryHint = "Conectando • ${candidate.label}"
                                        reloadNonce++
                                        showSignalProSheet = false
                                    }
                                    .testTag("signal_candidate_row_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SignalCellularAlt,
                                        contentDescription = null,
                                        tint = if (isCurrentCandidate) VexoraCyan else VexoraAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${idx + 1}. ${candidate.label}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isCurrentCandidate) VexoraCyan else TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val flags = buildList {
                                            add(candidate.tier.labelEs)
                                            add(if (isHttps) "HTTPS" else "HTTP")
                                            if (hasCustomHeaders) add("Headers PRO")
                                        }.joinToString(" • ")
                                        Text(
                                            text = flags,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val probeResult = probeResultsByIndex[idx]
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (probeResult != null) {
                                            val badgeColor = if (probeResult.reachable) StudioSignalGreen else VexoraLiveRed
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = badgeColor.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f))
                                            ) {
                                                Text(
                                                    text = if (probeResult.reachable) "${probeResult.latencyMs} ms • OK" else "Sin resp.",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = badgeColor,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        if (isCurrentCandidate) {
                                            LivePulseBadge(label = "ACTIVA")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun extractAudioTracks(tracks: Tracks): List<AudioTrackOption> {
    val audioGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
    val options = mutableListOf<AudioTrackOption>()
    audioGroups.forEachIndexed { groupIdx, group ->
        for (trackIdx in 0 until group.length) {
            val format = group.getTrackFormat(trackIdx)
            val langCode = format.language?.takeIf { it.isNotBlank() && it != "und" }
            val langLabel = when (langCode?.lowercase()?.take(2)) {
                "es" -> "Español"
                "en" -> "Inglés"
                "pt" -> "Portugués"
                "fr" -> "Francés"
                "it" -> "Italiano"
                "de" -> "Alemán"
                null -> "Audio Original"
                else -> langCode.uppercase()
            }
            val channelsInfo = if (format.channelCount > 0) " • ${format.channelCount}ch" else ""
            val customLabel = format.label?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
            options.add(
                AudioTrackOption(
                    groupIndex = groupIdx,
                    trackIndex = trackIdx,
                    label = "$langLabel$customLabel$channelsInfo",
                    languageCode = langCode,
                    isSelected = group.isTrackSelected(trackIdx)
                )
            )
        }
    }
    return options
}

private fun extractSubtitleTracks(tracks: Tracks): List<SubtitleTrackOption> {
    val textGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
    val options = mutableListOf<SubtitleTrackOption>()
    textGroups.forEachIndexed { groupIdx, group ->
        for (trackIdx in 0 until group.length) {
            val format = group.getTrackFormat(trackIdx)
            val langCode = format.language?.takeIf { it.isNotBlank() && it != "und" }
            val langLabel = when (langCode?.lowercase()?.take(2)) {
                "es" -> "Español"
                "en" -> "Inglés"
                "pt" -> "Portugués"
                "fr" -> "Francés"
                null -> "Subtítulo"
                else -> langCode.uppercase()
            }
            val customLabel = format.label?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
            options.add(
                SubtitleTrackOption(
                    groupIndex = groupIdx,
                    trackIndex = trackIdx,
                    label = "$langLabel$customLabel",
                    languageCode = langCode,
                    isSelected = group.isTrackSelected(trackIdx)
                )
            )
        }
    }
    return options
}

private fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSec = ms / 1000L
    val hours = totalSec / 3600L
    val minutes = (totalSec % 3600L) / 60L
    val seconds = totalSec % 60L
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
