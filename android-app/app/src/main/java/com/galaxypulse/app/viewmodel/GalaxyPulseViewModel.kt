package com.galaxypulse.app.viewmodel

import android.app.Application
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
import com.galaxypulse.app.data.model.ShizukuHiddenInfo
import com.galaxypulse.app.data.model.SystemBasicInfo
import com.galaxypulse.app.shizuku.ShizukuDiagnosticsManager
import com.galaxypulse.app.system.SystemBatteryMonitor
import com.galaxypulse.app.worker.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GalaxyPulseViewModel(application: Application) : AndroidViewModel(application) {

    private val fotaClient = SamsungFotaClient()
    private val batteryMonitor = SystemBatteryMonitor(application)
    val shizukuManager = ShizukuDiagnosticsManager(application)

    private val _selectedModel = MutableStateFlow(GalaxyCatalogRepository.findByModelCode(Build.MODEL))
    val selectedModel: StateFlow<GalaxyModel> = _selectedModel.asStateFlow()

    private val _selectedCsc = MutableStateFlow(_selectedModel.value.defaultCsc)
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

    fun selectModel(model: GalaxyModel, csc: String = model.defaultCsc) {
        _selectedModel.value = model
        _selectedCsc.value = csc
        checkUpdatesAndCommunity()
    }

    fun checkUpdatesAndCommunity() {
        val model = _selectedModel.value
        val csc = _selectedCsc.value
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            val update = runCatching {
                BackendClient.api.getUpdateReport(model.modelCode, csc)
            }.getOrElse {
                fotaClient.fetchLatestFirmware(model.modelCode, csc, Build.DISPLAY)
            }
            _firmwareInfo.value = update

            val community = runCatching {
                BackendClient.api.getCommunityImpact(model.modelCode)
            }.getOrElse {
                BackendClient.fallbackCommunityReport(model.modelCode, update.latestBuild)
            }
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

    fun runDeepShizukuScan() {
        viewModelScope.launch {
            shizukuManager.collectHiddenDiagnostics()
        }
    }
}
