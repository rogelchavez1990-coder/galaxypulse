package com.galaxypulse.app.data.model

enum class GalaxySeries(val label: String) {
    ALL("Todos"),
    S("Serie S"),
    Z("Serie Z"),
    A("Serie A"),
    TAB("Galaxy Tab")
}

enum class DeviceFormFactor {
    ULTRA_RECT,
    SLAB_ROUNDED,
    FOLD,
    FLIP,
    TABLET
}

data class GalaxyModel(
    val modelCode: String,
    val marketingName: String,
    val series: GalaxySeries,
    val releaseYear: Int,
    val chipset: String,
    val batteryMah: Int,
    val defaultCsc: String,
    val imageUrl: String,
    val formFactor: DeviceFormFactor,
    val accentColorHex: Long,
    val secondaryColorHex: Long,
    val latestKnownOneUi: String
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
    val chargeSource: String = "Desconectado",
    val healthLabel: String = "Buena",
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
    val executionUid: Int = -1,
    val batteryCycleCount: String = "Requiere Shizuku",
    val batteryRealHealthAsoc: String = "Requiere Shizuku",
    val batteryChargeFullMah: String = "Requiere Shizuku",
    val batteryDesignCapacityMah: String = "Requiere Shizuku",
    val knoxWarrantyBit: String = "Requiere Shizuku",
    val activeCsc: String = "Requiere Shizuku",
    val omcSalesCode: String = "Requiere Shizuku",
    val bootloaderVersion: String = "Requiere Shizuku",
    val pdaBuild: String = "Requiere Shizuku",
    val changelist: String = "Requiere Shizuku",
    val oemUnlockStatus: String = "Requiere Shizuku",
    val ufsStorageModel: String = "Requiere Shizuku",
    val thermalZonesSummary: String = "Requiere Shizuku",
    val activeRefreshRate: String = "Requiere Shizuku",
    val topWakelocks: String = "Requiere Shizuku",
    val rawDiagnosticDump: String = ""
)

data class CommunityPost(
    val source: String,       // "Reddit", "XDA Forums", "Samsung Members"
    val author: String,
    val title: String,
    val summary: String,
    val sentiment: String,    // "Positivo", "Mixto", "Alerta"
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
