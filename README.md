# XAVRX-BOOST

Android device dashboard and safe gaming-profile companion, initially targeting the Redmi 14C and HyperOS.

## V1.0 scope

- Live available/used RAM reporting through Android's public `ActivityManager.MemoryInfo` API.
- Storage capacity and available-space reporting.
- Battery percentage reporting through `BatteryManager`.
- Android thermal status when the OS exposes it (API 29+).
- A local gaming-profile toggle and dashboard refresh.
- GitHub Actions workflow that builds and uploads a debug APK.

## Build

Requirements: JDK 17, Gradle 8.9, Android SDK Platform 35 and Build Tools 35.0.0.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Device compatibility

- Minimum Android version: Android 8.0 (API 26).
- Target SDK: 35.
- Intended first test device: Redmi 14C / HyperOS.
- No root permission is required.

## Important limitations

Android does not provide ordinary apps with reliable public APIs for GPU utilization, CPU frequency control, overclocking, forced cooling, or guaranteed FPS increases. This first version does not claim to change those values. Thermal status is the Android system's coarse thermal state, not a direct temperature sensor reading. Available storage is measured for the app's data volume.

The gaming toggle is an in-app profile indicator; it does not secretly change system performance settings or kill background apps. Future features will be added only when they can be implemented safely and verified on-device.

## CI

Every push to `main`, pull request, or manual workflow dispatch builds the debug APK with GitHub Actions and uploads it as an artifact.
