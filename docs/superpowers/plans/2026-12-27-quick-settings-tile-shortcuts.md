# Quick Settings Tile "APEX BOOST" + Home Screen Shortcuts Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a Quick Settings `APEX BOOST` tile and Battery/Balance/Maximum home screen shortcuts that apply saved LIGHT APEX profiles, then release v7.7.

**Architecture:** `ApexProfiles` centralizes profile presets and applies them through existing `ApexEngine` commands using `ShellExecutor`. `ApexBoostTileService` applies the saved profile from Quick Settings. `ApexShortcuts` registers dynamic/pinned shortcuts whose intents carry a profile key to `MainActivity`, which applies the profile through `ApexViewModel`. SharedPreferences (`light_apex_v7_native`) is the single source of truth; the app syncs on resume.

**Tech Stack:** Kotlin, Android SDK 34 (minSdk 26), Jetpack Compose, Shizuku/root shell, AndroidX Core (`ShortcutManagerCompat`, `IconCompat`), TileService.

**Spec:** `docs/superpowers/specs/2026-12-27-quick-settings-tile-shortcuts-design.md`

## Global Constraints
- App version: `versionCode 77`, `versionName "7.7-APEX"`, `CURRENT_VERSION_CODE = 7 * 10000 + 7 * 100`.
- Release descriptions in English; append new bullets to `What's New` and `Full Feature List`; never remove existing bullets.
- Keep `<!-- CHANGELOG_START -->` / `<!-- CHANGELOG_END -->` markers.
- No secrets or local config in commits. No new external dependencies beyond existing AndroidX Core.
- Profile values: battery = 60Hz / 0.65 / off; balance = 90Hz / 0.75 / off; maximum = 120Hz / 0.85 / fxaa.

## Review Focus
- Tile tapped when Shizuku/root is not ready: must not mark active or claim success; shows `CHECK SHIZUKU` + error toast.
- Profile applied from tile/shortcut while app is in background: app UI must show updated profile on resume.
- Cold start from pinned shortcut: profile must apply after ViewModel is created via `onCreate`, and warm start via `onNewIntent`.
- Unknown/corrupt `boost_profile` pref: fall back to `balance` without crashing.
- Launcher without pinned-shortcut support: `pin` returns false and shows toast instead of crashing.

---

### Task 1: Profile helper
**Files:** Create `app/src/main/java/com/lightapex/omni/ApexProfiles.kt`
**Interfaces:** Produces `data class ApexProfile(key,label,fps,scale,aa)`; `ApexProfiles.battery/balance/maximum/all`, `find(key)`, `savedKey(context)`, `saved(context)`, `saveSelection(context,key)`, `apply(context,profile): String`, `firstError(result): String?`; constants `PREFS_NAME`, `KEY_BOOST_PROFILE`, `ACTION_APPLY_PROFILE`, `EXTRA_PROFILE`, `DEFAULT_PROFILE`.
- [ ] Create `ApexProfiles.kt` with profile values from Global Constraints.
- [ ] `apply()` reads `pkg`/`anim`/`blur` from prefs, saves selection, runs `ApexEngine.applyConfig(...)` + `ApexEngine.applyAntiAliasing(...)`, returns joined output.
- [ ] `savedKey()` validates value against known keys and falls back to `balance`.
- [ ] Verify compile via CI in Task 5.

### Task 2: Quick Settings tile + icons
**Files:** Create `ApexBoostTileService.kt`, `res/drawable/ic_tile_apex.xml`, `res/drawable/ic_shortcut_apex.xml`; Modify `AndroidManifest.xml`, `res/values/strings.xml`
**Interfaces:** Consumes `ApexProfiles`; produces `ApexBoostTileService` and `ApexBoostTileService.requestAddTile(context, onResult: (Int) -> Unit)`.
- [ ] Add white 24dp bolt vector `ic_tile_apex.xml` and dark/cyan 48dp shortcut vector `ic_shortcut_apex.xml`.
- [ ] Add `tile_label` string `APEX BOOST` in `strings.xml`.
- [ ] Implement `ApexBoostTileService`: `onStartListening` sets label/subtitle/state from saved profile; `onClick` launches coroutine on IO to `ApexProfiles.apply`, success -> `STATE_ACTIVE` + subtitle `<summary>` + toast, error -> `STATE_INACTIVE` + `CHECK SHIZUKU` + error toast; cancel scope in `onDestroy`.
- [ ] Add API 33+ `requestAddTile` wrapper using `TileService.requestAddTileService` and `StatusBarManager` result constants; older API returns `-1`.
- [ ] Declare service in manifest with `android:permission="android.permission.BIND_QUICK_SETTINGS_TILE"`, `android:exported="true"`, `android:label="@string/tile_label"`, `android:icon="@drawable/ic_tile_apex"`, intent-filter `android.service.quicksettings.action.QS_TILE`.

### Task 3: Shortcuts + MainActivity/ViewModel integration
**Files:** Create `ApexShortcuts.kt`; Modify `MainActivity.kt`, `ApexViewModel.kt`
**Interfaces:** Consumes `ApexProfiles`; produces `ApexShortcuts.registerDynamic(context)`, `pin(context, profileKey): Boolean`, `profileIntent(context, profileKey)`; ViewModel `boostProfile` state, `syncProfilePrefs()`, `pinShortcut(profileKey)`, `addQuickSettingsTile()`.
- [ ] `ApexShortcuts`: build shortcuts with IDs `apex_profile_<key>`, short label `APEX <LABEL>`, long label `LIGHT APEX <LABEL> • <fps>Hz`, icon `ic_shortcut_apex`, explicit intent to `MainActivity` with `ACTION_APPLY_PROFILE` + `EXTRA_PROFILE`.
- [ ] `registerDynamic` uses `ShortcutManagerCompat.setDynamicShortcuts`; `pin` checks `isRequestPinShortcutSupported` then `requestPinShortcut`; wrap in try/catch.
- [ ] `MainActivity`: call `ApexShortcuts.registerDynamic(this)`, handle shortcut intent in `onCreate` and `onNewIntent` (remove extra, call `vm.applyPresetProfile(profile)`), call `vm.syncProfilePrefs()` in `onResume`.
- [ ] `ApexViewModel`: add `boostProfile` state persisted as `boost_profile`; update `applyPresetProfile` to use `ApexProfiles.find` and save `boostProfile`; add `syncProfilePrefs()`, `pinShortcut()` (toast on result), `addQuickSettingsTile()` (API 33+ callback toast; older/manual hint toast).

### Task 4: In-app UI + strings
**Files:** Modify `ui/ApexScreens.kt`, `ApexStrings.kt`
**Interfaces:** Consumes `vm.boostProfile`, `vm.addQuickSettingsTile()`, `vm.pinShortcut(key)`; uses `ApexProfiles.find`.
- [ ] Add strings (EN/ID) for quick access title/description, tile info, add tile button, three pin buttons, tile add results, shortcut pin results, and v7.7 devVersion.
- [ ] In `TargetGameScreen` after Weak-Chip Assist button add divider + quick access section: title, description, current tile profile info (`APEXProfiles.find(vm.boostProfile).summary`), add tile button, and 3-column pin grid (`battery`/`balance`/`maximum`).

### Task 5: Version, release notes, verification, release
**Files:** Modify `app/build.gradle`, `ApexViewModel.kt` companion, `.github/workflows/release.yml`, `ROADMAP.md`; commit docs + code.
- [ ] Bump `versionCode 77`, `versionName "7.7-APEX"`, `CURRENT_VERSION_CODE` to 70700, About `devVersion` v7.7.
- [ ] Update `release.yml`: append Quick Settings Tile and Home Screen Shortcuts bullets to `What's New` and `Full Feature List`; keep all existing bullets and markers.
- [ ] Update `ROADMAP.md`: status v7.7 and mark roadmap item 1 implemented.
- [ ] Commit docs then feature code, push `main`, watch `Build LIGHT APEX APK` success via `gh run watch`.
- [ ] Tag `v7.7` and push tag, watch `Build & Release LIGHT APEX APK` success, verify release asset + FCM step in run logs and `gh release view v7.7`.
