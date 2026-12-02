package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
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
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.TextButton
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.model.AudioLanguageOption
import com.example.model.AudioTrackOption
import com.example.model.Episode
import com.example.model.TvChannel
import com.example.model.TvSeries
import com.example.model.VoiceLanguageSettings
import com.example.model.VoicePreset
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.VoiceLanguageSheet
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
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

    var activeUrl by remember(streamUrl) { mutableStateOf(streamUrl) }
    var usingFallback by remember(streamUrl) { mutableStateOf(false) }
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

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    val exoPlayer = remember {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
            .setUserAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36")

        val dataSourceFactory = DefaultDataSource.Factory(context, httpDataSourceFactory)

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .apply {
                playWhenReady = true
            }
    }

    // Load media when activeUrl changes
    LaunchedEffect(activeUrl) {
        errorMessage = null
        isBuffering = true
        exoPlayer.setMediaItem(MediaItem.fromUri(activeUrl))
        if (!isChannel && initialPositionMs > 3_000L && !usingFallback) {
            exoPlayer.seekTo(initialPositionMs)
        }
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Apply playback speed & per-language voice pitch in real time
    val activeVoicePreset = voiceSettings.activeVoicePreset()
    val currentPitch by rememberUpdatedState(activeVoicePreset.pitch)
    val currentSpeedValue by rememberUpdatedState(if (isChannel) 1.0f else playbackSpeed)
    val currentTargetLanguage by rememberUpdatedState(voiceSettings.selectedLanguage.code)

    LaunchedEffect(playbackSpeed, isChannel, activeVoicePreset, activeUrl) {
        val speed = if (isChannel) 1.0f else playbackSpeed
        exoPlayer.playbackParameters = PlaybackParameters(speed, activeVoicePreset.pitch)
    }

    // Apply preferred audio & subtitle language across multi-audio / captioned streams
    LaunchedEffect(voiceSettings.selectedLanguage, activeUrl) {
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .setPreferredAudioLanguage(voiceSettings.selectedLanguage.code)
            .setPreferredTextLanguage(voiceSettings.selectedLanguage.code)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            .build()
    }

    // Keep screen active during video playback
    DisposableEffect(hostView, keepScreenOnEnabled, isPlaying, isBuffering) {
        val previous = hostView.keepScreenOn
        hostView.keepScreenOn = keepScreenOnEnabled || isPlaying || isBuffering
        onDispose {
            hostView.keepScreenOn = previous
        }
    }

    // Listen to Player events
    DisposableEffect(exoPlayer, fallbackStreamUrl) {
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
                    exoPlayer.playbackParameters = PlaybackParameters(currentSpeedValue, currentPitch)
                } else if (playbackState == Player.STATE_ENDED) {
                    val next = currentNextEpisode
                    if (!isChannel && currentAutoPlayNext && next != null) {
                        currentOnSelectEpisode(next)
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                if (!usingFallback && !fallbackStreamUrl.isNullOrBlank() && fallbackStreamUrl != activeUrl) {
                    usingFallback = true
                    activeUrl = fallbackStreamUrl
                    isBuffering = true
                    errorMessage = null
                } else {
                    isBuffering = false
                    errorMessage = "No se pudo conectar con la señal (${error.errorCodeName})."
                }
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            onSaveProgress(exoPlayer.currentPosition, exoPlayer.duration.coerceAtLeast(0L))
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Poll position while playing & periodically persist VOD progress
    LaunchedEffect(exoPlayer, currentItemId) {
        var tick = 0
        while (true) {
            currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration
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
        onDispose {
            if (activity != null && activity.window != null) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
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

            // Buffering Spinner
            if (isBuffering && errorMessage == null) {
                CircularProgressIndicator(
                    color = VexoraCyan,
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.Center)
                        .testTag("player_buffering")
                )
            }

            // Error Recovery Overlay
            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurfaceElevated.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                        .fillMaxWidth(0.9f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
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
                                    errorMessage = null
                                    isBuffering = true
                                    exoPlayer.setMediaItem(MediaItem.fromUri(activeUrl))
                                    exoPlayer.prepare()
                                    exoPlayer.playWhenReady = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VexoraCyan),
                                modifier = Modifier.testTag("player_retry_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = ObsidianBg)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reintentar", color = ObsidianBg)
                            }
                            if (!fallbackStreamUrl.isNullOrBlank() && !usingFallback) {
                                OutlinedButton(
                                    onClick = {
                                        usingFallback = true
                                        activeUrl = fallbackStreamUrl
                                    },
                                    border = BorderStroke(1.dp, VexoraViolet),
                                    modifier = Modifier.testTag("player_fallback_button")
                                ) {
                                    Text("Señal alternativa", color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            // Custom Vexora TV Overlay HUD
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
                                    Color.Black.copy(alpha = 0.72f),
                                    Color.Black.copy(alpha = 0.18f),
                                    Color.Black.copy(alpha = 0.82f)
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
                            color = VexoraCyan.copy(alpha = 0.92f),
                            modifier = Modifier.size(58.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (exoPlayer.isPlaying) {
                                        exoPlayer.pause()
                                    } else {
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

                    // Bottom Scrubber / Live Indicator + Fullscreen Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isChannel) {
                            LivePulseBadge()
                            Text(
                                text = if (usingFallback) "Señal de respaldo" else "Señal en directo",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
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
                        .padding(horizontal = 16.dp, vertical = 14.dp),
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
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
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
                    text = if (isChannel) "Zapping rápido • Canales en vivo" else "Episodios de la serie",
                    style = MaterialTheme.typography.titleSmall,
                    color = VexoraCyan,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (isChannel) {
                        items(channelsForZapping, key = { it.id }) { channel ->
                            val isCurrent = channel.id == currentItemId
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
                                    .clickable { onSelectChannel(channel) }
                                    .testTag("zapping_channel_${channel.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = channel.number,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VexoraCyan
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = channel.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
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
                        items(seriesForEpisodes.episodes, key = { it.id }) { ep ->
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
                        items(channelsForZapping, key = { it.id }) { channel ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showSwitchSheet = false
                                        onSelectChannel(channel)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${channel.number} • ${channel.name}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (channel.id == currentItemId) VexoraCyan else TextPrimary
                                    )
                                    LivePulseBadge()
                                }
                            }
                        }
                    } else if (seriesForEpisodes != null) {
                        items(seriesForEpisodes.episodes, key = { it.id }) { ep ->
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
