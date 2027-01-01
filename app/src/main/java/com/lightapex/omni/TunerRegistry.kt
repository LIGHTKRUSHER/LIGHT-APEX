package com.lightapex.omni

/**
 * Data-driven tuning registry.
 *
 * Kategori 1 dari MASTER INDEX: Game Mode, Driver Grafis & Overlay FPS (61 fungsi).
 * - 50 fungsi non-root (via Shizuku / ADB shell)
 * - 11 fungsi [ROOT] (requiresRoot = true) — hanya bisa dipakai kalau root terdeteksi.
 *
 * Placeholder {pkg} diganti dengan package target game yang dipilih user.
 */
data class TunerFunction(
    val id: String,
    val title: String,
    val description: String,
    val applyCommands: List<String>,
    val resetCommands: List<String> = emptyList(),
    val requiresRoot: Boolean = false,
    val exclusiveGroup: String? = null
)

data class TunerGroup(
    val key: String,
    val title: String,
    val subtitle: String,
    val functions: List<TunerFunction>
)

object TunerRegistry {

    val category1Groups: List<TunerGroup> = listOf(
        TunerGroup(
            key = "game_mode",
            title = "GAME MODE",
            subtitle = "Performance, standard, atau battery profile untuk game target",
            functions = listOf(
                TunerFunction(
                    id = "setGameModePerformance",
                    title = "Game Mode: Performance",
                    description = "Paksa profil game mode performa maksimal untuk game target.",
                    applyCommands = listOf("cmd game mode performance {pkg}"),
                    resetCommands = listOf("cmd game mode standard {pkg}"),
                    exclusiveGroup = "game_mode"
                ),
                TunerFunction(
                    id = "setGameModeStandard",
                    title = "Game Mode: Standard",
                    description = "Kembalikan profil game target ke mode standar bawaan.",
                    applyCommands = listOf("cmd game mode standard {pkg}"),
                    exclusiveGroup = "game_mode"
                ),
                TunerFunction(
                    id = "setGameModeBattery",
                    title = "Game Mode: Battery",
                    description = "Aktifkan profil hemat daya untuk game target.",
                    applyCommands = listOf("cmd game mode battery {pkg}"),
                    resetCommands = listOf("cmd game mode standard {pkg}"),
                    exclusiveGroup = "game_mode"
                )
            )
        ),
        TunerGroup(
            key = "driver",
            title = "DRIVER & OVERLAY",
            subtitle = "Driver GPU, translasi ANGLE, overlay FPS & downscale",
            functions = listOf(
                TunerFunction(
                    id = "forceGameDriverAllApps",
                    title = "Force Game Driver (All Apps)",
                    description = "Paksa semua aplikasi memakai game driver grafis sistem.",
                    applyCommands = listOf("settings put global game_driver_all_apps 1"),
                    resetCommands = listOf("settings delete global game_driver_all_apps")
                ),
                TunerFunction(
                    id = "enableUpdatableGpuDriver",
                    title = "Enable Updatable GPU Driver",
                    description = "Aktifkan pembaruan driver GPU sistem untuk semua aplikasi.",
                    applyCommands = listOf("settings put global updatable_driver_all_apps 1"),
                    resetCommands = listOf("settings delete global updatable_driver_all_apps")
                ),
                TunerFunction(
                    id = "disableAngleTranslationLayer",
                    title = "Disable ANGLE Translation",
                    description = "Matikan translasi ANGLE agar game memakai driver native.",
                    applyCommands = listOf("settings put global angle_gl_driver_all_angle 0"),
                    resetCommands = listOf("settings delete global angle_gl_driver_all_angle")
                ),
                TunerFunction(
                    id = "setGameOverlayCustomFps",
                    title = "Game Overlay: 120 FPS",
                    description = "Kunci target FPS 120 lewat Game Overlay untuk game target.",
                    applyCommands = listOf("cmd device_config put game_overlay {pkg} mode=2,fps=120"),
                    resetCommands = listOf("cmd device_config delete game_overlay {pkg}")
                ),
                TunerFunction(
                    id = "setGameDownscaleFactor",
                    title = "Game Downscale 0.85x",
                    description = "Turunkan resolusi render internal game untuk dongkrak FPS.",
                    applyCommands = listOf("cmd game set --downscale 0.85 {pkg}"),
                    resetCommands = listOf("cmd game set --downscale 1.0 {pkg}")
                )
            )
        ),
        TunerGroup(
            key = "power",
            title = "POWER & POLICY",
            subtitle = "Fixed performance mode, power save, background & thermal policy",
            functions = listOf(
                TunerFunction(
                    id = "enableFixedPerformanceMode",
                    title = "Fixed Performance Mode",
                    description = "Kunci clock CPU/GPU sistem pada mode performa tetap.",
                    applyCommands = listOf("cmd power set-fixed-performance-mode-enabled true"),
                    resetCommands = listOf("cmd power set-fixed-performance-mode-enabled false")
                ),
                TunerFunction(
                    id = "disableSystemPowerSaveMode",
                    title = "Disable System Power Save",
                    description = "Matikan mode penghemat baterai sistem lewat cmd power.",
                    applyCommands = listOf("cmd power set-mode 0"),
                    resetCommands = listOf("cmd power set-mode 0")
                ),
                TunerFunction(
                    id = "disableLowPowerGlobal",
                    title = "Disable Low Power Flag",
                    description = "Matikan flag low_power global agar tidak membatasi performa.",
                    applyCommands = listOf("settings put global low_power 0"),
                    resetCommands = listOf("settings delete global low_power")
                ),
                TunerFunction(
                    id = "disableLowPowerSticky",
                    title = "Disable Sticky Low Power",
                    description = "Cegah mode hemat daya aktif kembali otomatis.",
                    applyCommands = listOf("settings put global low_power_sticky 0"),
                    resetCommands = listOf("settings delete global low_power_sticky")
                ),
                TunerFunction(
                    id = "disableAdaptiveBattery",
                    title = "Disable Adaptive Battery",
                    description = "Matikan pembatasan baterai adaptif untuk game.",
                    applyCommands = listOf("settings put global adaptive_battery_management_enabled 0"),
                    resetCommands = listOf("settings delete global adaptive_battery_management_enabled")
                ),
                TunerFunction(
                    id = "disableAppStandby",
                    title = "Disable App Standby",
                    description = "Cegah sistem menidurkan proses latar belakang game.",
                    applyCommands = listOf("settings put global app_standby_enabled 0"),
                    resetCommands = listOf("settings delete global app_standby_enabled")
                ),
                TunerFunction(
                    id = "enableCachedAppsFreezer",
                    title = "Enable Cached Apps Freezer",
                    description = "Bekukan aplikasi latar belakang yang tidak dipakai agar RAM lega.",
                    applyCommands = listOf("settings put global cached_apps_freezer enabled"),
                    resetCommands = listOf("settings delete global cached_apps_freezer")
                ),
                TunerFunction(
                    id = "disableDynamicPowerSavings",
                    title = "Disable Dynamic Power Savings",
                    description = "Matikan penghematan daya dinamis sistem.",
                    applyCommands = listOf("settings put global dynamic_power_savings_enabled 0"),
                    resetCommands = listOf("settings delete global dynamic_power_savings_enabled")
                ),
                TunerFunction(
                    id = "disableAutoTempGameControl",
                    title = "Disable Auto Temp Game Control",
                    description = "Matikan pembatasan performa otomatis saat suhu naik.",
                    applyCommands = listOf("settings put secure game_auto_temperature_control 0"),
                    resetCommands = listOf("settings delete secure game_auto_temperature_control")
                ),
                TunerFunction(
                    id = "overrideThermalServiceNormal",
                    title = "Thermal Service: Normal",
                    description = "Paksa status thermal service sistem tetap normal.",
                    applyCommands = listOf("cmd thermalservice override-status 0"),
                    resetCommands = listOf("cmd thermalservice reset")
                ),
                TunerFunction(
                    id = "resetAllShortcutThrottling",
                    title = "Reset Shortcut Throttling",
                    description = "Hapus batasan eksekusi proses latar belakang (sekali jalan).",
                    applyCommands = listOf("cmd shortcut reset-all-throttling")
                ),
                TunerFunction(
                    id = "disableDeviceConfigSync",
                    title = "Disable DeviceConfig Sync",
                    description = "Cegah server Google mereset konfigurasi tuning.",
                    applyCommands = listOf("cmd device_config set_sync_disabled_for_tests persistent"),
                    resetCommands = listOf("cmd device_config set_sync_disabled_for_tests none")
                )
            )
        ),
        TunerGroup(
            key = "sf_hwui",
            title = "SF / HWUI / EGL",
            subtitle = "30 prop SurfaceFlinger, HWUI, EGL & komposisi grafis",
            functions = listOf(
                TunerFunction(
                    id = "enableHwSurfaceFlinger",
                    title = "HW SurfaceFlinger",
                    description = "Aktifkan akselerasi hardware komposisi layar (debug.sf.hw).",
                    applyCommands = listOf("setprop debug.sf.hw 1"),
                    resetCommands = listOf("setprop debug.sf.hw 0")
                ),
                TunerFunction(
                    id = "enableHwEglRendering",
                    title = "HW EGL Rendering",
                    description = "Aktifkan akselerasi hardware EGL (debug.egl.hw).",
                    applyCommands = listOf("setprop debug.egl.hw 1"),
                    resetCommands = listOf("setprop debug.egl.hw 0")
                ),
                TunerFunction(
                    id = "disableEglProfiler",
                    title = "Disable EGL Profiler",
                    description = "Matikan profiler EGL untuk mengurangi beban GPU.",
                    applyCommands = listOf("setprop debug.egl.profiler 0"),
                    resetCommands = listOf("setprop debug.egl.profiler 1")
                ),
                TunerFunction(
                    id = "enableLatchUnsignaled",
                    title = "Latch Unsignaled",
                    description = "Kurangi delay antrean frame layar (debug.sf.latch_unsignaled).",
                    applyCommands = listOf("setprop debug.sf.latch_unsignaled 1"),
                    resetCommands = listOf("setprop debug.sf.latch_unsignaled 0")
                ),
                TunerFunction(
                    id = "disableSfBackpressure",
                    title = "Disable SF Backpressure",
                    description = "Matikan backpressure pada SurfaceFlinger.",
                    applyCommands = listOf("setprop debug.sf.disable_backpressure 1"),
                    resetCommands = listOf("setprop debug.sf.disable_backpressure 0")
                ),
                TunerFunction(
                    id = "disableGlBackpressure",
                    title = "Disable GL Backpressure",
                    description = "Matikan backpressure antrean OpenGL.",
                    applyCommands = listOf("setprop debug.sf.enable_gl_backpressure 0"),
                    resetCommands = listOf("setprop debug.sf.enable_gl_backpressure 1")
                ),
                TunerFunction(
                    id = "setSkiaGlRenderer",
                    title = "SkiaGL Renderer",
                    description = "Ubah backend render UI HWUI ke Skia OpenGL.",
                    applyCommands = listOf("setprop debug.hwui.renderer skiagl"),
                    resetCommands = listOf("setprop debug.hwui.renderer \"\"")
                ),
                TunerFunction(
                    id = "setSkiaThreadedBackend",
                    title = "Skia Threaded Backend",
                    description = "Aktifkan multi-threading pada RenderEngine Skia.",
                    applyCommands = listOf("setprop debug.renderengine.backend skiaglthreaded"),
                    resetCommands = listOf("setprop debug.renderengine.backend \"\"")
                ),
                TunerFunction(
                    id = "enableHwuiBufferAge",
                    title = "HWUI Buffer Age",
                    description = "Pakai buffer age untuk efisiensi render ulang.",
                    applyCommands = listOf("setprop debug.hwui.use_buffer_age true"),
                    resetCommands = listOf("setprop debug.hwui.use_buffer_age false")
                ),
                TunerFunction(
                    id = "disableHwuiVsync",
                    title = "Disable HWUI VSync",
                    description = "Matikan VSync HWUI untuk membuka batas FPS.",
                    applyCommands = listOf("setprop debug.hwui.disable_vsync true"),
                    resetCommands = listOf("setprop debug.hwui.disable_vsync false")
                ),
                TunerFunction(
                    id = "setHwuiFpsDivisorOne",
                    title = "HWUI FPS Divisor 1",
                    description = "Atur pembagi FPS HWUI ke 1 tanpa limitasi.",
                    applyCommands = listOf("setprop debug.hwui.fps_divisor 1"),
                    resetCommands = listOf("setprop debug.hwui.fps_divisor 0")
                ),
                TunerFunction(
                    id = "skipEmptyDamageRender",
                    title = "Skip Empty Damage",
                    description = "Lewati render pada area layar yang tidak berubah.",
                    applyCommands = listOf("setprop debug.hwui.skip_empty_damage true"),
                    resetCommands = listOf("setprop debug.hwui.skip_empty_damage false")
                ),
                TunerFunction(
                    id = "enablePartialScreenUpdates",
                    title = "Partial Screen Updates",
                    description = "Render hanya bagian layar yang berubah.",
                    applyCommands = listOf("setprop debug.hwui.use_partial_updates true"),
                    resetCommands = listOf("setprop debug.hwui.use_partial_updates false")
                ),
                TunerFunction(
                    id = "forceGpuComposition",
                    title = "Force GPU Composition",
                    description = "Paksa komposisi layar ditangani GPU.",
                    applyCommands = listOf("setprop debug.composition.type gpu"),
                    resetCommands = listOf("setprop debug.composition.type \"\"")
                ),
                TunerFunction(
                    id = "enableUbwcBufferCompression",
                    title = "UBWC Buffer Compression",
                    description = "Aktifkan kompresi bandwidth buffer grafis.",
                    applyCommands = listOf("setprop debug.gralloc.enable_fb_ubwc 1"),
                    resetCommands = listOf("setprop debug.gralloc.enable_fb_ubwc 0")
                ),
                TunerFunction(
                    id = "disableCpuRenderVsync",
                    title = "Disable CPU Render VSync",
                    description = "Matikan VSync pada render sisi CPU.",
                    applyCommands = listOf("setprop debug.cpurend.vsync false"),
                    resetCommands = listOf("setprop debug.cpurend.vsync true")
                ),
                TunerFunction(
                    id = "disableGpuRenderVsync",
                    title = "Disable GPU Render VSync",
                    description = "Matikan VSync pada render sisi GPU.",
                    applyCommands = listOf("setprop debug.gpurend.vsync false"),
                    resetCommands = listOf("setprop debug.gpurend.vsync true")
                ),
                TunerFunction(
                    id = "enablePerformanceTuningFlag",
                    title = "Performance Tuning Flag",
                    description = "Aktifkan flag tuning performa sistem.",
                    applyCommands = listOf("setprop debug.performance.tuning 1"),
                    resetCommands = listOf("setprop debug.performance.tuning 0")
                ),
                TunerFunction(
                    id = "unlockEglSwapInterval",
                    title = "Unlock EGL Swap Interval",
                    description = "Matikan batas interval swap frame EGL.",
                    applyCommands = listOf("setprop debug.egl.swapinterval 0"),
                    resetCommands = listOf("setprop debug.egl.swapinterval 1")
                ),
                TunerFunction(
                    id = "disableForcedMsaa",
                    title = "Disable Forced MSAA",
                    description = "Matikan paksaan anti-aliasing MSAA agar GPU ringan.",
                    applyCommands = listOf("setprop debug.egl.force_msaa 0"),
                    resetCommands = listOf("setprop debug.egl.force_msaa 0")
                ),
                TunerFunction(
                    id = "disableForcedFxaa",
                    title = "Disable Forced FXAA",
                    description = "Matikan paksaan anti-aliasing FXAA.",
                    applyCommands = listOf("setprop debug.egl.force_fxaa 0"),
                    resetCommands = listOf("setprop debug.egl.force_fxaa 0")
                ),
                TunerFunction(
                    id = "setAngleBackendVulkan",
                    title = "ANGLE Backend: Vulkan",
                    description = "Arahkan backend translasi grafis ANGLE ke Vulkan.",
                    applyCommands = listOf("setprop debug.angle.backend 2"),
                    resetCommands = listOf("setprop debug.angle.backend \"\"")
                ),
                TunerFunction(
                    id = "forceGpuRenderScript",
                    title = "GPU RenderScript",
                    description = "Paksa kalkulasi RenderScript berjalan di GPU.",
                    applyCommands = listOf("setprop debug.rs.gpu.renderscript 1"),
                    resetCommands = listOf("setprop debug.rs.gpu.renderscript 0")
                ),
                TunerFunction(
                    id = "enableGpuSchedulerPreemption",
                    title = "GPU Scheduler Preemption",
                    description = "Aktifkan preemption penjadwalan GPU.",
                    applyCommands = listOf("setprop debug.gpu.scheduler_preemption 1"),
                    resetCommands = listOf("setprop debug.gpu.scheduler_preemption 0")
                ),
                TunerFunction(
                    id = "enableAdrenoGmem",
                    title = "Adreno GMEM",
                    description = "Aktifkan memori cepat on-chip GMEM pada GPU Adreno.",
                    applyCommands = listOf("setprop debug.adreno.enable_gmem 1"),
                    resetCommands = listOf("setprop debug.adreno.enable_gmem 0")
                ),
                TunerFunction(
                    id = "enableMaliAfbcCompression",
                    title = "Mali AFBC Compression",
                    description = "Aktifkan kompresi frame AFBC pada GPU Mali.",
                    applyCommands = listOf("setprop debug.mali.force_afbc 1"),
                    resetCommands = listOf("setprop debug.mali.force_afbc 0")
                ),
                TunerFunction(
                    id = "enableMaliPreemption",
                    title = "Mali Preemption",
                    description = "Aktifkan preemption tugas pada GPU Mali.",
                    applyCommands = listOf("setprop debug.mali.enable_preemption 1"),
                    resetCommands = listOf("setprop debug.mali.enable_preemption 0")
                ),
                TunerFunction(
                    id = "forceHwcGpuComposition",
                    title = "HWC Force GPU Composition",
                    description = "Paksa Hardware Composer memakai akselerasi GPU.",
                    applyCommands = listOf("setprop debug.hwc.force_gpu_comp 1"),
                    resetCommands = listOf("setprop debug.hwc.force_gpu_comp 0")
                ),
                TunerFunction(
                    id = "enableHwcTouchBoost",
                    title = "HWC Touch Boost",
                    description = "Aktifkan boost komposisi layar saat tersentuh.",
                    applyCommands = listOf("setprop debug.egl.hwc.touch_boost 1"),
                    resetCommands = listOf("setprop debug.egl.hwc.touch_boost 0")
                ),
                TunerFunction(
                    id = "setSkiaRenderThreads",
                    title = "Skia Render Threads: 4",
                    description = "Alokasikan 4 thread khusus untuk render grafis.",
                    applyCommands = listOf("setprop debug.skia.num_render_threads 4"),
                    resetCommands = listOf("setprop debug.skia.num_render_threads 0")
                )
            )
        ),
        TunerGroup(
            key = "root_gpu",
            title = "ROOT GPU & HARDWARE",
            subtitle = "11 fungsi [ROOT] — terkunci otomatis saat tidak ada root",
            functions = listOf(
                TunerFunction(
                    id = "enableTripleBuffering",
                    title = "Triple Buffering",
                    description = "Aktifkan 3 frame buffer layar untuk stabilitas FPS.",
                    applyCommands = listOf("setprop ro.surface_flinger.max_frame_buffer_acquired_buffers 3"),
                    resetCommands = listOf("setprop ro.surface_flinger.max_frame_buffer_acquired_buffers 2"),
                    requiresRoot = true
                ),
                TunerFunction(
                    id = "disableContentRefreshDetection",
                    title = "Disable Content Refresh Detection",
                    description = "Cegah layar menurunkan Hz otomatis saat in-game.",
                    applyCommands = listOf("setprop ro.surface_flinger.use_content_detection_for_refresh_rate false"),
                    resetCommands = listOf("setprop ro.surface_flinger.use_content_detection_for_refresh_rate true"),
                    requiresRoot = true
                ),
                TunerFunction(
                    id = "forceHighEndGraphics",
                    title = "Force High-End Graphics",
                    description = "Aktifkan dukungan efek grafis kelas atas.",
                    applyCommands = listOf("setprop persist.sys.force_highendgfx true"),
                    resetCommands = listOf("setprop persist.sys.force_highendgfx false"),
                    requiresRoot = true
                ),
                TunerFunction(
                    id = "enableQualcommGameProfile",
                    title = "Qualcomm Game Profile",
                    description = "Aktifkan profil optimasi game Qualcomm.",
                    applyCommands = listOf("setprop persist.vendor.qti.games.gt.prof 1"),
                    resetCommands = listOf("setprop persist.vendor.qti.games.gt.prof 0"),
                    requiresRoot = true
                ),
                TunerFunction(
                    id = "enableVulkanGraphicsApi",
                    title = "Vulkan Graphics API",
                    description = "Pastikan API grafis Vulkan aktif permanen.",
                    applyCommands = listOf("setprop persist.graphics.vulkan.disable false"),
                    resetCommands = listOf("setprop persist.graphics.vulkan.disable true"),
                    requiresRoot = true
                ),
                TunerFunction(
                    id = "enableSystemGpuPerfMode",
                    title = "System GPU Perf Mode",
                    description = "Aktifkan mode performa GPU pada level sistem.",
                    applyCommands = listOf("setprop persist.sys.gpu.perf_mode 1"),
                    resetCommands = listOf("setprop persist.sys.gpu.perf_mode 0"),
                    requiresRoot = true
                ),
                TunerFunction(
                    id = "enableVendorGpuBoost",
                    title = "Vendor GPU Boost",
                    description = "Aktifkan boost frekuensi GPU dari vendor.",
                    applyCommands = listOf("setprop persist.vendor.gpu.boost 1"),
                    resetCommands = listOf("setprop persist.vendor.gpu.boost 0"),
                    requiresRoot = true
                ),
                TunerFunction(
                    id = "enableSmoothMotionDisplay",
                    title = "Smooth Motion Display",
                    description = "Aktifkan interpolasi gerakan halus layar.",
                    applyCommands = listOf("setprop vendor.display.use_smooth_motion 1"),
                    resetCommands = listOf("setprop vendor.display.use_smooth_motion 0"),
                    requiresRoot = true
                ),
                TunerFunction(
                    id = "disableDisplayDecimation",
                    title = "Disable Display Decimation",
                    description = "Matikan penurunan resolusi otomatis saat beban berat.",
                    applyCommands = listOf("setprop vendor.display.disable_decimation 1"),
                    resetCommands = listOf("setprop vendor.display.disable_decimation 0"),
                    requiresRoot = true
                ),
                TunerFunction(
                    id = "enableGlobalHardwareAccel",
                    title = "Global Hardware Acceleration",
                    description = "Pastikan akselerasi hardware global sistem aktif.",
                    applyCommands = listOf("setprop ro.config.enable.hw_accel true"),
                    resetCommands = listOf("setprop ro.config.enable.hw_accel true"),
                    requiresRoot = true
                ),
                TunerFunction(
                    id = "enableTouchSamplingBoostRoot",
                    title = "Touch Sampling Boost (Root)",
                    description = "Eksperimental: picu node sampling sentuh & touchboost umum lewat root. Efektivitas tergantung perangkat; cek hasil Apply & Verify.",
                    applyCommands = listOf(
                        "for f in /sys/class/touch/touch_dev/touch_sample_rate /sys/class/touch/touch_dev/sampling_rate /sys/class/touchscreen/primary/sampling_rate /sys/module/msm_performance/parameters/touchboost; do [ -w \$f ] && echo 1 > \$f 2>/dev/null; done; setprop persist.vendor.touch.sampling_boost 1"
                    ),
                    resetCommands = listOf(
                        "for f in /sys/class/touch/touch_dev/touch_sample_rate /sys/class/touch/touch_dev/sampling_rate /sys/class/touchscreen/primary/sampling_rate /sys/module/msm_performance/parameters/touchboost; do [ -w \$f ] && echo 0 > \$f 2>/dev/null; done; setprop persist.vendor.touch.sampling_boost 0"
                    ),
                    requiresRoot = true
                )
            )
        )
    )

    val category1Functions: List<TunerFunction> = category1Groups.flatMap { it.functions }
    val category1ById: Map<String, TunerFunction> = category1Functions.associateBy { it.id }
}
