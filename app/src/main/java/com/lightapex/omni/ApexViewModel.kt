package com.lightapex.omni

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.BatteryManager
import android.os.Build
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Locale
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt
import com.lightapex.omni.BuildConfig

data class LogEntry(val message: String, val isError: Boolean)

data class ToastEvent(val id: Long, val message: String)

data class Telemetry(
    val accessMode: String = "STANDBY (NO SHIZUKU)",
    val tempC: String = "--",
    val ramFreeMb: Int = -1,
    val hz: Int = 0,
    val ptr: String = "0",
    val res: String = "Stock",
    val dpi: String = "Auto",
    val soc: String = "",
    val gpu: String = "",
    val device: String = "",
    val android: String = ""
)

data class AppEntry(val name: String, val pkg: String, val isGame: Boolean)

class ApexViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("light_apex_v7_native", Context.MODE_PRIVATE)

    var lang by mutableStateOf(prefs.getString("lang", "en") ?: "en")
        private set
    var appName by mutableStateOf(prefs.getString("name", "Call of Duty: Mobile (Garena)") ?: "Call of Duty: Mobile (Garena)")
        private set
    var pkg by mutableStateOf(prefs.getString("pkg", "com.garena.game.codm") ?: "com.garena.game.codm")
        private set
    var drv by mutableStateOf(prefs.getString("drv", "default") ?: "default")
        private set
    var therm by mutableStateOf(prefs.getString("therm", "balanced") ?: "balanced")
        private set
    var fps by mutableIntStateOf(prefs.getInt("fps", 90))
        private set
    var scale by mutableStateOf(prefs.getString("scale", "0.75") ?: "0.75")
        private set
    var aa by mutableStateOf(prefs.getString("aa", "off") ?: "off")
        private set
    var sensiPreset by mutableStateOf(prefs.getString("sensiPreset", "precision") ?: "precision")
        private set
    var ptr by mutableIntStateOf(prefs.getInt("ptr", 4))
        private set
    var tap by mutableIntStateOf(prefs.getInt("tap", 80))
        private set
    var multi by mutableIntStateOf(prefs.getInt("multi", 90))
        private set
    var longPress by mutableIntStateOf(prefs.getInt("long", 250))
        private set
    var slop by mutableIntStateOf(prefs.getInt("slop", 3))
        private set
    var aimHold by mutableStateOf(prefs.getBoolean("aimHold", true))
        private set
    var showTouch by mutableStateOf(prefs.getBoolean("showTouch", false))
        private set
    var anim by mutableStateOf(prefs.getString("anim", "0.0") ?: "0.0")
        private set
    var blur by mutableStateOf(prefs.getBoolean("blur", true))
        private set

    var tapText by mutableStateOf(prefs.getInt("tap", 80).toString())
        private set
    var multiText by mutableStateOf(prefs.getInt("multi", 90).toString())
        private set
    var longText by mutableStateOf(prefs.getInt("long", 250).toString())
        private set
    var resInput by mutableStateOf("")
        private set
    var dpiInput by mutableStateOf("")
        private set
    var scriptText by mutableStateOf("")
        private set
    var cmdText by mutableStateOf("")
        private set

    var telemetry by mutableStateOf(Telemetry())
        private set
    var apps by mutableStateOf<List<AppEntry>>(emptyList())
        private set
    var appsLoaded by mutableStateOf(false)
        private set
    var logLines by mutableStateOf(
        listOf(
            LogEntry(
                "[APEX CYBER CORE ONLINE] Tap SHIZUKU badge above to grant UID=2000 permission.",
                false
            )
        )
    )
        private set
    var busyAction by mutableStateOf<String?>(null)
        private set
    var toastEvent by mutableStateOf<ToastEvent?>(null)
        private set

    // Update check state
    var updateAvailable by mutableStateOf(false)
        private set
    var latestVersion by mutableStateOf("")
        private set
    var downloadUrl by mutableStateOf("")
        private set
    var downloadProgress by mutableIntStateOf(0)
        private set
    var downloadStatus by mutableStateOf("")
        private set
    var showUpdateDialog by mutableStateOf(false)
        private set

    private val telemetryMutex = Mutex()
    private val actionMutex = Mutex()

    @Volatile
    private var cachedSoc: String? = null

    @Volatile
    private var cachedGpu: String? = null

    init {
        viewModelScope.launch {
            refreshTelemetryInternal()
            reloadAppsInternal()
            checkForUpdates()
            while (isActive) {
                delay(4500)
                refreshTelemetryInternal()
            }
        }
    }

    private fun strings() = ApexStrings(lang)

    fun showToast(message: String) {
        toastEvent = ToastEvent(System.nanoTime(), message)
    }

    fun clearToast() {
        toastEvent = null
    }

    private fun appendLog(message: String, isError: Boolean = message.trim().startsWith("ERR")) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        val entry = LogEntry(trimmed.take(4000), isError)
        logLines = (logLines + entry).takeLast(200)
    }

    private fun persist() {
        prefs.edit()
            .putString("lang", lang)
            .putString("name", appName)
            .putString("pkg", pkg)
            .putString("drv", drv)
            .putString("therm", therm)
            .putInt("fps", fps)
            .putString("scale", scale)
            .putString("aa", aa)
            .putString("sensiPreset", sensiPreset)
            .putInt("ptr", ptr)
            .putInt("tap", tap)
            .putInt("multi", multi)
            .putInt("long", longPress)
            .putInt("slop", slop)
            .putBoolean("aimHold", aimHold)
            .putBoolean("showTouch", showTouch)
            .putString("anim", anim)
            .putBoolean("blur", blur)
            .apply()
    }

    private fun launchShellAction(label: String, startLog: String? = null, block: () -> String) {
        viewModelScope.launch {
            actionMutex.withLock {
                busyAction = label
                try {
                    if (startLog != null) appendLog(startLog)
                    val result = try {
                        withContext(Dispatchers.IO) { block() }
                    } catch (e: Throwable) {
                        "ERR: ${e.message ?: "Action failed"}"
                    }
                    appendLog(result)
                    showToast(result.lineSequence().firstOrNull()?.take(110) ?: "OK")
                } finally {
                    busyAction = null
                }
            }
            refreshTelemetryInternal()
        }
    }

    fun toggleLang() {
        lang = if (lang == "en") "id" else "en"
        persist()
    }

    fun requestShizuku() {
        val msg = ShellExecutor.requestShizukuPermission(1001)
        appendLog(msg)
        showToast(msg.lineSequence().firstOrNull() ?: msg)
        if (msg.startsWith("INFO")) {
            viewModelScope.launch {
                delay(1200)
                refreshTelemetryInternal()
            }
        }
    }

    fun onBinderReceived() {
        viewModelScope.launch {
            refreshTelemetryInternal()
            reloadAppsInternal()
        }
    }

    fun onShizukuResult(granted: Boolean) {
        appendLog(
            if (granted) "OK: Shizuku (UID=2000) granted!" else "ERR: Shizuku permission denied.",
            !granted
        )
        viewModelScope.launch {
            refreshTelemetryInternal()
            if (granted) reloadAppsInternal()
        }
    }

    fun refreshTelemetry() {
        viewModelScope.launch { refreshTelemetryInternal() }
    }

    fun reloadApps() {
        viewModelScope.launch { reloadAppsInternal() }
    }

    private suspend fun refreshTelemetryInternal() {
        telemetryMutex.withLock {
            val ctx = getApplication<Application>()
            val snap = withContext(Dispatchers.IO) { collectTelemetry(ctx) }
            telemetry = snap
        }
    }

    private fun collectTelemetry(ctx: Application): Telemetry {
        val mode = ShellExecutor.getAccessMode()

        val tempC = try {
            val intent = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val raw = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
            if (raw == Int.MIN_VALUE) "--" else String.format(Locale.US, "%.1f", raw / 10.0)
        } catch (_: Throwable) {
            "--"
        }

        val ramFreeMb = try {
            val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mi = ActivityManager.MemoryInfo()
            am.getMemoryInfo(mi)
            (mi.availMem / (1024 * 1024)).toInt()
        } catch (_: Throwable) {
            -1
        }

        val hz = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                ctx.display?.refreshRate?.toInt() ?: 60
            } else {
                @Suppress("DEPRECATION")
                (ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.refreshRate.toInt()
            }
        } catch (_: Throwable) {
            60
        }

        val shellReady = ShellExecutor.isShellReady()

        var ptrVal = "0"
        var resVal = "Stock"
        var dpiVal = "Auto"
        if (shellReady) {
            val raw = ShellExecutor.exec(
                "settings get system pointer_speed; echo __APEX_SEP__; wm size; echo __APEX_SEP__; wm density"
            )
            val parts = raw.split("__APEX_SEP__", limit = 3)
            val ptrRaw = parts.getOrNull(0)?.trim()?.lines()?.lastOrNull()?.trim()
            ptrVal = ptrRaw?.toIntOrNull()?.toString() ?: "0"
            resVal = cleanShellValue(parts.getOrNull(1), "Stock")
            dpiVal = cleanShellValue(parts.getOrNull(2), "Auto")
        }

        val soc = cachedSoc ?: run {
            val value = if (shellReady) {
                val primary = ShellExecutor.exec("getprop ro.soc.model").trim()
                val model = if (primary.isBlank() || primary.startsWith("ERR") || primary.contains("Shizuku")) {
                    ShellExecutor.exec("getprop ro.board.platform").trim()
                } else {
                    primary
                }
                if (model.isNotBlank() && !model.startsWith("ERR") && !model.contains("Shizuku")) {
                    model.uppercase()
                } else {
                    Build.HARDWARE.uppercase()
                }
            } else {
                Build.HARDWARE.uppercase()
            }
            if (shellReady) cachedSoc = value
            value
        }

        val gpu = cachedGpu ?: run {
            val value = if (shellReady) {
                val raw = ShellExecutor.exec("dumpsys SurfaceFlinger | grep -i GLES | head -n 1").trim()
                val cleaned = raw.substringAfter(":", "").substringBefore("(").trim()
                if (cleaned.isNotBlank() && !cleaned.startsWith("ERR") && !cleaned.contains("Shizuku")) {
                    cleaned
                } else {
                    "Adreno / Mali GPU"
                }
            } else {
                "Adreno / Mali GPU"
            }
            if (shellReady && value != "Adreno / Mali GPU") cachedGpu = value
            value
        }

        return Telemetry(
            accessMode = mode,
            tempC = tempC,
            ramFreeMb = ramFreeMb,
            hz = hz,
            ptr = ptrVal,
            res = resVal,
            dpi = dpiVal,
            soc = soc,
            gpu = gpu,
            device = "${Build.MANUFACTURER.uppercase()} ${Build.MODEL}",
            android = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})"
        )
    }

    private fun cleanShellValue(raw: String?, fallback: String): String {
        if (raw == null) return fallback
        val v = raw.trim()
        if (v.isEmpty() || v.contains("ERR") || v.contains("Shizuku") || v.length > 40) return fallback
        val afterColon = v.substringAfterLast(":", v).trim()
        return afterColon.ifEmpty { fallback }
    }

    private suspend fun reloadAppsInternal() {
        val ctx = getApplication<Application>()
        val list = withContext(Dispatchers.IO) {
            val pm = ctx.packageManager
            val seen = HashSet<String>()
            val out = mutableListOf<AppEntry>()
            val mainIntent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved: List<ResolveInfo> = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(mainIntent, 0)
                }
            } catch (_: Throwable) {
                emptyList()
            }
            for (ri in resolved) {
                val p = ri.activityInfo?.packageName ?: continue
                if (p == ctx.packageName || !seen.add(p)) continue
                val ai = ri.activityInfo.applicationInfo
                val label = try {
                    pm.getApplicationLabel(ai).toString()
                } catch (_: Throwable) {
                    p.substringAfterLast('.')
                }
                val isGame = try {
                    (ai.flags and ApplicationInfo.FLAG_IS_GAME) != 0 ||
                        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && ai.category == ApplicationInfo.CATEGORY_GAME)
                } catch (_: Throwable) {
                    false
                }
                out.add(AppEntry(label, p, isGame))
            }
            if (out.isEmpty()) {
                try {
                    val installed = pm.getInstalledApplications(PackageManager.GET_META_DATA)
                    for (ai in installed) {
                        val p = ai.packageName
                        if (p == ctx.packageName || !seen.add(p)) continue
                        val label = try {
                            pm.getApplicationLabel(ai).toString()
                        } catch (_: Throwable) {
                            p.substringAfterLast('.')
                        }
                        val isGame = (ai.flags and ApplicationInfo.FLAG_IS_GAME) != 0 ||
                            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && ai.category == ApplicationInfo.CATEGORY_GAME)
                        out.add(AppEntry(label, p, isGame))
                    }
                } catch (_: Throwable) {
                }
            }
            out.sortWith(compareByDescending<AppEntry> { it.isGame }.thenBy { it.name.lowercase() })
            out
        }
        apps = list
        appsLoaded = true
    }

    fun selectApp(name: String, pkgName: String) {
        if (pkgName.isBlank()) return
        appName = name.ifBlank { pkgName }
        pkg = pkgName.trim()
        persist()
        showToast(appName)
    }

    fun selectCustomApp(input: String): Boolean {
        val v = input.trim()
        if (!PACKAGE_REGEX.matches(v)) {
            showToast(strings().invalidPkg)
            return false
        }
        appName = v
        pkg = v
        persist()
        showToast(v)
        return true
    }

    fun applyPresetProfile(profile: String) {
        when (profile) {
            "battery" -> {
                fps = 60
                scale = "0.65"
                aa = "off"
            }
            "maximum" -> {
                fps = 120
                scale = "0.85"
                aa = "fxaa"
            }
            else -> {
                fps = 90
                scale = "0.75"
                aa = "off"
            }
        }
        persist()
        activateAllEngine()
    }

    fun applyEntryAssist() {
        fps = 60
        scale = "0.60"
        aa = "off"
        anim = "0.0"
        blur = true
        persist()
        launchShellAction("entry", startLog = "[ENGINE] Activating LIGHT APEX Cyber Core...") {
            val net = ApexEngine.applyWarNetBoost(true)
            val engine = ApexEngine.applyConfig(pkg, fps, scale, anim, blur, true)
            "$net\n$engine"
        }
    }

    fun activateAllEngine() {
        persist()
        launchShellAction("engine", startLog = "[ENGINE] Activating LIGHT APEX Cyber Core...") {
            ApexEngine.applyConfig(pkg, fps, scale, anim, blur, true)
        }
    }

    fun restoreAllEngine() {
        launchShellAction("restore") { ApexEngine.restoreDefault(pkg) }
    }

    fun selectFps(value: Int) {
        fps = value
        persist()
    }

    fun selectScale(value: String) {
        scale = value
        persist()
    }

    fun applyHzNow() {
        launchShellAction("hz") { ApexEngine.applyHzLock(fps, pkg) }
    }

    fun setAA(mode: String) {
        aa = mode
        persist()
        launchShellAction("aa") { ApexEngine.applyAntiAliasing(mode) }
    }

    fun setGameDriver(mode: String) {
        drv = mode
        persist()
        launchShellAction("driver") { ApexEngine.setGameDriver(mode, pkg) }
    }

    fun setThermalMode(mode: String) {
        therm = mode
        persist()
        launchShellAction("thermal") { ApexEngine.setThermalMode(mode) }
    }

    fun setAnimScale(value: String) {
        anim = value
        persist()
        launchShellAction("anim") { ApexEngine.setAnimScale(value) }
    }

    fun toggleBlur() {
        blur = !blur
        persist()
        val disabled = blur
        launchShellAction("blur") { ApexEngine.setBlurDisabled(disabled) }
    }

    fun toggleShowTouch() {
        showTouch = !showTouch
        persist()
        val enabled = showTouch
        launchShellAction("show_touch") { ApexEngine.setShowTouches(enabled) }
    }

    fun updateAimHold(value: Boolean) {
        aimHold = value
        persist()
    }

    fun updateTapText(value: String) {
        tapText = value.filter { it.isDigit() }.take(5)
    }

    fun updateMultiText(value: String) {
        multiText = value.filter { it.isDigit() }.take(5)
    }

    fun updateLongText(value: String) {
        longText = value.filter { it.isDigit() }.take(5)
    }

    fun updateResInput(value: String) {
        resInput = value.filter { it.isDigit() || it == 'x' || it == 'X' }.lowercase().take(12)
    }

    fun updateDpiInput(value: String) {
        dpiInput = value.filter { it.isDigit() }.take(4)
    }

    fun updateScriptText(value: String) {
        scriptText = value
    }

    fun updateCmdText(value: String) {
        cmdText = value
    }

    fun setPtrFromSlider(value: Float) {
        ptr = value.roundToInt().coerceIn(-7, 7)
    }

    fun setSlopFromSlider(value: Float) {
        slop = value.roundToInt().coerceIn(1, 50)
    }

    fun pickSensi(preset: String) {
        val values = when (preset) {
            "balanced" -> listOf(5, 110, 120, 300, 5)
            "flick" -> listOf(7, 50, 60, 180, 2)
            else -> listOf(4, 80, 90, 250, 3)
        }
        sensiPreset = preset
        ptr = values[0]
        tap = values[1]
        multi = values[2]
        longPress = values[3]
        slop = values[4]
        aimHold = true
        tapText = tap.toString()
        multiText = multi.toString()
        longText = longPress.toString()
        persist()
    }

    fun applySensiNow() {
        val safePtr = ptr.coerceIn(-7, 7)
        val safeTap = (tapText.toIntOrNull() ?: tap).coerceIn(10, 5000)
        val safeMulti = (multiText.toIntOrNull() ?: multi).coerceIn(10, 5000)
        val safeLong = (longText.toIntOrNull() ?: longPress).coerceIn(50, 5000)
        val safeSlopInput = slop.coerceIn(1, 50)
        ptr = safePtr
        tap = safeTap
        multi = safeMulti
        longPress = safeLong
        slop = safeSlopInput
        tapText = safeTap.toString()
        multiText = safeMulti.toString()
        longText = safeLong.toString()
        persist()
        val hold = aimHold
        launchShellAction("sensi") {
            ApexEngine.applySensiPro(safePtr, safeTap, safeMulti, safeLong, safeSlopInput, hold)
        }
    }

    fun resetSensiNow() {
        sensiPreset = "precision"
        ptr = 0
        tap = 100
        multi = 100
        longPress = 400
        slop = 8
        aimHold = false
        showTouch = false
        tapText = "100"
        multiText = "100"
        longText = "400"
        persist()
        launchShellAction("sensi_reset") { ApexEngine.resetSensiDefault() }
    }

    fun runTrim(mb: Int) {
        launchShellAction("trim", startLog = "Trimming cache...") { ApexEngine.trimCacheSize(mb) }
    }

    fun killBgApps() {
        launchShellAction("kill") { ShellExecutor.exec("am kill-all") }
    }

    fun applyDisp() {
        val r = resInput.trim().lowercase()
        val d = dpiInput.trim()
        if (r.isEmpty() && d.isEmpty()) {
            val msg = "ERR: Enter resolution or DPI first."
            appendLog(msg)
            showToast(msg)
            return
        }
        if (r.isNotEmpty() && !RES_REGEX.matches(r)) {
            val msg = "ERR: Invalid resolution format (use WIDTHxHEIGHT)."
            appendLog(msg)
            showToast(msg)
            return
        }
        if (d.isNotEmpty() && !DPI_REGEX.matches(d)) {
            val msg = "ERR: Invalid DPI value."
            appendLog(msg)
            showToast(msg)
            return
        }
        launchShellAction("display") { ApexEngine.setDisplayOverride(r, d) }
    }

    fun resetDisp() {
        resInput = ""
        dpiInput = ""
        launchShellAction("display_reset") { ApexEngine.setDisplayOverride("reset", "reset") }
    }

    fun warNet(on: Boolean) {
        launchShellAction("net") { ApexEngine.applyWarNetBoost(on) }
    }

    fun loadPresetScript(type: String) {
        scriptText = if (type == "sf") {
            "# SurfaceFlinger Low-Latency\n" +
                "settings put global animator_duration_scale 0.0\n" +
                "settings put global disable_window_blurs 1\n" +
                "dumpsys SurfaceFlinger --latency-clear"
        } else {
            "# Speed DexOpt Target Game\n" +
                "(pm compile -m speed -f --check-prof false $pkg >/dev/null 2>&1 && echo \"OK: Speed DexOpt Success\") || " +
                "(cmd package compile -m speed --check-prof false $pkg >/dev/null 2>&1 && echo \"OK: Speed DexOpt Success\") || " +
                "(cmd package bg-dexopt-job $pkg >/dev/null 2>&1 && echo \"OK: DexOpt Job Triggered\")"
        }
    }

    fun execMod() {
        val content = scriptText
        if (content.isBlank()) {
            val msg = "ERR: Script is empty."
            appendLog(msg)
            showToast(msg)
            return
        }
        launchShellAction("script") { ApexEngine.runModuleScript(content) }
    }

    fun appAct(action: String) {
        launchShellAction("app_$action") { ApexEngine.manageApp(action, pkg) }
    }

    fun runCmd() {
        val c = cmdText.trim()
        if (c.isEmpty()) return
        launchShellAction("cmd") { ShellExecutor.exec(c) }
    }

    fun clearLog() {
        logLines = listOf(LogEntry(strings().logCleared, false))
    }

    // --- Update check via GitHub Releases API ---
    fun checkForUpdates() {
        viewModelScope.launch {
            try {
                val url = URL("https://api.github.com/repos/LIGHTKRUSHER/LIGHT-APEX/releases/latest")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.addRequestProperty("Accept", "application/vnd.github.v3+json")
                connection.addRequestProperty("User-Agent", "LIGHT-APEX-App")

                if (connection.responseCode == 200) {
                    val reader = java.io.BufferedReader(java.io.InputStreamReader(connection.inputStream))
                    val response = reader.readText()
                    reader.close()

                    val tagName = extractJsonValue(response, "tag_name")
                    val dlUrl = extractJsonValue(response, "browser_download_url")

                    if (tagName.isNotBlank()) {
                        latestVersion = tagName
                        downloadUrl = dlUrl

                        val currentCode = BuildConfig.VERSION_CODE
                        val remoteCode = tagName.replace("v", "").replace(".", "").toIntOrNull() ?: 0

                        if (remoteCode > currentCode) {
                            updateAvailable = true
                            showUpdateDialog = true
                            downloadStatus = "Versi baru tersedia: $tagName"
                        }
                    }
                }
            } catch (e: Exception) {
                downloadStatus = "Gagal cek update: ${e.message ?: e.toString()}"
            }
        }
    }

    fun downloadApk(urlString: String) {
        viewModelScope.launch {
            downloadStatus = "Mengunduh..."
            downloadProgress = 0
            try {
                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val totalLength = connection.contentLength
                val input: InputStream = connection.inputStream

                val file = File(getApplication<android.app.Application>().cacheDir, "LIGHT-APEX-update.apk")
                val output = FileOutputStream(file)

                val buffer = ByteArray(8192)
                var totalRead = 0
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    if (!isActive) break
                    output.write(buffer, 0, read)
                    totalRead += read
                    if (totalLength > 0) {
                        downloadProgress = (totalRead * 100 / totalLength).toInt()
                    }
                }
                output.close()
                input.close()

                downloadStatus = "Unduhan selesai"
                downloadProgress = 100

                installApk(file)
            } catch (e: Exception) {
                downloadStatus = "Gagal unduh: ${e.message ?: e.toString()}"
            }
        }
    }

    private fun installApk(file: File) {
        val ctx = getApplication<android.app.Application>()
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(
                FileProvider.getUriForFile(ctx, "${ctx.packageName}.provider", file),
                "application/vnd.android.package-archive"
            )
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        ctx.startActivity(intent)
    }

    private fun extractJsonValue(json: String, key: String): String {
        return Regex("\"$key\"\\s*:\\s*\"([^\"]*)\"").find(json)?.groupValues?.getOrNull(1) ?: ""
    }

    fun dismissUpdateDialog() {
        showUpdateDialog = false
    }

    companion object {
        private val PACKAGE_REGEX = Regex("^[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+$")
        private val RES_REGEX = Regex("^\\d+x\\d+$")
        private val DPI_REGEX = Regex("^\\d+$")
    }
}
