package com.lightapex.omni

import android.app.ActivityManager
import android.app.Application
import android.app.StatusBarManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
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
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt
import org.json.JSONObject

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

    var boostProfile by mutableStateOf(
        prefs.getString(ApexProfiles.KEY_BOOST_PROFILE, ApexProfiles.DEFAULT_PROFILE)
            ?: ApexProfiles.DEFAULT_PROFILE
    )
        private set

    // APEX Tuner state (Category 1)
    var tunerActive by mutableStateOf<Set<String>>(emptySet())
        private set
    var rootAvailable by mutableStateOf(false)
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
    var changelog by mutableStateOf("")
        private set
    var showUpdateDialog by mutableStateOf(false)
        private set
    var isDownloading by mutableStateOf(false)
        private set

    // Apply & Verify / Restore Guard state
    var snapshotCount by mutableIntStateOf(ApexTx.count(app))
        private set

    // Ping & jitter test state (War Net)
    var pingHost by mutableStateOf(prefs.getString("ping_host", ApexPing.DEFAULT_HOST) ?: ApexPing.DEFAULT_HOST)
        private set
    var pingPort by mutableStateOf(prefs.getString("ping_port", ApexPing.DEFAULT_PORT.toString()) ?: ApexPing.DEFAULT_PORT.toString())
        private set
    var pingRunning by mutableStateOf(false)
        private set
    var pingDone by mutableIntStateOf(0)
        private set
    var pingTotal by mutableIntStateOf(ApexPing.PROBES)
        private set
    var pingResult by mutableStateOf<PingResult?>(null)
        private set
    var pingError by mutableStateOf<String?>(null)
        private set
    private var pingJob: Job? = null

    // --- v7.9 Crosshair Aim Overlay ---
    var crosshairShape by mutableStateOf(prefs.getString("crosshair_shape", "cross") ?: "cross")
        private set
    var crosshairColor by mutableStateOf(prefs.getString("crosshair_color", "#00D2FF") ?: "#00D2FF")
        private set
    var crosshairGap by mutableIntStateOf(prefs.getInt("crosshair_gap", 6).coerceIn(0, 40))
        private set
    var crosshairSize by mutableIntStateOf(prefs.getInt("crosshair_size", 18).coerceIn(4, 64))
        private set
    var crosshairOpacity by mutableIntStateOf(prefs.getInt("crosshair_opacity", 85).coerceIn(10, 100))
        private set
    var crosshairTargetOnly by mutableStateOf(prefs.getBoolean("crosshair_target_only", true))
        private set
    var crosshairEnabled by mutableStateOf(false)
        private set
    var overlayPermission by mutableStateOf(false)
        private set

    // --- v7.9 Gyro & Touch Input Lab ---
    var gyroRunning by mutableStateOf(false)
        private set
    var gyroResult by mutableStateOf<GyroResult?>(null)
        private set
    var gyroError by mutableStateOf<String?>(null)
        private set
    private var gyroJob: Job? = null

    // --- v7.9 Bufferbloat & Loaded-Latency Test ---
    var bbRunning by mutableStateOf(false)
        private set
    var bbStage by mutableStateOf("")
        private set
    var bbProgress by mutableIntStateOf(0)
        private set
    var bbResult by mutableStateOf<BufferbloatResult?>(null)
        private set
    var bbError by mutableStateOf<String?>(null)
        private set
    private var bbJob: Job? = null

    // --- v7.9 Network Signal Inspector ---
    var signalSnapshot by mutableStateOf<SignalSnapshot?>(null)
        private set
    var signalLoading by mutableStateOf(false)
        private set

    // --- v7.9 Match Firewall ---
    var firewallActive by mutableStateOf(false)
        private set

    // --- v7.9 Automation, Guard & Battery Care ---
    var usageAccess by mutableStateOf(false)
        private set
    var dndPolicyAccess by mutableStateOf(false)
        private set
    var autoDndEnabled by mutableStateOf(false)
        private set
    var autoProfilesEnabled by mutableStateOf(false)
        private set
    var guardHealthEnabled by mutableStateOf(false)
        private set
    var guardAutoReapply by mutableStateOf(false)
        private set
    var autoUnfreezeEnabled by mutableStateOf(false)
        private set
    var perGameCount by mutableIntStateOf(0)
        private set
    var currentPkgHasProfile by mutableStateOf(false)
        private set
    var frozenApps by mutableStateOf<List<String>>(emptyList())
        private set
    var autoCompile by mutableStateOf(false)
        private set
    var autoCompileLast by mutableStateOf("")
        private set
    var batteryLimit by mutableIntStateOf(prefs.getInt("battery_limit", 80).coerceIn(60, 100))
        private set

    private val telemetryMutex = Mutex()
    private val actionMutex = Mutex()

    @Volatile
    private var isForeground = false

    fun setForeground(visible: Boolean) {
        isForeground = visible
    }

    @Volatile
    private var cachedSoc: String? = null

    @Volatile
    private var cachedGpu: String? = null

    init {
        tunerActive = prefs.getStringSet(tunerKey(pkg), emptySet())?.toSet() ?: emptySet()
        RestoreNotifier.update(app)
        refreshRuntimePermissions()
        viewModelScope.launch {
            recoverPendingSnapshot()
            refreshTelemetryInternal()
            reloadAppsInternal()
            checkForUpdates()
            while (isActive) {
                delay(5000)
                if (isForeground) refreshTelemetryInternal()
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
            .putString(ApexProfiles.KEY_BOOST_PROFILE, boostProfile)
            .apply()
    }

    private fun launchShellAction(
        label: String,
        startLog: String? = null,
        onComplete: ((String) -> Unit)? = null,
        block: () -> String
    ) {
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
                    snapshotCount = ApexTx.count(getApplication<Application>())
                    appendLog(result)
                    onComplete?.invoke(result)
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
            recoverPendingSnapshot()
        }
    }

    fun onShizukuResult(granted: Boolean) {
        appendLog(
            if (granted) "OK: Shizuku (UID=2000) granted!" else "ERR: Shizuku permission denied.",
            !granted
        )
        viewModelScope.launch {
            refreshTelemetryInternal()
            if (granted) {
                reloadAppsInternal()
                recoverPendingSnapshot()
            }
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
            rootAvailable = withContext(Dispatchers.IO) { ShellExecutor.isRootAvailable() }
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
        tunerActive = prefs.getStringSet(tunerKey(pkg), emptySet())?.toSet() ?: emptySet()
        applySavedPerGameProfileIfAny()
        ApexCrosshair.refresh(getApplication())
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
        tunerActive = prefs.getStringSet(tunerKey(pkg), emptySet())?.toSet() ?: emptySet()
        applySavedPerGameProfileIfAny()
        ApexCrosshair.refresh(getApplication())
        showToast(v)
        return true
    }

    private fun applySavedPerGameProfileIfAny() {
        val ctx = getApplication<Application>()
        val saved = ApexPerGame.load(ctx, pkg)
        perGameCount = ApexPerGame.count(ctx)
        currentPkgHasProfile = saved != null
        if (saved != null) {
            boostProfile = saved.profile
            fps = saved.fps
            scale = saved.scale
            aa = saved.aa
            anim = saved.anim
            blur = saved.blur
            persist()
        }
    }

    fun applyPresetProfile(profile: String) {
        val preset = ApexProfiles.find(profile)
        boostProfile = preset.key
        fps = preset.fps
        scale = preset.scale
        aa = preset.aa
        persist()
        activateAllEngine()
    }

    fun syncProfilePrefs() {
        val savedFps = prefs.getInt("fps", fps)
        val savedScale = prefs.getString("scale", scale) ?: scale
        val savedAa = prefs.getString("aa", aa) ?: aa
        val savedProfile = prefs.getString(ApexProfiles.KEY_BOOST_PROFILE, boostProfile)
            ?: boostProfile
        if (fps != savedFps || scale != savedScale || aa != savedAa || boostProfile != savedProfile) {
            fps = savedFps
            scale = savedScale
            aa = savedAa
            boostProfile = savedProfile
        }
    }

    fun pinShortcut(profileKey: String) {
        val ok = ApexShortcuts.pin(getApplication<Application>(), profileKey)
        showToast(if (ok) strings().shortcutPinRequested else strings().shortcutPinUnsupported)
    }

    fun addQuickSettingsTile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            showToast(strings().tileManualHint)
            return
        }
        ApexBoostTileService.requestAddTile(getApplication<Application>()) { result ->
            val msg = when (result) {
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> strings().tileAdded
                StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> strings().tileAlreadyAdded
                else -> strings().tileManualHint
            }
            showToast(msg)
        }
    }

    fun applyEntryAssist() {
        fps = 60
        scale = "0.60"
        aa = "off"
        anim = "0.0"
        blur = true
        persist()
        val ctx = getApplication<Application>()
        val targetPkg = pkg
        val targetFps = fps
        val targetScale = scale
        val targetAnim = anim
        val targetBlur = blur
        launchShellAction("entry", startLog = "[ENGINE] Activating LIGHT APEX Cyber Core...") {
            val net = ApexEngine.applyWarNetBoost(ctx, true)
            val engine = ApexEngine.applyConfig(ctx, targetPkg, targetFps, targetScale, targetAnim, targetBlur, true)
            val antialias = ApexEngine.applyAntiAliasing(ctx, "off")
            "$net\n$engine\n$antialias"
        }
    }

    fun activateAllEngine() {
        persist()
        val ctx = getApplication<Application>()
        val targetPkg = pkg
        val targetFps = fps
        val targetScale = scale
        val targetAa = aa
        val targetAnim = anim
        val targetBlur = blur
        launchShellAction("engine", startLog = "[ENGINE] Activating LIGHT APEX Cyber Core...") {
            val engine = ApexEngine.applyConfig(ctx, targetPkg, targetFps, targetScale, targetAnim, targetBlur, true)
            val antialias = ApexEngine.applyAntiAliasing(ctx, targetAa)
            "$engine\n$antialias"
        }
    }

    fun restoreAllEngine() {
        val ctx = getApplication<Application>()
        val targetPkg = pkg
        launchShellAction(
            label = "restore",
            onComplete = { result ->
                if (result.trim().startsWith("OK")) {
                    tunerActive = emptySet()
                    saveTunerState()
                }
            }
        ) { ApexEngine.restoreDefault(ctx, targetPkg) }
    }

    fun syncSnapshotState() {
        val ctx = getApplication<Application>()
        snapshotCount = ApexTx.count(ctx)
        tunerActive = prefs.getStringSet(tunerKey(pkg), emptySet())?.toSet() ?: emptySet()
        RestoreNotifier.update(ctx)
        viewModelScope.launch { recoverPendingSnapshot() }
    }

    private suspend fun recoverPendingSnapshot() {
        val ctx = getApplication<Application>()
        if (busyAction != null || ApexTx.isInFlight() || !ApexTx.isPending(ctx)) return
        val ready = withContext(Dispatchers.IO) { ShellExecutor.isShellReady() }
        if (!ready) return
        val targetPkg = pkg
        val result = withContext(Dispatchers.IO) { ApexTx.restoreAll(ctx, targetPkg) }
        snapshotCount = ApexTx.count(ctx)
        tunerActive = prefs.getStringSet(tunerKey(targetPkg), emptySet())?.toSet() ?: emptySet()
        appendLog("[AUTO-RESTORE] Interrupted apply recovered.\n$result", result.trim().startsWith("ERR"))
        showToast(result.lineSequence().firstOrNull()?.take(110) ?: "Auto-restore done")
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
        val ctx = getApplication<Application>()
        val targetPkg = pkg
        val targetFps = fps
        launchShellAction("hz") { ApexEngine.applyHzLock(ctx, targetFps, targetPkg) }
    }

    fun setAA(mode: String) {
        aa = mode
        persist()
        val ctx = getApplication<Application>()
        launchShellAction("aa") { ApexEngine.applyAntiAliasing(ctx, mode) }
    }

    fun setGameDriver(mode: String) {
        drv = mode
        persist()
        val ctx = getApplication<Application>()
        val targetPkg = pkg
        launchShellAction("driver") { ApexEngine.setGameDriver(ctx, mode, targetPkg) }
    }

    fun setThermalMode(mode: String) {
        therm = mode
        persist()
        val ctx = getApplication<Application>()
        launchShellAction("thermal") { ApexEngine.setThermalMode(ctx, mode) }
    }

    fun setAnimScale(value: String) {
        anim = value
        persist()
        val ctx = getApplication<Application>()
        launchShellAction("anim") { ApexEngine.setAnimScale(ctx, value) }
    }

    fun toggleBlur() {
        blur = !blur
        persist()
        val disabled = blur
        val ctx = getApplication<Application>()
        launchShellAction("blur") { ApexEngine.setBlurDisabled(ctx, disabled) }
    }

    fun toggleShowTouch() {
        showTouch = !showTouch
        persist()
        val enabled = showTouch
        val ctx = getApplication<Application>()
        launchShellAction("show_touch") { ApexEngine.setShowTouches(ctx, enabled) }
    }

    // --- APEX Tuner (Category 1: Game Mode, Graphics Driver & FPS Overlay) ---

    private fun tunerKey(pkgName: String) = "tuner_active::$pkgName"

    private fun saveTunerState() {
        prefs.edit().putStringSet(tunerKey(pkg), tunerActive).apply()
    }

    private fun tunerCommand(raw: String) = raw.replace("{pkg}", pkg)

    fun tunerToggle(id: String) {
        val fn = TunerRegistry.category1ById[id] ?: return
        if (fn.requiresRoot && !ShellExecutor.isRootAvailable()) {
            val msg = strings().tunerRootDenied
            appendLog(msg, true)
            showToast(msg)
            return
        }
        val enabling = id !in tunerActive
        val effective = (if (enabling) fn.applyCommands else fn.resetCommands)
            .map { tunerCommand(it).trim() }
            .filter { it.isNotEmpty() }
        if (enabling && effective.isEmpty()) return
        val ctx = getApplication<Application>()
        val targetPkg = pkg
        launchShellAction(
            label = "tuner_$id",
            startLog = "[TUNER] ${if (enabling) "APPLY" else "RESET"} ${fn.title}",
            onComplete = { result ->
                if (result.trim().startsWith("OK")) {
                    val next = tunerActive.toMutableSet()
                    if (enabling) {
                        val group = fn.exclusiveGroup
                        if (group != null) {
                            TunerRegistry.category1Functions
                                .filter { it.exclusiveGroup == group && it.id != fn.id }
                                .forEach { next.remove(it.id) }
                        }
                        next.add(fn.id)
                    } else {
                        next.remove(fn.id)
                    }
                    tunerActive = next
                    saveTunerState()
                }
            }
        ) {
            if (effective.isEmpty()) {
                "OK [TUNER] ${fn.title}: ${if (enabling) "APPLIED" else "RESET"}"
            } else {
                ApexTx.apply(
                    ctx,
                    "TUNER ${if (enabling) "APPLY" else "RESET"} ${fn.title}",
                    effective,
                    targetPkg
                )
            }
        }
    }

    private fun tunerResetFunctions(functions: List<TunerFunction>, label: String) {
        val ids = functions.map { it.id }.toSet()
        val effective = functions
            .flatMap { it.resetCommands }
            .map { tunerCommand(it).trim() }
            .filter { it.isNotEmpty() }
        val ctx = getApplication<Application>()
        val targetPkg = pkg
        launchShellAction(
            label = "tuner_reset",
            startLog = "[TUNER] RESET $label (${functions.size} function)",
            onComplete = { result ->
                if (result.trim().startsWith("OK")) {
                    tunerActive = tunerActive - ids
                    saveTunerState()
                }
            }
        ) {
            if (effective.isEmpty()) {
                "OK [TUNER] RESET $label"
            } else {
                ApexTx.apply(ctx, "TUNER RESET $label", effective, targetPkg)
            }
        }
    }

    fun tunerResetGroup(groupKey: String) {
        val group = TunerRegistry.category1Groups.firstOrNull { it.key == groupKey } ?: return
        val active = group.functions.filter { it.id in tunerActive }
        if (active.isEmpty()) {
            showToast(strings().tunerNoActive)
            return
        }
        tunerResetFunctions(active, group.title)
    }

    fun tunerResetAll() {
        if (tunerActive.isEmpty()) {
            showToast(strings().tunerNoActive)
            return
        }
        val active = TunerRegistry.category1Functions.filter { it.id in tunerActive }
        tunerResetFunctions(active, "ALL")
    }

    fun updateAimHold(value: Boolean) {
        aimHold = value
        persist()
    }

    fun updateTapText(value: String) {
        tapText = value.filter { it.isDigit() }.take(5)
        tapText.toIntOrNull()?.let { tap = it }
        persist()
    }

    fun updateMultiText(value: String) {
        multiText = value.filter { it.isDigit() }.take(5)
        multiText.toIntOrNull()?.let { multi = it }
        persist()
    }

    fun updateLongText(value: String) {
        longText = value.filter { it.isDigit() }.take(5)
        longText.toIntOrNull()?.let { longPress = it }
        persist()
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
        persist()
    }

    fun setSlopFromSlider(value: Float) {
        slop = value.roundToInt().coerceIn(1, 50)
        persist()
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
        sensiPreset = "custom"
        persist()
        val hold = aimHold
        val ctx = getApplication<Application>()
        launchShellAction("sensi") {
            ApexEngine.applySensiPro(ctx, safePtr, safeTap, safeMulti, safeLong, safeSlopInput, hold)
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
        val ctx = getApplication<Application>()
        launchShellAction("sensi_reset") { ApexEngine.resetSensiDefault(ctx) }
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
        val ctx = getApplication<Application>()
        launchShellAction("net") { ApexEngine.applyWarNetBoost(ctx, on) }
    }

    // --- Ping & jitter test (War Net diagnostics, no root required) ---

    fun updatePingHost(value: String) {
        pingHost = value.take(120)
    }

    fun updatePingPort(value: String) {
        pingPort = value.filter { it.isDigit() }.take(5)
    }

    fun usePingPreset(key: String) {
        val preset = ApexPing.findPreset(key) ?: return
        pingHost = preset.host
        pingPort = preset.port.toString()
        pingError = null
        pingResult = null
        savePingPrefs()
    }

    private fun savePingPrefs() {
        prefs.edit()
            .putString("ping_host", pingHost)
            .putString("ping_port", pingPort)
            .apply()
    }

    fun startPingTest() {
        if (pingRunning) return
        val host = pingHost.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .trimEnd('/')
        val port = pingPort.toIntOrNull()
        if (host.isBlank() || host.any { it.isWhitespace() } || host.contains("/")) {
            val msg = strings().pingInvalidHost
            pingError = msg
            appendLog(msg, true)
            showToast(msg)
            return
        }
        if (port == null || port !in 1..65535) {
            val msg = strings().pingInvalidPort
            pingError = msg
            appendLog(msg, true)
            showToast(msg)
            return
        }
        pingHost = host
        pingPort = port.toString()
        savePingPrefs()
        pingError = null
        pingResult = null
        pingDone = 0
        pingTotal = ApexPing.PROBES
        pingRunning = true
        appendLog("[PING] Probing $host:$port (${ApexPing.PROBES} TCP probes)...")
        pingJob = viewModelScope.launch {
            try {
                val result = ApexPing.run(host, port) { done, total ->
                    pingDone = done
                    pingTotal = total
                }
                pingResult = result
                val verdict = strings().pingVerdictLabel(result.verdict)
                val summary = if (result.received == 0) {
                    "WARN [PING] $host:$port unreachable (${result.lossPct}% loss)"
                } else {
                    "OK [PING] $host:$port | avg ${result.avgMs}ms | min ${result.minMs}ms | " +
                        "max ${result.maxMs}ms | jitter ${result.jitterMs}ms | " +
                        "loss ${result.lossPct}% | $verdict"
                }
                appendLog(summary, result.received == 0)
                showToast(strings().pingSummary(result.avgMs, result.jitterMs, result.lossPct, result.verdict))
            } catch (e: CancellationException) {
                appendLog("[PING] Test cancelled.")
                showToast(strings().pingCancelled)
                throw e
            } catch (e: Throwable) {
                val msg = strings().pingFailed(e.message ?: "Unknown host")
                pingError = msg
                appendLog(msg, true)
                showToast(msg)
            } finally {
                pingRunning = false
                pingJob = null
            }
        }
    }

    fun cancelPingTest() {
        if (!pingRunning) return
        pingJob?.cancel()
        pingJob = null
    }

    // --- v7.9 runtime permissions / automation / guard ---

    fun refreshRuntimePermissions() {
        val ctx = getApplication<Application>()
        overlayPermission = Settings.canDrawOverlays(ctx)
        usageAccess = ApexUsage.hasUsageAccess(ctx)
        dndPolicyAccess = ApexDnd.hasPolicyAccess(ctx)
        crosshairShape = prefs.getString("crosshair_shape", "cross") ?: "cross"
        crosshairColor = prefs.getString("crosshair_color", "#00D2FF") ?: "#00D2FF"
        crosshairGap = prefs.getInt("crosshair_gap", 6).coerceIn(0, 40)
        crosshairSize = prefs.getInt("crosshair_size", 18).coerceIn(4, 64)
        crosshairOpacity = prefs.getInt("crosshair_opacity", 85).coerceIn(10, 100)
        crosshairTargetOnly = prefs.getBoolean("crosshair_target_only", true)
        val prefEnabled = prefs.getBoolean(ApexCrosshair.KEY_ENABLED, false)
        if (prefEnabled && !overlayPermission) {
            ApexCrosshair.stop(ctx)
            crosshairEnabled = false
        } else {
            crosshairEnabled = prefEnabled && overlayPermission
        }
        firewallActive = prefs.getBoolean("firewall_active", false)
        autoDndEnabled = prefs.getBoolean("auto_dnd", false)
        autoProfilesEnabled = prefs.getBoolean("auto_profiles", false)
        guardHealthEnabled = prefs.getBoolean("shizuku_guard", false)
        guardAutoReapply = prefs.getBoolean("shizuku_auto_reapply", false)
        autoUnfreezeEnabled = prefs.getBoolean("auto_unfreeze_after_match", false)
        frozenApps = ApexFreeze.list(ctx).sorted()
        perGameCount = ApexPerGame.count(ctx)
        currentPkgHasProfile = ApexPerGame.load(ctx, pkg) != null
        autoCompile = prefs.getBoolean("auto_compile", false)
        autoCompileLast = prefs.getString("auto_compile_last", "") ?: ""
        batteryLimit = prefs.getInt("battery_limit", 80).coerceIn(60, 100)
    }

    fun onAppResumed() {
        refreshRuntimePermissions()
        val ctx = getApplication<Application>()
        if (crosshairEnabled && overlayPermission) {
            ApexCrosshair.start(ctx)
        }
        ApexGuardService.sync(ctx)
    }

    private fun reloadAllStateFromPrefs() {
        lang = prefs.getString("lang", "en") ?: "en"
        appName = prefs.getString("name", appName) ?: appName
        pkg = prefs.getString("pkg", pkg) ?: pkg
        drv = prefs.getString("drv", "default") ?: "default"
        therm = prefs.getString("therm", "balanced") ?: "balanced"
        fps = prefs.getInt("fps", 90)
        scale = prefs.getString("scale", "0.75") ?: "0.75"
        aa = prefs.getString("aa", "off") ?: "off"
        sensiPreset = prefs.getString("sensiPreset", "precision") ?: "precision"
        ptr = prefs.getInt("ptr", 4)
        tap = prefs.getInt("tap", 80)
        multi = prefs.getInt("multi", 90)
        longPress = prefs.getInt("long", 250)
        slop = prefs.getInt("slop", 3)
        aimHold = prefs.getBoolean("aimHold", true)
        showTouch = prefs.getBoolean("showTouch", false)
        anim = prefs.getString("anim", "0.0") ?: "0.0"
        blur = prefs.getBoolean("blur", true)
        boostProfile = prefs.getString(
            ApexProfiles.KEY_BOOST_PROFILE,
            ApexProfiles.DEFAULT_PROFILE
        ) ?: ApexProfiles.DEFAULT_PROFILE
        tapText = tap.toString()
        multiText = multi.toString()
        longText = longPress.toString()
        tunerActive = prefs.getStringSet(tunerKey(pkg), emptySet())?.toSet() ?: emptySet()
        refreshRuntimePermissions()
    }

    // --- v7.9 Crosshair Aim Overlay actions ---

    fun updateCrosshairShape(value: String) {
        if (crosshairShape == value) return
        crosshairShape = value
        prefs.edit().putString("crosshair_shape", value).apply()
        ApexCrosshair.refresh(getApplication())
    }

    fun updateCrosshairColor(value: String) {
        if (crosshairColor.equals(value, ignoreCase = true)) return
        crosshairColor = value
        prefs.edit().putString("crosshair_color", value).apply()
        ApexCrosshair.refresh(getApplication())
    }

    fun updateCrosshairGap(value: Int) {
        val v = value.coerceIn(0, 40)
        if (crosshairGap == v) return
        crosshairGap = v
        prefs.edit().putInt("crosshair_gap", v).apply()
        ApexCrosshair.refresh(getApplication())
    }

    fun updateCrosshairSize(value: Int) {
        val v = value.coerceIn(4, 64)
        if (crosshairSize == v) return
        crosshairSize = v
        prefs.edit().putInt("crosshair_size", v).apply()
        ApexCrosshair.refresh(getApplication())
    }

    fun updateCrosshairOpacity(value: Int) {
        val v = value.coerceIn(10, 100)
        if (crosshairOpacity == v) return
        crosshairOpacity = v
        prefs.edit().putInt("crosshair_opacity", v).apply()
        ApexCrosshair.refresh(getApplication())
    }

    fun updateCrosshairTargetOnly(value: Boolean) {
        if (crosshairTargetOnly == value) return
        crosshairTargetOnly = value
        prefs.edit().putBoolean("crosshair_target_only", value).apply()
        ApexCrosshair.refresh(getApplication())
    }

    fun toggleCrosshair() {
        val ctx = getApplication<Application>()
        if (!Settings.canDrawOverlays(ctx)) {
            overlayPermission = false
            showToast(strings().crosshairPermNeeded)
            return
        }
        overlayPermission = true
        if (crosshairEnabled) {
            ApexCrosshair.stop(ctx)
            crosshairEnabled = false
            showToast(strings().crosshairStopped)
        } else {
            val ok = ApexCrosshair.start(ctx)
            crosshairEnabled = ok
            showToast(if (ok) strings().crosshairStarted else strings().crosshairPermNeeded)
        }
    }

    // --- v7.9 Gyro & Touch Input Lab ---

    fun startGyroTest() {
        if (gyroRunning) return
        gyroRunning = true
        gyroError = null
        gyroResult = null
        val ctx = getApplication<Application>()
        gyroJob = viewModelScope.launch {
            try {
                val result = ApexInputLab.measureGyro(ctx)
                if (result == null) {
                    gyroError = strings().gyroUnavailable
                } else {
                    gyroResult = result
                    appendLog(
                        "OK [INPUT LAB] Gyro ${String.format(Locale.US, "%.1f", result.hz)} Hz • " +
                            "jitter ${String.format(Locale.US, "%.2f", result.jitterMs)} ms • ${result.samples} samples"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                gyroError = e.message ?: "Gyro test failed"
            } finally {
                gyroRunning = false
                gyroJob = null
            }
        }
    }

    fun resetGyroTest() {
        gyroJob?.cancel()
        gyroJob = null
        gyroRunning = false
        gyroResult = null
        gyroError = null
    }

    // --- v7.9 Bufferbloat & Loaded-Latency Test ---

    fun startBufferbloatTest() {
        if (bbRunning) return
        bbRunning = true
        bbStage = "IDLE LATENCY"
        bbProgress = 0
        bbResult = null
        bbError = null
        appendLog("[BUFFERBLOAT] Starting loaded-latency test...")
        bbJob = viewModelScope.launch {
            try {
                val result = ApexBufferbloat.run { stage, percent ->
                    bbStage = stage
                    bbProgress = percent
                }
                bbResult = result
                appendLog(
                    "OK [BUFFERBLOAT] grade ${result.grade} • added ${result.addedMs} ms • " +
                        "↓ ${result.downloadMbps} Mbps ↑ ${result.uploadMbps} Mbps"
                )
                showToast("BUFFERBLOAT: ${result.grade} • +${result.addedMs} ms")
            } catch (e: CancellationException) {
                appendLog("[BUFFERBLOAT] Test cancelled.")
                showToast(strings().bbCancelled)
                throw e
            } catch (e: Throwable) {
                val msg = e.message ?: "Bufferbloat test failed"
                bbError = msg
                appendLog("ERR: Bufferbloat — $msg", true)
                showToast("ERR: $msg")
            } finally {
                bbRunning = false
                bbJob = null
            }
        }
    }

    fun cancelBufferbloatTest() {
        if (!bbRunning) return
        bbJob?.cancel()
        bbJob = null
    }

    // --- v7.9 Network Signal Inspector ---

    fun refreshSignal() {
        if (signalLoading) return
        signalLoading = true
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            try {
                signalSnapshot = withContext(Dispatchers.IO) { ApexSignal.inspect(ctx) }
            } finally {
                signalLoading = false
            }
        }
    }

    // --- v7.9 Match Firewall ---

    fun startFirewall() {
        val ctx = getApplication<Application>()
        val ok = ApexFirewallService.start(ctx, pkg)
        firewallActive = ok
        val msg = if (ok) strings().fwStarted else strings().fwFailed
        appendLog(if (ok) "OK [FIREWALL] $msg" else "ERR: $msg", !ok)
        showToast(msg)
    }

    fun stopFirewall() {
        ApexFirewallService.stop(getApplication())
        firewallActive = false
        appendLog("OK [FIREWALL] ${strings().fwStopped}")
        showToast(strings().fwStopped)
    }

    // --- v7.9 Per-game Auto Profiles ---

    fun saveCurrentPerGameProfile() {
        val ctx = getApplication<Application>()
        val profile = SavedGameProfile(boostProfile, fps, scale, aa, anim, blur)
        ApexPerGame.save(ctx, pkg, profile)
        perGameCount = ApexPerGame.count(ctx)
        currentPkgHasProfile = true
        appendLog(
            "OK [PER-GAME] Saved $pkg → ${profile.profile} ${profile.fps}Hz " +
                "${profile.scale}x AA=${profile.aa} anim=${profile.anim} blur=${profile.blur}"
        )
        showToast(strings().perGameSaved(appName))
    }

    fun removeCurrentPerGameProfile() {
        val ctx = getApplication<Application>()
        ApexPerGame.remove(ctx, pkg)
        perGameCount = ApexPerGame.count(ctx)
        currentPkgHasProfile = false
        appendLog("OK [PER-GAME] Removed saved profile for $pkg")
        showToast(strings().perGameRemoved(appName))
    }

    // --- v7.9 Guard service toggles ---

    private fun syncGuard() {
        ApexGuardService.sync(getApplication())
    }

    fun toggleAutoDnd(enabled: Boolean) {
        autoDndEnabled = enabled
        prefs.edit().putBoolean("auto_dnd", enabled).apply()
        syncGuard()
        if (enabled && !dndPolicyAccess && !ShellExecutor.isShellReady()) {
            showToast(strings().autoDndHint)
        }
    }

    fun toggleAutoProfiles(enabled: Boolean) {
        autoProfilesEnabled = enabled
        prefs.edit().putBoolean("auto_profiles", enabled).apply()
        syncGuard()
    }

    fun toggleGuardHealth(enabled: Boolean) {
        guardHealthEnabled = enabled
        prefs.edit().putBoolean("shizuku_guard", enabled).apply()
        syncGuard()
    }

    fun toggleGuardAutoReapply(enabled: Boolean) {
        guardAutoReapply = enabled
        prefs.edit().putBoolean("shizuku_auto_reapply", enabled).apply()
    }

    fun toggleAutoUnfreeze(enabled: Boolean) {
        autoUnfreezeEnabled = enabled
        prefs.edit().putBoolean("auto_unfreeze_after_match", enabled).apply()
        syncGuard()
    }

    // --- v7.9 Freeze List ---

    private fun refreshFrozenList() {
        frozenApps = ApexFreeze.list(getApplication()).sorted()
    }

    fun freezeTargetApp() {
        val ctx = getApplication<Application>()
        val target = pkg
        launchShellAction(
            label = "freeze",
            startLog = "[FREEZE] Freezing $target ...",
            onComplete = { result ->
                if (result.trim().startsWith("OK")) refreshFrozenList()
            }
        ) { ApexFreeze.freeze(ctx, target) }
    }

    fun unfreezePkg(target: String) {
        val ctx = getApplication<Application>()
        launchShellAction(
            label = "unfreeze",
            startLog = "[FREEZE] Unfreezing $target ...",
            onComplete = { result ->
                if (result.trim().startsWith("OK")) refreshFrozenList()
            }
        ) { ApexFreeze.unfreeze(ctx, target) }
    }

    fun unfreezeAllFrozen() {
        val ctx = getApplication<Application>()
        launchShellAction(
            label = "unfreeze_all",
            startLog = "[FREEZE] Unfreezing all frozen apps...",
            onComplete = { result ->
                if (result.trim().startsWith("OK")) refreshFrozenList()
            }
        ) { ApexFreeze.unfreezeAll(ctx) }
    }

    // --- v7.9 Auto Speed Compile ---

    fun toggleAutoCompile(enabled: Boolean) {
        autoCompile = enabled
        prefs.edit().putBoolean("auto_compile", enabled).apply()
        val ctx = getApplication<Application>()
        if (enabled) ApexCompileJobService.schedule(ctx) else ApexCompileJobService.cancel(ctx)
        showToast(if (enabled) strings().compileScheduled else strings().compileCancelled)
    }

    fun runSpeedProfileNow() {
        val ctx = getApplication<Application>()
        val target = pkg
        launchShellAction(
            label = "speed_profile",
            startLog = "[AUTO COMPILE] Running speed-profile for $target ...",
            onComplete = { result ->
                if (result.trim().startsWith("OK")) {
                    val stamp = "${System.currentTimeMillis()}|$target|$result"
                    prefs.edit().putString("auto_compile_last", stamp).apply()
                }
                autoCompileLast = prefs.getString("auto_compile_last", "") ?: ""
            }
        ) { ApexCompileJobService.runCompile(target) }
    }

    fun resetSpeedCompile() {
        val ctx = getApplication<Application>()
        val target = pkg
        launchShellAction(
            label = "compile_reset",
            startLog = "[AUTO COMPILE] Resetting compiled code for $target ...",
            onComplete = {
                autoCompileLast = prefs.getString("auto_compile_last", "") ?: ""
            }
        ) { ApexCompileJobService.resetCompile(ctx, target) }
    }

    // --- v7.9 Config Export / Import ---

    fun exportConfigText(): String = ApexConfigIO.export(getApplication())

    fun importConfigText(text: String): Boolean {
        val ctx = getApplication<Application>()
        val result = ApexConfigIO.importJson(ctx, text)
        appendLog(result)
        showToast(result.lineSequence().firstOrNull()?.take(110) ?: result)
        if (!result.trim().startsWith("OK")) return false
        reloadAllStateFromPrefs()
        if (prefs.getBoolean("auto_compile", false)) {
            ApexCompileJobService.schedule(ctx)
        } else {
            ApexCompileJobService.cancel(ctx)
        }
        ApexGuardService.sync(ctx)
        ApexCrosshair.refresh(ctx)
        return true
    }

    // --- v7.9 Battery Care (root-only charge limit) ---

    fun updateBatteryLimit(value: Int) {
        batteryLimit = value.coerceIn(60, 100)
        prefs.edit().putInt("battery_limit", batteryLimit).apply()
    }

    fun applyBatteryLimit() {
        if (!ShellExecutor.isRootAvailable()) {
            val msg = strings().batteryRootLocked
            appendLog(msg, true)
            showToast(msg)
            return
        }
        val limit = batteryLimit
        launchShellAction("battery_limit") { ApexBatteryCare.setLimit(limit) }
    }

    fun restoreBatteryLimit() {
        if (!ShellExecutor.isRootAvailable()) {
            val msg = strings().batteryRootLocked
            appendLog(msg, true)
            showToast(msg)
            return
        }
        batteryLimit = 100
        prefs.edit().putInt("battery_limit", 100).apply()
        launchShellAction("battery_limit_restore") { ApexBatteryCare.setLimit(100) }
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
    private fun tr(en: String, id: String) = if (lang == "id") id else en

    private fun parseVersionCode(tag: String): Int {
        val m = Regex("^[vV]?(\\d+)\\.(\\d+)(?:\\.(\\d+))?(?:[-+].*)?$")
            .find(tag.trim()) ?: return 0
        val major = m.groupValues[1].toIntOrNull() ?: return 0
        val minor = m.groupValues[2].toIntOrNull() ?: return 0
        val patch = m.groupValues[3].toIntOrNull() ?: 0
        return major * 10000 + minor * 100 + patch
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    val connection = URL(UPDATE_API).openConnection() as HttpURLConnection
                    try {
                        connection.requestMethod = "GET"
                        connection.connectTimeout = 10000
                        connection.readTimeout = 10000
                        connection.addRequestProperty("Accept", "application/vnd.github.v3+json")
                        connection.addRequestProperty("User-Agent", "LIGHT-APEX-App")
                        if (connection.responseCode != 200) {
                            throw java.io.IOException("HTTP ${connection.responseCode}")
                        }
                        connection.inputStream.bufferedReader().use { it.readText() }
                    } finally {
                        connection.disconnect()
                    }
                }

                val releaseJson = JSONObject(response)
                val tagName = releaseJson.optString("tag_name")
                val releaseBody = releaseJson.optString("body")
                val dlUrl = run {
                    val assets = releaseJson.optJSONArray("assets")
                    var result = ""
                    if (assets != null) {
                        for (i in 0 until assets.length()) {
                            val asset = assets.optJSONObject(i) ?: continue
                            val url = asset.optString("browser_download_url")
                            if (url.isBlank()) continue
                            if (result.isBlank()) result = url
                            if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                                result = url
                                break
                            }
                        }
                    }
                    result
                }
                if (tagName.isBlank()) return@launch

                latestVersion = tagName
                downloadUrl = dlUrl

                if (parseVersionCode(tagName) > CURRENT_VERSION_CODE) {
                    changelog = cleanChangelog(releaseBody)
                    if (dlUrl.isBlank()) {
                        downloadStatus = tr(
                            "Update found but no APK asset is attached.",
                            "Update ditemukan tapi file APK tidak dilampirkan."
                        )
                    } else {
                        updateAvailable = true
                        showUpdateDialog = true
                        downloadStatus = strings().updateWaiting(tagName)
                        notifyUpdateAvailable(tagName, dlUrl, changelog)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                downloadStatus = tr(
                    "Update check failed: ${e.message ?: e.toString()}",
                    "Gagal cek update: ${e.message ?: e.toString()}"
                )
            }
        }
    }

    fun downloadApk(urlString: String) {
        if (isDownloading) return
        val cacheDir = getApplication<Application>().cacheDir
        val target = File(cacheDir, UPDATE_APK_NAME)
        val part = File(cacheDir, "$UPDATE_APK_NAME.part")
        viewModelScope.launch {
            isDownloading = true
            downloadStatus = tr("Downloading...", "Mengunduh...")
            downloadProgress = 0
            try {
                if (!urlString.startsWith("https://")) {
                    downloadStatus = tr("Invalid download URL.", "URL unduhan tidak valid.")
                    return@launch
                }
                val completed = withContext(Dispatchers.IO) {
                    val connection = URL(urlString).openConnection() as HttpURLConnection
                    try {
                        connection.connectTimeout = 15000
                        connection.readTimeout = 15000
                        connection.instanceFollowRedirects = true
                        val code = connection.responseCode
                        if (code !in 200..299) {
                            throw java.io.IOException("HTTP $code")
                        }
                        val totalLength = connection.contentLengthLong
                        var totalRead = 0L
                        var lastPct = -1
                        connection.inputStream.use { input ->
                            FileOutputStream(part).use { output ->
                                val buffer = ByteArray(8192)
                                while (true) {
                                    if (!isActive) {
                                        part.delete()
                                        return@withContext false
                                    }
                                    val read = input.read(buffer)
                                    if (read == -1) break
                                    output.write(buffer, 0, read)
                                    totalRead += read
                                    if (totalLength > 0) {
                                        val pct = ((totalRead * 100) / totalLength)
                                            .toInt().coerceIn(0, 100)
                                        if (pct != lastPct) {
                                            lastPct = pct
                                            withContext(Dispatchers.Main) {
                                                downloadProgress = pct
                                            }
                                        }
                                    }
                                }
                                output.flush()
                            }
                        }
                        if (part.length() <= 0L) {
                            part.delete()
                            throw java.io.IOException("Empty APK file")
                        }
                        if (target.exists()) target.delete()
                        if (!part.renameTo(target)) {
                            part.copyTo(target, overwrite = true)
                            part.delete()
                        }
                        true
                    } finally {
                        connection.disconnect()
                        if (part.exists()) part.delete()
                    }
                }
                if (!completed) {
                    downloadProgress = 0
                    downloadStatus = tr("Download cancelled.", "Unduhan dibatalkan.")
                    return@launch
                }
                downloadProgress = 100
                downloadStatus = tr(
                    "Download complete. Opening installer...",
                    "Unduhan selesai. Membuka installer..."
                )
                openInstaller()
            } catch (e: CancellationException) {
                part.delete()
                throw e
            } catch (e: Exception) {
                part.delete()
                downloadProgress = 0
                downloadStatus = tr(
                    "Download failed: ${e.message ?: e.toString()}",
                    "Gagal unduh: ${e.message ?: e.toString()}"
                )
            } finally {
                isDownloading = false
            }
        }
    }

    fun openInstaller() {
        val ctx = getApplication<Application>()
        val file = File(ctx.cacheDir, UPDATE_APK_NAME)
        if (!file.exists() || file.length() <= 0L) {
            downloadProgress = 0
            val msg = tr(
                "Downloaded APK not found. Please download again.",
                "APK hasil unduhan tidak ditemukan. Silakan unduh ulang."
            )
            downloadStatus = msg
            showToast(msg)
            return
        }
        try {
            installApk(file)
        } catch (e: Exception) {
            val msg = tr(
                "Failed to open installer: ${e.message ?: e.toString()}",
                "Gagal membuka installer: ${e.message ?: e.toString()}"
            )
            downloadStatus = msg
            showToast(msg)
        }
    }

    private fun installApk(file: File) {
        val ctx = getApplication<Application>()
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(
                FileProvider.getUriForFile(ctx, "${ctx.packageName}.provider", file),
                "application/vnd.android.package-archive"
            )
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        ctx.startActivity(intent)
    }

    private fun cleanChangelog(raw: String): String {
        if (raw.isBlank()) return ""
        val out = ArrayList<String>()
        for (line in raw.replace("\r\n", "\n").replace("\r", "\n").lines()) {
            var l = line.trim()
            if (l.isEmpty()) {
                if (out.isNotEmpty() && out.last().isNotEmpty()) out.add("")
                continue
            }
            l = l.replace(Regex("^#{1,6}\\s*"), "")
            l = l.replace(Regex("^[-*+]\\s+"), "• ")
            l = l.replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
            l = l.replace(Regex("__(.+?)__"), "$1")
            l = l.replace(Regex("`([^`]+)`"), "$1")
            l = l.replace(Regex("\\[([^\\]]+)\\]\\(([^)]+)\\)"), "$1 ($2)")
            out.add(l)
        }
        return out.joinToString("\n").trim().take(1800)
    }

    private fun notifyUpdateAvailable(tagName: String, dlUrl: String, changelogText: String) {
        if (prefs.getString(KEY_NOTIFIED_TAG, "") == tagName) return
        val posted = UpdateNotifier.notifyUpdate(
            ctx = getApplication<Application>(),
            title = tr("LIGHT APEX Update Available", "Update LIGHT APEX Tersedia"),
            message = tr(
                "Version $tagName is ready. Tap to download and install.",
                "Versi $tagName sudah siap. Ketuk untuk unduh dan pasang."
            ),
            versionTag = tagName,
            url = dlUrl,
            changelog = changelogText
        )
        if (posted) {
            prefs.edit().putString(KEY_NOTIFIED_TAG, tagName).apply()
        }
    }

    fun onUpdateNotificationOpened(version: String, url: String, changelogText: String = "") {
        if (version.isNotBlank()) {
            if (version != latestVersion) changelog = ""
            latestVersion = version
            if (url.isNotBlank()) downloadUrl = url
            if (changelogText.isNotBlank()) changelog = cleanChangelog(changelogText)
            prefs.edit().putString(KEY_NOTIFIED_TAG, version).apply()
            if (parseVersionCode(version) > CURRENT_VERSION_CODE) {
                updateAvailable = true
                showUpdateDialog = true
                downloadStatus = strings().updateWaiting(version)
                return
            }
        }
        if (updateAvailable) {
            showUpdateDialog = true
        } else {
            checkForUpdates()
        }
    }

    fun dismissUpdateDialog() {
        showUpdateDialog = false
    }

    companion object {
        private const val UPDATE_API =
            "https://api.github.com/repos/LIGHTKRUSHER/LIGHT-APEX/releases/latest"
        private const val UPDATE_APK_NAME = "LIGHT-APEX-update.apk"
        private const val KEY_NOTIFIED_TAG = "notified_update_tag"
        // Keep in sync with versionName "7.9-APEX" in app/build.gradle
        private const val CURRENT_VERSION_CODE = 7 * 10000 + 9 * 100
        private val PACKAGE_REGEX = Regex("^[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+$")
        private val RES_REGEX = Regex("^\\d+x\\d+$")
        private val DPI_REGEX = Regex("^\\d+$")
    }
}
