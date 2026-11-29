package com.galaxypulse.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import com.galaxypulse.app.ui.theme.CoralPulse
import com.galaxypulse.app.ui.theme.CosmicBg
import com.galaxypulse.app.ui.theme.ElectricViolet
import com.galaxypulse.app.ui.theme.MagentaPop
import com.galaxypulse.app.ui.theme.NeonCyan
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Modificador táctil con física de resorte (rebote elástico) y feedback háptico.
 */
fun Modifier.bouncyClickable(
    scaleDown: Float = 0.93f,
    onClick: () -> Unit
): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (pressed) scaleDown else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bouncy_scale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            while (true) {
                awaitPointerEventScope {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    waitForUpOrCancellation()
                    pressed = false
                }
            }
        }
        .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

/**
 * Entrada escalonada con rebote elástico para tarjetas y métricas.
 */
@Composable
fun StaggeredSpringEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(index) {
        delay((index * 55L).coerceAtMost(360L))
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }
    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * 56f
            scaleX = 0.92f + 0.08f * p
            scaleY = 0.92f + 0.08f * p
        }
    ) {
        content()
    }
}

/**
 * Fondo mesh animado con esferas de neón fluidas (60-120fps nativos en Skia/Impeller).
 */
@Composable
fun AnimatedMeshBackground(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "mesh_bg")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mesh_phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mesh_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = CosmicBg)

        val orb1 = Offset(
            x = size.width * (0.22f + 0.14f * cos(phase)),
            y = size.height * (0.14f + 0.08f * sin(phase))
        )
        val orb2 = Offset(
            x = size.width * (0.82f + 0.12f * sin(phase * 1.2f)),
            y = size.height * (0.36f + 0.10f * cos(phase))
        )
        val orb3 = Offset(
            x = size.width * (0.45f + 0.18f * cos(phase * 0.8f)),
            y = size.height * (0.82f + 0.08f * sin(phase * 1.1f))
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ElectricViolet.copy(alpha = 0.42f), Color.Transparent),
                center = orb1,
                radius = size.width * 0.65f * pulse
            ),
            radius = size.width * 0.65f * pulse,
            center = orb1
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonCyan.copy(alpha = 0.28f), Color.Transparent),
                center = orb2,
                radius = size.width * 0.58f
            ),
            radius = size.width * 0.58f,
            center = orb2
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(CoralPulse.copy(alpha = 0.24f), MagentaPop.copy(alpha = 0.08f), Color.Transparent),
                center = orb3,
                radius = size.width * 0.60f * pulse
            ),
            radius = size.width * 0.60f * pulse,
            center = orb3
        )
    }
}
