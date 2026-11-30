# Norway taximeter requirements and Howen AT5 V5 assessment

Research date: 2026-11-02. Scope: NordCab running on a Howen AT5 V5 in a Norwegian taxi, with an existing PAX test-payment integration.

## Decision

Howen is a plausible Android hardware platform. It is NOT yet established that the purchased AT5 V5 with NordCab is a conforming Norwegian taximeter. The outstanding evidence is the exact certificate, its annexes, covered firmware/software, permitted interfaces, production conformity evidence and installation specification. A vendor marketing statement cannot establish that our independently developed fare engine is covered.

## Supplier-response update: certification and Android dependency

The owner supplied further Howen answers in chat and the questionnaire at `C:/Users/Administrator/.codex/attachments/b9666f2d-72f6-4004-9e56-c491b8f1efb5/Pasted text.txt`. These are supplier statements, not independently witnessed tests. They supersede earlier uncertainty about the claimed software ownership and counting architecture; certificate scope and performance remain unverified.

| Supplier statement | Engineering consequence / decision |
|---|---|
| Howen's OIML assessment used its internal software; MID assessment used a customer's software under that customer's name | Do not apply either certification automatically to NordCab. Ask the certificate holder/assessor what report reuse, permitted software or separate assessment route is available. A claimed customer success supports feasibility, not coverage of our app. |
| No independent distance-measurement processor; counting depends on Android | A general-purpose application service cannot guarantee measurement while the OS is unavailable. Absence of a dedicated processor is not, by itself, a statutory failure. Evaluate whole-system behavior. |
| Application crash/restart does not stop pulse counting while Android remains operational | Design recovery around a cumulative counter, durable trip baseline, counter generation/reset detection and protected tariff/time state. Confirm how long events/counts remain available and whether any service or driver also restarts with the application. |
| Android crash/restart interrupts counting; distance during the gap may be unrecoverable | Main technical risk. Saving previous readings does not reconstruct missing vehicle pulses. Prevent silent seamless resumption or fabricated distance/fare. A reboot with normal supply must be considered separately from the supply-failure provision. |
| Backup power supports safe data save/shutdown, not guaranteed ongoing measurement | Treat backup as shutdown protection only until measured. Obtain worst-case hold-up time, signal/supply continuity and shutdown-event/persistence guarantees. |
| Acquisition interval 0.1 seconds; electrical range still to be confirmed | 10 acquisitions/second does not establish a 10-pulse/second input limit or verified counting accuracy. Ask whether all edges accumulate between SDK reads or only levels are sampled; obtain maximum frequency, minimum high/low width, voltage thresholds, protection and counter overflow/reset behavior. |

The earlier questionnaire gives a broad negative answer to measurement while Android is busy or the app restarts. The later app-only restart clarification narrows that answer; counting under heavy CPU/I/O load remains a test item. Screen-off operation is stated to be supported. K-factor protection via RFID and recorded changes is also claimed, but must be inspected for authorization, bypass protection, persistence and required history. The quoted standard package contains tablet/power/pulse cables; printer and passenger display are not confirmed included. GPS fallback is described by Howen as typically outside taximeter conformity coverage; do not use it to patch billable reboot gaps without assessment approval.

### Required validation before treating this configuration as a production meter

1. Identify the precise Howen OIML and customer MID types, certificate numbers, annexes, covered V5 revisions and software; establish whether the assessed unit is the same architecture as the purchased one.
2. With a traceable pulse generator, compare generated/SDK counts at supported frequencies, duty cycles and electrical limits, under load, screen-off, app kill/relaunch, service restart and controlled OS reboot. Capture lost/extra pulses, timestamps, counter resets and reboot cause.
3. Test short supply dips and sustained main-power loss separately; prove preserved data and the applicable state transition. Norway T §16/MID Annex IX point 9 addresses supply faults, not blanket permission to lose distance during an ordinary OS crash.
4. Present measured failure behavior and proposed fail-safe handling to the assessment body. Detection/stop/audit may be part of a permitted design, but cannot be declared sufficient without evaluation; interval timing must be trustworthy, and a stop detected only after reboot cannot recover missed measurements.
5. If behavior is unacceptable, evaluate either a separately assessed meter engine with Howen as its UI, or an approved independent distance counter. Do not assume the optional Datahub supplies persistent independent counting; this has not been demonstrated.

Updated project position: suitable for continued integration prototyping; standalone certified-meter suitability remains conditional. A three-week compliance completion commitment is premature until certificate boundary and OS/power-loss behavior are resolved.

This is a sourced engineering requirements inventory and evidence plan, not a certificate, an authority-issued checklist, or a completed conformity assessment. It maps the instrument rules and adjacent software obligations; final applicability depends on the actual certified configuration, operating area, operator/dispatch role and assessment body's interpretation. No real-hardware compliance tests have been performed. No application code was changed during this research.

## Evidence and source hierarchy

1. Use the current consolidated Norwegian regulations and applicable MID requirements as the baseline.
2. Use Justervesenet's operational guidance for inspection preparation and responsibility boundaries.
3. Treat consultation papers, proposed alternative-control-equipment rules and older explanatory documents as context, not permission to replace a taximeter.
4. Obtain the device's certificate annexes and assessment-body interpretation before deciding which NordCab functions are legally relevant.
5. Product pages establish vendor claims only. Sample SDK code establishes example operations, not certification.

Some direct Lovdata/EUR-Lex page opens were blocked. Relevant consolidated provisions were available through indexed source excerpts. The original Lovdata LTI text was used only to cross-check environmental topics, not as proof that later amendments do not exist. Before freezing an assessment submission, obtain controlled copies of the currently applicable texts and confirm outstanding commencement changes with the assessor.

## Authorities and responsibility

- Justervesenet: taximeter metrology, conformity/market surveillance and vehicle installation control. A competent conformity-assessment body evaluates the instrument through the applicable route; vehicle inspection is a separate step.
- Skatteetaten: accounting records and applicable reporting obligations.
- Transport/licensing authorities and the taxi dispatch centre: vehicle/operator duties, trip-position records and required integrations.
- Konkurransetilsynet and consumer authorities: pricing and customer information.
- Datatilsynet: personal-data protection.

Do not treat these as one generic taxi-department app approval. Our deliverable must identify the manufacturer, software supplier, installer, operator and dispatch centre, with a named owner for each obligation. Justervesenet's manufacturer definition can include instruments developed under one's own brand for one's own use. [J]

## Instrument requirements: coverage index and engineering evidence

The following is a section-by-section WORK PLAN. The evidence column is our proposed verification work, not a claim that the authority mandates a particular test implementation. Read the linked provision and certificate together for acceptance details. [T], [M]

| ID | Provision / topic | Evidence to assemble | Owner / present status |
|---|---|---|---|
| T01 | T §§1-3: scope, definitions, assessment | Instrument boundary drawing; certificate and annex review; accessory/interface inventory | Howen + assessor; open |
| T02 | T §§5-6: construction and suitability | Architecture, failure analysis, test interface, isolation of measurement from other app features | Shared; open |
| T03 | T §7: real-time clock | Clock source, drift report, adjustment permissions, DST and active-trip tests | Hardware + software; open |
| T04 | T §8: peripheral compatibility | Printer, roof sign, PAX and communications capability matrix; secured disconnection behavior | Shared; PAX payment works per owner, other evidence open |
| T05 | T §§9-10: identification and instructions | Device-label photos, serials, assessment markings, operating conditions, Norwegian manual | Howen + supplier; open |
| T06 | T §11: installation design | Signal/power wiring diagram and inspection points | Vendor + installer; open |
| T07 | T §12: tamper protection | Software identity screen, signed-release policy, physical/electronic seal design, event extraction | Shared; open |
| T08 | T §13: protected parameters | Calibration/tariff roles, controlled changes, durable timestamped register and access tests | Shared; open |
| T09 | T §14; M Annex IX: S/D operation | Reference vectors for both meter modes and protected mode selection | Meter implementer; open |
| T10 | T §15: tariff transitions | Versioned schedule, transition tests, effective-version record | Meter implementer; open |
| T11 | T §16: supply failure | Engine-crank brownout and sustained power-cut traces, recovered state comparison | Hardware + software; untested |
| T12 | T §17: lifetime totals | Counter design, increment vectors, reboot/uninstall/reset/overflow tests, retention evidence | Meter implementer; open |
| T13 | T §18: secure data interfaces | Inspectable export covering state, totals, meter identity, trip amounts and tariff information | Meter + NordCab; partial foundations |
| T14 | T §§19-20: durable results | Protected storage/export, transaction correlation, recovery and retention plan | Shared; partial local storage |
| T15 | T §§21-22: presentation | Passenger-view/day/night tests, units, fare/extras distinction, receipt comparison | UI + installer; concept only |
| T16 | T §§23-25: measurement performance | Separate bench time, distance, fare/rounding tests and repeatability reports | Assessor/lab + implementer; open |
| T17 | T §§26-30: environment | Approved temperature, M3/E3, humidity, EMC and supply test reports for exact configuration | Howen/lab; evidence missing |
| T18 | T §§31-34: use and installation | Operator assignment, vehicle binding, seal map, installation request/approval, connected peripherals | Operator + installer; pending hardware |
| T19 | T §35: installed accuracy | Vehicle distance/time/fare test results with reference equipment | Installer/Justervesenet; untested |
| T20 | T §36: inspection history | Inspector export and retention tests for calibration/software changes | Shared; open |
| T21 | T §§37-38: service and inspections | Inspection access; tyre-size, seal-break, repair and reinspection procedures | Operator + installer; open |

Sections 4 (repealed) and 39-41 (enforcement, transition and commencement) do not create extra app screens. They remain legal applicability checks. MID Annex I and Annex IX must also be mapped by the assessment body; satisfying this table is not a substitute for that work. [T], [M]

The detailed acceptance worksheet must explicitly cover these easily missed items:

- MID operating states: available disables fare calculation; occupied calculates; stopped shows the amount and disables at least time charging. Mode S switches time/distance at crossover speed; mode D applies both throughout. Selection is protected. [M Annex IX]
- Non-resettable totals: vehicle distance, occupied distance, occupied-trip count, extras and fares; demonstrate one-year preservation after power disconnection. [T §17]
- Keep inspection-relevant software/calibration changes in the instrument for at least two years, with date/time for calibration changes; protect and expose the legally relevant software identity. [J], [T §§12-13,36]
- Environmental evidence: declared operating/supply conditions; temperature span at least 80 degrees Celsius using permitted endpoints; M3 vibration/shock and E3 electromagnetic suitability; applicable humidity tests. A generic rugged-tablet or CE claim is not this test report. Verify the consolidated wording with the assessor. [T §§26-30]
- Day/night passenger readability, labelled units, separate identification of extras, permanent receipt/result evidence and secure external retrieval are acceptance topics even if the driver screen looks correct. [T §§18-22]

### Numerical verification targets to preserve

These distinguish instrument assessment from installed/in-use checks. Do not use vehicle tolerances to justify a less accurate software engine. [T §§7,23,35]

| Check | Published limit |
|---|---|
| Real-time clock | 0.02% accuracy; adjustment bounded to 2 min/week; no adjustment during trips; automatic seasonal changes |
| Time, instrument assessment | ±0.1%; minimum error allowance 0.2 s |
| Distance, instrument assessment | ±0.2%; minimum error allowance 4 m |
| Fare, instrument assessment | ±0.1%; minimum allowance tied to least significant displayed digit, including rounding |
| Time, installation/use | ±0.25% |
| Distance, installation/use | ±3% |
| Fare, installation/use | ±0.1% |

For power cuts, the mandated behavior must be reconciled with our generic recovery design: short supply dips preserve correct operation/data; a longer supply failure ends the existing measurement and returns to the available state. Do not implement unconditional resumption of a running fare after every power loss. [T §16]

## Pricing and customer flow

For transport within the pricing regulation's scope, parallel charging applies time AND distance throughout the journey. Where an applicable quote/fixed price exists, compare it with the metered total and charge the lowest applicable amount. Contract/tender exceptions and geographical maximum-price applicability must be established for the actual service. A configurable meter's ability to change a tariff does not establish that a given commercial tariff is lawful. [P]

Customer flow needs a quote capture step when the destination information triggers that obligation, plus a receipt explaining pricing components and the quote. Do not invent one national maximum fare or permanently embed today's maximum-price table; rates and scope can change. The authority's 2026 page describes a proposed future adjustment, which is not automatically an enacted tariff. [C], [P]

Proposed implementation evidence:

- Deterministic parallel-fare reference vectors, including long moving trips, waiting, short trips and rounding boundaries.
- Immutable offered-price, fixed-price and metered-price fields; settlement decision with reason and adjustment trace.
- Tariff version/effective-date management; permissioned configuration; controlled release process.
- Separately identified permitted extras, tolls and tips; no silent overwriting of measured fare.
- Passenger-readable fare/tariff display and matching receipt; confirm whether the mounted tablet alone is visible enough or a passenger display is needed.

## Accounting, receipts and shift records

The current taxi accounting provisions require meter registration of cash/credit sales, customer receipts identifying payment method, sequential shift reports linked to licence and meter, transaction records and shift reconciliation. [B §§8-2-1 to 8-2-4]

Shift-report fields include date/start/end, trip count, cash/credit breakdown and payment instruments, cash/card tips, total/occupied kilometres, driver identification, cumulative distance and revenue. The required minimum digit capacities are six for kilometres and nine for kroner. Printed shift reports require the driver's full-name signature; an outage has a documented manual-report procedure. [B]

Our work plan:

- Define a canonical receipt schema against B §5-3-12 and its referenced fields; include seller identity, numbering/time, service description, amounts/taxes as applicable, payment method, and taxi pricing detail. Have the accountant/assessor validate the exact printed/electronic form.
- Confirm the physical printer and integration. A PAX bank receipt is not automatically the taxi sales receipt or shift report.
- Separate revenue, money collected, outstanding credit, tips, refunds and reversals. Reconcile PAX references with sales rather than treating a successful socket send as payment.
- Make reports reproducible from protected records, with audited corrections and stable numbering.
- Define retention by record class. Do not copy older guidance's ten-year statement into code without checking current law. For dispatch-centre accounting data, Y §9d states five years after the accounting year. [Y]

## Trip tracking, dispatch centre and privacy

Y §9d requires dispatch-centre collection of specified driver/vehicle/meter and trip information, 60-day position retention, five-year accounting retention after year-end, EEA storage of the specified data, authority access and an annual independently evidenced system audit. These are dispatch-centre obligations; confirm whether NordCab supplies a centre's system or integrates with an existing centre. A private tablet database alone does not perform that role. [Y]

R §48d specifies trip-position records within the taximeter system, including driver, licence, vehicle registration, start/end timing and GNSS data. Design continuous route collection with an explicit gap/failure policy rather than assuming two endpoint coordinates are sufficient. Agree sampling/continuity criteria with the responsible centre/authority. [R], [G]

Proposed engineering controls: local route buffering, authenticated upload, scoped access, company isolation, export jobs, record-specific retention/deletion, backup/restore evidence and EEA hosting review. Keep personal data out of general debug logs. Establish controller/processor responsibilities, legal bases, notices, contracts and risk assessment; consider DPIA obligations. Camera recording/face identification are a separate privacy scope, not a presumed requirement for taximeter approval. Leave AI demo features outside the first release unless specifically justified. [D]

## Howen suitability: what the evidence supports

| Question | Evidence / finding | Verdict |
|---|---|---|
| Can it host an Android app? | AT5 V5 product page advertises Android 11 and app support | Plausible; install/test exact unit |
| Does it expose measurement-related data? | Previously inspected local TestTool OIML sample uses HowenManager pulse callbacks and calibration-based distance calculations | Integration foundation; units, protection and hardware behavior unverified |
| Is there sample code? | Supplied ZIP contains APK and nested TestTool project with Howen.jar | Yes; source is not a compliance certificate |
| Does the AI Taxi guide prove a fare engine? | Prior review found driver recognition/passenger-detection setup | No such proof from that guide |
| Does Howen claim certification? | V5 page says OIML certification by NMi and “MID certified *” | Vendor claim; certificate/scope unavailable |
| Does certification cover V5 + NordCab? | No reviewed certificate annex, software identifiers or change policy | Not established |
| Is a fare/tariff SDK confirmed? | Pulse sample does not establish a protected vendor fare/tariff API | Open |
| Is the installed signal generator/wiring suitable? | No purchased-unit wiring/calibration evidence | Open |
| Are printer/sign/PAX/display integration and lockouts conforming? | PAX test payments reported working; remaining configuration not assessed | Partial operational evidence only |
| Are power/clock/security/environmental properties proven? | No reviewed reports for this exact configuration | Open |
| Is there evidence of Norwegian deployment acceptance? | No Norwegian acceptance record verified for this configuration | Open |

Howen's public certification image could not be retrieved during this research. No certificate number, validity, annex content or complete-instrument scope was verified. Do not infer that no valid certificate exists; request it and verify with its issuing body. OIML testing/certification and MID market-conformity procedures are not interchangeable, and neither alone proves the national installation requirements. [H], [M], [N]

The published Norwegian model overview is dated 2025-09-16 and expressly says it is not guaranteed current. A text search found no Howen entry; this is NOT evidence of prohibition or refusal and must not be presented as a definitive approval register. [L]

The local Howen directory also contains a Datahub demo and MCU upgrade file. Only archive member names were inspected in this pass. That establishes another sample is available, not its protocol behavior or certification. Do not flash firmware or alter calibration based on demo instructions.

## NordCab gaps found in the inspected code

This is a targeted inspection, not a full audit of every module or the backend.

| Priority | Finding | Required next work |
|---|---|---|
| Blocker | Meter/certified-software boundary unknown | Resolve with supplier and assessor before selecting fare-engine ownership |
| High | MainActivity's flexible mode adds waiting time below a speed threshold and distance otherwise | Replace/route to confirmed compliant parallel pricing for applicable Norwegian services; preserve proper meter-mode separation |
| High | FareCalculator uses Double and accepts waiting minutes, not whole-trip time | Define precise amounts/rounding and a reference-tested mode D implementation if NordCab owns calculation |
| High | Inspected ShiftEntity stores dates, trip count, earnings and sync state only | Add the required report schema, counters, payment/tip breakdown, reconciliation and signature process |
| High | Inspected ride storage records endpoints | Verify or add the full GNSS route subsystem; endpoints do not establish continuous logging |
| High | App-level audit logging exists | Assess durable coverage, protection, change history and inspection export; logging alone is not tamper resistance |
| High | PAX test-card payments already work according to owner | Preserve integration; verify production provisioning, lost-response recovery, amount correlation and duplicate handling |
| High | No conformity file or hardware tests reviewed | Build the evidence pack alongside implementation; don't mark controls passed from source inspection alone |

Relevant project files: `MainActivity.kt`, `domain/fare/FareCalculator.kt`, `data/local/ShiftEntity.kt`, `data/local/RideEntity.kt`, `utils/AuditLogger.kt` under `app/src/main/java/com/app/nordcab/`.

## Specific evidence request to Howen / supplier

This requests missing certification evidence, not the SDK files already supplied. Suggested text to send yourself; nothing has been sent:

> We intend to use our NordCab Android application on the purchased AT5 V5 for Norwegian taxi operations. Please provide the complete MID taximeter certificate (MI-007), all annexes/amendments and applicable production-conformity evidence, EU Declaration of Conformity and full OIML certificate/test-report references. Identify the exact covered hardware revision, firmware, legally relevant software names/versions/checksums, markings and assessment body.
>
> Is the certified item a complete taximeter/fare engine, a distance-measurement component, or an Android host requiring separate certified software? Does the approved configuration permit an independently developed application to calculate and display fare? If not, provide the supported API to your protected meter/fare subsystem and the change-assessment procedure for third-party software.
>
> Please supply the approved signal-generator/vehicle wiring and K-factor procedure, sealing plan, power-failure/clock/counter behavior, environmental reports, permitted printer/roof-sign/payment/display/communications interfaces and accessory-failure interlocks. Confirm whether the HW-HUB02 is required. Provide any evidence of this exact configuration being accepted in Norway and the installation/Norwegian manual package available.

## Questions to Justervesenet / assessment body

1. With the actual certificate attached, where is the legally relevant boundary for NordCab + AT5 V5 + signal generator + PAX + printer/display?
2. What evaluation is required if NordCab computes fare rather than reading a vendor fare engine? Which conformity route and software evidence apply?
3. Which national accessory/interlock requirements and customer display/receipt arrangements apply to this setup?
4. What protected change history, remote-update, calibration, data-access and power-loss evidence should be supplied?
5. Confirm current requirements and commencement status of any alternative-control-equipment rules at the planned deployment date; identify any updated official checklist.

No contact has been made on the user's behalf. Written clarification plus reviewed certificates is the gate for a firm software scope and deadline.

## Release gate

Do not label the app “Norway compliant” from a working demo. First close certificate scope, implementation traceability, bench tests, physical vehicle tests, records/reporting acceptance, operator/centre integration and the required conformity/installation process. Software work can proceed on test adapters, records, pricing vectors and UI while evidence is collected.

## Sources

- **[T]** [Norwegian taximeter regulation, consolidated indexed provisions](https://lovdata.no/nav/forskrift/2009-10-01-1226/%C2%A72). FOR-2009-10-01-1226; check the controlled current version before submission.
- **[M]** [MID Directive 2014/32/EU](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX%3A32014L0032), Annex I and Annex IX (MI-007); evaluate applicable consolidated version/EEA implementation with assessor.
- **[J]** [Justervesenet taximeter guidance](https://www.justervesenet.no/tilsyn/taksametre/).
- **[B]** [Bookkeeping regulation](https://lovdata.no/nav/forskrift/2004-12-01-1558), §§8-2-1 to 8-2-4 and referenced receipt rules.
- **[P]** [Konkurransetilsynet taxi pricing FAQ](https://konkurransetilsynet.no/tema/drosje/ofte-stilte-sporsmal/) and [pricing scope/current updates](https://konkurransetilsynet.no/tema/drosje/prisregulering-og-maksimalpriser/).
- **[C]** [Government explanation of customer quote/receipt rules](https://www.regjeringen.no/no/dokumenter/nou-2023-22/id2986922/?ch=5), section 4.7.1; confirm the live price-information provisions for the final receipt design.
- **[Y]** [Passenger transport act, current indexed §9d](https://lovdata.no/dokument/NL/lov/2002-06-21-45/%C2%A7krono).
- **[R]** [Passenger transport regulation, indexed consolidated text](https://lovdata.no/nav/forskrift/2003-03-26-401/%C2%A752f), §48d.
- **[G]** [Government explanation of GNSS trip logging](https://www.regjeringen.no/no/dokumenter/prop.-39-l-20232024/id3018257/?ch=5); statutory current wording takes priority.
- **[D]** [Datatilsynet privacy by design/default](https://www.datatilsynet.no/rettigheter-og-plikter/virksomhetenes-plikter/innebygd-personvern-og-personvern-som-standard/) and [Norwegian personal-data legislation/GDPR](https://lovdata.no/dokument/NL/lov/2018-06-15-38/%2A).
- **[H]** [Howen AT5 V5 product claims](https://www.howentech.com/at5-v5).
- **[L]** [Justervesenet model overview dated 2025-09-16](https://www.justervesenet.no/wp-content/uploads/2025/09/Oversikt-over-taksametertyper-i-Norge-160925.pdf); non-exhaustive, not an approval decision for NordCab.
- **[N]** [NMi certification regulation](https://nmi.nl/wp-content/uploads/2026/04/NMI_Certification_Regulation_Issue_3_Version_3_20260401.pdf); MID and OIML-CS are separate schemes.

Local SDK observations refer to the previous read-only inspection of `AT5_V1V2V5_V1.9.zip` supplied by the owner. No new SDK or APK was executed in this research.
