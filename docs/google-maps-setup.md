# Google Maps setup for MeterApp

The GPS receiver can work without a Google key. Map tiles require your own Google Cloud configuration. The user confirmed no project is configured yet. This guide does not activate billing or create credentials.

1. Open https://console.cloud.google.com/ and create/select a NordCab **development** project.
2. Link its billing account and enable **Maps SDK for Android** only. This increment does not use Navigation SDK, Routes or Places.
3. Create an API key. Set application restriction to **Android apps**, package **com.nordcab.meter.dev** and this APK's debug signing certificate SHA-1. Obtain the SHA-1 with Android Studio's Gradle signingReport or SDK apksigner verify --print-certs. It is a public certificate fingerprint, not a private signing key.
4. Restrict the key's API access to **Maps SDK for Android**.
5. Edit the ignored local file `D:/AndroidTestProjects/MeterApp/maps.properties`, filling `MAPS_API_KEY_DEBUG=`. Do not paste it in chat. Do not add quotes. Keep `MAPS_API_KEY_RELEASE=` blank. Environment override: `NORDCAB_MAPS_DEBUG_KEY` (release uses a separate `NORDCAB_MAPS_RELEASE_KEY`).
6. Rebuild assembleDebug and reinstall the APK. Open **Meter UI Preview**. Tap **Enable location**, allow precise foreground location, and enable Android's location switch.
7. Attach the Howen GPS antenna as specified by its hardware manual and test with a clear view of the sky. Check a fresh location fix, then that My location recentres the map. Moving/antenna-disconnect checks still need physical-device evidence.

Key restrictions must match the signing certificate of the installed APK. A development key must not be used as the production key. Restricted Android API keys are packaged in the APK by design and are not server secrets. The untracked local file prevents accidental source commits; Cloud restrictions are the actual API access control.

If the key is absent, the SDK MapView is not instantiated. If Play services are unsupported, show the device error while GPS still works. If a map does not load after20 seconds, the UI offers Retry and asks to check internet/key/SDK setup; it cannot infer a precise authentication error from Google's map-loaded callback alone.

No current position is invented when GPS is missing or stale. Approximate-only access leaves the map usable but the satellite receiver display asks for precise permission. The custom position marker uses Android GPS_PROVIDER rather than Google's fused location layer. No app-side route history or coordinate logs are created. The Google SDK has its own network/cache/telemetry behavior; map viewport requests expose the viewed area. Terms/attribution/privacy review remains required for fleet release, including EEA terms for Norwegian billing addresses.

References checked2026-11-18:
- https://developers.google.com/maps/documentation/android-sdk/get-api-key
- https://developers.google.com/maps/documentation/android-sdk/config
- https://developers.google.com/maps/documentation/android-sdk/policies

Current development APK signing SHA-1 (verified with apksigner): **0E:39:B1:34:7B:D1:7E:14:68:1C:EA:A5:A6:07:BA:8F:72:41:3C:78**. Recheck if the signing key changes.
