package com.galaxypulse.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.galaxypulse.app.data.model.DeviceFormFactor
import com.galaxypulse.app.data.model.GalaxyModel

/**
 * Muestra la fotografía oficial del modelo Samsung Galaxy vía Coil, y mientras carga
 * o en modo sin conexión dibuja un render vectorial detallado de la silueta y módulo
 * de cámaras específico de ese modelo (S Ultra, S, Z Fold, Z Flip, A, Tab S).
 */
@Composable
fun GalaxyDeviceIcon(
    model: GalaxyModel,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp
) {
    val accent = Color(model.accentColorHex)
    val secondary = Color(model.secondaryColorHex)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = 0.28f), secondary.copy(alpha = 0.16f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = model.imageUrl,
            contentDescription = model.marketingName,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            loading = { GalaxyVectorSilhouette(model = model, modifier = Modifier.fillMaxSize().padding(6.dp)) },
            error = { GalaxyVectorSilhouette(model = model, modifier = Modifier.fillMaxSize().padding(6.dp)) }
        )
    }
}

@Composable
fun GalaxyVectorSilhouette(
    model: GalaxyModel,
    modifier: Modifier = Modifier
) {
    val bodyTop = Color(model.accentColorHex)
    val bodyBottom = Color(model.secondaryColorHex)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (model.formFactor) {
            DeviceFormFactor.ULTRA_RECT -> {
                val phoneW = w * 0.56f
                val phoneH = h * 0.90f
                val left = (w - phoneW) / 2f
                val top = (h - phoneH) / 2f

                // Chasis titanio rectangular (Serie Ultra)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(bodyTop, bodyBottom)),
                    topLeft = Offset(left, top),
                    size = Size(phoneW, phoneH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.45f),
                    topLeft = Offset(left, top),
                    size = Size(phoneW, phoneH),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 2.2f)
                )
                // 3 lentes grandes + 2 sensores láser/telefoto (firma visual S Ultra)
                val lensR = phoneW * 0.125f
                val col1X = left + phoneW * 0.26f
                val col2X = left + phoneW * 0.54f
                for (i in 0..2) {
                    val cy = top + phoneH * (0.16f + i * 0.16f)
                    drawCircle(Color(0xFF0A0A12), radius = lensR, center = Offset(col1X, cy))
                    drawCircle(Color(0xFF38BDF8), radius = lensR * 0.42f, center = Offset(col1X, cy))
                    drawCircle(Color.White.copy(alpha = 0.55f), radius = lensR, center = Offset(col1X, cy), style = Stroke(1.4f))
                }
                for (i in 0..1) {
                    val cy = top + phoneH * (0.20f + i * 0.18f)
                    drawCircle(Color(0xFF0A0A12), radius = lensR * 0.7f, center = Offset(col2X, cy))
                }
            }

            DeviceFormFactor.FOLD -> {
                val foldW = w * 0.78f
                val foldH = h * 0.86f
                val left = (w - foldW) / 2f
                val top = (h - foldH) / 2f
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(bodyTop, bodyBottom, bodyTop)),
                    topLeft = Offset(left, top),
                    size = Size(foldW, foldH),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Bisagra central
                drawLine(
                    color = Color.White.copy(alpha = 0.5f),
                    start = Offset(w / 2f, top),
                    end = Offset(w / 2f, top + foldH),
                    strokeWidth = 3f
                )
                // Isla de 3 cámaras vertical
                val islandW = foldW * 0.22f
                val islandH = foldH * 0.44f
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(left + foldW * 0.10f, top + foldH * 0.10f),
                    size = Size(islandW, islandH),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                for (i in 0..2) {
                    val cy = top + foldH * (0.18f + i * 0.13f)
                    drawCircle(Color(0xFF38BDF8), radius = islandW * 0.24f, center = Offset(left + foldW * 0.21f, cy))
                }
            }

            DeviceFormFactor.FLIP -> {
                val flipW = w * 0.58f
                val flipH = h * 0.84f
                val left = (w - flipW) / 2f
                val top = (h - flipH) / 2f
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(bodyTop, bodyBottom)),
                    topLeft = Offset(left, top),
                    size = Size(flipW, flipH),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                // Pantalla Flex Window superior
                drawRoundRect(
                    color = Color(0xFF0B1020),
                    topLeft = Offset(left + 4f, top + 4f),
                    size = Size(flipW - 8f, flipH * 0.44f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Doble lente horizontal
                val lensR = flipW * 0.11f
                drawCircle(Color(0xFF00E5FF), radius = lensR, center = Offset(left + flipW * 0.28f, top + flipH * 0.18f))
                drawCircle(Color(0xFF8B5CF6), radius = lensR, center = Offset(left + flipW * 0.56f, top + flipH * 0.18f))
                // Línea de pliegue
                drawLine(
                    color = Color.White.copy(alpha = 0.45f),
                    start = Offset(left, top + flipH / 2f),
                    end = Offset(left + flipW, top + flipH / 2f),
                    strokeWidth = 2.5f
                )
            }

            DeviceFormFactor.TABLET -> {
                val tabW = w * 0.90f
                val tabH = h * 0.64f
                val left = (w - tabW) / 2f
                val top = (h - tabH) / 2f
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(bodyTop, bodyBottom)),
                    topLeft = Offset(left, top),
                    size = Size(tabW, tabH),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = Color(0xFF0A0F1F),
                    topLeft = Offset(left + 5f, top + 5f),
                    size = Size(tabW - 10f, tabH - 10f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
            }

            DeviceFormFactor.SLAB_ROUNDED -> {
                val phoneW = w * 0.54f
                val phoneH = h * 0.88f
                val left = (w - phoneW) / 2f
                val top = (h - phoneH) / 2f
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(bodyTop, bodyBottom)),
                    topLeft = Offset(left, top),
                    size = Size(phoneW, phoneH),
                    cornerRadius = CornerRadius(16f, 16f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.4f),
                    topLeft = Offset(left, top),
                    size = Size(phoneW, phoneH),
                    cornerRadius = CornerRadius(16f, 16f),
                    style = Stroke(width = 2f)
                )
                // 3 lentes flotantes verticales (Serie S / Serie A)
                val lensR = phoneW * 0.12f
                val cx = left + phoneW * 0.28f
                for (i in 0..2) {
                    val cy = top + phoneH * (0.18f + i * 0.16f)
                    drawCircle(Color(0xFF0A0A12), radius = lensR, center = Offset(cx, cy))
                    drawCircle(Color(0xFF00E5FF), radius = lensR * 0.42f, center = Offset(cx, cy))
                }
            }
        }
    }
}
