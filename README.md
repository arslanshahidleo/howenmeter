# NordCab Meter

Separate native Kotlin / Jetpack Compose development foundation for Howen AT5 V5. **Not commissioned. No billing capability.**

Open this folder directly in Android Studio. Production ID reserved: com.nordcab.meter. Debug package: com.nordcab.meter.dev. Minimum Android 11/API 30.

Read [AGENTS.md](AGENTS.md), [engineering baseline](docs/engineering-baseline.md), [decision log](docs/decisions.md), [acceptance map](docs/acceptance.md) and [reference index](docs/reference-index.md).

## Build on this workstation

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:ANDROID_HOME = 'D:/AndroidSdk/Sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
.\gradlew.bat :app:assembleDebug :app:lintDebug :app:assembleRelease :app:lintRelease
```

JBR 21 runs the retained Gradle 9.4.1 toolchain; daemon criteria require Java 21. SDK 37 is installed. Do not change global environment variables. Dependencies are pinned in gradle/libs.versions.toml. See [actual validation](docs/validation.md) for results and limitations.

Debug APK: app/build/outputs/apk/debug/app-debug.apk. Release APK remains unsigned and not commissioned. No production signing material is present. Git is local only; no remote or deployment is configured.

Implemented: branded Android splash and red/charcoal driver login presentation, app identity, backup/cleartext restrictions and engineering documentation. Not implemented: Howen adapter, fare engine, state/persistence, phone pairing, emergency commands, PAX or backend. Login fields edit transient UI input only; sign-in stays disabled. UI cannot authenticate, commission the device or initiate a trip. See [splash/login scope](docs/splash-login-v0.1.md) and [current UI validation](docs/splash-login-validation.md).

The prior nordcab/meter copy, driver app, working PAX code and diagnostic app are preserved. This app builds independently; imported reference documents are historical evidence, not runtime dependencies. No old implementation or vendor key was copied.

## Main-screen UI preview (2026-11-18)

The approved light meter console and on-demand estimate panel are implemented. Install the debug APK and open **Meter UI Preview** from the Android launcher. It is a separate development-only entry; the regular NordCab launcher still shows splash/login with authentication blocked.

The preview uses unavailable meter values, an illustrative map and a clearly labelled sample position. Google Maps, GPS, route/address lookup and tariff estimates are not connected. No Google requests or charges occur. Estimate fare opens editable From/To fields; Close or Android Back dismisses the panel and discards its draft. Calculate stays disabled pending route service and tariff setup. Other section buttons explain unavailable features.

See [scope and acceptance](docs/main-screen-v0.1.md) and [validation](docs/main-screen-validation.md). Debug APK: app/build/outputs/apk/debug/app-debug.apk.

## Live map/GPS integration update

The old illustrative map has been replaced by the Google Maps SDK integration and Android GPS_PROVIDER. The **Meter UI Preview** development entry now requests location only when Enable location is tapped. It shows GPS permission/signal status even without a Maps key. Google Cloud setup is not yet configured; follow [google-maps-setup.md](docs/google-maps-setup.md) and edit the ignored local maps.properties file. No Navigation, Routes or Places integration is added. Estimator calculation remains disabled. See [map/GPS scope](docs/map-gps-v0.1.md) and [validation](docs/map-gps-validation.md).

Latest verification: live GPS reception confirmed in the new app on Howen AT5_V5/Android11;7 device tests and6 GPS unit tests passed, lint0 errors/5 existing warnings. Final debug APK installed. Google map tiles still require Cloud setup/key; see docs/map-gps-validation.md.
