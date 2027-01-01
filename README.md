<div align="center">

<img src="assets/banner.svg" width="100%" alt="LIGHT APEX neon banner" />

![version](https://img.shields.io/badge/VERSION-v7.9-22D3EE?style=for-the-badge)
![platform](https://img.shields.io/badge/ANDROID-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=black)
![ui](https://img.shields.io/badge/UI-Jetpack%20Compose-E879F9?style=for-the-badge)

</div>

LIGHT APEX is a native Android gaming performance engine built with Kotlin and Jetpack Compose. It combines Shizuku/ADB tuning, FPS and refresh-rate locks, render and thermal controls, network diagnostics, match-time automation, and optional root-only hardware tuning in one cyber neon interface.

## Features & Functions

- **Target & Profiles**: pick installed games or a custom package, apply Battery / Balance / Maximum profiles, and save per-game auto profiles.
- **LIGHT APEX Engine**: FPS lock, render scale, anti-aliasing, animation scale, window blur, War Net boost, and restore defaults.
- **Game Driver, Refresh & Render**: driver mode selection, refresh-rate lock up to 144 Hz, and AA options.
- **All Sensi Pro & Input Lab**: pointer speed, touch timing, slop, Aim Hold, Show Touch, gyro Hz/jitter test, and touch sampling test pad.
- **Crosshair Aim Overlay**: customizable crosshair (cross, dot, circle, X) with color, gap, size, opacity, and target-game-only mode.
- **System Controls**: thermal profiles, cache trim, memory cleaner, animation scale, custom resolution/DPI, and root-only battery charge limit (60–100%).
- **Network Tools**: ping and jitter test, bufferbloat and loaded-latency test with grade, network signal inspector, and match firewall.
- **Tools & Automation**: script runner, app manager, shell terminal, gaming Auto-DND, freeze list with auto-unfreeze, auto speed compile, config export/import, and Shizuku health guard.
- **APEX Tuner**: 61 registry-driven functions (50 non-root via Shizuku/ADB + 11 root-only) across Game Mode, Driver & Overlay, Power & Policy, SF/HWUI/EGL, and ROOT GPU & HARDWARE, with automatic root detection and locking.
- **Safety & Updates**: Apply & Verify read-back checks, crash-safe Restore Guard, quick settings tile, home screen shortcuts, update dialog with changelog, and FCM update push.

## Supported Devices

- Android 8.0 (API 26) or newer.
- Shizuku service (wireless debugging / ADB) or root shell for system tuning functions.
- No root required for profiles, engine settings, diagnostics, network tools, crosshair overlay, input lab, and match automation; root-only functions stay locked with a ROOT badge when root is unavailable.

## Limitations / Known Issues

- Root-only tuner functions and the battery charge limit require root; on non-root devices they remain locked.
- Shizuku must be running and authorized after each reboot; some OEM skins may restart it in the background.
- Match Firewall uses Android VpnService, needs one-time VPN consent, and blocks other apps' network while active.
- Crosshair overlay requires the overlay permission; target-game-only mode also needs Usage Access.
- Auto-DND needs DND policy access or an active Shizuku shell.
- Battery charge limit depends on the device exposing a standard charge control sysfs node; unavailable nodes report a warning.
- Bufferbloat and signal diagnostics depend on network conditions, carrier permissions, and hardware sensor availability.

## Official Links

- **Telegram Community**: https://t.me/lightkrushercommunity
- **MagiskModule Author Page**: https://www.magiskmodule.com/author/lightkrusher
- **GitHub**: https://github.com/LIGHTKRUSHER
