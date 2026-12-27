package com.lightapex.omni

class ApexStrings(val lang: String) {
    private fun t(en: String, id: String) = if (lang == "id") id else en

    val learnMore = t("Learn more ›", "Pelajari ›")
    val close = t("CLOSE", "TUTUP")
    val copy = t("COPY", "SALIN")
    val clear = t("CLEAR", "HAPUS")
    val logLabel = t("LOG", "LOG")

    // Header & badges
    val subtitle = "Cyber Neon Edition • by LIGHT KRUSHER"
    val socScanning = t("SoC: Scanning Hardware...", "SoC: Memindai Hardware...")
    val badgeRoot = "ROOT"
    val badgeShizuku = "SHIZUKU"
    val badgeLocked = t("LOCKED • TAP", "KUNCI • TAP")
    val badgeNoShizuku = t("NO SHIZUKU", "SHIZUKU OFF")
    val tempLabel = "TEMP"
    val ramLabel = "FREE RAM"
    val hzLabel = "REFRESH"
    val ptrLabel = "SENSI"

    // Main tabs
    val navGame = "GAME"
    val navSensi = "SENSI"
    val navSystem = "SYSTEM"
    val navTools = "TOOLS"
    val navAbout = "ABOUT"

    // Sub tabs
    val subTarget = "TARGET"
    val subEngine = "ENGINE"
    val subDriver = "DRIVER"
    val subRefresh = "REFRESH"
    val subRender = "RENDER"
    val subThermal = "THERMAL"
    val subCache = "CACHE"
    val subAnim = t("ANIMATION", "ANIMASI")
    val subDisplay = t("DISPLAY", "LAYAR")
    val subNetwork = t("NETWORK", "JARINGAN")
    val subScript = t("SCRIPT", "SKRIP")
    val subTerminal = "TERMINAL"

    // Target game & profiles
    val t0 = "TARGET GAME & PROFILE"
    val d0 = t(
        "Select target game (auto-detected from installed apps) and apply a ready profile.",
        "Pilih game target (otomatis terdeteksi dari aplikasi terpasang) lalu aktifkan profil siap pakai."
    )
    val selectLabel = t("SELECT ›", "PILIH ›")
    val profileBattery = "BATTERY"
    val profileBatterySub = "60Hz • Cool"
    val profileBalance = "BALANCE"
    val profileBalanceSub = t("90Hz • Stable", "90Hz • Stabil")
    val profileMax = "MAXIMUM"
    val profileMaxSub = "120-144Hz • Pro"
    val entry = t("WEAK-CHIP ASSIST (ANTI-FRAME DROP WAR)", "BANTUAN CHIP ENTRY (ANTI-FRAME DROP)")
    val learnTargetTitle = t("Target & Profiles", "Target & Profil")
    val learnTargetBody = t(
        "Configures Android native cmd game mode performance and game_overlay downscaling specifically for your selected game.",
        "Mengatur cmd game mode performance dan downscaling game_overlay untuk game yang dipilih."
    )

    // Quick Settings tile & home screen shortcuts
    val quickAccessTitle = t("QUICK SETTINGS & HOME SHORTCUTS", "QUICK SETTINGS & SHORTCUT HOMESCREEN")
    val quickAccessDesc = t(
        "APEX BOOST tile applies your saved profile straight from the notification panel. Pin a profile shortcut to apply it right from the home screen.",
        "Tile APEX BOOST menerapkan profil tersimpan langsung dari panel notifikasi. Pin shortcut profil untuk menerapkannya langsung dari homescreen."
    )
    fun tileProfileInfo(summary: String) = t("Tile applies: $summary", "Tile menerapkan: $summary")
    val addTileButton = t("ADD APEX BOOST TILE", "TAMBAH TILE APEX BOOST")
    val pinBattery = t("PIN BATTERY", "PIN BATTERY")
    val pinBalance = t("PIN BALANCE", "PIN BALANCE")
    val pinMaximum = t("PIN MAXIMUM", "PIN MAXIMUM")
    val tileAdded = t(
        "OK: APEX BOOST tile added to Quick Settings.",
        "OK: Tile APEX BOOST ditambahkan ke Quick Settings."
    )
    val tileAlreadyAdded = t(
        "APEX BOOST tile is already in Quick Settings.",
        "Tile APEX BOOST sudah ada di Quick Settings."
    )
    val tileManualHint = t(
        "Add APEX BOOST from the Quick Settings edit panel (Android 13+ can prompt automatically).",
        "Tambahkan APEX BOOST dari panel edit Quick Settings (Android 13+ bisa muncul otomatis)."
    )
    val shortcutPinRequested = t(
        "Pin shortcut request sent to launcher.",
        "Permintaan pin shortcut dikirim ke launcher."
    )
    val shortcutPinUnsupported = t(
        "Launcher does not support pinned shortcuts.",
        "Launcher tidak mendukung shortcut yang di-pin."
    )

    // Engine tab
    val tEngine = t("LIGHT APEX ENGINE", "MESIN LIGHT APEX")
    val tagCore = "CORE"
    val dEngine = t(
        "Review your active configuration, then activate the full performance engine or restore stock values.",
        "Periksa konfigurasi aktifmu, lalu aktifkan mesin performa penuh atau kembalikan nilai stok."
    )
    val labelTarget = t("Target", "Target")
    val labelFps = t("FPS Lock", "Kunci FPS")
    val labelScale = t("Render Scale", "Skala Render")
    val labelAa = "Anti-Aliasing"
    val labelAnim = t("Animation Scale", "Skala Animasi")
    val labelBlur = t("Window Blurs", "Blur Jendela")
    val labelNet = t("War Net Lock", "Kunci War Net")
    val onLabel = t("ON", "AKTIF")
    val offLabel = t("OFF", "MATI")
    val act = "ACTIVATE LIGHT APEX ENGINE"
    val rst = "RESTORE DEFAULT SYSTEM"
    val learnEngineTitle = t("Light Apex Engine", "Mesin Light Apex")
    val learnEngineBody = t(
        "Applies refresh rate, animation scales, blur override, fixed-performance mode, per-game overlay and Wi-Fi power lock in one pass.",
        "Menerapkan refresh rate, skala animasi, override blur, mode performa tetap, overlay per-game, dan kunci daya Wi-Fi sekaligus."
    )

    // Apply & Verify + crash-safe snapshot / Restore Guard (v7.8)
    val snapshotLabel = "RESTORE GUARD"
    fun snapshotCountText(n: Int) = t("$n saved", "$n tersimpan")
    val snapshotNone = t("Clear", "Bersih")
    val snapshotHint = t(
        "Apply & Verify: each tweak is read back after applying and reported as Applied & Verified or No effect. Original values are snapshotted first, so RESTORE DEFAULT SYSTEM or the RESTORE ALL notification action rolls back everything — even after an interrupted apply or reboot.",
        "Apply & Verify: setiap tweak dibaca ulang setelah diterapkan dan dilaporkan Applied & Verified atau No effect. Nilai asli di-snapshot dulu, jadi RESTORE DEFAULT SYSTEM atau aksi RESTORE ALL di notifikasi bisa mengembalikan semuanya — bahkan setelah apply terputus atau reboot."
    )

    // Driver tab
    val tDrv = "GAME DRIVER & GRAPHICS ENGINE"
    val tagGpuDriver = "GPU DRIVER"
    val dDrv = t(
        "Force Android Graphics Driver preference for your selected game package.",
        "Paksa preferensi driver grafis Android untuk game pilihanmu."
    )
    val drvDefaultTitle = "DEFAULT"
    val drvDefaultSub = t("Stock Driver", "Driver Stok")
    val drvGameTitle = "GAME DRIVER"
    val drvGameSub = "Opt-In Boost"
    val drvPreTitle = "PRERELEASE"
    val drvPreSub = t("Dev Driver", "Driver Dev")
    val drvSysTitle = "SYSTEM GPU"
    val drvSysSub = "ANGLE / Native"
    val learnDriverTitle = "Game Driver Preference"
    val learnDriverBody = t(
        "Writes updatable_driver_production_opt_in_apps and updatable_driver_prerelease_opt_in_apps via global settings for the target game.",
        "Menulis updatable_driver_production_opt_in_apps dan updatable_driver_prerelease_opt_in_apps lewat setelan global untuk game target."
    )

    // Refresh tab
    val t1 = "REFRESH RATE & FPS LOCK"
    val tagHz = "UP TO 144Hz"
    val d1 = t(
        "Lock screen refresh rate & game FPS cap to prevent frame drops during intense combat.",
        "Kunci refresh rate layar & batas FPS game agar tidak turun saat pertempuran sengit."
    )
    val b1 = t("APPLY HZ LOCK NOW", "TERAPKAN HZ LOCK SEKARANG")
    val learnRefreshTitle = t("144Hz & FPS Lock", "144Hz & Kunci FPS")
    val learnRefreshBody = t(
        "Forces peak_refresh_rate, min_refresh_rate, and cmd game set --fps via system settings for consistent frame pacing.",
        "Memaksa peak_refresh_rate, min_refresh_rate, dan cmd game set --fps lewat setelan sistem agar frame pacing konsisten."
    )

    // Render tab
    val t2 = "RENDER SCALE & ANTI-ALIASING"
    val tagGpuPipeline = "GPU PIPELINE"
    val d2 = t(
        "Lower 3D render scale for smoother FPS and pick Anti-Aliasing filter pipeline.",
        "Turunkan skala render 3D agar FPS lebih lancar dan pilih pipeline Anti-Aliasing."
    )
    val labelRenderScale = t("Render Scale", "Skala Render")
    val labelAA = "Anti-Aliasing"
    val aaOffTitle = "AA OFF"
    val aaOffSub = t("Max FPS", "FPS Maks")
    val aaFxaaTitle = "VULKAN FXAA"
    val aaFxaaSub = t("Smooth", "Halus")
    val aaMsaaTitle = "4x MSAA"
    val aaMsaaSub = t("Sharp HD", "Tajam HD")
    val renderHint = t(
        "Render scale applies when you activate the engine. Anti-Aliasing applies instantly.",
        "Skala render diterapkan saat kamu mengaktifkan mesin. Anti-Aliasing langsung diterapkan."
    )
    val learnRenderTitle = "Render Scale & Anti-Aliasing"
    val learnRenderBody = t(
        "Downscales internal 3D game resolution while keeping UI crisp, or switches HWUI renderer to SkiaVulkan.",
        "Menurunkan resolusi internal game 3D sambil menjaga UI tetap tajam, atau mengganti renderer HWUI ke SkiaVulkan."
    )

    // Sensi tab
    val t3 = "ALL SENSI FPS & AIM STABILIZER"
    val tagManualPreset = "MANUAL + PRESET"
    val d3 = t(
        "Calibrate pointer speed, tap response, multi-press, long-press, and micro-jitter Aim Hold lock (10ms–5000ms).",
        "Atur pointer speed, tap response, multi-press, long-press, dan Aim Hold micro-lock (10ms–5000ms)."
    )
    val sensiPrecision = "PRECISION"
    val sensiPrecisionSub = "PTR:4 • Tap:80ms • Multi:90 • Slop:3"
    val sensiBalanced = "BALANCED"
    val sensiBalancedSub = "PTR:5 • Tap:110ms • Multi:120 • Slop:5"
    val sensiFlick = "ULTRA FLICK"
    val sensiFlickSub = "PTR:7 • Tap:50ms • Multi:60 • Slop:2"
    val labelPointer = t("Pointer Speed (-7 to 7)", "Kecepatan Pointer (-7 sampai 7)")
    val labelSlop = t("Touch Slop Micro-Aim (1–50 px)", "Touch Slop Micro-Aim (1–50 px)")
    val labelTap = "Tap (ms)"
    val labelMulti = "Multi (ms)"
    val labelLong = "Long (ms)"
    val aimHoldTitle = "Aim Hold Micro-Lock"
    val aimHoldSub = t("Apply custom Touch Slop anti-jitter lock", "Terapkan kunci anti-getar Touch Slop khusus")
    val showTouchTitle = t("Show Touch Feedback", "Tampilkan Umpan Balik Sentuhan")
    val showTouchSub = t("Display real-time touch dot indicator on screen", "Tampilkan titik sentuhan real-time di layar")
    val b3 = t("APPLY ALL SENSI NOW", "TERAPKAN ALL SENSI SEKARANG")
    val resetSensi = t("RESET DEFAULT SENSI", "RESET SENSI DEFAULT")
    val learnSensiTitle = "All Sensi Pro Manual"
    val learnSensiBody = t(
        "Writes pointer_speed, tap_duration_threshold, multi_press_timeout, long_press_timeout, touch_slop, and zero UI dispatch timeout via Shizuku.",
        "Menulis pointer_speed, tap_duration_threshold, multi_press_timeout, long_press_timeout, touch_slop, dan timeout UI nol lewat Shizuku."
    )

    // Thermal tab
    val tThermal = "THERMAL & CPU/GPU TUNER"
    val tagSocBoost = "SOC BOOST"
    val dThermal = t(
        "Set Android fixed-performance mode & thermal throttling override for sustained FPS.",
        "Atur mode performa tetap Android & override thermal throttling agar FPS stabil."
    )
    val thermCool = "COOL SAVE"
    val thermCoolSub = t("Power Saver", "Hemat Daya")
    val thermBalanced = "BALANCED"
    val thermBalancedSub = t("Normal Thermal", "Thermal Normal")
    val thermPerf = "PERFORMANCE"
    val thermPerfSub = t("Fixed Clock", "Clock Tetap")
    val thermExtreme = "EXTREME WAR"
    val thermExtremeSub = t("Thermal Bypass", "Bypass Thermal")
    val learnThermalTitle = "Thermal & CPU/GPU Tuner"
    val learnThermalBody = t(
        "Uses cmd power set-fixed-performance-mode-enabled and cmd thermalservice override-status to sustain peak SoC clocks.",
        "Memakai cmd power set-fixed-performance-mode-enabled dan cmd thermalservice override-status untuk menjaga clock SoC puncak."
    )

    // Cache tab
    val t4 = "SMART TRIM CACHE & MEMORY KILLER"
    val tagRamCleaner = "RAM CLEANER"
    val d4 = t(
        "Flush system caches & kill background processes to free maximum RAM before war.",
        "Bersihkan cache sistem & hentikan proses latar belakang untuk membebaskan RAM sebelum perang."
    )
    val trim512 = "TRIM 512 MB"
    val trim1gb = "TRIM 1 GB"
    val trim2gb = "TRIM 2 GB"
    val trimDeep = "DEEP TRIM ALL"
    val killBg = "KILL BACKGROUND APPS (AM KILL-ALL)"
    val learnCacheTitle = "Smart Trim & Memory Killer"
    val learnCacheBody = t(
        "Runs pm trim-caches, sm fstrim, and am kill-all to reclaim storage I/O speed and free RAM.",
        "Menjalankan pm trim-caches, sm fstrim, dan am kill-all untuk mengembalikan kecepatan I/O dan membebaskan RAM."
    )

    // Animation tab
    val t5 = "UI ANIMATION & BLUR"
    val tagZeroDelay = "ZERO DELAY"
    val blurTitle = t("Disable Window Blurs", "Matikan Blur Jendela")
    val blurSub = t("Save GPU shader bandwidth", "Hemat bandwidth shader GPU")
    val learnAnimTitle = "UI Animation & Blur"
    val learnAnimBody = t(
        "Sets window, transition, and animator scales plus disables window blurs to cut UI latency and GPU shader load.",
        "Mengatur skala window, transition, animator serta mematikan blur jendela untuk mengurangi latensi UI dan beban shader GPU."
    )

    // Display tab
    val t6 = "CUSTOM RESOLUTION & DPI"
    val tagStockDisplay = t("STOCK DISPLAY", "DISPLAY STOK")
    val tagOverride = t("OVERRIDE", "OVERRIDE")
    val dDisplay = t(
        "Override screen resolution and DPI. Use Reset Stock if the layout looks wrong.",
        "Override resolusi layar dan DPI. Gunakan Reset Stok jika tata letak terlihat aneh."
    )
    val resPlaceholder = "e.g. 720x1600"
    val dpiPlaceholder = "e.g. 360"
    val labelResolution = t("Resolution", "Resolusi")
    val labelDpi = "DPI"
    val applyDisplay = t("APPLY DISPLAY", "TERAPKAN DISPLAY")
    val resetStock = t("RESET STOCK", "RESET STOK")
    val learnDisplayTitle = "Custom Resolution & DPI"
    val learnDisplayBody = t(
        "Uses wm size and wm density overrides. Resolution must use WIDTHxHEIGHT format, e.g. 720x1600.",
        "Memakai override wm size dan wm density. Resolusi harus format LEBARxTINGGI, contoh 720x1600."
    )

    // Network tab
    val t7 = "ANTI-LAG WAR NET BOOST"
    val tagLowPing = "LOW PING"
    val d7 = t(
        "Disable Wi-Fi power sleep, route to Cloudflare DNS 1.1.1.1, and lock background sync during war.",
        "Matikan Wi-Fi power sleep, arahkan ke Cloudflare DNS 1.1.1.1, dan kunci sinkronisasi latar saat perang."
    )
    val warActivate = t("ACTIVATE WAR NET", "AKTIFKAN WAR NET")
    val warRestore = t("RESTORE NET", "PULIHKAN NET")
    val learnNetTitle = "Anti-Lag War Net"
    val learnNetBody = t(
        "Disables wifi_power_save, enforces private DNS one.one.one.one, and restricts background data sync.",
        "Mematikan wifi_power_save, memaksa private DNS one.one.one.one, dan membatasi sinkronisasi data latar."
    )

    // Ping & Jitter Test (v7.8)
    val tPing = t("PING & JITTER TEST", "TES PING & JITTER")
    val tagPingDiagnostics = t("NET DIAGNOSTICS", "DIAGNOSTIK NET")
    val dPing = t(
        "Measure real TCP latency and jitter to game servers or any host. No root required — pick a preset or enter a custom host:port.",
        "Ukur latensi dan jitter TCP nyata ke server game atau host mana pun. Tanpa root — pilih preset atau isi host:port sendiri."
    )
    val pingPresetCloudflare = "CLOUDFLARE"
    val pingPresetGoogle = "GOOGLE"
    val pingPresetQuad9 = "QUAD9"
    val pingPresetCloudflareSub = "1.1.1.1:443"
    val pingPresetGoogleSub = "8.8.8.8:443"
    val pingPresetQuad9Sub = "9.9.9.9:443"
    val pingHostLabel = "Host / IP"
    val pingPortLabel = "Port"
    val pingStart = t("TEST PING & JITTER", "TES PING & JITTER")
    val pingStop = t("STOP TEST", "HENTIKAN TES")
    fun pingProgress(done: Int, total: Int) = t("Probing $done / $total...", "Menguji $done / $total...")
    val pingTargetLabel = "Target"
    val pingAvg = "AVG"
    val pingMin = "MIN"
    val pingMax = "MAX"
    val pingJitter = "JITTER"
    val pingLoss = t("PACKET LOSS", "PAKET HILANG")
    val pingVerdictTitle = t("VERDICT", "KESIMPULAN")
    fun pingVerdictLabel(v: String): String = when (v) {
        "EXCELLENT" -> t("EXCELLENT", "SANGAT BAIK")
        "GOOD" -> t("GOOD", "BAGUS")
        "FAIR" -> t("FAIR", "CUKUP")
        "POOR" -> t("POOR", "BURUK")
        else -> t("UNREACHABLE", "TIDAK TERJANGKAU")
    }
    fun pingSummary(avg: Int, jitter: Int, loss: Int, verdict: String) = t(
        "PING: avg ${avg}ms • jitter ${jitter}ms • loss ${loss}% • ${pingVerdictLabel(verdict)}",
        "PING: rata-rata ${avg}ms • jitter ${jitter}ms • loss ${loss}% • ${pingVerdictLabel(verdict)}"
    )
    val pingInvalidHost = t(
        "ERR: Enter a valid host or IP address (no spaces).",
        "ERR: Masukkan host atau IP yang valid (tanpa spasi)."
    )
    val pingInvalidPort = t(
        "ERR: Port must be between 1 and 65535.",
        "ERR: Port harus antara 1 sampai 65535."
    )
    fun pingFailed(msg: String) = t("ERR: Ping failed — $msg", "ERR: Ping gagal — $msg")
    val pingCancelled = t("Ping test cancelled.", "Tes ping dihentikan.")
    val learnPingTitle = t("Ping & Jitter Test", "Tes Ping & Jitter")
    val learnPingBody = t(
        "Runs 16 TCP connect probes (2s timeout, 120ms spacing) to the chosen host:port and reports min, average, and max latency, mean jitter between probes, packet loss, and a quality verdict. Works without root or Shizuku.",
        "Menjalankan 16 probe koneksi TCP (timeout 2 detik, jeda 120ms) ke host:port pilihan dan melaporkan latensi min, rata-rata, maks, jitter rata-rata antar probe, packet loss, dan kesimpulan kualitas. Berjalan tanpa root maupun Shizuku."
    )

    // Script tab
    val t8 = "IN-APP MODULE & SCRIPT RUNNER"
    val tagShellRunner = "SHELL RUNNER"
    val d8 = t(
        "Run built-in tweak modules or paste your own shell (.sh) script below.",
        "Jalankan paket tweak modul internal atau tempel skrip shell (.sh) buatanmu di bawah."
    )
    val presetSf = "MOD: SurfaceFlinger"
    val presetDex = "MOD: Speed DexOpt"
    val scriptPlaceholder = t("# Paste custom shell commands here...", "# Tempel perintah shell di sini...")
    val b8 = t("EXECUTE MODULE NOW", "JALANKAN MODUL SEKARANG")
    val learnScriptTitle = "In-App Module Runner"
    val learnScriptBody = t(
        "Blank lines and # comments are stripped, then commands run through Shizuku or root shell.",
        "Baris kosong dan komentar # dihapus, lalu perintah dijalankan lewat Shizuku atau shell root."
    )

    // Terminal tab
    val t9 = "APP MANAGER & SHELL TERMINAL"
    val tagShizuku = "SHIZUKU"
    val dTerminal = t(
        "Manage the selected target app and run raw shell commands through Shizuku.",
        "Kelola aplikasi target terpilih dan jalankan perintah shell langsung lewat Shizuku."
    )
    val appStop = "FORCE STOP"
    val appClearCache = "CLEAR CACHE"
    val appCompile = "SPEED COMPILE"
    val appLaunch = "LAUNCH GAME"
    val cmdPlaceholder = "e.g. dumpsys game"
    val runLabel = "RUN"
    val learnTerminalTitle = "App Manager & Terminal"
    val learnTerminalBody = t(
        "App actions use the currently selected target package. Terminal commands run with the same shell privileges as the engine.",
        "Aksi aplikasi memakai paket target yang sedang dipilih. Perintah terminal berjalan dengan hak shell yang sama seperti mesin."
    )

    // About tab
    val aboutTitle = "DEVELOPER & COMMUNITY"
    val aboutTag = "OFFICIAL"
    val devName = "LIGHT KRUSHER"
    val devRole = t("Android Root & Shizuku Module Creator", "Pembuat Modul Root & Shizuku Android")
    val devVersion = "LIGHT APEX v7.8 • Cyber Neon Edition"
    val aboutDesc = t(
        "Built for competitive FPS players. Uses non-destructive Android ADB/Shizuku settings without touching read-only system partitions.",
        "Dibuat untuk pemain FPS kompetitif. Memakai setelan Android ADB/Shizuku non-destruktif tanpa menyentuh partisi sistem read-only."
    )
    val aboutIcons = t("Brand icons from UIcons by Flaticon.", "Ikon brand dari UIcons by Flaticon.")
    val githubRepo = "GITHUB REPOSITORY"
    val magiskModule = "MAGISK MODULE"
    val telegramGroup = "TELEGRAM GROUP"

    // Update dialog
    val updateTitle = t("UPDATE AVAILABLE", "UPDATE TERSEDIA")
    fun updateMsg(ver: String) = t(
        "New version $ver is available. Download now?",
        "Versi baru $ver tersedia. Unduh sekarang?"
    )
    val updateDownload = t("DOWNLOAD", "UNDUH")
    val updateOpenInstaller = t("OPEN INSTALLER", "BUKA INSTALLER")
    val updateBusy = t("DOWNLOADING...", "MENGUNDUH...")
    val whatsNew = t("WHAT'S NEW", "YANG BARU")
    fun updateWaiting(ver: String) = t(
        "New version available: $ver",
        "Versi baru tersedia: $ver"
    )

    // App picker
    val appPickerTitle = t("SELECT GAME / APP", "PILIH GAME / APP")
    val appSearchPlaceholder = t("Search game or app...", "Cari game atau aplikasi...")
    val customPkgPlaceholder = t("Or type package name...", "Atau ketik nama paket...")
    val setLabel = "SET"
    val loadingApps = t("Loading apps...", "Memuat aplikasi...")
    val noApps = t("No launcher apps found. Type a package name manually.", "Tidak ada aplikasi launcher. Ketik nama paket manual.")
    val gameBadge = "GAME"
    val invalidPkg = t("ERR: Invalid package name.", "ERR: Nama paket tidak valid.")

    // Log dialog
    val logTitle = "LIVE COMMAND LOG"
    val logCopied = t("Log copied to clipboard.", "Log disalin ke clipboard.")
    val logCleared = "[LOG CLEARED] Ready."
    val busyWait = t("Another action is still running...", "Aksi lain masih berjalan...")

    // APEX Tuner (Category 1)
    val navTuner = "TUNER"
    val subTunerGame = "GAME MODE"
    val subTunerDriver = "DRIVER"
    val subTunerPower = "POWER"
    val subTunerSf = "SF / HWUI"
    val subTunerRoot = "ROOT GPU"
    val tTuner = t("APEX TUNER • CATEGORY 1", "APEX TUNER • KATEGORI 1")
    val tagTuner = t("60 FUNCTIONS", "60 FUNGSI")
    val dTuner = t(
        "Deep Game Mode, GPU driver, power policy, SurfaceFlinger/HWUI and root-only hardware tuning for the selected target game.",
        "Tuning mendalam Game Mode, driver GPU, kebijakan daya, SurfaceFlinger/HWUI, dan hardware khusus root untuk game target."
    )
    val tunerTargetLabel = t("ACTIVE TARGET GAME", "GAME TARGET AKTIF")
    val tunerRootOn = t("ROOT ACTIVE", "ROOT AKTIF")
    val tunerRootOff = t("ROOT LOCKED", "ROOT TERKUNCI")
    fun tunerActiveCount(n: Int) = t("$n ACTIVE", "$n AKTIF")
    val tunerActiveLabel = t("ACTIVE", "AKTIF")
    val tunerResetAll = t("RESET ALL TUNER", "RESET SEMUA TUNER")
    val tunerResetGroup = t("RESET GROUP", "RESET GRUP")
    val tunerNoActive = t("No active functions to reset.", "Tidak ada fungsi aktif untuk direset.")
    val tunerRootLocked = t(
        "ROOT REQUIRED — root-only functions are locked until root is detected.",
        "BUTUH ROOT — fungsi khusus root terkunci sampai root terdeteksi."
    )
    val tunerRootDenied = t("ERR: This function requires root access.", "ERR: Fungsi ini membutuhkan akses root.")
    val tunerLockedLabel = t("LOCKED • ROOT REQUIRED", "TERKUNCI • BUTUH ROOT")
    val tunerLearnTitle = "APEX Tuner — Category 1"
    val tunerLearnBody = t(
        "Runs 60 registry-driven functions from Master Index Category 1: 50 non-root commands via Shizuku/ADB and 10 root-only hardware props. Root-only functions stay locked until root is detected; active state is saved per target game.",
        "Menjalankan 60 fungsi dari Master Index Kategori 1: 50 perintah non-root lewat Shizuku/ADB dan 10 prop hardware khusus root. Fungsi khusus root terkunci sampai root terdeteksi; status aktif disimpan per game target."
    )
    fun tunerGroupSubtitle(key: String): String = when (key) {
        "game_mode" -> t(
            "Performance, standard, or battery profile for the target game",
            "Profil performa, standar, atau hemat baterai untuk game target"
        )
        "driver" -> t(
            "GPU driver preference, ANGLE bypass, FPS overlay & downscale",
            "Preferensi driver GPU, bypass ANGLE, overlay FPS & downscale"
        )
        "power" -> t(
            "Fixed performance mode, power save flags, background & thermal policy",
            "Mode performa tetap, flag hemat daya, kebijakan latar & thermal"
        )
        "sf_hwui" -> t(
            "SurfaceFlinger, HWUI, Skia, EGL & composition props",
            "Prop SurfaceFlinger, HWUI, Skia, EGL & komposisi"
        )
        else -> t(
            "Root-only GPU, display & hardware acceleration props",
            "Prop GPU, layar & akselerasi hardware khusus root"
        )
    }

    // Info dialog
    val infoTitle = t("Info", "Info")
}
