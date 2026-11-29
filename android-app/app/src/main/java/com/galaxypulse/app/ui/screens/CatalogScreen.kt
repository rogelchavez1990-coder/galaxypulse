package com.galaxypulse.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.galaxypulse.app.data.catalog.GalaxyCatalogRepository
import com.galaxypulse.app.data.model.GalaxyModel
import com.galaxypulse.app.data.model.GalaxySeries
import com.galaxypulse.app.ui.components.GalaxyDeviceIcon
import com.galaxypulse.app.ui.components.StaggeredSpringEntrance
import com.galaxypulse.app.ui.components.bouncyClickable
import com.galaxypulse.app.ui.theme.CoralPulse
import com.galaxypulse.app.ui.theme.CosmicCard
import com.galaxypulse.app.ui.theme.ElectricViolet
import com.galaxypulse.app.ui.theme.EmeraldNeon
import com.galaxypulse.app.ui.theme.NeonCyan
import com.galaxypulse.app.ui.theme.TextPrimary
import com.galaxypulse.app.ui.theme.TextSecondary

@Composable
fun CatalogScreen(
    selectedModel: GalaxyModel,
    onSelectModel: (GalaxyModel) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var activeSeries by remember { mutableStateOf(GalaxySeries.ALL) }

    val filtered = remember(query, activeSeries) {
        GalaxyCatalogRepository.allModels.filter { item ->
            val matchSeries = activeSeries == GalaxySeries.ALL || item.series == activeSeries
            val matchQuery = query.isBlank() ||
                item.marketingName.contains(query, ignoreCase = true) ||
                item.modelCode.contains(query, ignoreCase = true)
            matchSeries && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 52.dp, start = 18.dp, end = 18.dp)
    ) {
        Text("Catálogo Samsung Galaxy", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        Text(
            "Toca cualquier modelo para ver sus actualizaciones y reseñas",
            style = MaterialTheme.typography.labelMedium,
            color = NeonCyan
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Buscar Galaxy S25 Ultra, SM-S938B...", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = NeonCyan) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = ElectricViolet.copy(alpha = 0.4f),
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GalaxySeries.entries.forEach { series ->
                val active = series == activeSeries
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (active) Brush.horizontalGradient(listOf(ElectricViolet, CoralPulse))
                            else Brush.horizontalGradient(listOf(CosmicCard, CosmicCard))
                        )
                        .bouncyClickable { activeSeries = series }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        series.label,
                        color = if (active) Color.White else TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = 110.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(filtered, key = { _, m -> m.modelCode }) { index, model ->
                val isSelected = model.modelCode == selectedModel.modelCode
                StaggeredSpringEntrance(index = index % 8) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(CosmicCard)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) EmeraldNeon else Color.White.copy(alpha = 0.10f),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .bouncyClickable { onSelectModel(model) }
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GalaxyDeviceIcon(model = model, size = 86.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            model.marketingName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${model.modelCode} • ${model.latestKnownOneUi}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) EmeraldNeon else NeonCyan
                        )
                    }
                }
            }
        }
    }
}
