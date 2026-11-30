package com.galaxypulse.app.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.net.Uri
import android.os.IBinder
import com.galaxypulse.app.BuildConfig
import com.galaxypulse.app.data.model.ShizukuActionLog
import com.galaxypulse.app.data.model.ShizukuHiddenInfo
import com.galaxypulse.app.data.model.ShizukuPackageInfo
import com.galaxypulse.app.data.model.ShizukuStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class RefreshRatePreset(val label: String) {
    ADAPTIVE_120("Adaptativo 120Hz"),
    FIXED_MAX("Fijo Máximo"),
    STANDARD_60("Estándar 60Hz")
}

enum class PackageFilter(val label: String) {
    SAMSUNG("Samsung"),
    THIRD_PARTY("Usuario"),
    DISABLED("Deshabilitadas")
}

enum class PackageAction {
    FORCE_STOP,
    COMPILE_SPEED_PROFILE,
    DISABLE_USER,
    ENABLE
}

class ShizukuDiagnosticsManager(
    private val context: Context,
    private val onPermissionGrantedCallback: (() -> Unit)? = null
) {

    companion object {
        const val SHIZUKU_PERMISSION_REQUEST_CODE = 10042
        const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
        const val SHIZUKU_DOWNLOAD_URL = "https://github.com/RikkaApps/Shizuku/releases"
    }

    private val _hiddenInfo = MutableStateFlow(ShizukuHiddenInfo())
    val hiddenInfo: StateFlow<ShizukuHiddenInfo> = _hiddenInfo.asStateFlow()

    private val _packages = MutableStateFlow<List<ShizukuPackageInfo>>(emptyList())
    val packages: StateFlow<List<ShizukuPackageInfo>> = _packages.asStateFlow()

    private val _actionLogs = MutableStateFlow<List<ShizukuActionLog>>(emptyList())
    val actionLogs: StateFlow<List<ShizukuActionLog>> = _actionLogs.asStateFlow()

    private val bindMutex = Mutex()
    @Volatile
    private var shellService: IShellService? = null
    @Volatile
    private var pendingBindDeferred: CompletableDeferred<IShellService?>? = null

    private val userServiceArgs = Shizuku.UserServiceArgs(
        ComponentName(BuildConfig.APPLICATION_ID, ShizukuUserService::class.java.name)
    )
        .daemon(false)
        .processNameSuffix("galaxypulse_shizuku")
        .debuggable(BuildConfig.DEBUG)
        .version(BuildConfig.VERSION_CODE)

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val iface = IShellService.Stub.asInterface(service)
            shellService = iface
            pendingBindDeferred?.complete(iface)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            shellService = null
            pendingBindDeferred?.complete(null)
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        val status = refreshStatus()
        if (status == ShizukuStatus.GRANTED) {
            onPermissionGrantedCallback?.invoke()
        }
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shellService = null
        pendingBindDeferred?.complete(null)
        _hiddenInfo.value = _hiddenInfo.value.copy(
            status = ShizukuStatus.NOT_RUNNING,
            isScanning = false,
            executionModeLabel = "Servicio Shizuku detenido"
        )
    }

    private val permissionResultListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == SHIZUKU_PERMISSION_REQUEST_CODE) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                _hiddenInfo.value = _hiddenInfo.value.copy(status = ShizukuStatus.GRANTED)
                bindUserServiceNonBlocking()
                onPermissionGrantedCallback?.invoke()
            } else {
                _hiddenInfo.value = _hiddenInfo.value.copy(status = ShizukuStatus.PERMISSION_REQUIRED)
            }
        }
    }

    fun registerListeners() {
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionResultListener)
        refreshStatus()
    }

    fun unregisterListeners() {
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(permissionResultListener)
        try {
            Shizuku.unbindUserService(userServiceArgs, serviceConnection, true)
        } catch (_: Exception) {
        }
    }

    fun isShizukuInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openOrInstallShizuku() {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE)
        val intent = (launchIntent ?: Intent(Intent.ACTION_VIEW, Uri.parse(SHIZUKU_DOWNLOAD_URL))).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun refreshStatus(): ShizukuStatus {
        val status = when {
            !isShizukuInstalled() -> ShizukuStatus.NOT_INSTALLED
            !Shizuku.pingBinder() -> ShizukuStatus.NOT_RUNNING
            Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED -> ShizukuStatus.PERMISSION_REQUIRED
            else -> {
                bindUserServiceNonBlocking()
                ShizukuStatus.GRANTED
            }
        }
        _hiddenInfo.value = _hiddenInfo.value.copy(status = status)
        return status
    }

    fun requestPermission() {
        when (refreshStatus()) {
            ShizukuStatus.NOT_INSTALLED, ShizukuStatus.NOT_RUNNING -> openOrInstallShizuku()
            ShizukuStatus.PERMISSION_REQUIRED -> Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST_CODE)
            ShizukuStatus.GRANTED -> onPermissionGrantedCallback?.invoke()
        }
    }

    private fun bindUserServiceNonBlocking() {
        val alive = shellService?.asBinder()?.isBinderAlive == true
        if (!alive && Shizuku.pingBinder()) {
            runCatching { Shizuku.bindUserService(userServiceArgs, serviceConnection) }
        }
    }

    private suspend fun ensureShellService(): IShellService? = bindMutex.withLock {
        val current = shellService
        if (current != null && current.asBinder().isBinderAlive) {
            return@withLock current
        }
        if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            return@withLock null
        }

        val deferred = CompletableDeferred<IShellService?>()
        pendingBindDeferred = deferred
        try {
            Shizuku.bindUserService(userServiceArgs, serviceConnection)
            val bound = withTimeoutOrNull(5000L) { deferred.await() }
            return@withLock bound ?: shellService
        } catch (_: Exception) {
            return@withLock null
        } finally {
            if (pendingBindDeferred === deferred) {
                pendingBindDeferred = null
            }
        }
    }

    /**
     * Ejecuta una extracción completa por lotes de telemetría Samsung en una sola llamada Binder.
     */
    suspend fun collectHiddenDiagnostics(): ShizukuHiddenInfo = withContext(Dispatchers.IO) {
        val status = refreshStatus()
        if (status != ShizukuStatus.GRANTED) {
            return@withContext _hiddenInfo.value
        }

        _hiddenInfo.value = _hiddenInfo.value.copy(isScanning = true)
        val svc = ensureShellService()
        if (svc == null) {
            _hiddenInfo.value = _hiddenInfo.value.copy(
                isScanning = false,
                executionModeLabel = "No se pudo enlazar UserService (reintenta)"
            )
            return@withContext _hiddenInfo.value
        }

        val uid = runCatching { svc.uid }.getOrDefault(2000)
        val uidLabel = if (uid == 0) "Root (UID 0)" else "ADB Shell (UID $uid)"

        val batchScript = """
            echo "===GP:MODEL==="; getprop ro.product.vendor.model; getprop ro.product.model
            echo "===GP:MKT==="; getprop ro.product.vendor.marketname; getprop ro.product.system.marketname
            echo "===GP:ONEUI==="; getprop ro.build.version.oneui
            echo "===GP:CSC==="; getprop ro.csc.sales_code
            echo "===GP:OMC==="; getprop ro.csc.omcnw_code
            echo "===GP:COUNTRY==="; getprop ro.csc.countryiso_code
            echo "===GP:BL==="; getprop ro.boot.bootloader
            echo "===GP:PDA==="; getprop ro.build.PDA
            echo "===GP:MODEM==="; getprop gsm.version.baseband
            echo "===GP:CL==="; getprop ro.build.changelist
            echo "===GP:PATCH==="; getprop ro.vendor.build.security_patch; getprop ro.build.version.security_patch
            echo "===GP:SLOT==="; getprop ro.boot.slot_suffix
            echo "===GP:KNOX==="; getprop ro.boot.warranty_bit
            echo "===GP:VBOOT==="; getprop ro.boot.verifiedbootstate
            echo "===GP:LOCK==="; getprop ro.boot.flash.locked
            echo "===GP:OEM==="; getprop sys.oem_unlock_allowed
            echo "===GP:SELINUX==="; getenforce 2>/dev/null || true
            echo "===GP:BATT_CYCLE==="; cat /sys/class/power_supply/battery/batt_cycle 2>/dev/null || cat /sys/class/power_supply/battery/battery_cycle 2>/dev/null || true
            echo "===GP:BATT_ASOC==="; cat /sys/class/power_supply/battery/fg_asoc 2>/dev/null || true
            echo "===GP:BATT_FULL==="; cat /sys/class/power_supply/battery/fg_fullcapnom 2>/dev/null || cat /sys/class/power_supply/battery/batt_full_capacity 2>/dev/null || cat /sys/class/power_supply/battery/charge_full 2>/dev/null || true
            echo "===GP:BATT_DESIGN==="; cat /sys/class/power_supply/battery/charge_full_design 2>/dev/null || true
            echo "===GP:BATT_CHG==="; cat /sys/class/power_supply/battery/direct_charging_status 2>/dev/null || true; echo "|"; cat /sys/class/power_supply/battery/hv_charger_status 2>/dev/null || true
            echo "===GP:BATT_TEMP==="; cat /sys/class/power_supply/battery/temp 2>/dev/null || true
            echo "===GP:DUMPSYS_BATT==="; dumpsys battery 2>/dev/null | head -n 55
            echo "===GP:CPU==="; for p in /sys/devices/system/cpu/cpufreq/policy*; do [ -d "${'$'}p" ] && echo "${'$'}{p##*/}|${'$'}(cat "${'$'}p/scaling_cur_freq" 2>/dev/null)|${'$'}(cat "${'$'}p/scaling_max_freq" 2>/dev/null)|${'$'}(cat "${'$'}p/scaling_governor" 2>/dev/null)"; done
            echo "===GP:GPU==="; cat /sys/class/kgsl/kgsl-3d0/gpu_model 2>/dev/null || getprop ro.hardware.egl; cat /sys/class/kgsl/kgsl-3d0/gpuclk 2>/dev/null || true
            echo "===GP:UFS==="; tr -d '\0' < /sys/block/sda/device/vendor 2>/dev/null; echo " "; tr -d '\0' < /sys/block/sda/device/model 2>/dev/null; echo " "; getprop ro.hardware.chipname
            echo "===GP:DF_DATA==="; df -h /data 2>/dev/null | tail -n 1
            echo "===GP:MEMINFO==="; grep -E 'MemTotal|MemAvailable|SwapTotal|SwapFree' /proc/meminfo 2>/dev/null
            echo "===GP:DISPLAY_SET==="; wm size 2>/dev/null | head -n 1; wm density 2>/dev/null | head -n 1; settings get system min_refresh_rate 2>/dev/null; settings get system peak_refresh_rate 2>/dev/null; settings get system refresh_rate_mode 2>/dev/null
            echo "===GP:DISPLAY_FPS==="; dumpsys display 2>/dev/null | grep -E 'mActiveSfDisplayMode|fps=|RefreshRate' | head -n 6
            echo "===GP:ANIM==="; settings get global window_animation_scale 2>/dev/null; settings get global transition_animation_scale 2>/dev/null; settings get global animator_duration_scale 2>/dev/null
            echo "===GP:THERMAL==="; dumpsys thermalservice 2>/dev/null | grep -E 'Temperature\{' | head -n 12
            echo "===GP:DOZE==="; dumpsys deviceidle get deep 2>/dev/null; dumpsys deviceidle get light 2>/dev/null
            echo "===GP:WAKELOCKS==="; dumpsys power 2>/dev/null | grep -E 'Wake Locks: size=|PARTIAL_WAKE_LOCK|FULL_WAKE_LOCK' | head -n 6
        """.trimIndent()

        val rawOut = runCatching { svc.runCommand(batchScript) }.getOrDefault("")
        val map = ShizukuDiagnosticParsers.parseBatchedSections(rawOut)

        val dumpsysBatt = map["DUMPSYS_BATT"].orEmpty()
        val detectedModel = map["MODEL"].orEmpty().lines().firstOrNull { it.isNotBlank() }.orEmpty().trim()
        val detectedMkt = map["MKT"].orEmpty().lines().firstOrNull { it.isNotBlank() }.orEmpty().trim()
        val csc = map["CSC"].orEmpty().ifBlank { "No disponible" }
        val omc = map["OMC"].orEmpty().ifBlank { "No disponible" }
        val country = map["COUNTRY"].orEmpty().ifBlank { "N/D" }
        val patch = map["PATCH"].orEmpty().lines().firstOrNull { it.isNotBlank() }.orEmpty().ifBlank { "No disponible" }
        val slot = map["SLOT"].orEmpty().ifBlank { "Único (Sin A/B)" }
        val flashLocked = when (map["LOCK"]?.trim()) {
            "1" -> "Bloqueado (Oficial)"
            "0" -> "Desbloqueado"
            else -> map["LOCK"].orEmpty().ifBlank { "No expuesto" }
        }
        val oemUnlock = when (map["OEM"]?.trim()) {
            "1" -> "Habilitado"
            "0" -> "Bloqueado (Seguro)"
            else -> "No expuesto"
        }

        val chgLines = map["BATT_CHG"].orEmpty().split("|").map { it.trim() }
        val directChg = chgLines.getOrNull(0).orEmpty()
        val hvChg = chgLines.getOrNull(1).orEmpty()
        val chargeType = when {
            directChg == "1" || directChg == "3" -> "Super Fast Charging (PPS/Directo)"
            hvChg == "1" -> "Carga Rápida AFC / PD"
            else -> ShizukuDiagnosticParsers.extractKeyValue(dumpsysBatt, "mPlugType") ?: "Estándar"
        }

        val rawTemp = map["BATT_TEMP"].orEmpty().trim().toFloatOrNull()
        val battTemp = if (rawTemp != null) "${"%.1f".format(rawTemp / 10f)} °C (sensor kernel)" else "No disponible"

        val gpuLines = map["GPU"].orEmpty().lines().map { it.trim() }.filter { it.isNotBlank() }
        val gpuSummary = buildString {
            append(gpuLines.getOrNull(0) ?: "GPU Samsung")
            val freqHz = gpuLines.getOrNull(1)?.toLongOrNull()
            if (freqHz != null && freqHz > 1_000_000) {
                append(" • ${freqHz / 1_000_000} MHz")
            }
        }

        val ufsClean = map["UFS"].orEmpty().replace(Regex("\\s+"), " ").trim().ifBlank { "No disponible" }
        val dfParts = map["DF_DATA"].orEmpty().trim().split(Regex("\\s+"))
        val dataUsage = if (dfParts.size >= 5) {
            "Usado ${dfParts[2]} de ${dfParts[1]} (${dfParts[4]} • Libre ${dfParts[3]})"
        } else {
            map["DF_DATA"].orEmpty().ifBlank { "No disponible" }
        }

        val dispLines = map["DISPLAY_SET"].orEmpty().lines().map { it.trim() }
        val wmSize = dispLines.getOrNull(0).orEmpty().substringAfter(":").trim()
        val wmDensity = dispLines.getOrNull(1).orEmpty().substringAfter(":").trim()
        val resDensity = listOfNotNull(
            wmSize.takeIf { it.isNotBlank() },
            wmDensity.takeIf { it.isNotBlank() }?.let { "$it dpi" }
        ).joinToString(" • ").ifBlank { "No disponible" }

        val animLines = map["ANIM"].orEmpty().lines().map { it.trim().ifBlank { "1.0" } }
        val animSummary = "Ventana ${animLines.getOrNull(0) ?: "1.0"}x • Transición ${animLines.getOrNull(1) ?: "1.0"}x • Duración ${animLines.getOrNull(2) ?: "1.0"}x"

        val dozeLines = map["DOZE"].orEmpty().lines().map { it.trim() }.filter { it.isNotBlank() }
        val dozeSummary = if (dozeLines.isNotEmpty()) {
            "Deep: ${dozeLines.getOrNull(0) ?: "-"} • Light: ${dozeLines.getOrNull(1) ?: "-"}"
        } else {
            "No disponible"
        }

        val info = ShizukuHiddenInfo(
            status = ShizukuStatus.GRANTED,
            isScanning = false,
            executionUid = uid,
            executionModeLabel = uidLabel,
            detectedModelCode = detectedModel,
            detectedMarketName = detectedMkt,
            oneUiCodeVersion = ShizukuDiagnosticParsers.formatOneUiVersion(map["ONEUI"].orEmpty()),
            activeCsc = csc,
            omcSalesCode = omc,
            countryIso = country,
            bootloaderVersion = map["BL"].orEmpty().ifBlank { "No disponible" },
            pdaBuild = map["PDA"].orEmpty().ifBlank { "No disponible" },
            basebandModem = map["MODEM"].orEmpty().ifBlank { "No disponible" },
            changelist = map["CL"].orEmpty().ifBlank { "No disponible" },
            securityPatchVendor = patch,
            abSlotSuffix = slot,
            knoxWarrantyBit = ShizukuDiagnosticParsers.formatKnoxStatus(map["KNOX"].orEmpty()),
            verifiedBootState = map["VBOOT"].orEmpty().ifBlank { "No expuesto" },
            bootloaderLockState = flashLocked,
            oemUnlockStatus = oemUnlock,
            selinuxMode = map["SELINUX"].orEmpty().ifBlank { "No expuesto" },
            batteryCycleCount = ShizukuDiagnosticParsers.formatBatteryCycles(map["BATT_CYCLE"], dumpsysBatt),
            batteryRealHealthAsoc = ShizukuDiagnosticParsers.formatBatteryAsoc(map["BATT_ASOC"], dumpsysBatt),
            batteryChargeFullMah = ShizukuDiagnosticParsers.formatCapacityMah(map["BATT_FULL"]),
            batteryDesignCapacityMah = ShizukuDiagnosticParsers.formatCapacityMah(map["BATT_DESIGN"]),
            chargingNegotiatedType = chargeType,
            batterySysfsTemp = battTemp,
            cpuClustersSummary = ShizukuDiagnosticParsers.formatCpuClusters(map["CPU"].orEmpty()),
            gpuStatusSummary = gpuSummary,
            ufsStorageModel = ufsClean,
            dataPartitionUsage = dataUsage,
            zramSwapSummary = ShizukuDiagnosticParsers.formatMemorySummary(map["MEMINFO"].orEmpty()),
            displayResolutionDensity = resDensity,
            activeRefreshRate = ShizukuDiagnosticParsers.formatRefreshRate(map["DISPLAY_SET"].orEmpty(), map["DISPLAY_FPS"].orEmpty()),
            animationScalesSummary = animSummary,
            thermalZonesSummary = ShizukuDiagnosticParsers.formatThermalSummary(map["THERMAL"].orEmpty()),
            dozeStateSummary = dozeSummary,
            topWakelocks = ShizukuDiagnosticParsers.formatWakelocks(map["WAKELOCKS"].orEmpty()),
            lastScanTimestamp = currentTimeLabel(),
            rawDiagnosticDump = dumpsysBatt.take(1500)
        )

        _hiddenInfo.value = info
        info
    }

    suspend fun setSystemAnimationScales(scale: Float): ShizukuActionLog = runToolCommand(
        title = "Escala de animaciones a ${scale}x"
    ) { svc ->
        val safeScale = scale.coerceIn(0f, 2f)
        val cmd = listOf(
            "settings put global window_animation_scale $safeScale",
            "settings put global transition_animation_scale $safeScale",
            "settings put global animator_duration_scale $safeScale",
            "echo \"Ventana: \$(settings get global window_animation_scale)\"",
            "echo \"Transición: \$(settings get global transition_animation_scale)\"",
            "echo \"Duración: \$(settings get global animator_duration_scale)\""
        ).joinToString(" && ")
        val out = svc.runCommand(cmd)
        _hiddenInfo.value = _hiddenInfo.value.copy(
            animationScalesSummary = "Ventana ${safeScale}x • Transición ${safeScale}x • Duración ${safeScale}x"
        )
        out
    }

    suspend fun setRefreshRatePreset(preset: RefreshRatePreset): ShizukuActionLog = runToolCommand(
        title = "Refresco: ${preset.label}"
    ) { svc ->
        val cmd = when (preset) {
            RefreshRatePreset.ADAPTIVE_120 -> """
                settings put system refresh_rate_mode 1
                settings put system min_refresh_rate 24.0
                settings put system peak_refresh_rate 120.0
                echo "Modo Adaptativo activado (24-120 Hz)"
            """.trimIndent()
            RefreshRatePreset.FIXED_MAX -> """
                settings put system refresh_rate_mode 2
                settings put system min_refresh_rate 120.0
                settings put system peak_refresh_rate 120.0
                echo "Frecuencia máxima fijada (120 Hz)"
            """.trimIndent()
            RefreshRatePreset.STANDARD_60 -> """
                settings put system refresh_rate_mode 0
                settings put system min_refresh_rate 60.0
                settings put system peak_refresh_rate 60.0
                echo "Modo Estándar 60 Hz activado"
            """.trimIndent()
        }
        val out = svc.runCommand(cmd)
        collectHiddenDiagnostics()
        out
    }

    suspend fun trimAppCaches(): ShizukuActionLog = runToolCommand(
        title = "Limpiar caché del sistema"
    ) { svc ->
        val out = svc.runCommand("pm trim-caches 1024G && echo 'Caché optimizada correctamente'")
        out.ifBlank { "Caché liberada" }
    }

    suspend fun triggerArtDexopt(): ShizukuActionLog = runToolCommand(
        title = "Optimizar apps ART (speed-profile)"
    ) { svc ->
        svc.runCommand("cmd package bg-dexopt-job || cmd package compile -m speed-profile -a")
    }

    suspend fun toggleDeepDoze(enable: Boolean): ShizukuActionLog = runToolCommand(
        title = if (enable) "Forzar Doze Profundo" else "Restaurar Doze automático"
    ) { svc ->
        val cmd = if (enable) {
            "dumpsys deviceidle force-idle deep && dumpsys deviceidle get deep"
        } else {
            "dumpsys deviceidle unforce && dumpsys deviceidle get deep"
        }
        val out = svc.runCommand(cmd)
        _hiddenInfo.value = _hiddenInfo.value.copy(
            dozeStateSummary = "Deep: ${out.lines().lastOrNull().orEmpty()}"
        )
        out
    }

    suspend fun loadPackages(filter: PackageFilter) = withContext(Dispatchers.IO) {
        val svc = ensureShellService() ?: return@withContext
        val listCmd = when (filter) {
            PackageFilter.SAMSUNG -> "pm list packages -s | sed 's/^package://' | grep -E 'samsung|sec|galaxy|bixby|knox|oneui' | sort | head -n 140"
            PackageFilter.THIRD_PARTY -> "pm list packages -3 | sed 's/^package://' | sort | head -n 140"
            PackageFilter.DISABLED -> "pm list packages -d | sed 's/^package://' | sort | head -n 140"
        }
        val script = "echo '===LIST==='; $listCmd; echo '===DISABLED==='; pm list packages -d | sed 's/^package://'"
        val raw = runCatching { svc.runCommand(script) }.getOrDefault("")
        val listPart = raw.substringAfter("===LIST===", "").substringBefore("===DISABLED===")
        val disabledSet = raw.substringAfter("===DISABLED===", "")
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toSet()

        val parsed = listPart.lineSequence()
            .map { it.trim() }
            .filter { ShizukuDiagnosticParsers.isValidPackageName(it) }
            .distinct()
            .map { pkg ->
                ShizukuPackageInfo(
                    packageName = pkg,
                    isSystem = filter != PackageFilter.THIRD_PARTY,
                    isEnabled = !disabledSet.contains(pkg)
                )
            }
            .toList()
        _packages.value = parsed
    }

    suspend fun managePackage(packageName: String, action: PackageAction): ShizukuActionLog {
        if (!ShizukuDiagnosticParsers.isValidPackageName(packageName)) {
            return appendLog("Acción rechazada", "Nombre de paquete inválido: $packageName", false)
        }
        return runToolCommand(title = "${action.name}: $packageName") { svc ->
            val cmd = when (action) {
                PackageAction.FORCE_STOP -> "am force-stop $packageName && echo 'Detenida: $packageName'"
                PackageAction.COMPILE_SPEED_PROFILE -> "cmd package compile -m speed-profile -f $packageName"
                PackageAction.DISABLE_USER -> "pm disable-user --user 0 $packageName"
                PackageAction.ENABLE -> "pm enable $packageName"
            }
            svc.runCommand(cmd)
        }
    }

    suspend fun runCustomShellCommand(command: String): ShizukuActionLog {
        val trimmed = command.trim()
        if (trimmed.isBlank()) {
            return appendLog("Comando vacío", "Escribe un comando de diagnóstico para ejecutar.", false)
        }
        return runToolCommand(title = "$ $trimmed") { svc ->
            svc.runCommand(trimmed)
        }
    }

    fun buildShareableReport(systemSummary: String): String {
        val h = _hiddenInfo.value
        return buildString {
            appendLine("=== GalaxyPulse • Reporte Shizuku (${h.executionModeLabel}) ===")
            appendLine("Fecha: ${h.lastScanTimestamp.ifBlank { currentTimeLabel() }}")
            appendLine(systemSummary)
            appendLine("--- Firmware y Seguridad ---")
            appendLine("Modelo detectado: ${h.detectedModelCode} (${h.detectedMarketName})")
            appendLine("One UI: ${h.oneUiCodeVersion}")
            appendLine("CSC / OMC / País: ${h.activeCsc} / ${h.omcSalesCode} / ${h.countryIso}")
            appendLine("PDA: ${h.pdaBuild} | Bootloader: ${h.bootloaderVersion}")
            appendLine("Módem: ${h.basebandModem} | Changelist: ${h.changelist}")
            appendLine("Knox: ${h.knoxWarrantyBit} | Boot: ${h.verifiedBootState} | Lock: ${h.bootloaderLockState}")
            appendLine("SELinux: ${h.selinuxMode} | OEM Unlock: ${h.oemUnlockStatus}")
            appendLine("--- Batería y Hardware ---")
            appendLine("Ciclos: ${h.batteryCycleCount} | Salud ASOC: ${h.batteryRealHealthAsoc}")
            appendLine("Capacidad: ${h.batteryChargeFullMah} / Diseño: ${h.batteryDesignCapacityMah}")
            appendLine("Carga negociada: ${h.chargingNegotiatedType} | Temp sysfs: ${h.batterySysfsTemp}")
            appendLine("CPU: ${h.cpuClustersSummary.replace('\n', '; ')}")
            appendLine("GPU: ${h.gpuStatusSummary}")
            appendLine("UFS: ${h.ufsStorageModel} | /data: ${h.dataPartitionUsage}")
            appendLine("Memoria: ${h.zramSwapSummary}")
            appendLine("Pantalla: ${h.displayResolutionDensity} | ${h.activeRefreshRate}")
            appendLine("Térmica: ${h.thermalZonesSummary}")
            appendLine("Doze: ${h.dozeStateSummary}")
            appendLine("Wakelocks: ${h.topWakelocks}")
        }
    }

    private suspend fun runToolCommand(
        title: String,
        block: suspend (IShellService) -> String
    ): ShizukuActionLog = withContext(Dispatchers.IO) {
        val status = refreshStatus()
        if (status != ShizukuStatus.GRANTED) {
            return@withContext appendLog(title, "Shizuku no está conectado o no tiene permiso.", false)
        }
        val svc = ensureShellService()
            ?: return@withContext appendLog(title, "No se pudo conectar al UserService de Shizuku.", false)

        return@withContext try {
            val out = block(svc).ifBlank { "Ejecutado sin salida." }
            val ok = !out.startsWith("ERROR:", ignoreCase = true)
            appendLog(title, out, ok)
        } catch (e: Exception) {
            appendLog(title, "ERROR: ${e.message}", false)
        }
    }

    private fun appendLog(title: String, output: String, success: Boolean): ShizukuActionLog {
        val log = ShizukuActionLog(title, output, success, currentTimeLabel())
        _actionLogs.value = (listOf(log) + _actionLogs.value).take(20)
        return log
    }

    private fun currentTimeLabel(): String {
        return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    }
}
