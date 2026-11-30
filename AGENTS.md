# NordCab coding rules

Effective: 2026-11-18. Read this file before every implementation task in this repository.
These are project engineering rules, not a claim of regulatory compliance. Explicit later user decisions take precedence; record resulting architectural changes rather than silently diverging.

## 1. Scope and decisions

- Build a NEW, separate native Kotlin Android meter application for the Howen AT5 V5. Do not turn the existing driver app or `diagnostics/v5` into the production meter. Choose and document its project location and application ID before creating it.
- Preserve the existing app and working PAX integration. Reuse code only after inspecting its assumptions, dependencies, licensing and tests. Never copy vendor demo signing keys.
- Normal trip start/stop originates from the driver mobile app. The Howen meter authenticates, validates, persists and acknowledges commands and owns the authoritative trip/fare state. The phone displays acknowledged state, not optimistic billing success. Provide explicitly designed emergency tablet controls with audit records.
- Keep driver app, meter, backend/dashboard and diagnostic tools separate. Do not choose a driver cross-platform framework or replace a working payment transport without evidence and an explicit architectural decision.
- Design backend contracts for future multi-company operation, initially serving our own company. Prefer a modular application over premature microservices.
- No unrelated refactoring, framework migration, feature expansion or production deployment as part of a narrow task.

## 2. Before implementation

- Inspect existing code and applicable nested instructions. Read the relevant requirements and evidence, not just this file.
- State the feature scope, affected requirement IDs, acceptance criteria and unresolved assumptions. Create missing requirement IDs before implementing safety-critical behavior.
- Maintain a versioned engineering specification and decision log. Agree on the initial architecture, measurement contract, state machine and security boundaries before implementing the production fare engine.
- If a decision depends on missing vendor/assessor evidence, isolate the integration behind an interface and mark the dependency OPEN. Continue independent work; do not invent SDK calls, legal requirements or hardware guarantees.
- For a new meter repository, copy these instructions there before coding. Instructions here do not automatically apply outside this directory tree.

## 3. Evidence and conformity

- Consult `docs/meter-app-master-checklist.md`, `docs/meter-app-requirement-register.csv`, `docs/norway-taximeter-requirements.md` and `docs/evidence/howen-v5-2026-11-17/RESULTS.md` when applicable. Check file existence and report missing references.
- Earlier architecture prose is historical where it conflicts with section 1 or measured hardware evidence. Do not silently follow the old reuse-existing-app/tablet-only-control plan.
- Distinguish legal obligations, assessor interpretations, vendor claims, observed tests and our engineering choices. Maintain source URL, provision, retrieval date, applicability and test evidence for regulatory requirements.
- Verify current primary Norwegian/EU sources when making regulatory decisions. Norway is the first deployment; other European countries need their own applicability review. MID/OIML references alone do not establish deployment permission everywhere.
- Howen/customer certification does NOT automatically certify NordCab. Record exact hardware, firmware, software, certificate/annex and installation scope.
- Never claim production readiness, certified accuracy, complete compliance or an uncrackable application from unit tests or a successful demo.

## 4. Measurement and fare correctness

- Isolate Howen SDK calls in a hardware adapter; keep the deterministic fare engine independent of Android UI, network and payment code.
- Ordinary Pulse and converted OIML readings differed by approximately 0.6% in our bench observations. This is an interface discrepancy, not a calibrated accuracy result. Confirm authoritative counter, units, conversion, reset/wrap and callback ordering with Howen before billing use.
- Preserve raw readings, timestamps, counter generation and conversion version as appropriate for reproducible evidence. Do not silently clamp, discard or reinterpret anomalies to make totals agree.
- An app force-stop test showed cumulative counting continued. Full Android reboot reset the observed counter; missed pulses cannot be reconstructed by app code. Do not assume an independent MCU, persistent CAN Datahub counter or GPS replacement.
- Use explicit units and checked arithmetic. Monetary values use integer minor units or exact decimal arithmetic with specified rounding; never floating-point accumulation for billable money.
- Tariffs and calibration are versioned, authenticated, access-controlled and auditable. Freeze the applicable configuration for each trip and define authorized transitions. Demo tariffs and bench K-factors must never become production defaults.
- Define time/distance charging, minimums, supplements, tariff transitions, rounding and Europe/Oslo calendar/DST behavior from verified requirements. Do not assume threshold-based waiting replaces parallel charging.
- Use monotonic time for within-boot durations and separately validated wall time for calendar rules. Detect reboot and clock changes; do not calculate elapsed duration across boots from unrelated monotonic clocks.

## 5. State, persistence and recovery

- Define explicit trip, shift, payment and fault state machines with allowed transitions and invariants. Serialize critical transitions and persist them transactionally before reporting success.
- Commands carry unique IDs, authenticated sender/device/vehicle/company identity and replay protection. Retries and duplicate/out-of-order messages must not start two trips, stop the wrong trip or charge twice.
- Persist the active-trip baseline, tariff/calibration versions, relevant measurements, command outcomes and audit events. Define acknowledgement and crash behavior around each durable write.
- Work offline within documented operational rules. Use durable outbox synchronization, server deduplication and explicit conflict handling; never let backend retries overwrite authoritative fare history.
- On measurement interruption, counter anomaly or uncertain recovery: preserve evidence and enter an explicit fault/uncertain state. No invented distance or silently seamless billing. Final recovery policy requires assessment acceptance; a fault screen alone is not proof of compliance.
- Keep payment state separate from trip state. A timeout means UNKNOWN until reconciled with the provider. Never automatically retry an uncertain charge as a new transaction.

## 6. Security and privacy

- Maintain a threat model covering malicious drivers, stolen devices, replay, backend compromise, cross-company access, physical access and software/configuration tampering. Use OWASP MASVS/MASTG and ASVS as engineering checklists, not certificates.
- Enforce authorization and tenant scope server-side on every relevant API, query, export and background task. Never trust company IDs, fare totals or role claims merely because a client supplied them.
- Use least privilege, device enrollment/revocation, authenticated mobile-to-meter commands and protected credential storage. Prefer supported Android Keystore facilities; verify hardware-backed capability rather than assuming it.
- Use TLS with normal certificate validation. No trust-all clients, embedded production secrets, shared fleet passwords or custom cryptography. Define key rotation, recovery and revocation.
- Audit privileged operations and configuration changes. Make tampering detectable with a documented mechanism and protected keys/server records; a local hash chain alone cannot prevent privileged rewriting.
- Minimize personal/location data; specify purpose, access, retention, deletion and required accounting retention before collecting it. Keep credentials, card details and unnecessary precise coordinates out of logs and reports.
- Keep PAN/PIN/CVV handling inside the approved PAX/provider boundary. Store only the necessary provider references and permitted receipt data.
- Separate development/test/production credentials, endpoints and signing. Release builds exclude simulation controls, debug exports and test bypasses. Verify release configuration; obfuscation is supplementary protection only.
- Validate actual verified-boot, root/debugging, firmware and update capabilities on Howen. Document limitations rather than claiming app code can secure compromised hardware.

## 7. Code and testing discipline

- Use clear Kotlin types, lifecycle-aware coroutines, structured concurrency and explicit error handling. No business logic in Activities, blocking I/O on the UI thread, swallowed exceptions or unbounded background loops.
- Keep vendor integration, domain logic, persistence, synchronization and UI separated with small testable interfaces. Use dependencies only when justified; pin versions and review licenses/security advisories.
- Test behavior and invariants, not implementation trivia. Fare changes require independently calculated expected cases, rounding/boundary cases and tariff/time transitions.
- Test duplicate/replayed commands, authorization/tenant isolation, interrupted writes, offline synchronization, payment uncertainty, app kill, reboot and counter resets where affected.
- Hardware validation must cover supported pulse ranges, repeated/long-duration runs, load, screen-off, power faults and real vehicle behavior. Use traceable reference equipment for accuracy claims; the ZK-PP1K is a bench stimulus, not assumed calibrated reference equipment.
- Record device/firmware/app versions, configuration, expected/actual results, raw evidence and limitations. Keep simulation and physical-device results clearly labeled.
- Run relevant build, lint and tests; record actual outcomes. Never say a check passed if it was skipped, blocked or only planned. Investigate failures rather than weakening assertions to obtain green results.

## 8. Delivery gates

- Every change must be reviewable, scoped and linked to acceptance evidence. State what changed, tests run, remaining risks and open blockers.
- Before fleet release: signed reproducible/versioned artifact, controlled signing keys, migration/restore tests, monitored staged rollout, update compatibility and rollback/recovery plan. Never replace an active meter mid-trip; define secure maintenance/update states.
- Protect regulated software/configuration changes and prevent unauthorized downgrade. Confirm which changes require reassessment before distribution.
- Production deployment requires resolved measurement/recovery acceptance, applicable conformity/installation requirements, security review and operational readiness. Do not label development builds production-approved.
- Keep backup/restore drills, incident handling, revocation, support diagnostics and vulnerability updates in the operational plan.
- Update requirements status only with linked evidence. OPEN, IMPLEMENTED, VERIFIED and ACCEPTED are distinct; successful implementation is not assessor acceptance.


## MeterApp local foundation decisions — 2026-11-18

- This independent repository is D:/AndroidTestProjects/MeterApp. Read docs/engineering-baseline.md, docs/decisions.md and docs/acceptance.md before implementation.
- Kotlin + Jetpack Compose replaces the earlier XML UI decision. Compose only renders presentation; it must never own billing, measurement, persistence or payment side effects.
- Reserved production ID com.nordcab.meter; debug ID com.nordcab.meter.dev; Android 11/API 30 minimum.
- Current app is a display-only, not-commissioned foundation. Do not add billing or unlock commissioning using placeholder contracts.
- Imported documents are historical source material. docs/reference-index.md states precedence and provenance. Never transfer verification from the old XML APK to this app.
- Preserve the existing driver, PAX integration, diagnostic project and old meter copy. No dependency on those projects is needed to build this app.

- Splash/login presentation is now the launcher (docs/splash-login-v0.1.md). Input/visibility controls are presentation only; sign-in must remain unavailable until the authentication/enrollment contract is implemented and verified. Do not simulate successful login or commission the device from this UI.

- ADR-012 authorizes Google Maps and foreground GPS display. This replaces the historical no-network/location-permission boundary only for map/GPS UI. GPS must never be used as billable distance or silently replace Howen pulse measurements. Read docs/map-gps-v0.1.md for privacy, lifecycle and freshness rules.

- Before measurement-source, power-loss, shutdown or reboot-recovery work, read docs/evidence/howen-response-2026-11-19/HOWEN-RESPONSE.md (HOWEN-RESP-2026-11-19, POWER-LOSS-01; GOV-03/GOV-04/FLT-03 OPEN). Saving counts preserves known distance; it cannot recover unrecorded pulses.
