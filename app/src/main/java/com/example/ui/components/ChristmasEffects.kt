package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChristmasBerry
import com.example.ui.theme.ChristmasDividerSubtle
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasNightBg
import com.example.ui.theme.ChristmasPine
import com.example.ui.theme.ChristmasSurfaceElevated
import com.example.ui.theme.ChristmasTextPrimary
import com.example.ui.theme.ChristmasTextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class SnowflakeParticle(
    val xFraction: Float,
    val yOffset: Float,
    val speedFactor: Float,
    val radiusDp: Float,
    val alpha: Float,
    val driftPhase: Float,
    val isGoldSparkle: Boolean
)

/**
 * Subtle, non-intrusive snowfall & warm golden bokeh overlay for Christmas Mode.
 * Purely visual (no pointer consumption).
 */
@Composable
fun ChristmasSnowfallOverlay(
    modifier: Modifier = Modifier
) {
    val particles = remember {
        List(28) { idx ->
            val seed = (idx * 37 + 13) % 100
            SnowflakeParticle(
                xFraction = ((idx * 29 + 7) % 97) / 97f,
                yOffset = ((idx * 43 + 19) % 100) / 100f,
                speedFactor = 0.7f + (seed % 5) * 0.16f,
                radiusDp = 1.4f + (idx % 4) * 0.65f,
                alpha = 0.14f + (idx % 5) * 0.06f,
                driftPhase = idx * 0.65f,
                isGoldSparkle = idx % 6 == 0
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "christmas_snow")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow_cycle"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("christmas_snowfall_overlay")
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        particles.forEach { p ->
            val yNorm = (p.yOffset + progress * p.speedFactor) % 1f
            val drift = sin((progress * 2f * PI + p.driftPhase).toDouble()).toFloat() * 14.dp.toPx()
            val cx = (p.xFraction * w + drift).coerceIn(0f, w)
            val cy = yNorm * h
            val baseColor = if (p.isGoldSparkle) ChristmasGold else Color.White
            val r = p.radiusDp.dp.toPx()

            drawCircle(
                color = baseColor.copy(alpha = p.alpha * 0.35f),
                radius = r * 2.2f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = baseColor.copy(alpha = p.alpha),
                radius = r,
                center = Offset(cx, cy)
            )
        }
    }
}

/**
 * Minimalist luxury fairy lights garland strip with gentle warm pulsing glow.
 */
@Composable
fun ChristmasLightsGarlandStrip(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "garland_glow")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "garland_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .testTag("christmas_garland_strip")
    ) {
        val count = 13
        val step = size.width / (count + 1)
        val wirePath = Path().apply {
            moveTo(0f, 3.dp.toPx())
            for (i in 0..count) {
                val x1 = i * step + step * 0.5f
                val x2 = (i + 1) * step
                quadraticTo(x1, 9.dp.toPx(), x2.coerceAtMost(size.width), 3.dp.toPx())
            }
        }
        drawPath(
            path = wirePath,
            color = ChristmasDividerSubtle.copy(alpha = 0.9f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        )

        val bulbColors = listOf(ChristmasGold, ChristmasBerry, ChristmasPine)
        for (i in 1..count) {
            val bx = i * step
            val by = 7.dp.toPx()
            val bulbColor = bulbColors[(i - 1) % bulbColors.size]
            val pulse = 0.45f + 0.55f * ((cos((phase + i * 0.9f).toDouble()).toFloat() + 1f) * 0.5f)
            drawCircle(
                color = bulbColor.copy(alpha = 0.25f * pulse),
                radius = 7.dp.toPx(),
                center = Offset(bx, by)
            )
            drawCircle(
                color = bulbColor.copy(alpha = 0.55f + 0.45f * pulse),
                radius = 2.6.dp.toPx(),
                center = Offset(bx, by)
            )
        }
    }
}

/**
 * Refined 2.dp hairline festive accent for NavigationBar / NavigationRail borders.
 */
@Composable
fun ChristmasHairlineDivider(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        ChristmasBerry.copy(alpha = 0.75f),
                        ChristmasGold,
                        ChristmasPine.copy(alpha = 0.85f),
                        ChristmasGold,
                        ChristmasBerry.copy(alpha = 0.75f)
                    )
                )
            )
    )
}

/**
 * Subtle studio radial ambient lighting backdrop for ultra-pro surface depth.
 */
@Composable
fun VexoraAmbientGlowBackdrop(
    primaryGlow: Color,
    secondaryGlow: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryGlow.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(w * 0.18f, h * 0.10f),
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.18f, h * 0.10f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryGlow.copy(alpha = 0.11f), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.24f),
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = Offset(w * 0.88f, h * 0.24f)
        )
    }
}

/**
 * Holiday Gala Card displayed on HomeScreen when Modo Navideño is active.
 */
@Composable
fun ChristmasHolidayShowcaseCard(
    onExploreCatalogClick: () -> Unit,
    onCustomizeSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("christmas_holiday_card"),
        shape = RoundedCornerShape(18.dp),
        color = ChristmasSurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    ChristmasGold.copy(alpha = 0.65f),
                    ChristmasBerry.copy(alpha = 0.65f),
                    ChristmasPine.copy(alpha = 0.65f)
                )
            )
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ChristmasLightsGarlandStrip()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ChristmasBerry.copy(alpha = 0.14f),
                                Color.Transparent,
                                ChristmasPine.copy(alpha = 0.12f)
                            )
                        )
                    )
                    .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ChristmasGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, ChristmasGold.copy(alpha = 0.65f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AcUnit,
                                contentDescription = "Edición Navidad",
                                tint = ChristmasGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Vexora TV • Especial Navidad",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ChristmasTextPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ChristmasBerry.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, ChristmasBerry.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = "FIESTAS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFD8DF),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Maratones de cine, animación familiar y fútbol en vivo con ambiente invernal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChristmasTextSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onExploreCatalogClick,
                        colors = ButtonDefaults.buttonColors(containerColor = ChristmasGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("christmas_explore_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = ChristmasNightBg,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = " Ver cine y animación",
                            color = ChristmasNightBg,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onCustomizeSettingsClick,
                        border = BorderStroke(1.dp, ChristmasGold.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("christmas_settings_button")
                    ) {
                        Text(
                            text = "Ajustes",
                            color = ChristmasGold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
