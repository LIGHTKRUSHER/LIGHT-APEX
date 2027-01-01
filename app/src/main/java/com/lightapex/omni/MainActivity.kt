package com.lightapex.omni

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.lightapex.omni.ui.ApexRoot
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private val vm: ApexViewModel by viewModels()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val binderListener = Shizuku.OnBinderReceivedListener {
        runOnUiThread {
            try {
                if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                    Shizuku.requestPermission(1001)
                }
            } catch (_: Throwable) {
            }
            vm.onBinderReceived()
        }
    }

    private val permListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        val granted = grantResult == PackageManager.PERMISSION_GRANTED
        runOnUiThread {
            vm.onShizukuResult(granted)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        Shizuku.addBinderReceivedListenerSticky(binderListener)
        Shizuku.addRequestPermissionResultListener(permListener)

        ApexShortcuts.registerDynamic(this)
        handleNotificationIntent(intent)
        handleShortcutIntent(intent)
        ApexPush.init(this)

        setContent {
            ApexRoot(vm)
        }

        try {
            if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(1001)
            }
        } catch (_: Throwable) {
        }

        window.decorView.postDelayed({ requestNotificationPermissionIfNeeded() }, 1500)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent == null) return
        val version = intent.getStringExtra(UpdateNotifier.EXTRA_VERSION)
            ?: intent.getStringExtra("version")
            ?: intent.getStringExtra("tag")
            ?: return
        val url = intent.getStringExtra(UpdateNotifier.EXTRA_URL)
            ?: intent.getStringExtra("url")
            ?: intent.getStringExtra("download_url")
            ?: ""
        val changelog = intent.getStringExtra(UpdateNotifier.EXTRA_CHANGELOG)
            ?: intent.getStringExtra("changelog")
            ?: intent.getStringExtra("release_notes")
            ?: ""
        intent.removeExtra(UpdateNotifier.EXTRA_VERSION)
        intent.removeExtra(UpdateNotifier.EXTRA_URL)
        intent.removeExtra(UpdateNotifier.EXTRA_CHANGELOG)
        vm.onUpdateNotificationOpened(version, url, changelog)
    }

    private fun handleShortcutIntent(intent: Intent?) {
        if (intent == null || intent.action != ApexProfiles.ACTION_APPLY_PROFILE) return
        val profile = intent.getStringExtra(ApexProfiles.EXTRA_PROFILE) ?: return
        intent.removeExtra(ApexProfiles.EXTRA_PROFILE)
        vm.applyPresetProfile(profile)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
        handleShortcutIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        vm.syncProfilePrefs()
        vm.syncSnapshotState()
        vm.onAppResumed()
        vm.setForeground(true)
        vm.refreshTelemetry()
    }

    override fun onPause() {
        vm.setForeground(false)
        super.onPause()
    }

    override fun onDestroy() {
        Shizuku.removeBinderReceivedListener(binderListener)
        Shizuku.removeRequestPermissionResultListener(permListener)
        super.onDestroy()
    }
}
