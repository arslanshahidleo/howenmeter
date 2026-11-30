# Main-screen validation — 2026-11-18

Scope and acceptance: [main-screen-v0.1.md](main-screen-v0.1.md). Presentation only; no commissioning, authentication, map connection, GPS, estimate calculation or meter operation implemented.

## Verified

- Final Gradle command: :app:assembleDebug :app:assembleRelease :app:lintDebug :app:lintRelease :app:connectedDebugAndroidTest — BUILD SUCCESSFUL in 1m 43s. [Log](evidence/main-screen-2026-11-18/final-checks.log).
- Debug and release lint: 0 errors, 5 existing warnings (OldTargetApi, VectorRaster splash sizing, AndroidGradlePluginVersion, GradleDependency, NewerVersionAvailable). No suppression or assertion weakening.
- Five tests passed, zero failures/errors/skips: two existing login regression tests and three new meter-panel tests. [JUnit](evidence/main-screen-2026-11-18/tests-final.xml). New tests verify on-demand opening/closing and draft discard, disabled calculation despite entered addresses, Back dismissal preserving meter screen, and recreation discarding draft while setup remains blocked.
- Android 14 Pixel_Tablet_API_34 emulator, 1024x600 override, density160. This is simulated-device evidence, not Howen validation. Actual Howen disconnected; user will connect tonight.
- Visually inspected final native screen and open panel: fare console fits and remains visible beside the estimator. [Main screen](evidence/main-screen-2026-11-18/main-screen-final.png), [estimate panel](evidence/main-screen-2026-11-18/estimate-panel-final.png). Neither image is generated artwork.
- Release APK manifest and dex inspection: no MeterPreviewActivity or IllustrativeMap, no internet/location permission; backup and cleartext disabled. MainActivity remains the regular splash/login entry. [Manifest](evidence/main-screen-2026-11-18/manifest-release.xml), [class check](evidence/main-screen-2026-11-18/release-preview-class-check.txt), [hashes](evidence/main-screen-2026-11-18/apk-hashes.json).

## Investigated failures

Initial compile failed because nested RowScope resolved AnimatedVisibility to its scoped extension. Qualified the top-level composable and rebuilt. Initial interaction run had two failures: assertion while the panel/keyboard was transitioning, and dispatcher invocation before the Back callback was ready. Tests now scroll to Close, wait for actual disappearance and use Espresso's Android Back after the open panel is displayed. Original behavioral assertions retained; final run passes. Failed logs/XML retained. Screenshot also identified a clipped tariff label; corrected button padding/shape and revalidated.

Emulator required a cold start with lighter graphics and an ADB restart after it booted but remained offline. No physical device altered.

## Acceptance status / limitations

ENG-UI05 implemented and emulator landscape visually verified; compact layout/font scaling, accessibility review, mounted passenger viewing and actual Howen remain OPEN.
ENG-UI06 verified in the emulator: open, edit, close, Back, draft discard and disabled unavailable calculation.
ENG-UI07 verified by source, screenshot and tests: unavailable meter values and explicit setup/unconnected labels, debug-only sample map. No real GPS/map/route service exercised.
ENG-UI08 release manifest/dex verified; login regressions pass. No authentication bypass or production release.

English presentation is provisional. History, Shift, More, tariff and emergency entries only explain unavailable functionality. Real Google Maps/API keys and billing, GNSS capability/permissions/privacy, address/route backend, estimate policy and tariff configuration remain separate integrations. No estimated price is fabricated. No production readiness or conformity claim.
