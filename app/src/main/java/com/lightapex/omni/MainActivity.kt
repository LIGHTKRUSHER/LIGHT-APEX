package com.lightapex.omni

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            window.statusBarColor = Color.parseColor("#06060C")
            window.navigationBarColor = Color.parseColor("#06060C")
            val wv = WebView(this)
            wv.setBackgroundColor(Color.parseColor("#06060C"))
            wv.settings.javaScriptEnabled = true
            wv.settings.domStorageEnabled = true
            wv.settings.allowFileAccess = true
            wv.settings.cacheMode = WebSettings.LOAD_NO_CACHE
            wv.webViewClient = WebViewClient()
            wv.addJavascriptInterface(ApexBridge(), "ApexNative")
            wv.loadUrl("file:///android_asset/index.html")
            setContentView(wv)
        } catch (e: Throwable) {
            val tv = TextView(this)
            tv.setBackgroundColor(Color.BLACK)
            tv.setTextColor(Color.RED)
            tv.setPadding(32, 64, 32, 32)
            tv.text = "SAFE FALLBACK:\n${e.stackTraceToString()}"
            setContentView(tv)
        }
    }

    inner class ApexBridge {
        @JavascriptInterface
        fun getTelemetry(): String {
            return try {
                val mode = ShellExecutor.getAccessMode()
                val tempRaw = ShellExecutor.exec("dumpsys battery 2>/dev/null | awk -F': ' '/temperature:/ {print \$2; exit}'").trim().toIntOrNull() ?: 350
                val memAvailKb = ShellExecutor.exec("awk '/MemAvailable:/ {print \$2; exit}' /proc/meminfo").trim().toLongOrNull() ?: 2097152L
                val resInfo = ShellExecutor.exec("wm size 2>/dev/null | awk -F': ' '{print \$2; exit}'").trim()
                JSONObject().apply {
                    put("accessMode", mode)
                    put("tempC", tempRaw / 10)
                    put("ramFreeMb", memAvailKb / 1024)
                    put("res", if (resInfo.isNotEmpty()) resInfo else "1080x2400")
                }.toString()
            } catch (_: Throwable) {
                """{"accessMode":"STANDBY","tempC":36,"ramFreeMb":2048,"res":"1080P"}"""
            }
        }

        @JavascriptInterface
        fun requestShizuku() {
            ShellExecutor.requestShizukuPermission(1001)
        }

        @JavascriptInterface
        fun runCustomCommand(cmd: String): String = ShellExecutor.exec(cmd)

        @JavascriptInterface
        fun runQuickTool(toolId: String, targetPkg: String): String {
            return when (toolId) {
                "trim_cache" -> { ShellExecutor.exec("pm trim-caches 1024M; sync"); "TOOL: Deep Cache 1GB dibersihkan!" }
                "dex_speed" -> if (targetPkg == "all") "TOOL: Pilih 1 game dulu!" else { ShellExecutor.exec("cmd package compile -m speed -f $targetPkg"); "TOOL: Dex2oat Speed selesai!" }
                "kill_bg" -> { ShellExecutor.exec("am kill-all"); "TOOL: Background apps dibersihkan!" }
                "doze_force" -> { ShellExecutor.exec("dumpsys deviceidle force-idle"); "TOOL: Deep Doze aktif!" }
                "net_flush" -> { ShellExecutor.exec("settings put global wifi_scan_always_enabled 0"); "TOOL: Wi-Fi Scan dikunci!" }
                else -> "TOOL: Selesai."
            }
        }

        @JavascriptInterface
        fun applyConfig(jsonStr: String): String {
            return try {
                val obj = JSONObject(jsonStr)
                val targetPkg = obj.optString("targetPkg", "com.garena.game.codm")
                val fps = obj.optString("fps", "60")
                val scale = obj.optString("scale", "1.0")
                val driver = obj.optInt("driver", 1)
                val frameboost = obj.optBoolean("frameboost", true)
                val daemon = obj.optBoolean("daemon", true)
                val animZero = obj.optBoolean("animZero", false)
                val aimSens = obj.optInt("aimSens", 60)
                val snapCurve = obj.optInt("snapCurve", 55)

                getSharedPreferences("light_apex_prefs", Context.MODE_PRIVATE).edit()
                    .putBoolean("engine_active", true)
                    .putBoolean("daemon_enabled", daemon)
                    .putString("target_pkg", targetPkg)
                    .putString("fps_target", fps)
                    .apply()

                val ptrSpeed = ((aimSens - 50) / 8).coerceIn(-6, 6)
                val tapTimeout = (260 - snapCurve).coerceIn(140, 260)
                val cmds = mutableListOf(
                    "settings put system pointer_speed $ptrSpeed",
                    "settings put secure long_press_timeout $tapTimeout",
                    "settings put system peak_refresh_rate $fps",
                    "settings put global peak_refresh_rate $fps"
                )
                if (animZero) {
                    cmds.add("settings put global window_animation_scale 0.25")
                    cmds.add("settings put global transition_animation_scale 0.25")
                    cmds.add("settings put global animator_duration_scale 0.25")
                }
                val optPkgs = if (targetPkg != "all") "$targetPkg,com.garena.game.codm,com.dts.freefireth,com.tencent.ig,com.mobile.legends" else "com.garena.game.codm,com.dts.freefireth,com.tencent.ig,com.mobile.legends"
                if (driver == 1) cmds.add("settings put global game_driver_opt_in_apps $optPkgs")
                else if (driver == 2) cmds.add("settings put global angle_gl_driver_all_angle 1")

                if (targetPkg != "all") {
                    cmds.add(if (scale == "1.0") "cmd game downscale disable $targetPkg" else "cmd game downscale $scale $targetPkg")
                    cmds.add(if (frameboost) "cmd game mode performance $targetPkg" else "cmd game mode standard $targetPkg")
                }
                cmds.add("pm trim-caches 512M")
                val res = ShellExecutor.exec(cmds.joinToString("; "))
                try {
                    val i = Intent(this@MainActivity, DaemonService::class.java)
                    if (daemon) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
                    } else {
                        stopService(i)
                    }
                } catch (_: Throwable) {}
                if (res.startsWith("ERR:")) res else "OK: LIGHT APEX v3.8-OMNI APPLIED!"
            } catch (e: Throwable) {
                "ERR: ${e.message}"
            }
        }

        @JavascriptInterface
        fun restoreDefault(targetPkg: String): String {
            getSharedPreferences("light_apex_prefs", Context.MODE_PRIVATE).edit().putBoolean("engine_active", false).apply()
            try { stopService(Intent(this@MainActivity, DaemonService::class.java)) } catch (_: Throwable) {}
            ShellExecutor.exec("settings put system pointer_speed 0; settings put system peak_refresh_rate 60; settings put global window_animation_scale 1.0; settings put global transition_animation_scale 1.0; settings put global animator_duration_scale 1.0")
            return "RESTORED: Kembali standar pabrik."
        }
    }
}

