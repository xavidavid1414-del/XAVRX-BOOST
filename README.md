# XAVRX BOOST

A native Android companion designed to run across Android phones from multiple manufacturers. The Redmi 14C / HyperOS 3 is the initial development and test device, not the only supported target. XAVRX BOOST is an app, not a replacement ROM or operating system. Minimum Android version: Android 8.0 (API 26), subject to device API availability.

## Version 1.6.0

- Live Android-reported RAM usage, available memory, low-memory state and this app's process PSS.
- Device capability detection: manufacturer, model, Android API level, supported CPU ABIs, RAM tier, low-RAM flag and internal storage pressure.
- Adaptive dashboard data based on the capabilities and information exposed by each Android device.
- Internal data-partition storage usage.
- Battery percentage, charging state, battery temperature when reported by Android, and Battery Saver state.
- Android thermal status when the device exposes it.
- Gaming Focus: keeps the XAVRX BOOST screen awake, uses immersive fullscreen and applies brightness only to this app window. It does not change the performance of another game's process.
- HyperOS companion shortcuts to this app's Android settings, Battery Saver settings, Display settings and internal storage settings.
- Clear only XAVRX BOOST's own temporary cache.
- Automatic five-second refresh and manual refresh.
- No root required; no root commands or privileged system modifications.

## Cross-device compatibility

The app uses public Android APIs and checks the capabilities exposed by the current device. Readings and available controls can differ by Android version and manufacturer. A feature that is unavailable or restricted on one phone is reported as unavailable rather than assumed to work. The first device used during development is the Redmi 14C; compatibility with other manufacturers still needs real-device testing.

## Honest limitations

HyperOS and Android retain control of CPU/GPU clocks, scheduling, thermal protection and protected background policies. A normal non-root app cannot safely overclock hardware, force extra RAM, terminate other apps, or guarantee higher FPS. Xiaomi Game Turbo and other proprietary HyperOS features are not controlled by undocumented intents. The settings shortcuts open system pages; they do not silently change protected settings.

Thermal status is a coarse Android signal, not a CPU/GPU temperature sensor. Battery temperature is shown only when the system reports it. Storage figures refer to Android's internal data partition.

## Build

Requirements: JDK 17, Gradle 8.9, Android SDK Platform 35 and Build Tools 35.0.0.

```bash
gradle --no-daemon testDebugUnitTest assembleDebug assembleRelease
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`  
Release APK: `app/build/outputs/apk/release/app-release.apk`

CI signs the release APK with the debug key for testing. Real-device testing is required across multiple manufacturers and Android versions before calling this a production release.
