package com.lightapex.omni

import android.content.Context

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

    fun applyWarNetBoost(ctx: Context, enable: Boolean): String {
        val cmds = if (enable) {
            listOf(
                "settings put global wifi_power_save 0",
                "settings put global mobile_data_always_on 1",
                "settings put global private_dns_mode hostname",
                "settings put global private_dns_specifier one.one.one.one",
                "cmd netpolicy set restrict-background true",
                "ndc resolver flushdefaultif"
            )
        } else {
            listOf(
                "settings put global wifi_power_save 1",
                "settings put global private_dns_mode opportunistic",
                "settings delete global private_dns_specifier",
                "cmd netpolicy set restrict-background false"
            )
        }
        return ApexTx.apply(ctx, "WAR NET", cmds)
    }

    fun applyHzLock(ctx: Context, fps: Int, targetPkg: String): String {
        val hzVal = fps.toFloat()
        val cmds = mutableListOf(
            "settings put system peak_refresh_rate $hzVal",
            "settings put system min_refresh_rate $hzVal",
            "settings put system user_refresh_rate $hzVal"
        )
        if (targetPkg.isNotBlank() && targetPkg != "all") {
            cmds += "cmd game mode performance $targetPkg"
            cmds += "cmd game set --mode 2 --fps $fps $targetPkg"
        }
        return ApexTx.apply(ctx, "HZ LOCK", cmds, targetPkg)
    }

    fun applyAntiAliasing(ctx: Context, mode: String): String {
        val cmds = when (mode) {
            "fxaa" -> listOf(
                "setprop debug.hwui.renderer skiavk",
                "settings put global force_msaa 0"
            )
            "msaa4x" -> listOf(
                "setprop debug.hwui.renderer skiagl",
                "settings put global force_msaa 1"
            )
            else -> listOf(
                "setprop debug.hwui.renderer skiagl",
                "settings put global force_msaa 0"
            )
        }
        return ApexTx.apply(ctx, "AA ${mode.uppercase()}", cmds)
    }

    fun applySensiPro(
        ctx: Context,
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
        val cmds = listOf(
            "settings put system pointer_speed $safePtr",
            "settings put secure tap_duration_threshold $safeTap",
            "settings put secure multi_press_timeout $safeMulti",
            "settings put secure long_press_timeout $safeLong",
            "settings put system touch_slop $safeSlop",
            "settings put secure accessibility_interactive_ui_timeout_ms 0"
        )
        return ApexTx.apply(ctx, "ALL SENSI", cmds)
    }

    fun resetSensiDefault(ctx: Context): String {
        val cmds = listOf(
            "settings put system pointer_speed 0",
            "settings delete secure tap_duration_threshold",
            "settings delete secure multi_press_timeout",
            "settings delete secure long_press_timeout",
            "settings delete system touch_slop",
            "settings delete secure accessibility_interactive_ui_timeout_ms",
            "settings put system show_touches 0"
        )
        return ApexTx.apply(ctx, "SENSI RESET", cmds)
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
        ctx: Context,
        targetPkg: String,
        fps: Int,
        scale: String,
        animScale: String,
        disableBlur: Boolean,
        netLock: Boolean
    ): String {
        val cmds = mutableListOf(
            "settings put system peak_refresh_rate ${fps.toFloat()}",
            "settings put system min_refresh_rate ${fps.toFloat()}",
            "settings put global window_animation_scale $animScale",
            "settings put global transition_animation_scale $animScale",
            "settings put global animator_duration_scale $animScale",
            "settings put global disable_window_blurs ${if (disableBlur) 1 else 0}",
            "cmd power set-fixed-performance-mode-enabled true"
        )
        if (targetPkg.isNotBlank() && targetPkg != "all") {
            cmds += "cmd game mode performance $targetPkg"
            cmds += "cmd game set --mode 2 --fps $fps --downscale $scale $targetPkg"
            cmds += "cmd device_config put game_overlay $targetPkg mode=2,downscaleFactor=$scale,fps=$fps"
        }
        if (netLock) {
            cmds += "settings put global wifi_power_save 0"
        }
        return ApexTx.apply(ctx, "APEX ENGINE", cmds, targetPkg)
    }

    fun restoreDefault(ctx: Context, targetPkg: String): String {
        return ApexTx.restoreAll(ctx, targetPkg)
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

    fun setGameDriver(ctx: Context, mode: String, pkg: String): String {
        val cmds = when (mode) {
            "game" -> listOf(
                "settings put global updatable_driver_all_apps 0",
                "settings put global updatable_driver_production_opt_in_apps $pkg"
            )
            "prerelease" -> listOf(
                "settings put global updatable_driver_prerelease_opt_in_apps $pkg"
            )
            "system" -> listOf(
                "settings put global updatable_driver_production_opt_out_apps $pkg"
            )
            else -> DRIVER_CLEAR.split(";").map { it.trim() }.filter { it.isNotEmpty() }
        }
        return ApexTx.apply(ctx, "GAME DRIVER", cmds, pkg)
    }

    fun setThermalMode(ctx: Context, mode: String): String {
        val fixed = if (mode == "perf" || mode == "extreme") "true" else "false"
        val cmds = mutableListOf("cmd power set-fixed-performance-mode-enabled $fixed")
        when (mode) {
            "cool" -> cmds += "cmd power set-adaptive-power-saver-enabled true"
            "extreme" -> cmds += "cmd thermalservice override-status 0"
            else -> cmds += "cmd thermalservice reset"
        }
        return ApexTx.apply(ctx, "THERMAL ${mode.uppercase()}", cmds)
    }

    fun setAnimScale(ctx: Context, scale: String): String {
        return ApexTx.apply(
            ctx,
            "ANIMATION",
            listOf(
                "settings put global window_animation_scale $scale",
                "settings put global transition_animation_scale $scale",
                "settings put global animator_duration_scale $scale"
            )
        )
    }

    fun setBlurDisabled(ctx: Context, disabled: Boolean): String {
        return ApexTx.apply(
            ctx,
            "WINDOW BLUR",
            listOf("settings put global disable_window_blurs ${if (disabled) 1 else 0}")
        )
    }

    fun setShowTouches(ctx: Context, enabled: Boolean): String {
        return ApexTx.apply(
            ctx,
            "SHOW TOUCHES",
            listOf("settings put system show_touches ${if (enabled) 1 else 0}")
        )
    }
}
