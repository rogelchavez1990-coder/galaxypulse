package com.galaxypulse.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.galaxypulse.app.data.model.BatteryTelemetry
import com.galaxypulse.app.data.model.CommunityImpactReport
import com.galaxypulse.app.data.model.FirmwareUpdateInfo
import com.galaxypulse.app.data.model.GalaxyModel
import com.galaxypulse.app.ui.components.GalaxyDeviceIcon
import com.galaxypulse.app.ui.components.StaggeredSpringEntrance
import com.galaxypulse.app.ui.components.bouncyClickable
import com.galaxypulse.app.ui.theme.CoralPulse
import com.galaxypulse.app.ui.theme.CosmicCard
import com.galaxypulse.app.ui.theme.ElectricViolet
import com.galaxypulse.app.ui.theme.EmeraldNeon
import com.galaxypulse.app.ui.theme.NeonCyan
import com.galaxypulse.app.ui.theme.SolarAmber
import com.galaxypulse.app.ui.theme.TextPrimary
import com.galaxypulse.app.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    model: GalaxyModel,
    csc: String,
    firmware: FirmwareUpdateInfo?,
    isChecking: Boolean,
    battery: BatteryTelemetry,
    community: CommunityImpactReport?,
    onRefresh: () -> Unit,
    onTestNotification: () -> Unit,
    onOpenShizukuTab: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 52.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            StaggeredSpringEntrance(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("GalaxyPulse", style = MaterialTheme.typography.displaySmall, color = TextPrimary)
                        Text(
                            "Monitor OTA • Shizuku • Comunidad",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricViolet, CoralPulse)))
                            .bouncyClickable { onRefresh() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isChecking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Buscar OTA", tint = Color.White)
                        }
                    }
                }
            }
        }

        // Tarjeta Hero del Samsung Galaxy detectado/seleccionado
        item {
            StaggeredSpringEntrance(index = 1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(model.accentColorHex).copy(alpha = 0.35f),
                                    CosmicCard,
                                    Color(model.secondaryColorHex).copy(alpha = 0.28f)
                                )
                            )
                        )
                        .border(1.2.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(28.dp))
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GalaxyDeviceIcon(model = model, size = 94.dp)
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(NeonCyan.copy(alpha = 0.2f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    "${model.modelCode} • CSC $csc",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCyan
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(model.marketingName, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                            Text(
                                "${model.chipset} • ${model.batteryMah} mAh",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Estado de Actualización OTA + Cambios
        item {
            StaggeredSpringEntrance(index = 2) {
                val available = firmware?.updateAvailable == true
                val statusColor = if (available) EmeraldNeon else NeonCyan

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(CosmicCard.copy(alpha = 0.92f))
                        .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(26.dp))
                        .animateContentSize(spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = statusColor)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (available) "¡Actualización Disponible!" else "Tu Galaxy está al día",
                                style = MaterialTheme.typography.titleMedium,
                                color = statusColor
                            )
                            Text(
                                firmware?.let { "${it.latestBuild} • ${it.oneUiVersion} (${it.androidVersion})" }
                                    ?: "Consultando servidor FOTA Samsung...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }

                    firmware?.testBuild?.let { test ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(SolarAmber.copy(alpha = 0.14f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                "Build de prueba detectada en servidor: $test",
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarAmber
                            )
                        }
                    }

                    Text("Cambios principales", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    (firmware?.changelogHighlights ?: emptyList()).forEach { change ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("✦", color = CoralPulse, fontWeight = FontWeight.Bold)
                            Text(change, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.horizontalGradient(listOf(ElectricViolet, CoralPulse)))
                                .bouncyClickable { onTestNotification() }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.NotificationsActive, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Probar Alerta", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(NeonCyan.copy(alpha = 0.18f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                .bouncyClickable {
                                    firmware?.officialDocUrl?.let { url ->
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.OpenInNew, null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Changelog Oficial", color = NeonCyan, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Tarjetas rápidas: Batería en vivo + Shizuku + Consenso comunitario
        item {
            StaggeredSpringEntrance(index = 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(CosmicCard)
                            .bouncyClickable { onOpenShizukuTab() }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Security, null, tint = EmeraldNeon)
                        Text("Batería y Shizuku", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "${battery.levelPercent}% • ${"%.1f".format(battery.temperatureC)}°C",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldNeon
                        )
                        Text("Ver datos ocultos →", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(CosmicCard)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = SolarAmber)
                        Text("Impacto en Foros", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "${community?.overallScore ?: 88}/100 positivo",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SolarAmber
                        )
                        Text("Reddit • XDA • Members", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    }
                }
            }
        }
    }
}
