# Apply & Verify + Restore Guard and Ping & Jitter Test Implementation Plan (v7.8)

**Goal:** Add read-back verification with crash-safe snapshot/rollback for all engine and tuner
writes, plus a TCP ping & jitter diagnostic in War Net, then build and release v7.8.

**Architecture:** `ApexTx` wraps command batches from `ApexEngine`, `ApexViewModel` tuner actions,
and `ApexProfiles`: capture originals -> persist snapshot (`pending=true`) -> execute -> read back
-> report -> `pending=false`. `RestoreNotifier` + `ApexRestoreReceiver` provide the persistent
RESTORE ALL action and boot handling. `ApexPing` performs TCP connect probes on IO; the ViewModel
owns progress/result state exposed to a new card in `NetworkScreen`.

**Tech Stack:** Kotlin, Android SDK 34 (minSdk 26), Jetpack Compose, Shizuku/root shell,
AndroidX Core notifications, `org.json`, standard `java.net.Socket`.

**Spec:** `docs/superpowers/specs/2026-12-28-apply-verify-restore-guard-ping-jitter-design.md`

## Global Constraints
- App version: `versionCode 78`, `versionName "7.8-APEX"`, `CURRENT_VERSION_CODE = 7 * 10000 + 8 * 100`.
- Release descriptions in English; prepend v7.8 bullets to `What's New` and append to
  `Full Feature List`; never remove existing bullets; keep `CHANGELOG_START/END` markers.
- No new external dependencies. No secrets committed.
- Do not claim "verified" for commands without a settings/prop read-back target.

## Review Focus
- Apply when Shizuku/root not ready: returns ERR, applies nothing, shows existing guidance.
- Read-back mismatch: headline WARN + `[VERIFY FAIL]` line; tuner stays inactive.
- Snapshot original unset (null) vs value: restore uses delete vs put and verifies again.
- Snapshot must not overwrite the first captured original on repeated applies.
- Interrupted apply (pending=true) auto-restores on next launch or when Shizuku becomes ready.
- Boot: auto-restore if shell ready; else re-post RESTORE ALL notification.
- RESTORE ALL notification action restores in background and toasts the headline.
- Ping: invalid host/port rejected; unknown host -> ERR message; unreachable gives 100% loss and
  UNREACHABLE verdict; Stop cancels cleanly; no root/Shizuku needed.

---

### Task 1: Apply & Verify / snapshot engine
**Files:** Create `ApexTx.kt`, `RestoreNotifier.kt`, `ApexRestoreReceiver.kt`; Modify `AndroidManifest.xml`.
- [x] Implement command parsing for `settings put/delete` and `setprop`, snapshot capture
  (first-write-wins), batch read-back verification, `apply()` reporting, and `restoreAll()`.
- [x] Implement persistent snapshot JSON in `light_apex_snapshot_v1` with `pending` flag, pkgs,
  and tuner-mark cleanup.
- [x] Implement ongoing Restore Guard notification with RESTORE ALL broadcast action.
- [x] Implement boot receiver: auto-restore when shell ready, else re-post restore notification.
- [x] Declare `RECEIVE_BOOT_COMPLETED` and receiver in manifest.

### Task 2: Wire engine, profiles, tile, tuner
**Files:** Modify `ApexEngine.kt`, `ApexProfiles.kt`, `ApexBoostTileService.kt`, `ApexViewModel.kt`, `MainActivity.kt`.
- [x] Route engine settings/prop batches through `ApexTx.apply` (war net, Hz lock, AA, sensi,
  config, driver, thermal, animation, blur, show touches) and `restoreDefault` through
  `ApexTx.restoreAll`.
- [x] Route tuner apply/reset through `ApexTx.apply`; mark active only on `OK`.
- [x] Update tile handling: ERR -> CHECK SHIZUKU, WARN -> CHECK LOG, OK -> active.
- [x] VM: `snapshotCount`, `syncSnapshotState()`, pending auto-recovery on init/binder/permission,
  call sync on `MainActivity.onResume` and update count after actions; clear tuner marks on restore.

### Task 3: Ping & Jitter Test
**Files:** Create `ApexPing.kt`; Modify `ApexViewModel.kt`, `ApexStrings.kt`, `ui/ApexScreensTools.kt`.
- [x] Implement TCP probe loop (16 probes, 2s timeout, 120ms gap), stats and verdict.
- [x] VM: host/port state persisted, presets, validation, start/cancel, progress, result/error,
  log + toast summary.
- [x] UI: new Ping & Jitter card in `NetworkScreen` with presets, host/port fields, progress bar,
  Stop button, metrics and colored verdict; EN/ID strings and learn-more dialog.

### Task 4: Restore Guard UI + version/docs/release notes
**Files:** Modify `ui/ApexScreens.kt`, `ApexStrings.kt`, `app/build.gradle`, `.github/workflows/release.yml`, `ROADMAP.md`.
- [x] Engine screen: RESTORE GUARD count row + verify/rollback hint.
- [x] Bump version to 78 / `7.8-APEX`, `CURRENT_VERSION_CODE=70800`, `devVersion` v7.8.
- [x] Prepend v7.8 bullets to What's New, append bullets to Full Feature List, update ROADMAP.
- [x] Write design/plan docs.

### Task 5: Build, verify, release
- [ ] Commit + push `main`, watch `Build LIGHT APEX APK` until success; fix any compile errors.
- [ ] Tag `v7.8`, push, watch `Build & Release LIGHT APEX APK` (build, sign, release, FCM).
- [ ] Verify release asset `LIGHT-APEX.apk`, release notes bullets + markers, FCM step success.
