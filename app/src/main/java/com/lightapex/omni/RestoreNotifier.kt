package com.lightapex.omni

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Persistent "Restore Guard" notification shown while a stock snapshot exists.
 * Its RESTORE ALL action rolls every snapshotted setting back to the original value.
 */
object RestoreNotifier {

    const val CHANNEL_ID = "apex_restore_guard"
    const val ACTION_RESTORE_ALL = "com.lightapex.omni.ACTION_RESTORE_ALL"
    private const val NOTIFICATION_ID = 9003
    private const val CHANNEL_NAME = "APEX Restore Guard"

    private fun isIndonesian(ctx: Context): Boolean =
        ctx.applicationContext
            .getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)
            .getString("lang", "en") == "id"

    private fun text(ctx: Context, en: String, id: String): String =
        if (isIndonesian(ctx)) id else en

    private fun canNotify(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                ctx,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    private fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = ctx.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows original settings snapshot with one-tap RESTORE ALL"
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun dismiss(ctx: Context) {
        try {
            NotificationManagerCompat.from(ctx.applicationContext).cancel(NOTIFICATION_ID)
        } catch (_: Throwable) {
        }
    }

    /** Shows/updates the ongoing restore notification, or dismisses it when no snapshot exists. */
    fun update(ctx: Context) {
        val appCtx = ctx.applicationContext
        val count = ApexTx.count(appCtx)
        if (count <= 0) {
            dismiss(appCtx)
            return
        }
        if (!canNotify(appCtx)) return
        ensureChannel(appCtx)

        val openIntent = Intent(appCtx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPi = PendingIntent.getActivity(
            appCtx,
            NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val restoreIntent = Intent(appCtx, ApexRestoreReceiver::class.java).apply {
            action = ACTION_RESTORE_ALL
        }
        val restorePi = PendingIntent.getBroadcast(
            appCtx,
            NOTIFICATION_ID + 1,
            restoreIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "LIGHT APEX • RESTORE GUARD"
        val body = text(
            appCtx,
            "$count original settings saved. Tap RESTORE ALL to roll back to stock.",
            "$count setelan asli tersimpan. Tap RESTORE ALL untuk kembali ke stok."
        )
        val actionLabel = text(appCtx, "RESTORE ALL", "PULIHKAN SEMUA")

        val notification = NotificationCompat.Builder(appCtx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_apex)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setColor(ContextCompat.getColor(appCtx, R.color.apex_cyan))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentPi)
            .addAction(
                NotificationCompat.Action(
                    R.drawable.ic_tile_apex,
                    actionLabel,
                    restorePi
                )
            )
            .build()

        try {
            NotificationManagerCompat.from(appCtx).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }
}
