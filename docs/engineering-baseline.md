# NordCab Meter engineering baseline v0.2

Date: 2026-11-18. Status: development foundation. Architecture proposal for future domain work; not an approved metrological specification.

## Scope and acceptance

This increment establishes the independent Compose project, identity, non-commissioned screen, documentation and static capability boundaries. ENG-F01–F04 continue the old foundation IDs with fresh evidence required for this artifact; ENG-F05–F07 add documentation, release and configuration checks. See acceptance.md. Related parent IDs: ARC-01/02/03, SEC-05 and OPS-02. GOV-02/03/04/06 remain OPEN.

Outcomes: buildable debug APK; separate development identity; no billing/start/payment capability; no network, location or hardware permissions; backup and cleartext disabled; self-contained rules and architecture. Physical Howen runtime validation remains separate.

## Authority and system boundaries

```mermaid
flowchart LR
    Phone[Driver phone] -->|authenticated request| Command[Command adapter]
    Emergency[Emergency tablet UI] -->|authorized and audited request| Command
    Command --> Coordinator[Serialized trip coordinator]
    Howen[Howen adapter] --> Measurement[Measurement validation]
    Measurement --> Domain[Pure Kotlin fare domain]
    Domain --> Coordinator
    Coordinator --> Store[Transactional journal and outbox]
    Store -->|committed state| UI[Compose passenger and driver display]
    Store -->|durable outcome| Command
    Store <--> Sync[Sync adapter]
    Sync <--> Backend[Tenant scoped backend and dashboard]
    Coordinator --> Payment[Separate payment coordinator]
    Payment <--> PAX[PAX provider adapter]
```

Only Compose presentation exists today. Other boxes are design boundaries, not implemented modules or SDK guarantees. Backend is intended as a modular application initially serving one company. Driver framework and phone transport are not selected. PAX transport must be inspected before reuse.

Future packages/modules: domain (units, state and deterministic fare), application (serialized coordination), hardware (vendor adapter), data (journal/configuration/outbox), commands (authentication/transport), sync, payments and ui. Domain depends on none of Android, Compose, vendor SDK, database or network. Activities only host UI. UI lifetime/recomposition never starts measurement, commits a trip or sends a payment.

## Measurement contract to resolve before implementation

Record raw counter fields, adapter/firmware identity, counter generation, boot identity, same-boot monotonic observation time and separately validated wall-clock metadata. Identify source units and conversion version explicitly. Missing raw data stays missing. Counter ordering, wrap, resets, age/quality and collection failure must be explicit outcomes, never silently clamped.

GOV-03 is OPEN: ordinary Pulse and converted OIML differ by about 0.6% in our bench observation. Vendor demo division by two is evidence of a sample conversion, not authority to bill. Arrival counts cannot be the clock. Android reboot broke observed continuity; no GPS/time estimate reconstructs uncounted distance. No independent MCU or persistent Datahub counter is assumed. See the local bench report.

Within-boot duration uses monotonic time paired with boot identity. Boot mismatch or invalid time evidence enters uncertainty. Calendar tariffs use a separately validated wall clock, Europe/Oslo and explicit DST rules. Clock adjustment policy and maximum accepted measurement age are OPEN; no hard-coded guessed thresholds.

## Domain values and configuration

Proposed values: Currency + integer minor units; raw PulseCount; exact rational distance conversion with explicit scale; monotonic milliseconds/nanoseconds with boot identity; validated Instant and Europe/Oslo schedule. Use checked overflow and specified rounding. No floating-point accumulated billable money.

Each trip binds immutable tariff, calibration, engine/schema and settlement-policy versions plus authoritative identity. Authenticated configuration has validity and rollback protection. Mid-trip configuration transition, parallel time/distance rules, minimums, extras, offered/fixed-price comparison and rounding need verified examples and approval before implementation. No demo tariff or bench K becomes a default.

## Proposed state machines and invariants

| Machine | Intended transitions | Invariants / unresolved policy |
|---|---|---|
| Commissioning | NOT_COMMISSIONED -> READY; READY -> OUT_OF_SERVICE; service -> revalidated READY | Current source has no READY path. Enrollment, authorized config and readiness evidence are required by future design. |
| Shift | CLOSED -> OPEN -> CLOSING -> CLOSED | No close while active trip or unresolved payment without separately designed disposition. Assignment and reconciliation requirements OPEN. |
| Trip | IDLE -> ACTIVE -> STOPPED -> FINALIZED | One active trip. STOPPED charging behavior and legal display mapping require assessment; do not equate this outline with legal acceptance. Final result persisted before payment. |
| Measurement | HEALTHY -> UNCERTAIN/FAULT | Preserve readings and last confirmed state. No automatic return to billing. Resumption/abort/customer treatment remains GOV-04/FLT-03 OPEN. |
| Payment | NOT_REQUESTED -> PENDING -> APPROVED/DECLINED/CANCELLED/UNKNOWN; UNKNOWN -> reconciled provider outcome | Timeout is UNKNOWN. Do not create a new attempt to hide uncertainty. Refund/reversal separate linked records. |

No state machine is implemented here. Reboot, supply drop, service failure, process death and extended power loss are distinct fault scenarios. Safe display does not prove accepted recovery. Emergency controls use the same serialized command path; role, reason and actor audit are mandatory design inputs, not a bypass.

## Durable command and transaction contract

Proposed envelope fields: protocol version, unique command ID, authenticated actor/device identity, company/vehicle/meter binding, expected trip ID/revision, command type/payload, freshness/replay data. Identity strings alone confer no authority. Transport/security protocol and offline freshness rules remain OPEN; use reviewed standard cryptography.

Authenticate and authorize before command acceptance. Serialize critical transitions. In one transaction record command ID and payload digest, expected revision, accepted/rejected outcome, state/event changes, baseline/configuration snapshot and outbox entries. Same ID + same authenticated request returns the durable outcome; same ID + different payload is a conflict. Duplicate stale stop must never affect a different trip. Persist rejection semantics without allowing unauthorized input to mutate trip history or cause unlimited storage growth.

Acknowledgement follows commit only. Crash before commit: no success; retry re-evaluates. Crash after commit before reply: retry returns the stored outcome. Storage error: no success acknowledgement, explicit fault. Exact WAL/fsync, concurrency, schema and crash-test plan must be selected before implementing persistence. UI observes committed state only.

## Synchronization and payment boundaries

Outbox and authoritative state commit together. Upload stable event IDs, aggregate revision, schema and payload digest. Backend deduplicates under enrolled tenant/device scope and acknowledges after its commit. Divergent content or sequence gaps are explicit conflicts; no last-write-wins overwrite of fare history. Network loss queues work within approved storage/authority limits. Backend restore/replay and local queue exhaustion require tests.

Payment starts from persisted final result and independently determined payable amount. Persist attempt/reference before dispatch. Verify provider, terminal, amount, currency and original attempt on response. Lost response is UNKNOWN pending provider-supported reconciliation. No PAN/PIN/CVV storage. Existing driver PAX code remains untouched until transport, dependencies, license and tests are reviewed.

## Security, privacy and release

See threat-model.md. Every backend API/query/export/background task enforces tenant authorization. Device enrollment/revocation, key rotation, supported Keystore, boot/root status and firmware update capabilities need evidence. Local hash chains alone cannot resist privileged rewriting. Define server anchors/archives and service access before claims of tamper detection.

Foundation requests no network, location or hardware permissions and has no secrets or data collection. AndroidX adds an application-scoped signature permission for its internal non-exported receiver compatibility guard. This is not a business command endpoint. Both backup formats exclude app data; actual OEM backup/transfer behavior remains a hardware test. Future retention, international support access, route collection and accounting obligations need a field-specific policy and applicability review. Current source documents are historical research, not reverified law.

Debug identity differs from reserved release identity. Current release is unsigned, non-debuggable and not commissioned. Before real releases require controlled keys, dependency/license/security review, artifact/source/toolchain hashes, migration/restore tests, secure update/anti-downgrade contract and staged operational rollout. Never replace an active meter mid-trip. No fleet deployment in this task.

## Next increment

Review and agree the domain/command/state specification, independently calculated examples and threat dispositions. Then implement a pure Kotlin domain and durable idempotency in small tested increments using explicit simulated inputs. Hardware, payment and network adapters follow resolved contracts. acceptance.md maps expected future tests; no planned test is reported as passed.


## Presentation update � 2026-11-18

User selected splash then login. Launcher now renders the [splash/login presentation](splash-login-v0.1.md) rather than the commissioning placeholder. Meter remains NOT_COMMISSIONED; there is no authentication, enrollment or shift-start implementation. No authority/state/security boundary changed.

## Main-screen presentation — 2026-11-18

The light console and estimate panel are composable presentation components. The map is an injected composable surface. The debug-only MeterPreviewActivity supplies an original schematic illustration and sample position; it does not create a session or connect to any service. There is no release entry to this preview. Authenticated navigation and provider contracts remain OPEN. See main-screen-v0.1.md and ADR-011.

## Map and foreground GPS increment — 2026-11-18

ADR-012 authorizes real map and location display. Google Maps20.1.0 is isolated in maps/; Android LocationManager GPS_PROVIDER in location/ behind LocationSource. New internet/network-state/fine/coarse permissions supersede the historical no-permissions foundation boundary for this scope only. No background tracking, trip state, tariff logic or fare-distance fallback. The debug preview now hosts this real integration rather than sample-map code; ordinary splash/login and authentication gate remain. Provider failures must be visible. Google Cloud setup and actual Howen validation remain OPEN; see map-gps-v0.1.md and google-maps-setup.md.
