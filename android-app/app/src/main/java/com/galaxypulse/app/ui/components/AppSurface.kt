package com.galaxypulse.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.galaxypulse.app.ui.theme.CosmicBg
import com.galaxypulse.app.ui.theme.CosmicSurface

/**
 * Fondo estático limpio de alto contraste (sin animaciones continuas ni parpadeos).
 */
@Composable
fun StaticGalaxyBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CosmicBg,
                        CosmicSurface,
                        CosmicBg
                    )
                )
            )
    )
}
