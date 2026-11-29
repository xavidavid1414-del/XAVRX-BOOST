# XAVRX-BOOST

A native Android device dashboard and safe gaming companion. First target: Redmi 14C / HyperOS.

## Implemented in V1.0.1

- Live Android-reported used, available and total RAM, including low-memory warning state and usage percentage.
- XAVRX BOOST process memory (PSS) reporting.
- Internal data-partition storage capacity and free-space reporting.
- Battery percentage, charging state, battery temperature when Android exposes it, and Battery Saver state.
- Android thermal status on API 29+ (coarse system status, not a CPU/GPU temperature sensor).
- Gaming Mode that keeps the display awake, switches this app to fullscreen, and applies an 80% brightness override to this app window. It restores the previous app-window brightness and system bars when disabled.
- Shortcuts to Android battery, display and this app's storage settings.
- Cache cleanup limited strictly to XAVRX BOOST's own cache directory.
- Optional root-only reversible Android animation-scale tweak (0.5x), with original values backed up and a restore action. No CPU/GPU overclocking.
- Manual refresh and automatic five-second refresh.
- GitHub Actions build and APK artifact upload.

## Build

Requirements: JDK 17, Gradle 8.9, Android SDK Platform 35 and Build Tools 35.0.0.

```bash
gradle --no-daemon assembleDebug assembleRelease
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Compatibility

- Minimum Android: 8.0 (API 26).
- Compile/target SDK: 35.
- First target device: Redmi 14C with HyperOS.
- No permissions or root access required.

## Honest limitations

This app cannot safely or reliably control CPU/GPU clocks, force-cool the phone, guarantee FPS, reclaim RAM owned by other apps, or change protected HyperOS policies. It does not kill background apps or claim to add physical RAM. Android's thermal status is a coarse system signal. Battery temperature is reported only if the system battery broadcast provides it. Storage statistics refer to Android's internal data partition. Gaming Mode changes only this app's window behavior, not game processes or system-wide performance.

The optional root feature only changes Android animation scales to 0.5x after explicit confirmation, saves original values, and provides a restore action. It requires a working root manager and authorization. It does not overclock or alter CPU/GPU clocks. Restore the original values before uninstalling the app if you used this feature. The release APK in CI is signed with the standard debug key for testing; it is installable but is not a Play Store production signing key.

## CI

Pushes to `main`, pull requests and manual dispatch run unit tests, build debug and release APKs, and upload both as the `XAVRX-BOOST-Android-APKs` artifact.
