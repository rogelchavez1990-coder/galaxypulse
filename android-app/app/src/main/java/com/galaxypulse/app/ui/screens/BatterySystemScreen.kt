package com.galaxypulse.app.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.galaxypulse.app.data.model.BatteryTelemetry
import com.galaxypulse.app.data.model.ShizukuHiddenInfo
import com.galaxypulse.app.data.model.ShizukuStatus
import com.galaxypulse.app.data.model.SystemBasicInfo
import com.galaxypulse.app.ui.components.FluidBezierChart
import com.galaxypulse.app.ui.components.LiquidBatteryGauge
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
fun BatterySystemScreen(
    battery: BatteryTelemetry,
    system: SystemBasicInfo,
    shizuku: ShizukuHiddenInfo,
    onRequestShizuku: () -> Unit,
    onScanShizuku: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 52.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            StaggeredSpringEntrance(index = 0) {
                Text("Batería, Sistema y Shizuku", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text(
                    "Telemetría fluida en tiempo real + diagnóstico oculto UID 2000",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan
                )
            }
        }

        // Medidor Líquido + Métricas eléctricas en vivo
        item {
            StaggeredSpringEntrance(index = 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(CosmicCard)
                        .border(1.dp, NeonCyan.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidBatteryGauge(
                        levelPercent = battery.levelPercent,
                        isCharging = battery.isCharging,
                        temperatureC = battery.temperatureC,
                        size = 152.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricLine("Fuente", battery.chargeSource, NeonCyan)
                        MetricLine("Voltaje", "${battery.voltageMv} mV", SolarAmber)
                        MetricLine("Corriente", "${battery.currentMa} mA", CoralPulse)
                        MetricLine("Potencia", "${"%.1f".format(battery.powerWatts)} W", EmeraldNeon)
                        MetricLine("Salud API", battery.healthLabel, TextPrimary)
                    }
                }
            }
        }

        // Gráficos Bézier en vivo
        item {
            StaggeredSpringEntrance(index = 2) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(CosmicCard)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bolt, null, tint = SolarAmber)
                        Spacer(Modifier.width(8.dp))
                        Text("Curva de Temperatura (°C) en Vivo", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    FluidBezierChart(
                        points = battery.tempHistory.ifEmpty { listOf(31.2f, 31.4f, 31.8f, 31.5f, 32.0f) },
                        lineColor = CoralPulse,
                        fillColor = CoralPulse
                    )
                }
            }
        }

        // Panel Avanzado de Shizuku (Información Oculta del Dispositivo)
        item {
            StaggeredSpringEntrance(index = 3) {
                val granted = shizuku.status == ShizukuStatus.GRANTED
                val borderBrush = Brush.linearGradient(
                    if (granted) listOf(EmeraldNeon, NeonCyan) else listOf(ElectricViolet, CoralPulse)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(CosmicCard)
                        .border(1.5.dp, borderBrush, RoundedCornerShape(26.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (granted) Icons.Rounded.VerifiedUser else Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = if (granted) EmeraldNeon else CoralPulse
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Diagnóstico Profundo Shizuku",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                when (shizuku.status) {
                                    ShizukuStatus.GRANTED -> "Conectado • Privilegios UID ${shizuku.executionUid}"
                                    ShizukuStatus.PERMISSION_REQUIRED -> "Shizuku activo • Toca para conceder permiso"
                                    ShizukuStatus.NOT_RUNNING -> "Inicia el servicio Shizuku vía Depuración Inalámbrica"
                                    ShizukuStatus.NOT_INSTALLED -> "Instala Shizuku para desbloquear datos ocultos"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (granted) EmeraldNeon else SolarAmber
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (granted) listOf(EmeraldNeon, NeonCyan) else listOf(ElectricViolet, CoralPulse)
                                )
                            )
                            .bouncyClickable {
                                if (granted) onScanShizuku() else onRequestShizuku()
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (granted) "Extraer Toda la Información Oculta" else "Conceder Permiso a Shizuku",
                            color = if (granted) Color(0xFF090616) else Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    HiddenSpecRow("Ciclos de Batería (sysfs)", shizuku.batteryCycleCount)
                    HiddenSpecRow("Salud Real Batería (fg_asoc)", shizuku.batteryRealHealthAsoc)
                    HiddenSpecRow("Capacidad Actual / Diseño", "${shizuku.batteryChargeFullMah} / ${shizuku.batteryDesignCapacityMah}")
                    HiddenSpecRow("Samsung Knox Warranty Bit", shizuku.knoxWarrantyBit)
                    HiddenSpecRow("CSC Activo / OMC", "${shizuku.activeCsc} / ${shizuku.omcSalesCode}")
                    HiddenSpecRow("Bootloader / PDA", "${shizuku.bootloaderVersion} • ${shizuku.pdaBuild}")
                    HiddenSpecRow("Changelist Compilación", shizuku.changelist)
                    HiddenSpecRow("Estado Desbloqueo OEM", shizuku.oemUnlockStatus)
                    HiddenSpecRow("Memoria UFS / SoC", shizuku.ufsStorageModel)
                    HiddenSpecRow("Refresco LTPO (SurfaceFlinger)", shizuku.activeRefreshRate)
                    HiddenSpecRow("Zonas Térmicas (ThermalService)", shizuku.thermalZonesSummary)
                    HiddenSpecRow("Wakelocks Activos", shizuku.topWakelocks)
                }
            }
        }

        // Resumen del Hardware y Sistema estándar
        item {
            StaggeredSpringEntrance(index = 4) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(CosmicCard)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Memory, null, tint = NeonCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Información Detallada del Sistema", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    HiddenSpecRow("Modelo / Código", "${system.manufacturer} ${system.model} (${system.deviceCode})")
                    HiddenSpecRow("Android / API", "Android ${system.androidVersion} (SDK ${system.sdkInt})")
                    HiddenSpecRow("Parche de Seguridad", system.securityPatch)
                    HiddenSpecRow("Compilación (Build)", system.buildDisplay)
                    HiddenSpecRow("Procesador (SoC)", system.hardwareSoc)
                    HiddenSpecRow("RAM en Uso", "${"%.2f".format(system.ramUsedGb)} GB / ${"%.2f".format(system.ramTotalGb)} GB")
                }
            }
        }
    }
}

@Composable
private fun MetricLine(label: String, value: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.titleMedium, color = color)
    }
}

@Composable
private fun HiddenSpecRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = NeonCyan)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    }
}
