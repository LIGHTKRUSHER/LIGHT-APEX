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

    fun isShizukuReady(): Boolean {
        return try {
            Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) { false }
    }

    fun requestShizukuPermission(code: Int) {
        try {
            if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(code)
            }
        } catch (_: Throwable) {}
    }

    fun getAccessMode(): String {
        return when {
            isRootAvailable() -> "ROOT (UID=0)"
            isShizukuReady() -> "SHIZUKU (UID=2000)"
            else -> "STANDBY (NON-ROOT)"
        }
    }

    fun exec(command: String): String {
        if (command.isBlank()) return ""
        return try {
            val cmdArr = if (isRootAvailable()) arrayOf("su", "-c", command) else arrayOf("sh", "-c", command)
            val proc = Runtime.getRuntime().exec(cmdArr)
            val out = BufferedReader(InputStreamReader(proc.inputStream)).readText()
            val err = BufferedReader(InputStreamReader(proc.errorStream)).readText()
            proc.waitFor()
            if (out.isNotBlank()) out.trim() else if (err.isNotBlank()) "ERR: ${err.trim()}" else "OK"
        } catch (e: Throwable) {
            "ERR: ${e.message}"
        }
    }
}

