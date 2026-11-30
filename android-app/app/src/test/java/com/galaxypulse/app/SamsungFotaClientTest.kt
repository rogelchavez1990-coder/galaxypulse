package com.galaxypulse.app

import com.galaxypulse.app.data.fota.SamsungFotaClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SamsungFotaClientTest {

    @Test
    fun parseFotaXmlExtractsPdaAndAndroidVersion() {
        val sampleXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <versioninfo>
                <firmware>
                    <version>
                        <latest o="16">S938BXXU2BYK2/S938BOXM2BYK2/S938BXXU2BYK2</latest>
                    </version>
                </firmware>
            </versioninfo>
        """.trimIndent()

        val parsed = SamsungFotaClient.parseFotaXml(sampleXml)
        assertNotNull(parsed)
        assertEquals("S938BXXU2BYK2", parsed!!.first)
        assertEquals("16", parsed.second)
        assertEquals("One UI 8.0", SamsungFotaClient.mapOneUiFromAndroid(parsed.second))
    }

    @Test
    fun parseFotaXmlReturnsNullOnMissingTag() {
        assertNull(SamsungFotaClient.parseFotaXml("<versioninfo></versioninfo>"))
    }

    @Test
    fun parseSamsungDocHtmlExtractsMetadataAndBullets() {
        val html = """
            <html><body>
            <p>Release Date : 2026-10-18</p>
            <p>Security patch level : 2026-10-01</p>
            <ul>
                <li>Overall stability of functions improved and thermal management refined.</li>
                <li>The security of your device has been improved with the latest patch.</li>
            </ul>
            </body></html>
        """.trimIndent()

        val meta = SamsungFotaClient.parseSamsungDocHtml(html)
        assertEquals("2026-10-18", meta.releaseDate)
        assertEquals("2026-10-01", meta.securityPatch)
        assertTrue(meta.bullets.size >= 2)
    }
}
