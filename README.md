# XAVRX BOOST

A native Android companion that runs alongside Xiaomi HyperOS. Initial target: Redmi 14C / HyperOS 3. It is an app, not a replacement ROM or operating system.

## Version 1.2.0

- Live Android-reported RAM usage, available memory, low-memory state and this app's process PSS.
- Internal data-partition storage usage.
- Battery percentage, charging state, battery temperature when reported by Android, and Battery Saver state.
- Android thermal status when the device exposes it.
- Gaming Focus: keeps the XAVRX BOOST screen awake, uses immersive fullscreen and applies brightness only to this app window. It does not change the performance of another game's process.
- HyperOS companion shortcuts to this app's Android settings, Battery Saver settings, Display settings and internal storage settings.
- Clear only XAVRX BOOST's own temporary cache.
- Automatic five-second refresh and manual refresh.
- No root required; no root commands or privileged system modifications.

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

CI signs the release APK with the debug key for testing. Device testing on the Redmi 14C / HyperOS 3 is still required before calling this a production release.
