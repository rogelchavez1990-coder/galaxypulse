package com.galaxypulse.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.galaxypulse.app.data.model.DeviceFormFactor
import com.galaxypulse.app.data.model.GalaxyModel
import com.galaxypulse.app.ui.theme.CosmicBg
import com.galaxypulse.app.ui.theme.DividerGlow

/**
 * Icono vectorial de hardware Samsung Galaxy de alta precisión.
 * Todo el trazado escala proporcionalmente al tamaño del lienzo (independiente de DPI)
 * sin fondos blancos ni parpadeos de red.
 */
@Composable
fun GalaxyDeviceIcon(
    model: GalaxyModel,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    val accent = Color(model.accentColorHex)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.24f),
                        CosmicBg.copy(alpha = 0.92f)
                    )
                )
            )
            .border(1.dp, DividerGlow, RoundedCornerShape(18.dp))
            .padding(7.dp),
        contentAlignment = Alignment.Center
    ) {
        GalaxyVectorHardware(
            model = model,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun GalaxyVectorHardware(
    model: GalaxyModel,
    modifier: Modifier = Modifier
) {
    val backTop = Color(model.accentColorHex)
    val backBottom = Color(model.secondaryColorHex)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (model.formFactor) {
            DeviceFormFactor.ULTRA_RECT,
            DeviceFormFactor.ULTRA_ROUNDED -> {
                val hasPen = model.hasSPen
                val phoneW = if (hasPen) w * 0.50f else w * 0.56f
                val phoneH = h * 0.90f
                val left = if (hasPen) w * 0.17f else (w - phoneW) / 2f
                val top = (h - phoneH) / 2f
                val corner = if (model.formFactor == DeviceFormFactor.ULTRA_RECT) phoneW * 0.05f else phoneW * 0.11f

                drawPhoneChassis(
                    left = left,
                    top = top,
                    width = phoneW,
                    height = phoneH,
                    corner = corner,
                    topColor = backTop,
                    bottomColor = backBottom,
                    frameColor = Color(0xFFCBD5E1)
                )

                // Lentes principales verticales (estilo Ultra)
                val lensR = phoneW * 0.115f
                val col1X = left + phoneW * 0.26f
                val col2X = left + phoneW * 0.55f
                for (i in 0 until 3) {
                    val cy = top + phoneH * (0.16f + i * 0.145f)
                    drawSamsungCameraLens(Offset(col1X, cy), lensR, ringColor = Color(0xFF94A3B8))
                }
                // Telefoto periscopio / láser AF / flash
                drawSamsungCameraLens(Offset(col2X, top + phoneH * 0.19f), lensR * 0.78f, ringColor = Color(0xFF64748B))
                drawCircle(
                    color = Color(0xFFFDE68A),
                    radius = lensR * 0.34f,
                    center = Offset(col2X, top + phoneH * 0.28f)
                )
                if (model.cameraCount >= 4) {
                    drawSamsungCameraLens(Offset(col2X, top + phoneH * 0.37f), lensR * 0.78f, ringColor = Color(0xFF64748B))
                }

                // S-Pen característico de Serie Ultra / Note
                if (hasPen) {
                    drawSPen(
                        x = left + phoneW + w * 0.10f,
                        top = top + phoneH * 0.10f,
                        height = phoneH * 0.80f,
                        thickness = w * 0.065f,
                        color = backTop
                    )
                }
            }

            DeviceFormFactor.SLAB_FLOATING -> {
                val phoneW = w * 0.54f
                val phoneH = h * 0.88f
                val left = (w - phoneW) / 2f
                val top = (h - phoneH) / 2f
                val corner = phoneW * 0.16f

                drawPhoneChassis(left, top, phoneW, phoneH, corner, backTop, backBottom, Color(0xFFCBD5E1))

                val count = model.cameraCount.coerceIn(2, 4)
                val lensR = phoneW * (if (count >= 4) 0.095f else 0.11f)
                val cx = left + phoneW * 0.27f
                val step = if (count >= 4) 0.125f else 0.15f
                for (i in 0 until count) {
                    val cy = top + phoneH * (0.16f + i * step)
                    drawSamsungCameraLens(Offset(cx, cy), lensR, ringColor = Color(0xFFE2E8F0))
                }
                // Flash LED junto al segundo lente
                drawCircle(
                    color = Color(0xFFFEF08A),
                    radius = lensR * 0.35f,
                    center = Offset(left + phoneW * 0.49f, top + phoneH * 0.22f)
                )
            }

            DeviceFormFactor.SLAB_ISLAND -> {
                val hasPen = model.hasSPen
                val phoneW = if (hasPen) w * 0.50f else w * 0.54f
                val phoneH = h * 0.88f
                val left = if (hasPen) w * 0.17f else (w - phoneW) / 2f
                val top = (h - phoneH) / 2f
                val corner = phoneW * 0.14f

                drawPhoneChassis(left, top, phoneW, phoneH, corner, backTop, backBottom, Color(0xFFCBD5E1))

                // Isla metálica/oscura tipo Contour Cut (S21/S22/A53/A56/Note20)
                val count = model.cameraCount.coerceIn(2, 4)
                val islandW = phoneW * 0.34f
                val islandH = phoneH * (0.28f + count * 0.055f)
                val islandLeft = left + phoneW * 0.09f
                val islandTop = top + phoneH * 0.07f
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(islandLeft, islandTop),
                    size = Size(islandW, islandH),
                    cornerRadius = CornerRadius(islandW * 0.36f, islandW * 0.36f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.22f),
                    topLeft = Offset(islandLeft, islandTop),
                    size = Size(islandW, islandH),
                    cornerRadius = CornerRadius(islandW * 0.36f, islandW * 0.36f),
                    style = Stroke(width = w * 0.015f)
                )

                val lensR = islandW * 0.31f
                val lensX = islandLeft + islandW * 0.48f
                for (i in 0 until count.coerceAtMost(3)) {
                    val cy = islandTop + islandH * (0.22f + i * 0.28f)
                    drawSamsungCameraLens(Offset(lensX, cy), lensR, ringColor = Color(0xFF94A3B8))
                }
                drawCircle(
                    color = Color(0xFFFEF08A),
                    radius = lensR * 0.32f,
                    center = Offset(left + phoneW * 0.53f, islandTop + islandH * 0.26f)
                )

                if (hasPen) {
                    drawSPen(
                        x = left + phoneW + w * 0.10f,
                        top = top + phoneH * 0.12f,
                        height = phoneH * 0.76f,
                        thickness = w * 0.065f,
                        color = backTop
                    )
                }
            }

            DeviceFormFactor.SLAB_EDGE_DUAL -> {
                val phoneW = w * 0.54f
                val phoneH = h * 0.88f
                val left = (w - phoneW) / 2f
                val top = (h - phoneH) / 2f

                drawPhoneChassis(left, top, phoneW, phoneH, phoneW * 0.15f, backTop, backBottom, Color(0xFFE2E8F0))

                // Módulo vertical delgado tipo S25 Edge con 2 grandes sensores
                val islandW = phoneW * 0.28f
                val islandH = phoneH * 0.34f
                val islandLeft = left + phoneW * 0.10f
                val islandTop = top + phoneH * 0.08f
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(islandLeft, islandTop),
                    size = Size(islandW, islandH),
                    cornerRadius = CornerRadius(islandW * 0.5f, islandW * 0.5f)
                )
                val lensR = islandW * 0.34f
                drawSamsungCameraLens(Offset(islandLeft + islandW / 2f, islandTop + islandH * 0.28f), lensR, Color(0xFFCBD5E1))
                drawSamsungCameraLens(Offset(islandLeft + islandW / 2f, islandTop + islandH * 0.65f), lensR, Color(0xFFCBD5E1))
                drawCircle(
                    color = Color(0xFFFEF08A),
                    radius = lensR * 0.28f,
                    center = Offset(islandLeft + islandW / 2f, islandTop + islandH * 0.86f)
                )
            }

            DeviceFormFactor.SLAB_HORIZONTAL -> {
                val phoneW = w * 0.54f
                val phoneH = h * 0.88f
                val left = (w - phoneW) / 2f
                val top = (h - phoneH) / 2f

                drawPhoneChassis(left, top, phoneW, phoneH, phoneW * 0.16f, backTop, backBottom, Color(0xFFCBD5E1))

                // Barra horizontal centrada icónica del Galaxy S10
                val barW = phoneW * 0.72f
                val barH = phoneH * 0.16f
                val barLeft = left + (phoneW - barW) / 2f
                val barTop = top + phoneH * 0.16f
                drawRoundRect(
                    color = Color(0xFF0B1120),
                    topLeft = Offset(barLeft, barTop),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barH * 0.35f, barH * 0.35f)
                )
                val count = model.cameraCount.coerceIn(2, 4)
                val lensR = barH * 0.30f
                for (i in 0 until count.coerceAtMost(3)) {
                    val cx = barLeft + barW * (0.22f + i * 0.22f)
                    drawSamsungCameraLens(Offset(cx, barTop + barH / 2f), lensR, Color(0xFF94A3B8))
                }
                drawCircle(
                    color = Color(0xFFFEF08A),
                    radius = lensR * 0.45f,
                    center = Offset(barLeft + barW * 0.84f, barTop + barH / 2f)
                )
            }

            DeviceFormFactor.FOLD -> {
                // Diseño plegable doble: panel trasero con cámaras + bisagra metálica + pantalla externa
                val foldW = w * 0.82f
                val foldH = h * 0.84f
                val left = (w - foldW) / 2f
                val top = (h - foldH) / 2f
                val halfW = foldW * 0.48f
                val corner = foldW * 0.08f

                // Mitad izquierda (trasera con módulo 3 cámaras)
                drawPhoneChassis(left, top, halfW, foldH, corner, backTop, backBottom, Color(0xFFCBD5E1))

                // Bisagra metálica Armor Aluminum
                val hingeW = foldW * 0.07f
                val hingeLeft = left + halfW - hingeW * 0.25f
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFFE2E8F0), Color(0xFF64748B))),
                    topLeft = Offset(hingeLeft, top + foldH * 0.02f),
                    size = Size(hingeW, foldH * 0.96f),
                    cornerRadius = CornerRadius(hingeW * 0.4f, hingeW * 0.4f)
                )

                // Mitad derecha (pantalla frontal cover screen activa)
                val rightLeft = hingeLeft + hingeW * 0.75f
                val rightW = left + foldW - rightLeft
                drawRoundRect(
                    color = Color(0xFF0B1120),
                    topLeft = Offset(rightLeft, top),
                    size = Size(rightW, foldH),
                    cornerRadius = CornerRadius(corner, corner)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF1D4ED8).copy(alpha = 0.75f), Color(0xFF06B6D4).copy(alpha = 0.55f))),
                    topLeft = Offset(rightLeft + rightW * 0.08f, top + foldH * 0.05f),
                    size = Size(rightW * 0.84f, foldH * 0.90f),
                    cornerRadius = CornerRadius(corner * 0.6f, corner * 0.6f)
                )
                drawRoundRect(
                    color = Color(0xFFCBD5E1).copy(alpha = 0.55f),
                    topLeft = Offset(rightLeft, top),
                    size = Size(rightW, foldH),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = w * 0.018f)
                )
                // Cámara punch-hole en pantalla cover
                drawCircle(
                    color = Color(0xFF020617),
                    radius = rightW * 0.055f,
                    center = Offset(rightLeft + rightW / 2f, top + foldH * 0.09f)
                )

                // Isla vertical de 3 cámaras en el lado izquierdo
                val islandW = halfW * 0.34f
                val islandH = foldH * 0.42f
                val islandLeft = left + halfW * 0.14f
                val islandTop = top + foldH * 0.08f
                drawRoundRect(
                    color = Color(0xFF0F172A),
                    topLeft = Offset(islandLeft, islandTop),
                    size = Size(islandW, islandH),
                    cornerRadius = CornerRadius(islandW * 0.45f, islandW * 0.45f)
                )
                val lensR = islandW * 0.31f
                for (i in 0..2) {
                    val cy = islandTop + islandH * (0.21f + i * 0.28f)
                    drawSamsungCameraLens(Offset(islandLeft + islandW / 2f, cy), lensR, Color(0xFF94A3B8))
                }
            }

            DeviceFormFactor.FLIP -> {
                val flipW = w * 0.58f
                val flipH = h * 0.86f
                val left = (w - flipW) / 2f
                val top = (h - flipH) / 2f
                val corner = flipW * 0.16f

                drawPhoneChassis(left, top, flipW, flipH, corner, backTop, backBottom, Color(0xFFE2E8F0))

                // Flex Window (pantalla externa superior)
                val flexPad = flipW * 0.07f
                val flexH = flipH * 0.43f
                drawRoundRect(
                    color = Color(0xFF090D16),
                    topLeft = Offset(left + flexPad, top + flexPad),
                    size = Size(flipW - flexPad * 2f, flexH),
                    cornerRadius = CornerRadius(corner * 0.72f, corner * 0.72f)
                )
                // Fondo sutil dentro de Flex Window
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF2563EB).copy(alpha = 0.35f), Color(0xFF06B6D4).copy(alpha = 0.22f))),
                    topLeft = Offset(left + flexPad * 1.4f, top + flexPad * 1.4f),
                    size = Size(flipW - flexPad * 2.8f, flexH - flexPad * 0.8f),
                    cornerRadius = CornerRadius(corner * 0.5f, corner * 0.5f)
                )
                // Doble cámara horizontal + flash
                val lensR = flipW * 0.10f
                drawSamsungCameraLens(Offset(left + flipW * 0.26f, top + flipH * 0.17f), lensR, Color(0xFFCBD5E1))
                drawSamsungCameraLens(Offset(left + flipW * 0.50f, top + flipH * 0.17f), lensR, Color(0xFFCBD5E1))
                drawCircle(
                    color = Color(0xFFFEF08A),
                    radius = lensR * 0.35f,
                    center = Offset(left + flipW * 0.70f, top + flipH * 0.17f)
                )

                // Línea de bisagra central
                drawLine(
                    color = Color.White.copy(alpha = 0.45f),
                    start = Offset(left, top + flipH * 0.51f),
                    end = Offset(left + flipW, top + flipH * 0.51f),
                    strokeWidth = w * 0.022f
                )
            }

            DeviceFormFactor.TABLET -> {
                val tabW = w * 0.88f
                val tabH = h * 0.62f
                val left = (w - tabW) / 2f
                val top = if (model.hasSPen) h * 0.24f else (h - tabH) / 2f
                val corner = tabH * 0.10f

                // Chasis metálico landscape
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(backTop, backBottom)),
                    topLeft = Offset(left, top),
                    size = Size(tabW, tabH),
                    cornerRadius = CornerRadius(corner, corner)
                )
                drawRoundRect(
                    color = Color(0xFFCBD5E1).copy(alpha = 0.70f),
                    topLeft = Offset(left, top),
                    size = Size(tabW, tabH),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = w * 0.022f)
                )
                // Pantalla AMOLED horizontal con marco fino
                val bezel = tabH * 0.07f
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E3A8A).copy(alpha = 0.75f), Color(0xFF0E7490).copy(alpha = 0.55f))),
                    topLeft = Offset(left + bezel, top + bezel),
                    size = Size(tabW - bezel * 2f, tabH - bezel * 2f),
                    cornerRadius = CornerRadius(corner * 0.6f, corner * 0.6f)
                )
                // Cámara frontal landscape
                drawCircle(
                    color = Color(0xFF020617),
                    radius = bezel * 0.42f,
                    center = Offset(left + tabW / 2f, top + bezel * 0.52f)
                )

                // S-Pen horizontal magnético encima de la tablet
                if (model.hasSPen) {
                    val penY = top - h * 0.10f
                    val penH = h * 0.055f
                    val penW = tabW * 0.62f
                    val penX = left + (tabW - penW) / 2f
                    drawRoundRect(
                        color = Color(0xFF94A3B8),
                        topLeft = Offset(penX, penY),
                        size = Size(penW, penH),
                        cornerRadius = CornerRadius(penH / 2f, penH / 2f)
                    )
                }
            }

            DeviceFormFactor.XCOVER -> {
                val phoneW = w * 0.58f
                val phoneH = h * 0.88f
                val left = (w - phoneW) / 2f
                val top = (h - phoneH) / 2f

                // Chasis robusto XCover con esquinas reforzadas y tecla roja/naranja
                drawPhoneChassis(left, top, phoneW, phoneH, phoneW * 0.12f, backTop, backBottom, Color(0xFF64748B))
                // Textura trasera acanalada
                for (i in 0..4) {
                    val y = top + phoneH * (0.48f + i * 0.075f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.12f),
                        start = Offset(left + phoneW * 0.16f, y),
                        end = Offset(left + phoneW * 0.84f, y),
                        strokeWidth = w * 0.014f
                    )
                }
                // Tecla XCover lateral naranja/roja característica
                drawRoundRect(
                    color = Color(0xFFF97316),
                    topLeft = Offset(left - w * 0.032f, top + phoneH * 0.28f),
                    size = Size(w * 0.035f, phoneH * 0.18f),
                    cornerRadius = CornerRadius(w * 0.015f, w * 0.015f)
                )
                // Módulo cámara reforzado
                val lensR = phoneW * 0.125f
                for (i in 0 until model.cameraCount.coerceIn(1, 2)) {
                    drawSamsungCameraLens(
                        Offset(left + phoneW * 0.30f, top + phoneH * (0.18f + i * 0.16f)),
                        lensR,
                        Color(0xFFF97316)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawPhoneChassis(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    corner: Float,
    topColor: Color,
    bottomColor: Color,
    frameColor: Color
) {
    // Cuerpo principal con degradado Samsung
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner)
    )

    // Reflejo diagonal sutil de vidrio/titanio
    val sheenPath = Path().apply {
        moveTo(left + width * 0.15f, top)
        lineTo(left + width * 0.72f, top)
        lineTo(left + width * 0.25f, top + height)
        lineTo(left, top + height)
        close()
    }
    drawPath(
        path = sheenPath,
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.14f), Color.Transparent)
        )
    )

    // Marco metálico lateral
    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(frameColor.copy(alpha = 0.85f), frameColor.copy(alpha = 0.35f), frameColor.copy(alpha = 0.75f))
        ),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = width * 0.042f)
    )

    // Botones laterales (volumen + encendido)
    val btnW = width * 0.045f
    drawRoundRect(
        color = frameColor.copy(alpha = 0.75f),
        topLeft = Offset(left + width, top + height * 0.24f),
        size = Size(btnW, height * 0.14f),
        cornerRadius = CornerRadius(btnW / 2f, btnW / 2f)
    )
    drawRoundRect(
        color = frameColor.copy(alpha = 0.75f),
        topLeft = Offset(left + width, top + height * 0.42f),
        size = Size(btnW, height * 0.08f),
        cornerRadius = CornerRadius(btnW / 2f, btnW / 2f)
    )
}

private fun DrawScope.drawSamsungCameraLens(
    center: Offset,
    radius: Float,
    ringColor: Color
) {
    // Aro exterior metálico
    drawCircle(color = Color(0xFF090C12), radius = radius, center = center)
    drawCircle(
        color = ringColor.copy(alpha = 0.85f),
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.20f)
    )
    // Óptica interior con reflejo zafiro
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.85f), Color(0xFF1E3A8A), Color(0xFF020617)),
            center = Offset(center.x - radius * 0.15f, center.y - radius * 0.15f),
            radius = radius * 0.75f
        ),
        radius = radius * 0.56f,
        center = center
    )
    // Punto de brillo óptico
    drawCircle(
        color = Color.White.copy(alpha = 0.80f),
        radius = radius * 0.16f,
        center = Offset(center.x - radius * 0.22f, center.y - radius * 0.22f)
    )
}

private fun DrawScope.drawSPen(
    x: Float,
    top: Float,
    height: Float,
    thickness: Float,
    color: Color
) {
    val bodyH = height * 0.88f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.95f), Color(0xFF1E293B))),
        topLeft = Offset(x, top),
        size = Size(thickness, bodyH),
        cornerRadius = CornerRadius(thickness * 0.45f, thickness * 0.45f)
    )
    // Punta metálica y clicker superior
    drawRoundRect(
        color = Color(0xFFCBD5E1),
        topLeft = Offset(x + thickness * 0.12f, top),
        size = Size(thickness * 0.76f, height * 0.08f),
        cornerRadius = CornerRadius(thickness * 0.3f, thickness * 0.3f)
    )
    val tipPath = Path().apply {
        moveTo(x + thickness * 0.15f, top + bodyH)
        lineTo(x + thickness * 0.85f, top + bodyH)
        lineTo(x + thickness * 0.50f, top + height)
        close()
    }
    drawPath(path = tipPath, color = Color(0xFF94A3B8))
}
