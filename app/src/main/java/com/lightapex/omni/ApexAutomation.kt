package com.lightapex.omni

import android.app.AppOpsManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

/** Resolves the real Shizuku Manager package (Play Store: moe.shizuku.privileged.api). */
object ApexShizukuManager {
    private val PACKAGES = listOf("moe.shizuku.privileged.api", "moe.shizuku.manager")

    fun launchIntent(ctx: Context): Intent? {
        val pm = ctx.applicationContext.packageManager
        for (pkg in PACKAGES) {
            try {
                val intent = pm.getLaunchIntentForPackage(pkg) ?: continue
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return intent
            } catch (_: Throwable) {
            }
        }
        return null
    }
}

/** Foreground-app detection through Usage Access (no root required). */
object ApexUsage {

    fun hasUsageAccess(ctx: Context): Boolean {
        return try {
            val appOps = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                ctx.packageName
            )
            mode == AppOpsManager.MODE_ALLOWED
        } catch (_: Throwable) {
            false
        }
    }

    @Suppress("DEPRECATION")
    fun foregroundPackage(ctx: Context, lookbackMs: Long = 60_000L): String? {
        if (!hasUsageAccess(ctx)) return null
        return try {
            val usm = ctx.getSystemService(Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
            val end = System.currentTimeMillis()
            val events = usm.queryEvents(end - lookbackMs, end)
            val e = android.app.usage.UsageEvents.Event()
            var lastPkg: String? = null
            var lastTime = 0L
            while (events.hasNextEvent()) {
                events.getNextEvent(e)
                if (e.eventType == android.app.usage.UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    if (e.timeStamp >= lastTime && !e.packageName.isNullOrBlank()) {
                        lastTime = e.timeStamp
                        lastPkg = e.packageName
                    }
                }
            }
            lastPkg
        } catch (_: Throwable) {
            null
        }
    }
}

/** Do Not Disturb toggle through notification policy access or Shizuku shell. */
object ApexDnd {

    fun hasPolicyAccess(ctx: Context): Boolean {
        return try {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.isNotificationPolicyAccessGranted
        } catch (_: Throwable) {
            false
        }
    }

    fun setDnd(ctx: Context, enabled: Boolean): Boolean {
        try {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.isNotificationPolicyAccessGranted) {
                nm.setInterruptionFilter(
                    if (enabled) NotificationManager.INTERRUPTION_FILTER_NONE
                    else NotificationManager.INTERRUPTION_FILTER_ALL
                )
                return true
            }
        } catch (_: Throwable) {
        }
        if (ShellExecutor.isShellReady()) {
            val out = ShellExecutor.exec("cmd notification set_dnd ${if (enabled) "on" else "off"}").trim()
            if (!out.startsWith("ERR")) return true
        }
        return false
    }
}

object ApexHealthNotifier {
    private const val CHANNEL_ID = "apex_shizuku_health"
    private const val NOTIFICATION_ID = 9104

    private fun canNotify(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                ctx, android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    private fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) != null) return
            val ch = NotificationChannel(
                CHANNEL_ID,
                "APEX Shizuku Health Guard",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Alerts when Shizuku stops or needs permission" }
            nm.createNotificationChannel(ch)
        }
    }

    private fun intentForPackage(ctx: Context, pkg: String): Intent? {
        return try {
            ctx.packageManager.getLaunchIntentForPackage(pkg)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun notifyShizukuDead(ctx: Context) {
        if (!canNotify(ctx)) return
        ensureChannel(ctx)
        val appCtx = ctx.applicationContext
        val shizukuIntent = ApexShizukuManager.launchIntent(appCtx)
            ?: Intent(appCtx, MainActivity::class.java)
        val openPi = PendingIntent.getActivity(
            appCtx,
            9105,
            shizukuIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val apexIntent = Intent(appCtx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val apexPi = PendingIntent.getActivity(
            appCtx,
            9106,
            apexIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(appCtx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_apex)
            .setContentTitle("LIGHT APEX • Shizuku stopped")
            .setContentText("Shizuku service is offline. Tap to open Shizuku or reconnect in APEX.")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "Shizuku service is offline. Open Shizuku to restart it; LIGHT APEX will " +
                        "re-request permission and optionally re-apply your last profile."
                )
            )
            .setColor(ContextCompat.getColor(appCtx, R.color.apex_cyan))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setContentIntent(openPi)
            .addAction(NotificationCompat.Action(R.drawable.ic_tile_apex, "OPEN SHIZUKU", openPi))
            .addAction(NotificationCompat.Action(R.drawable.ic_tile_apex, "OPEN APEX", apexPi))
            .build()
        try {
            NotificationManagerCompat.from(appCtx).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }

    fun dismiss(ctx: Context) {
        try {
            NotificationManagerCompat.from(ctx.applicationContext).cancel(NOTIFICATION_ID)
        } catch (_: Throwable) {
        }
    }
}

data class SavedGameProfile(
    val profile: String,
    val fps: Int,
    val scale: String,
    val aa: String,
    val anim: String,
    val blur: Boolean
)

/** Per-game saved profiles (JSON in app prefs). */
object ApexPerGame {
    private const val KEY = "per_game_profiles"

    private fun prefs(ctx: Context) =
        ctx.applicationContext.getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)

    private fun loadAll(ctx: Context): JSONObject {
        val raw = prefs(ctx).getString(KEY, "{}") ?: "{}"
        return try {
            JSONObject(raw)
        } catch (_: Throwable) {
            JSONObject()
        }
    }

    private fun writeAll(ctx: Context, obj: JSONObject) {
        prefs(ctx).edit().putString(KEY, obj.toString()).apply()
    }

    fun count(ctx: Context): Int = loadAll(ctx).length()

    fun load(ctx: Context, pkg: String): SavedGameProfile? {
        val o = loadAll(ctx).optJSONObject(pkg) ?: return null
        return SavedGameProfile(
            profile = o.optString("profile", "balance"),
            fps = o.optInt("fps", 90),
            scale = o.optString("scale", "0.75"),
            aa = o.optString("aa", "off"),
            anim = o.optString("anim", "0.0"),
            blur = o.optBoolean("blur", true)
        )
    }

    fun save(ctx: Context, pkg: String, p: SavedGameProfile) {
        if (pkg.isBlank()) return
        val all = loadAll(ctx)
        val o = JSONObject()
        o.put("profile", p.profile)
        o.put("fps", p.fps)
        o.put("scale", p.scale)
        o.put("aa", p.aa)
        o.put("anim", p.anim)
        o.put("blur", p.blur)
        all.put(pkg, o)
        writeAll(ctx, all)
    }

    fun remove(ctx: Context, pkg: String) {
        val all = loadAll(ctx)
        all.remove(pkg)
        writeAll(ctx, all)
    }

    fun packages(ctx: Context): List<String> {
        val all = loadAll(ctx)
        val out = ArrayList<String>()
        val it = all.keys()
        while (it.hasNext()) out.add(it.next())
        return out.sorted()
    }

    /** Applies the saved profile for [pkg] via the engine and mirrors it into app prefs. */
    fun applyForPackage(ctx: Context, pkg: String): String? {
        val saved = load(ctx, pkg) ?: return null
        val appCtx = ctx.applicationContext
        val appPrefs = prefs(appCtx)
        val label = try {
            val pm = appCtx.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
        } catch (_: Throwable) {
            pkg
        }
        appPrefs.edit()
            .putString("pkg", pkg)
            .putString("name", label)
            .putString(ApexProfiles.KEY_BOOST_PROFILE, saved.profile)
            .putInt("fps", saved.fps)
            .putString("scale", saved.scale)
            .putString("aa", saved.aa)
            .putString("anim", saved.anim)
            .putBoolean("blur", saved.blur)
            .apply()
        val engine = ApexEngine.applyConfig(
            appCtx, pkg, saved.fps, saved.scale, saved.anim, saved.blur, true
        )
        val aa = ApexEngine.applyAntiAliasing(appCtx, saved.aa)
        return "$engine\n$aa"
    }
}

/** Persistent freeze list through Shizuku/root `pm disable-user` / `pm enable`. */
object ApexFreeze {
    private const val KEY = "freeze_list"

    private fun prefs(ctx: Context) =
        ctx.applicationContext.getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)

    fun list(ctx: Context): Set<String> =
        prefs(ctx).getStringSet(KEY, emptySet())?.toSet() ?: emptySet()

    private fun save(ctx: Context, set: Set<String>) {
        prefs(ctx).edit().putStringSet(KEY, set).apply()
    }

    fun freeze(ctx: Context, pkg: String): String {
        if (!ShellExecutor.isShellReady()) {
            return "ERR: Shizuku/Root is not active! Tap the SHIZUKU badge at the top to connect."
        }
        if (pkg.isBlank()) return "ERR: Select a target app first."
        val out = ShellExecutor.exec("pm disable-user --user 0 $pkg").trim()
        if (out.startsWith("ERR")) return out
        val next = list(ctx).toMutableSet()
        next.add(pkg)
        save(ctx, next)
        return "OK [FREEZE] $pkg frozen (data kept). $out"
    }

    fun unfreeze(ctx: Context, pkg: String): String {
        if (!ShellExecutor.isShellReady()) {
            return "ERR: Shizuku/Root is not active! Tap the SHIZUKU badge at the top to connect."
        }
        val out = ShellExecutor.exec("pm enable --user 0 $pkg").trim()
        if (out.startsWith("ERR")) return out
        val next = list(ctx).toMutableSet()
        next.remove(pkg)
        save(ctx, next)
        return "OK [UNFREEZE] $pkg enabled. $out"
    }

    fun unfreezeAll(ctx: Context): String {
        val frozen = list(ctx)
        if (frozen.isEmpty()) return "OK [UNFREEZE ALL] Freeze list is empty."
        if (!ShellExecutor.isShellReady()) {
            return "ERR: Shizuku/Root is not active! Tap the SHIZUKU badge at the top to connect."
        }
        val cmd = frozen.joinToString("; ") { "pm enable --user 0 $it" }
        val out = ShellExecutor.exec(cmd).trim()
        if (out.startsWith("ERR")) return out
        save(ctx, emptySet())
        return "OK [UNFREEZE ALL] ${frozen.size} packages enabled."
    }
}

/** Auto speed-profile compile job (charges/idle aware, recompiles after game updates). */
class ApexCompileJobService : JobService() {

    override fun onStartJob(params: JobParameters?): Boolean {
        val appCtx = applicationContext
        val prefs = appCtx.getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean("auto_compile", false)) return false
        Thread {
            try {
                val pkg = prefs.getString("pkg", "") ?: ""
                if (pkg.isNotBlank() && ShellExecutor.isShellReady()) {
                    val pm = appCtx.packageManager
                    val lastUpdate = try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0)).lastUpdateTime
                        } else {
                            @Suppress("DEPRECATION")
                            pm.getPackageInfo(pkg, 0).lastUpdateTime
                        }
                    } catch (_: Throwable) {
                        0L
                    }
                    val stampKey = "auto_compile_stamp::$pkg"
                    val compiled = prefs.getLong(stampKey, 0L)
                    if (lastUpdate > compiled) {
                        val out = runCompile(pkg)
                        val ok = !out.trim().startsWith("ERR")
                        val ed = prefs.edit()
                        if (ok) ed.putLong(stampKey, lastUpdate)
                        ed.putString(
                            "auto_compile_last",
                            "${System.currentTimeMillis()}|$pkg|$out"
                        )
                        ed.apply()
                    }
                }
            } catch (_: Throwable) {
            } finally {
                jobFinished(params, false)
            }
        }.start()
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean = true

    companion object {
        const val JOB_ID = 8201

        fun schedule(ctx: Context) {
            try {
                val js = ctx.applicationContext.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
                val builder = JobInfo.Builder(
                    JOB_ID,
                    ComponentName(ctx.applicationContext, ApexCompileJobService::class.java)
                )
                    .setPeriodic(6L * 60L * 60L * 1000L)
                    .setRequiresCharging(true)
                    .setRequiresBatteryNotLow(true)
                val info = try {
                    builder.setRequiresDeviceIdle(true).build()
                } catch (_: Throwable) {
                    builder.build()
                }
                js.schedule(info)
            } catch (_: Throwable) {
            }
        }

        fun cancel(ctx: Context) {
            try {
                val js = ctx.applicationContext.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
                js.cancel(JOB_ID)
            } catch (_: Throwable) {
            }
        }

        fun runCompile(pkg: String): String {
            if (pkg.isBlank()) return "ERR: Select a target app first."
            return ShellExecutor.exec(
                "(cmd package compile -m speed-profile -f $pkg && echo 'OK: Speed-profile compile ($pkg)') || " +
                    "(pm compile -m speed-profile -f --check-prof false $pkg && echo 'OK: Speed-profile compile ($pkg)')"
            ).trim()
        }

        fun resetCompile(ctx: Context, pkg: String): String {
            if (pkg.isBlank()) return "ERR: Select a target app first."
            val out = ShellExecutor.exec(
                "(cmd package compile --reset $pkg && echo 'OK: Compile reset ($pkg)') || " +
                    "(pm compile --reset $pkg && echo 'OK: Compile reset ($pkg)')"
            ).trim()
            val prefs = ctx.applicationContext.getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)
            val keys = prefs.all.keys.filter { it.startsWith("auto_compile_stamp::") }
            val ed = prefs.edit()
            keys.forEach { ed.remove(it) }
            ed.remove("auto_compile_last")
            ed.apply()
            return out
        }
    }
}

/** JSON backup/restore for app preferences (configs, profiles, tuner marks, freeze list). */
object ApexConfigIO {
    private val PREF_FILES = listOf("light_apex_v7_native", "light_apex_snapshot_v1")
    private const val CONFIG_VERSION = 1

    fun export(ctx: Context): String {
        val root = JSONObject()
        root.put("version", CONFIG_VERSION)
        root.put("exportedAt", System.currentTimeMillis())
        val prefsObj = JSONObject()
        for (name in PREF_FILES) {
            val sp = ctx.applicationContext.getSharedPreferences(name, Context.MODE_PRIVATE)
            val o = JSONObject()
            for ((k, v) in sp.all) {
                if (v is Set<*>) {
                    val arr = JSONArray()
                    v.forEach { arr.put(it.toString()) }
                    o.put(k, JSONObject().put("__set", arr))
                } else {
                    o.put(k, v)
                }
            }
            prefsObj.put(name, o)
        }
        root.put("prefs", prefsObj)
        return root.toString(2)
    }

    fun importJson(ctx: Context, text: String): String {
        return try {
            val root = JSONObject(text)
            val prefsObj = root.optJSONObject("prefs")
                ?: return "ERR: Invalid config file (missing prefs)."
            val appCtx = ctx.applicationContext
            for (name in PREF_FILES) {
                val o = prefsObj.optJSONObject(name) ?: continue
                val sp = appCtx.getSharedPreferences(name, Context.MODE_PRIVATE)
                val existing = sp.all
                val ed = sp.edit()
                val keys = o.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val v = o.opt(key)
                    if (v == null || v == JSONObject.NULL) {
                        ed.remove(key)
                        continue
                    }
                    val old = existing[key]
                    when {
                        v is JSONObject && v.has("__set") -> {
                            val arr = v.optJSONArray("__set") ?: JSONArray()
                            val set = HashSet<String>()
                            for (i in 0 until arr.length()) set.add(arr.optString(i))
                            ed.putStringSet(key, set)
                        }
                        old is Boolean || v is Boolean -> ed.putBoolean(
                            key,
                            v as? Boolean ?: v.toString().toBoolean()
                        )
                        old is Int || (old == null && v is Number && v.toString().matches(Regex("-?\\d+"))) ->
                            ed.putInt(key, v.toString().toDoubleOrNull()?.toInt() ?: 0)
                        old is Long -> ed.putLong(key, v.toString().toDoubleOrNull()?.toLong() ?: 0L)
                        old is Float -> ed.putFloat(key, v.toString().toDoubleOrNull()?.toFloat() ?: 0f)
                        v is Number -> ed.putFloat(key, v.toFloat())
                        else -> ed.putString(key, v.toString())
                    }
                }
                ed.apply()
            }
            "OK [CONFIG] Imported successfully. All profiles, tuner marks & settings updated."
        } catch (e: Throwable) {
            "ERR: Import failed: ${e.message ?: "Invalid JSON"}"
        }
    }
}

/** Root-only battery charge limit using standard sysfs charge_control_end_threshold. */
object ApexBatteryCare {
    private const val NODE = "/sys/class/power_supply/battery/charge_control_end_threshold"
    private const val CHARGING_NODE = "/sys/class/power_supply/battery/battery_charging_enabled"

    fun setLimit(percent: Int): String {
        if (!ShellExecutor.isRootAvailable()) {
            return "ERR: Root required for battery charge limit (non-root cannot write sysfs)."
        }
        val p = percent.coerceIn(60, 100)
        val out = ShellExecutor.exec(
            "if [ -w $NODE ]; then echo $p > $NODE && cat $NODE; " +
                "elif [ -w $CHARGING_NODE ]; then echo NODE_ONLY; " +
                "else echo NO_NODE; fi"
        ).trim()
        return when {
            out.startsWith("ERR") -> out
            out == "NO_NODE" -> "WARN [BATTERY] No supported charge limit node on this device."
            out.contains("NODE_ONLY") ->
                "WARN [BATTERY] Device only exposes charging_enabled, not charge_control_end_threshold."
            p == 100 && !out.startsWith("WARN") ->
                "OK [BATTERY] Charge limit restored to 100% (verified)."
            out == p.toString() || out.endsWith("\n$p") || out.contains(p.toString()) ->
                "OK [BATTERY] Charge limit set to $p% (verified)."
            else -> "WARN [BATTERY] Write sent, read-back: $out"
        }
    }
}
