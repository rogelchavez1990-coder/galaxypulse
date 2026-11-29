package com.galaxypulse.app.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import com.galaxypulse.app.BuildConfig
import com.galaxypulse.app.data.model.ShizukuHiddenInfo
import com.galaxypulse.app.data.model.ShizukuStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

class ShizukuDiagnosticsManager(private val context: Context) {

    companion object {
        const val SHIZUKU_PERMISSION_REQUEST_CODE = 10042
        private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    }

    private val _hiddenInfo = MutableStateFlow(ShizukuHiddenInfo())
    val hiddenInfo: StateFlow<ShizukuHiddenInfo> = _hiddenInfo.asStateFlow()

    private var shellService: IShellService? = null

    private val userServiceArgs = Shizuku.UserServiceArgs(
        ComponentName(BuildConfig.APPLICATION_ID, ShizukuUserService::class.java.name)
    )
        .daemon(false)
        .processNameSuffix("galaxypulse_shizuku")
        .debuggable(BuildConfig.DEBUG)
        .version(BuildConfig.VERSION_CODE)

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            shellService = IShellService.Stub.asInterface(service)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            shellService = null
        }
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshStatus()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shellService = null
        _hiddenInfo.value = _hiddenInfo.value.copy(status = ShizukuStatus.NOT_RUNNING)
    }

    private val permissionResultListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == SHIZUKU_PERMISSION_REQUEST_CODE) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                bindUserService()
                _hiddenInfo.value = _hiddenInfo.value.copy(status = ShizukuStatus.GRANTED)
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
        } catch (_: Exception) { }
    }

    fun isShizukuInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun refreshStatus(): ShizukuStatus {
        val status = when {
            !isShizukuInstalled() -> ShizukuStatus.NOT_INSTALLED
            !Shizuku.pingBinder() -> ShizukuStatus.NOT_RUNNING
            Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED -> ShizukuStatus.PERMISSION_REQUIRED
            else -> {
                bindUserService()
                ShizukuStatus.GRANTED
            }
        }
        _hiddenInfo.value = _hiddenInfo.value.copy(status = status)
        return status
    }

    fun requestPermission() {
        if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST_CODE)
        } else {
            refreshStatus()
        }
    }

    private fun bindUserService() {
        if (shellService == null && Shizuku.pingBinder()) {
            try {
                Shizuku.bindUserService(userServiceArgs, serviceConnection)
            } catch (_: Exception) { }
        }
    }

    /**
     * Extrae telemetría oculta de Samsung y Android mediante Shizuku (ADB UID 2000 / root).
     */
    suspend fun collectHiddenDiagnostics(): ShizukuHiddenInfo = withContext(Dispatchers.IO) {
        val status = refreshStatus()
        if (status != ShizukuStatus.GRANTED) {
            return@withContext _hiddenInfo.value
        }

        val svc = shellService
        if (svc == null) {
            bindUserService()
            return@withContext _hiddenInfo.value
        }

        fun cmd(c: String): String = try {
            svc.runCommand(c).ifBlank { "No disponible" }
        } catch (e: Exception) {
            "Error: ${e.message}"
        }

        val uid = try { svc.uid } catch (_: Exception) { 2000 }

        // 1. Salud real y ciclos de batería Samsung (sysfs + dumpsys battery)
        val dumpsysBatt = cmd("dumpsys battery")
        val cycles = cmd("cat /sys/class/power_supply/battery/battery_cycle 2>/dev/null || echo 'N/D'")
        val fgAsoc = cmd("cat /sys/class/power_supply/battery/fg_asoc 2>/dev/null || echo 'N/D'")
        val chargeFull = cmd("cat /sys/class/power_supply/battery/charge_full 2>/dev/null || echo 'N/D'")
        val chargeDesign = cmd("cat /sys/class/power_supply/battery/charge_full_design 2>/dev/null || echo 'N/D'")

        // 2. Propiedades ocultas de Samsung Knox, CSC, OMC y Bootloader
        val knoxBit = cmd("getprop ro.boot.warranty_bit")
        val csc = cmd("getprop ro.csc.sales_code")
        val omc = cmd("getprop ro.csc.omcnw_code")
        val bootloader = cmd("getprop ro.boot.bootloader")
        val pda = cmd("getprop ro.build.PDA")
        val changelist = cmd("getprop ro.build.changelist")
        val oemUnlock = cmd("getprop sys.oem_unlock_allowed")

        // 3. Almacenamiento UFS, zonas térmicas, tasa de refresco LTPO y wakelocks
        val ufsModel = cmd("cat /sys/block/sda/device/model 2>/dev/null || getprop ro.hardware.chipname")
        val thermalSummary = cmd("dumpsys thermalservice | grep -E 'Temperature\\{' | head -n 5")
        val refreshRate = cmd("dumpsys SurfaceFlinger | grep -E 'refresh-rate|activeConfig' | head -n 3")
        val wakelocks = cmd("dumpsys power | grep -E 'Wake Locks: size=|PARTIAL_WAKE_LOCK' | head -n 5")

        val knoxReadable = when (knoxBit.trim()) {
            "0" -> "0x0 (Intacto • Garantía y Samsung Pass activos)"
            "1" -> "0x1 (Disparado • Bootloader modificado)"
            else -> knoxBit
        }

        val info = ShizukuHiddenInfo(
            status = ShizukuStatus.GRANTED,
            executionUid = uid,
            batteryCycleCount = if (cycles != "N/D") "$cycles ciclos completos" else extractFromDumpsys(dumpsysBatt, "mSavedBatteryUsage"),
            batteryRealHealthAsoc = if (fgAsoc != "N/D") "$fgAsoc% (fg_asoc real)" else extractFromDumpsys(dumpsysBatt, "mSavedBatteryAsoc"),
            batteryChargeFullMah = formatMicroAh(chargeFull),
            batteryDesignCapacityMah = formatMicroAh(chargeDesign),
            knoxWarrantyBit = knoxReadable,
            activeCsc = csc,
            omcSalesCode = omc,
            bootloaderVersion = bootloader,
            pdaBuild = pda,
            changelist = changelist,
            oemUnlockStatus = if (oemUnlock == "1") "Desbloqueo OEM habilitado" else "Bloqueado (Seguro)",
            ufsStorageModel = ufsModel,
            thermalZonesSummary = thermalSummary,
            activeRefreshRate = refreshRate,
            topWakelocks = wakelocks,
            rawDiagnosticDump = dumpsysBatt.take(1200)
        )
        _hiddenInfo.value = info
        info
    }

    private fun extractFromDumpsys(dump: String, key: String): String {
        val line = dump.lines().firstOrNull { it.contains(key, ignoreCase = true) }
        return line?.substringAfter(":")?.trim() ?: "No expuesto por kernel"
    }

    private fun formatMicroAh(raw: String): String {
        val num = raw.trim().toLongOrNull() ?: return raw
        return if (num > 100_000) "${num / 1000} mAh" else "$num mAh"
    }
}
