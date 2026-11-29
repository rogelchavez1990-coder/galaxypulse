package com.galaxypulse.app.data.catalog

import com.galaxypulse.app.data.model.DeviceFormFactor
import com.galaxypulse.app.data.model.GalaxyModel
import com.galaxypulse.app.data.model.GalaxySeries

object GalaxyCatalogRepository {

    val allModels: List<GalaxyModel> = listOf(
        // === SERIE S (Flagships) ===
        GalaxyModel("SM-S948B", "Galaxy S26 Ultra", GalaxySeries.S, 2026, "Snapdragon 8 Elite Gen 2", 5000, "EUX",
            "https://images.samsung.com/is/image/samsung/assets/global/galaxy-s25-ultra/gallery/s25-ultra-titanium-silverblue.png",
            DeviceFormFactor.ULTRA_RECT, 0xFF7C3AED, 0xFF06B6D4, "One UI 8.5"),
        GalaxyModel("SM-S946B", "Galaxy S26+", GalaxySeries.S, 2026, "Snapdragon 8 Elite Gen 2", 4900, "EUX",
            "https://images.samsung.com/is/image/samsung/assets/global/galaxy-s25/gallery/s25-plus-navy.png",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF3B82F6, 0xFF00E5FF, "One UI 8.5"),
        GalaxyModel("SM-S941B", "Galaxy S26", GalaxySeries.S, 2026, "Snapdragon 8 Elite Gen 2", 4200, "EUX",
            "https://images.samsung.com/is/image/samsung/assets/global/galaxy-s25/gallery/s25-icyblue.png",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF06B6D4, 0xFF8B5CF6, "One UI 8.5"),

        GalaxyModel("SM-S938B", "Galaxy S25 Ultra", GalaxySeries.S, 2025, "Snapdragon 8 Elite", 5000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s25-ultra-sm-s938.jpg",
            DeviceFormFactor.ULTRA_RECT, 0xFF6366F1, 0xFF0EA5E9, "One UI 8.0"),
        GalaxyModel("SM-S937B", "Galaxy S25 Edge", GalaxySeries.S, 2025, "Snapdragon 8 Elite", 3900, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s25-edge.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF00E5FF, 0xFF6366F1, "One UI 8.0"),
        GalaxyModel("SM-S936B", "Galaxy S25+", GalaxySeries.S, 2025, "Snapdragon 8 Elite", 4900, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s25-plus-sm-s936.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF2563EB, 0xFF38BDF8, "One UI 8.0"),
        GalaxyModel("SM-S931B", "Galaxy S25", GalaxySeries.S, 2025, "Snapdragon 8 Elite", 4000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s25-sm-s931.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF10B981, 0xFF06B6D4, "One UI 8.0"),

        GalaxyModel("SM-S928B", "Galaxy S24 Ultra", GalaxySeries.S, 2024, "Snapdragon 8 Gen 3", 5000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s24-ultra-5g-sm-s928-stylus.jpg",
            DeviceFormFactor.ULTRA_RECT, 0xFFF59E0B, 0xFF8B5CF6, "One UI 8.0"),
        GalaxyModel("SM-S926B", "Galaxy S24+", GalaxySeries.S, 2024, "Exynos 2400 / SD 8 Gen 3", 4900, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s24-plus-5g-sm-s926.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF8B5CF6, 0xFFEC4899, "One UI 8.0"),
        GalaxyModel("SM-S921B", "Galaxy S24", GalaxySeries.S, 2024, "Exynos 2400 / SD 8 Gen 3", 4000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s24-5g-sm-s921.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFFA855F7, 0xFF38BDF8, "One UI 8.0"),
        GalaxyModel("SM-S721B", "Galaxy S24 FE", GalaxySeries.S, 2024, "Exynos 2400e", 4700, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s24-fe-r1.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF06B6D4, 0xFF10F5A2, "One UI 8.0"),

        GalaxyModel("SM-S918B", "Galaxy S23 Ultra", GalaxySeries.S, 2023, "Snapdragon 8 Gen 2", 5000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s23-ultra-5g.jpg",
            DeviceFormFactor.ULTRA_RECT, 0xFF10B981, 0xFF6D28D9, "One UI 7.0"),
        GalaxyModel("SM-S916B", "Galaxy S23+", GalaxySeries.S, 2023, "Snapdragon 8 Gen 2", 4700, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s23-plus-5g.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFFEC4899, 0xFF8B5CF6, "One UI 7.0"),
        GalaxyModel("SM-S911B", "Galaxy S23", GalaxySeries.S, 2023, "Snapdragon 8 Gen 2", 3900, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s23-5g.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF14B8A6, 0xFF3B82F6, "One UI 7.0"),

        // === SERIE Z (Plegables) ===
        GalaxyModel("SM-F966B", "Galaxy Z Fold7", GalaxySeries.Z, 2025, "Snapdragon 8 Elite", 4400, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-z-fold6.jpg",
            DeviceFormFactor.FOLD, 0xFFFF4D6D, 0xFF7C3AED, "One UI 8.0"),
        GalaxyModel("SM-F766B", "Galaxy Z Flip7", GalaxySeries.Z, 2025, "Exynos 2500 / SD 8 Elite", 4300, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-z-flip6.jpg",
            DeviceFormFactor.FLIP, 0xFFEC4899, 0xFF00E5FF, "One UI 8.0"),
        GalaxyModel("SM-F956B", "Galaxy Z Fold6", GalaxySeries.Z, 2024, "Snapdragon 8 Gen 3", 4400, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-z-fold6.jpg",
            DeviceFormFactor.FOLD, 0xFF3B82F6, 0xFF8B5CF6, "One UI 8.0"),
        GalaxyModel("SM-F741B", "Galaxy Z Flip6", GalaxySeries.Z, 2024, "Snapdragon 8 Gen 3", 4000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-z-flip6.jpg",
            DeviceFormFactor.FLIP, 0xFFFFBE0B, 0xFFFF4D6D, "One UI 8.0"),
        GalaxyModel("SM-F946B", "Galaxy Z Fold5", GalaxySeries.Z, 2023, "Snapdragon 8 Gen 2", 4400, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-z-fold5-5g.jpg",
            DeviceFormFactor.FOLD, 0xFF6366F1, 0xFF06B6D4, "One UI 7.0"),
        GalaxyModel("SM-F731B", "Galaxy Z Flip5", GalaxySeries.Z, 2023, "Snapdragon 8 Gen 2", 3700, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-z-flip5-5g.jpg",
            DeviceFormFactor.FLIP, 0xFF10F5A2, 0xFF8B5CF6, "One UI 7.0"),

        // === SERIE A (Gama Media) ===
        GalaxyModel("SM-A566B", "Galaxy A56 5G", GalaxySeries.A, 2025, "Exynos 1580", 5000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-a56.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF00E5FF, 0xFF10F5A2, "One UI 8.0"),
        GalaxyModel("SM-A556B", "Galaxy A55 5G", GalaxySeries.A, 2024, "Exynos 1480", 5000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-a55.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF8B5CF6, 0xFF00E5FF, "One UI 7.0"),
        GalaxyModel("SM-A366B", "Galaxy A36 5G", GalaxySeries.A, 2025, "Snapdragon 6 Gen 3", 5000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-a36.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFFFF4D6D, 0xFFFFBE0B, "One UI 8.0"),
        GalaxyModel("SM-A356B", "Galaxy A35 5G", GalaxySeries.A, 2024, "Exynos 1380", 5000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-a35.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF3B82F6, 0xFF10B981, "One UI 7.0"),
        GalaxyModel("SM-A256B", "Galaxy A25 5G", GalaxySeries.A, 2024, "Exynos 1280", 5000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-a25.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFFEC4899, 0xFFF59E0B, "One UI 7.0"),
        GalaxyModel("SM-A165F", "Galaxy A16", GalaxySeries.A, 2024, "Helio G99 / Exynos 1330", 5000, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-a16-5g.jpg",
            DeviceFormFactor.SLAB_ROUNDED, 0xFF14B8A6, 0xFF84CC16, "One UI 7.0"),

        // === GALAXY TAB S ===
        GalaxyModel("SM-X920", "Galaxy Tab S10 Ultra", GalaxySeries.TAB, 2024, "Dimensity 9300+", 11200, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-tab-s10-ultra.jpg",
            DeviceFormFactor.TABLET, 0xFF7C3AED, 0xFFFF4D6D, "One UI 8.0"),
        GalaxyModel("SM-X820", "Galaxy Tab S10+", GalaxySeries.TAB, 2024, "Dimensity 9300+", 10090, "EUX",
            "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-tab-s10-plus.jpg",
            DeviceFormFactor.TABLET, 0xFF06B6D4, 0xFF3B82F6, "One UI 8.0")
    )

    fun findByModelCode(code: String): GalaxyModel {
        val clean = code.uppercase().trim()
        return allModels.firstOrNull { clean.startsWith(it.modelCode.dropLast(1)) }
            ?: allModels.first { it.modelCode == "SM-S938B" }
    }
}
