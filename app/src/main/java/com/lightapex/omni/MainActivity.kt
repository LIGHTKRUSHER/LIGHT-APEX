package com.lightapex.omni

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private var webView: WebView? = null

    private val shizukuListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        val granted = grantResult == PackageManager.PERMISSION_GRANTED
        runOnUiThread {
            webView?.evaluateJavascript(
                "if(window.onShizukuResult) onShizukuResult($granted);",
                null
            )
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { Shizuku.addRequestPermissionResultListener(shizukuListener) } catch (_: Throwable) {}
        try {
            window.statusBarColor = Color.parseColor("#05050A")
            window.navigationBarColor = Color.parseColor("#0A0A14")
            val wv = WebView(this)
            wv.setBackgroundColor(Color.parseColor("#05050A"))
            wv.settings.javaScriptEnabled = true
            wv.settings.domStorageEnabled = true
            wv.settings.allowFileAccess = true
            wv.settings.cacheMode = WebSettings.LOAD_NO_CACHE
            wv.webViewClient = WebViewClient()
            wv.addJavascriptInterface(ApexBridge(), "ApexNative")
            wv.loadUrl("file:///android_asset/index.html")
            webView = wv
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

    override fun onDestroy() {
        try { Shizuku.removeRequestPermissionResultListener(shizukuListener) } catch (_: Throwable) {}
        super.onDestroy()
    }

    inner class ApexBridge {
        @JavascriptInterface
        fun openUrl(url: String) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            } catch (_: Throwable) {}
        }

        @JavascriptInterface
        fun getTelemetry(): String {
            return try {
                val mode = ShellExecutor.getAccessMode()
                val tempRaw = ShellExecutor.exec("dumpsys battery 2>/dev/null | awk -F': ' '/temperature:/ {print \$2; exit}'").trim().toIntOrNull() ?: 350
                val batLvl = ShellExecutor.exec("dumpsys battery 2>/dev/null | awk -F': ' '/level:/ {print \$2; exit}'").trim().toIntOrNull() ?: 85
                val memAvailKb = ShellExecutor.exec("awk '/MemAvailable:/ {print \$2; exit}' /proc/meminfo").trim().toLongOrNull() ?: 2097152L
                val memTotalKb = ShellExecutor.exec("awk '/MemTotal:/ {print \$2; exit}' /proc/meminfo").trim().toLongOrNull() ?: 4194304L
                val resInfo = ShellExecutor.exec("wm size 2>/dev/null | awk -F': ' '{print \$NF; exit}'").trim()
                val dpiInfo = ShellExecutor.exec("wm density 2>/dev/null | awk -F': ' '{print \$NF; exit}'").trim()
                val hzInfo = ShellExecutor.exec("settings get system peak_refresh_rate 2>/dev/null").trim()
                val ptrInfo = ShellExecutor.exec("settings get system pointer_speed 2>/dev/null").trim()
                val model = "${Build.MANUFACTURER.uppercase()} ${Build.MODEL}"
                JSONObject().apply {
                    put("accessMode", mode)
                    put("tempC", tempRaw / 10)
                    put("batLvl", batLvl)
                    put("ramFreeMb", memAvailKb / 1024)
                    put("ramTotalMb", memTotalKb / 1024)
                    put("res", if (resInfo.contains("x")) resInfo else "720x1600")
                    put("dpi", if (dpiInfo.toIntOrNull() != null) dpiInfo else "320")
                    put("hz", if (hzInfo.toFloatOrNull() != null) "${hzInfo.toFloat().toInt()}Hz" else "90Hz")
                    put("ptr", if (ptrInfo.toIntOrNull() != null) ptrInfo else "0")
                    put("device", model)
                    put("android", "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
                }.toString()
            } catch (_: Throwable) {
                """{"accessMode":"STANDBY","tempC":35,"batLvl":85,"ramFreeMb":2048,"ramTotalMb":4096,"res":"720x1600","dpi":"320","hz":"90Hz","ptr":"0","device":"ANDROID","android":"SDK 31"}"""
            }
        }

        @JavascriptInterface
        fun requestShizuku(): String = ShellExecutor.requestShizukuPermission(1001)

        @JavascriptInterface
        fun runCustomCommand(cmd: String): String = ShellExecutor.exec(cmd)

        @JavascriptInterface
        fun setPointerManual(ptrVal: Int, tapMs: Int): String {
            val safePtr = ptrVal.coerceIn(-7, 7)
            val safeTap = tapMs.coerceIn(100, 400)
            val res = ShellExecutor.exec("settings put system pointer_speed $safePtr; settings put secure long_press_timeout $safeTap; settings put secure multi_press_timeout $safeTap")
            val verifiedPtr = ShellExecutor.exec("settings get system pointer_speed").trim()
            return if (res.startsWith("ERR:")) res else "VERIFIED POINTER: Speed=$verifiedPtr | TapDelay=${safeTap}ms"
        }

        @JavascriptInterface
        fun setDisplayOverride(res: String, dpi: String): String {
            val cmds = mutableListOf<String>()
            if (res == "reset") cmds.add("wm size reset") else if (res.contains("x")) cmds.add("wm size $res")
            if (dpi == "reset") cmds.add("wm density reset") else if (dpi.toIntOrNull() != null) cmds.add("wm density $dpi")
            if (cmds.isEmpty()) return "ERR: Invalid display parameters."
            val execRes = ShellExecutor.exec(cmds.joinToString("; "))
            val curSize = ShellExecutor.exec("wm size").trim()
            val curDpi = ShellExecutor.exec("wm density").trim()
            return if (execRes.startsWith("ERR:")) execRes else "DISPLAY UPDATED:\n$curSize | $curDpi"
        }

        @JavascriptInterface
        fun manageApp(action: String, pkg: String): String {
            if (pkg.isBlank() || pkg == "all") return "ERR: Please select or enter a valid package name!"
            return when (action) {
                "dex_speed" -> ShellExecutor.exec("cmd package compile -m speed -f $pkg")
                "dex_everything" -> ShellExecutor.exec("cmd package compile -m everything -f $pkg")
                "dex_reset" -> ShellExecutor.exec("cmd package compile --reset $pkg")
                "force_stop" -> ShellExecutor.exec("am force-stop $pkg")
                "suspend" -> ShellExecutor.exec("pm suspend --user 0 $pkg")
                "unsuspend" -> ShellExecutor.exec("pm unsuspend --user 0 $pkg")
                "disable" -> ShellExecutor.exec("pm disable-user --user 0 $pkg")
                "enable" -> ShellExecutor.exec("pm enable $pkg")
                "bg_restrict" -> ShellExecutor.exec("cmd appops set $pkg RUN_IN_BACKGROUND ignore; cmd appops set $pkg RUN_ANY_IN_BACKGROUND ignore")
                "bg_allow" -> ShellExecutor.exec("cmd appops set $pkg RUN_IN_BACKGROUND allow; cmd appops set $pkg RUN_ANY_IN_BACKGROUND allow")
                "standby_active" -> ShellExecutor.exec("am set-standby-bucket $pkg active")
                "launch" -> ShellExecutor.exec("monkey -p $pkg -c android.intent.category.LAUNCHER 1")
                else -> "ERR: Unknown action."
            }
        }

        @JavascriptInterface
        fun runQuickTool(toolId: String): String {
            return when (toolId) {
                "trim_cache" -> ShellExecutor.exec("pm trim-caches 4096M; sync")
                "kill_bg" -> ShellExecutor.exec("am kill-all")
                "doze_force" -> ShellExecutor.exec("dumpsys deviceidle force-idle")
                "doze_unforce" -> ShellExecutor.exec("dumpsys deviceidle unforce")
                "net_1111" -> ShellExecutor.exec("settings put global wifi_scan_always_enabled 0; settings put global ble_scan_always_enabled 0; settings put global private_dns_mode hostname; settings put global private_dns_specifier one.one.one.one")
                "net_adguard" -> ShellExecutor.exec("settings put global private_dns_mode hostname; settings put global private_dns_specifier https://adguard-dns.com")
                "net_reset" -> ShellExecutor.exec("settings put global wifi_scan_always_enabled 1; settings put global ble_scan_always_enabled 1; settings put global private_dns_mode opportunistic")
                "hz_overlay_on" -> ShellExecutor.exec("settings put global show_refresh_rate 1")
                "hz_overlay_off" -> ShellExecutor.exec("settings put global show_refresh_rate 0")
                "thermal_unlock" -> ShellExecutor.exec("cmd thermalservice override-status 0")
                "thermal_reset" -> ShellExecutor.exec("cmd thermalservice reset")
                "daemon_start" -> {
                    try {
                        val i = Intent(this@MainActivity, DaemonService::class.java)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
                        "OK: Background Daemon Guard STARTED."
                    } catch (e: Throwable) { "ERR: ${e.message}" }
                }
                "daemon_stop" -> {
                    try {
                        stopService(Intent(this@MainActivity, DaemonService::class.java))
"OK: Background Daemon Guard STOPPED."
} catch (e: Throwable) { "ERR: ${e.message}" }
}
"bank_mode_on" -> ShellExecutor.exec("settings put global show_refresh_rate 0; settings put global window_animation_scale 1.0; settings put global transition_animation_scale 1.0; settings put global animator_duration_scale 1.0; cmd power set-fixed-performance-mode-enabled false; cmd thermalservice reset")
"restore_screen" -> ShellExecutor.exec("wm size reset; wm density reset; settings put system peak_refresh_rate 60; settings put system min_refresh_rate 60")
else -> "OK"
}
}
@JavascriptInterface
fun applyConfig(jsonStr: String): String {
return try {
val obj = JSONObject(jsonStr)
val targetPkg = obj.optString("targetPkg", "all")
val fps = obj.optString("fps", "120")
val scale = obj.optString("scale", "1.0")
val driver = obj.optInt("driver", 1)
val animScale = obj.optString("animScale", "0.0")
val frameboost = obj.optBoolean("frameboost", true)
val daemon = obj.optBoolean("daemon", true)
val sustainedPerf = obj.optBoolean("sustainedPerf", true)
val thermalUnlock = obj.optBoolean("thermalUnlock", false)
val disableBlur = obj.optBoolean("disableBlur", true)
val highContrast = obj.optBoolean("highContrast", false)
val keepScreen = obj.optBoolean("keepScreen", true)
val netLock = obj.optBoolean("netLock", true)
val autoLaunch = obj.optBoolean("autoLaunch", false)
val ptrSpeed = obj.optInt("ptrSpeed", 3).coerceIn(-7, 7)
val tapTimeout = obj.optInt("tapTimeout", 160).coerceIn(100, 400)
getSharedPreferences("light_apex_prefs", Context.MODE_PRIVATE).edit()
.putBoolean("engine_active", true)
.putBoolean("daemon_enabled", daemon)
.putString("target_pkg", targetPkg)
.putString("fps_target", fps)
.apply()
val cmds = mutableListOf(
"settings put system pointer_speed $ptrSpeed",
"settings put secure long_press_timeout $tapTimeout",
"settings put secure multi_press_timeout $tapTimeout",
"settings put system peak_refresh_rate $fps",
"settings put global peak_refresh_rate $fps",
"settings put system min_refresh_rate $fps",
"settings put system user_refresh_rate $fps",
"settings put global window_animation_scale $animScale",
"settings put global transition_animation_scale $animScale",
"settings put global animator_duration_scale $animScale",
"settings put global disable_window_blurs ${if (disableBlur) 1 else 0}",
"settings put secure high_text_contrast_enabled ${if (highContrast) 1 else 0}"
)
if (keepScreen) cmds.add("settings put system screen_off_timeout 1800000")
if (netLock) {
cmds.add("settings put global wifi_scan_always_enabled 0")
cmds.add("settings put global ble_scan_always_enabled 0")
}
val baseGames = "com.mobile.legends,com.dts.freefireth,com.dts.freefiremax,com.tencent.ig,com.pubg.imobile,com.garena.game.codm,com.miHoYo.GenshinImpact"
val optPkgs = if (targetPkg != "all") "$targetPkg,$baseGames" else baseGames
when (driver) {
1 -> {
cmds.add("settings put global updatable_driver_all_apps 1")
cmds.add("settings put global game_driver_opt_in_apps $optPkgs")
}
2 -> cmds.add("settings put global angle_gl_driver_all_angle 1")
else -> {
cmds.add("settings put global updatable_driver_all_apps 0")
cmds.add("settings put global angle_gl_driver_all_angle 0")
}
}
cmds.add("cmd power set-fixed-performance-mode-enabled $sustainedPerf")
if (thermalUnlock) cmds.add("cmd thermalservice override-status 0")
if (targetPkg != "all") {
cmds.add(if (scale == "1.0") "cmd game downscale disable $targetPkg" else "cmd game downscale $scale $targetPkg")
cmds.add(if (frameboost) "cmd game mode performance $targetPkg" else "cmd game mode standard $targetPkg")
cmds.add("am set-standby-bucket $targetPkg active")
}
cmds.add("pm trim-caches 2048M")
val res = ShellExecutor.exec(cmds.joinToString("; "))
try {
val i = Intent(this@MainActivity, DaemonService::class.java)
if (daemon) {
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
} else {
stopService(i)
}
} catch (_: Throwable) {}
if (autoLaunch && targetPkg != "all") {
ShellExecutor.exec("monkey -p $targetPkg -c android.intent.category.LAUNCHER 1")
}
val verifiedHz = ShellExecutor.exec("settings get system peak_refresh_rate").trim()
val verifiedPtr = ShellExecutor.exec("settings get system pointer_speed").trim()
if (res.startsWith("ERR:")) res else "VERIFIED ACTIVE: ${verifiedHz}Hz | PTR:$verifiedPtr | TAP:${tapTimeout}ms | DAEMON:${if(daemon) "ON" else "OFF"}"
} catch (e: Throwable) {
"ERR: ${e.message}"
}
}
@JavascriptInterface
fun restoreDefault(targetPkg: String): String {
getSharedPreferences("light_apex_prefs", Context.MODE_PRIVATE).edit().putBoolean("engine_active", false).apply()
try { stopService(Intent(this@MainActivity, DaemonService::class.java)) } catch (_: Throwable) {}
val cmds = mutableListOf(
"settings put system pointer_speed 0",
"settings put secure long_press_timeout 400",
"settings put secure multi_press_timeout 300",
"settings put system peak_refresh_rate 60",
"settings put system min_refresh_rate 60",
"settings put system screen_off_timeout 60000",
"settings put global window_animation_scale 1.0",
"settings put global transition_animation_scale 1.0",
"settings put global animator_duration_scale 1.0",
"settings put global disable_window_blurs 0",
"settings put secure high_text_contrast_enabled 0",
"settings put global updatable_driver_all_apps 0",
"settings put global angle_gl_driver_all_angle 0",
"settings put global wifi_scan_always_enabled 1",
"settings put global ble_scan_always_enabled 1",
"settings put global private_dns_mode opportunistic",
"settings put global show_refresh_rate 0",
"cmd power set-fixed-performance-mode-enabled false",
"cmd thermalservice reset",
"wm size reset",
"wm density reset"
)
if (targetPkg != "all") {
cmds.add("cmd game downscale disable $targetPkg")
cmds.add("cmd game mode standard $targetPkg")
}
val r = ShellExecutor.exec(cmds.joinToString("; "))
return if (r.startsWith("ERR:")) r else "RESTORED: All 21 system parameters reverted to factory default."
}
}
}
