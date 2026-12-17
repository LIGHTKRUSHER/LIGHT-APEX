package com.lightapex.omni

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

object ShellExecutor {

    @Volatile
    private var rootCache: Boolean? = null

    @Volatile
    private var rootCheckedAt: Long = 0L

    @Volatile
    private var cachedNewProcess: java.lang.reflect.Method? = null

    fun isRootAvailable(): Boolean {
        val now = System.currentTimeMillis()
        val cached = rootCache
        if (cached != null && now - rootCheckedAt < 300_000L) return cached
        val result = try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            val out = BufferedReader(InputStreamReader(p.inputStream)).use { it.readText() }
            p.waitFor()
            out.contains("uid=0")
        } catch (_: Throwable) {
            false
        }
        rootCache = result
        rootCheckedAt = now
        return result
    }

    fun invalidateRootCache() {
        rootCache = null
        rootCheckedAt = 0L
    }

    fun isShizukuRunning(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (_: Throwable) {
            false
        }
    }

    fun isShizukuReady(): Boolean {
        return try {
            Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) {
            false
        }
    }

    fun isShellReady(): Boolean = isRootAvailable() || isShizukuReady()

    fun requestShizukuPermission(code: Int): String {
        return try {
            if (!Shizuku.pingBinder()) {
                "ERR: Shizuku service is not running. Open Shizuku app & start it first."
            } else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                "OK: Shizuku (UID=2000) is already active!"
            } else {
                Shizuku.requestPermission(code)
                "INFO: Requesting Shizuku permission... Tap 'Allow always' on the popup."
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

    private fun newProcess(command: String): Process {
        if (isRootAvailable()) {
            return Runtime.getRuntime().exec(arrayOf("su", "-c", command))
        }
        val m = cachedNewProcess ?: Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        ).also {
            it.isAccessible = true
            cachedNewProcess = it
        }
        return m.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
    }

    fun exec(command: String): String {
        if (command.isBlank()) return ""
        return try {
            if (!isRootAvailable() && !isShizukuReady()) {
                return "ERR: Shizuku/Root is not active! Tap the SHIZUKU badge at the top to connect."
            }
            val proc = newProcess(command)
            val outBuilder = StringBuilder()
            val errBuilder = StringBuilder()
            val errThread = Thread {
                try {
                    proc.errorStream?.let { stream ->
                        BufferedReader(InputStreamReader(stream)).use { reader ->
                            errBuilder.append(reader.readText())
                        }
                    }
                } catch (_: Throwable) {
                }
            }
            errThread.start()
            try {
                proc.inputStream?.let { stream ->
                    BufferedReader(InputStreamReader(stream)).use { reader ->
                        outBuilder.append(reader.readText())
                    }
                }
            } catch (_: Throwable) {
            }
            try {
                proc.waitFor()
            } catch (_: Throwable) {
            }
            try {
                errThread.join(1200)
            } catch (_: Throwable) {
            }
            val out = outBuilder.toString().trim()
            val err = errBuilder.toString().trim()
            when {
                out.isNotBlank() && err.isNotBlank() -> "$out\n[WARN] $err"
                out.isNotBlank() -> out
                err.isNotBlank() -> "ERR: $err"
                else -> "OK: Executed successfully."
            }
        } catch (e: Throwable) {
            "ERR: ${e.cause?.message ?: e.message}"
        }
    }
}
