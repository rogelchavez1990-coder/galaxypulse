package com.galaxypulse.app

import com.galaxypulse.app.shizuku.ShizukuDiagnosticParsers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShizukuDiagnosticParsersTest {

    @Test
    fun parseBatchedSectionsSplitsKeysCleanly() {
        val raw = """
            ===GP:CSC===
            EUX
            ===GP:KNOX===
            0
            ===GP:CPU===
            policy0|1800000|2400000|schedutil
        """.trimIndent()

        val map = ShizukuDiagnosticParsers.parseBatchedSections(raw)
        assertEquals("EUX", map["CSC"])
        assertEquals("0", map["KNOX"])
        assertTrue(map["CPU"]!!.contains("schedutil"))
    }

    @Test
    fun formatOneUiAndKnoxAndBatteryHelpers() {
        assertEquals("One UI 7.0 (70000)", ShizukuDiagnosticParsers.formatOneUiVersion("70000"))
        assertTrue(ShizukuDiagnosticParsers.formatKnoxStatus("0").contains("Intacto"))
        assertTrue(ShizukuDiagnosticParsers.formatKnoxStatus("1").contains("Disparado"))
        assertEquals("97% (fg_asoc)", ShizukuDiagnosticParsers.formatBatteryAsoc("97", ""))
        assertEquals("96% (mSavedBatteryAsoc)", ShizukuDiagnosticParsers.formatBatteryAsoc("", "  mSavedBatteryAsoc: 96"))
        assertEquals("4855 mAh", ShizukuDiagnosticParsers.formatCapacityMah("4855000"))
    }

    @Test
    fun formatThermalAndRefreshAndValidation() {
        val thermal = "Temperature{mValue=34.2, mType=0, mName=skin, mStatus=0}\nTemperature{mValue=31.0, mType=2, mName=battery, mStatus=0}"
        val summary = ShizukuDiagnosticParsers.formatThermalSummary(thermal)
        assertTrue(summary.contains("skin:"))
        assertTrue(summary.contains("battery:"))

        val refresh = ShizukuDiagnosticParsers.formatRefreshRate("1920x1080\n450\n24.0\n120.0\n1", "mActiveSfDisplayMode=DisplayMode{fps=120.0}")
        assertTrue(refresh.contains("120 Hz real"))
        assertTrue(refresh.contains("Adaptativo"))

        assertTrue(ShizukuDiagnosticParsers.isValidPackageName("com.samsung.android.bixby.agent"))
        assertFalse(ShizukuDiagnosticParsers.isValidPackageName("com.bad;rm -rf"))
    }
}
