package com.galaxypulse.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.app.data.catalog.GalaxyCatalogRepository
import com.galaxypulse.app.data.model.GalaxyModel
import com.galaxypulse.app.data.model.GalaxySeries
import com.galaxypulse.app.ui.components.GalaxyDeviceIcon
import com.galaxypulse.app.ui.theme.CosmicCard
import com.galaxypulse.app.ui.theme.CosmicCardElevated
import com.galaxypulse.app.ui.theme.DividerGlow
import com.galaxypulse.app.ui.theme.EmeraldNeon
import com.galaxypulse.app.ui.theme.NeonCyan
import com.galaxypulse.app.ui.theme.SamsungBlue
import com.galaxypulse.app.ui.theme.TextPrimary
import com.galaxypulse.app.ui.theme.TextSecondary

@Composable
fun CatalogScreen(
    selectedModel: GalaxyModel,
    detectedModel: GalaxyModel,
    onSelectModel: (GalaxyModel) -> Unit,
    onSelectDetected: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var activeSeries by remember { mutableStateOf(GalaxySeries.ALL) }

    val filtered = remember(query, activeSeries) {
        GalaxyCatalogRepository.allModels.filter { item ->
            val matchSeries = activeSeries == GalaxySeries.ALL || item.series == activeSeries
            val matchQuery = query.isBlank() ||
                item.marketingName.contains(query, ignoreCase = true) ||
                item.modelCode.contains(query, ignoreCase = true) ||
                item.chipset.contains(query, ignoreCase = true) ||
                item.releaseYear.toString().contains(query.trim())
            matchSeries && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Catálogo Samsung Galaxy", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text(
                    "${filtered.size} de ${GalaxyCatalogRepository.allModels.size} modelos disponibles",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CosmicCardElevated)
                    .border(1.dp, EmeraldNeon.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .clickable { onSelectDetected() }
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Smartphone, null, tint = EmeraldNeon, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Mi Galaxy", color = EmeraldNeon, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Buscar modelo, SM-S938B, Snapdragon, 2024...", color = TextSecondary, maxLines = 1) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = NeonCyan) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SamsungBlue,
                unfocusedBorderColor = DividerGlow,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedContainerColor = CosmicCard,
                unfocusedContainerColor = CosmicCard
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(GalaxySeries.entries) { series ->
                val active = series == activeSeries
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (active) SamsungBlue else CosmicCard)
                        .border(1.dp, if (active) SamsungBlue else DividerGlow, RoundedCornerShape(50))
                        .clickable { activeSeries = series }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        series.label,
                        color = if (active) Color.White else TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "No se encontraron modelos con \"$query\".",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.modelCode }) { model ->
                    val isSelected = GalaxyCatalogRepository.extractModelPrefix(model.modelCode) ==
                        GalaxyCatalogRepository.extractModelPrefix(selectedModel.modelCode)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(CosmicCard)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) EmeraldNeon else DividerGlow,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onSelectModel(model) }
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GalaxyDeviceIcon(model = model, size = 84.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = model.marketingName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            minLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${model.modelCode} • ${model.releaseYear}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) EmeraldNeon else NeonCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${model.latestKnownOneUi} • ${model.batteryMah} mAh",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
