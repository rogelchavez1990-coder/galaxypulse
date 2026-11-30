package com.galaxypulse.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.app.data.catalog.GalaxyCatalogRepository
import com.galaxypulse.app.data.model.BatteryTelemetry
import com.galaxypulse.app.data.model.CommunityImpactReport
import com.galaxypulse.app.data.model.FirmwareUpdateInfo
import com.galaxypulse.app.data.model.GalaxyModel
import com.galaxypulse.app.data.model.ShizukuHiddenInfo
import com.galaxypulse.app.data.model.ShizukuStatus
import com.galaxypulse.app.ui.components.GalaxyDeviceIcon
import com.galaxypulse.app.ui.theme.CosmicCard
import com.galaxypulse.app.ui.theme.CosmicCardElevated
import com.galaxypulse.app.ui.theme.DividerGlow
import com.galaxypulse.app.ui.theme.EmeraldNeon
import com.galaxypulse.app.ui.theme.NeonCyan
import com.galaxypulse.app.ui.theme.SamsungBlue
import com.galaxypulse.app.ui.theme.SolarAmber
import com.galaxypulse.app.ui.theme.TextPrimary
import com.galaxypulse.app.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    model: GalaxyModel,
    detectedModel: GalaxyModel,
    csc: String,
    firmware: FirmwareUpdateInfo?,
    isChecking: Boolean,
    battery: BatteryTelemetry,
    shizuku: ShizukuHiddenInfo,
    community: CommunityImpactReport?,
    onRefresh: () -> Unit,
    onSelectCsc: (String) -> Unit,
    onResetDetectedDevice: () -> Unit,
    onTestNotification: () -> Unit,
    onOpenShizukuTab: () -> Unit,
    onOpenCatalogTab: () -> Unit,
    onOpenCommunityTab: () -> Unit
) {
    val context = LocalContext.current
    var showCscDialog by remember { mutableStateOf(false) }

    if (showCscDialog) {
        var customCsc by remember(csc) { mutableStateOf(csc) }
        AlertDialog(
            onDismissRequest = { showCscDialog = false },
            containerColor = CosmicCardElevated,
            title = { Text("Seleccionar CSC / Región", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = customCsc,
                        onValueChange = { customCsc = it.uppercase().take(5) },
                        label = { Text("Código CSC (ej. EUX, MXO, TPA)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GalaxyCatalogRepository.popularCscs.forEach { (code, region) ->
                            FilterChip(
                                selected = customCsc == code,
                                onClick = {
                                    customCsc = code
                                    onSelectCsc(code)
                                    showCscDialog = false
                                },
                                label = { Text("$code · $region", fontSize = 11.sp, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SamsungBlue.copy(alpha = 0.25f),
                                    selectedLabelColor = TextPrimary
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (customCsc.length >= 3) onSelectCsc(customCsc)
                    showCscDialog = false
                }) {
                    Text("Aplicar", color = SamsungBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCscDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("GalaxyPulse", style = MaterialTheme.typography.displaySmall, color = TextPrimary)
                    Text(
                        "Monitor OTA Samsung • Shizuku • Comunidad",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SamsungBlue)
                        .clickable(enabled = !isChecking) { onRefresh() },
                    contentAlignment = Alignment.Center
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.2.dp
                        )
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Actualizar OTA", tint = Color.White)
                    }
                }
            }
        }

        // Tarjeta Hero del Galaxy seleccionado
        item {
            val isPhysical = model.modelCode.startsWith(
                GalaxyCatalogRepository.extractModelPrefix(
                    shizuku.detectedModelCode.ifBlank { detectedModel.modelCode }
                )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CosmicCard)
                    .border(1.dp, DividerGlow, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GalaxyDeviceIcon(model = model, size = 88.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SamsungBlue.copy(alpha = 0.18f))
                                    .clickable { showCscDialog = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${model.modelCode} • $csc",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonCyan,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.Edit, null, tint = NeonCyan, modifier = Modifier.size(12.dp))
                                }
                            }
                        }

                        Text(
                            text = model.marketingName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${model.chipset} • ${model.batteryMah} mAh • ${model.releaseYear}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isPhysical) EmeraldNeon.copy(alpha = 0.14f)
                                else CosmicCardElevated
                            )
                            .clickable { if (!isPhysical) onResetDetectedDevice() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Smartphone,
                                null,
                                tint = if (isPhysical) EmeraldNeon else TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isPhysical) "Dispositivo actual" else "Volver a mi Galaxy",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPhysical) EmeraldNeon else TextSecondary,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    TextButton(
                        onClick = onOpenCatalogTab,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Cambiar modelo →", color = SamsungBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Tarjeta de Firmware OTA
        item {
            val available = firmware?.updateAvailable == true
            val statusColor = when {
                firmware == null -> SamsungBlue
                available -> EmeraldNeon
                firmware.latestBuild.startsWith("No disponible") -> SolarAmber
                else -> NeonCyan
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CosmicCard)
                    .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = statusColor)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                firmware == null -> "Consultando servidor FOTA..."
                                available -> "Nueva actualización disponible"
                                firmware.latestBuild.startsWith("No disponible") -> "Sin respuesta FOTA para $csc"
                                else -> "Firmware actualizado"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = statusColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = firmware?.let { "${it.oneUiVersion} (${it.androidVersion}) • ${it.releaseDate}" }
                                ?: "Verificando versión oficial Samsung...",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                HorizontalDivider(color = DividerGlow)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Instalada / Base", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text(
                            text = firmware?.installedBuild ?: "-",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Última FOTA ($csc)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text(
                            text = firmware?.latestBuild ?: "-",
                            style = MaterialTheme.typography.bodyMedium,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                firmware?.testBuild?.let { test ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SolarAmber.copy(alpha = 0.14f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            "Build de prueba en servidor: $test",
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Resumen de cambios", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    (firmware?.changelogHighlights ?: emptyList()).forEach { change ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("•", color = SamsungBlue, fontWeight = FontWeight.Bold)
                            Text(change, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onTestNotification,
                        colors = ButtonDefaults.buttonColors(containerColor = SamsungBlue),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Probar alerta",
                            fontSize = 13.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            firmware?.officialDocUrl?.let { url ->
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.OpenInNew, null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Changelog",
                            color = NeonCyan,
                            fontSize = 13.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Tarjetas de acceso rápido
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(CosmicCard)
                        .border(1.dp, DividerGlow, RoundedCornerShape(18.dp))
                        .clickable { onOpenShizukuTab() }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Security, null, tint = EmeraldNeon, modifier = Modifier.size(22.dp))
                    Text(
                        "Batería y Shizuku",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${battery.levelPercent}% • ${"%.1f".format(battery.temperatureC)}°C",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldNeon,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        when (shizuku.status) {
                            ShizukuStatus.GRANTED -> "Shizuku UID ${shizuku.executionUid}"
                            ShizukuStatus.PERMISSION_REQUIRED -> "Permiso pendiente →"
                            ShizukuStatus.NOT_RUNNING -> "Shizuku inactivo →"
                            ShizukuStatus.NOT_INSTALLED -> "Instalar Shizuku →"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(CosmicCard)
                        .border(1.dp, DividerGlow, RoundedCornerShape(18.dp))
                        .clickable { onOpenCommunityTab() }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = SolarAmber, modifier = Modifier.size(22.dp))
                    Text(
                        "Impacto en Foros",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        community?.let { "${it.overallScore}/100 consenso" } ?: "Cargando...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SolarAmber,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        "Reddit • XDA • Members →",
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
