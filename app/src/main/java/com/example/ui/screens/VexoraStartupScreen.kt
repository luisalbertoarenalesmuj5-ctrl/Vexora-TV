package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R
import com.example.ui.startup.VexoraStartupCoordinator
import com.example.ui.startup.VexoraStartupUiState
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraLiveRed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val DeepStageBlue = Color(0xFF020A1C)
private val ElectricBlueCore = Color(0xFF00D4FF)
private val ElectricCobalt = Color(0xFF0B6BFF)
private val ElectricAquaGlow = Color(0xFF8FF7FF)

@Composable
fun VexoraStartupScreen(
    onStartupComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var uiState by remember { mutableStateOf(VexoraStartupUiState()) }
    var retryNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(retryNonce) {
        VexoraStartupCoordinator.runStartupSequence(
            context = context,
            onStateUpdate = { updated -> uiState = updated },
            onReady = onStartupComplete
        )
    }

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "startup_progress_anim"
    )
    val displayedPercent = (animatedProgress * 100f).toInt().coerceIn(0, 100)

    val infiniteTransition = rememberInfiniteTransition(label = "vexora_blue_energy")
    val energyPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "energy_pulse"
    )
    val energyOrbit by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "energy_orbit"
    )
    val streakPhase by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "streak_phase"
    )
    val heroBreathScale = 1.0f + (energyPulse * 0.018f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(DeepStageBlue)
            .testTag("startup_loading_screen")
    ) {
        val isLandscape = maxWidth > maxHeight
        val isCompactHeight = maxHeight < 500.dp
        val heroDrawableId = if (isLandscape) {
            R.drawable.img_vexora_startup_landscape
        } else {
            R.drawable.bg_vexora_startup_hero
        }

        // 1. 3D VEXORA TV Hero Stage Background (full-bleed horizontal 16:9 in landscape, 9:16 in portrait)
        val heroRequest = remember(context, heroDrawableId) {
            ImageRequest.Builder(context)
                .data(heroDrawableId)
                .precision(Precision.INEXACT)
                .bitmapConfig(Bitmap.Config.RGB_565)
                .build()
        }
        AsyncImage(
            model = heroRequest,
            contentDescription = "VEXORA TV",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = heroBreathScale
                    scaleY = heroBreathScale
                }
        )

        // Fallback synchronous painter beneath AsyncImage for instant Frame-0 render
        Image(
            painter = painterResource(id = heroDrawableId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 0.25f
                    scaleX = heroBreathScale
                    scaleY = heroBreathScale
                }
        )

        // 2. Live Animated Blue Energy Aura, Logo Reactor Pulse, Orbiting Arcs & Sparks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val landscapeCanvas = w > h

            // Logo central 'O' play button & crown electric-blue pulse
            val logoCenter = if (landscapeCanvas) {
                Offset(w * 0.50f, h * 0.19f)
            } else {
                Offset(w * 0.56f, h * 0.145f)
            }
            val logoGlowRadius = if (landscapeCanvas) {
                h * (0.28f + energyPulse * 0.08f)
            } else {
                w * (0.28f + energyPulse * 0.08f)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricAquaGlow.copy(alpha = 0.28f + energyPulse * 0.18f),
                        ElectricBlueCore.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = logoCenter,
                    radius = logoGlowRadius
                ),
                center = logoCenter,
                radius = logoGlowRadius
            )

            // Sweeping blue electric-arc bands around the VEXORA TV emblem
            val logoArcRectTopLeft = if (landscapeCanvas) {
                Offset(w * 0.30f, h * 0.045f)
            } else {
                Offset(w * 0.12f, h * 0.055f)
            }
            val logoArcSize = if (landscapeCanvas) {
                Size(w * 0.40f, h * 0.28f)
            } else {
                Size(w * 0.76f, h * 0.20f)
            }
            val arcCenter = if (landscapeCanvas) {
                Offset(w * 0.50f, h * 0.185f)
            } else {
                Offset(w * 0.50f, h * 0.155f)
            }
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        ElectricBlueCore.copy(alpha = 0.65f),
                        ElectricAquaGlow.copy(alpha = 0.85f),
                        Color.Transparent
                    ),
                    center = arcCenter
                ),
                startAngle = energyOrbit,
                sweepAngle = 82f,
                useCenter = false,
                topLeft = logoArcRectTopLeft,
                size = logoArcSize,
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        ElectricCobalt.copy(alpha = 0.55f),
                        ElectricBlueCore.copy(alpha = 0.75f),
                        Color.Transparent
                    ),
                    center = arcCenter
                ),
                startAngle = energyOrbit + 180f,
                sweepAngle = 72f,
                useCenter = false,
                topLeft = logoArcRectTopLeft,
                size = logoArcSize,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Central TV glowing blue core & ripple wave
            val tvCenter = if (landscapeCanvas) {
                Offset(w * 0.50f, h * 0.54f)
            } else {
                Offset(w * 0.50f, h * 0.525f)
            }
            val tvGlowR = minOf(w, h) * (0.34f + energyPulse * 0.07f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricAquaGlow.copy(alpha = 0.24f + energyPulse * 0.15f),
                        ElectricBlueCore.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = tvCenter,
                    radius = tvGlowR
                ),
                center = tvCenter,
                radius = tvGlowR
            )

            // Rotating holographic ring around center TV screen
            val ringRadius = minOf(w, h) * (if (landscapeCanvas) 0.28f else 0.25f)
            drawCircle(
                color = ElectricBlueCore.copy(alpha = 0.16f + energyPulse * 0.14f),
                radius = ringRadius * (0.94f + energyPulse * 0.06f),
                center = tvCenter,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawArc(
                color = ElectricAquaGlow.copy(alpha = 0.70f),
                startAngle = -energyOrbit * 1.4f,
                sweepAngle = 54f,
                useCenter = false,
                topLeft = Offset(tvCenter.x - ringRadius, tvCenter.y - ringRadius * 0.68f),
                size = Size(ringRadius * 2f, ringRadius * 1.36f),
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
            )

            // Floating rising electric-blue sparks across full widescreen canvas
            val orbitRad = (energyOrbit / 360f) * (2f * PI.toFloat())
            for (i in 0 until 18) {
                val seed = i / 18f
                val progressY = ((seed + (energyOrbit / 360f)) % 1f)
                val y = h * (0.86f - progressY * 0.78f)
                val baseX = w * (0.05f + ((i * 37) % 90) / 100f)
                val x = baseX + sin(orbitRad + i * 1.1f) * w * 0.022f
                val fade = (1f - kotlin.math.abs(progressY - 0.5f) * 2f).coerceIn(0.15f, 1f)
                val radius = (1.6f + (i % 3) * 1.1f).dp.toPx()
                drawCircle(
                    color = ElectricAquaGlow.copy(alpha = 0.55f * fade),
                    radius = radius,
                    center = Offset(x, y)
                )
            }
        }

        // 3. Top status-bar readability & bottom futuristic obsidian stage gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(if (isCompactHeight) 0.34f else 0.28f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.32f to DeepStageBlue.copy(alpha = 0.72f),
                            0.70f to DeepStageBlue.copy(alpha = 0.94f),
                            1.0f to DeepStageBlue
                        )
                    )
                )
        )

        // Subtle live badge at top right respecting notch / status bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Surface(
                shape = CircleShape,
                color = DeepStageBlue.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, ElectricBlueCore.copy(alpha = 0.55f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                if (uiState.isError) VexoraLiveRed
                                else ElectricAquaGlow.copy(alpha = 0.65f + energyPulse * 0.35f)
                            )
                    )
                    Text(
                        text = if (uiState.isError) "SIN SEÑAL" else "ULTRA PRO HD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = if (uiState.isError) Color(0xFFFF9DB0) else ElectricAquaGlow
                    )
                }
            }
        }

        // 4. Bottom Futuristic Progress & Error/Retry Controls (with NavigationBar safe insets)
        BoxWithConstraints(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = if (isLandscape) 40.dp else 22.dp,
                    vertical = if (isCompactHeight) 10.dp else 18.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = uiState.isError,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "startup_bottom_state"
            ) { hasError ->
                if (hasError) {
                    StartupErrorCard(
                        title = uiState.errorTitle ?: "Error de conexión",
                        message = uiState.errorMessage
                            ?: "No se pudo conectar con los servidores. Revisa tu conexión a Internet e intenta nuevamente.",
                        onRetry = {
                            uiState = VexoraStartupUiState(
                                progress = 0.04f,
                                statusMessage = "Iniciando VEXORA TV...",
                                detailMessage = "Reintentando conexión..."
                            )
                            retryNonce++
                        },
                        modifier = Modifier.widthIn(max = 520.dp)
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 4.dp else 7.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = if (isLandscape) 680.dp else 540.dp)
                    ) {
                        val pctSize = if (isCompactHeight) 28.sp else 40.sp
                        // Bold Italic 3D-style Real Percentage matching reference image
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$displayedPercent%",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = pctSize,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    letterSpacing = 1.sp
                                ),
                                color = ElectricBlueCore.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .graphicsLayer {
                                        translationY = 4f
                                        scaleX = 1.03f
                                        scaleY = 1.03f
                                    }
                            )
                            Text(
                                text = "$displayedPercent%",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = pctSize,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    letterSpacing = 1.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.testTag("startup_percent_text")
                            )
                        }

                        // Futuristic Glowing Neon-Blue Capsule Progress Bar
                        FuturisticBlueProgressBar(
                            progress = animatedProgress,
                            streakPhase = streakPhase,
                            pulse = energyPulse,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isCompactHeight) 20.dp else 24.dp)
                                .testTag("startup_progress_bar")
                        )

                        // Dynamic Real Loading Phase Message
                        Text(
                            text = uiState.statusMessage.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.9.sp
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("startup_status_text")
                        )

                        // Truthful Live Progress Telemetry
                        AnimatedVisibility(visible = uiState.detailMessage.isNotBlank()) {
                            Text(
                                text = uiState.detailMessage,
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricAquaGlow.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FuturisticBlueProgressBar(
    progress: Float,
    streakPhase: Float,
    pulse: Float,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = CircleShape,
                ambientColor = ElectricBlueCore,
                spotColor = ElectricBlueCore
            )
            .clip(CircleShape)
            .background(Color(0xFF04122B))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val h = size.height
            val w = size.width
            val pad = 3.5.dp.toPx()
            val innerW = (w - pad * 2f).coerceAtLeast(0f)
            val innerH = (h - pad * 2f).coerceAtLeast(0f)
            val fillW = (innerW * clamped).coerceAtLeast(if (clamped > 0f) innerH * 0.7f else 0f)

            // Outer glowing capsule border
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(
                        ElectricBlueCore.copy(alpha = 0.85f),
                        ElectricAquaGlow.copy(alpha = 0.95f),
                        ElectricCobalt.copy(alpha = 0.85f)
                    )
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(h / 2f, h / 2f),
                style = Stroke(width = 2.dp.toPx())
            )

            // Inner dark track inset border
            drawRoundRect(
                color = Color(0xFF0A2454).copy(alpha = 0.55f),
                topLeft = Offset(pad, pad),
                size = Size(innerW, innerH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(innerH / 2f, innerH / 2f)
            )

            if (fillW > 0f) {
                val cornerR = innerH / 2f
                // Core electric cyan/cobalt gradient fill
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            ElectricCobalt,
                            Color(0xFF00A8FF),
                            ElectricBlueCore,
                            ElectricAquaGlow
                        ),
                        startX = pad,
                        endX = pad + fillW
                    ),
                    topLeft = Offset(pad, pad),
                    size = Size(fillW, innerH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerR, cornerR)
                )

                // Top specular glass highlight along the progress fill
                val highlightPath = Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            left = pad + 4.dp.toPx(),
                            top = pad + 1.5.dp.toPx(),
                            right = (pad + fillW - 4.dp.toPx()).coerceAtLeast(pad + 6.dp.toPx()),
                            bottom = pad + innerH * 0.42f,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerR, cornerR)
                        )
                    )
                }
                drawPath(
                    path = highlightPath,
                    color = Color.White.copy(alpha = 0.38f + pulse * 0.14f)
                )

                // Animated sliding energy streak inside filled bar
                val streakX = pad + fillW * streakPhase
                val streakWidth = (innerW * 0.22f).coerceAtMost(fillW)
                if (streakWidth > 4f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.55f),
                                Color.Transparent
                            ),
                            startX = streakX - streakWidth / 2f,
                            endX = streakX + streakWidth / 2f
                        ),
                        topLeft = Offset(pad, pad),
                        size = Size(fillW, innerH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerR, cornerR)
                    )
                }

                // Bright energy spark orb at the progress tip
                val tipX = (pad + fillW - innerH * 0.35f).coerceAtLeast(pad + innerH * 0.35f)
                val tipY = h / 2f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            ElectricAquaGlow.copy(alpha = 0.85f),
                            Color.Transparent
                        ),
                        center = Offset(tipX, tipY),
                        radius = innerH * 0.85f
                    ),
                    radius = innerH * 0.85f,
                    center = Offset(tipX, tipY)
                )
            }
        }
    }
}

@Composable
private fun StartupErrorCard(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("startup_error_card"),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF06132B).copy(alpha = 0.94f),
        border = BorderStroke(
            width = 1.4.dp,
            brush = Brush.horizontalGradient(
                listOf(VexoraLiveRed.copy(alpha = 0.85f), ElectricBlueCore.copy(alpha = 0.7f))
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = VexoraLiveRed.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, VexoraLiveRed.copy(alpha = 0.55f)),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.WifiOff,
                        contentDescription = title,
                        tint = Color(0xFFFF8FA3),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VexoraCyan,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("startup_retry_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = ObsidianBg,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Reintentar conexión",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ObsidianBg
                )
            }
        }
    }
}
