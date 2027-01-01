package com.lightapex.omni

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Unified foreground guard for:
 * - Gaming Auto-DND (Usage Access + notification policy / Shizuku shell)
 * - Per-game auto profiles (apply saved profile when a game comes to foreground)
 * - Optional auto-unfreeze after the target match ends
 * - Shizuku health watchdog (dead-binder notification + optional profile re-apply)
 */
class ApexGuardService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var loopJob: Job? = null
    private var lastForeground: String? = null
    private var lastSeenForeground: String? = null
    private var wasInTarget = false
    private var dndByUs = false
    private var shizukuWasDead = false

    private fun prefs() =
        applicationContext.getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            Handler(Looper.getMainLooper()).post { stopSelf() }
            return START_NOT_STICKY
        }
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIF_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIF_ID, notification)
        }
        if (loopJob == null || loopJob?.isActive != true) {
            loopJob = scope.launch {
                while (isActive) {
                    try {
                        tick()
                    } catch (_: Throwable) {
                    }
                    delay(2000L)
                }
            }
        }
        return START_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) != null) return
            val ch = NotificationChannel(
                CHANNEL_ID,
                "APEX Game Guard",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Auto-DND, per-game profiles and Shizuku health watchdog"
                setShowBadge(false)
            }
            nm.createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            NOTIF_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(this, ApexGuardService::class.java).setAction(ACTION_STOP)
        val stopPi = PendingIntent.getService(
            this,
            NOTIF_ID + 1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_apex)
            .setContentTitle("LIGHT APEX • Game Guard")
            .setContentText("Auto-DND, per-game profiles & Shizuku watchdog active")
            .setColor(ContextCompat.getColor(this, R.color.apex_cyan))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openPi)
            .addAction(NotificationCompat.Action(R.drawable.ic_tile_apex, "STOP", stopPi))
            .build()
    }

    private fun anyFeatureEnabled(p: android.content.SharedPreferences): Boolean {
        return p.getBoolean("auto_dnd", false) ||
            p.getBoolean("auto_profiles", false) ||
            p.getBoolean("shizuku_guard", false) ||
            p.getBoolean("auto_unfreeze_after_match", false)
    }

    private fun tick() {
        val p = prefs()
        if (!anyFeatureEnabled(p)) {
            Handler(Looper.getMainLooper()).post { stopSelf() }
            return
        }

        val autoDnd = p.getBoolean("auto_dnd", false)
        val autoProfiles = p.getBoolean("auto_profiles", false)
        val shizukuGuard = p.getBoolean("shizuku_guard", false)
        val autoUnfreeze = p.getBoolean("auto_unfreeze_after_match", false)
        val targetPkg = p.getString("pkg", ApexProfiles.DEFAULT_PKG) ?: ApexProfiles.DEFAULT_PKG

        val detected = ApexUsage.foregroundPackage(this)
        if (detected != null) lastForeground = detected
        val fg = detected ?: lastForeground

        if (fg != lastSeenForeground) {
            lastSeenForeground = fg
            if (autoProfiles && !fg.isNullOrBlank() && fg != packageName) {
                val saved = ApexPerGame.load(this, fg)
                if (saved != null) {
                    try {
                        ApexPerGame.applyForPackage(this, fg)
                    } catch (_: Throwable) {
                    }
                }
            }
        }

        val inTarget = fg != null && fg == targetPkg
        if (autoDnd) {
            if (inTarget && !dndByUs) {
                if (ApexDnd.setDnd(this, true)) dndByUs = true
            } else if (!inTarget && dndByUs && fg != null) {
                ApexDnd.setDnd(this, false)
                dndByUs = false
            }
        } else if (dndByUs) {
            ApexDnd.setDnd(this, false)
            dndByUs = false
        }

        if (autoUnfreeze && wasInTarget && !inTarget && fg != null && fg != packageName) {
            try {
                if (ApexFreeze.list(this).isNotEmpty()) ApexFreeze.unfreezeAll(this)
            } catch (_: Throwable) {
            }
        }
        wasInTarget = inTarget

        if (shizukuGuard) {
            val running = ShellExecutor.isShizukuRunning()
            if (!running) {
                if (!shizukuWasDead) {
                    ApexHealthNotifier.notifyShizukuDead(this)
                    shizukuWasDead = true
                }
            } else {
                if (shizukuWasDead) {
                    ApexHealthNotifier.dismiss(this)
                    if (p.getBoolean("shizuku_auto_reapply", false) && ShellExecutor.isShellReady()) {
                        try {
                            ApexProfiles.apply(this, ApexProfiles.saved(this))
                        } catch (_: Throwable) {
                        }
                    }
                }
                shizukuWasDead = false
            }
        } else if (shizukuWasDead) {
            ApexHealthNotifier.dismiss(this)
            shizukuWasDead = false
        }
    }

    override fun onDestroy() {
        if (dndByUs) {
            try {
                ApexDnd.setDnd(this, false)
            } catch (_: Throwable) {
            }
            dndByUs = false
        }
        loopJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "apex_guard_service"
        const val NOTIF_ID = 9103
        const val ACTION_STOP = "com.lightapex.omni.ACTION_STOP_GUARD"

        fun sync(ctx: Context) {
            val appCtx = ctx.applicationContext
            val p = appCtx.getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)
            val needed = p.getBoolean("auto_dnd", false) ||
                p.getBoolean("auto_profiles", false) ||
                p.getBoolean("shizuku_guard", false) ||
                p.getBoolean("auto_unfreeze_after_match", false)
            if (!needed) {
                try {
                    appCtx.stopService(Intent(appCtx, ApexGuardService::class.java))
                } catch (_: Throwable) {
                }
                ApexHealthNotifier.dismiss(appCtx)
                return
            }
            try {
                val intent = Intent(appCtx, ApexGuardService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ContextCompat.startForegroundService(appCtx, intent)
                } else {
                    appCtx.startService(intent)
                }
            } catch (_: Throwable) {
            }
        }
    }
}
