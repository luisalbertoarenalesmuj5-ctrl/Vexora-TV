package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraViolet

@Composable
fun VerticalGestureMeterPill(
    isBrightness: Boolean,
    value: Float,
    modifier: Modifier = Modifier
) {
    val maxValue = if (isBrightness) 1f else 2f
    val normalizedFill = (value / maxValue).coerceIn(0f, 1f)
    val percent = if (isBrightness) {
        (value * 100f).toInt().coerceIn(5, 100)
    } else {
        (value * 100f).toInt().coerceIn(0, 200)
    }
    val isBoostedVolume = !isBrightness && percent > 100

    val accentColor = when {
        isBrightness -> VexoraAmber
        isBoostedVolume -> VexoraViolet
        else -> VexoraCyan
    }

    val icon = when {
        isBrightness && percent >= 75 -> Icons.Filled.Brightness7
        isBrightness -> Icons.Filled.Brightness5
        percent == 0 -> Icons.AutoMirrored.Filled.VolumeOff
        else -> Icons.AutoMirrored.Filled.VolumeUp
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurfaceElevated.copy(alpha = 0.92f),
        border = BorderStroke(
            1.25.dp,
            Brush.verticalGradient(listOf(accentColor, VexoraCyan.copy(alpha = 0.65f)))
        ),
        modifier = modifier.testTag("player_gesture_hud")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = if (isBrightness) "Brillo" else "Volumen",
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = TextPrimary
            )
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(104.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(normalizedFill)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                if (isBrightness) {
                                    listOf(Color.White, VexoraAmber)
                                } else if (isBoostedVolume) {
                                    listOf(VexoraAmber, VexoraViolet, VexoraCyan)
                                } else {
                                    listOf(VexoraCyan, Color(0xFF0077FF))
                                }
                            )
                        )
                )
            }
            Text(
                text = when {
                    isBrightness -> "BRILLO"
                    isBoostedVolume -> "BOOST 200"
                    else -> "VOLUMEN"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = accentColor
            )
        }
    }
}

@Composable
fun OnScreenVerticalControlRail(
    isBrightness: Boolean,
    value: Float,
    onValueChange: (Float) -> Unit,
    onInteraction: () -> Unit,
    compactMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val minValue = if (isBrightness) 0.05f else 0f
    val maxValue = if (isBrightness) 1.0f else 2.0f
    val percent = (value * 100f).toInt().coerceIn(if (isBrightness) 5 else 0, if (isBrightness) 100 else 200)
    val fillFraction = ((value - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
    val isBoosted = !isBrightness && percent > 100
    val accent = when {
        isBrightness -> VexoraAmber
        isBoosted -> VexoraViolet
        else -> VexoraCyan
    }

    val latestValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnInteraction by rememberUpdatedState(onInteraction)
    var trackHeightPx by remember { mutableIntStateOf(180) }

    val trackHeightDp = if (compactMode) 96.dp else 128.dp
    val stepDelta = if (isBrightness) 0.10f else 0.20f

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianBg.copy(alpha = 0.72f),
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(accent.copy(alpha = 0.7f), DividerSubtle)
            )
        ),
        modifier = modifier.testTag(
            if (isBrightness) "player_onscreen_brightness_rail" else "player_onscreen_volume_rail"
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Tap '+' to step up (up to 100% brightness or 200% volume)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable {
                        latestOnInteraction()
                        latestOnValueChange((latestValue + stepDelta).coerceIn(minValue, maxValue))
                    }
                    .testTag(if (isBrightness) "player_brightness_plus_button" else "player_volume_plus_button"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = if (isBrightness) "Subir brillo" else "Subir volumen",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Draggable vertical gauge track
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(trackHeightDp)
                    .onSizeChanged { if (it.height > 0) trackHeightPx = it.height }
                    .pointerInput(isBrightness) {
                        detectVerticalDragGestures(
                            onDragStart = { latestOnInteraction() },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                latestOnInteraction()
                                val span = maxValue - minValue
                                val delta = (-dragAmount / trackHeightPx.toFloat().coerceAtLeast(80f)) * span
                                latestOnValueChange((latestValue + delta).coerceIn(minValue, maxValue))
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(8.dp)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fillFraction)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    if (isBrightness) {
                                        listOf(Color.White, VexoraAmber)
                                    } else if (isBoosted) {
                                        listOf(VexoraAmber, VexoraViolet, VexoraCyan)
                                    } else {
                                        listOf(VexoraCyan, Color(0xFF0077FF))
                                    }
                                )
                            )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable {
                        latestOnInteraction()
                        latestOnValueChange((latestValue - stepDelta).coerceIn(minValue, maxValue))
                    }
                    .testTag(if (isBrightness) "player_brightness_minus_button" else "player_volume_minus_button"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, DividerSubtle),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = if (isBrightness) "Bajar brillo" else "Bajar volumen",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Quick Max Badge (tap sets 100% brightness or 200% volume immediately)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        latestOnInteraction()
                        latestOnValueChange(maxValue)
                    }
                    .padding(horizontal = 4.dp, vertical = 6.dp)
                    .testTag(if (isBrightness) "player_brightness_max_button" else "player_volume_max_button"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (isBrightness) {
                                Icons.Filled.Brightness7
                            } else if (percent == 0) {
                                Icons.AutoMirrored.Filled.VolumeOff
                            } else {
                                Icons.AutoMirrored.Filled.VolumeUp
                            },
                            contentDescription = if (isBrightness) "Brillo al máximo 100%" else "Volumen al máximo 200%",
                            tint = accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "$percent%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
