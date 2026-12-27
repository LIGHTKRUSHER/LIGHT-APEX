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
