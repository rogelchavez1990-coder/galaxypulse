package com.galaxypulse.app.shizuku

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Funciones puras de parseo para la salida de diagnóstico Samsung/Android vía Shizuku.
 */
object ShizukuDiagnosticParsers {

    fun parseBatchedSections(raw: String): Map<String, String> {
        val sections = LinkedHashMap<String, String>()
        var currentKey: String? = null
        val buffer = StringBuilder()

        raw.lineSequence().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("===GP:") && trimmed.endsWith("===")) {
                currentKey?.let { sections[it] = buffer.toString().trim() }
                currentKey = trimmed.removePrefix("===GP:").removeSuffix("===")
                buffer.setLength(0)
            } else if (currentKey != null) {
                if (buffer.isNotEmpty()) buffer.append('\n')
                buffer.append(line)
            }
        }
        currentKey?.let { sections[it] = buffer.toString().trim() }
        return sections
    }

    fun formatOneUiVersion(rawCode: String): String {
        val code = rawCode.trim().toIntOrNull() ?: return if (rawCode.isBlank()) "No expuesto" else rawCode.trim()
        if (code < 10000) return rawCode.trim()
        val major = code / 10000
        val minor = (code % 10000) / 100
        return "One UI $major.$minor ($code)"
    }

    fun formatKnoxStatus(knoxBit: String): String = when (knoxBit.trim()) {
        "0" -> "0x0 (Intacto • Knox y Samsung Pass activos)"
        "1" -> "0x1 (Disparado • Garantía/Knox invalidado)"
        "" -> "No expuesto"
        else -> knoxBit.trim()
    }

    fun formatBatteryCycles(sysfsCycle: String?, dumpsysBatt: String): String {
        val direct = sysfsCycle?.trim()?.toIntOrNull()
        if (direct != null && direct >= 0) {
            return "$direct ciclos (sysfs)"
        }
        val savedUsage = extractKeyValue(dumpsysBatt, "mSavedBatteryUsage")?.toLongOrNull()
        if (savedUsage != null && savedUsage >= 0) {
            // Samsung guarda mSavedBatteryUsage en centésimas de ciclo (ej. 14250 = 142.5 ciclos)
            return if (savedUsage >= 100) {
                val cycles = savedUsage / 100.0
                "${"%.1f".format(Locale.US, cycles)} ciclos (mSavedBatteryUsage)"
            } else {
                "$savedUsage ciclos"
            }
        }
        return "No expuesto por kernel"
    }

    fun formatBatteryAsoc(sysfsAsoc: String?, dumpsysBatt: String): String {
        val direct = sysfsAsoc?.trim()?.toIntOrNull()
        if (direct != null && direct in 1..100) {
            return "$direct% (fg_asoc)"
        }
        val savedAsoc = extractKeyValue(dumpsysBatt, "mSavedBatteryAsoc")?.toIntOrNull()
        if (savedAsoc != null && savedAsoc in 1..100) {
            return "$savedAsoc% (mSavedBatteryAsoc)"
        }
        return "No expuesto por kernel"
    }

    fun formatCapacityMah(rawValue: String?): String {
        val num = rawValue?.trim()?.toLongOrNull() ?: return "No disponible"
        if (num <= 0) return "No disponible"
        val mah = when {
            num > 100_000 -> num / 1000L
            else -> num
        }
        return "$mah mAh"
    }

    fun formatThermalSummary(rawThermal: String): String {
        if (rawThermal.isBlank()) return "Sin lecturas térmicas"
        val regex = Regex("""mValue=([0-9.-]+).*?mName=([^,}\s]+)""")
        val readings = rawThermal.lineSequence()
            .mapNotNull { line ->
                val match = regex.find(line) ?: return@mapNotNull null
                val temp = match.groupValues[1].toFloatOrNull() ?: return@mapNotNull null
                val name = match.groupValues[2]
                if (temp in -20f..120f) "$name: ${"%.1f".format(Locale.US, temp)}°C" else null
            }
            .distinct()
            .take(5)
            .toList()
        return if (readings.isNotEmpty()) readings.joinToString(" • ") else rawThermal.lines().take(2).joinToString(" | ")
    }

    fun formatCpuClusters(rawCpu: String): String {
        if (rawCpu.isBlank()) return "No disponible"
        val formatted = rawCpu.lineSequence()
            .mapNotNull { line ->
                val parts = line.trim().split("|")
                if (parts.size < 4) return@mapNotNull null
                val policy = parts[0].removePrefix("policy")
                val curMhz = (parts[1].toLongOrNull() ?: 0L) / 1000L
                val maxMhz = (parts[2].toLongOrNull() ?: 0L) / 1000L
                val gov = parts[3].ifBlank { "-" }
                "P$policy: ${curMhz}/${maxMhz} MHz ($gov)"
            }
            .toList()
        return if (formatted.isNotEmpty()) formatted.joinToString("\n") else "No disponible"
    }

    fun formatRefreshRate(settingsBlock: String, dumpsysDisplay: String): String {
        val lines = settingsBlock.lines().map { it.trim() }
        val minRate = lines.getOrNull(2)?.toFloatOrNull()
        val peakRate = lines.getOrNull(3)?.toFloatOrNull()
        val mode = lines.getOrNull(4)?.toIntOrNull()
        val modeLabel = when (mode) {
            1 -> "Adaptativo"
            2 -> "Alto"
            0 -> "Estándar"
            else -> "Sistema"
        }

        val fpsMatch = Regex("""fps=([0-9.]+)""").find(dumpsysDisplay)?.groupValues?.get(1)?.toFloatOrNull()
        val liveFps = fpsMatch?.let { "${it.roundToInt()} Hz real" }
        val range = when {
            minRate != null && peakRate != null -> "${minRate.roundToInt()}–${peakRate.roundToInt()} Hz"
            peakRate != null -> "Máx ${peakRate.roundToInt()} Hz"
            else -> null
        }

        return listOfNotNull(liveFps, range, modeLabel).joinToString(" • ").ifBlank { "No disponible" }
    }

    fun formatMemorySummary(memInfoRaw: String): String {
        fun kbToGb(key: String): Float? {
            val line = memInfoRaw.lineSequence().firstOrNull { it.startsWith(key) } ?: return null
            val kb = Regex("(\\d+)").find(line)?.groupValues?.get(1)?.toLongOrNull() ?: return null
            return kb / (1024f * 1024f)
        }
        val swapTotal = kbToGb("SwapTotal")
        val swapFree = kbToGb("SwapFree")
        val memAvail = kbToGb("MemAvailable")
        val parts = mutableListOf<String>()
        if (memAvail != null) parts.add("RAM libre: ${"%.2f".format(Locale.US, memAvail)} GB")
        if (swapTotal != null && swapTotal > 0.01f) {
            val swapUsed = (swapTotal - (swapFree ?: 0f)).coerceAtLeast(0f)
            parts.add("zRAM: ${"%.2f".format(Locale.US, swapUsed)} / ${"%.2f".format(Locale.US, swapTotal)} GB")
        }
        return parts.joinToString(" • ").ifBlank { "No disponible" }
    }

    fun formatWakelocks(rawWakelocks: String): String {
        if (rawWakelocks.isBlank()) return "Sin wakelocks activos detectados"
        val sizeLine = rawWakelocks.lineSequence().firstOrNull { it.contains("Wake Locks: size=") }
        val count = sizeLine?.substringAfter("size=")?.trim()?.toIntOrNull()
        val items = rawWakelocks.lineSequence()
            .filter { it.contains("WAKE_LOCK") }
            .map { line ->
                val tag = Regex("'([^']+)'").find(line)?.groupValues?.get(1) ?: line.trim().take(40)
                val pkg = Regex("""\(([^)]+)\)""").findAll(line).lastOrNull()?.groupValues?.get(1)
                if (pkg != null && !pkg.contains("uid=")) "$tag ($pkg)" else tag
            }
            .distinct()
            .take(3)
            .toList()
        val prefix = if (count != null) "$count activos" else ""
        val listStr = items.joinToString(", ")
        return listOf(prefix, listStr).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "Sin wakelocks relevantes" }
    }

    fun extractKeyValue(dump: String, key: String): String? {
        val line = dump.lineSequence().firstOrNull { it.contains(key, ignoreCase = true) } ?: return null
        return line.substringAfter(":", "").trim().takeIf { it.isNotEmpty() }
    }

    fun isValidPackageName(pkg: String): Boolean {
        return Regex("^[a-zA-Z0-9_]+(\\.[a-zA-Z0-9_]+)+$").matches(pkg.trim())
    }
}
