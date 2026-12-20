package com.lightapex.omni

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.lightapex.omni.ui.ApexRoot
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private val vm: ApexViewModel by viewModels()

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

        setContent {
            ApexRoot(vm)
        }

        try {
            if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(1001)
            }
        } catch (_: Throwable) {
        }
    }

    override fun onResume() {
        super.onResume()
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
