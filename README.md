# XAVRX-BOOST

A native Android device dashboard and safe gaming companion. First target: Redmi 14C / HyperOS.

## Implemented in V1.0

- Live Android-reported used, available and total RAM.
- XAVRX BOOST process memory (PSS) reporting.
- Internal data-partition storage capacity and free-space reporting.
- Battery percentage, charging state and battery temperature when Android exposes it.
- Android thermal status on API 29+ (coarse system status, not a CPU/GPU temperature sensor).
- Gaming Mode that keeps the display awake, switches this app to fullscreen, and applies an 80% brightness override to this app window. It restores the previous app-window brightness and system bars when disabled.
- Shortcuts to Android battery, display and this app's storage settings.
- Cache cleanup limited strictly to XAVRX BOOST's own cache directory.
- Manual refresh and automatic five-second refresh.
- GitHub Actions build and APK artifact upload.

## Build

Requirements: JDK 17, Gradle 8.9, Android SDK Platform 35 and Build Tools 35.0.0.

```bash
gradle --no-daemon assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Compatibility

- Minimum Android: 8.0 (API 26).
- Compile/target SDK: 35.
- First target device: Redmi 14C with HyperOS.
- No permissions or root access required.

## Honest limitations

This app cannot safely or reliably control CPU/GPU clocks, force-cool the phone, guarantee FPS, reclaim RAM owned by other apps, or change protected HyperOS policies. It does not kill background apps or claim to add physical RAM. Android's thermal status is a coarse system signal. Battery temperature is reported only if the system battery broadcast provides it. Storage statistics refer to Android's internal data partition. Gaming Mode changes only this app's window behavior, not game processes or system-wide performance.

Root-only features are not included in this release. They should not be added without a clearly scoped, device-tested implementation and a recovery path.

## CI

Pushes to `main`, pull requests and manual dispatch build a debug APK and upload it as the `XAVRX-BOOST-debug` artifact.
