package com.galaxypulse.app.data.model

enum class GalaxySeries(val label: String) {
    ALL("Todos"),
    S("Serie S"),
    Z("Serie Z"),
    NOTE("Note"),
    A("Serie A"),
    M("Serie M/F"),
    TAB("Galaxy Tab"),
    XCOVER("XCover")
}

enum class DeviceFormFactor {
    ULTRA_RECT,
    ULTRA_ROUNDED,
    SLAB_FLOATING,
    SLAB_ISLAND,
    SLAB_EDGE_DUAL,
    SLAB_HORIZONTAL,
    FOLD,
    FLIP,
    TABLET,
    XCOVER
}

data class GalaxyModel(
    val modelCode: String,
    val marketingName: String,
    val series: GalaxySeries,
    val releaseYear: Int,
    val chipset: String,
    val batteryMah: Int,
    val defaultCsc: String,
    val imageUrl: String = "",
    val formFactor: DeviceFormFactor,
    val accentColorHex: Long,
    val secondaryColorHex: Long,
    val latestKnownOneUi: String,
    val cameraCount: Int = 3,
    val hasSPen: Boolean = false
)

data class FirmwareUpdateInfo(
    val modelCode: String,
    val csc: String,
    val installedBuild: String,
    val latestBuild: String,
    val testBuild: String? = null,
    val androidVersion: String,
    val oneUiVersion: String,
    val securityPatch: String,
    val releaseDate: String,
    val updateAvailable: Boolean,
    val changelogHighlights: List<String>,
    val officialDocUrl: String,
    val source: String
)

data class BatteryTelemetry(
    val levelPercent: Int = 0,
    val isCharging: Boolean = false,
    val chargeSource: String = "En batería",
    val healthLabel: String = "Óptima",
    val temperatureC: Float = 0f,
    val voltageMv: Int = 0,
    val currentMa: Int = 0,
    val powerWatts: Float = 0f,
    val technology: String = "Li-ion",
    val tempHistory: List<Float> = emptyList(),
    val currentHistory: List<Float> = emptyList()
)

data class SystemBasicInfo(
    val manufacturer: String,
    val model: String,
    val deviceCode: String,
    val androidVersion: String,
    val sdkInt: Int,
    val securityPatch: String,
    val buildDisplay: String,
    val hardwareSoc: String,
    val ramUsedGb: Float,
    val ramTotalGb: Float
)

enum class ShizukuStatus {
    NOT_INSTALLED,
    NOT_RUNNING,
    PERMISSION_REQUIRED,
    GRANTED
}

data class ShizukuHiddenInfo(
    val status: ShizukuStatus = ShizukuStatus.NOT_RUNNING,
    val isScanning: Boolean = false,
    val executionUid: Int = -1,
    val executionModeLabel: String = "Sin conexión",
    val detectedModelCode: String = "",
    val detectedMarketName: String = "",
    val oneUiCodeVersion: String = "Requiere Shizuku",
    val activeCsc: String = "Requiere Shizuku",
    val omcSalesCode: String = "Requiere Shizuku",
    val countryIso: String = "Requiere Shizuku",
    val bootloaderVersion: String = "Requiere Shizuku",
    val pdaBuild: String = "Requiere Shizuku",
    val basebandModem: String = "Requiere Shizuku",
    val changelist: String = "Requiere Shizuku",
    val securityPatchVendor: String = "Requiere Shizuku",
    val abSlotSuffix: String = "Requiere Shizuku",
    val knoxWarrantyBit: String = "Requiere Shizuku",
    val verifiedBootState: String = "Requiere Shizuku",
    val bootloaderLockState: String = "Requiere Shizuku",
    val oemUnlockStatus: String = "Requiere Shizuku",
    val selinuxMode: String = "Requiere Shizuku",
    val batteryCycleCount: String = "Requiere Shizuku",
    val batteryRealHealthAsoc: String = "Requiere Shizuku",
    val batteryChargeFullMah: String = "Requiere Shizuku",
    val batteryDesignCapacityMah: String = "Requiere Shizuku",
    val chargingNegotiatedType: String = "Requiere Shizuku",
    val batterySysfsTemp: String = "Requiere Shizuku",
    val cpuClustersSummary: String = "Requiere Shizuku",
    val gpuStatusSummary: String = "Requiere Shizuku",
    val ufsStorageModel: String = "Requiere Shizuku",
    val dataPartitionUsage: String = "Requiere Shizuku",
    val zramSwapSummary: String = "Requiere Shizuku",
    val displayResolutionDensity: String = "Requiere Shizuku",
    val activeRefreshRate: String = "Requiere Shizuku",
    val animationScalesSummary: String = "Requiere Shizuku",
    val thermalZonesSummary: String = "Requiere Shizuku",
    val dozeStateSummary: String = "Requiere Shizuku",
    val topWakelocks: String = "Requiere Shizuku",
    val lastScanTimestamp: String = "",
    val rawDiagnosticDump: String = ""
)

data class ShizukuPackageInfo(
    val packageName: String,
    val isSystem: Boolean,
    val isEnabled: Boolean
)

data class ShizukuActionLog(
    val title: String,
    val output: String,
    val success: Boolean,
    val timestamp: String
)

data class CommunityPost(
    val source: String,
    val author: String,
    val title: String,
    val summary: String,
    val sentiment: String,
    val upvotes: Int,
    val url: String,
    val timestampLabel: String
)

data class CommunityImpactReport(
    val modelCode: String,
    val firmwareBuild: String,
    val overallScore: Int,
    val batteryScore: Int,
    val performanceScore: Int,
    val thermalsScore: Int,
    val cameraScore: Int,
    val stabilityScore: Int,
    val keyPros: List<String>,
    val keyIssues: List<String>,
    val verdict: String,
    val posts: List<CommunityPost>
)
