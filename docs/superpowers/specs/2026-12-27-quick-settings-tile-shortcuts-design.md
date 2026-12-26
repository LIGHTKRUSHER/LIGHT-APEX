# Quick Settings Tile "APEX BOOST" + Home Screen Shortcuts — Design (v7.7)

## Intent
Give players one-tap access to their saved LIGHT APEX performance profile from the Quick Settings
panel and from pinned home screen shortcuts, without opening the app first.

## Scope
- **Quick Settings Tile `APEX BOOST`**: tapping the tile applies the saved profile (default
  `BALANCE`, following the last preset chosen in the app) to the target game: Hz lock, FPS cap,
  render scale, Anti-Aliasing, and engine config. The tile subtitle shows `<PROFILE> • <fps>Hz`.
  On success the tile becomes active and shows a toast; on failure (Shizuku/root not connected)
  the tile shows `CHECK SHIZUKU`, shows an error toast, and does not claim success.
- **Home screen shortcuts**: `BATTERY` (60Hz), `BALANCE` (90Hz), `MAXIMUM` (120Hz + FXAA).
  Registered as dynamic shortcuts (long-press launcher icon) and pinnable via buttons in
  `GAME › TARGET`. Tapping a shortcut opens the app and applies that profile immediately.
- **In-app entry points**: `ADD APEX BOOST TILE` button (Android 13+ system prompt, older versions
  show manual instructions) and three `PIN` shortcut buttons in `GAME › TARGET`.
- **Persistence/sync**: profile selection is stored in `light_apex_v7_native` (`boost_profile`,
  `fps`, `scale`, `aa`). When a tile/shortcut updates prefs while the app is backgrounded, the
  app UI syncs on `onResume`.

## Non-goals
- No new shell tuning commands; profiles reuse existing `ApexEngine.applyConfig` and
  `ApexEngine.applyAntiAliasing`.
- No new app-level Quick Settings panel inside LIGHT APEX.
- No per-game auto profile switching (roadmap item 3, later release).

## Approaches considered
1. **Tile directly runs shell via Shizuku/root (chosen)** — fast, works with app closed, reuses
   `ShellExecutor` and `ApexEngine`; failure is surfaced via tile subtitle + toast.
2. **Tile launches MainActivity to apply profile** — simpler, but requires opening the app and
   breaks the "one tap from panel" experience.
3. **Tile toggles restore/boost** — adds state complexity and risks restoring stock unintentionally.

## Files
- New: `ApexProfiles.kt` (profile definitions, prefs helpers, apply via engine).
- New: `ApexBoostTileService.kt` (TileService + request-add-tile helper).
- New: `ApexShortcuts.kt` (dynamic shortcuts + pinned shortcut helpers + profile intent).
- New: `res/drawable/ic_tile_apex.xml`, `res/drawable/ic_shortcut_apex.xml`.
- Modify: `AndroidManifest.xml`, `MainActivity.kt`, `ApexViewModel.kt`, `ApexStrings.kt`,
  `ui/ApexScreens.kt`, `res/values/strings.xml`, `app/build.gradle`,
  `.github/workflows/release.yml`, `ROADMAP.md`.
