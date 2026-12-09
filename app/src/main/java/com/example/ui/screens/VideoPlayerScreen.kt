package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.data.SignalCandidate
import com.example.data.SignalTier
import com.example.data.StreamResilienceEngine
import com.example.model.AudioLanguageOption
import com.example.model.AudioTrackOption
import com.example.model.Episode
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.VoiceLanguageSettings
import com.example.model.VoicePreset
import com.example.ui.components.ChannelLogoBadge
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.VoiceLanguageSheet
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet
import kotlinx.coroutines.delay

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
    val activity = remember(context) { context.findActivity() }

    val signalCandidates = remember(streamUrl, fallbackStreamUrl, channelsForZapping, currentItemId, isChannel) {
        StreamResilienceEngine.buildCandidateSignalList(
            primaryStreamUrl = streamUrl,
            fallbackStreamUrl = fallbackStreamUrl,
            allChannels = channelsForZapping,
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

    val activeCandidate = signalCandidates.getOrNull(candidateIndex)
        ?: SignalCandidate(streamUrl, SignalTier.PRIMARY, "Señal principal")
    val activeUrl = activeCandidate.url
    val usingFallback = candidateIndex > 0

    var isFullscreen by remember { mutableStateOf(false) }
    var zoomToFill by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var showSwitchSheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var audioTracks by remember { mutableStateOf<List<AudioTrackOption>>(emptyList()) }
    var autoPlayNext by remember { mutableStateOf(true) }
    val speedOptions = remember { listOf(0.75f, 1.0f, 1.25f, 1.5f) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }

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

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var playerReleased by remember { mutableStateOf(false) }

    val exoPlayer = remember {
        val httpDataSourceFactory = StreamResilienceEngine.createResilientHttpDataSourceFactory()
        val dataSourceFactory = DefaultDataSource.Factory(context, httpDataSourceFactory)
        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            .setLoadErrorHandlingPolicy(StreamResilienceEngine.createLoadErrorHandlingPolicy())

        val trackSelector = DefaultTrackSelector(context).apply {
            parameters = buildUponParameters()
                .setAllowVideoMixedMimeTypeAdaptiveness(true)
                .setAllowAudioMixedMimeTypeAdaptiveness(true)
                .setAllowVideoNonSeamlessAdaptiveness(true)
                .setExceedRendererCapabilitiesIfNecessary(true)
                .build()
        }

        ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector)
            .setLoadControl(StreamResilienceEngine.createLiveTvLoadControl(isChannel))
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(StreamResilienceEngine.createPlayerAudioAttributes(), true)
            .build()
            .apply {
                playWhenReady = true
            }
    }

    fun switchToNextCandidateOrReload() {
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

    // Load media when activeUrl, reloadNonce, or HLS mime-type override changes
    LaunchedEffect(activeUrl, reloadNonce, forceHlsMime) {
        if (playerReleased) return@LaunchedEffect
        if (activeUrl.isBlank()) {
            isBuffering = false
            errorMessage = "La señal seleccionada no tiene una URL válida."
            return@LaunchedEffect
        }
        errorMessage = null
        isBuffering = true
        userPaused = false
        runCatching {
            exoPlayer.setMediaItem(
                StreamResilienceEngine.buildResilientMediaItem(
                    url = activeUrl,
                    isChannel = isChannel,
                    forceHlsMime = forceHlsMime
                )
            )
            if (!isChannel && initialPositionMs > 3_000L && !usingFallback) {
                exoPlayer.seekTo(initialPositionMs)
            }
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }.onFailure {
            switchToNextCandidateOrReload()
        }
    }

    // Apply playback speed & per-language voice pitch in real time
    val activeVoicePreset = voiceSettings.activeVoicePreset()
    val safePitch = activeVoicePreset.pitch.coerceIn(0.5f, 2.0f)
    val currentPitch by rememberUpdatedState(safePitch)
    val currentSpeedValue by rememberUpdatedState(if (isChannel) 1.0f else playbackSpeed.coerceIn(0.5f, 2.0f))
    val currentTargetLanguage by rememberUpdatedState(voiceSettings.selectedLanguage.code)

    LaunchedEffect(playbackSpeed, isChannel, safePitch, activeUrl, reloadNonce) {
        if (playerReleased) return@LaunchedEffect
        val speed = if (isChannel) 1.0f else playbackSpeed.coerceIn(0.5f, 2.0f)
        runCatching {
            exoPlayer.playbackParameters = PlaybackParameters(speed, safePitch)
        }
    }

    // Apply preferred audio & subtitle language across multi-audio / captioned streams
    LaunchedEffect(voiceSettings.selectedLanguage, activeUrl) {
        if (playerReleased) return@LaunchedEffect
        runCatching {
            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                .buildUpon()
                .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                .setPreferredAudioLanguage(voiceSettings.selectedLanguage.code)
                .setPreferredTextLanguage(voiceSettings.selectedLanguage.code)
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .build()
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

    // Listen to Player events with multi-tier silent self-healing
    DisposableEffect(exoPlayer, streamUrl, currentItemId) {
        val listener = object : Player.Listener {
            override fun onTracksChanged(tracks: Tracks) {
                val parsed = extractAudioTracks(tracks)
                audioTracks = parsed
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

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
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
                        val next = currentNextEpisode
                        if (currentAutoPlayNext && next != null) {
                            currentOnSelectEpisode(next)
                        }
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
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
                    errorMessage = "No se pudo estabilizar la señal en este momento (${error.errorCodeName})."
                }
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            playerReleased = true
            runCatching {
                onSaveProgress(exoPlayer.currentPosition, exoPlayer.duration.coerceAtLeast(0L))
            }
            runCatching { exoPlayer.removeListener(listener) }
            runCatching { exoPlayer.release() }
        }
    }

    // 9-second Live Frame & Buffering Freeze Watchdog: detects silent freezes even without STATE_BUFFERING
    LaunchedEffect(activeUrl, reloadNonce, isChannel, currentItemId) {
        var lastObservedPosMs = -1L
        var stalledSeconds = 0
        while (true) {
            delay(1_000L)
            val posMs = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(0L)
            val playerPlaying = runCatching { exoPlayer.isPlaying }.getOrDefault(false)
            if (isChannel && !userPaused && errorMessage == null) {
                val frameFrozen = isBuffering || !playerPlaying || (lastObservedPosMs >= 0L && posMs == lastObservedPosMs)
                if (frameFrozen) {
                    stalledSeconds++
                    if (stalledSeconds >= 9 && StreamResilienceEngine.hasNetworkConnection(context)) {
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
                    stalledSeconds = 0
                }
            } else {
                stalledSeconds = 0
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
                    hostView.post {
                        if (disposed || !hostView.isAttachedToWindow) return@post
                        val idle = runCatching { exoPlayer.playbackState == Player.STATE_IDLE }.getOrDefault(false)
                        if (errorMessage != null || idle) {
                            errorMessage = null
                            isRecoveringSignal = true
                            recoveryHint = "Red recuperada • Conectando…"
                            reloadNonce += 1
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

    // Poll position while playing & periodically persist VOD progress
    LaunchedEffect(exoPlayer, currentItemId) {
        var tick = 0
        while (true) {
            currentPositionMs = runCatching { exoPlayer.currentPosition.coerceAtLeast(0L) }.getOrDefault(currentPositionMs)
            val dur = runCatching { exoPlayer.duration }.getOrDefault(-1L)
            if (dur > 0L) durationMs = dur
            tick++
            if (tick % 5 == 0 && !isChannel && currentPositionMs > 0L) {
                onSaveProgress(currentPositionMs, durationMs)
            }
            delay(1000L)
        }
    }

    // Auto-hide overlay controls
    LaunchedEffect(controlsVisible, isPlaying, errorMessage) {
        if (controlsVisible && isPlaying && errorMessage == null) {
            delay(4000L)
            controlsVisible = false
        }
    }

    // Handle fullscreen orientation & system bars
    DisposableEffect(isFullscreen) {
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
                    activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    controller.show(WindowInsetsCompat.Type.systemBars())
                }
            }
        }
        onDispose {
            if (activity != null && activity.window != null) {
                runCatching {
                    activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                        .show(WindowInsetsCompat.Type.systemBars())
                }
            }
        }
    }

    val signalBadgeText = when {
        isRecoveringSignal -> recoveryHint ?: "Estabilizando señal…"
        activeCandidate.tier == SignalTier.PRIMARY -> "SEÑAL PRO ESTABLE"
        activeCandidate.tier == SignalTier.PROTOCOL_ALT -> "SEÑAL ALTERNA ESTABLE"
        activeCandidate.tier == SignalTier.MIRROR -> "ESPEJO CDN ACTIVO"
        else -> "RESPALDO CONTINUO"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("video_player_screen")
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (isFullscreen) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .aspectRatio(16f / 9f)
                    }
                )
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { controlsVisible = !controlsVisible }
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        keepScreenOn = true
                        subtitleView?.visibility = android.view.View.VISIBLE
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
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

            // Custom Vexora TV Pro Ultra Overlay HUD
            androidx.compose.animation.AnimatedVisibility(
                visible = controlsVisible && errorMessage == null,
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
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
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

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isChannel && signalCandidates.size > 1) {
                                IconButton(
                                    onClick = { switchToNextCandidateOrReload() },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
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
                                onClick = { showVoiceSheet = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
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
                                    .testTag("player_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorito",
                                    tint = if (isFavorite) VexoraLiveRed else Color.White
                                )
                            }
                        }
                    }

                    // Center Transport Row
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isChannel) {
                            IconButton(
                                onClick = {
                                    exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("player_rewind_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Replay10,
                                    contentDescription = "Retroceder 10 segundos",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = VexoraCyan.copy(alpha = 0.94f),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.45f)),
                            modifier = Modifier.size(58.dp)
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
                                    val target = exoPlayer.currentPosition + 10_000L
                                    exoPlayer.seekTo(
                                        if (durationMs > 0L) target.coerceAtMost(durationMs) else target
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("player_forward_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Forward10,
                                    contentDescription = "Adelantar 10 segundos",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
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
                                modifier = Modifier.weight(1f, fill = false)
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
                                        text = "$signalBadgeText (${candidateIndex + 1}/${signalCandidates.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            Text(
                                text = formatDuration(currentPositionMs),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                            Slider(
                                value = if (durationMs > 0L) {
                                    (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    0f
                                },
                                onValueChange = { fraction ->
                                    if (durationMs > 0L) {
                                        val newPos = (fraction * durationMs).toLong()
                                        currentPositionMs = newPos
                                        exoPlayer.seekTo(newPos)
                                    }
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

        // Below-player Companion Zapping / Episode List when in portrait mode
        if (!isFullscreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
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
                                        text = "Señal ${candidateIndex + 1}",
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

                Text(
                    text = if (isChannel) {
                        "Zapping PRO ULTRA • Canales con señal continua"
                    } else {
                        "Episodios de la serie"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = VexoraCyan,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                val uniqueChannelsForZapping = remember(channelsForZapping) {
                    channelsForZapping.distinctBy { it.id }
                }
                val uniqueEpisodes = remember(seriesForEpisodes) {
                    seriesForEpisodes?.episodes.orEmpty().distinctBy { it.id }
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
                                                text = channel.name,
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
