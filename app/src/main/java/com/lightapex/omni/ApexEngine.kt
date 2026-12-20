package com.lightapex.omni

object ApexEngine {

    private const val DRIVER_CLEAR =
        "settings delete global updatable_driver_production_opt_in_apps; " +
            "settings delete global updatable_driver_prerelease_opt_in_apps; " +
            "settings delete global updatable_driver_production_opt_out_apps"

    private fun execAndReport(command: String, okMessage: String): String {
        val out = ShellExecutor.exec(command).trim()
        return when {
            out.startsWith("ERR") -> out
            out.isEmpty() || out.startsWith("OK: Executed successfully.") -> okMessage
            else -> "$okMessage\n$out"
        }
    }

    fun applyWarNetBoost(enable: Boolean): String {
        return if (enable) {
            execAndReport(
                "settings put global wifi_power_save 0; " +
                    "settings put global mobile_data_always_on 1; " +
                    "settings put global private_dns_mode hostname; " +
                    "settings put global private_dns_specifier one.one.one.one; " +
                    "cmd netpolicy set restrict-background true; " +
                    "ndc resolver flushdefaultif",
                "OK [WAR NET BOOST]: Wi-Fi Sleep OFF • DNS 1.1.1.1 • Background Locked!"
            )
        } else {
            execAndReport(
                "settings put global wifi_power_save 1; " +
                    "settings put global private_dns_mode opportunistic; " +
                    "settings delete global private_dns_specifier; " +
                    "cmd netpolicy set restrict-background false",
                "OK [WAR NET RESTORED]: Network settings returned to stock."
            )
        }
    }

    fun applyHzLock(fps: Int, targetPkg: String): String {
        val hzVal = fps.toFloat()
        val cmds = StringBuilder()
        cmds.append("settings put system peak_refresh_rate $hzVal; ")
        cmds.append("settings put system min_refresh_rate $hzVal; ")
        cmds.append("settings put system user_refresh_rate $hzVal; ")
        if (targetPkg.isNotBlank() && targetPkg != "all") {
            cmds.append("cmd game mode performance $targetPkg; ")
            cmds.append("cmd game set --mode 2 --fps $fps $targetPkg; ")
        }
        return execAndReport(cmds.toString(), "OK [HZ LOCK]: Locked ${fps}Hz & FPS cap for $targetPkg")
    }

    fun applyAntiAliasing(mode: String): String {
        val cmd = when (mode) {
            "fxaa" -> "setprop debug.hwui.renderer skiavk; settings put global force_msaa 0"
            "msaa4x" -> "setprop debug.hwui.renderer skiagl; settings put global force_msaa 1"
            else -> "setprop debug.hwui.renderer skiagl; settings put global force_msaa 0"
        }
        return execAndReport(cmd, "OK [GPU PIPELINE]: Anti-Aliasing set to ${mode.uppercase()}")
    }

    fun applySensiPro(
        ptr: Int,
        tapMs: Int,
        multiMs: Int,
        longMs: Int,
        slopPx: Int,
        aimHold: Boolean
    ): String {
        val safePtr = ptr.coerceIn(-7, 7)
        val safeTap = tapMs.coerceIn(10, 5000)
        val safeMulti = multiMs.coerceIn(10, 5000)
        val safeLong = longMs.coerceIn(50, 5000)
        val safeSlop = if (aimHold) slopPx.coerceIn(1, 50) else 8
        val cmds = StringBuilder()
        cmds.append("settings put system pointer_speed $safePtr; ")
        cmds.append("settings put secure tap_duration_threshold $safeTap; ")
        cmds.append("settings put secure multi_press_timeout $safeMulti; ")
        cmds.append("settings put secure long_press_timeout $safeLong; ")
        cmds.append("settings put system touch_slop $safeSlop; ")
        cmds.append("settings put secure accessibility_interactive_ui_timeout_ms 0; ")
        return execAndReport(
            cmds.toString(),
            "OK [ALL SENSI]: PTR=$safePtr | Tap=${safeTap}ms | Multi=${safeMulti}ms | Long=${safeLong}ms | Slop=${safeSlop}px"
        )
    }

    fun resetSensiDefault(): String {
        val cmds = "settings put system pointer_speed 0; " +
            "settings delete secure tap_duration_threshold; " +
            "settings delete secure multi_press_timeout; " +
            "settings delete secure long_press_timeout; " +
            "settings delete system touch_slop; " +
            "settings delete secure accessibility_interactive_ui_timeout_ms; " +
            "settings put system show_touches 0"
        return execAndReport(cmds, "OK [SENSI RESTORED]: All touch & pointer settings returned to stock!")
    }

    fun trimCacheSize(mb: Int): String {
        val sizeArg = if (mb <= 0) "999999M" else "${mb}M"
        return execAndReport(
            "pm trim-caches $sizeArg; sm fstrim",
            "OK [SMART TRIM]: Flushed $sizeArg system cache + FSTRIM complete!"
        )
    }

    fun runModuleScript(script: String): String {
        if (script.isBlank()) return "ERR: Script is empty."
        val clean = script.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .joinToString("; ")
        if (clean.isBlank()) return "ERR: Script is empty."
        val out = ShellExecutor.exec(clean).trim()
        return if (out.isEmpty()) "OK [MODULE EXECUTED]: Commands applied successfully." else out
    }

    fun applyConfig(
        targetPkg: String,
        fps: Int,
        scale: String,
        animScale: String,
        disableBlur: Boolean,
        netLock: Boolean
    ): String {
        val cmds = StringBuilder()
        cmds.append("settings put system peak_refresh_rate ${fps.toFloat()}; ")
        cmds.append("settings put system min_refresh_rate ${fps.toFloat()}; ")
        cmds.append("settings put global window_animation_scale $animScale; ")
        cmds.append("settings put global transition_animation_scale $animScale; ")
        cmds.append("settings put global animator_duration_scale $animScale; ")
        cmds.append("settings put global disable_window_blurs ${if (disableBlur) 1 else 0}; ")
        cmds.append("cmd power set-fixed-performance-mode-enabled true; ")
        if (targetPkg.isNotBlank() && targetPkg != "all") {
            cmds.append("cmd game mode performance $targetPkg; ")
            cmds.append("cmd game set --mode 2 --fps $fps --downscale $scale $targetPkg; ")
            cmds.append("cmd device_config put game_overlay $targetPkg mode=2,downscaleFactor=$scale,fps=$fps; ")
        }
        if (netLock) {
            cmds.append("settings put global wifi_power_save 0; ")
        }
        return execAndReport(
            cmds.toString(),
            "OK [APEX ENGINE ACTIVE]: ${fps}Hz | Scale=${scale}x | Target=$targetPkg"
        )
    }

    fun restoreDefault(targetPkg: String): String {
        val cmds = StringBuilder()
        cmds.append("settings delete system peak_refresh_rate; ")
        cmds.append("settings delete system min_refresh_rate; ")
        cmds.append("settings put global window_animation_scale 1.0; ")
        cmds.append("settings put global transition_animation_scale 1.0; ")
        cmds.append("settings put global animator_duration_scale 1.0; ")
        cmds.append("settings put global disable_window_blurs 0; ")
        cmds.append("settings put global force_msaa 0; ")
        cmds.append("setprop debug.hwui.renderer skiagl; ")
        cmds.append("settings put system pointer_speed 0; ")
        cmds.append("settings put global wifi_power_save 1; ")
        cmds.append("cmd power set-fixed-performance-mode-enabled false; ")
        cmds.append("cmd thermalservice reset; ")
        if (targetPkg.isNotBlank() && targetPkg != "all") {
            cmds.append("cmd game mode standard $targetPkg; ")
            cmds.append("cmd game reset $targetPkg; ")
            cmds.append("cmd device_config delete game_overlay $targetPkg; ")
        }
        return execAndReport(cmds.toString(), "OK [RESTORED]: All system & game parameters returned to stock!")
    }

    fun setDisplayOverride(res: String, dpi: String): String {
        val cmds = StringBuilder()
        if (res.equals("reset", true)) cmds.append("wm size reset; ")
        else if (res.contains("x")) cmds.append("wm size $res; ")
        if (dpi.equals("reset", true)) cmds.append("wm density reset; ")
        else if (dpi.toIntOrNull() != null) cmds.append("wm density $dpi; ")
        val out = ShellExecutor.exec(cmds.toString()).trim()
        if (out.startsWith("ERR")) return out
        val size = ShellExecutor.exec("wm size").trim()
        if (size.startsWith("ERR")) return size
        val density = ShellExecutor.exec("wm density").trim()
        if (density.startsWith("ERR")) return density
        val detail = listOf(size, density).filter { it.isNotBlank() }.joinToString(" | ") { line ->
            line.lines().joinToString("; ") { it.trim() }
        }
        return "OK: Display -> $detail"
    }

    fun manageApp(action: String, pkg: String): String {
        if (pkg.isBlank() || pkg == "all") return "ERR: Select a valid package name first."
        val cmd = when (action) {
            "stop" -> "am force-stop $pkg"
            "clear_cache" -> "rm -rf /sdcard/Android/data/$pkg/cache/* /storage/emulated/0/Android/data/$pkg/cache/* 2>/dev/null; pm trim-caches 512M"
            "compile_speed" -> return runModuleScript(
                "(pm compile -m speed -f --check-prof false $pkg && echo 'OK: Speed Compile Success ($pkg)') || " +
                    "(cmd package compile -m speed --check-prof false $pkg && echo 'OK: Speed Compile Success ($pkg)') || " +
                    "(cmd package bg-dexopt-job $pkg && echo 'OK: Speed-Dexopt Success ($pkg)')"
            )
            "launch" -> "monkey -p $pkg -c android.intent.category.LAUNCHER 1"
            else -> "dumpsys package $pkg | head -n 12"
        }
        val out = ShellExecutor.exec(cmd).trim()
        return if (out.isEmpty()) "OK: [$action] executed on $pkg" else out
    }

    fun setGameDriver(mode: String, pkg: String): String {
        val cmd = when (mode) {
            "game" -> "settings put global updatable_driver_all_apps 0; settings put global updatable_driver_production_opt_in_apps $pkg"
            "prerelease" -> "settings put global updatable_driver_prerelease_opt_in_apps $pkg"
            "system" -> "settings put global updatable_driver_production_opt_out_apps $pkg"
            else -> DRIVER_CLEAR
        }
        return ShellExecutor.exec(cmd)
    }

    fun setThermalMode(mode: String): String {
        val fixed = if (mode == "perf" || mode == "extreme") "true" else "false"
        val cmd = StringBuilder("cmd power set-fixed-performance-mode-enabled $fixed")
        when (mode) {
            "cool" -> cmd.append("; cmd power set-adaptive-power-saver-enabled true")
            "extreme" -> cmd.append("; cmd thermalservice override-status 0")
            else -> cmd.append("; cmd thermalservice reset")
        }
        return ShellExecutor.exec(cmd.toString())
    }

    fun setAnimScale(scale: String): String {
        return ShellExecutor.exec(
            "settings put global window_animation_scale $scale; " +
                "settings put global transition_animation_scale $scale; " +
                "settings put global animator_duration_scale $scale"
        )
    }

    fun setBlurDisabled(disabled: Boolean): String {
        return ShellExecutor.exec("settings put global disable_window_blurs ${if (disabled) 1 else 0}")
    }

    fun setShowTouches(enabled: Boolean): String {
        return ShellExecutor.exec("settings put system show_touches ${if (enabled) 1 else 0}")
    }
}
