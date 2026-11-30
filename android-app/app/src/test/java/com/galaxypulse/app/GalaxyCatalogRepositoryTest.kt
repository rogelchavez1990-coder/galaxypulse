package com.galaxypulse.app

import com.galaxypulse.app.data.catalog.GalaxyCatalogRepository
import com.galaxypulse.app.data.model.GalaxySeries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GalaxyCatalogRepositoryTest {

    @Test
    fun catalogHasComprehensiveSeriesCoverageAndUniqueCodes() {
        val models = GalaxyCatalogRepository.allModels
        assertTrue(models.size >= 100)
        assertEquals(models.size, models.map { it.modelCode }.distinct().size)

        val representedSeries = models.map { it.series }.toSet()
        assertTrue(GalaxySeries.S in representedSeries)
        assertTrue(GalaxySeries.Z in representedSeries)
        assertTrue(GalaxySeries.NOTE in representedSeries)
        assertTrue(GalaxySeries.A in representedSeries)
        assertTrue(GalaxySeries.M in representedSeries)
        assertTrue(GalaxySeries.TAB in representedSeries)
        assertTrue(GalaxySeries.XCOVER in representedSeries)
    }

    @Test
    fun findByModelCodeMatchesRegionalVariantsAndPreservesCode() {
        val usUltra = GalaxyCatalogRepository.findByModelCode("sm-s928u1")
        assertEquals("Galaxy S24 Ultra", usUltra.marketingName)
        assertEquals("SM-S928U1", usUltra.modelCode)

        val tabCell = GalaxyCatalogRepository.findByModelCode("SM-X926B")
        assertEquals("Galaxy Tab S10 Ultra", tabCell.marketingName)
        assertEquals("SM-X926B", tabCell.modelCode)

        val fallback = GalaxyCatalogRepository.findByModelCode("UNKNOWN-DEVICE")
        assertEquals("SM-S938B", fallback.modelCode)
    }
}
