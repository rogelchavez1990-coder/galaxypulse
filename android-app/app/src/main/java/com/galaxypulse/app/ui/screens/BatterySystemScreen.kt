package com.galaxypulse.app.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.app.data.model.BatteryTelemetry
import com.galaxypulse.app.data.model.ShizukuActionLog
import com.galaxypulse.app.data.model.ShizukuHiddenInfo
import com.galaxypulse.app.data.model.ShizukuPackageInfo
import com.galaxypulse.app.data.model.ShizukuStatus
import com.galaxypulse.app.data.model.SystemBasicInfo
import com.galaxypulse.app.shizuku.PackageAction
import com.galaxypulse.app.shizuku.PackageFilter
import com.galaxypulse.app.shizuku.RefreshRatePreset
import com.galaxypulse.app.ui.components.BatteryRingGauge
import com.galaxypulse.app.ui.components.TelemetryLineChart
import com.galaxypulse.app.ui.theme.CosmicBg
import com.galaxypulse.app.ui.theme.CosmicCard
import com.galaxypulse.app.ui.theme.CosmicCardElevated
import com.galaxypulse.app.ui.theme.DividerGlow
import com.galaxypulse.app.ui.theme.EmeraldNeon
import com.galaxypulse.app.ui.theme.NeonCyan
import com.galaxypulse.app.ui.theme.CoralPulse
import com.galaxypulse.app.ui.theme.SamsungBlue
import com.galaxypulse.app.ui.theme.SolarAmber
import com.galaxypulse.app.ui.theme.TextPrimary
import com.galaxypulse.app.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatterySystemScreen(
    battery: BatteryTelemetry,
    system: SystemBasicInfo,
    shizuku: ShizukuHiddenInfo,
    packages: List<ShizukuPackageInfo>,
    actionLogs: List<ShizukuActionLog>,
    isLoadingPackages: Boolean,
    onRequestShizuku: () -> Unit,
    onOpenShizukuApp: () -> Unit,
    onScanShizuku: () -> Unit,
    onSyncModelToDashboard: () -> Unit,
    onSetAnimScale: (Float) -> Unit,
    onSetRefreshPreset: (RefreshRatePreset) -> Unit,
    onTrimCaches: () -> Unit,
    onTriggerDexopt: () -> Unit,
    onToggleDoze: (Boolean) -> Unit,
    onLoadPackages: (PackageFilter) -> Unit,
    onManagePackage: (String, PackageAction, PackageFilter) -> Unit,
    onRunCustomCommand: (String) -> Unit,
    onBuildShareReport: () -> String
) {
    val clipboard = LocalClipboardManager.current
    var shizukuSubTab by remember { mutableIntStateOf(0) }
    var chartMode by remember { mutableIntStateOf(0) }
    var packageFilter by remember { mutableStateOf(PackageFilter.SAMSUNG) }
    var pkgQuery by remember { mutableStateOf("") }
    var shellInput by remember { mutableStateOf("") }
    var copiedNotice by remember { mutableStateOf(false) }
    var pendingDisablePkg by remember { mutableStateOf<String?>(null) }

    val granted = shizuku.status == ShizukuStatus.GRANTED

    if (pendingDisablePkg != null) {
        val target = pendingDisablePkg!!
        AlertDialog(
            onDismissRequest = { pendingDisablePkg = null },
            containerColor = CosmicCardElevated,
            title = { Text("Deshabilitar paquete", color = TextPrimary) },
            text = {
                Text(
                    "¿Seguro que deseas deshabilitar \"$target\" para el usuario actual (pm disable-user --user 0)? Evita deshabilitar paquetes críticos del sistema.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onManagePackage(target, PackageAction.DISABLE_USER, packageFilter)
                    pendingDisablePkg = null
                }) {
                    Text("Deshabilitar", color = CoralPulse, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDisablePkg = null }) {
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
            Column {
                Text("Batería y Shizuku", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text(
                    "Telemetría en vivo + control privilegiado UID 2000",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
        }

        // 1. Medidor de batería compacto y sin solapamientos
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CosmicCard)
                    .border(1.dp, DividerGlow, RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BatteryRingGauge(
                    levelPercent = battery.levelPercent,
                    isCharging = battery.isCharging,
                    temperatureC = battery.temperatureC,
                    size = 114.dp
                )
                Spacer(Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactMetric("Fuente", battery.chargeSource, NeonCyan, Modifier.weight(1f))
                        CompactMetric("Potencia", "${"%.1f".format(battery.powerWatts)} W", EmeraldNeon, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactMetric("Voltaje", "${battery.voltageMv} mV", SolarAmber, Modifier.weight(1f))
                        CompactMetric("Corriente", "${battery.currentMa} mA", CoralPulse, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactMetric("Salud API", battery.healthLabel, TextPrimary, Modifier.weight(1f))
                        CompactMetric("Tipo", battery.technology, TextSecondary, Modifier.weight(1f))
                    }
                }
            }
        }

        // 2. Gráfico estático Temperatura / Corriente
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CosmicCard)
                    .border(1.dp, DividerGlow, RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Bolt, null, tint = SolarAmber, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (chartMode == 0) "Temperatura (°C)" else "Corriente (mA)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SmallTogglePill("°C", chartMode == 0) { chartMode = 0 }
                        SmallTogglePill("mA", chartMode == 1) { chartMode = 1 }
                    }
                }
                if (chartMode == 0) {
                    TelemetryLineChart(
                        points = battery.tempHistory.ifEmpty { listOf(battery.temperatureC, battery.temperatureC) },
                        unit = "°C",
                        lineColor = CoralPulse
                    )
                } else {
                    TelemetryLineChart(
                        points = battery.currentHistory.ifEmpty { listOf(0f, 0f) },
                        unit = "mA",
                        lineColor = NeonCyan
                    )
                }
            }
        }

        // 3. Cabecera de control profundo Shizuku
        item {
            val statusColor = when (shizuku.status) {
                ShizukuStatus.GRANTED -> EmeraldNeon
                ShizukuStatus.PERMISSION_REQUIRED -> SolarAmber
                else -> CoralPulse
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CosmicCard)
                    .border(1.2.dp, statusColor.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (granted) Icons.Rounded.VerifiedUser else Icons.Rounded.LockOpen,
                        contentDescription = null,
                        tint = statusColor
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Integración Profunda Shizuku", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            when (shizuku.status) {
                                ShizukuStatus.GRANTED -> "Conectado • ${shizuku.executionModeLabel}" +
                                    if (shizuku.lastScanTimestamp.isNotBlank()) " • ${shizuku.lastScanTimestamp}" else ""
                                ShizukuStatus.PERMISSION_REQUIRED -> "Servicio activo • Autoriza el acceso para leer hardware y Knox"
                                ShizukuStatus.NOT_RUNNING -> "Shizuku instalado pero detenido • Inícialo en su app"
                                ShizukuStatus.NOT_INSTALLED -> "Shizuku no instalado • Instálalo para habilitar UID 2000"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = statusColor
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            when (shizuku.status) {
                                ShizukuStatus.GRANTED -> onScanShizuku()
                                ShizukuStatus.PERMISSION_REQUIRED -> onRequestShizuku()
                                ShizukuStatus.NOT_RUNNING, ShizukuStatus.NOT_INSTALLED -> onOpenShizukuApp()
                            }
                        },
                        enabled = !shizuku.isScanning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (granted) EmeraldNeon else SamsungBlue,
                            contentColor = if (granted) Color(0xFF06120E) else Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (shizuku.isScanning) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF06120E))
                            Spacer(Modifier.width(8.dp))
                            Text("Escaneando...", maxLines = 1, softWrap = false)
                        } else {
                            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when (shizuku.status) {
                                    ShizukuStatus.GRANTED -> "Escanear todo"
                                    ShizukuStatus.PERMISSION_REQUIRED -> "Conceder permiso"
                                    ShizukuStatus.NOT_RUNNING -> "Abrir Shizuku"
                                    ShizukuStatus.NOT_INSTALLED -> "Obtener Shizuku"
                                },
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (granted) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(onBuildShareReport()))
                                copiedNotice = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                if (copiedNotice) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                                null,
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (copiedNotice) "Copiado" else "Copiar", color = NeonCyan, maxLines = 1)
                        }
                    }
                }

                if (granted && shizuku.detectedModelCode.isNotBlank()) {
                    OutlinedButton(
                        onClick = onSyncModelToDashboard,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Sync, null, tint = SamsungBlue, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Aplicar ${shizuku.detectedModelCode} (${shizuku.activeCsc}) al Monitor OTA",
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Subpestañas del Hub Shizuku
                val subTabs = listOf("Diagnóstico", "Herramientas", "Paquetes", "Consola")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subTabs.forEachIndexed { idx, label ->
                        val active = shizukuSubTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) SamsungBlue else CosmicCardElevated)
                                .clickable {
                                    shizukuSubTab = idx
                                    if (idx == 2 && packages.isEmpty() && granted) {
                                        onLoadPackages(packageFilter)
                                    }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else TextSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Contenido dinámico según subpestaña Shizuku
        when (shizukuSubTab) {
            0 -> {
                item {
                    SectionCard("Batería Profunda Samsung (Kernel / Sysfs)") {
                        HiddenSpecRow("Ciclos reales de carga", shizuku.batteryCycleCount)
                        HiddenSpecRow("Salud real (ASOC)", shizuku.batteryRealHealthAsoc)
                        HiddenSpecRow("Capacidad actual / diseño", "${shizuku.batteryChargeFullMah} / ${shizuku.batteryDesignCapacityMah}")
                        HiddenSpecRow("Protocolo de carga negociado", shizuku.chargingNegotiatedType)
                        HiddenSpecRow("Temperatura sensor kernel", shizuku.batterySysfsTemp)
                    }
                }
                item {
                    SectionCard("Firmware, CSC / OMC y Knox") {
                        HiddenSpecRow("Versión One UI (código)", shizuku.oneUiCodeVersion)
                        HiddenSpecRow("CSC Activo / OMC / País", "${shizuku.activeCsc} / ${shizuku.omcSalesCode} / ${shizuku.countryIso}")
                        HiddenSpecRow("PDA / Changelist", "${shizuku.pdaBuild} • CL ${shizuku.changelist}")
                        HiddenSpecRow("Bootloader / Módem", "${shizuku.bootloaderVersion}\n${shizuku.basebandModem}")
                        HiddenSpecRow("Samsung Knox Warranty Bit", shizuku.knoxWarrantyBit)
                        HiddenSpecRow("Boot verificado / Lock / OEM", "${shizuku.verifiedBootState} • ${shizuku.bootloaderLockState} • OEM: ${shizuku.oemUnlockStatus}")
                        HiddenSpecRow("SELinux / Slot / Parche Vendor", "${shizuku.selinuxMode} • ${shizuku.abSlotSuffix} • ${shizuku.securityPatchVendor}")
                    }
                }
                item {
                    SectionCard("Hardware, CPU/GPU, Pantalla y Energía") {
                        HiddenSpecRow("Clusters CPU (cur / máx / gob)", shizuku.cpuClustersSummary)
                        HiddenSpecRow("GPU y reloj", shizuku.gpuStatusSummary)
                        HiddenSpecRow("Almacenamiento UFS / Chip", shizuku.ufsStorageModel)
                        HiddenSpecRow("Partición /data", shizuku.dataPartitionUsage)
                        HiddenSpecRow("Memoria libre y zRAM", shizuku.zramSwapSummary)
                        HiddenSpecRow("Resolución / Densidad", shizuku.displayResolutionDensity)
                        HiddenSpecRow("Refresco LTPO (Display)", shizuku.activeRefreshRate)
                        HiddenSpecRow("Escalas de animación sistema", shizuku.animationScalesSummary)
                        HiddenSpecRow("Zonas térmicas", shizuku.thermalZonesSummary)
                        HiddenSpecRow("Estado Doze", shizuku.dozeStateSummary)
                        HiddenSpecRow("Wakelocks activos", shizuku.topWakelocks)
                    }
                }
                item {
                    SectionCard("Información del Sistema (API Android)", Icons.Rounded.Memory) {
                        HiddenSpecRow("Dispositivo", "${system.manufacturer} ${system.model} (${system.deviceCode})")
                        HiddenSpecRow("Android / API", "Android ${system.androidVersion} (SDK ${system.sdkInt})")
                        HiddenSpecRow("Parche de seguridad", system.securityPatch)
                        HiddenSpecRow("Compilación (Build.DISPLAY)", system.buildDisplay)
                        HiddenSpecRow("Procesador (SoC)", system.hardwareSoc)
                        HiddenSpecRow("RAM en uso", "${"%.2f".format(system.ramUsedGb)} GB / ${"%.2f".format(system.ramTotalGb)} GB")
                    }
                }
            }

            1 -> {
                item {
                    SectionCard("Ajustes de Animaciones y Pantalla (UID 2000)", Icons.Rounded.Tune) {
                        Text(
                            "Actual: ${shizuku.animationScalesSummary}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ToolActionChip("0x Sin anim.", granted, Modifier.weight(1f)) { onSetAnimScale(0f) }
                            ToolActionChip("0.5x Rápido", granted, Modifier.weight(1f)) { onSetAnimScale(0.5f) }
                            ToolActionChip("1.0x Normal", granted, Modifier.weight(1f)) { onSetAnimScale(1.0f) }
                        }

                        HorizontalDivider(color = DividerGlow)
                        Text(
                            "Tasa de refresco actual: ${shizuku.activeRefreshRate}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RefreshRatePreset.entries.forEach { preset ->
                                ToolActionChip(preset.label, granted) { onSetRefreshPreset(preset) }
                            }
                        }

                        HorizontalDivider(color = DividerGlow)
                        Text("Optimización One UI y Energía", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ToolActionChip("Limpiar caché", granted) { onTrimCaches() }
                            ToolActionChip("Optimizar ART", granted) { onTriggerDexopt() }
                            ToolActionChip("Forzar Doze", granted) { onToggleDoze(true) }
                            ToolActionChip("Doze Auto", granted) { onToggleDoze(false) }
                        }
                    }
                }
                if (actionLogs.isNotEmpty()) {
                    item {
                        SectionCard("Registro de acciones Shizuku") {
                            actionLogs.take(5).forEach { log ->
                                ActionLogCard(log)
                            }
                        }
                    }
                }
            }

            2 -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(CosmicCard)
                            .border(1.dp, DividerGlow, RoundedCornerShape(20.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PackageFilter.entries.forEach { f ->
                                FilterChip(
                                    selected = packageFilter == f,
                                    onClick = {
                                        packageFilter = f
                                        if (granted) onLoadPackages(f)
                                    },
                                    label = { Text(f.label, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SamsungBlue.copy(alpha = 0.25f),
                                        selectedLabelColor = TextPrimary
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = pkgQuery,
                            onValueChange = { pkgQuery = it },
                            placeholder = { Text("Filtrar paquete (ej. bixby, game, camera)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = { onLoadPackages(packageFilter) },
                            enabled = granted && !isLoadingPackages,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = SamsungBlue)
                        ) {
                            if (isLoadingPackages) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(Modifier.width(8.dp))
                                Text("Listando paquetes...")
                            } else {
                                Text("Cargar paquetes (${packageFilter.label})")
                            }
                        }
                    }
                }

                val shownPackages = packages.filter {
                    pkgQuery.isBlank() || it.packageName.contains(pkgQuery, ignoreCase = true)
                }

                items(shownPackages, key = { it.packageName }) { pkg ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CosmicCard)
                            .border(1.dp, DividerGlow, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pkg.packageName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (pkg.isEnabled) EmeraldNeon.copy(alpha = 0.16f)
                                        else CoralPulse.copy(alpha = 0.16f)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (pkg.isEnabled) "Activa" else "Deshab.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (pkg.isEnabled) EmeraldNeon else CoralPulse
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ToolActionChip("Detener", granted, Modifier.weight(1f)) {
                                onManagePackage(pkg.packageName, PackageAction.FORCE_STOP, packageFilter)
                            }
                            ToolActionChip("ART", granted, Modifier.weight(1f)) {
                                onManagePackage(pkg.packageName, PackageAction.COMPILE_SPEED_PROFILE, packageFilter)
                            }
                            if (pkg.isEnabled) {
                                ToolActionChip("Deshab.", granted, Modifier.weight(1f)) {
                                    pendingDisablePkg = pkg.packageName
                                }
                            } else {
                                ToolActionChip("Habilitar", granted, Modifier.weight(1f)) {
                                    onManagePackage(pkg.packageName, PackageAction.ENABLE, packageFilter)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    SectionCard("Consola Shell Shizuku (UID ${shizuku.executionUid})", Icons.Rounded.Terminal) {
                        val quickCommands = listOf(
                            "dumpsys battery",
                            "getprop | grep -i csc",
                            "dumpsys display | grep -E 'fps|Mode'",
                            "pm list users",
                            "uname -a"
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickCommands.forEach { cmd ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CosmicCardElevated)
                                        .border(1.dp, DividerGlow, RoundedCornerShape(8.dp))
                                        .clickable(enabled = granted) {
                                            shellInput = cmd
                                            onRunCustomCommand(cmd)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(cmd, fontSize = 11.5.sp, fontFamily = FontFamily.Monospace, color = NeonCyan)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = shellInput,
                                onValueChange = { shellInput = it },
                                placeholder = { Text("Comando shell (ej. getprop ro.build.PDA)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onRunCustomCommand(shellInput) },
                                enabled = granted && shellInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = SamsungBlue),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Ejecutar")
                            }
                        }

                        if (actionLogs.isEmpty()) {
                            Text(
                                "Ejecuta un comando rápido o escribe uno personalizado para ver la salida aquí.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        } else {
                            actionLogs.take(8).forEach { log ->
                                ActionLogCard(log)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactMetric(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary, maxLines = 1)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SmallTogglePill(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) SamsungBlue else CosmicCardElevated)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = if (active) Color.White else TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CosmicCard)
            .border(1.dp, DividerGlow, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        content()
    }
}

@Composable
private fun HiddenSpecRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CosmicBg.copy(alpha = 0.65f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = NeonCyan)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    }
}

@Composable
private fun ToolActionChip(
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) CosmicCardElevated else CosmicBg.copy(alpha = 0.4f))
            .border(1.dp, if (enabled) SamsungBlue.copy(alpha = 0.45f) else DividerGlow, RoundedCornerShape(10.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 10.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (enabled) TextPrimary else TextSecondary.copy(alpha = 0.5f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActionLogCard(log: ShizukuActionLog) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CosmicBg)
            .border(
                1.dp,
                (if (log.success) EmeraldNeon else CoralPulse).copy(alpha = 0.4f),
                RoundedCornerShape(10.dp)
            )
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                log.title,
                style = MaterialTheme.typography.labelMedium,
                color = if (log.success) EmeraldNeon else CoralPulse,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(log.timestamp, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        }
        Text(
            text = log.output,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.5.sp,
            lineHeight = 16.sp,
            color = TextPrimary
        )
    }
}
