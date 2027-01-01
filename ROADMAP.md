# LIGHT APEX Roadmap & Feature Ideas

Current status: **v7.8** — core performance features, update pipeline (GitHub release check, in-app
APK download, local notifications, FCM push, automatic release push, and changelog in the update
dialog), APEX Tuner Category 1, Quick Settings Tile "APEX BOOST" + home screen shortcuts, Apply &
Verify + crash-safe Restore Guard, and Ping & Jitter Test are complete.

## v7.9 (built privately, awaiting user test — not released yet)
- **Crosshair Aim Overlay** — SENSI card; shape (cross/dot/circle/X), color presets, center gap,
  size, opacity, target-game-only via Usage Access; specialUse foreground overlay service.
- **Gyro & Touch Input Lab** — SENSI card; 3s gyro update-rate/jitter measurement and a touch pad
  counting MotionEvent historical samples.
- **Bufferbloat & Loaded-Latency Test** — TOOLS › NETWORK; idle/loaded latency, throughput, added
  latency and grade A+..F.
- **Network Signal Inspector** — TOOLS › NETWORK; Wi-Fi SSID/RSSI/link/band and cell carrier/type/
  signal level/dBm with runtime permission request.
- **Match Firewall** — TOOLS › NETWORK; VpnService black-holes all apps except target game + APEX.
- **TOOLS › AUTO tab** — Permissions & Access, Gaming Auto-DND, Per-game Auto Profiles, Freeze List
  (with auto-unfreeze after match), Auto Speed Compile (JobScheduler charging+idle), Config Export/
  Import (JSON via SAF), and Shizuku Health Guard (dead-binder notification + optional re-apply).
- **Battery Care Charge Limit [ROOT]** — SYSTEM › THERMAL card; root sysfs charge_control_end_threshold
  60–100%, locked with clear notice on non-root.
- **Touch Sampling Boost [ROOT]** — Tuner function #61 in ROOT GPU & HARDWARE (61 total: 50 non-root
  + 11 root).

## Implemented
- **Apply & Verify + Crash-Safe Restore Guard** — every settings/prop write is read back and reported
  as applied & verified or no effect; original values are snapshotted first, interrupted applies are
  auto-restored on next launch, boot restore runs when shell is ready, and a persistent RESTORE ALL
  notification action plus RESTORE DEFAULT SYSTEM roll back to stock.
- **Ping & Jitter Test (War Net)** — TCP latency diagnostic in TOOLS › NETWORK with Cloudflare/Google/
  Quad9 presets or custom host:port, 16 probes with live progress, min/avg/max latency, jitter,
  packet loss, and a quality verdict; works without root or Shizuku.
- **Quick Settings Tile "APEX BOOST" + home screen shortcuts** — tile applies the saved profile
  via Shizuku/root; Battery/Balance/Maximum dynamic and pinned shortcuts; Android 13+ add-tile
  prompt; profile sync on resume.
- **Master Index Category 1: Game Mode, Driver Grafis & Overlay FPS (60 functions)** — TUNER tab with 5 groups,
  per-function apply/reset, per-game active state, Reset Group, Reset All, and automatic root
  detection locking the 10 `[ROOT]` functions on non-root devices.

## Product focus
- **Gaming performance first.** LIGHT APEX is a gaming performance app, not a general daily-life app.
- Daily-life features are only worth adding when they directly support gaming
  (battery health, network diagnostics, scheduled maintenance).
- Avoid generic utilities (notes, reminders, etc.) that dilute the product focus.

## Next feature candidates (priority order)

### 1. ~~Quick Settings Tile "APEX BOOST" + home screen shortcuts~~ (Implemented in v7.7)
- Apply a saved profile / refresh-rate lock directly from the notification panel.
- Add home screen shortcuts for profiles (Battery / Balance / Maximum).
- Smallest scope, high daily usefulness.
- Needs: `TileService`, profile persistence, shortcut intents.

### 2. ~~Ping & Jitter Test (War Net tab)~~ (Implemented in v7.8)
- Measure latency and jitter to game server endpoints.
- Show average / min / max latency, jitter, and a simple connection-quality verdict.
- Complements the existing Anti-Lag War Net boost.
- Needs: ICMP/TCP probe via shell or a public latency endpoint, simple UI.

### 3. Per-game Auto Profiles
- Save settings per game package and auto-apply them when the game launches.
- Biggest scope; requires foreground app detection via Shizuku / usage stats and a background service.
- High value for users who switch between multiple games.

### 4. Config Export / Import
- Back up and restore profiles and settings as a JSON file.
- Useful before reinstalling or switching devices.

## GitHub research findings (audited against v7.8 source)

### Truly new (verified absent from v7.8 source)

#### 5. Crosshair Aim Overlay
- Customizable center-screen crosshair (shape, color, gap, opacity, size) drawn only over the
  selected target game through `SYSTEM_ALERT_WINDOW`.
- Different from the system `game_overlay` downscale/FPS config and `show_touches` feedback: the app
  has no overlay drawing yet.
- Sources: Benimaru Tool, Crosshair Overlay.

#### 6. Gyro & Touch Input Lab
- Measure real gyroscope update rate and jitter via `SensorManager`, reset sensors, and test touch
  sampling rate with `MotionEvent` historical samples; shows whether aim/input delay comes from the
  hardware or the game.
- No root/Shizuku required; fits the SENSI tab.
- Sources: Benimaru Tool (Fix Gyro Delay), Android-Touch-Sample-Rate-Tester.

#### 7. Bufferbloat & Loaded-Latency Test
- Complements Ping & Jitter (idle TCP probes) by measuring latency spikes while download/upload
  saturate the link, plus throughput and a Before-vs-After War Net comparison.
- Fits the War Net tab.
- Source: zhayyn/juru-speedtest.

#### 8. Network Signal Inspector
- Read cell signal (RSRP/SINR, band, 4G/5G type, multi-SIM) and Wi-Fi link info (RSSI, link speed,
  band/frequency) from system APIs to separate bad signal from bad network.
- No telemetry code exists in the app yet; requires radio/location-related runtime permissions.
- Source: lwh0630/SignalScope.

#### 9. Config Export / Import
- Already listed above as item 4; still unimplemented.

#### 10. Per-game Auto Profiles
- Already listed above as item 3; manual profile selection per target game exists, auto-apply on
  launch does not.

### Overlaps / upgrades (NOT new features)

- **Freeze List** — overlaps existing Tuner `Enable Cached Apps Freezer`, Cache `KILL BACKGROUND
  APPS (am kill-all)`, and App Manager `FORCE STOP`. A dedicated persistent `pm disable-user` /
  `pm suspend` list would be an extension, not a new category.
- **Shizuku Health Guard** — overlaps the header Shizuku badge, `requestShizuku()`, MainActivity
  binder listener, and Restore Guard auto-recovery on binder ready. A dead-binder notification would
  be an enhancement only.
- **Automatic Speed Compile** — manual `SPEED COMPILE` already exists in App Manager and the Script
  tab preset `MOD: Speed DexOpt` (`pm compile -m speed`, `cmd package compile`, `bg-dexopt-job`).
  Only auto-queue after APK updates, `speed-profile`, idle scheduling, and `--reset` are new.
- **Touch sampling rate boost** — Tuner already has `HWC Touch Boost` (`debug.egl.hwc.touch_boost`)
  and SENSI already covers pointer speed, tap/multi/long timeout, touch slop, and show-touches.
  A real sampling-rate boost needs root/sysfs and is device-specific; it cannot run through
  Shizuku on a non-root device.

### Reserve ideas (lightly researched, not detailed yet)
- **Battery bypass / charge cap** while gaming to cut charging heat and battery wear (root/OEM
  dependent; sources: d4rken-org/amply, shelt33r/FluxCharge).
- **Match firewall**: block non-game apps' network during a match to free bandwidth (VPN service
  based; source: RAN-GAN/app-throttler).
- **Gaming Auto-DND**: suppress notifications/heads-up while a game session is active.

## Backlog / other gaming ideas
- FPS + temperature HUD overlay or persistent notification.
- Battery / thermal history graphs.
- Scheduled maintenance (trim cache / kill background apps on screen off or on a schedule).
- Benchmark mode with before/after performance stats.
- Quick toggles for animation scale and window blur.
- Sensi preset sharing (export/import preset codes).

## Release rules
- Release descriptions must stay in **English** and always include the complete cumulative feature list.
- Never remove existing feature bullets. Add new features to `What's New` and `Full Feature List`.
- Keep `<!-- CHANGELOG_START -->` / `<!-- CHANGELOG_END -->` in release bodies for the FCM changelog.
- See `AGENTS.md` for the full release policy.
