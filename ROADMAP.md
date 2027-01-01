# LIGHT APEX Roadmap & Feature Ideas

Current status: **v7.8** — core performance features, update pipeline (GitHub release check, in-app
APK download, local notifications, FCM push, automatic release push, and changelog in the update
dialog), APEX Tuner Category 1, Quick Settings Tile "APEX BOOST" + home screen shortcuts, Apply &
Verify + crash-safe Restore Guard, and Ping & Jitter Test are complete.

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

## GitHub research findings (candidates not yet implemented)

### 5. Crosshair Aim Overlay
- Customizable center-screen crosshair (shape, color, gap, opacity, size) drawn only over the
  selected target game through `SYSTEM_ALERT_WINDOW`.
- Different from the system `game_overlay` downscale/FPS config: the app has no overlay drawing yet.
- Sources: Benimaru Tool, Crosshair Overlay.

### 6. Gyro & Touch Input Lab
- Measure real gyroscope update rate and jitter via `SensorManager`, reset sensors, and test touch
  sampling rate with `MotionEvent` historical samples; shows whether aim/input delay comes from the
  hardware or the game.
- No root/Shizuku required; fits the SENSI tab.
- Sources: Benimaru Tool (Fix Gyro Delay), Android-Touch-Sample-Rate-Tester.

### 7. Bufferbloat & Loaded-Latency Test
- Complements Ping & Jitter (idle TCP probes) by measuring latency spikes while download/upload
  saturate the link, plus throughput and a Before-vs-After War Net comparison.
- Fits the War Net tab.
- Source: zhayyn/juru-speedtest.

### 8. Network Signal Inspector
- Read cell signal (RSRP/SINR, band, 4G/5G type, multi-SIM) and Wi-Fi link info (RSSI, link speed,
  band/frequency) from system APIs to separate bad signal from bad network.
- No telemetry code exists in the app yet; requires radio/location-related runtime permissions.
- Source: lwh0630/SignalScope.

### 9. Freeze List (App Suspender)
- Persistent freeze for resource-hungry background apps via `pm disable-user` / `pm suspend` through
  Shizuku (greyed icon, data kept, stays frozen), batch freeze/unfreeze, optional auto-unfreeze after
  a match.
- Different from App Manager (one-shot Stop/Clear/Compile/Launch) and Memory Killer (one-shot
  force-stop).
- Sources: 1537678520/amber, Samantha-fd/Freezer.

### 10. Shizuku Health Guard
- Watchdog for the Shizuku binder: notify when Shizuku dies, one-tap open Shizuku, auto re-request
  permission, optional auto re-apply of the last profile when the binder returns.
- The app currently only reacts to `onBinderReceived` without a health notification.
- Sources: GfxGamerLab/Shizuku Plus (Auto-Heal Neural Watchdog), TinyKit.

### Bonus upgrade (not a new feature): Automatic Speed Compile
- App Manager already has manual Speed Compile (`pm compile -m speed`); upgrade to queue
  `speed-profile` for selected games, recompile when the game APK updates, run only while
  idle/charging, and support rollback with `--reset`.
- Sources: k45sle/android-tv-speed-compiler, Benimaru Tool.

### Reserve ideas (lightly researched, not detailed yet)
- **Battery bypass / charge cap** while gaming to cut charging heat and battery wear (root/OEM
  dependent; sources: d4rken-org/amply, shelt33r/FluxCharge).
- **Match firewall**: block non-game apps' network during a match to free bandwidth (VPN service
  based; source: RAN-GAN/app-throttler).
- **Gaming Auto-DND**: suppress notifications/heads-up while a game session is active.
- **Touch sampling rate boost** as a root-only addition in the Tuner root group.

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
