# NordCab Meter engineering baseline v0.1

Date: 2026-11-18. Status: development foundation, NOT a commissioned taximeter.

## Decisions recorded before implementation

- ADR-001: independent Gradle project in `meter/`; production application ID reserved as `com.nordcab.meter`, development ID `com.nordcab.meter.dev`. Existing driver and diagnostic apps remain independent. No release signing key is created.
- ADR-002: native Kotlin, XML views, Android 11 minimum. Reuse the installed project's pinned AGP 8.13.2, Kotlin 2.2.10 and Gradle 8.14.4 toolchain. No Howen, payment, network or database dependency until its boundary is implemented and reviewed.
- ADR-003: mobile commands are requests. The meter commits authoritative transitions before acknowledging. Backend stores synchronized records and manages authorized configuration, not live fare ticks.
- ADR-004: current build is permanently not commissioned. It has no start/stop entry point, measurement service, billing calculation or network permission. A production capability gate will require a separate design and evidence review.

## Target architecture (incremental, not implemented)

Driver app -> authenticated command adapter -> serialized trip coordinator -> transaction journal/outbox.
Howen adapter -> validated measurement stream -> deterministic domain fare engine -> journal and passenger display.
PAX adapter -> independent payment state/reconciliation. Backend synchronization -> tenant-scoped APIs.

Keep domain logic free of Android and vendor classes. Add modules when they enforce real boundaries; avoid empty abstraction scaffolding.

## Proposed states requiring detailed transition review

Commissioning: NOT_COMMISSIONED -> READY only after authorized configuration, enrollment and measurement checks.
Trip: IDLE -> ACTIVE -> FINALIZED; interrupted/ambiguous measurement -> MEASUREMENT_FAULT. No automatic fault-to-active transition. Recovery policy remains OPEN pending assessment.
Payment: NOT_REQUESTED -> PENDING -> APPROVED / DECLINED / UNKNOWN. Reconcile UNKNOWN before any new charge attempt. Finalized trip and approved payment are separate facts.

This is a design outline, not authorization to implement unreviewed fare/recovery behavior.

## Trust boundaries

Phone, network and driver input are untrusted. Authenticate device/company/vehicle/driver identity and authorize commands on the meter and backend. IDs alone do not establish identity. Replay protection and idempotency must survive process death. Protect configuration and signing keys separately from operational user access.

Local Android compromise remains a threat. Keystore/verified-boot properties require physical verification. No encryption, audit or integrity capability is claimed by this empty foundation. Backup disabled and cleartext disabled are initial settings, not comprehensive security.

## Foundation acceptance register

These engineering IDs supplement, and do not close, the parent regulatory register.

| ID | Acceptance | Evidence/status |
|---|---|---|
| ENG-F01 | Standalone Kotlin project; distinct development identity; driver build untouched | VERIFIED: assembleDebug passed 2026-11-18; merged manifest has com.nordcab.meter.dev |
| ENG-F02 | Launch screen clearly states not commissioned and cannot initiate a trip | Source implemented; device verification pending |
| ENG-F03 | No network permission or command receiver; allowBackup=false and usesCleartextTraffic=false | VERIFIED in merged debug manifest 2026-11-18; newer-Android extraction rules remain follow-up |
| ENG-F04 | Requirements, boundaries and blockers documented before fare implementation | This document; review ongoing |

## Unresolved production gates

Parent GOV-02: exact certificate scope and software/hardware coverage.
Parent GOV-03: authoritative pulse source and fare-engine boundary; ordinary/OIML discrepancy and ordering/reset semantics.
Parent GOV-04: Android reboot measurement gap and accepted interruption behavior.
Parent GOV-06: current law/applicability freeze and assessment route.
Additional work: authenticated mobile transport, durable state machine, tariff/rounding specification, PAX transport review, hardware security audit, privacy retention and tenant-scoped backend design.

Evidence: `../../diagnostics/v5/evidence-2026-11-17/RESULTS.md`. The bench tests are not calibration. No GPS gap repair or assumed independent Datahub counter.

## Next milestones

1. Define and review domain units, fare examples and durable command/state contracts.
2. Implement tested persistence and command idempotency with simulated inputs isolated from release builds.
3. Integrate Howen after its measurement contract is confirmed; extend physical fault tests.
4. Integrate protected configuration, pairing/backend and existing PAX transport in scoped increments.
5. Independent review, conformity evidence and controlled commissioning before fleet use.

## Foundation validation — 2026-11-18

`assembleDebug` and `lintDebug` completed successfully using JDK 17 and the installed Android SDK. Lint: 0 errors, 5 warnings (OldTargetApi, newer Gradle available, DataExtractionRules, Overdraw, MissingApplicationIcon). Keep the pinned working toolchain for this foundation; evaluate upgrades explicitly. Resolve backup rules and visual warnings before wider device testing/distribution.

Merged manifest inspected: development identity, minSdk 30, targetSdk 36, no permissions or command receivers, backup/cleartext disabled. Debuggable is intentional for this development artifact, not a release claim.

APK: `app/build/outputs/apk/debug/app-debug.apk`. Report: `app/build/reports/lint-results-debug.html` (generated, not committed). No unit tests were added to the display-only shell. No device installation, runtime/UI test, fare test or conformity test was performed for this app. ENG-F02 remains awaiting physical screen verification.
