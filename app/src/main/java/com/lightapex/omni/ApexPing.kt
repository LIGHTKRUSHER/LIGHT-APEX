package com.lightapex.omni

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.abs
import kotlin.math.roundToInt

data class PingResult(
    val host: String,
    val port: Int,
    val sent: Int,
    val received: Int,
    val minMs: Int,
    val avgMs: Int,
    val maxMs: Int,
    val jitterMs: Int,
    val lossPct: Int
) {
    val verdict: String
        get() = when {
            received == 0 -> "UNREACHABLE"
            lossPct >= 20 || avgMs >= 200 || jitterMs >= 80 -> "POOR"
            avgMs >= 100 || jitterMs >= 40 || lossPct > 0 -> "FAIR"
            avgMs >= 60 || jitterMs >= 20 -> "GOOD"
            else -> "EXCELLENT"
        }
}

object ApexPing {

    const val DEFAULT_HOST = "1.1.1.1"
    const val DEFAULT_PORT = 443
    const val PROBES = 16
    const val INTERVAL_MS = 120L
    const val TIMEOUT_MS = 2000

    data class Preset(val key: String, val host: String, val port: Int)

    val presets = listOf(
        Preset("cloudflare", "1.1.1.1", 443),
        Preset("google", "8.8.8.8", 443),
        Preset("quad9", "9.9.9.9", 443)
    )

    fun findPreset(key: String): Preset? = presets.firstOrNull { it.key == key }

    fun presetFor(host: String, port: Int): Preset? =
        presets.firstOrNull { it.host == host.trim() && it.port == port }

    private fun probeOnce(address: InetAddress, port: Int, timeoutMs: Int): Int? {
        val socket = Socket()
        return try {
            val start = System.nanoTime()
            socket.connect(InetSocketAddress(address, port), timeoutMs)
            val elapsedMs = (System.nanoTime() - start) / 1_000_000.0
            elapsedMs.roundToInt().coerceAtLeast(0)
        } catch (_: Throwable) {
            null
        } finally {
            try {
                socket.close()
            } catch (_: Throwable) {
            }
        }
    }

    /**
     * Runs [probes] TCP connect attempts against [host]:[port].
     * Executes on the caller's coroutine context (call from Main) and only dispatches the
     * blocking DNS lookup and socket connects to IO, so [onProgress] can update UI state safely.
     */
    suspend fun run(
        host: String,
        port: Int,
        probes: Int = PROBES,
        intervalMs: Long = INTERVAL_MS,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): PingResult {
        val cleanHost = host.trim()
        val address = withContext(Dispatchers.IO) { InetAddress.getByName(cleanHost) }
        val samples = ArrayList<Int>(probes)
        onProgress(0, probes)
        for (i in 0 until probes) {
            val rtt = withContext(Dispatchers.IO) { probeOnce(address, port, TIMEOUT_MS) }
            if (rtt != null) samples.add(rtt)
            onProgress(i + 1, probes)
            if (i < probes - 1) delay(intervalMs)
        }
        val received = samples.size
        val sent = probes
        val lossPct = ((sent - received) * 100) / sent
        if (received == 0) {
            return PingResult(
                host = cleanHost,
                port = port,
                sent = sent,
                received = 0,
                minMs = 0,
                avgMs = 0,
                maxMs = 0,
                jitterMs = 0,
                lossPct = 100
            )
        }
        var sum = 0
        var min = Int.MAX_VALUE
        var max = 0
        for (s in samples) {
            sum += s
            if (s < min) min = s
            if (s > max) max = s
        }
        var jitterSum = 0
        for (i in 1 until samples.size) {
            jitterSum += abs(samples[i] - samples[i - 1])
        }
        val jitter = if (samples.size >= 2) (jitterSum.toDouble() / (samples.size - 1)).roundToInt() else 0
        return PingResult(
            host = cleanHost,
            port = port,
            sent = sent,
            received = received,
            minMs = min,
            avgMs = (sum.toDouble() / received).roundToInt(),
            maxMs = max,
            jitterMs = jitter,
            lossPct = lossPct
        )
    }
}
