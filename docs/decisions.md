# NordCab Meter decision log v0.2

Date: 2026-11-18. Engineering decisions; no conformity or production acceptance.

| ID | Decision | Basis and consequence |
|---|---|---|
| ADR-001 revision 2 | Independent project/repository at D:/AndroidTestProjects/MeterApp; reserve com.nordcab.meter; debug com.nordcab.meter.dev | Latest user location supersedes proposed NordCabMeter and nested meter/. Old copy preserved; no driver/PAX/diagnostic sources copied. |
| ADR-002 revision 2 | Native Kotlin + Compose UI; API 30 minimum | Latest UI discussion supersedes XML. Original red-accent preference retained. Presentation has no authority over metering. |
| ADR-003 retained | Meter owns validated trip/measurement/fare state; phone requests and waits for durable outcome | Normal start/stop on phone; emergency tablet commands require explicit authorization and audit. Backend may detect discrepancies, never rewrite fare history. |
| ADR-004 retained | Display-only NOT_COMMISSIONED build | No commands, tariffs, fare engine, hardware SDK, database, payment or network implementation. Production capability requires separate acceptance design. |
| ADR-005 | Retain the user's generated AGP 9.2.1 / Gradle 9.4.1 / Compose BOM 2026.02.01 foundation | Avoid copying the old AGP 8 XML project over the user's starter. AGP built-in Kotlin; Compose compiler plugin 2.2.10 retained subject to actual build validation. Use installed Android Studio JBR 21 and SDK 37; record actual resolved tooling in build evidence. Dependency/license/security review remains a release gate. |
| ADR-006 | No release signing key or commissioned release | Debug signing is development only; release remains unsigned and NOT_COMMISSIONED. Exclude debug tooling by dependency configuration. No vendor keys. |
| ADR-007 | One app module now; explicit future domain/adapter boundaries | Do not create empty modules/interfaces or speculative SDK contracts. Extract domain as a pure Kotlin module with first domain behavior. |
| ADR-008 | Historical documentation imported with provenance; raw location logs remain private | All active instructions and architecture references resolve locally. Historical snapshots are identified, not silently rewritten. |

## Decisions still OPEN

GOV-02 certificate/hardware/firmware/software scope; GOV-03 authoritative counter and assessed engine boundary; GOV-04/FLT-03 accepted interruption behavior; GOV-06 current law at deployment; GOV-05 dispatch-centre responsibility. Also OPEN: phone transport and enrollment protocol, emergency authorization/reason policy, backend stack, PAX transport/provider reconciliation, tariff rounding/transitions/DST, offline authority expiry, hardware key storage/boot security and privacy retention.

Architecture below records the intended NordCab-owned engine boundary, conditional on GOV-03. No production fare engine may be implemented before its contract is reviewed and required decisions are agreed.

ADR-005 build reconciliation: the generated starter selected compile SDK 36.1 but pinned Core 1.19.1 and Lifecycle 2.11.0 require compile SDK 37 (AAR metadata evidence: [build-attempt-2.log](evidence/foundation-2026-11-18/build-attempt-2.log)). Select installed SDK 37; retain targetSdk 36 and minSdk 30. Enable resValues for the debug application label. This does not change supported runtime versions.


ADR-009: Inspect the merged artifacts, not just the source manifest. Remove the unused Compose UI test-manifest debug dependency (its exported generic test Activity is unnecessary for the activity-based test). Retain AndroidX automatic profile initialization and its DUMP-protected profiling receiver; it is a library maintenance endpoint, not a trip command. An attempted merge-removal triggered MissingClass lint and was reverted rather than suppressing lint. AndroidX core's internal application-scoped signature permission and non-exported startup provider remain. Debug-only Compose PreviewActivity is intentional and must be absent from release.

Android build references checked 2026-11-18: [AGP built-in Kotlin](https://developer.android.com/build/migrate-to-built-in-kotlin), [backup exclusions and OEM limitations](https://developer.android.com/identity/data/autobackup). SDK selection is backed by actual dependency metadata errors in the build logs. These are build/security references, not metrological acceptance.


ADR-010 � 2026-11-18: user selected splash then login as the first screens. Use the platform-compatible AndroidX splash and transient Compose login presentation. Authentication is not implemented and sign-in cannot commission a meter, create a shift or report success. See splash-login-v0.1.md for scope/acceptance and provisional fields.

ADR-011 — 2026-11-18: implement approved light main-screen presentation and on-demand estimator. Use an isolated debug preview launcher while authentication is OPEN; release login unchanged. Map illustration exists only in debug sources. No Navigation SDK or Google billing enabled. See main-screen-v0.1.md.

ADR-012 — 2026-11-18: user authorizes real Google map and foreground GPS. Android GPS_PROVIDER is supported by prior Howen diagnostic evidence. Add isolated map/GPS adapters, no billing-distance fallback. Separate local debug/release Maps keys, blank defaults; no Cloud project exists yet. Map integration remains reachable only from debug preview pending real authentication. See map-gps-v0.1.md.

ADR-013 — 2026-11-19: user requests stronger rear-passenger visibility. Widen landscape meter panel to440dp and increase fare/units/metrics typography; see passenger-display-v0.1.md. In-vehicle mounted visibility remains to be checked.

ADR-014 — 2026-11-19: remove fare card/setup badge; add tablet Start/Stop presentation and start-time Fixed/Flexible chooser referencing existing NordCab flow. No live trip transitions enabled. Phone normal-command architecture remains pending explicit tablet authority decision; see main-screen-revision-v0.1.md.

Evidence update2026-11-19: Howen's supplied reply and screenshot archived at docs/evidence/howen-response-2026-11-19/HOWEN-RESPONSE.md. POWER-LOSS-01 remains OPEN (GOV-04/FLT-03); OIML source decision GOV-03 remains OPEN. Regular checkpoints plus shutdown notification are the intended direction, not implemented recovery or assessor acceptance.

ADR-015 — 2026-11-19: implement supplied Stitch screen (docs/stitch-screen-v0.1.md). White40% console, slate text, two-row header, anchored controls/nav. Render actual uncommissioned/disconnected states instead of screenshot's unsupported commissioning/payment claims; preserve debug-only dummy values. User performs visual QA.

ADR-016 — 2026-11-19: implement supplied fare-estimate sheet; debug-only injected sample, edit invalidation, disabled real calculation/application pending services. No fare or trip authority change. See fare-estimate-ui-v0.1.md.

ADR-017 — 2026-11-19: replace simple tariff alert with supplied Configure Trip Parameters dialog. Passenger capacity and metered/fixed selection are disposable presentation drafts; sample rates debug-only and no assumed Maxi surcharge. Trip activation remains disabled. See tariff-screen-v0.1.md.

ADR-018: user requests UI polish; see ui-polish-v0.1.md. Configuration opens from Start only; displayed tariff remains authoritative/sample presentation, not an optimistic selection.

ADR-019: approved tariff behaviour implemented as isolated deterministic contract and debug reference catalogue; see tariff-contract-v0.1.md. Live billing, durable history and holiday rules remain gated.

ADR-020: NordCab-style 60% swipe controls, cancellation never confirms. Start opens tariff configuration, Stop disabled until authoritative trip exists. Trip-field source mapping in nordcab-trip-reference.md.

ADR-021: correct ADR-020 presentation to ONE full-width swipe control, Start when idle, Stop when acknowledged active. Reusable state-driven component tested for both actions. Current preview remains idle because authoritative trip activation is not implemented. No separate disabled Stop shown.

ADR-022: isolated boot-aware trip duration component, monotonic elapsedRealtime adapter and immutable checkpoint contract. No live start, persistence or automatic reboot recovery; see trip-duration-v0.1.md.

2026-11-20 UI-07 presentation refinement: user requested bold, blacker fonts. Set Material text styles bold and darken main/estimate/tariff text to near-black; retain semantic button/accent colours. No business logic change.

ADR-023: debug-only foreground pulse bench integrates raw Howen adapter, explicit test calibration, duration and day reference fare; private evidence trace and explicit interruption/fault. Production trip coordinator remains independent pending contracts. See pulse-bench-v0.1.md.

ADR-024: NordCab-referenced History, Shift and Payments Compose presentation; injected debug-only sample records, empty release defaults and unavailable operational actions. More opens workspace including Payments. See operations-screens-v0.1.md.
