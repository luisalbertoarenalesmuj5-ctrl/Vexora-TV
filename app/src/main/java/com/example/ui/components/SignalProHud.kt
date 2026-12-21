package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SignalStabilityMode
import com.example.data.SignalTelemetrySnapshot
import com.example.data.SignalTierGrade
import com.example.ui.theme.DividerSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StudioSignalGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VexoraAmber
import com.example.ui.theme.VexoraCyan
import com.example.ui.theme.VexoraElectricBlue
import com.example.ui.theme.VexoraLiveRed
import com.example.ui.theme.VexoraViolet

private fun signalGradeColor(grade: SignalTierGrade): Color = when (grade) {
    SignalTierGrade.ULTRA_PRO -> StudioSignalGreen
    SignalTierGrade.HD_STABLE -> VexoraCyan
    SignalTierGrade.MEDIUM -> VexoraAmber
    SignalTierGrade.RECOVERING -> VexoraLiveRed
}

/**
 * Compact 4-bar broadcast signal indicator matching real 0–100 telemetry quality.
 */
@Composable
fun SignalStrengthBars(
    qualityScore: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val activeBars = when {
        qualityScore >= 82 -> 4
        qualityScore >= 60 -> 3
        qualityScore >= 35 -> 2
        qualityScore > 0 -> 1
        else -> 0
    }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(5.dp, 8.dp, 11.dp, 14.dp).forEachIndexed { idx, height ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(height)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(if (idx < activeBars) accentColor else Color.White.copy(alpha = 0.24f))
            )
        }
    }
}

/**
 * Compact live signal badge in the player HUD displaying real bars, resolution, and score.
 */
@Composable
fun SignalLiveBadgePill(
    telemetry: SignalTelemetrySnapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent by animateColorAsState(
        targetValue = signalGradeColor(telemetry.grade),
        label = "signal_badge_accent"
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianBg.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .tvFocusHighlight(RoundedCornerShape(16.dp), focusedScale = 1.05f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("player_signal_telemetry_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SignalStrengthBars(qualityScore = telemetry.qualityScore, accentColor = accent)
            Text(
                text = if (telemetry.videoHeight > 0) {
                    "${telemetry.resolutionLabel} • ${telemetry.qualityScore}%"
                } else {
                    "${telemetry.grade.labelEs.take(5)} ${telemetry.qualityScore}%"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                ),
                color = accent,
                maxLines = 1
            )
        }
    }
}

/**
 * Full live signal telemetry card inside the Signal PRO bottom sheet.
 */
@Composable
fun SignalTelemetryPanel(
    telemetry: SignalTelemetrySnapshot,
    isChannel: Boolean,
    stabilityMode: SignalStabilityMode,
    modifier: Modifier = Modifier
) {
    val accent by animateColorAsState(
        targetValue = signalGradeColor(telemetry.grade),
        label = "signal_panel_accent"
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface,
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(accent.copy(alpha = 0.65f), VexoraViolet.copy(alpha = 0.45f)))
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("signal_telemetry_panel")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SignalStrengthBars(qualityScore = telemetry.qualityScore, accentColor = accent)
                    Column {
                        Text(
                            text = "Señal ${telemetry.grade.labelEs}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary
                        )
                        Text(
                            text = "${telemetry.networkTypeLabel} • Modo ${stabilityMode.shortLabelEs}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "${telemetry.qualityScore}/100",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (telemetry.qualityScore / 100f).coerceIn(0f, 1f) },
                color = accent,
                trackColor = Color.White.copy(alpha = 0.12f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryMetricTile("Resolución", "${telemetry.resolutionLabel} ${if (telemetry.frameRate > 1f) "• ${telemetry.fpsLabel}" else ""}".trim(), VexoraCyan, Modifier.weight(1f))
                TelemetryMetricTile("Bitrate", telemetry.bitrateLabel, VexoraElectricBlue, Modifier.weight(1f))
                TelemetryMetricTile("Búfer", telemetry.bufferLabel, accent, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryMetricTile("Códec", telemetry.videoCodecLabel, VexoraViolet, Modifier.weight(1f))
                TelemetryMetricTile(
                    "Estabilidad",
                    "${telemetry.rebufferCount} cortes • ${telemetry.droppedFrames} drop",
                    if (telemetry.rebufferCount == 0) StudioSignalGreen else VexoraAmber,
                    Modifier.weight(1f)
                )
                TelemetryMetricTile(
                    if (isChannel) "Latencia" else "Fuente",
                    if (isChannel) telemetry.liveOffsetLabel else "${telemetry.activeMirrorIndex + 1}/${telemetry.totalMirrors}",
                    VexoraAmber,
                    Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TelemetryMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianBg.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, DividerSubtle.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Interactive 3-mode stability/anti-cut buffer selector backed by real ExoPlayer LoadControl tuning.
 */
@Composable
fun StabilityModeSelectorRow(
    selectedMode: SignalStabilityMode,
    onSelectMode: (SignalStabilityMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Speed,
                contentDescription = null,
                tint = VexoraCyan,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Motor de búfer anti-cortes",
                style = MaterialTheme.typography.titleSmall,
                color = VexoraCyan
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SignalStabilityMode.entries.forEach { mode ->
                val selected = mode == selectedMode
                val accent = when (mode) {
                    SignalStabilityMode.LOW_LATENCY -> VexoraAmber
                    SignalStabilityMode.BALANCED -> VexoraCyan
                    SignalStabilityMode.ANTI_CUT_PRO -> StudioSignalGreen
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) accent.copy(alpha = 0.2f) else ObsidianSurface,
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else DividerSubtle),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectMode(mode) }
                        .testTag("stability_mode_${mode.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = mode.shortLabelEs,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) accent else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${mode.maxBufferChannelMs / 1000}s búfer",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
