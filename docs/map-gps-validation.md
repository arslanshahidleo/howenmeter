# Map/GPS validation — 2026-11-18

Scope: [map-gps-v0.1.md](map-gps-v0.1.md). Code integration and physical Howen GPS reception completed. Authenticated Google map rendering remains OPEN because the user has no Google Cloud project/key yet.

## Final checks

- Final Gradle command: :app:assembleDebug :app:assembleRelease :app:lintDebug :app:lintRelease :app:testDebugUnitTest :app:connectedDebugAndroidTest. BUILD SUCCESSFUL in1m41s. [Log](evidence/map-gps-2026-11-18/verified-build.log).
- 7 instrumentation tests passed on actual Howen AT5_V5, Android11: existing login2, main-screen3, new GPS status/lifecycle2. Zero failures/errors/skips. [JUnit](evidence/map-gps-2026-11-18/howen-tests-final.xml).
- 6 pure GPS validation tests passed: valid zero coordinates, exact30-second freshness boundary, invalid coordinates/accuracy, missing/future time, out-of-order readings, simulated classification. [JUnit](evidence/map-gps-2026-11-18/gps-unit-tests.xml).
- Debug and release lint:0 errors,5 pre-existing warnings: OldTargetApi, VectorRaster splash-size guidance, AndroidGradlePluginVersion, GradleDependency, NewerVersionAvailable. New lint recommendations resolved without suppression. MapView low-memory compatibility code has an Android constant deprecation compiler warning; behavior retained for Android11.
- Physical device has com.google.android.gms installed. This alone does not verify the renderer or authenticated tile delivery.
- Installed final debug APK and opened Meter UI Preview. Granted foreground-only GPS using Android permission UI. The app received fresh, validated GPS_PROVIDER fixes. Final screenshot shows device-reported accuracy ±0.6m; this is not independently measured accuracy. No coordinates exported or included in the screenshot. [Actual Howen screen](evidence/map-gps-2026-11-18/howen-gps-final.png).
- Corrected the initial UI truncation of sub-metre accuracy to an integer; display now preserves one decimal, with a0.5m regression assertion in the device tests.
- Release manifest includes INTERNET, ACCESS_NETWORK_STATE, ACCESS_FINE_LOCATION and ACCESS_COARSE_LOCATION plus AndroidX's signature guard. No background location, foreground service or MeterPreviewActivity in release. Backups/cleartext remain disabled. [Redacted manifest](evidence/map-gps-2026-11-18/manifest-release-redacted.xml), [APK hashes](evidence/map-gps-2026-11-18/apk-hashes.json).
- maps.properties is git-ignored. Separate build-specific key properties, blank defaults and no debug-to-release fallback. API keys are redacted in saved manifest evidence.

## Earlier attempts and limits

Emulator Android14 confirmed missing-key UI and runtime permission denial/grant. GPS registration was present but emu geo fix did not deliver a location, so emulator GPS reception was not counted as passed. The file gps-simulated-fix.png shows waiting, not a successful fix. Native receiver reception was subsequently confirmed on Howen instead. An earlier build log contains a stale test-runner ADB reconnect/Guava class-loader error during emulator reconnection; final fresh physical-device run succeeds.

Work was temporarily interrupted when automatic approval review could not run due to a usage limit. The later user resume and successful tool review allowed completion; no approval checks were bypassed.

## Acceptance status

- ENG-GPS01: IMPLEMENTED; foreground native reception/permission grant observed on Howen, denial on emulator, lifecycle collection cancellation/restart verified using injected-source device tests. Moving/antenna-disconnect and direct native background receiver audit remain hardware follow-up.
- ENG-GPS02: VERIFIED by unit/status tests; no claim of independent GPS accuracy or spoof resistance. Antenna isolation, moving vehicle, signal loss and firmware used-in-fix inconsistency remain OPEN.
- ENG-MAP01: IMPLEMENTED; missing-key screen observed. MapView tile rendering, pan/recenter, marker/accuracy-circle rendering, attribution placement and unsupported Play-services branch need a restricted key and actual renderer verification. No Google map tiles were requested in the blank-key build.
- ENG-MAP02: VERIFIED configuration/manifest boundary; Cloud key restrictions remain to be configured by the account owner.
- ENG-PRV01: source review confirms no NordCab coordinate logging, database, history, saved camera state or background service. Google SDK network/cache/telemetry policy and fleet privacy review remain release gates.

Normal launcher still shows splash/login and does not authenticate. Meter UI Preview is the development entry for map/GPS checks. Fare estimation, actual meter fare, phone commands, tariff authentication and payment remain outside this increment. Original driver/PAX and diagnostic apps were not modified. No production deployment or conformity claim.

Next step: [Google Maps setup](google-maps-setup.md), place the restricted debug key in the ignored local maps.properties file, rebuild/install and verify actual tile/marker rendering. The public signing SHA-1 and package name are provided in that guide.
