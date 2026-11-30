# Foundation acceptance and verification map v0.2

2026-11-18. Initial status below is IMPLEMENTED or OPEN until validation.md records actual outcomes for this project. None is assessor ACCEPTED. Old XML build results do not verify this Compose artifact.

| ID | Acceptance | Verification / related requirements |
|---|---|---|
| ENG-F01 | Independent Kotlin/Compose project, com.nordcab.meter.dev debug identity, API 30+, original projects untouched | assembleDebug and APK manifest; ARC-01, OPS-02 |
| ENG-F02 | Red-accent, readable NOT_COMMISSIONED display; no start/stop/payment actions | Source review plus Howen portrait/landscape, font scaling and process recreation checks; physical validation OPEN |
| ENG-F03 | No network/location/hardware permissions, business services or command endpoints; AndroidX signature guard and DUMP-protected profiling receiver only; backup and cleartext disabled | Inspect debug and release APK manifests and packaged backup XML; SEC-05. OEM transfer test OPEN |
| ENG-F04 | Versioned authority/state/measurement/security design precedes domain implementation | engineering-baseline.md, decisions.md and threat-model.md; ARC-01/02/03. Detailed contracts remain OPEN |
| ENG-F05 | Local instructions and reference evidence with provenance | Check reference existence/hashes and preserved imported statuses; no dependency on sibling projects |
| ENG-F06 | Release is unsigned, non-debuggable, without simulator/interactive-tooling or test dependency | assembleRelease, APK signature/manifest and releaseRuntimeClasspath inspection; no production key generated |
| ENG-F07 | Build/lint outcomes and limitations recorded for this exact foundation | validation.md, logs and APK hash; no trivial template test counted as domain assurance |

## Future requirement-to-test mapping (all OPEN)

| Requirement IDs | Required next evidence |
|---|---|
| ARC-01/02, TRP-01/02/03/04/06 | Reviewed states/invariants; pure-domain tests; duplicate/replay/reorder/wrong-trip tests; transactional commit and kill-at-write-boundary tests |
| GOV-03, FLT-01/02/03/04/05/07 | Written vendor counter contract; independently referenced pulse matrix; process/service/OS/power/load tests; accepted interruption policy |
| GOV-02/06 | Exact certificates/annexes/configuration and current primary-source clause applicability review |
| DAT-03/04/05/06/07, REC-05/06 | Outbox/server commit deduplication; divergent payload and tenant-conflict tests; offline exhaustion, schema migration and restore/replay |
| PAY-01/02/03/04/06 | Inspect existing PAX integration and provider contract; reconcile original payment after timeout; forged approval, wrong amount and duplicate attempt tests |
| SEC-01/02/03/04/05/07 | Device boot/key capability evidence; storage/export/log inspection; TLS, forged intent, credential revocation and attack scenario tests |
| OPS-02/03/04/05 | Signing continuity, assessed-change review, anti-downgrade, interrupted migration/update, maintenance and staged rollback tests |

Priorities and owners remain in meter-app-requirement-register.csv. This scoped mapping does not replace a complete clause-to-test matrix. Imported legal/engineering requirements stay OPEN until evidence and review are attached.


## Splash/login increment — 2026-11-18

ENG-F02 launch-content acceptance is superseded by ENG-UI01–04 in [splash/login v0.1](splash-login-v0.1.md). The launcher now shows login after the branded splash; commissioning remains blocked. Login controls may edit transient input and visibility but cannot authenticate or operate the meter. Historical foundation build evidence remains a snapshot, not verification of the current artifact.

## Main-screen increment â€” 2026-11-18

ENG-UI05â€“08 are defined in [main-screen-v0.1.md](main-screen-v0.1.md); evidence and limitations in [main-screen-validation.md](main-screen-validation.md). This implements presentation, not commissioning, map services, tariff estimation or driver authentication. Imported requirement statuses remain unchanged.

## Map/GPS increment â€” 2026-11-18

ENG-MAP01/02, ENG-GPS01/02 and ENG-PRV01 are specified in map-gps-v0.1.md. Previous no-network/location-permission assertions are historical snapshots and are superseded for authorized foreground map/GPS display. No production authentication or commissioning gate is removed. Actual outcomes will be recorded in map-gps-validation.md; hardware and authenticated map-tile tests remain OPEN without device/key.

Tariff presentation increment 2026-11-19: ENG-UI05/07/08 presentation extended by tariff-screen-v0.1.md and ADR-017. Build/unit/lint and test-compilation evidence recorded; device/visual validation pending. Operational tariff, authority and commissioning requirements remain OPEN.

Trip duration ENG-TIME01/02/03: implemented and JVM-tested per trip-duration-v0.1.md; Android reader and durable recovery integration remain unverified. GOV-04/FLT-03 remain OPEN.

ENG-UI12/13/14 History/Shifts/Payments presentation implemented per operations-screens-v0.1.md and ADR-024; build/unit/lint verified, device interaction validation pending connection. Operational storage/shift/payment acceptance remains OPEN.
