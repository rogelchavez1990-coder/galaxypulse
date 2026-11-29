package com.galaxypulse.app.system

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import com.galaxypulse.app.data.model.BatteryTelemetry
import com.galaxypulse.app.data.model.SystemBasicInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.math.abs

class SystemBatteryMonitor(private val context: Context) {

    fun observeBatteryTelemetry(intervalMs: Long = 2000L): Flow<BatteryTelemetry> = flow {
        val tempHistory = ArrayDeque<Float>(24)
        val currentHistory = ArrayDeque<Float>(24)
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager

        while (true) {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 0
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val pct = if (scale > 0) (level * 100 / scale) else 0

            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

            val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
            val chargeSource = when (plugged) {
                BatteryManager.BATTERY_PLUGGED_AC -> "Carga Rápida AC"
                BatteryManager.BATTERY_PLUGGED_USB -> "USB"
                BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Inalámbrica Qi"
                else -> "En batería"
            }

            val healthInt = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
            val healthLabel = when (healthInt) {
                BatteryManager.BATTERY_HEALTH_GOOD -> "Óptima"
                BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Sobrecalentamiento"
                BatteryManager.BATTERY_HEALTH_COLD -> "Fría"
                BatteryManager.BATTERY_HEALTH_DEAD -> "Degradada"
                else -> "Estándar"
            }

            val tempC = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300) ?: 300) / 10f
            val voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4000) ?: 4000
            val currentUa = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            val currentMa = if (abs(currentUa) > 10_000) currentUa / 1000 else currentUa
            val watts = abs((voltageMv / 1000f) * (currentMa / 1000f))
            val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Li-ion"

            if (tempHistory.size >= 20) tempHistory.removeFirst()
            tempHistory.addLast(tempC)

            if (currentHistory.size >= 20) currentHistory.removeFirst()
            currentHistory.addLast(abs(currentMa).toFloat())

            emit(
                BatteryTelemetry(
                    levelPercent = pct,
                    isCharging = isCharging,
                    chargeSource = chargeSource,
                    healthLabel = healthLabel,
                    temperatureC = tempC,
                    voltageMv = voltageMv,
                    currentMa = currentMa,
                    powerWatts = watts,
                    technology = tech,
                    tempHistory = tempHistory.toList(),
                    currentHistory = currentHistory.toList()
                )
            )
            delay(intervalMs)
        }
    }

    fun getSystemBasicInfo(): SystemBasicInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalGb = memInfo.totalMem / (1024f * 1024f * 1024f)
        val availGb = memInfo.availMem / (1024f * 1024f * 1024f)
        val usedGb = (totalGb - availGb).coerceAtLeast(0f)

        return SystemBasicInfo(
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            model = Build.MODEL,
            deviceCode = Build.DEVICE,
            androidVersion = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            securityPatch = Build.VERSION.SECURITY_PATCH,
            buildDisplay = Build.DISPLAY,
            hardwareSoc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL else Build.HARDWARE,
            ramUsedGb = usedGb,
            ramTotalGb = totalGb
        )
    }
}
