package com.galaxypulse.app.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.galaxypulse.app.data.catalog.GalaxyCatalogRepository
import com.galaxypulse.app.data.fota.BackendClient
import com.galaxypulse.app.data.fota.SamsungFotaClient
import com.galaxypulse.app.data.model.BatteryTelemetry
import com.galaxypulse.app.data.model.CommunityImpactReport
import com.galaxypulse.app.data.model.FirmwareUpdateInfo
import com.galaxypulse.app.data.model.GalaxyModel
import com.galaxypulse.app.data.model.ShizukuActionLog
import com.galaxypulse.app.data.model.ShizukuHiddenInfo
import com.galaxypulse.app.data.model.ShizukuPackageInfo
import com.galaxypulse.app.data.model.ShizukuStatus
import com.galaxypulse.app.data.model.SystemBasicInfo
import com.galaxypulse.app.shizuku.PackageAction
import com.galaxypulse.app.shizuku.PackageFilter
import com.galaxypulse.app.shizuku.RefreshRatePreset
import com.galaxypulse.app.shizuku.ShizukuDiagnosticsManager
import com.galaxypulse.app.system.SystemBatteryMonitor
import com.galaxypulse.app.worker.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GalaxyPulseViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("galaxypulse_prefs", Context.MODE_PRIVATE)
    private val fotaClient = SamsungFotaClient()
    private val batteryMonitor = SystemBatteryMonitor(application)

    val detectedPhysicalModel: GalaxyModel = GalaxyCatalogRepository.findByModelCode(Build.MODEL)

    val shizukuManager: ShizukuDiagnosticsManager = ShizukuDiagnosticsManager(
        context = application,
        onPermissionGrantedCallback = { runDeepShizukuScan() }
    )

    private val _selectedModel = MutableStateFlow(
        GalaxyCatalogRepository.findByModelCode(
            prefs.getString("selected_model", Build.MODEL) ?: Build.MODEL
        )
    )
    val selectedModel: StateFlow<GalaxyModel> = _selectedModel.asStateFlow()

    private val _selectedCsc = MutableStateFlow(
        prefs.getString("selected_csc", _selectedModel.value.defaultCsc) ?: _selectedModel.value.defaultCsc
    )
    val selectedCsc: StateFlow<String> = _selectedCsc.asStateFlow()

    private val _firmwareInfo = MutableStateFlow<FirmwareUpdateInfo?>(null)
    val firmwareInfo: StateFlow<FirmwareUpdateInfo?> = _firmwareInfo.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private val _batteryTelemetry = MutableStateFlow(BatteryTelemetry())
    val batteryTelemetry: StateFlow<BatteryTelemetry> = _batteryTelemetry.asStateFlow()

    private val _systemInfo = MutableStateFlow(batteryMonitor.getSystemBasicInfo())
    val systemInfo: StateFlow<SystemBasicInfo> = _systemInfo.asStateFlow()

    val shizukuHiddenInfo: StateFlow<ShizukuHiddenInfo> = shizukuManager.hiddenInfo
    val shizukuPackages: StateFlow<List<ShizukuPackageInfo>> = shizukuManager.packages
    val shizukuActionLogs: StateFlow<List<ShizukuActionLog>> = shizukuManager.actionLogs

    private val _isLoadingPackages = MutableStateFlow(false)
    val isLoadingPackages: StateFlow<Boolean> = _isLoadingPackages.asStateFlow()

    private val _communityReport = MutableStateFlow<CommunityImpactReport?>(null)
    val communityReport: StateFlow<CommunityImpactReport?> = _communityReport.asStateFlow()

    init {
        viewModelScope.launch {
            batteryMonitor.observeBatteryTelemetry().collect { telemetry ->
                _batteryTelemetry.value = telemetry
            }
        }
        checkUpdatesAndCommunity()
    }

    fun selectModel(model: GalaxyModel, csc: String = _selectedCsc.value.ifBlank { model.defaultCsc }) {
        val cleanCsc = csc.uppercase().trim().ifBlank { model.defaultCsc }
        _selectedModel.value = model
        _selectedCsc.value = cleanCsc
        prefs.edit()
            .putString("selected_model", model.modelCode)
            .putString("selected_csc", cleanCsc)
            .apply()
        checkUpdatesAndCommunity()
    }

    fun selectCsc(csc: String) {
        val cleanCsc = csc.uppercase().trim()
        if (cleanCsc.length < 3) return
        _selectedCsc.value = cleanCsc
        prefs.edit().putString("selected_csc", cleanCsc).apply()
        checkUpdatesAndCommunity()
    }

    fun resetToDetectedDevice() {
        val shizukuInfo = shizukuHiddenInfo.value
        val realCode = shizukuInfo.detectedModelCode.takeIf { it.startsWith("SM-", ignoreCase = true) }
            ?: Build.MODEL
        val realModel = GalaxyCatalogRepository.findByModelCode(realCode)
        val realCsc = shizukuInfo.activeCsc.takeIf {
            it.length in 3..5 && !it.contains("Requiere", true) && !it.contains("No disponible", true)
        } ?: realModel.defaultCsc
        selectModel(realModel, realCsc)
    }

    fun checkUpdatesAndCommunity() {
        val model = _selectedModel.value
        val csc = _selectedCsc.value
        val shizuku = shizukuHiddenInfo.value
        val matchesPhysical = model.modelCode.equals(Build.MODEL, ignoreCase = true) ||
            (shizuku.detectedModelCode.isNotBlank() && model.modelCode.equals(shizuku.detectedModelCode, ignoreCase = true))

        val installedBuild = if (matchesPhysical &&
            shizuku.pdaBuild.isNotBlank() &&
            !shizuku.pdaBuild.contains("Requiere", true) &&
            !shizuku.pdaBuild.contains("No disponible", true)
        ) {
            shizuku.pdaBuild
        } else if (matchesPhysical) {
            Build.DISPLAY
        } else {
            "Catálogo (${model.latestKnownOneUi})"
        }

        viewModelScope.launch {
            _isCheckingUpdate.value = true
            val update = if (BackendClient.shouldUseLocalBackend()) {
                runCatching {
                    BackendClient.api.getUpdateReport(model.modelCode, csc)
                }.getOrElse {
                    fotaClient.fetchLatestFirmware(model.modelCode, csc, installedBuild)
                }
            } else {
                fotaClient.fetchLatestFirmware(model.modelCode, csc, installedBuild)
            }
            _firmwareInfo.value = update

            val community = BackendClient.fetchLiveCommunityReport(
                modelCode = model.modelCode,
                marketingName = model.marketingName,
                build = update.latestBuild
            )
            _communityReport.value = community
            _isCheckingUpdate.value = false
        }
    }

    fun triggerTestNotification() {
        val info = _firmwareInfo.value ?: return
        NotificationHelper.showUpdateAvailableNotification(getApplication(), info)
    }

    fun requestShizukuPermission() {
        shizukuManager.requestPermission()
    }

    fun openShizukuApp() {
        shizukuManager.openOrInstallShizuku()
    }

    fun runDeepShizukuScan() {
        viewModelScope.launch {
            val result = shizukuManager.collectHiddenDiagnostics()
            if (result.status == ShizukuStatus.GRANTED &&
                result.activeCsc.length in 3..5 &&
                !prefs.contains("selected_csc")
            ) {
                resetToDetectedDevice()
            }
        }
    }

    fun setSystemAnimationScales(scale: Float) {
        viewModelScope.launch { shizukuManager.setSystemAnimationScales(scale) }
    }

    fun setRefreshRatePreset(preset: RefreshRatePreset) {
        viewModelScope.launch { shizukuManager.setRefreshRatePreset(preset) }
    }

    fun trimAppCaches() {
        viewModelScope.launch { shizukuManager.trimAppCaches() }
    }

    fun triggerArtDexopt() {
        viewModelScope.launch { shizukuManager.triggerArtDexopt() }
    }

    fun toggleDeepDoze(enable: Boolean) {
        viewModelScope.launch { shizukuManager.toggleDeepDoze(enable) }
    }

    fun loadPackages(filter: PackageFilter) {
        viewModelScope.launch {
            _isLoadingPackages.value = true
            shizukuManager.loadPackages(filter)
            _isLoadingPackages.value = false
        }
    }

    fun managePackage(packageName: String, action: PackageAction, currentFilter: PackageFilter) {
        viewModelScope.launch {
            shizukuManager.managePackage(packageName, action)
            shizukuManager.loadPackages(currentFilter)
        }
    }

    fun runCustomShellCommand(command: String) {
        viewModelScope.launch { shizukuManager.runCustomShellCommand(command) }
    }

    fun buildShareableShizukuReport(): String {
        val s = _systemInfo.value
        val sysSummary = "Sistema: ${s.manufacturer} ${s.model} (${s.deviceCode}) | Android ${s.androidVersion} (SDK ${s.sdkInt}) | Parche ${s.securityPatch}"
        return shizukuManager.buildShareableReport(sysSummary)
    }
}
