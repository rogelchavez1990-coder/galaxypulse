package com.galaxypulse.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.app.ui.theme.CoralPulse
import com.galaxypulse.app.ui.theme.ElectricViolet
import com.galaxypulse.app.ui.theme.EmeraldNeon
import com.galaxypulse.app.ui.theme.NeonCyan
import com.galaxypulse.app.ui.theme.SolarAmber
import com.galaxypulse.app.ui.theme.TextPrimary
import com.galaxypulse.app.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.sin

/**
 * Medidor de batería líquido con doble onda sinusoidal animada y anillo de energía.
 */
@Composable
fun LiquidBatteryGauge(
    levelPercent: Int,
    isCharging: Boolean,
    temperatureC: Float,
    modifier: Modifier = Modifier,
    size: Dp = 172.dp
) {
    val animatedLevel by animateFloatAsState(
        targetValue = (levelPercent.coerceIn(0, 100)) / 100f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "battery_level"
    )
    val infinite = rememberInfiniteTransition(label = "wave_anim")
    val waveShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(if (isCharging) 1600 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_shift"
    )

    val primaryWaveColor = when {
        levelPercent >= 60 -> EmeraldNeon
        levelPercent >= 25 -> SolarAmber
        else -> CoralPulse
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f - 10f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Fondo del círculo
            drawCircle(
                color = Color(0xFF151030),
                radius = radius,
                center = center
            )

            // Clip circular para las ondas líquidas
            val circlePath = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = center.x - radius,
                        top = center.y - radius,
                        right = center.x + radius,
                        bottom = center.y + radius
                    )
                )
            }

            clipPath(circlePath) {
                val waterY = center.y + radius - (2f * radius * animatedLevel)
                val amplitude = if (isCharging) 12f else 7f

                val backWave = Path().apply {
                    moveTo(0f, this@Canvas.size.height)
                    var x = 0f
                    while (x <= this@Canvas.size.width) {
                        val y = waterY + amplitude * sin((x / this@Canvas.size.width) * 2.4f * PI.toFloat() - waveShift * 1.2f)
                        lineTo(x, y)
                        x += 6f
                    }
                    lineTo(this@Canvas.size.width, this@Canvas.size.height)
                    close()
                }
                drawPath(
                    path = backWave,
                    brush = Brush.verticalGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.45f), ElectricViolet.copy(alpha = 0.65f))
                    )
                )

                val frontWave = Path().apply {
                    moveTo(0f, this@Canvas.size.height)
                    var x = 0f
                    while (x <= this@Canvas.size.width) {
                        val y = waterY + amplitude * sin((x / this@Canvas.size.width) * 2.0f * PI.toFloat() + waveShift)
                        lineTo(x, y)
                        x += 6f
                    }
                    lineTo(this@Canvas.size.width, this@Canvas.size.height)
                    close()
                }
                drawPath(
                    path = frontWave,
                    brush = Brush.verticalGradient(
                        colors = listOf(primaryWaveColor.copy(alpha = 0.85f), NeonCyan.copy(alpha = 0.72f))
                    )
                )
            }

            // Anillo exterior de progreso con degradado neón
            drawArc(
                color = Color.White.copy(alpha = 0.10f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(center.x - radius - 4f, center.y - radius - 4f),
                size = Size((radius + 4f) * 2f, (radius + 4f) * 2f),
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(primaryWaveColor, NeonCyan, ElectricViolet, primaryWaveColor)),
                startAngle = -90f,
                sweepAngle = 360f * animatedLevel,
                useCenter = false,
                topLeft = Offset(center.x - radius - 4f, center.y - radius - 4f),
                size = Size((radius + 4f) * 2f, (radius + 4f) * 2f),
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$levelPercent%",
                color = TextPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (isCharging) "Cargando • ${"%.1f".format(temperatureC)}°C" else "${"%.1f".format(temperatureC)}°C",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }
    }
}

/**
 * Gráfico de curvas Bézier suaves para telemetría en vivo (temperatura, corriente, voltaje, FPS).
 */
@Composable
fun FluidBezierChart(
    points: List<Float>,
    lineColor: Color,
    fillColor: Color,
    modifier: Modifier = Modifier
) {
    val safePoints = if (points.size < 2) listOf(0.5f, 0.5f) else points
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val minVal = (safePoints.minOrNull() ?: 0f) - 1f
        val maxVal = (safePoints.maxOrNull() ?: 1f) + 1f
        val range = (maxVal - minVal).coerceAtLeast(1f)
        val stepX = size.width / (safePoints.size - 1).coerceAtLeast(1)

        val coords = safePoints.mapIndexed { idx, v ->
            val norm = (v - minVal) / range
            Offset(
                x = idx * stepX,
                y = size.height - (norm * (size.height - 16f)) - 8f
            )
        }

        val strokePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 0 until coords.lastIndex) {
                val p0 = coords[i]
                val p1 = coords[i + 1]
                val cx = (p0.x + p1.x) / 2f
                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(strokePath)
            lineTo(coords.last().x, size.height)
            lineTo(coords.first().x, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(listOf(fillColor.copy(alpha = 0.45f), Color.Transparent))
        )
        drawPath(
            path = strokePath,
            color = lineColor,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )
        // Punto brillante actual
        val last = coords.last()
        drawCircle(color = lineColor.copy(alpha = 0.35f), radius = 12f, center = last)
        drawCircle(color = Color.White, radius = 5f, center = last)
    }
}

/**
 * Medidor radial animado con rebote para puntuaciones comunitarias (0..100).
 */
@Composable
fun AnimatedScoreRing(
    score: Int,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val sweep by animateFloatAsState(
        targetValue = (score.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "score_ring"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = Color.White.copy(alpha = 0.12f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = stroke
                )
            }
            Text(
                text = "$score",
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
    }
}
