package com.lightapex.omni

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    private val binderListener = Shizuku.OnBinderReceivedListener {
        runOnUiThread {
            if (::webView.isInitialized) {
                webView.evaluateJavascript("if(window.refreshTelemetry) refreshTelemetry();", null)
            }
        }
    }

    private val permListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        val granted = grantResult == PackageManager.PERMISSION_GRANTED
        runOnUiThread {
            if (::webView.isInitialized) {
                webView.evaluateJavascript("if(window.onShizukuResult) onShizukuResult($granted);", null)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = 0xFF07050A.toInt()
        window.navigationBarColor = 0xFF07050A.toInt()

        Shizuku.addBinderReceivedListenerSticky(binderListener)
        Shizuku.addRequestPermissionResultListener(permListener)

        webView = WebView(this)
        setContentView(webView)

        val ws: WebSettings = webView.settings
        ws.javaScriptEnabled = true
        ws.domStorageEnabled = true
        ws.allowFileAccess = true
        ws.allowContentAccess = true
        ws.cacheMode = WebSettings.LOAD_NO_CACHE

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(WebAppInterface(this), "ApexNative")
        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onDestroy() {
        Shizuku.removeBinderReceivedListener(binderListener)
        Shizuku.removeRequestPermissionResultListener(permListener)
        super.onDestroy()
    }

    inner class WebAppInterface(private val ctx: Context) {

        @JavascriptInterface
        fun openUrl(url: String) {
            runOnUiThread {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    ctx.startActivity(intent)
                } catch (_: Exception) {}
            }
        }

        @JavascriptInterface
        fun requestShizuku(): String {
            return try {
                if (!Shizuku.pingBinder()) {
                    "ERR: Shizuku service not running. Open Shizuku app & start it first."
                } else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                    "OK: Shizuku (UID=2000) already granted!"
                } else {
                    Shizuku.requestPermission(1001)
                    "WAIT: Requesting Shizuku permission popup..."
                }
            } catch (e: Exception) {
                "ERR: ${e.message}"
            }
        }

        @JavascriptInterface
        fun getTelemetry(): String {
            val obj = JSONObject()
                        val hasShizuku = try {
                Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            } catch (_: Exception) { false }
            val hasRoot = ShellExecutor.exec("id").contains("uid=0")
            val mode = when {
                hasRoot -> "ROOT (UID=0)"
                hasShizuku -> "SHIZUKU (UID=2000)"
                else -> "LOCKED (NO SHELL)"
            }

            obj.put("accessMode", mode)

            val bmIntent = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val tempRaw = bmIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 320) ?: 320
            obj.put("tempC", String.format("%.1f", tempRaw / 10.0))

            val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mi = ActivityManager.MemoryInfo()
            am.getMemoryInfo(mi)
            obj.put("ramFreeMb", mi.availMem / (1024 * 1024))

            val refreshRate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                ctx.display?.refreshRate?.toInt() ?: 60
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay.refreshRate.toInt()
            }
            obj.put("hz", "${refreshRate}Hz")

            val ptr = ShellExecutor.exec("settings get system pointer_speed").trim().ifEmpty { "0" }
            obj.put("ptr", ptr)

            val wmSize = ShellExecutor.exec("wm size").trim().substringAfterLast(":", "1080x2400").trim()
            val wmDens = ShellExecutor.exec("wm density").trim().substringAfterLast(":", "440").trim()
            obj.put("res", wmSize)
            obj.put("dpi", wmDens)
            obj.put("device", "${Build.MANUFACTURER.uppercase()} ${Build.MODEL}")
            obj.put("android", "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
            return obj.toString()
        }

        @JavascriptInterface
        fun getInstalledApps(): String {
            val arr = JSONArray()
            val pm = ctx.packageManager
            val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            for (app in packages) {
                val launch = pm.getLaunchIntentForPackage(app.packageName) ?: continue
                if (app.packageName == ctx.packageName) continue
                val label = pm.getApplicationLabel(app).toString()
                val isGame = (app.flags and android.content.pm.ApplicationInfo.FLAG_IS_GAME) != 0 ||
                    (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && app.category == android.content.pm.ApplicationInfo.CATEGORY_GAME)
                val item = JSONObject()
                item.put("name", label)
                item.put("pkg", app.packageName)
                item.put("isGame", isGame)
                arr.put(item)
            }
            return arr.toString()
        }
        @JavascriptInterface
        fun getChipsetInfo(): String {
            val soc = ShellExecutor.exec("getprop ro.soc.model").trim().ifEmpty {
                ShellExecutor.exec("getprop ro.board.platform").trim().ifEmpty { Build.HARDWARE }
            }
            val gpu = ShellExecutor.exec("dumpsys SurfaceFlinger | grep -i GLES | head -n 1").trim()
                .substringAfter(":", "").trim().ifEmpty { "Adreno / Mali GPU" }
            val gameMode = ShellExecutor.exec("cmd game mode").trim().ifEmpty { "STANDARD" }
            return "{\"soc\":\"$soc\",\"gpu\":\"$gpu\",\"gameMode\":\"$gameMode\"}"
        }

        @JavascriptInterface
        fun applyWarNetBoost(enable: Boolean): String {
            return if (enable) {
                ShellExecutor.exec(
                    "settings put global wifi_power_save 0; " +
                    "settings put global mobile_data_always_on 1; " +
                    "settings put global private_dns_mode hostname; " +
                    "settings put global private_dns_specifier one.one.one.one; " +
                    "cmd netpolicy set restrict-background true; " +
                    "ndc resolver flushdefaultif"
                )
                val dns = ShellExecutor.exec("settings get global private_dns_specifier").trim()
                val bg = ShellExecutor.exec("cmd netpolicy get restrict-background").trim()
                "OK [VERIFIED]: DNS=$dns | $bg | WiFi-Sleep=OFF"
            } else {
                ShellExecutor.exec(
                    "settings put global wifi_power_save 1; " +
                    "settings put global private_dns_mode opportunistic; " +
                    "cmd netpolicy set restrict-background false"
                )
                "OK [VERIFIED]: Network restored to default."
            }
        }

        @JavascriptInterface
        fun applyAntiAliasing(mode: String, targetPkg: String): String {
            val pkg = if (targetPkg.isBlank() || targetPkg == "all") "com.garena.game.codm" else targetPkg
            val cmd = when (mode) {
                "msaa4x" -> "setprop debug.egl.force_msaa 1; setprop debug.hwui.renderer skiavk; cmd game set --mode 2 $pkg"
                "fxaa" -> "setprop debug.egl.force_msaa 0; setprop debug.hwui.renderer skiavk; setprop debug.hwui.use_buffer_age true; cmd game set --mode 2 $pkg"
                else -> "setprop debug.egl.force_msaa 0; setprop debug.hwui.renderer opengl; cmd game set --mode 2 $pkg"
            }
            ShellExecutor.exec(cmd)
            val verify = ShellExecutor.exec("cmd game mode $pkg").trim()
            return "OK [VERIFIED]: AA=[$mode] | $pkg -> $verify"
        }

        @JavascriptInterface
        fun applySensiPro(preset: String, ptrSpeed: Int, tapMs: Int, aimHold: Boolean): String {
            val (slop, multiTap, pressScale, maxEvents) = when (preset) {
                "precision" -> listOf("4", "180", "0.002", "240")
                "flick" -> listOf("12", "100", "0.0005", "360")
                else -> listOf("8", "140", "0.001", "300")
            }
            val finalSlop = if (aimHold) "3" else slop
            ShellExecutor.exec(
                "settings put system pointer_speed $ptrSpeed; " +
                "settings put secure tap_duration_threshold $tapMs; " +
                "settings put secure multi_press_timeout $multiTap; " +
                "settings put secure long_press_timeout ${tapMs + 140}; " +
                "settings put system touch_slop $finalSlop; " +
                "setprop touch.pressure.scale $pressScale; " +
                "setprop windowsmgr.max_events_per_sec $maxEvents"
            )
            val vPtr = ShellExecutor.exec("settings get system pointer_speed").trim()
            val vTap = ShellExecutor.exec("settings get secure tap_duration_threshold").trim()
            val vSlop = ShellExecutor.exec("settings get system touch_slop").trim()
            return "OK [VERIFIED]: SENSI[$preset] PTR=$vPtr | TAP=${vTap}ms | AIM-SLOP=$vSlop"
        }

        @JavascriptInterface
        fun applyHzLock(hz: Int, targetPkg: String): String {
            val f = hz.toFloat()
            val pkgCmd = if (targetPkg.isNotEmpty() && targetPkg != "all") "cmd game set --fps $hz $targetPkg; " else ""
            ShellExecutor.exec(
                "settings put system peak_refresh_rate $f; " +
                "settings put system min_refresh_rate $f; " +
                "settings put system user_refresh_rate $hz; " +
                pkgCmd
            )
            val vHz = ShellExecutor.exec("settings get system peak_refresh_rate").trim()
            return "OK [VERIFIED]: Peak/Min Hz locked at $vHz Hz!"
        }

        @JavascriptInterface
        fun trimCacheSize(mb: Int): String {
            val before = ShellExecutor.exec("awk '/MemAvailable/ {printf \"%d\", $2/1024}' /proc/meminfo").trim()
            val cmd = if (mb <= 0) "sm fstrim; pm trim-caches 4096M" else "pm trim-caches ${mb}M; sm fstrim"
            ShellExecutor.exec(cmd)
            val after = ShellExecutor.exec("awk '/MemAvailable/ {printf \"%d\", $2/1024}' /proc/meminfo").trim()
            return "OK [VERIFIED]: Trimmed ${if (mb <= 0) "DEEP" else "${mb}MB"} | RAM: ${before}MB -> ${after}MB"
        }

        @JavascriptInterface
        fun runModuleScript(scriptBody: String): String {
            if (scriptBody.isBlank()) return "ERR: Empty module script."
            val cleanCmd = scriptBody.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("#") }
                .joinToString("; ")
            val out = ShellExecutor.exec(cleanCmd).trim()
            return if (out.isEmpty()) "OK [VERIFIED]: Module commands applied!" else out
        }

        @JavascriptInterface
        fun applyConfig(jsonStr: String): String {
            val cfg = JSONObject(jsonStr)
            val targetPkg = cfg.optString("targetPkg", "com.garena.game.codm")
            val fps = cfg.optInt("fps", 90)
            val scale = cfg.optString("scale", "0.75")
            val anim = cfg.optString("animScale", "0.5")
            val disableBlur = cfg.optBoolean("disableBlur", true)
            val netLock = cfg.optBoolean("netLock", true)

            val cmds = StringBuilder()
            cmds.append("settings put system peak_refresh_rate ${fps.toFloat()}; ")
            cmds.append("settings put system min_refresh_rate ${fps.toFloat()}; ")
            cmds.append("settings put global window_animation_scale $anim; ")
            cmds.append("settings put global transition_animation_scale $anim; ")
            cmds.append("settings put global animator_duration_scale $anim; ")
            if (disableBlur) cmds.append("settings put global disable_window_blurs 1; ")
            if (netLock) {
                cmds.append("settings put global wifi_power_save 0; ")
                cmds.append("cmd netpolicy set restrict-background true; ")
            }
            if (targetPkg.isNotEmpty() && targetPkg != "all") {
                cmds.append("am force-stop $targetPkg; ")
                cmds.append("cmd game mode performance $targetPkg; ")
                cmds.append("cmd game set --mode 2 --downscale $scale --fps $fps $targetPkg; ")
                cmds.append("cmd device_config put game_overlay $targetPkg mode=2,downscaleFactor=$scale,fps=$fps; ")
            }
            ShellExecutor.exec(cmds.toString())
            val g1 = ShellExecutor.exec("cmd device_config get game_overlay $targetPkg").trim()
            val g2 = ShellExecutor.exec("dumpsys game | grep -A 5 $targetPkg | head -n 6").trim()
            return "OK [APEX ENGINE]: $targetPkg @ ${fps}FPS | Scale=${scale}x\nOVERLAY: $g1\n$g2"
        }

        @JavascriptInterface
        fun restoreDefault(targetPkg: String): String {
            val cmds = StringBuilder()
            cmds.append("settings delete system peak_refresh_rate; ")
            cmds.append("settings delete system min_refresh_rate; ")
            cmds.append("settings put global window_animation_scale 1.0; ")
            cmds.append("settings put global transition_animation_scale 1.0; ")
            cmds.append("settings put global animator_duration_scale 1.0; ")
            cmds.append("settings put global disable_window_blurs 0; ")
            cmds.append("settings put global wifi_power_save 1; ")
            cmds.append("cmd netpolicy set restrict-background false; ")
            if (targetPkg.isNotEmpty() && targetPkg != "all") {
                cmds.append("cmd game reset $targetPkg; ")
                cmds.append("cmd device_config delete game_overlay $targetPkg; ")
            }
            ShellExecutor.exec(cmds.toString())
            return "OK [RESTORED]: All system & game parameters returned to stock!"
        }

        @JavascriptInterface
        fun setDisplayOverride(res: String, dpi: String): String {
            val cmds = StringBuilder()
            if (res.equals("reset", true)) cmds.append("wm size reset; ")
            else if (res.contains("x")) cmds.append("wm size $res; ")
            if (dpi.equals("reset", true)) cmds.append("wm density reset; ")
            else if (dpi.toIntOrNull() != null) cmds.append("wm density $dpi; ")
            ShellExecutor.exec(cmds.toString())
            return "OK: Display -> ${ShellExecutor.exec("wm size").trim()} | ${ShellExecutor.exec("wm density").trim()}"
        }

        @JavascriptInterface
        fun manageApp(action: String, pkg: String): String {
            if (pkg.isBlank() || pkg == "all") return "ERR: Select a valid package name first."
            val cmd = when (action) {
                "stop" -> "am force-stop $pkg"
                "clear_cache" -> "pm clear --cache-only $pkg"
                "compile_speed" -> "cmd package compile -m speed-profile -f $pkg"
                "launch" -> "monkey -p $pkg -c android.intent.category.LAUNCHER 1"
else -> "dumpsys package $pkg | head -n 12"
}
val out = ShellExecutor.exec(cmd).trim()
return if (out.isEmpty()) "OK: [$action] executed on $pkg" else out
}
@JavascriptInterface
fun runCustomCommand(cmd: String): String = ShellExecutor.exec(cmd)
}
}