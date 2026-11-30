package com.galaxypulse.app.data.fota

import com.galaxypulse.app.data.model.FirmwareUpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Consulta directamente los servidores FOTA públicos de Samsung (fota-cloud-dn.ospserver.net)
 * y extrae notas de doc.samsungmobile.com.
 */
class SamsungFotaClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun fetchLatestFirmware(
        modelCode: String,
        csc: String,
        installedBuild: String
    ): FirmwareUpdateInfo = withContext(Dispatchers.IO) {
        val cleanModel = modelCode.uppercase().trim()
        val cleanCsc = csc.uppercase().trim().ifBlank { "EUX" }
        val xmlUrl = "https://fota-cloud-dn.ospserver.net/firmware/$cleanCsc/$cleanModel/version.xml"
        val testXmlUrl = "https://fota-cloud-dn.ospserver.net/firmware/$cleanCsc/$cleanModel/version.test.xml"
        val docUrl = "https://doc.samsungmobile.com/$cleanModel/$cleanCsc/doc.html"

        try {
            val xml = executeGet(xmlUrl)
            val parsed = parseFotaXml(xml)
                ?: error("Respuesta FOTA sin etiqueta <latest>")

            val testXml = runCatching { executeGet(testXmlUrl) }.getOrNull()
            val testLatest = testXml?.let { parseFotaXml(it)?.first }

            val docHtml = runCatching { executeGet(docUrl) }.getOrNull()
            val docMeta = docHtml?.let { parseSamsungDocHtml(it) }

            val latestPda = parsed.first
            val androidVer = parsed.second

            val cleanInstalled = installedBuild.trim()
            val isNewer = latestPda.isNotBlank() &&
                cleanInstalled.isNotBlank() &&
                !cleanInstalled.contains(latestPda, ignoreCase = true)

            FirmwareUpdateInfo(
                modelCode = cleanModel,
                csc = cleanCsc,
                installedBuild = cleanInstalled.ifBlank { "No detectada" },
                latestBuild = latestPda,
                testBuild = testLatest,
                androidVersion = "Android $androidVer",
                oneUiVersion = mapOneUiFromAndroid(androidVer),
                securityPatch = docMeta?.securityPatch ?: "Último boletín SMR",
                releaseDate = docMeta?.releaseDate ?: "Consultado en vivo en FOTA Samsung",
                updateAvailable = isNewer,
                changelogHighlights = docMeta?.bullets?.takeIf { it.isNotEmpty() } ?: listOf(
                    "Parche de seguridad mensual de Samsung (SMR) y correcciones CVE/SVE.",
                    "Mejoras de estabilidad general, módem y gestión térmica en One UI.",
                    "Consulta las notas oficiales completas para $cleanModel ($cleanCsc) en doc.samsungmobile.com."
                ),
                officialDocUrl = docUrl,
                source = xmlUrl
            )
        } catch (e: Exception) {
            FirmwareUpdateInfo(
                modelCode = cleanModel,
                csc = cleanCsc,
                installedBuild = installedBuild.ifBlank { "No detectada" },
                latestBuild = "No disponible ($cleanCsc)",
                testBuild = null,
                androidVersion = "Android",
                oneUiVersion = "One UI",
                securityPatch = "Requiere conexión o CSC válido",
                releaseDate = "Sin respuesta de FOTA Samsung",
                updateAvailable = false,
                changelogHighlights = listOf(
                    "No se pudo obtener version.xml para $cleanModel con CSC $cleanCsc (${e.localizedMessage ?: "sin red"}).",
                    "Prueba cambiar el código CSC (ej. EUX, OXM, MXO, TPA, XAA) o verifica tu conexión."
                ),
                officialDocUrl = docUrl,
                source = "Sin conexión ($xmlUrl)"
            )
        }
    }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "GalaxyPulse/1.1 (Android)")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("HTTP ${response.code}")
            return response.body?.string() ?: ""
        }
    }

    companion object {
        data class DocMetadata(
            val releaseDate: String?,
            val securityPatch: String?,
            val bullets: List<String>
        )

        fun parseFotaXml(xml: String): Pair<String, String>? {
            val latestMatch = Regex("""<latest([^>]*)>([^<]+)</latest>""").find(xml) ?: return null
            val attrs = latestMatch.groupValues[1]
            val fullBuild = latestMatch.groupValues[2].trim()
            val pda = fullBuild.substringBefore("/").trim()
            if (pda.isBlank()) return null
            val androidVer = Regex("""o="(\d+)"""").find(attrs)?.groupValues?.get(1) ?: "16"
            return pda to androidVer
        }

        fun parseSamsungDocHtml(html: String): DocMetadata {
            val plain = html
                .replace(Regex("""<script[^>]*>[\s\S]*?</script>""", RegexOption.IGNORE_CASE), "\n")
                .replace(Regex("""<style[^>]*>[\s\S]*?</style>""", RegexOption.IGNORE_CASE), "\n")
                .replace(Regex("""<(br|li|p|div|tr)[^>]*>""", RegexOption.IGNORE_CASE), "\n")
                .replace(Regex("""<[^>]+>"""), " ")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&#39;", "'")

            val lines = plain.lineSequence()
                .map { it.replace(Regex("\\s+"), " ").trim() }
                .filter { it.isNotBlank() }
                .toList()

            val releaseDate = lines.firstOrNull {
                it.contains("Release Date", ignoreCase = true) || it.contains("Fecha de lanzamiento", ignoreCase = true)
            }?.substringAfter(":")?.trim()?.takeIf { it.length in 4..32 }

            val secPatch = lines.firstOrNull {
                it.contains("Security patch level", ignoreCase = true) || it.contains("Nivel de parche", ignoreCase = true)
            }?.substringAfter(":")?.trim()?.takeIf { it.length in 4..32 }

            val bullets = lines.filter { line ->
                line.length in 22..200 &&
                    (line.startsWith("•") || line.startsWith("-") ||
                        line.contains("stability", ignoreCase = true) ||
                        line.contains("security", ignoreCase = true) ||
                        line.contains("seguridad", ignoreCase = true) ||
                        line.contains("estabilidad", ignoreCase = true) ||
                        line.contains("improved", ignoreCase = true) ||
                        line.contains("mejor", ignoreCase = true) ||
                        line.contains("camera", ignoreCase = true) ||
                        line.contains("battery", ignoreCase = true))
            }.map { it.trimStart('•', '-', ' ') }.distinct().take(5)

            return DocMetadata(releaseDate = releaseDate, securityPatch = secPatch, bullets = bullets)
        }

        fun mapOneUiFromAndroid(androidVer: String): String = when (androidVer.trim()) {
            "17" -> "One UI 8.5 / 9.0"
            "16" -> "One UI 8.0"
            "15" -> "One UI 7.0"
            "14" -> "One UI 6.1"
            "13" -> "One UI 5.1"
            "12" -> "One UI 4.1"
            else -> "One UI"
        }
    }
}
