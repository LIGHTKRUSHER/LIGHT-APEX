package com.lightapex.omni

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

object ShellExecutor {
    fun isRootAvailable(): Boolean {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            p.waitFor() == 0
        } catch (_: Throwable) { false }
    }

    fun isShizukuRunning(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (_: Throwable) { false }
    }

    fun isShizukuReady(): Boolean {
        return try {
            Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) { false }
    }

    fun requestShizukuPermission(code: Int): String {
        return try {
            if (!Shizuku.pingBinder()) {
                "ERR: Aplikasi Shizuku belum berjalan! Buka Shizuku dulu lalu aktifkan."
            } else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                "OK: Shizuku (UID=2000) sudah aktif!"
            } else {
                Shizuku.requestPermission(code)
                "INFO: Meminta izin Shizuku... Ketuk 'Izinkan selalu' pada popup."
            }
        } catch (e: Throwable) {
            "ERR: ${e.message}"
        }
    }

    fun getAccessMode(): String {
        return when {
            isRootAvailable() -> "ROOT (UID=0)"
            isShizukuReady() -> "SHIZUKU (UID=2000)"
            isShizukuRunning() -> "SHIZUKU LOCKED (TAP)"
            else -> "STANDBY (NO SHIZUKU)"
        }
    }

    fun exec(command: String): String {
        if (command.isBlank()) return ""
        return try {
            val proc: Process = when {
                isRootAvailable() -> Runtime.getRuntime().exec(arrayOf("su", "-c", command))
                isShizukuReady() -> {
                    val m = Shizuku::class.java.getDeclaredMethod(
                        "newProcess",
                        Array<String>::class.java,
                        Array<String>::class.java,
                        String::class.java
                    )
                    m.isAccessible = true
                    m.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
                }
                else -> return "ERR: Shizuku/Root belum aktif! Ketuk badge di pojok kanan atas untuk menghubungkan Shizuku."
            }
            val out = BufferedReader(InputStreamReader(proc.inputStream)).readText()
            val err = BufferedReader(InputStreamReader(proc.errorStream)).readText()
            proc.waitFor()
            when {
                out.isNotBlank() && err.isNotBlank() -> "${out.trim()}\n[WARN] ${err.trim()}"
                out.isNotBlank() -> out.trim()
                err.isNotBlank() -> "ERR: ${err.trim()}"
                else -> "OK: Executed successfully."
            }
        } catch (e: Throwable) {
            "ERR: ${e.cause?.message ?: e.message}"
        }
    }
}
