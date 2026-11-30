# NordCab Meter App Requirements and Verification Checklist

Working baseline for Arslan and the NordCab project • Version 1.0 • 10 November 2026

Purpose. Use this document to decide what we build, verify each requirement and assemble evidence for the exact meter placed into service. It covers the Howen AT5 V5 meter app, necessary backend and peripheral interfaces, Norwegian obligations, and the shared European instrument framework. It does not implement or approve the app.

Decision. Continue engineering and bench preparation, but do not commit the current Howen configuration to paid taxi service until the software certification boundary and Android reboot measurement failure are resolved with the conformity assessment body. Howen confirms pulses during a complete Android restart are not counted or recovered. A saved trip database cannot recreate them.

First deployment. One company in Norway, approximately 20–30 vehicles, native Android on the 7 inch Howen tablet, existing PAX integration, offline trip records, and an authenticated backend. Target 15 December 2026 is a planning date, not a certification commitment. No hardware acceptance test or conformity approval is established by this document.

European scope. EU and EEA instrument conformity provides a shared foundation. Pricing, fiscal records, vehicle installation, licensing and inspections still need country and sometimes city profiles. Norway is the detailed launch profile here. Sweden, Denmark, Finland, Germany, France, Ireland and Great Britain have preliminary expansion gates; every other jurisdiction remains blocked pending its own review. This is not a completed legal survey of every European country.

Research limits. Official sources were checked on 10 November 2026. Some Lovdata pages reject direct access; indexed consolidated excerpts and authority guidance were used. Obtain controlled current legislation and certificate annexes before submission. Guidance and engineering choices are labelled separately from legal requirements. An assessor must confirm the final clause mapping and applicability.

Deliverables. This Word document explains the baseline. The companion Markdown document is editable in the project; the CSV register contains one row per requirement, with status, evidence, reviewer and date fields. None is marked passed simply because a sample or existing code exists.

## Contents

Pages below identify the working baseline sections. Word headings also support navigation.

3   How to use this checklist

4   Decisions that block the meter design

5   Scope and system boundaries

6   Hardware acceptance and pulse integration

7   Distance calibration and clocks

8   Driver sessions shifts and history

9   Trip states and driver operation

10   Tariff engine and price protection

11   Deluxe Taxi proposed Norway tariff data

12   Faults recovery and measurement continuity

13   Display peripherals and usability

14   PAX payments and reconciliation

15   Receipts shift reports and financial records

16   Protected totals and audit evidence

17   Route records database and offline synchronisation

18   Security controls on the Howen tablet

19   Security controls on accounts and services

20   Privacy retention and regulatory security duties

21   Remote installation updates and service

22   Test plan and numerical acceptance

23   Integrated testing and operational readiness

24   European conformity and expansion controls

25   Preliminary European country launch gates

26   Remaining European markets and legal coverage

27   Approval evidence and release gates

28   Execution sequence and open questions

29   Supplier evidence and source limitations

30 to 33   Source registers

## How to use this checklist

Status workflow. OPEN → DESIGNED → IMPLEMENTED → TESTED → ACCEPTED. Use BLOCKED when a dependency prevents progress. Use NOT APPLICABLE only with a written reason and reviewer approval. A checked box means ACCEPTED with linked evidence; it never means merely coded.

Requirement types. LAW is a statutory requirement or a specific legal applicability check; GUIDE is authority or assessment guidance; ENG is our proposed engineering control; VENDOR is supplier evidence that needs validation; DECISION is an unresolved product or assessment choice. Engineering tests operationalise requirements but are not necessarily prescribed test methods.

Priorities. P0 blocks paid deployment if applicable. P1 is required before fleet expansion. P2 is deferred product scope. Any mandatory country requirement overrides an engineering priority. The assessor determines which software, parameters, interfaces and updates are legally relevant.

Owners. Founder assigns scope and supplier contracts. Meter developer implements the Android measurement and UI logic. Backend developer owns API, storage and deployment. Howen supplies hardware and firmware evidence. Assessor means the competent conformity assessment body. Installer means a competent vehicle installer. Operator means the taxi licence holder. Centre means the contracted dispatch centre. Accountant validates financial records. Security reviewer independently verifies security. These are responsibilities, not a claim that staff have been hired.

Evidence record. For each ID save: jurisdiction and clause; exact hardware, OS, SDK, APK hash and software identity; tariff and K version; test procedure and reference equipment; expected and actual result; logs or photos; defects; reviewer; date. Keep evidence under docs/evidence/<requirement ID>/<run ID> when work starts. Avoid personal data in shared test evidence.

Change control. Keep IDs stable. A changed requirement gets a version note and impact review. Freeze a release-specific copy. Reopen affected tests when firmware, device revision, fare logic, clocks, payment SDK, tariff schema, database migrations or security configuration change.

Reading order. Resolve the decision gates first, then instrument and product requirements, security and operations, tests, country profiles and final release gates. Source IDs at the end link to the original authorities. ENG indicates an original project design or test proposal, not an external rule.

## Decisions that block the meter design

- [ ] **GOV-01** | DECISION | P0 | Owner: Founder and assessor | Status: OPEN
  Name the legal manufacturer, software supplier, importer if applicable, operator, centre and installer. Establish who signs conformity documents and maintains the product.
  **Verify and retain:** Signed responsibility and contract matrix; no unassigned regulated duty. [MID Articles 8–13; JV]

- [ ] **GOV-02** | VENDOR | P0 | Owner: Howen and assessor | Status: OPEN
  Obtain complete certificates, annexes, amendments, covered hardware and firmware, software identifiers, production conformity evidence and Declaration of Conformity.
  **Verify and retain:** Verify certificate holder and issuing body; record whether NordCab is covered or needs a new assessment. Marketing labels are insufficient. [HOWEN; JV; MID]

- [ ] **GOV-03** | DECISION | P0 | Owner: Assessor and meter developer | Status: OPEN
  Choose the authoritative measurement and fare engine: an assessed vendor engine or our independently assessed NordCab engine.
  **Verify and retain:** Boundary diagram names pulse capture, clock, calibration, tariff, fare display, totals, storage and trusted interfaces. [MID Annex I; WELMEC]

- [ ] **GOV-04** | DECISION | P0 | Owner: Howen and assessor | Status: OPEN
  Resolve lost pulses during an Android OS reboot before approving this architecture for service.
  **Verify and retain:** Witness a moving-pulse reboot test; obtain written assessment of failure detection and permitted trip handling, or validate a different measurement architecture. [VENDOR; NO-T §6, §16]

- [ ] **GOV-05** | DECISION | P0 | Owner: Founder and centre | Status: OPEN
  Confirm whether we supply a dispatch centre system or connect to an existing centre.
  **Verify and retain:** Named centre, legal responsibility, transport protocol, reporting acceptance and system audit owner. [NO-Y §9d]

- [ ] **GOV-06** | LAW | P0 | Owner: Founder and assessor | Status: OPEN
  Freeze applicable law at the intended deployment date, including any alternative control-equipment changes.
  **Verify and retain:** Controlled source copies, commencement dates and written applicability review; proposals do not replace current requirements. [NO-T; NO-R; PRICE]

## Scope and system boundaries

Meter app modules. Device enrollment and driver session; shift lifecycle; measurement adapter; protected calibration and clock; deterministic fare engine; trip state machine; passenger display; PAX adapter; receipt and printer adapter; protected totals and audit journal; GNSS route recorder; offline sync; diagnostics; controlled updates.

Trust boundary. Vehicle signal → verified Howen interface → protected measurement and fare module → durable trip result → payment and receipt. The backend receives authenticated records and distributes authorised configuration. It does not silently rewrite the legally relevant result. Remote commands pass the same authorisation and state checks as local actions.

Supporting services. Backend API, private database, protected object storage, signing and secret management, monitoring and backups are dependencies. The dashboard manages accounts, devices, tariff proposals, reports and support permissions. Tablet and browser must not contain database credentials. Choose one authoritative backend rather than maintain conflicting Firebase and custom-server records.

First release includes driver workflows on the tablet. A separate iOS or phone driver app, passenger booking app, advanced dispatch optimisation, multi-company billing, facial recognition, passenger AI and cameras are outside this meter baseline. They cannot delay required receipts, fault handling, security or evidence.

Existing work is reusable but not accepted evidence. Earlier project review found threshold-based waiting/distance logic, floating-point fare amounts, limited shift fields and endpoint locations. Recheck current code before estimating changes. The owner reports successful PAX test-card payments; production recovery and certification are still open.

- [ ] **ARC-01** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Keep legally relevant logic isolated from screens, bookings, maps and analytics; expose a small versioned interface.
  **Verify and retain:** Fault an unrelated feature and prove measurement, display and record integrity remain correct. [NO-T §6; WELMEC]

- [ ] **ARC-02** | ENG | P0 | Owner: Meter and backend developers | Status: OPEN
  Define one authoritative source for each field and command; distinguish metered fare, payable amount and payment result.
  **Verify and retain:** Contract tests reject conflicting transitions and duplicate trip ownership; backend recomputation detects discrepancies without overwriting evidence. [ENG]

- [ ] **ARC-03** | ENG | P0 | Owner: Founder | Status: OPEN
  Create a dependency and evidence backlog before implementation.
  **Verify and retain:** Map every P0 ID to work item, named owner, dependency, test and release gate; estimate after GOV gates close. [ENG]

## Hardware acceptance and pulse integration

- [ ] **HW-01** | VENDOR | P0 | Owner: Howen and meter developer | Status: OPEN
  Inventory actual AT5 V5 hardware revision, serial, Android security patch, firmware, SDK and Datahub variant.
  **Verify and retain:** Photograph labels and export versions; compare every identifier with approved configuration. [HOWEN; VENDOR]

- [ ] **HW-02** | VENDOR | P0 | Owner: Howen and installer | Status: OPEN
  Obtain an unambiguous power, ACC, ground, speed-input and accessory pinout and protected installation specification.
  **Verify and retain:** Vendor-confirmed diagram; qualified wiring inspection. Do not infer an obscured pin or wire colour from the chat image. [VENDOR; NO-T §11, §33]

- [ ] **HW-03** | VENDOR | P0 | Owner: Howen and tester | Status: OPEN
  Confirm voltage thresholds, input impedance, edge polarity, minimum high/low pulse width, filtering and frequency limits.
  **Verify and retain:** Bench report within specified electrical conditions. Supplier says 0–32 V and below 10 kHz; that is not a complete input specification. [VENDOR]

- [ ] **HW-04** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Verify cumulative counter semantics, edge conversion, units, width, overflow, reset generation and callback behaviour.
  **Verify and retain:** Known pulse totals match SDK deltas; test duplicate, delayed and out-of-order callbacks. Do not copy sample bit shifts without proof. [ENG]

- [ ] **HW-05** | ENG | P0 | Owner: Tester | Status: OPEN
  Measure performance under CPU, storage, network and thermal load, screen-off, app crash and SDK-service restart.
  **Verify and retain:** Compare input pulses with recorded totals and time; record every gap. A 0.1 second callback interval is not the maximum pulse frequency. [ENG]

- [ ] **HW-06** | DECISION | P0 | Owner: Howen and assessor | Status: OPEN
  Determine whether the supplied CAN Datahub independently retains distance and time across tablet reset.
  **Verify and retain:** Protocol and power-domain evidence plus witnessed test. CAN capability or MCU filename alone proves no continuity; no firmware flashing from a demo. [ENG]

## Distance calibration and clocks

- [ ] **MET-01** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Use explicit units: distance in km equals accepted pulse delta divided by K in pulses/km; speed equals Hz × 3600 / K.
  **Verify and retain:** Reference vectors including K=2500, 2500 pulses=1 km, 25 Hz=36 km/h. Confirm edge semantics first. [VENDOR]

- [ ] **MET-02** | LAW | P0 | Owner: Installer and assessor | Status: OPEN
  Protect vehicle-specific K, calibration procedure and its inspection history.
  **Verify and retain:** Authorised calibration against a traceable distance reference; retain time-stamped changes for two years. A tyre estimate or dashboard odometer alone is not our approval reference. [NO-T §13, §36]

- [ ] **MET-03** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Reject zero, negative, out-of-range or mismatched calibration; bind accepted calibration to vehicle and meter identity.
  **Verify and retain:** Start blocked on invalid configuration; old/new values and authorised change reason are reconstructable. [ENG]

- [ ] **MET-04** | LAW | P0 | Owner: Howen and assessor | Status: OPEN
  Validate real-time clock accuracy and adjustment restrictions separately from trip elapsed time.
  **Verify and retain:** Evidence for 0.02% clock accuracy, maximum two minutes correction per week, automatic seasonal change and prevention of corrections during trips. Resolve DST handling with assessor. [NO-T §7]

- [ ] **MET-05** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Use a verified monotonic elapsed-time source while running; persist clock anchors and detect reboot, wall-clock jumps and rollback.
  **Verify and retain:** NTP, manual clock, timezone and DST tests never duplicate or remove billable elapsed time. A reboot resets many monotonic sources; do not bridge blindly. [ENG]

- [ ] **MET-06** | LAW | P0 | Owner: Tester and assessor | Status: OPEN
  Provide separate tests of time, distance and fare calculation and declared operating ranges.
  **Verify and retain:** Bench and installed tests use distinct limits and traceable references, as set out in the numerical test page. [NO-T §5, §23, §35; MID Annex IX 18]

## Driver sessions shifts and history

- [ ] **DRV-01** | ENG | P0 | Owner: Meter and backend developers | Status: OPEN
  Enroll each meter to an authorised company, licence and vehicle; authenticate an assigned driver before opening a shift.
  **Verify and retain:** Wrong vehicle, revoked driver and duplicate enrollment rejected; offline login policy has an expiry and a recovery procedure. [ENG]

- [ ] **DRV-02** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Open one durable shift with driver, meter, vehicle, start time and starting protected totals.
  **Verify and retain:** Repeated Open Shift creates one record; restart restores the same shift and audit trail. Capture opening cash where required by the agreed reconciliation process. [ENG]

- [ ] **DRV-03** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Close shifts through a controlled reconciliation workflow; handle unfinished trips and unresolved payments explicitly.
  **Verify and retain:** No active journey disappears at close. Unknown payments remain traceable and visible; later reconciliation appends a correction rather than silently editing a signed report. [ENG]

- [ ] **DRV-04** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Support driver handover without transferring ownership of an active trip or losing shift boundaries.
  **Verify and retain:** Logout, token expiry and account revocation preserve running measurement and records; restrict new work according to the approved policy. [ENG]

- [ ] **DRV-05** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Provide authorised history search by date, trip, receipt, shift and payment status with receipt reprint and dispute details.
  **Verify and retain:** Drivers see only permitted records; original fare, tariff, payable amount, tender and corrections remain distinguishable. Route access is separately restricted. [ENG]

- [ ] **DRV-06** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Offer read-only device health and support export with meter/firmware version, sync state and peripheral status.
  **Verify and retain:** Export is redacted, permissioned and logged; driver cannot change K, software identity, protected clock or legal counters through diagnostics. [ENG]

## Trip states and driver operation

- [ ] **TRP-01** | LAW | P0 | Owner: Meter developer | Status: OPEN
  Implement explicit For Hire, Hired and Stopped meter states, with protected mode selection and clear indications.
  **Verify and retain:** Every state transition tested; For Hire disables fare calculation and Stopped disables at least time charging. Define any distance behaviour in Stopped with assessor. [MID Annex IX definitions; NO-T §14]

- [ ] **TRP-02** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Allow one active trip per meter; gate Start on valid driver, shift, calibration, tariff, storage and required peripherals.
  **Verify and retain:** Double tap, repeated command, concurrent backend command and process restart create exactly one trip with a durable ID. [ENG]

- [ ] **TRP-03** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Persist trip start, counter baseline, timing anchors, tariff version and identity atomically before showing an active fare.
  **Verify and retain:** Kill process at every write boundary; recover a consistent trip or a recorded fault, never an unrecorded charge. [ENG]

- [ ] **TRP-04** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Separate waiting in an active Norwegian trip from ending or stopping a trip. No casual pause button may suppress required time charging.
  **Verify and retain:** Waiting adds time once under parallel pricing; stop action freezes the applicable components and records reason and time. [ENG]

- [ ] **TRP-05** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Record cancellations, no-shows, unpaid journeys and mistakes without deleting measured journeys or resetting protected counters.
  **Verify and retain:** Authorised adjustment links original result, reason and user; accountant and assessor approve how each affects totals. [ENG]

- [ ] **TRP-06** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Persist final measured result before collecting payment; maintain separate trip and payment state machines.
  **Verify and retain:** Payment failure cannot restart the meter, change the measured journey or erase the sale; authorised outstanding credit remains visible. [ENG]

- [ ] **TRP-07** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Provide clear recovery and out-of-service screens with driver instructions and support reference.
  **Verify and retain:** Driver cannot dismiss a metrological fault into a seemingly valid fare; no fabricated distance from GPS or average speed. [ENG]

## Tariff engine and price protection

- [ ] **FAR-01** | LAW | P0 | Owner: Meter developer and assessor | Status: OPEN
  Support required S and D calculation capabilities with secured selection; use parallel time and distance for in-scope Norwegian pricing.
  **Verify and retain:** Independent reference tests for both engine modes; Norway production configuration cannot be changed to threshold-only charging by a driver. [NO-T §14; PRICE]

- [ ] **FAR-02** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Use integer minor units with sufficient precision or exact decimal arithmetic and specified final rounding.
  **Verify and retain:** Fractional pulses/time accumulation, long journeys, overflow and rounding boundaries match independently calculated values; do not round every callback. [ENG]

- [ ] **FAR-03** | LAW | P0 | Owner: Operator and developer | Status: OPEN
  Capture applicable offered price and route fixed price, retain metered total, and apply the lowest applicable total under Norwegian rules.
  **Verify and retain:** Cases where quote, fixed or meter is lowest, ties, extras and changed destination; retain all alternatives and decision reason. Contract exceptions require documented applicability. [PRICE §§1–3; INFO §25d]

- [ ] **FAR-04** | ENG | P0 | Owner: Operator and accountant | Status: OPEN
  Approve minimum fare, taxes, extras, tolls, discounts and tip rules before coding them.
  **Verify and retain:** Signed calculation order, tax treatment and examples; extras are itemised and tips never alter distance or hidden meter fare. [ENG]

- [ ] **FAR-05** | ENG | P0 | Owner: Operator and assessor | Status: OPEN
  Define tariff precedence, holiday calendar, passenger band and trip-boundary behaviour in Europe/Oslo.
  **Verify and retain:** Midnight, Friday, Monday, public holiday and DST cases approved. Do not assume automatic mid-trip changes are commercially lawful just because the meter supports them. [PRICE; DELUXE]

- [ ] **FAR-06** | LAW | P0 | Owner: Operator | Status: OPEN
  Determine geographical and service applicability of maximum fares; check rates effective 1 December 2026 before launch.
  **Verify and retain:** Approved service-area matrix and cap test vectors, including actual passenger-count exceptions. Deluxe prices are not national statutory maximums. [CAP; PRICE §1]

- [ ] **FAR-07** | ENG | P0 | Owner: Backend and meter developers | Status: OPEN
  Distribute authenticated versioned tariffs with effective date, allowed country, checksum and approval record.
  **Verify and retain:** Reject corrupted, expired, replayed or wrong-vehicle configuration; stage changes without mutating a running trip’s approved tariff snapshot. [ENG]

## Deluxe Taxi proposed Norway tariff data

Source DELUXE publishes these rates as effective 15 January 2026. They are input data awaiting operator sign-off and applicable price-cap checks. All amounts are NOK. Column order is start fee, per minute, per kilometre and minimum fare.

1–4 passengers: Day 97 | 15.20 | 27.30 | 224. Evening 114 | 18.35 | 30.90 | 249. Night 126 | 20.14 | 32.50 | 275. Weekend 134 | 21.90 | 35.20 | 349. Holiday 153 | 26.20 | 41.90 | 420.

5–8 passengers: Day 214 | 17.65 | 48.50 | 420. Evening 245 | 22.30 | 60.50 | 510. Night 249 | 25.20 | 63.40 | 540. Weekend 325 | 26.40 | 68.20 | 620. Holiday 390 | 32.40 | 79.90 | 740.

Published schedule: day Monday–Friday 07:00–16:00; evening Monday–Thursday 16:00–21:00; night Monday–Thursday 21:00–07:00; weekend Friday 16:00–Monday 07:00. Holiday wording needs a precise signed calendar, including Christmas dates and eve boundaries. Timezone is Europe/Oslo, not the tablet’s arbitrary local setting.

Engineering example, before extras or tax-format decisions: day 1–4 passengers, 8 km and 13 minutes gives 97 + 8×27.30 + 13×15.20 = 513 NOK. At 1 km and 2 minutes the raw result is 154.70 NOK and the listed minimum would make it 224 NOK. At zero distance and 10 minutes the result is 249 NOK. These are reference calculations, not completed hardware tests.

Do not treat the advertised comparison price as a surcharge or use its whole-krone presentation to infer the meter’s rounding rule. Confirm the quote scope and minimum/extras order before final test vectors.

- [ ] **TAR-01** | DECISION | P0 | Owner: Operator | Status: OPEN
  Sign the exact launch tariff file, schedules, holiday dates, passenger rules and permitted extras.
  **Verify and retain:** Operator-approved version plus source snapshot and effective date; every ambiguity above closed. [DELUXE; CAP]

- [ ] **TAR-02** | ENG | P0 | Owner: Tester | Status: OPEN
  Create reference vectors for all ten tariff rows, minima and quote comparisons.
  **Verify and retain:** A reviewer computes expected values independently; tests cover just before, at and after every boundary. [ENG]

## Faults recovery and measurement continuity

- [ ] **FLT-01** | ENG | P0 | Owner: Meter developer and tester | Status: OPEN
  Distinguish app failure, Howen service failure, Android reboot, brief supply dip and extended power failure.
  **Verify and retain:** Separate injected tests and event codes; never infer all failures have the same permitted recovery. [ENG]

- [ ] **FLT-02** | ENG | P0 | Owner: Meter developer | Status: OPEN
  For app-only recovery, validate counter continuity and reconstruct from durable accepted state exactly once.
  **Verify and retain:** Kill after pulse, fare, end-trip and journal writes; no missing or duplicate fare/totals. Supplier continuity claim is tested on the exact firmware. [VENDOR]

- [ ] **FLT-03** | DECISION | P0 | Owner: Assessor | Status: OPEN
  Define accepted treatment of an Android reboot while pulses continue and supply remains normal.
  **Verify and retain:** Written disposition of measured loss, customer indication, charging, totals and restart permissions. This is a release blocker, not an assumed rejection or assumed exemption. [NO-T §6; VENDOR]

- [ ] **FLT-04** | LAW | P0 | Owner: Howen and assessor | Status: OPEN
  Implement the assessed supply-failure response, distinguishing temporary voltage drop from longer interruption.
  **Verify and retain:** Temporary drops preserve correct operation/data; longer failure stops the measurement and returns to For Hire as specified. Record timed voltage traces and agreed thresholds. No unconditional trip resume. [NO-T §16; MID Annex IX 9]

- [ ] **FLT-05** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Detect missing signal, counter reset, impossible deltas, clock faults, storage-full and corrupted records.
  **Verify and retain:** Fault policy specifies what is measurable, what is unknown, what blocks a new trip and which recovery requires service; no silent estimate. [ENG]

- [ ] **FLT-06** | DECISION | P0 | Owner: Founder and assessor | Status: OPEN
  If current hardware cannot meet accepted behaviour, evaluate an independent protected counter/clock or separate assessed meter engine.
  **Verify and retain:** Electrical independence, time and pulse retention, secure transfer, reset detection and complete conformity impact validated. Added electronics are not automatically an approved fix. [ENG]

- [ ] **FLT-07** | ENG | P0 | Owner: Tester | Status: OPEN
  Characterise backup power and shutdown durability at worst case load and battery age.
  **Verify and retain:** Measured hold-up and atomic-write outcomes; backup advertised for save/shutdown is not assumed to continue measuring. [ENG]

## Display peripherals and usability

- [ ] **UI-01** | LAW | P0 | Owner: Meter developer and installer | Status: OPEN
  Provide legible passenger fare, meter state, units and separately identifiable extras in daylight and darkness.
  **Verify and retain:** Mounted-view photographs and passenger tests; determine whether a separate passenger display is necessary. [NO-T §§21–22]

- [ ] **UI-02** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Design the 7 inch landscape screen with large Start/Stop controls, clear tariff, duration, distance, payment and fault status.
  **Verify and retain:** Test actual resolution, density, glare, touch accuracy and long Norwegian text; essential fare remains visible during network or payment dialogs. [ENG]

- [ ] **UI-03** | LAW | P0 | Owner: Installer and developer | Status: OPEN
  Implement the required display, printer and communications connections, plus roof sign and payment terminal where used.
  **Verify and retain:** Approved accessory matrix and secure disconnection setting; fault or disconnect tests match the installation requirements. [NO-T §§8,34; JV]

- [ ] **UI-04** | LAW | P0 | Owner: Installer | Status: OPEN
  Keep the roof sign off in Hired and Stopped states where fitted.
  **Verify and retain:** State-transition and restart test records show correct output. [NO-T §34]

- [ ] **UI-05** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Keep simulator buttons, mock pulses, test payments and calibration tools out of production driver access.
  **Verify and retain:** Release APK inspection and role tests; visibly separate test device identity and data from production. [ENG]

- [ ] **UI-06** | GUIDE | P0 | Owner: Operator and developer | Status: OPEN
  Supply Norwegian operating and installation instructions, including faults, inspection and support.
  **Verify and retain:** Driver completes normal trip, unknown payment and outage scenarios using the manual; inspector can retrieve software identity. [JV]

- [ ] **UI-07** | ENG | P0 | Owner: Developer | Status: OPEN
  Provide accessible text size, contrast, meaningful labels and safe input confirmation without distracting the driver.
  **Verify and retain:** Actual-tablet usability review; settings and long data entry limited to suitable stationary workflows. [ENG]

## PAX payments and reconciliation

- [ ] **PAY-01** | ENG | P0 | Owner: Payment provider and developer | Status: OPEN
  Preserve working PAX integration and obtain production terminal, merchant, SDK and acquirer configuration.
  **Verify and retain:** Provider-approved production readiness evidence; test-card success alone does not validate live settlement. [ENG]

- [ ] **PAY-02** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Send the approved payable amount and currency with a durable unique payment attempt ID linked to the sale.
  **Verify and retain:** Repeated taps, reconnects and backend retries cannot create unintended additional charges. [ENG]

- [ ] **PAY-03** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Treat lost response or timeout as unknown until reconciled with the terminal or provider.
  **Verify and retain:** Disconnect after authorisation; query/reconcile original transaction before retrying. Distinguish decline, cancel, unknown, approved and reversed. [ENG]

- [ ] **PAY-04** | ENG | P0 | Owner: Meter and backend developers | Status: OPEN
  Validate response origin, amount, currency, terminal and reference; protect callbacks and local terminal network.
  **Verify and retain:** Forged Android intent or unrelated network response cannot mark a sale paid; provider-specific security reviewed. [ENG]

- [ ] **PAY-05** | ENG | P0 | Owner: Operator and accountant | Status: OPEN
  Support cash, card and authorised invoice/credit with explicit tips, refunds, reversals and outstanding balance.
  **Verify and retain:** Daily reconciliation matches sales, tender amounts and provider settlement; refund links original record and required authorisation. [ENG]

- [ ] **PAY-06** | DECISION | P0 | Owner: Provider and security reviewer | Status: OPEN
  Keep card capture and sensitive card processing inside the certified payment solution and determine actual PCI DSS responsibilities.
  **Verify and retain:** No PAN, PIN, CVV or track data in app, logs, database or support exports. Acquirer confirms scope; terminal integration does not automatically remove all obligations. [ENG]

- [ ] **PAY-07** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Keep final fare, receipt and payment independent of network availability within approved offline policies.
  **Verify and retain:** Terminal outage does not lose a trip; do not invent offline card approval or bypass required peripheral interlocks. [ENG]

## Receipts shift reports and financial records

- [ ] **ACC-01** | LAW | P0 | Owner: Developer and accountant | Status: OPEN
  Generate taxi sales receipts for every applicable sale, including payment type and referenced statutory receipt fields.
  **Verify and retain:** Approved Norwegian receipt template covers seller identity, numbering, time, service and tax/amount details; bank receipt is not assumed sufficient. [BOOK §§8-2-1–2,5-3-12]

- [ ] **ACC-02** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Provide receipt printing, failed-print retry and marked reprint linked to the original sale.
  **Verify and retain:** Paper-out or reconnect never creates another sale; export/reprint preserves original number and figures. [ENG]

- [ ] **ACC-03** | LAW | P0 | Owner: Developer and accountant | Status: OPEN
  Produce sequential shift reports with licence and meter serial; date/times; trip count; cash/credit and tender splits; cash/card tips; total/occupied km; driver ID; cumulative km/revenue.
  **Verify and retain:** Field-by-field accountant review; kilometre and krone fields support at least six and nine digits respectively. [BOOK §8-2-3]

- [ ] **ACC-04** | LAW | P0 | Owner: Operator and developer | Status: OPEN
  Support dated shift reconciliation and identify its performer; printed shift reports need the driver’s full-name signature.
  **Verify and retain:** Compare counted cash and other tender records to the shift report; discrepancies remain documented. [BOOK §§8-2-3–4]

- [ ] **ACC-05** | LAW | P0 | Owner: Operator | Status: OPEN
  Document report-system outages and maintain pre-numbered manual shift records where required.
  **Verify and retain:** Written outage procedure and reconciliation exercise; this does not authorise an unapproved meter to keep charging. [BOOK §8-2-3]

- [ ] **ACC-06** | LAW | P0 | Owner: Backend developer and operator | Status: OPEN
  Retain required shift and reconciliation documentation for five years after the accounting year ends.
  **Verify and retain:** Restore and reproduce an archived report; corrections preserve originals. Agree expiry and legal holds with accountant. [BOOK §8-2-5]

- [ ] **ACC-07** | GUIDE | P0 | Owner: Centre and backend developer | Status: OPEN
  Provide centre-compatible licence-level annual reporting totals and corrections.
  **Verify and retain:** Sample export reconciles to shifts, including VAT-exclusive cash/credit turnover and total/occupied km; reporting ownership and deadline assigned. [TAX]

## Protected totals and audit evidence

- [ ] **REC-01** | LAW | P0 | Owner: Meter developer and assessor | Status: OPEN
  Maintain non-resettable total vehicle distance, occupied distance, occupied trip count, extras and fares.
  **Verify and retain:** Test state transitions and exceptional trips; totals remain consistent after recovery and cannot be cleared by driver or routine app reinstall. [NO-T §17; MID Annex IX 15]

- [ ] **REC-02** | LAW | P0 | Owner: Howen and assessor | Status: OPEN
  Demonstrate retention of protected totals for one year without external power.
  **Verify and retain:** Storage design and accepted retention evidence; cloud backup alone does not prove instrument retention. [MID Annex IX 15.2]

- [ ] **REC-03** | LAW | P0 | Owner: Meter developer | Status: OPEN
  Expose protected meter state, totals, identification, trip and tariff information through the required secure interface.
  **Verify and retain:** Inspector export schema checked against each prescribed field, including calibration and signal-generator characteristics. [NO-T §18]

- [ ] **REC-04** | LAW | P0 | Owner: Meter developer | Status: OPEN
  Identify and secure legally relevant software; retain required intervention and calibration/software change history.
  **Verify and retain:** Inspector retrieves identity and two-year history from the instrument; unauthorised changes detected. [NO-T §§12–13,36]

- [ ] **REC-05** | ENG | P0 | Owner: Meter and backend developers | Status: OPEN
  Use a durable event journal with sequence, actor/device identity, reason, old/new values and integrity verification.
  **Verify and retain:** Deletion, replay and reorder tests detect manipulation; server anchoring and restricted archives supplement local signatures. Hash chains alone do not defeat a fully compromised device. [ENG]

- [ ] **REC-06** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Commit result, totals and export queue consistently; retain only justified raw measurement evidence.
  **Verify and retain:** Power interruption between writes cannot produce paid-but-missing sales or double totals; storage wear and capacity tested. [ENG]

- [ ] **REC-07** | ENG | P0 | Owner: Security reviewer | Status: OPEN
  Control inspection access without granting unrestricted personal-data or write access.
  **Verify and retain:** Read-only authenticated export, logged access, verifiable manifest and usable offline inspection path. [ENG]

## Route records database and offline synchronisation

- [ ] **DAT-01** | LAW | P0 | Owner: Operator and centre | Status: OPEN
  Confirm route logging duties and capture required driver, licence, vehicle, trip times and GNSS route information.
  **Verify and retain:** Agree continuity and sampling criteria with centre; test tunnels, unavailable GNSS and spoof indicators. Route data does not replace uncounted billable pulses. [NO-R §48d; NO-Y §9]

- [ ] **DAT-02** | LAW | P0 | Owner: Centre and backend developer | Status: OPEN
  Support centre obligations for position retention, accounting retention, EEA storage and authority access.
  **Verify and retain:** Apply 60-day position and five-year-after-year-end accounting retention where NO-Y applies; name the independent annual system-audit owner. [NO-Y §9d]

- [ ] **DAT-03** | ENG | P0 | Owner: Meter and backend developers | Status: OPEN
  Use a local durable outbox and authenticated idempotent upload with stable device, trip, shift and event IDs.
  **Verify and retain:** Duplicates, reordered uploads, server rollback and connection loss converge without double sales or missing records. [ENG]

- [ ] **DAT-04** | ENG | P0 | Owner: Backend developer | Status: OPEN
  Keep private database access behind the API; enforce relationships, uniqueness, transactional writes and company scope.
  **Verify and retain:** Driver A cannot read driver B’s private records or another company’s data; client-supplied company IDs never grant authority. [ENG]

- [ ] **DAT-05** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Define offline duration, storage headroom, expiry of authority and queue limits before release.
  **Verify and retain:** Proposed engineering test: 72-hour offline workload at expected fleet usage; no record loss. Operational limits need approval, not silent indefinite operation. [ENG]

- [ ] **DAT-06** | ENG | P0 | Owner: Meter and backend developers | Status: OPEN
  Version schemas and retain immutable snapshots of tariff, calibration, engine identity and settlement policy for each trip.
  **Verify and retain:** Old trip reproduction after tariff update and migration yields the same accepted result. [ENG]

- [ ] **DAT-07** | ENG | P0 | Owner: Backend developer | Status: OPEN
  Monitor sync lag and acknowledge only durably committed data; show pending and failed uploads.
  **Verify and retain:** Restore-from-backup and replay exercise identifies gaps; archived financial records remain accessible after device replacement. [ENG]

## Security controls on the Howen tablet

These are proposed project controls, to be mapped to current OWASP MASVS and the assessed metrological boundary. No Android security capability is assumed merely because an API exists.

- [ ] **SEC-01** | ENG | P0 | Owner: Howen and security reviewer | Status: OPEN
  Verify locked bootloader, verified boot, OEM patch support, rooting exposure and managed-device capabilities.
  **Verify and retain:** Record actual device evidence and support lifetime; unresolved exploitable platform weaknesses need remediation or a different deployment design. [ANDROID; MASVS]

- [ ] **SEC-02** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Protect per-device keys in Android Keystore; use hardware-backed protection where verified and document fallback limitations.
  **Verify and retain:** Key extraction, backup and device-copy tests; revoke stolen-device credentials. Never ship one shared secret in every APK. [ANDROID]

- [ ] **SEC-03** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Encrypt sensitive local records using reviewed cryptography and protect key recovery, logs and backups.
  **Verify and retain:** Inspect stored files and backup exports; Room alone is not encryption. Redact credentials, payment data and routes from routine logs. [MASVS]

- [ ] **SEC-04** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Use authenticated TLS with proper certificate verification; narrowly isolate any vendor protocol requiring a different transport.
  **Verify and retain:** Intercepted, expired and wrong-host certificates fail; no trust-all code. Document PAX local-network controls and certificate rotation. [MASVS]

- [ ] **SEC-05** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Restrict exported components, permissions, intents, deep links, file sharing and diagnostic interfaces.
  **Verify and retain:** Malicious-app tests cannot start paid trips, alter tariffs, forge payment or export records. Release disables debugging and insecure test entry points. [ANDROID; MASVS]

- [ ] **SEC-06** | ENG | P0 | Owner: Operator and developer | Status: OPEN
  Use kiosk/device management and role-limited service access; protect USB and physical ports.
  **Verify and retain:** Driver cannot leave the operational app to change clock/calibration or install unauthorised software. Kiosk is not a substitute for software and physical protection. [ENG]

- [ ] **SEC-07** | ENG | P0 | Owner: Security reviewer | Status: OPEN
  Threat-model malicious drivers, stolen tablets, compromised admins, forged pulses, malicious updates and network attackers.
  **Verify and retain:** Each attack has preventive/detective controls, residual risk and independent test; plan safe behaviour without destroying active-trip evidence. [ENG]

## Security controls on accounts and services

- [ ] **API-01** | ENG | P0 | Owner: Backend developer | Status: OPEN
  Use a maintained identity solution, individual accounts and strong administrator MFA; avoid shared driver or support credentials.
  **Verify and retain:** Login throttling, recovery, session expiry and revocation tests; production admin access is separately controlled. [ASVS]

- [ ] **API-02** | ENG | P0 | Owner: Backend developer | Status: OPEN
  Enforce authorisation server-side on every object and operation, with least-privilege driver, operator, accountant, installer and support roles.
  **Verify and retain:** Test altered IDs and direct API requests; installer authority is not implicitly granted to a company administrator. [ASVS]

- [ ] **API-03** | ENG | P0 | Owner: Backend developer | Status: OPEN
  Validate input, bind database parameters and protect web sessions, uploads, exports and remote commands.
  **Verify and retain:** Injection, broken-access, replay, CSRF where relevant, upload and rate-limit tests; command expiration and target identity checked. [ASVS]

- [ ] **API-04** | ENG | P0 | Owner: Backend developer | Status: OPEN
  Store server secrets and release keys in managed secret systems with restricted access, rotation and recovery.
  **Verify and retain:** Repository and APK secret scans; revoke a leaked test credential in a rehearsal. No production keys in developer chat or source control. [ENG]

- [ ] **API-05** | ENG | P0 | Owner: Security reviewer | Status: OPEN
  Apply ASVS 5.0 Level 2 as a proposed backend/web baseline and current MASVS controls for the app; record justified exclusions.
  **Verify and retain:** Version-pinned verification matrix plus independent penetration test; no unresolved exploitable critical or high findings at launch. [ASVS; MASVS]

- [ ] **API-06** | ENG | P0 | Owner: Founder | Status: OPEN
  Separate development, staging and production; use synthetic data in Pakistan testing and limit production support access.
  **Verify and retain:** Distinct credentials, databases, payment merchants and signing paths; no production customer database copied to a laptop. [ENG]

- [ ] **API-07** | ENG | P0 | Owner: Backend developer | Status: OPEN
  Protect audit exports and administrative actions; add alerting for unusual access or device/fare discrepancies.
  **Verify and retain:** Simulated credential misuse raises an actionable alert; audit administrator cannot silently edit both event and its archived evidence. [ENG]

## Privacy retention and regulatory security duties

- [ ] **PRV-01** | LAW | P0 | Owner: Operator and privacy reviewer | Status: OPEN
  Document purposes, lawful bases, controller/processor roles, notices, processing records and processor contracts.
  **Verify and retain:** Review each collected field; no default assumption that employee consent legitimises tracking. [GDPR Articles 5,6,13,28,30]

- [ ] **PRV-02** | LAW | P0 | Owner: Operator and privacy reviewer | Status: OPEN
  Assess whether a DPIA is required, particularly for systematic driver/passenger location monitoring.
  **Verify and retain:** Document screening and complete required impact assessment before processing; disable unnecessary AI and biometric features. [GDPR Articles 25,35]

- [ ] **PRV-03** | LAW | P0 | Owner: Founder and privacy reviewer | Status: OPEN
  Assess Pakistan-based development/support access separately from EEA hosting.
  **Verify and retain:** Determine actual recipient/employment relationship and whether international-transfer safeguards are needed; document lawful access, minimisation and transfer assessment before live-data access. [TRANSFER]

- [ ] **PRV-04** | ENG | P0 | Owner: Backend developer | Status: OPEN
  Implement per-record expiry, access limits, legal holds and deletion propagation across backups and restored data.
  **Verify and retain:** Test short-lived routes separately from accounting records; a request for erasure cannot silently delete records still legally required. [GDPR Articles 5,17; BOOK; NO-Y]

- [ ] **PRV-05** | LAW | P0 | Owner: Operator and incident lead | Status: OPEN
  Prepare personal-data incident assessment and notification procedures.
  **Verify and retain:** Rehearse escalation, evidence preservation and applicable 72-hour authority notification; processor escalation is prompt and responsibilities named. [GDPR Articles 32–34]

- [ ] **PRV-06** | DECISION | P0 | Owner: Manufacturer and security reviewer | Status: OPEN
  Assess Cyber Resilience Act applicability for EU sales and separate Norwegian EEA incorporation status.
  **Verify and retain:** Record economic-operator role, product scope and dates. EU reporting provisions apply from 11 September 2026; principal obligations from 11 December 2027. Do not assume a universal December 2026 exemption. [CRA]

- [ ] **PRV-07** | DECISION | P0 | Owner: Manufacturer and Howen | Status: OPEN
  Review radio, electrical, EMC, environmental and product cybersecurity obligations for the complete marketed configuration.
  **Verify and retain:** Current declarations and applicable standards for tablet/radios/peripherals; scope and commencement review includes RED cybersecurity where applicable. A generic CE logo is insufficient. [ENG]

## Remote installation updates and service

- [ ] **OPS-01** | DECISION | P0 | Owner: Howen and founder | Status: OPEN
  Choose a supported deployment method: managed Android distribution if available, otherwise controlled signed APK installation.
  **Verify and retain:** Prove enrollment and remote installation on the purchased device; do not assume Google services, device-owner APIs or silent install support. [ENG]

- [ ] **OPS-02** | ENG | P0 | Owner: Release owner | Status: OPEN
  Keep package identity and signing-key continuity; protect release signing and release manifests.
  **Verify and retain:** Update an enrolled tablet without uninstalling; signature mismatch, tampered package and wrong hardware profile rejected. [ENG]

- [ ] **OPS-03** | LAW | P0 | Owner: Assessor and release owner | Status: OPEN
  Assess legally relevant software and parameter changes before distribution; retain required change evidence.
  **Verify and retain:** Classify each release, obtain required assessment decisions and preserve approved software identity/history. Ordinary app-store approval is not taximeter approval. [NO-T §§12,36; WELMEC]

- [ ] **OPS-04** | ENG | P0 | Owner: Meter developer | Status: OPEN
  Stage updates outside active trips and unresolved payments, with tested migration and interruption recovery.
  **Verify and retain:** Power cut during download/install/schema change leaves a usable approved state and no lost totals. No remote command may bypass trip safety checks. [ENG]

- [ ] **OPS-05** | ENG | P0 | Owner: Release owner | Status: OPEN
  Roll out to a bench unit, one controlled vehicle, then small fleet batches before all 20–30 tablets.
  **Verify and retain:** Version inventory, health metrics and stop criteria; rollback only to an authorised compatible version preserving data. [ENG]

- [ ] **OPS-06** | ENG | P0 | Owner: Operator | Status: OPEN
  Provide service procedures for lost tablet, replacement, seal break, theft, factory reset and ownership transfer.
  **Verify and retain:** Preserve records and identifiers; revoke credentials and arrange installation checks as required. Never clone protected totals into two active meters. [ENG]

- [ ] **OPS-07** | ENG | P0 | Owner: Founder | Status: OPEN
  Define support lifetime, patch response, vulnerability intake and end-of-life plan with Howen.
  **Verify and retain:** Written ownership and rehearsed incident response, including compatible security updates and statutory reporting where applicable. [CRA]

## Test plan and numerical acceptance

Use two separate evidence levels. Developer regression proves software behaviour. Formal metrological and installed tests use accepted procedures, traceable reference equipment and appropriate uncertainty. A low-cost pulse generator is useful for development but is not automatically a calibrated approval reference.

Numerical baseline for assessor confirmation: instrument elapsed-time MPE ±0.1%, minimum allowance 0.2 seconds; distance MPE ±0.2%, minimum 4 metres; fare MPE ±0.1%, minimum including rounding equivalent to the least significant displayed digit. Norwegian installed/in-use limits are time ±0.25%, distance ±3%, fare ±0.1%. Do not use the wider road-distance limit to justify inaccurate software. [NO-T §§23,35; MID Annex IX 7]

Reference exercise: K=2500 pulses/km, 25 Hz, 50% duty for 100 seconds should deliver 2500 pulses and represent 1 km at 36 km/h, after confirming the interface counts one pulse as expected. Independently count pulses and measure time. For finite-pulse mode, verify actual generator behaviour; the seller’s settings are not proof.

Every run records expected and actual values, tolerances, test-equipment identity/calibration, build hash, device/firmware, tariff/K, logs and reviewer. A failed acceptance test remains open even when the UI appears correct.

- [ ] **TST-01** | ENG | P0 | Owner: Tester | Status: OPEN
  Build independent deterministic reference tests for fare, state transitions, units, rounding and tariff schedules.
  **Verify and retain:** All ten Norway tariff sets and all accepted edge cases pass; expected values are not generated by the implementation under test. [ENG]

- [ ] **TST-02** | ENG | P0 | Owner: Tester | Status: OPEN
  Run a pulse-frequency and duty-cycle matrix over the declared range, including zero, slow, typical, near-limit and bursts.
  **Verify and retain:** No unexplained missing/extra counts; repeat app, OS and power faults while an independent pulse reference continues. [ENG]

- [ ] **TST-03** | LAW | P0 | Owner: Assessor and lab | Status: OPEN
  Evaluate environmental, supply, electromagnetic, mechanical and durability performance for the exact instrument.
  **Verify and retain:** Accepted report covers declared temperature/humidity, M3/E3 conditions and required disturbances; a Pakistan road trial is not this laboratory assessment. [NO-T §§24–30; MID]

## Integrated testing and operational readiness

- [ ] **TST-04** | ENG | P0 | Owner: Tester | Status: OPEN
  Run complete trips through minimum/quote/cap settlement, PAX, receipt, shift close, sync and centre export.
  **Verify and retain:** Reconcile measured fare, payable amount, tenders, tips, tax and totals independently; no silent discrepancy. [ENG]

- [ ] **TST-05** | ENG | P0 | Owner: Tester | Status: OPEN
  Exercise payment timeout, printer failure, GNSS gap, storage-full, API outage, token expiry and wrong tariff.
  **Verify and retain:** Each has an explicit approved driver response and recoverable record; no uncontrolled bypass. [ENG]

- [ ] **TST-06** | ENG | P0 | Owner: Tester | Status: OPEN
  Conduct a proposed 72-hour mixed-load soak and fleet-load test representing at least 30 enrolled tablets.
  **Verify and retain:** No unexplained counter/fare divergence, ANRs, growing memory use or unbounded sync queue. This duration is our engineering target, not a statutory threshold. [ENG]

- [ ] **TST-07** | LAW | P0 | Owner: Installer and assessor | Status: OPEN
  Conduct controlled vehicle tests with the actual speed signal, wiring, tyres, K, display and accessories.
  **Verify and retain:** Traceable distance/time results meet installed limits; record vehicle and tyre configuration, direction/low-speed behaviour and seal locations. [NO-T §§31–38]

- [ ] **TST-08** | ENG | P0 | Owner: Backend developer | Status: OPEN
  Test backup restoration, archived-record access and device replacement without duplicating transactions.
  **Verify and retain:** Set and sign recovery objectives before release. Proposed backend targets: RPO ≤15 minutes and RTO ≤4 hours; local durable queue is still necessary and theft can lose unsynced data. [ENG]

- [ ] **TST-09** | ENG | P0 | Owner: Operator and security reviewer | Status: OPEN
  Rehearse driver training, support escalation, incident response and compromised-device isolation.
  **Verify and retain:** Named on-call responsibility and documented exercises; no production use of simulator or test-payment credentials. [ENG]

- [ ] **TST-10** | ENG | P0 | Owner: Release owner | Status: OPEN
  Maintain an evidence index and defect register across all test levels.
  **Verify and retain:** All applicable P0 items accepted; failed tests linked to fixes and retests; independent reviewer signs the release candidate. [ENG]

## European conformity and expansion controls

MID Annex I and Annex IX MI-007 form the common EU taximeter instrument baseline; Norway applies its national implementing requirements. Available MI-007 assessment routes are B+F, B+D or H1. Choose the route with the competent body and manufacturer. Type examination alone is not the entire production-conformity process. [MID]

Use OIML R21 and WELMEC software guidance as agreed assessment references, not as interchangeable certificates or universal operating permission. WELMEC Guide 7.2:2025 is the software guide located in this review; ask the assessor which risk class, instrument type and general-purpose OS, separation, storage, transmission or download extensions apply. [OIML; WELMEC]

A country profile is a controlled release artefact, not a driver-editable language setting. It must bind allowed engine mode, currency/units, tariff rules, fiscal interface, receipts, language, retention, signing and installation requirements. A country cannot be enabled until its profile has a documented local review.

- [ ] **EU-01** | LAW | P0 | Owner: Manufacturer and assessor | Status: OPEN
  Map every applicable MID Annex I and MI-007 requirement to design and evidence, including manufacturer documentation and markings.
  **Verify and retain:** Clause-complete assessor-reviewed matrix, technical file, declaration, approved identification and chosen production-conformity route. [MID]

- [ ] **EU-02** | GUIDE | P0 | Owner: Assessor and developer | Status: OPEN
  Confirm software assessment strategy and controlled download/storage/transmission boundaries.
  **Verify and retain:** Written WELMEC applicability matrix and test plan; no unsupported claim that obfuscation or signing alone meets legal metrology. [WELMEC]

- [ ] **EU-03** | DECISION | P0 | Owner: Founder and local reviewer | Status: OPEN
  Create a separate national and municipal launch profile for every destination market.
  **Verify and retain:** Resolve tariffs, fiscalisation, inspections, language, consumer rights, data rules, local transport licensing and service contracts; block unreviewed countries. [ENG]

- [ ] **EU-04** | ENG | P0 | Owner: Release owner | Status: OPEN
  Maintain a jurisdiction and version compatibility matrix for every deployed meter.
  **Verify and retain:** An installation cannot load another country’s tariff or fiscal profile accidentally; future legal changes have owners and effective dates. [ENG]

## Preliminary European country launch gates

These are researched differences and remaining work, not completed country approvals. Norway remains the only detailed implementation target in this baseline.

- [ ] **CTY-SE** | DECISION | P0 | Owner: Local reviewer | Status: OPEN
  Sweden: resolve approved taximeter configuration, accredited installation/inspection and reporting-centre connection.
  **Verify and retain:** Swedac describes annual inspection and seal controls. Confirm Transportstyrelsen reporting format, transfer timing and applicable alternative-equipment rules before enabling Sweden. [SE1; SE2; SE3]

- [ ] **CTY-DK** | DECISION | P0 | Owner: Local reviewer | Status: OPEN
  Denmark: assess national parallel-price ceiling, dispatch-office duties and authorised installation documentation.
  **Verify and retain:** Review current Færdselsstyrelsen tariff table, control-equipment/data rules and taxameterattest procedure. Norway rates and reports cannot be reused unchanged. [DK1; DK2; DK3]

- [ ] **CTY-FI** | DECISION | P0 | Owner: Local reviewer | Status: OPEN
  Finland: identify applicable meter/data-system route, fare disclosure and receipt requirements.
  **Verify and retain:** Traficom describes trip-identification and payment records. Confirm whether time/distance pricing requires the proposed meter configuration and approve Finnish/Swedish customer documents. [FI1; FI2]

- [ ] **CTY-DE** | DECISION | P0 | Owner: Local reviewer and fiscal provider | Status: OPEN
  Germany: treat metrology and fiscalisation as separate workstreams, including TSE and prescribed exports.
  **Verify and retain:** BMF describes EU-taximeter fiscal scope. Confirm current TSE, DSFinV-TW, reporting, receipt and transition obligations for a new installation plus municipal tariffs. [DE]

- [ ] **CTY-FR** | DECISION | P0 | Owner: Local reviewer | Status: OPEN
  France: verify national metrology and department/local tariff implementation, receipts and periodic checks.
  **Verify and retain:** Official rules describe annual in-service verification. Obtain the current local tariff order and approved software-change/installation procedure. [FR]

- [ ] **CTY-IE** | DECISION | P0 | Owner: Local reviewer | Status: OPEN
  Ireland: validate national fare schedule and meter sealing/verification arrangements.
  **Verify and retain:** Use NSAI and transport authority requirements; pass local installation verification with approved tariff data. [IE]

- [ ] **CTY-GB** | DECISION | P0 | Owner: Local reviewer | Status: OPEN
  Great Britain: review Measuring Instruments Regulations and local licensing/tariff rules separately from EU membership.
  **Verify and retain:** Confirm recognised marking route and council conditions. Northern Ireland needs a distinct review; do not treat all UK rules as identical. [GB]

## Remaining European markets and legal coverage

Not yet assessed individually: Austria, Belgium, Bulgaria, Croatia, Cyprus, Czechia, Estonia, Greece, Hungary, Italy, Latvia, Lithuania, Luxembourg, Malta, Netherlands, Poland, Portugal, Romania, Slovakia, Slovenia and Spain; EEA Iceland and Liechtenstein; Switzerland and other non-EU European countries. Each stays disabled until EU-03 is completed. Regional fiscal or taxi rules can create additional profiles within one country.

Norwegian instrument coverage worksheet: §§1–3 scope/conformity → GOV and EU; §§5–7 suitability, testing and clock → ARC, MET, FLT; §8 interfaces → UI; §§9–11 markings and manuals → EU, UI and HW; §§12–13 protection → MET, REC, SEC; §§14–15 calculation/tariffs → FAR; §16 supply → FLT; §§17–20 totals and secure results → REC/DAT; §§21–22 display → UI; §§23–30 performance/environment → MET/TST; §§31–38 installation/use/history/service → TST, OPS and release gates. Repealed/transitional/enforcement provisions require the applicability check in GOV-06.

Common instrument topics for the assessor’s clause matrix include accuracy under influence quantities/disturbances, repeatability, discrimination, durability, suitability, security, identification, information, indication and further processing. The final matrix must include precise clause text and the certificate’s accepted standards. This document supplies implementation/test work, not a replacement for that controlled assessment matrix.

The December pricing change is now adopted. The authority states a 21 October 2026 decision with average maximum-rate adjustment of 4.1%, effective 1 December 2026. Do not increase every Deluxe component by 4.1%; use the actual statutory table only where it applies. This supersedes the earlier project note that described the change as a proposal. [CAP]

Norway’s operator and centre obligations are separate from the instrument assessment. A conforming meter does not itself obtain a taxi licence, provide the centre’s annual system audit, establish a payment merchant contract or satisfy all privacy responsibilities. Those owners must accept the interfaces and procedures before live use.

- [ ] **LEG-01** | LAW | P0 | Owner: Founder and assessor | Status: OPEN
  Complete a controlled Norwegian clause matrix and close gaps in source access or interpretation.
  **Verify and retain:** Archive current consolidated texts, applicable amendments, full certificate annexes and written assessor decisions. Indexed search excerpts alone are not the submission file. [NO-T; NO-R; BOOK; PRICE]

- [ ] **LEG-02** | ENG | P0 | Owner: Founder | Status: OPEN
  Review legal changes before every country launch and each metrologically significant release.
  **Verify and retain:** Named monitoring owner, effective-date calendar and documented impact review; never copy a future consolidation into current production rules. [ENG]

## Approval evidence and release gates

- [ ] **REL-01** | LAW | P0 | Owner: Manufacturer and assessor | Status: OPEN
  Complete the technical file and applicable conformity procedure for the exact product.
  **Verify and retain:** Architecture, risk analysis, source/build/version control, software descriptions, tests, standards, production controls, certificate and declaration all refer to the same configuration. [MID; JV]

- [ ] **REL-02** | LAW | P0 | Owner: Operator and installer | Status: OPEN
  Complete Norwegian installation arrangements before paid use.
  **Verify and retain:** Valid instrument conformity plus approved installation or documented requested inspection meeting the Norwegian conditions; K, uniquely identified seals, connected accessories and Norwegian manual available. [NO-T §§32–34; JV]

- [ ] **REL-03** | LAW | P0 | Owner: Operator and installer | Status: OPEN
  Document service notifications, altered tyre dimension, seal break, repair and ownership changes as applicable.
  **Verify and retain:** Procedures and contact responsibility agreed; unsafe/nonconforming instruments withdrawn until corrected. [NO-T §§32,38; JV]

- [ ] **REL-04** | ENG | P0 | Owner: Founder | Status: OPEN
  Approve commercial pilot only after all applicable P0 requirements and external dependencies are accepted.
  **Verify and retain:** Named sign-offs: manufacturer/assessor, installer, operator/centre, accountant and security reviewer. Open reboot or certificate boundary gates prohibit paid deployment. [ENG]

- [ ] **REL-05** | ENG | P0 | Owner: Release owner | Status: OPEN
  Archive the exact release package and reproducible deployment record.
  **Verify and retain:** APK hash/signature, source commit, dependencies/SBOM, firmware, approved tariffs, K/vehicle evidence, migrations, training and support runbooks indexed. [ENG]

- [ ] **REL-06** | ENG | P0 | Owner: Founder | Status: OPEN
  Decide objectively at 15 December whether the outcome is development complete, test pilot ready or approved for paid operation.
  **Verify and retain:** Record each status separately. If external evidence remains open, deliver a demonstrable test system and continue assessment; never relabel it approved to meet a date. [ENG]

## Execution sequence and open questions

Stage 1 before fare-engine implementation. Close GOV-01 to GOV-06, capture hardware identity, request certificate annexes and agree reboot tests with the assessor. In parallel, build the independent reference vectors, data contracts, receipt/shift schema and threat model. The existing payment integration is preserved.

Stage 2 after measurement boundary approval. Implement protected measurement, state transitions, fare arithmetic and atomic journal first. Then add UI, receipts, PAX reconciliation, shift closure and offline uploads. Build verification evidence alongside each feature.

Stage 3 on actual hardware. Perform pulse and timing matrices, recovery/fault injection, security testing and accessory tests. Run controlled road tests with a competent installer. Pakistan testing is development evidence; it does not replace Norwegian installation obligations or the assessment body’s tests.

Stage 4 release candidate. Complete metrological assessment tasks, security review, financial/centre acceptance, restoration rehearsal, manuals and deployment trials. Expand only after the release gates pass. Dates depend on supplier and assessor evidence, not just developer availability.

Questions for Howen. Which certificate and legally relevant software cover our exact unit? Which production-conformity route accompanies it? What are counter reset/overflow/edge semantics? Can Datahub independently preserve authenticated pulse and time data across OS restart? What are actual voltage thresholds, approved wiring, RTC and backup behaviour? What are firmware patch and managed-install guarantees?

Questions for assessor. Is our proposed boundary and fault policy assessable? What reboot/supply tests and alternatives are accepted? Which software class/extensions apply? Which changes need reassessment? What display, printer, remote-update, inspection export and protected-storage arrangements are acceptable?

Questions for operator and centre. Which municipality and services launch first? Which tariff/calendar/minimum/extras/quote rules are approved? Who is the centre and what interface/audit does it require? Who signs receipt and shift formats, retention, privacy roles and support access? Who performs installation and maintains seals?

No messages have been sent to suppliers or authorities. These questions are the remaining evidence work, not requests to repeat the SDK files already supplied.

## Supplier evidence and source limitations

VENDOR evidence refers to Howen replies supplied by the owner in this conversation, not independently verified hardware behaviour. They state app-only crashes do not interrupt counting while Android operates; full Android restart does interrupt counting and loses pulses generated during the gap; backup is for save/shutdown; pulse input is 0–32 V with recommended frequency below 10 kHz. The later explicit reboot answer takes precedence over unsupported internet claims about an independently powered MCU.

Howen says its OIML certification used its internal software and a customer obtained MID certification for that customer’s software. No claim is made that NordCab inherits either certification. No certificate number, covered annex or conformity-body acceptance has been verified for our software.

Supplied materials already recorded in project notes: AT5V5 AITaxi Demo APP User Manual_20241104.pdf; AT5_V1V2V5_V1.9.zip; the Datahub demo archive; the technical questionnaire; and the owner’s wiring/calibration images. The prior sample inspection found a pulse callback, not proof of an assessed fare engine. These materials are inputs to the evidence process, not instructions to install firmware or alter seals.

Earlier project notes remain useful context: docs/system-architecture.md and docs/norway-taximeter-requirements.md. This checklist supersedes their proposal-only December price-change statement and extends their implementation coverage. It does not claim a fresh complete source-code or server security audit.

Source status. Linked authorities support the named topics. All engineering acceptance methods are our proposed tests unless explicitly identified as a numerical legal limit. Country profiles are preliminary. Exact fiscal schemas, accepted software boundaries, holiday treatment, peripheral arrangements and reboot handling remain open review items.

Evidence ownership matters. The development team can implement and test the app, but cannot self-issue someone else’s conformity certificate or certify installation without the applicable process. The aim is a defensible, reproducible product file and a secure working meter, not a checklist with unsupported green ticks.

## Source register 1

- **NO-T** [Norwegian taximeter regulation](https://lovdata.no/forskrift/2009-10-01-1226/%C2%A72) — LAW • consolidated indexed excerpts; direct page access partly blocked

- **MID** [Measuring Instruments Directive 2014/32/EU](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:02014L0032-20150127) — LAW • current applicable consolidation located in this review; Annex I and MI-007; future 2028 consolidation is not the 2026 baseline

- **JV** [Justervesenet taximeter guidance](https://www.justervesenet.no/tilsyn/taksametre/) — GUIDANCE • instrument conformity, installation, peripherals and change history

- **BOOK** [Norwegian bookkeeping regulation](https://lovdata.no/nav/forskrift/2004-12-01-1558) — LAW • §§8-2-1 to 8-2-6 and referenced receipt rules; indexed text

- **NO-Y** [Passenger transport act](https://lovdata.no/lov/2002-06-21-45/%C2%A77) — LAW • §9 and §9d; current numbering and commencement need controlled copy

- **NO-R** [Passenger transport regulation](https://lovdata.no/dokument/SF/forskrift/2003-03-26-401) — LAW • §48 and §48d; obtain controlled current text before submission

- **PRICE** [Norwegian taxi pricing regulation and official explanation](https://konkurransetilsynet.no/tema/drosje/ofte-stilte-sporsmal/) — GUIDANCE to FOR-2010-09-30-1307 §§1–4; pricing calculation and scope

- **CAP** [Current and forthcoming maximum-fare changes](https://konkurransetilsynet.no/tema/drosje/prisregulering-og-maksimalpriser/) — AUTHORITY • adopted 21 October 2026; new rates from 1 December 2026

## Source register 2

- **INFO** [Norwegian price information regulation](https://lovdata.no/dokument/SF/forskrift/2012-11-14-1066) — LAW • §25d; controlled receipt/quote applicability review required

- **TAX** [Skatteetaten taxi intermediary reporting guide](https://www.skatteetaten.no/bedrift-og-organisasjon/rapportering-og-bransjer/tredjepartsopplysninger/andre-bransjer/drosjetjenester/rettledning/) — GUIDANCE • annual licence-level reporting and reconciliation

- **DELUXE** [Deluxe Taxi published prices](https://deluxetaxi.no/priser/) — OPERATOR DATA • effective date shown 15 January 2026; not statutory tariffs

- **HOWEN** [Howen AT5 V5 product page](https://www.howentech.com/at5-v5) — VENDOR • claims only; no certificate annex reviewed

- **OIML** [OIML R21 Taximeters 2007](https://www.oiml.org/en/publications/recommendations/en/files/pdf_r/r021-e07.pdf) — ASSESSMENT REFERENCE • confirm accepted edition and coverage with body

- **WELMEC** [WELMEC Software Guide 7.2 2025](https://www.welmec.org/welmec/documents/guides/7.2/2025/WELMEC_Guide_7.2_2025.pdf) — GUIDANCE • applicability and extensions require assessor agreement

- **GDPR** [General Data Protection Regulation](https://eur-lex.europa.eu/eli/reg/2016/679/oj/eng) — LAW • processing, security, rights, impact assessment and transfers

- **TRANSFER** [Datatilsynet transfers outside the EEA](https://www.datatilsynet.no/rettigheter-og-plikter/virksomhetenes-plikter/overforing-av-personopplysninger-ut-av-eos/?print=true) — GUIDANCE • remote access and recipient-specific transfer analysis

## Source register 3

- **ASVS** [OWASP Application Security Verification Standard](https://asvs.owasp.org/) — ENGINEERING • stable ASVS 5.0.0; proposed Level 2 baseline

- **MASVS** [OWASP Mobile Application Security Verification Standard](https://mas.owasp.org/MASVS/) — ENGINEERING • current mobile controls; record chosen release in verification plan

- **ANDROID** [Android security and Keystore documentation](https://developer.android.com/privacy-and-security/keystore) — ENGINEERING • device hardware capabilities must be verified

- **CRA** [European Commission Cyber Resilience Act guidance](https://digital-strategy.ec.europa.eu/en/policies/cyber-resilience-act) — REGULATORY • scope and staged dates; Norway incorporation reviewed separately

- **SE1** [Swedac requirements for taximeters](https://www.swedac.se/amnesomraden/krav-pa-taxameter/) — SWEDEN • inspection and seal requirements

- **SE2** [Transportstyrelsen taximeter guidance](https://www.transportstyrelsen.se/sv/vagtrafik/yrkestrafik/taxi/taxiforetag/taxameter/) — SWEDEN • vehicle equipment and reporting route

- **SE3** [Swedish reporting and booking centres law](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/svensk-forfattningssamling/lag-20141020-om-redovisningscentraler-och_sfs-2014-1020/) — SWEDEN • centre information-security and reporting duties

- **DK1** [Danish national taxi price ceiling](https://www.fstyr.dk/erhverv/taxi/koerselskontorer/takster-for-prisloft) — DENMARK • parallel tariff ceiling

## Source register 4

- **DK2** [Danish taximeter installation guidance](https://www.fstyr.dk/erhverv/taxi/krav-til-vogn-og-indretning/taxameter-installatoer) — DENMARK • authorised installer and installation certificate

- **DK3** [Danish detailed taxi data reporting](https://virk.dk/myndigheder/stat/fstyr/selvbetjening/Indberetning_af_detaljerede_koerselsdata_fra_koerselskontor_for_taxikoersel/) — DENMARK • dispatch-office data response

- **FI1** [Traficom taxi passenger and equipment guidance](https://traficom.fi/en/road-passengers/taxi-passengers) — FINLAND • fare information and trip-data equipment

- **FI2** [Vero taxi entrepreneur guidance](https://www.vero.fi/en/businesses-and-corporations/business-operations/setting-up-a-business/taxi-entrepreneur/) — FINLAND • records, receipts and operator duties

- **DE** [German BMF fiscal rules for EU taximeters](https://ao.bundesfinanzministerium.de/ao/2026/Abgabenordnung/Vierter-Teil/Zweiter-Abschnitt/Erster-Unterabschnitt/Paragraf-146a/inhalt.html) — GERMANY • fiscal-system scope; verify TSE/export implementation separately

- **FR** [French taximeter in-service controls](https://www.legifrance.gouv.fr/codes/section_lc/JORFTEXT000000406641/LEGISCTA000006083509/) — FRANCE • annual verification; local fare rules additional

- **IE** [NSAI taximeter verification](https://www.nsai.ie/legal-metrology/find-an-authorised-verifier/taximeter/) — IRELAND • sealing and verification process

- **GB** [Measuring Instruments Regulations guidance for Great Britain](https://www.gov.uk/government/publications/measuring-instruments-regulations-2016/measuring-instruments-regulations-2016-great-britain) — GREAT BRITAIN • national conformity regime and responsible authorities
