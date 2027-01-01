package com.lightapex.omni

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlin.math.cos
import kotlin.math.sin

data class CrosshairConfig(
    val shape: String,
    val color: String,
    val gap: Int,
    val size: Int,
    val opacity: Int,
    val targetOnly: Boolean,
    val targetPkg: String
)

object ApexCrosshair {
    const val PREFS = ApexProfiles.PREFS_NAME
    const val KEY_ENABLED = "crosshair_enabled"
    const val ACTION_REFRESH = "com.lightapex.omni.ACTION_REFRESH_CROSSHAIR"
    const val ACTION_STOP = "com.lightapex.omni.ACTION_STOP_CROSSHAIR"
    const val CHANNEL_ID = "apex_crosshair"
    const val NOTIF_ID = 9102

    fun canDraw(ctx: Context): Boolean = Settings.canDrawOverlays(ctx)

    fun readConfig(ctx: Context): CrosshairConfig {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return CrosshairConfig(
            shape = p.getString("crosshair_shape", "cross") ?: "cross",
            color = p.getString("crosshair_color", "#00D2FF") ?: "#00D2FF",
            gap = p.getInt("crosshair_gap", 6).coerceIn(0, 40),
            size = p.getInt("crosshair_size", 18).coerceIn(4, 64),
            opacity = p.getInt("crosshair_opacity", 85).coerceIn(10, 100),
            targetOnly = p.getBoolean("crosshair_target_only", true),
            targetPkg = p.getString("pkg", ApexProfiles.DEFAULT_PKG) ?: ApexProfiles.DEFAULT_PKG
        )
    }

    fun start(ctx: Context): Boolean {
        if (!canDraw(ctx)) return false
        val appCtx = ctx.applicationContext
        val p = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        p.edit().putBoolean(KEY_ENABLED, true).apply()
        try {
            ContextCompat.startForegroundService(
                appCtx,
                Intent(appCtx, ApexCrosshairService::class.java)
            )
            return true
        } catch (_: Throwable) {
            return false
        }
    }

    fun stop(ctx: Context) {
        val appCtx = ctx.applicationContext
        appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENABLED, false).apply()
        try {
            appCtx.stopService(Intent(appCtx, ApexCrosshairService::class.java))
        } catch (_: Throwable) {
        }
    }

    fun refresh(ctx: Context) {
        val appCtx = ctx.applicationContext
        try {
            appCtx.sendBroadcast(
                Intent(ACTION_REFRESH).setPackage(appCtx.packageName)
            )
        } catch (_: Throwable) {
        }
    }
}

class ApexCrosshairService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: CrosshairView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private val handler = Handler(Looper.getMainLooper())
    private var lastForeground: String? = null
    private var running = false

    private val configReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ApexCrosshair.ACTION_REFRESH) {
                applyConfig()
            }
        }
    }

    private val foregroundRunnable = object : Runnable {
        override fun run() {
            if (!running) return
            updateVisibility()
            handler.postDelayed(this, 700L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createChannel()
        try {
            ContextCompat.registerReceiver(
                this,
                configReceiver,
                IntentFilter(ApexCrosshair.ACTION_REFRESH),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } catch (_: Throwable) {
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ApexCrosshair.ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                ApexCrosshair.NOTIF_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(ApexCrosshair.NOTIF_ID, notification)
        }
        addOrUpdateOverlay()
        running = true
        handler.removeCallbacks(foregroundRunnable)
        handler.post(foregroundRunnable)
        return START_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(ApexCrosshair.CHANNEL_ID) != null) return
            val ch = NotificationChannel(
                ApexCrosshair.CHANNEL_ID,
                "APEX Crosshair Overlay",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Ongoing crosshair overlay service"
                setShowBadge(false)
            }
            nm.createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): android.app.Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            9102,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = Intent(this, ApexCrosshairService::class.java).setAction(ApexCrosshair.ACTION_STOP)
        val stopPi = PendingIntent.getService(
            this,
            9103,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, ApexCrosshair.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_apex)
            .setContentTitle("LIGHT APEX • Crosshair")
            .setContentText("Aim overlay active • tap to configure")
            .setColor(ContextCompat.getColor(this, R.color.apex_cyan))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openPi)
            .addAction(NotificationCompat.Action(R.drawable.ic_tile_apex, "STOP", stopPi))
            .build()
    }

    private fun addOrUpdateOverlay() {
        val cfg = ApexCrosshair.readConfig(this)
        try {
            if (overlayView == null) {
                val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    @Suppress("DEPRECATION")
                    WindowManager.LayoutParams.TYPE_PHONE
                }
                val lp = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    type,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.CENTER
                }
                val view = CrosshairView(this)
                windowManager.addView(view, lp)
                overlayView = view
                layoutParams = lp
            }
            overlayView?.config = cfg
            overlayView?.invalidate()
            updateVisibility()
        } catch (_: Throwable) {
        }
    }

    private fun applyConfig() {
        addOrUpdateOverlay()
    }

    private fun updateVisibility() {
        val view = overlayView ?: return
        val cfg = ApexCrosshair.readConfig(this)
        if (!cfg.targetOnly) {
            view.visibility = View.VISIBLE
            return
        }
        val fg = ApexUsage.foregroundPackage(this) ?: lastForeground
        if (fg != null) lastForeground = fg
        val visible = fg == null || fg == cfg.targetPkg || fg == packageName || fg == "com.android.systemui"
        // If usage access is not granted, foregroundPackage returns null; keep the overlay
        // visible so the user can still see/configure it and the app shows a permission hint.
        view.visibility = if (visible) View.VISIBLE else View.GONE
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(foregroundRunnable)
        try {
            unregisterReceiver(configReceiver)
        } catch (_: Throwable) {
        }
        try {
            overlayView?.let { windowManager.removeView(it) }
        } catch (_: Throwable) {
        }
        overlayView = null
        super.onDestroy()
    }
}

class CrosshairView(context: Context) : View(context) {
    var config: CrosshairConfig = CrosshairConfig("cross", "#00D2FF", 6, 18, 85, false, "")

    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val sizeDp = config.size + config.gap + 12
        val px = (sizeDp * density).toInt().coerceAtLeast(32)
        setMeasuredDimension(px, px)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val color = try {
            Color.parseColor(config.color)
        } catch (_: Throwable) {
            Color.parseColor("#00D2FF")
        }
        val alpha = (config.opacity / 100f * 255f).toInt().coerceIn(0, 255)
        paint.color = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
        val cx = width / 2f
        val cy = height / 2f
        val gap = config.gap * density
        val len = config.size * density
        val stroke = (2.2f * density).coerceAtLeast(2f)
        paint.strokeWidth = stroke

        when (config.shape) {
            "dot" -> {
                paint.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, (config.size * density / 6f).coerceAtLeast(2f), paint)
            }
            "circle" -> {
                paint.style = Paint.Style.STROKE
                val r = len
                canvas.drawCircle(cx, cy, r, paint)
                paint.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, (2.2f * density).coerceAtLeast(1.5f), paint)
            }
            "x" -> {
                val d = gap * 0.7071f
                val l = len * 0.7071f
                canvas.drawLine(cx - d - l, cy - d - l, cx - d, cy - d, paint)
                canvas.drawLine(cx + d, cy + d, cx + d + l, cy + d + l, paint)
                canvas.drawLine(cx + d, cy - d, cx + d + l, cy - d - l, paint)
                canvas.drawLine(cx - d, cy + d, cx - d - l, cy + d + l, paint)
            }
            else -> {
                // Cross with center gap
                canvas.drawLine(cx - gap - len, cy, cx - gap, cy, paint)
                canvas.drawLine(cx + gap, cy, cx + gap + len, cy, paint)
                canvas.drawLine(cx, cy - gap - len, cx, cy - gap, paint)
                canvas.drawLine(cx, cy + gap, cx, cy + gap + len, paint)
                if (gap >= 2f * density) {
                    paint.style = Paint.Style.FILL
                    canvas.drawCircle(cx, cy, (1.4f * density).coerceAtLeast(1f), paint)
                }
            }
        }
    }
}
