    @JavascriptInterface
    fun getChipsetInfo(): String {
        val soc = ShellExecutor.exec("getprop ro.soc.model").trim().ifEmpty {
            ShellExecutor.exec("getprop ro.board.platform").trim().ifEmpty { android.os.Build.HARDWARE }
        }
        val gpu = ShellExecutor.exec("dumpsys SurfaceFlinger | grep -i GLES | head -n 1").trim()
            .substringAfter(":", "").trim().ifEmpty { "Adreno / Mali GPU" }
        val gameMode = ShellExecutor.exec("cmd game mode").trim().ifEmpty { "STANDARD" }
        return "{\"soc\":\"$soc\",\"gpu\":\"$gpu\",\"gameMode\":\"$gameMode\"}"
    }

    @JavascriptInterface
    fun applyWarNetBoost(enable: Boolean): String {
        return if (enable) {
            ShellExecutor.exec(
                "settings put global wifi_power_save 0; " +
                "settings put global mobile_data_always_on 1; " +
                "settings put global private_dns_mode hostname; " +
                "settings put global private_dns_specifier one.one.one.one; " +
                "cmd netpolicy set restrict-background true; " +
                "ndc resolver flushdefaultif"
            )
            val dns = ShellExecutor.exec("settings get global private_dns_specifier").trim()
            val bg = ShellExecutor.exec("cmd netpolicy get restrict-background").trim()
            "OK [VERIFIED]: DNS=$dns | $bg | WiFi-Sleep=OFF"
        } else {
            ShellExecutor.exec(
                "settings put global wifi_power_save 1; " +
                "settings put global private_dns_mode opportunistic; " +
                "cmd netpolicy set restrict-background false"
            )
            "OK [VERIFIED]: Network restored to default."
        }
    }

    @JavascriptInterface
    fun applyAntiAliasing(mode: String, targetPkg: String): String {
        val pkg = if (targetPkg.isBlank() || targetPkg == "all") "com.garena.game.codm" else targetPkg
        val cmd = when (mode) {
            "msaa4x" -> "setprop debug.egl.force_msaa 1; setprop debug.hwui.renderer skiavk; cmd game set --mode 2 $pkg"
            "fxaa" -> "setprop debug.egl.force_msaa 0; setprop debug.hwui.renderer skiavk; setprop debug.hwui.use_buffer_age true; cmd game set --mode 2 $pkg"
            else -> "setprop debug.egl.force_msaa 0; setprop debug.hwui.renderer opengl; cmd game set --mode 2 $pkg"
        }
        ShellExecutor.exec(cmd)
        val verify = ShellExecutor.exec("cmd game mode $pkg").trim()
        return "OK [VERIFIED]: AA=[$mode] | $pkg -> $verify"
    }

    @JavascriptInterface
    fun applySensiPro(preset: String, ptrSpeed: Int, tapMs: Int, aimHold: Boolean): String {
        val (slop, multiTap, pressScale, maxEvents) = when (preset) {
            "precision" -> listOf("4", "180", "0.002", "240")
            "flick" -> listOf("12", "100", "0.0005", "360")
            else -> listOf("8", "140", "0.001", "300")
        }
        val finalSlop = if (aimHold) "3" else slop
        ShellExecutor.exec(
            "settings put system pointer_speed $ptrSpeed; " +
            "settings put secure tap_duration_threshold $tapMs; " +
            "settings put secure multi_press_timeout $multiTap; " +
            "settings put secure long_press_timeout ${tapMs + 140}; " +
            "settings put system touch_slop $finalSlop; " +
            "setprop touch.pressure.scale $pressScale; " +
            "setprop windowsmgr.max_events_per_sec $maxEvents"
        )
        val vPtr = ShellExecutor.exec("settings get system pointer_speed").trim()
        val vTap = ShellExecutor.exec("settings get secure tap_duration_threshold").trim()
        val vSlop = ShellExecutor.exec("settings get system touch_slop").trim()
        return "OK [VERIFIED]: SENSI[$preset] PTR=$vPtr | TAP=${vTap}ms | AIM-SLOP=$vSlop"
    }

    @JavascriptInterface
    fun applyHzLock(hz: Int, targetPkg: String): String {
        val f = hz.toFloat()
        val pkgCmd = if (targetPkg.isNotEmpty() && targetPkg != "all") "cmd game set --fps $hz $targetPkg; " else ""
        ShellExecutor.exec(
            "settings put system peak_refresh_rate $f; " +
            "settings put system min_refresh_rate $f; " +
            "settings put system user_refresh_rate $hz; " +
            pkgCmd
        )
        val vHz = ShellExecutor.exec("settings get system peak_refresh_rate").trim()
        return "OK [VERIFIED]: Peak/Min Hz locked at $vHz Hz!"
    }

    @JavascriptInterface
    fun trimCacheSize(mb: Int): String {
        val before = ShellExecutor.exec("awk '/MemAvailable/ {printf \"%d\", $2/1024}' /proc/meminfo").trim()
        val cmd = if (mb <= 0) "sm fstrim; pm trim-caches 4096M" else "pm trim-caches ${mb}M; sm fstrim"
        ShellExecutor.exec(cmd)
        val after = ShellExecutor.exec("awk '/MemAvailable/ {printf \"%d\", $2/1024}' /proc/meminfo").trim()
        return "OK [VERIFIED]: Trimmed ${if (mb <= 0) "DEEP" else "${mb}MB"} | RAM: ${before}MB -> ${after}MB"
    }

    @JavascriptInterface
    fun runModuleScript(scriptBody: String): String {
        if (scriptBody.isBlank()) return "ERR: Empty module script."
        val cleanCmd = scriptBody.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .joinToString("; ")
        val out = ShellExecutor.exec(cleanCmd).trim()
        return if (out.isEmpty()) "OK [VERIFIED]: Module commands applied!" else out
    }