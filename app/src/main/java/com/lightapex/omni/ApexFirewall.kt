package com.lightapex.omni

import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import kotlin.concurrent.thread

/**
 * Match Firewall: a local VPN that black-holes traffic from every app except the selected
 * target game and LIGHT APEX itself while the match is running. Uses standard VpnService,
 * so it works without root and only needs the user's one-time VPN consent.
 */
class ApexFirewallService : VpnService() {

    private var tun: ParcelFileDescriptor? = null
    private var worker: Thread? = null

    private fun prefs() =
        applicationContext.getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        val pkg = intent?.getStringExtra(EXTRA_PKG)
            ?: prefs().getString("pkg", ApexProfiles.DEFAULT_PKG)
            ?: ApexProfiles.DEFAULT_PKG
        val established = establishFirewall(pkg)
        if (established == null) {
            setActive(false)
            stopSelf()
            return START_NOT_STICKY
        }
        setActive(true)
        return START_STICKY
    }

    private fun establishFirewall(pkg: String): ParcelFileDescriptor? {
        return try {
            val builder = Builder()
                .setSession("LIGHT APEX Match Firewall")
                .addAddress("10.111.222.1", 30)
                .addRoute("0.0.0.0", 0)
                .setBlocking(true)
            try {
                builder.addAddress("fd00:1:fd00:1:fd00:1:fd00:1", 128)
                builder.addRoute("::", 0)
            } catch (_: Throwable) {
            }
            try {
                if (pkg.isNotBlank()) builder.addDisallowedApplication(pkg)
            } catch (_: Throwable) {
            }
            try {
                builder.addDisallowedApplication(packageName)
            } catch (_: Throwable) {
            }

            closeTun()
            val pfd = builder.establish() ?: return null
            tun = pfd
            worker = thread(start = true, isDaemon = true, name = "apex-firewall") {
                try {
                    val input = ParcelFileDescriptor.AutoCloseInputStream(pfd)
                    val buffer = ByteArray(32767)
                    while (!Thread.currentThread().isInterrupted) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        // Drop every packet: disallowed apps (target game + APEX) bypass the VPN.
                    }
                } catch (_: Throwable) {
                }
            }
            pfd
        } catch (_: Throwable) {
            null
        }
    }

    private fun closeTun() {
        try {
            worker?.interrupt()
        } catch (_: Throwable) {
        }
        worker = null
        try {
            tun?.close()
        } catch (_: Throwable) {
        }
        tun = null
    }

    private fun setActive(active: Boolean) {
        this@ApexFirewallService.active = active
        prefs().edit().putBoolean("firewall_active", active).apply()
    }

    override fun onRevoke() {
        stopSelf()
    }

    override fun onDestroy() {
        closeTun()
        setActive(false)
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.lightapex.omni.ACTION_STOP_FIREWALL"
        const val EXTRA_PKG = "firewall_pkg"

        @Volatile
        var active: Boolean = false
            private set

        fun start(ctx: Context, pkg: String): Boolean {
            val appCtx = ctx.applicationContext
            return try {
                val intent = Intent(appCtx, ApexFirewallService::class.java)
                    .putExtra(EXTRA_PKG, pkg)
                appCtx.startService(intent)
                true
            } catch (_: Throwable) {
                false
            }
        }

        fun stop(ctx: Context) {
            val appCtx = ctx.applicationContext
            try {
                appCtx.stopService(Intent(appCtx, ApexFirewallService::class.java))
            } catch (_: Throwable) {
            }
            active = false
            appCtx.getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean("firewall_active", false).apply()
        }
    }
}
