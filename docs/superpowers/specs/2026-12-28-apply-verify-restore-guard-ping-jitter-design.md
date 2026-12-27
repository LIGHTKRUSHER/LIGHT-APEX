# Apply & Verify + Restore Guard and Ping & Jitter Test — Design (v7.8)

## Intent
Make LIGHT APEX trustworthy and measurable: every tweak reports what the device actually accepted
and can always be rolled back, while War Net gains a real latency/jitter diagnostic.

## Scope

### 1. Apply & Verify + Crash-Safe Restore Guard
- `ApexTx` parses every command batch for `settings put/delete` and `setprop` writes, snapshots the
  original value before executing (first-write-wins, stored as JSON in `light_apex_snapshot_v1`),
  runs the batch, then reads each written key back (`settings get` / `getprop`) and compares it
  against the intended value.
- Result format (logged and toasted): `OK [LABEL]: x/y settings applied & verified.` or
  `WARN [LABEL]: z of y settings had no effect.` with per-key `[VERIFY OK]` / `[VERIFY FAIL]`
  lines. Non-settings commands (e.g. `cmd game mode`, `cmd power ...`) report `Command sent.` when
  there is no read-back target, never "verified".
- Snapshot tracks the target package for per-game resets. `restoreAll` resets power/thermal/game
  overlay flags, restores every snapshotted setting/prop to its original value (delete when it was
  unset), verifies read-back, clears the snapshot + tuner active marks on full success, and keeps
  the snapshot on failures for retry.
- Crash safety: snapshot is marked `pending` before commands run and cleared after verification. On
  next launch (or when Shizuku becomes ready) a still-pending snapshot is auto-restored as an
  interrupted apply. On `BOOT_COMPLETED`, an existing snapshot is auto-restored if the shell is
  ready, otherwise the restore notification is re-posted.
- Restore Guard notification (`apex_restore_guard`, low-importance ongoing, shown while a snapshot
  exists and notifications are permitted) has a persistent **RESTORE ALL** action broadcast handled
  by `ApexRestoreReceiver`.
- Engine screen shows `RESTORE GUARD` count and rollback hint. `RESTORE DEFAULT SYSTEM` uses the
  snapshot restore path.
- Tuner functions only mark active when the apply result headline starts with `OK`; tile shows
  `CHECK LOG` on `WARN` and `CHECK SHIZUKU` on `ERR`.

### 2. Ping & Jitter Test (War Net tab)
- `ApexPing` resolves the host once, then runs 16 TCP connect probes (timeout 2000 ms, 120 ms
  spacing) on `Dispatchers.IO`; no root or Shizuku required.
- Presets: Cloudflare `1.1.1.1:443`, Google `8.8.8.8:443`, Quad9 `9.9.9.9:443`; custom host and
  port fields (remembered in prefs).
- Live determinate progress bar while probing with a Stop button (cancels the coroutine).
- Results: target, average / min / max latency, jitter (mean absolute delta between consecutive
  successful probes), packet loss (received/sent), verdict `EXCELLENT / GOOD / FAIR / POOR /
  UNREACHABLE`, plus a one-line summary in the command log.

## Non-goals
- No raw shell script interception in the Script Runner tab for v7.8.
- No per-game auto profiles, metrics HUD, widget, or benchmark (later releases).
- No ICMP raw sockets (TCP connect only, works without root).

## Files
- New: `ApexTx.kt`, `ApexPing.kt`, `RestoreNotifier.kt`, `ApexRestoreReceiver.kt`.
- Modify: `ApexEngine.kt`, `ApexProfiles.kt`, `ApexBoostTileService.kt`, `ApexViewModel.kt`,
  `MainActivity.kt`, `ApexStrings.kt`, `ui/ApexScreens.kt`, `ui/ApexScreensTools.kt`,
  `AndroidManifest.xml`, `app/build.gradle`, `.github/workflows/release.yml`, `ROADMAP.md`.
