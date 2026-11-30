# NordCab: Howen tablet system architecture

Date: 2026-10-30

Status: Proposed implementation blueprint. This document describes the target system; vendor capabilities and production payment support are not yet verified. No application behavior is changed by this document.

## Norway requirements update (2026-11-02)

Read [Norway requirements and Howen assessment](norway-taximeter-requirements.md) alongside this proposal. That sourced inventory takes priority where this generic architecture needs qualification:

Supplier clarification: Howen's OIML work used its internal software, while a customer obtained MID certification using that customer's software. Neither establishes coverage of NordCab. Supplier states app-only restarts preserve pulse counting, but OS restarts interrupt counting and may lose distance; backup power is intended for safe saving/shutdown. The detailed review and validation gates are recorded in the linked requirements document. Do not promise reconstruction of uncounted pulses or assume an independent meter processor exists.

- Applicable Norwegian parallel pricing uses time and distance throughout the trip; the current threshold-based waiting/distance calculation is not evidence of that behavior. The preview's illustrative tariffs are not production rules.
- Power recovery must distinguish a temporary supply dip from a longer supply failure, following the instrument requirements and certified implementation. Do not assume every interrupted running fare can be resumed.
- Customer receipts, sequential shift reports, lifetime meter totals, GNSS routes, protected changes, peripheral interlocks and dispatch-centre integration need explicit acceptance evidence.
- Howen's advertised MID/OIML status does not establish certificate coverage for NordCab. Obtain the certificate/annexes and identify whether the supplied protected fare engine or our application owns regulated calculation.
- PAX connection and successful test-card payments have been confirmed by the owner. Preserve that integration; production recovery and conformity evidence still need verification.

The earlier pilot estimates are not a commitment to complete every conformity requirement within the same period. Freeze software scope and dates after resolving the certificate boundary and the requirements matrix.

## Existing Howen materials: verified review

The Howen materials are already available locally; do not ask the owner to obtain the same SDK/sample again:

- `C:/Users/Administrator/Downloads/Howen/AI Taxi Demo App/AT5V5 AITaxi Demo APP User Manual_20241104.pdf`
- `C:/Users/Administrator/Downloads/Howen/AI Taxi Demo App/AT5_V1V2V5_V1.9.zip`

The PDF is a 12-page AI Taxi demo guide covering face registration, driver identification, passenger detection, settings and SDK activation. It is not, from its extracted text, a fare/tariff integration specification. Its firmware/activation instructions are reference information for that demo, not authorization to upgrade or activate the purchased device.

The ZIP contains a demo APK and a nested RAR with the `TestTool` Android sample project, `app/libs/Howen.jar`, and hardware examples. `OimlActivity.java` uses `HowenManager.create(...)`, `setOimlCallback(...)`, and `onOimlPluseChanged(int distance_pulse, long total_distance_pulse, long distance_pulse_width)`. Its distance calculation uses a pulse-count conversion and a stored calibration key. Its StartCount/StopCount methods change local sample counting state; they do not establish vendor trip-start/trip-stop commands. Do not copy calibration assumptions into production without validating their units and behavior on the purchased configuration.

Consequently, the meter-command and final-fare ownership model below is a conditional target, not a proven hardware contract. Two possible implementations remain:

1. If the supplied meter software exposes authoritative trip/fare/tariff APIs, integrate those through the meter adapter and use its final fare.
2. If the supplied interface exposes pulse/distance data only, integrate a Howen distance source and keep a separate NordCab trip coordinator and fare engine. Confirm vendor support, calibration, and suitability for the intended deployment before treating that combination as a production taximeter. Do not assume the tablet automatically computes tariff fares.

Hardware arrival is needed to verify SDK compatibility, permissions, pulse delivery, calibration, restart behavior and which meter software is actually installed. Further vendor questions should target these specific gaps rather than request the same sample package again.

## 1. Product decision

Run one native Kotlin Android application directly on the Howen AT5 V5. Reuse the existing project and its XML tablet layouts. The driver operates trips, tariffs, shifts, payments, and history from the vehicle's tablet. A separate iOS application is outside the initial scope. An optional browser-based management dashboard can use the backend later.

Keep the first deployment simple: one Android app, one backend application, one backend database, and vendor integrations. Do not introduce microservices or a UI framework migration for this release.

Howen's product page advertises Android 11 and app support. The purchased unit's firmware, APK installation permissions, Google services, display configuration, meter software, and integration rights must be checked on the physical device. The page does not establish a start/stop/tariff SDK contract. The meter subsystem could be vendor software on the same tablet or a separately connected component; confirm the supplied configuration before selecting a transport.

## 2. System overview

```mermaid
flowchart TB
    Driver[Driver] --> UI[NordCab tablet screens]
    subgraph Tablet[Howen AT5 V5 Android tablet]
        UI --> App[Trip and shift coordinator]
        App --> MeterAdapter[Howen meter adapter]
        App --> PaymentAdapter[PAX payment adapter]
        App --> Local[(Room database: trips, commands, payments, outbox)]
        Local --> Sync[Background sync worker]
        MeterAdapter <--> Meter[Vendor meter subsystem: deployment to confirm]
    end
    PaymentAdapter <-->|Provider-supported interface: to confirm| PAX[PAX terminal]
    PAX <-->|Provider-managed payment processing| Acquirer[Payment provider]
    Sync <-->|HTTPS API| Backend[NordCab backend]
    Backend --> DB[(Server database)]
    Admin[Optional management dashboard] --> Backend
```

Arrows represent logical responsibilities, not a confirmed cabling or networking arrangement. Meter and payment adapter transports are chosen only after reviewing the actual vendor interfaces. The backend normally stores records and configuration; it is not required for every trip-control command.

## 3. Ownership of information

| Information | Authority | NordCab responsibility |
|---|---|---|
| Meter running/stopped state | Supported meter subsystem | Issue supported commands, verify acknowledgements, reflect actual state |
| Metered distance and final fare | Verified vendor meter output | Display, persist, reconcile; never silently substitute phone GPS fare |
| Desired tariff configuration | Authorized backend configuration | Download versioned configuration; request supported activation |
| Actually applied tariff | Meter acknowledgement/readback | Record effective tariff ID/version and any mismatch |
| Card payment outcome | Payment provider/terminal through its supported interface | Validate and correlate result; persist approved/declined/unknown outcome |
| Cash receipt confirmation | Authorized driver action | Record method, amount, actor, and time separately from terminal approval |
| Active trip and pending operations | Durable tablet database plus device readback | Restore and reconcile after restart |
| Synced history and fleet access | Backend | Authenticate, enforce company boundaries, deduplicate writes, report aggregates |

Money is stored as integer minor units with currency and explicit vendor rounding rules, or as an exact decimal representation if required by the meter. Existing Double-based fare models need a controlled migration. Preserve vendor raw units, timestamps, and identifiers to explain conversions.

## 4. Android application structure

Retain Kotlin, Room, Hilt, coroutines, Retrofit/OkHttp, and existing XML/ViewBinding screens. Move business and hardware logic out of MainActivity incrementally. Begin with packages in the current app module; separate Gradle modules only when useful.

| Component | Responsibility |
|---|---|
| presentation | Trip dashboard, shifts, tariffs, payment, history, settings, diagnostics; observes ViewModel state |
| domain/trip | Durable trip transitions, command coordination, fare finalization, recovery |
| domain/shift | Driver/vehicle assignment, start/end shift, totals, unresolved-trip rules |
| domain/payment | Payment attempts, correlation, outcomes, reconciliation, permitted retries |
| domain/tariff | Effective versions, validation, meter activation status, trip tariff snapshot |
| integration/howen | Vendor-specific meter commands, readings, connection health, simulator |
| integration/pax | Provider-specific payment requests/results/status lookup, simulator |
| data/local | Room entities, migrations, transactional updates, pending commands and outbox |
| data/remote | Authenticated backend API and typed payloads |
| sync | Durable uploads/downloads, backoff, acknowledgement and conflict handling |
| diagnostics | Redacted events, device status, support exports |

Screens call use cases such as StartTrip, StopTrip, RequestCardPayment and EndShift. UI recreation must not restart hardware commands or lose an active trip. Use an app-scoped coordinator and any Android lifecycle mechanism actually required by the vendor SDK. WorkManager handles deferred synchronization, not the live meter connection or payment session.

### Adapter contracts

Design desired operations independently of transport. Howen operations include capabilities, readCurrentState, observeReadings, startTrip, stopTrip and selectTariff. PAX operations include capabilities, requestPayment, observeResults and queryPaymentStatus. Cancellation, refunds, receipt retrieval and tariff writes are optional capabilities; disable unsupported actions in the UI. Do not manufacture vendor API names or assume query/idempotency support exists.

Simulator adapters support development before hardware is available. Simulator mode must be visibly labelled and excluded from production billing.

## 5. Driver workflow

1. Sign in and bind the authorized driver, company, vehicle, meter, and terminal. First-time provisioning requires connectivity.
2. Check meter health, cached configuration, tariff validity, storage, terminal status and synchronization status. A disconnected card terminal should show card payments unavailable rather than imply cash operation is impossible.
3. Start a shift and save its stable ID locally.
4. Select an allowed tariff. Verify the meter's effective tariff before starting a metered trip. Configuration must not change silently during an active trip.
5. Persist a new trip ID and a start-command record before sending the meter command. Show Starting until acknowledgement or readback confirms it is running.
6. Display vendor fare, distance, duration and waiting values with connection/freshness status. Persist snapshots and meaningful state changes at a cadence chosen from vendor update rate and storage needs.
7. On Stop, persist the stop request, issue the supported command, and verify final state and fare. A timeout means recovery is needed; it does not prove the meter stopped.
8. Save an immutable final fare snapshot, tariff reference, meter session reference and completion time before payment. No payment is initiated against an unverified changing fare.
9. Take card payment via PAX, or record an allowed alternative such as cash. Credit/account settlement is separate from money received.
10. Save the result and receipt/reference information locally, then sync. History distinguishes completed journeys, successful payments, unpaid balances and pending sync.
11. End the shift with totals and unresolved items displayed. Apply an explicit policy for unresolved trips/payments; do not erase them to close a shift.

Fixed fares, extras, tolls, tips, refunds, split payments, and tariff programming need explicit supported rules. Do not assume an app-entered amount can override the meter. Implement one confirmed payment method per trip initially; add split payments only if required.

## 6. Separate trip state from payment state

```mermaid
stateDiagram-v2
    [*] --> Ready
    Ready --> Starting: Durable start request
    Starting --> Running: Meter confirms running
    Starting --> RecoveryRequired: Timeout or inconsistent state
    Running --> Stopping: Durable stop request
    Stopping --> Finalized: Meter confirms final fare
    Stopping --> RecoveryRequired: Timeout or inconsistent state
    Running --> RecoveryRequired: Connection lost or restart
    RecoveryRequired --> Running: Reconciled as running
    RecoveryRequired --> Finalized: Recovered final meter record
    RecoveryRequired --> Ready: Proven no trip started; retain attempt
    Finalized --> [*]
```

Payment has a separate lifecycle: NotRequested -> Pending -> Approved, Declined, Cancelled or Unknown. Pending is saved before dispatch. Terminal cancellation must be confirmed; a local cancel button does not establish cancellation. Unknown can resolve only through authoritative status lookup, correlated result, or recorded manual reconciliation when automated lookup is unavailable. Refunds/reversals are separate records, not edits that erase an approval.

Reconciliation can complete a finalized trip's payment later. Whether a new trip can start while an earlier payment is unresolved is a configurable operational policy, not a database limitation. Default to requiring resolution or an explicit authorized unpaid exception before the next trip.

## 7. Payment reliability

- Assign stable trip IDs and unique payment-attempt IDs before sending. Persist amount, currency, terminal binding, provider reference, request state and timestamps.
- Use provider-supported idempotency and transaction status queries where available. Never assume the current generic TCP message transport offers those guarantees.
- Sending a request, reconnecting, or bringing an activity to the foreground is not payment approval. Match a trusted response to the correct attempt, terminal, amount and currency.
- Deduplicate callbacks. Persist each accepted outcome and the trip settlement update atomically, with an outbox event for upload.
- If the connection fails after dispatch, mark Unknown and check that same attempt before allowing another charge. Do not automatically retry a charge with a new identifier.
- When a charge is definitively declined or cancelled, allow an explicit new attempt with a new attempt ID. Retain every earlier attempt.
- The terminal/provider owns card processing and any permitted offline authorization. The app never invents an offline approval. Store references and permitted receipt metadata, not PINs, security codes or full card data.
- Confirm which application runs on PAX and which party supplies its integration. A socket connection to a PAX device alone does not establish payment functionality.

## 8. Offline operation, recovery and synchronization

The tablet is usable for locally supported trip operations without the NordCab backend, once provisioned with an authorized offline session and valid cached configuration. Card processing connectivity remains a separate provider constraint.

Room is the application's durable local read source. Save business state plus pending upload in a single database transaction. A WorkManager worker uploads outbox records with bounded retries/backoff when connected. Remove/acknowledge an outbox item only after server confirmation. A worker may retry an upload; it must never replay a card charge.

Use UUIDs for driver sessions, shifts, trips, commands, payment attempts and events. The backend enforces tenant-scoped uniqueness and operation idempotency. Send entity versions or ordered event sequences; stale uploads must not overwrite newer payment outcomes. Preserve local pending records when refreshing history. An old acknowledged snapshot must not clear a newer pending local update.

On app restart or tablet reboot:

1. Load the active shift, active trip, pending commands and unresolved payment attempts.
2. Read meter state/session/final record where the vendor supports it.
3. Reconcile local intent with actual device state before enabling new commands.
4. Query pending/unknown payments where supported; show an operator reconciliation path otherwise.
5. Resume record synchronization independently of those hardware decisions.

If authoritative state cannot be recovered, retain the last confirmed readings, show their age and block an unverified final fare. Do not silently restart the meter, fabricate distance, mark a payment failed, or charge again. Active trip continuity during power loss depends on vendor hardware/software and must be tested; local storage alone cannot guarantee it.

## 9. Data model

| Record | Essential fields |
|---|---|
| DeviceBinding | company, vehicle, tablet installation, meter ID, terminal ID, adapter configuration/version |
| DriverSession | driver/company IDs, authorization scope, offline validity, expiry |
| Shift | UUID, driver/vehicle, start/end times, status, totals derived from records |
| Trip | UUID, shift, meter session ID, state, start/end times, effective tariff reference, final amounts/units/currency, fare source |
| MeterSnapshot | trip, vendor sequence/time, receipt time, state, distance, fare, waiting time, tariff, freshness |
| TariffVersion | ID/version, permitted scope, effective dates, vendor mapping, downloaded/applied/readback status |
| MeterCommand | UUID, trip, operation, requested time, outcome, acknowledgement/reference, recovery status |
| PaymentAttempt | UUID, trip, amount/currency, method, terminal/provider reference, state, outcome times |
| Receipt | trip/payment reference, allowed receipt fields, delivery/print status |
| OutboxEvent | UUID, entity ID/version, payload version, retries, next attempt, acknowledgement |
| AuditEvent | event ID, actor/device, trip/payment, event type, time, redacted details |

Keep immutable tariff/fare snapshots on finalized trips. Separate journey revenue, amounts actually collected, outstanding credit, refunds and synchronization counts. Define timezone-aware display and UTC record times; use a monotonic clock for app elapsed durations where needed. Preserve meter-provided timing rather than replacing it with app timing.

## 10. Backend boundary

The repository contains Android clients for login, driver profile, rides, shifts and current tariff. It does not establish that a production backend already implements the target guarantees. Verify the backend before choosing its language, framework or hosting. Extend an existing backend if suitable; otherwise use one service with a relational database such as PostgreSQL.

Required API capabilities:

- Authenticate drivers; scope every query/write to company, assigned driver and vehicle on the server.
- Provision device/terminal/meter bindings and return versioned configuration.
- Upsert trips and shifts using stable IDs, versions and idempotency keys.
- Store individual payment attempts, receipt references and audit events.
- Return acknowledgements and incremental history/configuration changes.
- Publish authorized tariff versions and report actual device application status.
- Reconcile provider payment events if that provider offers backend callbacks; verify signatures and deduplicate events.

The existing completed-ride payload and synced Boolean are a starting point. Add persisted active trips, explicit payment attempts, durable commands/outbox, shift IDs, tariff versions and money units through compatible API changes and tested Room migrations. Choose one production authority for identity/business records; existing Firebase and backend implementations need an explicit selection rather than independent competing writes.

Use HTTPS, scoped credentials, platform-protected token storage, restricted settings, redacted logs and server-side access enforcement. Protect local records according to deployment requirements, including vendor backup/export behavior. Keep a recovery/export path for unsynced data before any update, uninstall or device replacement. Define retention, backup/restore and rollout/rollback procedures before deployment.

## 11. Seven-inch screen design

Use the actual unit's resolution, density, usable width/height and mounting orientation as the baseline. Existing w600dp/sw600dp/tablet layouts and the orientation helper provide a foundation; physical diagonal alone does not select a resource variant.

Main screen: fare, distance, trip status and selected tariff are prominent; Start/Stop are reachable; Payment appears in the finalized-trip flow. Show separate meter, terminal and backend-sync indicators. Put history, shift summary, tariff details and support diagnostics on secondary screens. Verify dialog fit, keyboard behavior, font scaling, contrast and touch targets on hardware. Confirm Google Maps/services availability; a map failure must not prevent a supported meter trip.

## 12. Implementation order and acceptance gates

| Phase | Work | Evidence needed before progressing |
|---|---|---|
| 0: Device and vendor discovery | Install current APK, inspect screen/system configuration, obtain Howen and PAX documents, establish backend access | App runs on purchased unit; exact meter topology, supported commands and payment interface documented |
| 1: Integration prototypes | Minimal meter read/start/stop prototype and PAX provider sandbox payment/status prototype | Known meter readings/final fare; confirmed approved/declined and lost-response behavior; unsupported capabilities recorded |
| 2: Durable application core | Extract coordinators from MainActivity, introduce adapters/simulators, migrate local state and IDs | Restart restores state; duplicate taps do not duplicate commands; migrations preserve existing history |
| 3: Complete trip flow | Driver/shift, verified tariff, meter trip, final fare, payment, receipt/history | One end-to-end trip works on actual hardware with matching amounts and references |
| 4: Sync and offline recovery | Outbox, backend idempotency/versioning, cached config/session policy | Network loss does not lose a trip; repeated sync does not duplicate revenue; uncertain payments recover without recharging |
| 5: Tablet refinement and vehicle pilot | Fit screens, test ignition/power cycles, reconnect, support exports, deployment/update procedure | Real vehicle trial; restore/reconciliation works; history/totals match meter and provider records |

Hardware work is gated by vendor access; architecture, simulators, screen fitting and local persistence can progress independently. A successful simulated payment is not a production terminal acceptance test.

## 13. Verification matrix

| Scenario | Required behavior |
|---|---|
| Double Start/Stop taps | One in-flight operation; UI reflects confirmed device state |
| Start command times out | Reconcile with meter; do not blindly resend |
| Meter disconnects mid-trip | Show stale/unavailable data; retain trip and reconcile before finalization |
| App killed or tablet rebooted | Recover local records and query actual meter/payment state |
| Tariff update during trip | Active trip snapshot stays consistent; later activation follows vendor rules |
| PAX approves but response is lost | Unknown until authoritative reconciliation; no automatic second charge |
| Duplicate/late payment callback | Correct attempt updated once; no duplicate collected amount |
| Backend unavailable | Local history works; durable pending sync displayed |
| Repeated or out-of-order sync | Idempotent records; newer outcome cannot be overwritten |
| Database/app update | Migration preserves active trip, payment references and unsynced history |
| Wrong driver/company access | Server rejects unauthorized records and settings |
| Map/Google services unavailable | Map failure isolated from supported trip and meter operation |

## 14. What we each do

I handle code inspection, architecture, adapter design, simulations, Android implementation, relevant automated checks, backend changes when its source is available, and reproducible test/release instructions.

You provide the physical Howen/PAX devices, vendor SDK/protocol documents, payment provider access/test setup, and observations from hardware/vehicle trials. Device access can be local via USB/ADB when available. Tariff values, driver permissions, unpaid-trip policy, receipts and rollout decisions need your business input. Test credentials should use appropriate secret configuration rather than committed source files.

The immediate next work is to map the existing Howen sample into the adapter design, then install and inspect NordCab on Howen when the hardware arrives. Phase 0 documentation acquisition is partly complete: the supplied files are listed above. Confirm remaining fare/tariff and PAX interface details specifically. There is no need to build an iOS app or migrate frameworks to execute this plan.

## References

- Howen AT5 V5 product overview: https://www.howentech.com/at5-v5
- Android offline-first architecture: https://developer.android.com/topic/architecture/data-layer/offline-first
- Android persistent work / WorkManager: https://developer.android.com/develop/background-work/background-tasks/persistent

Vendor meter/payment protocol references must be added after receiving documentation for the purchased configuration. Product marketing and existing custom TCP/UDP code are not substitutes for those contracts.
