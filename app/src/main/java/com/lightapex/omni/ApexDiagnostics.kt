package com.lightapex.omni

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.os.SystemClock
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.util.Collections
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class GyroResult(val samples: Int, val hz: Double, val jitterMs: Double)

object ApexInputLab {
    suspend fun measureGyro(ctx: Context, durationMs: Long = 3000L): GyroResult? {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return null
        val sensor = sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE) ?: return null
        val stamps = ArrayList<Long>(1024)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event != null) stamps.add(SystemClock.elapsedRealtimeNanos())
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            }
        }
        val ok = sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_FASTEST)
        if (!ok) return null
        try {
            delay(durationMs)
        } finally {
            try {
                sm.unregisterListener(listener)
            } catch (_: Throwable) {
            }
        }
        return withContext(Dispatchers.Default) {
            if (stamps.size < 3) return@withContext null
            val diffs = ArrayList<Double>(stamps.size - 1)
            for (i in 1 until stamps.size) {
                diffs.add((stamps[i] - stamps[i - 1]) / 1_000_000.0)
            }
            val mean = diffs.average()
            if (mean <= 0.0) return@withContext null
            var variance = 0.0
            for (d in diffs) variance += (d - mean) * (d - mean)
            variance /= diffs.size
            GyroResult(
                samples = stamps.size,
                hz = 1000.0 / mean,
                jitterMs = sqrt(variance)
            )
        }
    }
}

data class BufferbloatResult(
    val idleMs: Int,
    val downloadLatencyMs: Int,
    val uploadLatencyMs: Int,
    val downloadMbps: Double,
    val uploadMbps: Double,
    val addedMs: Int,
    val grade: String
)

object ApexBufferbloat {
    private const val PROBE_HOST = "1.1.1.1"
    private const val PROBE_PORT = 443
    private const val DOWNLOAD_BYTES = 8_000_000
    private const val UPLOAD_BYTES = 2_000_000

    private fun probeOnce(timeoutMs: Int = 1500): Int? {
        val socket = Socket()
        return try {
            val start = System.nanoTime()
            socket.connect(InetSocketAddress(PROBE_HOST, PROBE_PORT), timeoutMs)
            val ms = ((System.nanoTime() - start) / 1_000_000.0).roundToInt().coerceAtLeast(0)
            ms
        } catch (_: Throwable) {
            null
        } finally {
            try {
                socket.close()
            } catch (_: Throwable) {
            }
        }
    }

    private suspend fun probeSeries(count: Int, gapMs: Long = 120L): List<Int> {
        val samples = ArrayList<Int>(count)
        for (i in 0 until count) {
            val rtt = withContext(Dispatchers.IO) { probeOnce() }
            if (rtt != null) samples.add(rtt)
            if (i < count - 1) delay(gapMs)
        }
        return samples
    }

    private fun avg(list: List<Int>): Int =
        if (list.isEmpty()) 0 else (list.sum().toDouble() / list.size).roundToInt()

    private fun downloadTest(): Double {
        val conn = URL("https://speed.cloudflare.com/__down?bytes=$DOWNLOAD_BYTES")
            .openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 15000
            conn.readTimeout = 15000
            conn.setRequestProperty("Cache-Control", "no-cache")
            val start = System.nanoTime()
            val deadline = start + 6_000_000_000L
            var total = 0L
            conn.inputStream.use { input ->
                val buf = ByteArray(16384)
                while (System.nanoTime() < deadline) {
                    val read = input.read(buf)
                    if (read < 0) break
                    total += read
                }
            }
            val elapsed = (System.nanoTime() - start) / 1_000_000_000.0
            return if (elapsed > 0.1 && total > 0) total * 8.0 / elapsed / 1_000_000.0 else 0.0
        } finally {
            conn.disconnect()
        }
    }

    private fun uploadTest(): Double {
        val data = ByteArray(UPLOAD_BYTES)
        val conn = URL("https://speed.cloudflare.com/__up").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 15000
            conn.readTimeout = 15000
            conn.setRequestProperty("Content-Type", "application/octet-stream")
            conn.setFixedLengthStreamingMode(data.size)
            val start = System.nanoTime()
            conn.outputStream.use { out -> out.write(data) }
            try {
                conn.inputStream?.use { it.read() }
            } catch (_: Throwable) {
            }
            val elapsed = (System.nanoTime() - start) / 1_000_000_000.0
            return if (elapsed > 0.1) data.size * 8.0 / elapsed / 1_000_000.0 else 0.0
        } finally {
            conn.disconnect()
        }
    }

    private fun gradeFor(addedMs: Int): String = when {
        addedMs < 0 -> "F"
        addedMs <= 5 -> "A+"
        addedMs <= 30 -> "A"
        addedMs <= 60 -> "B"
        addedMs <= 100 -> "C"
        addedMs <= 200 -> "D"
        else -> "F"
    }

    suspend fun run(onProgress: (stage: String, percent: Int) -> Unit): BufferbloatResult {
        onProgress("IDLE LATENCY", 5)
        val idleSamples = probeSeries(8)
        val idleAvg = avg(idleSamples)

        val downloadSamples = Collections.synchronizedList(ArrayList<Int>())
        val loading = AtomicBoolean(true)
        val probeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val probeJob = probeScope.launch {
            while (loading.get()) {
                val rtt = probeOnce()
                if (rtt != null) downloadSamples.add(rtt)
                delay(120L)
            }
        }
        onProgress("DOWNLOAD LOAD", 20)
        val downMbps = try {
            withContext(Dispatchers.IO) { downloadTest() }
        } finally {
            loading.set(false)
            probeJob.cancel()
            probeScope.cancel()
        }
        val downloadAvg = avg(downloadSamples.toList())

        val uploadSamples = Collections.synchronizedList(ArrayList<Int>())
        val uploading = AtomicBoolean(true)
        val upScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val upJob = upScope.launch {
            while (uploading.get()) {
                val rtt = probeOnce()
                if (rtt != null) uploadSamples.add(rtt)
                delay(120L)
            }
        }
        onProgress("UPLOAD LOAD", 70)
        val upMbps = try {
            withContext(Dispatchers.IO) { uploadTest() }
        } finally {
            uploading.set(false)
            upJob.cancel()
            upScope.cancel()
        }
        val uploadAvg = avg(uploadSamples.toList())

        val base = if (idleAvg > 0) idleAvg else minOf(
            listOf(downloadAvg, uploadAvg).filter { it > 0 }.ifEmpty { listOf(0) }.min()
        )
        val added = max(0, max(downloadAvg, uploadAvg) - base)
        onProgress("DONE", 100)
        return BufferbloatResult(
            idleMs = idleAvg,
            downloadLatencyMs = downloadAvg,
            uploadLatencyMs = uploadAvg,
            downloadMbps = (downMbps * 10).roundToInt() / 10.0,
            uploadMbps = (upMbps * 10).roundToInt() / 10.0,
            addedMs = added,
            grade = gradeFor(added)
        )
    }
}

data class SignalSnapshot(
    val connection: String = "--",
    val carrier: String = "--",
    val networkType: String = "--",
    val signalDbm: String = "--",
    val signalLevel: String = "--",
    val wifiSsid: String = "--",
    val wifiRssi: String = "--",
    val wifiLink: String = "--",
    val wifiBand: String = "--",
    val note: String = ""
)

object ApexSignal {

    private fun freqToBand(mhz: Int): String = when {
        mhz <= 0 -> "--"
        mhz in 2400..2500 -> "2.4 GHz (${mhz} MHz)"
        mhz in 4900..5900 -> "5 GHz (${mhz} MHz)"
        mhz in 5925..7125 -> "6 GHz (${mhz} MHz)"
        else -> "${mhz} MHz"
    }

    private fun networkTypeName(type: Int): String = when (type) {
        TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
        TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
        TelephonyManager.NETWORK_TYPE_HSPAP, TelephonyManager.NETWORK_TYPE_HSPA,
        TelephonyManager.NETWORK_TYPE_HSDPA, TelephonyManager.NETWORK_TYPE_HSUPA -> "3G+"
        TelephonyManager.NETWORK_TYPE_UMTS, TelephonyManager.NETWORK_TYPE_EVDO_0,
        TelephonyManager.NETWORK_TYPE_EVDO_A, TelephonyManager.NETWORK_TYPE_EVDO_B -> "3G"
        TelephonyManager.NETWORK_TYPE_EDGE, TelephonyManager.NETWORK_TYPE_GPRS -> "2G"
        TelephonyManager.NETWORK_TYPE_IWLAN -> "Wi-Fi Calling"
        else -> "TYPE $type"
    }

    @Suppress("DEPRECATION")
    fun inspect(ctx: Context): SignalSnapshot {
        var connection = "NO NETWORK"
        try {
            val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val caps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
            connection = when {
                caps == null -> "NO NETWORK"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WI-FI"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "CELLULAR"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ETHERNET"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
                else -> "OTHER"
            }
        } catch (_: Throwable) {
        }

        var carrier = "--"
        var networkType = "--"
        var dbm = "--"
        var level = "--"
        var note = ""
        val hasPhonePerm = ContextCompat.checkSelfPermission(
            ctx, Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
        val hasLocationPerm = ContextCompat.checkSelfPermission(
            ctx, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                ctx, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        val tm = ctx.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        if (tm != null) {
            try {
                val op = tm.networkOperatorName
                if (!op.isNullOrBlank()) carrier = op
            } catch (_: Throwable) {
            }
            try {
                if (hasPhonePerm) networkType = networkTypeName(tm.dataNetworkType)
            } catch (_: Throwable) {
            }
            try {
                val ss = tm.signalStrength
                if (ss != null) {
                    val lvl = ss.level
                    if (lvl in 0..4) level = "$lvl/4"
                    var found: Int? = null
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        try {
                            for (cs in ss.cellSignalStrengths) {
                                val d = cs.dbm
                                if (d != Int.MAX_VALUE && d < 0) {
                                    found = d
                                    break
                                }
                            }
                        } catch (_: Throwable) {
                        }
                    }
                    if (found != null) dbm = "$found dBm"
                }
            } catch (_: Throwable) {
            }
        }

        var ssid = "--"
        var rssi = "--"
        var link = "--"
        var band = "--"
        try {
            val wm = ctx.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val info = wm?.connectionInfo
            if (info != null && info.networkId != -1) {
                val rawSsid = info.ssid?.trim('"') ?: ""
                ssid = if (rawSsid.isBlank() || rawSsid.contains("unknown", ignoreCase = true)) {
                    if (hasLocationPerm) "--" else "PERMISSION NEEDED"
                } else rawSsid
                if (info.rssi != -127) rssi = "${info.rssi} dBm"
                if (info.linkSpeed > 0) link = "${info.linkSpeed} Mbps"
                band = freqToBand(info.frequency)
            }
        } catch (_: Throwable) {
        }

        if (!hasLocationPerm || !hasPhonePerm) {
            note = "Grant Location + Phone permission for full cell (RSRP/SINR) and Wi-Fi metrics."
        }
        return SignalSnapshot(
            connection = connection,
            carrier = carrier,
            networkType = networkType,
            signalDbm = dbm,
            signalLevel = level,
            wifiSsid = ssid,
            wifiRssi = rssi,
            wifiLink = link,
            wifiBand = band,
            note = note
        )
    }
}
