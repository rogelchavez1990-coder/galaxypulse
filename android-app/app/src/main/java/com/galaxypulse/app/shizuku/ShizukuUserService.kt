package com.galaxypulse.app.shizuku

import android.os.Process
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/**
 * Servicio privilegiado ejecutado dentro de Shizuku (ADB UID 2000 o root UID 0).
 */
class ShizukuUserService : IShellService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun getUid(): Int = Process.myUid()

    override fun runCommand(command: String): String {
        return try {
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(true)
                .start()
            val output = StringBuilder()
            val readerThread = Thread {
                try {
                    BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                        var line: String?
                        while (reader.readLine().also { line = it } != null) {
                            if (output.length < 250_000) {
                                output.append(line).append('\n')
                            }
                        }
                    }
                } catch (_: Exception) {
                }
            }
            readerThread.start()
            val finished = process.waitFor(12, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                readerThread.join(500)
                return "${output.toString().trim()}\n[Tiempo límite de 12s alcanzado]".trim()
            }
            readerThread.join(1000)
            output.toString().trim()
        } catch (e: Exception) {
            "ERROR: ${e.message}"
        }
    }
}
