# Reezy_CN

**Android refresh-rate utility for supported devices.** Reezy_CN detects display modes exposed by Android and can request a system refresh-rate preference through Shizuku when the device firmware permits it.

> **Important:** A display refresh rate (Hz) is not the same as a game's rendered frame rate (FPS). This app cannot unlock a game's own FPS cap, force unsupported display modes, or guarantee 90/120/144 FPS. Xiaomi/Redmi/POCO and other OEM firmware may ignore or overwrite the requested settings.

## Features

- Reads display modes reported by Android.
- Optional Shizuku permission flow (no root required when Shizuku is started through ADB).
- Attempts to set `peak_refresh_rate` and `min_refresh_rate` for the system display policy.
- Saves the previous values and provides a restore action.
- English, Russian and Simplified Chinese interface copy.
- Opens the device's display settings for verification.

## Requirements

- Android 8.0 (API 26) or newer.
- Shizuku installed and running for applying settings. On non-rooted devices, Shizuku must be started using its documented ADB/wireless-debugging procedure.
- The user must explicitly grant Reezy_CN Shizuku permission.

Shizuku ADB privileges vary by Android version and manufacturer. A successful shell command does not prove that the OEM display policy accepted or retained the requested rate. Always verify in system settings and restore previous values if needed.

## Build

Open this repository in Android Studio (recent version with Android Gradle Plugin 8.7.3 support), or run:

```bash
gradle assembleDebug
```

The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions also builds and uploads the debug APK as a workflow artifact on pushes and manual runs.

## Supported firmware scope

The project targets Android API 26+ and uses standard Android display APIs plus optional Shizuku shell access. It is **not certified for every 2025+ Chinese ROM**. HyperOS, MIUI, ColorOS, OriginOS, MagicOS and other OEM builds must be tested individually; vendors can change setting keys, policies and permissions at any time.

## Safety and privacy

- No root access is requested by the app.
- No analytics, account sign-in or network permission is included.
- Shizuku access is optional and user-approved.
- The app only issues the two documented refresh-rate setting writes shown in `MainActivity.kt` and offers a restore action.

## Roadmap

- Per-app refresh policy diagnostics where the OEM exposes a supported API.
- Device/ROM compatibility reports based on real test results.
- Optional support/donation page after the project has a stable release.

## License

MIT. See `LICENSE`.
