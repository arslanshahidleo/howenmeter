# Map and GPS integration v0.1 — 2026-11-18

User scope: live Google Maps and current location from the Howen GPS antenna. No navigation, route estimate, fare-engine or auth change. Related ARC-01, UI-07, SEC-05, PRV-01/04. This increment supersedes ENG-F03/ENG-UI08's earlier no-network/location-permission boundary ONLY for map display and foreground GPS.

Evidence: diagnostics/v5/app/src/main/java/com/nordcab/diagnostics/CaptureService.java lines34–37 uses Android LocationManager.GPS_PROVIDER; local evidence/howen-v5-2026-11-17/RESULTS.md records325 baseline fixes. We reuse the platform API approach, not diagnostic code, service, database, logging or SDK binaries. No vendor SDK dependency required by observed interface. Exact antenna connection, outdoor moving reception, used-in-fix reporting inconsistency and Maps Play-services support require actual Howen checks tonight.

Acceptance:
- ENG-MAP01: real Google Maps SDK surface with pan/zoom and recenter; explicit missing key/Play services/map-load state, no illustrative map presented as live; map attribution unobstructed.
- ENG-GPS01: foreground-only Android GPS with contextual fine+coarse runtime request; denial/approximate-only/provider-disabled/no-provider/waiting/fix/stale/error states; detach on screen stop.
- ENG-GPS02: no cached fix assumed current; finite in-range coordinates, positive same-boot monotonic timestamp and finite nonnegative accuracy. Current marker expires after30 seconds without a fresh fix (UI freshness choice, not measurement requirement). Future/out-of-order/invalid updates are explicit unavailable states. Mock fixes visibly labelled; never used for billing.
- ENG-MAP02: build-specific local restricted Maps keys, ignored from git; blank default creates no MapView or Google requests. Production key never falls back to debug key. Minimal manifest permissions; no background location/service.
- ENG-PRV01: purpose is displaying current position. NordCab keeps only in-memory current fix while foreground, no route history/database/logs/analytics/export or coordinate in saved state. Clear on stop. Google SDK renders map using its own network/cache; viewport requests disclose viewed area to Google. No claim of zero SDK telemetry. Google terms/privacy and NordCab fleet privacy review remain release gates.

Implementation choice: pin play-services-maps20.1.0; native MapView embedded in Compose avoids another Compose wrapper dependency and toolchain migration. Forward view lifecycle and low-memory events, destroy on disposal, intentionally do not persist camera/position across recreation. GPS behind LocationSource interface. UI cannot mutate metering.

Missing Google Cloud project/key: user confirmed not set up. Complete code/build/tests independently; actual authenticated map-tile validation remains OPEN until user's Cloud setup and restricted key. Normal launcher retains login; debug Meter UI Preview hosts the integration for development. No fake session or commissioning.

Primary sources checked2026-11-18:
- https://developers.google.com/maps/documentation/android-sdk/release-notes (20.1.0)
- https://developers.google.com/maps/documentation/android-sdk/config
- https://developers.google.com/maps/documentation/android-sdk/get-api-key
- https://developers.google.com/maps/documentation/android-sdk/policies
- https://developer.android.com/reference/android/location/LocationManager
- https://developer.android.com/develop/sensors-and-location/location/permissions/runtime

Validation update: final code/build/test and actual Howen GPS results are recorded in [map-gps-validation.md](map-gps-validation.md). Google Cloud key and authenticated map-tile checks remain OPEN.
