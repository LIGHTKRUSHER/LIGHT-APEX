package com.lightapex.omni

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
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
            try {
                if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                    Shizuku.requestPermission(1001)
                }
            } catch (_: Exception) {}
            if (::webView.isInitialized) {
                webView.evaluateJavascript("if(window.refresh) refresh();", null)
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
        supportActionBar?.hide()
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = 0xFF040312.toInt()
        window.navigationBarColor = 0xFF040312.toInt()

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

        try {
            if (Shizuku.pingBinder()) {
                Shizuku.requestPermission(1001)
            }
        } catch (_: Exception) {}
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
            val seen = HashSet<String>()
            val list = mutableListOf<Triple<String, String, Boolean>>()

            fun addPkg(pkg: String) {
                if (pkg.isBlank() || pkg == ctx.packageName || !seen.add(pkg)) return
                try {
                    val app = pm.getApplicationInfo(pkg, 0)
                    val label = pm.getApplicationLabel(app).toString()
                    val isGame = (app.flags and ApplicationInfo.FLAG_IS_GAME) != 0 ||
                        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && app.category == ApplicationInfo.CATEGORY_GAME)
                    list.add(Triple(label, pkg, isGame))
                } catch (_: Exception) {
                    list.add(Triple(pkg.substringAfterLast("."), pkg, false))
                }
            }

            val shellPkgs = ShellExecutor.exec("pm list packages -3")
            if (!shellPkgs.startsWith("ERR")) {
                shellPkgs.lines().forEach { line ->
                    if (line.startsWith("package:")) {
                        addPkg(line.removePrefix("package:").trim())
                    }
                }
            }

            val mainIntent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(mainIntent, 0)
            }
            for (ri in resolved) {
                addPkg(ri.activityInfo.packageName)
            }

            list.sortWith(compareByDescending<Triple<String, String, Boolean>> { it.third }.thenBy { it.first.lowercase() })
            for ((name, pkg, isGame) in list) {
                val item = JSONObject()
                item.put("name", name)
                item.put("pkg", pkg)
                item.put("isGame", isGame)
                arr.put(item)
            }
            return arr.toString()
        }
                @JavascriptInterface
        fun getChipsetInfo(): String {
            val obj = JSONObject()
            val soc = ShellExecutor.exec("getprop ro.soc.model").trim()
                .ifEmpty { ShellExecutor.exec("getprop ro.board.platform").trim() }
                .ifEmpty { Build.HARDWARE }
            val rawGpu = ShellExecutor.exec("dumpsys SurfaceFlinger | grep -i GLES | head -n 1").trim()
                .substringAfter(":", "").substringBefore("(").trim()
                .ifEmpty { "Adreno / Mali GPU" }
            obj.put("soc", soc.uppercase())
            obj.put("gpu", rawGpu)
            return obj.toString()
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
                "OK [WAR NET BOOST]: Wi-Fi Sleep OFF • DNS 1.1.1.1 • Background Locked!"
            } else {
                ShellExecutor.exec(
                    "settings put global wifi_power_save 1; " +
                    "settings put global private_dns_mode opportunistic; " +
                    "cmd netpolicy set restrict-background false"
                )
                "OK [WAR NET RESTORED]: Network settings returned to stock."
            }
        }

        @JavascriptInterface
        fun applyHzLock(fps: Int, targetPkg: String): String {
            val hzVal = fps.toFloat()
            val cmds = StringBuilder()
            cmds.append("settings put system peak_refresh_rate $hzVal; ")
            cmds.append("settings put system min_refresh_rate $hzVal; ")
            cmds.append("settings put system user_refresh_rate $hzVal; ")
            if (targetPkg.isNotBlank() && targetPkg != "all") {
                cmds.append("cmd game mode performance $targetPkg; ")
                cmds.append("cmd game set --mode 2 --fps $fps $targetPkg; ")
            }
            ShellExecutor.exec(cmds.toString())
            return "OK [HZ LOCK]: Locked ${fps}Hz & FPS cap for $targetPkg"
        }

        @JavascriptInterface
        fun applyAntiAliasing(mode: String, targetPkg: String): String {
            val cmd = when (mode) {
                "fxaa" -> "setprop debug.hwui.renderer skiavk; settings put global force_msaa 0"
                "msaa4x" -> "setprop debug.hwui.renderer skiagl; settings put global force_msaa 1"
                else -> "settings put global force_msaa 0"
            }
            ShellExecutor.exec(cmd)
            return "OK [GPU PIPELINE]: Anti-Aliasing set to ${mode.uppercase()}"
        }

                @JavascriptInterface
        fun applySensiPro(preset: String, ptr: Int, tapMs: Int, multiMs: Int, longMs: Int, slopPx: Int, aimHold: Boolean): String {
            val safePtr = ptr.coerceIn(-7, 7)
            val safeTap = tapMs.coerceIn(10, 5000)
            val safeMulti = multiMs.coerceIn(10, 5000)
            val safeLong = longMs.coerceIn(50, 5000)
            val safeSlop = if (aimHold) slopPx.coerceIn(1, 50) else 8
            val cmds = StringBuilder()
            cmds.append("settings put system pointer_speed $safePtr; ")
            cmds.append("settings put secure tap_duration_threshold $safeTap; ")
            cmds.append("settings put secure multi_press_timeout $safeMulti; ")
            cmds.append("settings put secure long_press_timeout $safeLong; ")
            cmds.append("settings put system touch_slop $safeSlop; ")
            cmds.append("settings put secure accessibility_interactive_ui_timeout_ms 0; ")
            ShellExecutor.exec(cmds.toString())
            return "OK [ALL SENSI]: PTR=$safePtr | Tap=${safeTap}ms | Multi=${safeMulti}ms | Long=${safeLong}ms | Slop=${safeSlop}px"
        }

        @JavascriptInterface
        fun resetSensiDefault(): String {
            val cmds = "settings put system pointer_speed 0; " +
                "settings delete secure tap_duration_threshold; " +
                "settings delete secure multi_press_timeout; " +
                "settings delete secure long_press_timeout; " +
                "settings delete system touch_slop; " +
                "settings delete secure accessibility_interactive_ui_timeout_ms; " +
                "settings put system show_touches 0"
            ShellExecutor.exec(cmds)
            return "OK [SENSI RESTORED]: All touch & pointer settings returned to stock!"
        }

        @JavascriptInterface
        fun trimCacheSize(mb: Int): String {
            val sizeArg = if (mb <= 0) "999999M" else "${mb}M"
            ShellExecutor.exec("pm trim-caches $sizeArg; sm fstrim")
            return "OK [SMART TRIM]: Flushed $sizeArg system cache + FSTRIM complete!"
        }

        @JavascriptInterface
        fun runModuleScript(script: String): String {
            if (script.isBlank()) return "ERR: Script is empty."
            val clean = script.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("#") }
                .joinToString("; ")
            val out = ShellExecutor.exec(clean).trim()
            return if (out.isEmpty()) "OK [MODULE EXECUTED]: Commands applied successfully." else out
        }

        @JavascriptInterface
        fun applyConfig(jsonStr: String): String {
            val j = JSONObject(jsonStr)
            val targetPkg = j.optString("targetPkg", "")
            val fps = j.optInt("fps", 90)
            val scale = j.optString("scale", "0.75")
            val animScale = j.optString("animScale", "0.0")
            val disableBlur = j.optBoolean("disableBlur", true)
            val netLock = j.optBoolean("netLock", true)

            val cmds = StringBuilder()
            cmds.append("settings put system peak_refresh_rate ${fps.toFloat()}; ")
            cmds.append("settings put system min_refresh_rate ${fps.toFloat()}; ")
            cmds.append("settings put global window_animation_scale $animScale; ")
            cmds.append("settings put global transition_animation_scale $animScale; ")
            cmds.append("settings put global animator_duration_scale $animScale; ")
            cmds.append("settings put global disable_window_blurs ${if (disableBlur) 1 else 0}; ")
            cmds.append("cmd power set-fixed-performance-mode-enabled true; ")
            if (targetPkg.isNotBlank() && targetPkg != "all") {
                cmds.append("cmd game mode performance $targetPkg; ")
                cmds.append("cmd game set --mode 2 --fps $fps --downscale $scale $targetPkg; ")
                cmds.append("cmd device_config put game_overlay $targetPkg mode=2,downscaleFactor=$scale,fps=$fps; ")
            }
            if (netLock) {
                cmds.append("settings put global wifi_power_save 0; ")
            }
            ShellExecutor.exec(cmds.toString())
            return "OK [APEX ENGINE ACTIVE]: ${fps}Hz | Scale=${scale}x | Target=$targetPkg"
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
            cmds.append("settings put global force_msaa 0; ")
            cmds.append("settings put system pointer_speed 0; ")
            cmds.append("cmd power set-fixed-performance-mode-enabled false; ")
            cmds.append("cmd thermalservice reset; ")
            if (targetPkg.isNotBlank() && targetPkg != "all") {
                cmds.append("cmd game mode standard $targetPkg; ")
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
                                "clear_cache" -> "rm -rf /sdcard/Android/data/$pkg/cache/* /storage/emulated/0/Android/data/$pkg/cache/* 2>/dev/null; pm trim-caches 512M"
                                                "compile_speed" -> return runModuleScript(
                    "(pm compile -m speed -f --check-prof false $pkg && echo 'OK: Speed Compile Success ($pkg)') || " +
                    "(cmd package compile -m speed --check-prof false $pkg && echo 'OK: Speed Compile Success ($pkg)') || " +
                    "(cmd package bg-dexopt-job $pkg && echo 'OK: Speed-Dexopt Success ($pkg)')"
                )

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
