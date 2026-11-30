package com.galaxypulse.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.app.ui.theme.CoralPulse
import com.galaxypulse.app.ui.theme.DividerGlow
import com.galaxypulse.app.ui.theme.EmeraldNeon
import com.galaxypulse.app.ui.theme.NeonCyan
import com.galaxypulse.app.ui.theme.SamsungBlue
import com.galaxypulse.app.ui.theme.SolarAmber
import com.galaxypulse.app.ui.theme.TextPrimary
import com.galaxypulse.app.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * Medidor circular estático y nítido para el nivel de batería y estado térmico.
 */
@Composable
fun BatteryRingGauge(
    levelPercent: Int,
    isCharging: Boolean,
    temperatureC: Float,
    modifier: Modifier = Modifier,
    size: Dp = 118.dp
) {
    val pct = levelPercent.coerceIn(0, 100)
    val accentColor = when {
        isCharging -> NeonCyan
        pct >= 60 -> EmeraldNeon
        pct >= 25 -> SolarAmber
        else -> CoralPulse
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 8.dp.toPx()
            val inset = strokePx / 2f + 2.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)

            drawCircle(
                color = Color(0xFF121722),
                radius = (this.size.minDimension / 2f) - inset,
                center = Offset(this.size.width / 2f, this.size.height / 2f)
            )
            drawArc(
                color = DividerGlow,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = accentColor,
                startAngle = -90f,
                sweepAngle = (pct / 100f) * 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$pct%",
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isCharging) "Cargando" else "${"%.1f".format(temperatureC)}°C",
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Gráfico de línea estático con rejilla y valores mínimo/actual/máximo legibles.
 */
@Composable
fun TelemetryLineChart(
    points: List<Float>,
    unit: String,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val safePoints = if (points.size < 2) listOf(points.firstOrNull() ?: 0f, points.firstOrNull() ?: 0f) else points
    val minVal = safePoints.minOrNull() ?: 0f
    val maxVal = safePoints.maxOrNull() ?: 0f
    val lastVal = safePoints.lastOrNull() ?: 0f

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Mín ${"%.1f".format(minVal)} $unit",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Text(
                "Actual ${"%.1f".format(lastVal)} $unit",
                style = MaterialTheme.typography.labelMedium,
                color = lineColor,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Máx ${"%.1f".format(maxVal)} $unit",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
        ) {
            val padV = 6.dp.toPx()
            val chartLow = minVal - 0.5f
            val chartHigh = maxVal + 0.5f
            val range = (chartHigh - chartLow).coerceAtLeast(1f)
            val stepX = size.width / (safePoints.size - 1).coerceAtLeast(1)

            // Líneas horizontales sutiles de referencia
            for (i in 0..2) {
                val y = padV + (size.height - padV * 2f) * (i / 2f)
                drawLine(
                    color = DividerGlow.copy(alpha = 0.6f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = safePoints.mapIndexed { idx, v ->
                val norm = ((v - chartLow) / range).coerceIn(0f, 1f)
                Offset(
                    x = idx * stepX,
                    y = size.height - padV - (norm * (size.height - padV * 2f))
                )
            }

            val strokePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    lineTo(coords[i].x, coords[i].y)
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
                brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.25f), Color.Transparent))
            )
            drawPath(
                path = strokePath,
                color = lineColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
            val last = coords.last()
            drawCircle(color = lineColor, radius = 4.dp.toPx(), center = last)
        }
    }
}

/**
 * Medidor radial estático y nítido para puntuaciones comunitarias (0..100).
 */
@Composable
fun ScoreRing(
    score: Int,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val clamped = score.coerceIn(0, 100)
    val sweep = (clamped / 100f) * 360f
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = 5.dp.toPx()
                val inset = strokePx / 2f
                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                drawArc(
                    color = DividerGlow,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "${clamped.toFloat().roundToInt()}",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
