package com.lightapex.omni

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast

/**
 * Handles the RESTORE ALL notification action and boot-time recovery of an active snapshot.
 */
class ApexRestoreReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appCtx = context.applicationContext
        when (action) {
            RestoreNotifier.ACTION_RESTORE_ALL -> handleRestore(appCtx)
            Intent.ACTION_BOOT_COMPLETED -> handleBoot(appCtx)
        }
    }

    private fun handleRestore(ctx: Context) {
        val pending = goAsync()
        Thread {
            val result = try {
                ApexTx.restoreAll(ctx, null)
            } catch (e: Throwable) {
                "ERR: ${e.message ?: "Restore failed"}"
            }
            val firstLine = result.lineSequence().firstOrNull()?.trim().orEmpty()
            Handler(Looper.getMainLooper()).post {
                try {
                    Toast.makeText(ctx, firstLine, Toast.LENGTH_LONG).show()
                } catch (_: Throwable) {
                }
                pending.finish()
            }
        }.start()
    }

    private fun handleBoot(ctx: Context) {
        val pending = goAsync()
        Thread {
            try {
                val prefs = ctx.getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)
                if (prefs.getBoolean("auto_compile", false)) {
                    ApexCompileJobService.schedule(ctx)
                }
                if (ApexTx.hasSnapshot(ctx)) {
                    if (ShellExecutor.isShellReady()) {
                        val result = ApexTx.restoreAll(ctx, null)
                        RestoreNotifier.update(ctx)
                        val firstLine = result.lineSequence().firstOrNull()?.trim().orEmpty()
                        val msg = if (result.trim().startsWith("OK")) {
                            localized(
                                ctx,
                                "Previous boost snapshot restored to stock after reboot. $firstLine",
                                "Snapshot boost sebelumnya dikembalikan ke stok setelah reboot. $firstLine"
                            )
                        } else {
                            localized(
                                ctx,
                                "Previous snapshot still pending — open LIGHT APEX or tap RESTORE ALL.",
                                "Snapshot sebelumnya masih tertunda — buka LIGHT APEX atau tap RESTORE ALL."
                            )
                        }
                        UpdateNotifier.notifyMessage(ctx, "LIGHT APEX", msg)
                    } else {
                        // Shizuku is not up yet after boot: keep the snapshot and show the
                        // ongoing RESTORE ALL notification so the user can roll back later.
                        RestoreNotifier.update(ctx)
                    }
                }
            } catch (_: Throwable) {
            } finally {
                pending.finish()
            }
        }.start()
    }

    private fun localized(ctx: Context, en: String, id: String): String {
        val lang = ctx.getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)
            .getString("lang", "en")
        return if (lang == "id") id else en
    }
}
