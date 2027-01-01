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
    val subAutomation = "AUTO"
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
    val devVersion = "LIGHT APEX v7.9 • Cyber Neon Edition"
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
    val tagTuner = t("61 FUNCTIONS", "61 FUNGSI")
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
        "Runs 61 registry-driven functions from Master Index Category 1: 50 non-root commands via Shizuku/ADB and 11 root-only hardware functions including Touch Sampling Boost. Root-only functions stay locked until root is detected; active state is saved per target game.",
        "Menjalankan 61 fungsi dari Master Index Kategori 1: 50 perintah non-root lewat Shizuku/ADB dan 11 fungsi hardware khusus root termasuk Touch Sampling Boost. Fungsi khusus root terkunci sampai root terdeteksi; status aktif disimpan per game target."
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
            "Root-only GPU, display, hardware acceleration & touch sampling",
            "Prop GPU, layar, akselerasi hardware & touch sampling khusus root"
        )
    }

    // Crosshair Aim Overlay (v7.9)
    val tCrosshair = t("CROSSHAIR AIM OVERLAY", "CROSSHAIR AIM OVERLAY")
    val tagCrosshair = "OVERLAY"
    val dCrosshair = t(
        "Draw a customizable crosshair at the center of the screen over your target game only. Needs overlay permission; target-only mode uses Usage Access.",
        "Gambar crosshair yang bisa diatur di tengah layar khusus di atas game target. Butuh izin overlay; mode khusus target memakai Usage Access."
    )
    val crosshairStart = t("START CROSSHAIR", "AKTIFKAN CROSSHAIR")
    val crosshairStop = t("STOP CROSSHAIR", "MATIKAN CROSSHAIR")
    val crosshairOn = t("ACTIVE", "AKTIF")
    val crosshairOff = t("INACTIVE", "MATI")
    val crosshairPermNeeded = t(
        "Overlay permission is required to draw the crosshair.",
        "Izin overlay diperlukan untuk menggambar crosshair."
    )
    val crosshairGrant = t("GRANT OVERLAY PERMISSION", "BERI IZIN OVERLAY")
    val crosshairShapeLabel = t("Shape", "Bentuk")
    val crosshairShapeCross = "CROSS"
    val crosshairShapeDot = "DOT"
    val crosshairShapeCircle = "CIRCLE"
    val crosshairShapeX = "X"
    val crosshairColorLabel = t("Color", "Warna")
    val crosshairGapLabel = t("Center Gap", "Jarak Tengah")
    val crosshairSizeLabel = t("Size", "Ukuran")
    val crosshairOpacityLabel = t("Opacity", "Opasitas")
    val crosshairTargetOnlyTitle = t("Target Game Only", "Hanya Game Target")
    val crosshairTargetOnlySub = t(
        "Hide crosshair on other apps (needs Usage Access)",
        "Sembunyikan crosshair di aplikasi lain (butuh Usage Access)"
    )
    val crosshairUsageHint = t(
        "Grant Usage Access so the crosshair only shows on the target game.",
        "Beri Usage Access agar crosshair hanya tampil di game target."
    )
    val crosshairStarted = t("Crosshair overlay active.", "Overlay crosshair aktif.")
    val crosshairStopped = t("Crosshair overlay stopped.", "Overlay crosshair dimatikan.")
    val learnCrosshairTitle = "Crosshair Aim Overlay"
    val learnCrosshairBody = t(
        "A foreground service draws a native overlay crosshair (cross, dot, circle or X) with adjustable center gap, size, color and opacity. When Target Game Only is enabled, the overlay checks the foreground app through Usage Access and hides itself outside the selected game.",
        "Foreground service menggambar crosshair overlay native (cross, dot, circle atau X) dengan jarak tengah, ukuran, warna dan opasitas yang bisa diatur. Saat Hanya Game Target aktif, overlay mengecek aplikasi di depan via Usage Access dan menyembunyikan diri di luar game terpilih."
    )

    // Gyro & Touch Input Lab (v7.9)
    val tInputLab = t("GYRO & TOUCH INPUT LAB", "LAB INPUT GYRO & SENTUH")
    val tagInputLab = t("HARDWARE TEST", "TES HARDWARE")
    val dInputLab = t(
        "Measure real gyroscope update rate and jitter, plus a touch pad that counts MotionEvent samples to estimate your touch sampling rate. No root required.",
        "Ukur laju update dan jitter giroskop nyata, plus pad sentuh yang menghitung sampel MotionEvent untuk memperkirakan touch sampling rate. Tanpa root."
    )
    val gyroTest = t("TEST GYRO (3s)", "TES GYRO (3 dtk)")
    val gyroRunning = t("Measuring gyro samples...", "Mengukur sampel gyro...")
    val gyroUnavailable = t("Gyroscope sensor not available on this device.", "Sensor giroskop tidak tersedia di perangkat ini.")
    val gyroReset = t("RESET", "RESET")
    val gyroSamplesLabel = t("Samples", "Sampel")
    val gyroRateLabel = t("Update Rate", "Laju Update")
    val gyroJitterLabel = "Jitter"
    val touchPadTitle = t("Touch Sampling Test Pad", "Pad Tes Sampling Sentuh")
    val touchPadHint = t(
        "Hold and drag your finger here to measure touch rate",
        "Tahan dan geser jari di sini untuk mengukur laju sentuh"
    )
    val touchHzLabel = t("Touch Rate", "Laju Sentuh")
    val touchSamplesLabel = t("Samples", "Sampel")
    val touchReset = t("RESET PAD", "RESET PAD")
    val learnInputTitle = "Gyro & Touch Input Lab"
    val learnInputBody = t(
        "The gyro test registers TYPE_GYROSCOPE at SENSOR_DELAY_FASTEST for 3 seconds, then computes the average update rate and timing jitter from sensor timestamps. The touch pad uses MotionEvent historical samples to estimate how often your touch panel reports movement.",
        "Tes giroskop mendaftarkan TYPE_GYROSCOPE pada SENSOR_DELAY_FASTEST selama 3 detik, lalu menghitung laju update rata-rata dan jitter timing dari timestamp sensor. Pad sentuh memakai sampel historis MotionEvent untuk memperkirakan seberapa sering panel sentuh melapor."
    )

    // Bufferbloat & Loaded-Latency Test (v7.9)
    val tBufferbloat = t("BUFFERBLOAT & LOADED LATENCY", "BUFFERBLOAT & LATENSI SAAT BEBAN")
    val tagBufferbloat = t("LATENCY LAB", "LAB LATENSI")
    val dBufferbloat = t(
        "Measure idle latency, then latency while download and upload are saturated, plus throughput and a bufferbloat grade. Works without root.",
        "Ukur latensi idle, lalu latensi saat unduhan dan unggahan penuh, plus throughput dan nilai bufferbloat. Tanpa root."
    )
    val bbStart = t("RUN BUFFERBLOAT TEST", "JALANKAN TES BUFFERBLOAT")
    val bbStop = t("STOP TEST", "HENTIKAN TES")
    fun bbStage(stage: String) = t("Stage: $stage", "Tahap: $stage")
    val bbIdle = t("Idle Latency", "Latensi Idle")
    val bbDownLoaded = t("Loaded ↓ Latency", "Latensi Saat ↓")
    val bbUpLoaded = t("Loaded ↑ Latency", "Latensi Saat ↑")
    val bbDownSpeed = t("Download", "Unduh")
    val bbUpSpeed = t("Upload", "Unggah")
    val bbAdded = t("Added Latency", "Tambahan Latensi")
    val bbGrade = "Bufferbloat Grade"
    val bbCancelled = t("Bufferbloat test cancelled.", "Tes bufferbloat dihentikan.")
    val learnBufferbloatTitle = "Bufferbloat & Loaded-Latency Test"
    val learnBufferbloatBody = t(
        "Runs 8 idle TCP probes to 1.1.1.1:443, then repeats probes while downloading from and uploading to Cloudflare's speed endpoints. Compares loaded latency to idle and grades the added delay from A+ (≤5 ms) to F (>200 ms).",
        "Menjalankan 8 probe TCP idle ke 1.1.1.1:443, lalu mengulang probe sambil mengunduh dan mengunggah ke endpoint kecepatan Cloudflare. Membandingkan latensi berbeban dengan idle dan menilai tambahan delay dari A+ (≤5 ms) sampai F (>200 ms)."
    )

    // Network Signal Inspector (v7.9)
    val tSignal = t("NETWORK SIGNAL INSPECTOR", "INSPEKTUR SINYAL JARINGAN")
    val tagSignal = "RADIO"
    val dSignal = t(
        "Inspect current connection type, carrier, mobile network type, signal dBm/level, and Wi-Fi SSID, RSSI, link speed and band.",
        "Periksa tipe koneksi aktif, operator, tipe jaringan seluler, sinyal dBm/level, serta Wi-Fi SSID, RSSI, kecepatan link dan band."
    )
    val sigRefresh = t("REFRESH SIGNAL", "SEGARKAN SINYAL")
    val sigGrant = t("GRANT PERMISSIONS", "BERI IZIN")
    val sigConnection = t("Connection", "Koneksi")
    val sigCarrier = t("Carrier", "Operator")
    val sigNetworkType = t("Network Type", "Tipe Jaringan")
    val sigSignalDbm = t("Signal", "Sinyal")
    val sigSignalLevel = t("Level", "Level")
    val sigWifiSsid = "Wi-Fi SSID"
    val sigWifiRssi = "Wi-Fi RSSI"
    val sigWifiLink = t("Link Speed", "Kecepatan Link")
    val sigWifiBand = t("Band / Freq", "Band / Frekuensi")
    val signalLoadingText = t("Reading radio info...", "Membaca info radio...")
    val learnSignalTitle = "Network Signal Inspector"
    val learnSignalBody = t(
        "Reads ConnectivityManager transport, TelephonyManager network type, signal strength and WifiManager connection info. Location and Phone permissions unlock full Wi-Fi SSID and cell metrics on modern Android.",
        "Membaca transport ConnectivityManager, tipe jaringan TelephonyManager, kekuatan sinyal dan info koneksi WifiManager. Izin Lokasi dan Telepon membuka SSID Wi-Fi dan metrik seluler penuh di Android modern."
    )

    // Match Firewall (v7.9)
    val tFirewall = t("MATCH FIREWALL", "FIREWALL MATCH")
    val tagFirewall = "VPN"
    val dFirewall = t(
        "While your match runs, route every other app's traffic into a local black-hole VPN so only the target game and LIGHT APEX keep network access.",
        "Saat match berjalan, arahkan trafik semua aplikasi lain ke VPN black-hole lokal sehingga hanya game target dan LIGHT APEX yang punya akses jaringan."
    )
    val fwStart = t("START MATCH FIREWALL", "AKTIFKAN FIREWALL MATCH")
    val fwStop = t("STOP FIREWALL", "MATIKAN FIREWALL")
    val fwActive = t("ACTIVE — other apps blocked", "AKTIF — aplikasi lain diblokir")
    val fwInactive = t("INACTIVE", "MATI")
    val fwWarning = t(
        "Uses Android's local VPN slot. Only the target game and LIGHT APEX keep network access; all other apps are blocked until you stop it.",
        "Memakai slot VPN lokal Android. Hanya game target dan LIGHT APEX yang punya akses jaringan; aplikasi lain diblokir sampai kamu mematikannya."
    )
    val fwDenied = t("VPN permission denied.", "Izin VPN ditolak.")
    val fwStarted = t("Match Firewall active. Other apps are now blocked.", "Firewall Match aktif. Aplikasi lain diblokir.")
    val fwFailed = t("Could not start Match Firewall.", "Gagal mengaktifkan Firewall Match.")
    val fwStopped = t("Match Firewall stopped.", "Firewall Match dimatikan.")
    val learnFirewallTitle = "Match Firewall"
    val learnFirewallBody = t(
        "A local VpnService claims all IPv4/IPv6 routes while excluding the selected game package and LIGHT APEX via addDisallowedApplication. Packets from every other app enter the tunnel and are discarded, freeing bandwidth for the match. Stop it to restore normal network access.",
        "VpnService lokal mengambil semua rute IPv4/IPv6 sambil mengecualikan paket game terpilih dan LIGHT APEX lewat addDisallowedApplication. Paket dari aplikasi lain masuk terowongan dan dibuang, membebaskan bandwidth untuk match. Matikan untuk mengembalikan akses jaringan normal."
    )

    // Game Automation & Guard (v7.9)
    val tAuto = t("GAME AUTOMATION & GUARD", "OTOMASI GAME & PENJAGA")
    val tagAuto = "AUTO"
    val dAuto = t(
        "Automate match-time behavior: Auto-DND, per-game profiles, freeze list, idle speed-profile compile, config backup and Shizuku health watchdog.",
        "Otomatiskan perilaku saat match: Auto-DND, profil per-game, daftar beku, kompilasi speed-profile idle, backup config dan penjaga kesehatan Shizuku."
    )
    val permTitle = t("PERMISSIONS & ACCESS", "IZIN & AKSES")
    val tagPermissions = "ACCESS"
    val permDesc = t(
        "Grant the access this automation needs. Status refreshes automatically when you return to the app.",
        "Beri akses yang dibutuhkan otomasi ini. Status diperbarui otomatis saat kamu kembali ke aplikasi."
    )
    val tagGuard = "GUARD"
    val lastCompileLabel = t("Last Compile", "Kompilasi Terakhir")
    val lastCompileTarget = t("Target", "Target")
    val permOverlay = t("Overlay Permission", "Izin Overlay")
    val permUsage = t("Usage Access", "Akses Penggunaan")
    val permDnd = t("DND Policy Access", "Akses Kebijakan DND")
    val permGranted = t("GRANTED", "DIBERI")
    val permNotGranted = t("NOT GRANTED", "BELUM")
    val grantLabel = t("GRANT", "BERI")
    val autoDndTitle = t("Gaming Auto-DND", "Auto-DND Saat Gaming")
    val autoDndSub = t(
        "Turn on Do Not Disturb while the target game is in the foreground and restore it when you leave.",
        "Aktifkan Jangan Ganggu saat game target di depan dan kembalikan setelah keluar."
    )
    val autoDndHint = t(
        "Needs DND Policy Access or active Shizuku.",
        "Butuh Akses Kebijakan DND atau Shizuku aktif."
    )
    val perGameTitle = t("PER-GAME AUTO PROFILES", "PROFIL OTOMATIS PER-GAME")
    val perGameDesc = t(
        "Save the current FPS, render scale, AA, animation and blur settings for the selected game, then auto-apply whenever that game opens.",
        "Simpan setelan FPS, skala render, AA, animasi dan blur saat ini untuk game terpilih, lalu terapkan otomatis setiap game itu dibuka."
    )
    fun perGameSavedCount(n: Int) = t("$n game profiles saved", "$n profil game tersimpan")
    val perGameSave = t("SAVE CURRENT PROFILE", "SIMPAN PROFIL SEKARANG")
    val perGameRemove = t("REMOVE SAVED PROFILE", "HAPUS PROFIL TERSIMPAN")
    fun perGameSaved(name: String) = t("Saved profile for $name", "Profil untuk $name tersimpan")
    fun perGameRemoved(name: String) = t("Removed profile for $name", "Profil untuk $name dihapus")
    val perGameHas = t("Saved for this game", "Tersimpan untuk game ini")
    val perGameNone = t("No saved profile for this game", "Belum ada profil untuk game ini")
    val autoProfilesTitle = t("Auto-Apply Saved Profiles", "Terapkan Profil Tersimpan Otomatis")
    val autoProfilesSub = t(
        "Watch foreground games via Usage Access and apply their saved profile",
        "Pantau game di depan via Usage Access dan terapkan profil tersimpannya"
    )
    val freezeTitle = t("FREEZE LIST", "DAFTAR BEKU")
    val freezeDesc = t(
        "Freeze the selected target app (pm disable-user) without losing data. Shizuku or root required.",
        "Bekukan aplikasi target terpilih (pm disable-user) tanpa menghapus data. Butuh Shizuku atau root."
    )
    val freezeTarget = t("FREEZE TARGET APP", "BEKUKAN GAME TARGET")
    val freezeUnfreezeAll = t("UNFREEZE ALL", "CAIRKAN SEMUA")
    val unfreezeLabel = t("UNFREEZE", "CAIRKAN")
    val freezeEmpty = t("No frozen apps.", "Tidak ada aplikasi dibekukan.")
    val freezeAutoTitle = t("Auto-Unfreeze After Match", "Cairkan Otomatis Setelah Match")
    val freezeAutoSub = t(
        "Unfreeze the list when you leave the target game",
        "Cairkan daftar saat keluar dari game target"
    )
    val compileTitle = t("AUTO SPEED COMPILE", "KOMPILASI CEPAT OTOMATIS")
    val compileDesc = t(
        "Schedule speed-profile compilation while charging and idle (JobScheduler), and recompile after the game updates.",
        "Jadwalkan kompilasi speed-profile saat cas dan idle (JobScheduler), dan kompilasi ulang setelah game update."
    )
    val compileAutoTitle = t("Auto-Compile on Charge & Idle", "Kompilasi Otomatis Saat Cas & Idle")
    val compileAutoSub = t(
        "Periodic speed-profile job (every 6 hours, charging + idle)",
        "Job speed-profile berkala (tiap 6 jam, cas + idle)"
    )
    val compileRunNow = t("RUN SPEED-PROFILE NOW", "JALANKAN SPEED-PROFILE SEKARANG")
    val compileReset = t("RESET COMPILE", "RESET KOMPILASI")
    val compileNone = t("No compile recorded yet", "Belum ada kompilasi tercatat")
    val compileScheduled = t("Auto speed compile scheduled.", "Kompilasi cepat otomatis dijadwalkan.")
    val compileCancelled = t("Auto speed compile disabled.", "Kompilasi cepat otomatis dimatikan.")
    val configTitle = t("CONFIG EXPORT / IMPORT", "EKSPOR / IMPOR KONFIGURASI")
    val configDesc = t(
        "Back up all profiles, per-game profiles, tuner marks, freeze list and settings to a JSON file, or restore from a previous backup.",
        "Backup semua profil, profil per-game, tanda tuner, daftar beku dan setelan ke file JSON, atau pulihkan dari backup sebelumnya."
    )
    val configExport = t("EXPORT JSON", "EKSPOR JSON")
    val configImport = t("IMPORT JSON", "IMPOR JSON")
    val configExported = t("Config exported.", "Konfigurasi diekspor.")
    val configExportFailed = t("Export failed.", "Ekspor gagal.")
    val healthTitle = t("SHIZUKU HEALTH GUARD", "PENJAGA KESEHATAN SHIZUKU")
    val healthDesc = t(
        "Background watchdog that warns when Shizuku stops and can re-apply your last profile when it comes back.",
        "Watchdog latar yang memberi peringatan saat Shizuku mati dan bisa menerapkan ulang profil terakhir saat kembali."
    )
    val healthGuardTitle = t("Shizuku Watchdog", "Watchdog Shizuku")
    val healthGuardSub = t("Notify when Shizuku stops unexpectedly", "Beri notifikasi saat Shizuku mati mendadak")
    val healthReapplyTitle = t("Re-apply Profile on Recovery", "Terapkan Ulang Profil Saat Pulih")
    val healthReapplySub = t("Apply the saved profile once Shizuku is back", "Terapkan profil tersimpan setelah Shizuku kembali")
    val healthOpenShizuku = t("OPEN SHIZUKU", "BUKA SHIZUKU")
    val shizukuNotInstalled = t("Shizuku app is not installed.", "Aplikasi Shizuku tidak terpasang.")
    val learnAutoTitle = "Game Automation & Guard"
    val learnAutoBody = t(
        "One foreground guard service watches the foreground app via Usage Access and handles Auto-DND, saved per-game profiles and optional auto-unfreeze after a match. The Shizuku watchdog polls the binder, posts a high-priority notification with OPEN SHIZUKU / OPEN APEX actions when it stops, and re-applies your saved profile when it recovers. Auto compile uses JobScheduler (charging + idle, every 6 hours). Config export/import stores JSON through the system file picker.",
        "Satu foreground service penjaga memantau aplikasi di depan via Usage Access dan menangani Auto-DND, profil per-game tersimpan dan opsi cair otomatis setelah match. Watchdog Shizuku mem-poll binder, mengirim notifikasi prioritas tinggi dengan aksi BUKA SHIZUKU / BUKA APEX saat mati, dan menerapkan ulang profil tersimpan saat pulih. Kompilasi otomatis memakai JobScheduler (cas + idle, tiap 6 jam). Ekspor/impor config menyimpan JSON lewat pemilih file sistem."
    )

    // Battery Care Charge Limit (v7.9, root-only)
    val tBatteryCare = t("BATTERY CARE CHARGE LIMIT", "BATAS CAS BATERAI")
    val tagBatteryCare = "ROOT • BATTERY"
    val dBatteryCare = t(
        "Limit charging to reduce heat and battery wear during long gaming sessions. Root-only sysfs write.",
        "Batasi pengisian untuk mengurangi panas dan keausan baterai saat sesi gaming panjang. Penulisan sysfs khusus root."
    )
    val batteryLimitLabel = t("Charge Limit", "Batas Cas")
    val batteryApply = t("APPLY CHARGE LIMIT", "TERAPKAN BATAS CAS")
    val batteryRestore = t("RESTORE 100%", "KEMBALIKAN 100%")
    val batteryRootLocked = t(
        "ROOT REQUIRED — charge limit is locked until root is detected.",
        "BUTUH ROOT — batas cas terkunci sampai root terdeteksi."
    )
    val learnBatteryTitle = "Battery Care Charge Limit"
    val learnBatteryBody = t(
        "Writes the standard charge_control_end_threshold sysfs node (60–100%) through root. The node is device/OEM dependent; if it is missing LIGHT APEX reports a warning instead of guessing. Non-root devices keep this feature locked.",
        "Menulis node sysfs standar charge_control_end_threshold (60–100%) lewat root. Node tergantung perangkat/OEM; jika tidak ada, LIGHT APEX melaporkan peringatan daripada menebak. Perangkat non-root tetap mengunci fitur ini."
    )

    // Info dialog
    val infoTitle = t("Info", "Info")
}
