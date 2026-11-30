# Our Complete Meter App Checklist

For Arslan • Full plain English edition • 142 tracked items

This is your complete Meter App work plan. It keeps every tracked item from the technical checklist and explains what we will do, why it matters, who handles it and how we will check it. Nothing is checked as finished yet.

## What this document covers

Our first product is an Android meter app on the seven inch Howen AT5 V5 for your company in Norway. It includes driver login, shifts, trips, tariffs, fares, payments, receipts, history, security, testing and remote updates. It also includes the server, database and dashboard connections that the meter needs.

This is not the complete feature specification for a separate driver phone app or the whole office dashboard. Those need their own detailed plans. For our first release, the driver’s meter functions live on the Howen tablet. Selling to other companies and other countries is a later stage.

## How to use the boxes

Leave a box empty while an item is being discussed, built or tested. Tick it only when the “Finished when” condition has evidence and the responsible reviewer agrees. If an item does not apply, record who decided that and why. Later-country items apply before launching in that country, not automatically before Norway.

Use the notes space below each item for a result, test date, file name or question. The short ID, such as PAY-03, links the item to the technical checklist. You do not need to memorise these IDs or legal references.

## What the names mean

You = Arslan, arranging company decisions and outside contacts. Me = the coding assistant helping with design, code, tests and documents. You or an assigned person must run physical tests and authorise business actions. Howen = the hardware supplier. Installer = the person fitting and calibrating the meter in a vehicle.

Approval specialist = the competent assessment body or specialist who determines the required assessment and acceptable evidence. Accountant = the person checking financial records. Taxi centre = the centre responsible for the agreed dispatch/reporting connection. Security/privacy reviewer = someone qualified to independently review those subjects.

The 142 boxes include software work, supplier answers, testing and outside responsibilities. They do not mean 142 screens to build, and you do not need to perform every task yourself.

## Our working order

First, resolve certificate coverage and measurement during an Android restart. Howen confirms that pulses during a complete restart are not counted or recovered. We need an accepted design; saving old app data cannot recreate missing pulses.

Next, agree the driver screens and exact pricing rules. In parallel, prepare test examples, record formats and security decisions.

Then build and test distance, time, fare calculation and reliable saving. Add payments, receipts, shifts, history and the office connection around that working core.

After that, test the actual tablet and accessories in the office and vehicle. Test failures as deliberately as normal journeys.

Finally, complete the required product and installation processes, prepare drivers/support and install an authorised release in small batches.

Mid-December is our planning target. We will report three milestones separately: software built, tests passed, and ready for paid taxi use. Missing assessment or hardware evidence cannot be solved by changing the label on a release.

## What the driver will see

Login → Open shift → Ready screen → Start trip → Live fare and distance/time → Stop trip → Payment → Receipt → Trip history → Close and reconcile shift. Faults, unpaid amounts and pending uploads remain visible. Ordinary drivers do not get unrestricted calibration or tariff-editing screens.

## Find the right part of the checklist

1. Decisions before we build the meter (GOV-01 to GOV-06)

2. Plan the software before coding (ARC-01 to ARC-03)

3. Connect and check the Howen hardware (HW-01 to HW-06)

4. Make distance and time correct (MET-01 to MET-06)

5. Driver login shifts and history (DRV-01 to DRV-06)

6. Start run and finish trips (TRP-01 to TRP-07)

7. Calculate and protect the fare (FAR-01 to FAR-07)

8. Agree the Deluxe tariff details (TAR-01 to TAR-02)

9. Handle crashes power cuts and missing signals (FLT-01 to FLT-07)

10. Make the tablet and accessories usable (UI-01 to UI-07)

11. Take PAX and other payments reliably (PAY-01 to PAY-07)

12. Issue receipts and close the accounts (ACC-01 to ACC-07)

13. Protect meter totals and the change history (REC-01 to REC-07)

14. Connect the database and work without internet (DAT-01 to DAT-07)

15. Secure the tablet (SEC-01 to SEC-07)

16. Secure accounts and the office connection (API-01 to API-07)

17. Protect people’s information (PRV-01 to PRV-07)

18. Install update and maintain the fleet (OPS-01 to OPS-07)

19. Test the meter before road use (TST-01 to TST-03)

20. Test the complete business journey (TST-04 to TST-10)

21. Prepare the shared European foundation (EU-01 to EU-04)

22. Prepare later European country launches (CTY-SE to CTY-GB)

23. Keep legal evidence complete and current (LEG-01 to LEG-02)

24. Decide whether the product can launch (REL-01 to REL-06)

## 1 Decisions before we build the meter

- [ ] **GOV-01 Agree who is responsible**
  **We will do:** Name the company responsible for the meter, the software team, installer, taxi operator and taxi centre.
  **Why:** Everyone needs to know which documents and duties belong to them.
  **Who:** You and the approval specialist
  **Finished when:** A written list assigns every responsibility, including who signs the product documents.
  Evidence or question: __________ Checked by/date: __________

- [ ] **GOV-02 Check the actual certificates**
  **We will do:** Get the full certificates and attachments, then check the exact tablet, software and permitted setup they cover.
  **Why:** A certificate for somebody else’s app may not cover ours.
  **Who:** You, Howen and the approval specialist
  **Finished when:** The issuing body and specialist confirm what can be reused and what our product still needs.
  Evidence or question: __________ Checked by/date: __________

- [ ] **GOV-03 Choose who calculates the fare**
  **We will do:** Decide whether our app calculates the official fare or displays the result from an already assessed meter system.
  **Why:** We must know which part is responsible for the measurement and price.
  **Who:** Me, Howen and the approval specialist
  **Finished when:** A written design identifies the approved source of distance, time, fare, totals and records.
  Evidence or question: __________ Checked by/date: __________

- [ ] **GOV-04 Resolve distance lost during Android restart**
  **We will do:** Keep sending test pulses while Android restarts, measure what is lost and agree an acceptable design.
  **Why:** Howen says pulses during a full Android restart are not recovered.
  **Who:** You, Howen and the approval specialist
  **Finished when:** There is a witnessed test and written acceptance of the proposed behaviour, or we choose another measurement arrangement.
  Evidence or question: __________ Checked by/date: __________

- [ ] **GOV-05 Choose our taxi centre connection**
  **We will do:** Decide whether we supply the centre’s system or connect to an existing centre.
  **Why:** A tablet alone does not perform the centre’s reporting and record duties.
  **Who:** You and the taxi centre
  **Finished when:** The centre agrees what information we send, how we send it and who checks the system.
  Evidence or question: __________ Checked by/date: __________

- [ ] **GOV-06 Confirm the rules for our launch**
  **We will do:** Check the laws that apply on the actual launch date and keep copies.
  **Why:** Rules can change, and a proposal is not permission to use a different meter.
  **Who:** You and the approval specialist
  **Finished when:** The specialist confirms the applicable rules, dates and any exceptions in writing.
  Evidence or question: __________ Checked by/date: __________

## 2 Plan the software before coding

- [ ] **ARC-01 Keep measuring separate from other screens**
  **We will do:** Separate the measurement and fare code from maps, bookings and other features.
  **Why:** A problem on another screen must not damage the meter result.
  **Who:** Me
  **Finished when:** Deliberately crashing an unrelated feature does not corrupt the measurement, fare display or saved result.
  Evidence or question: __________ Checked by/date: __________

- [ ] **ARC-02 Give every amount a clear meaning**
  **We will do:** Keep the measured fare, customer amount due and money actually paid as separate values.
  **Why:** A quote, discount or failed payment must not erase what the meter measured.
  **Who:** Me
  **Finished when:** The tablet and office system agree on each value, and conflicting or repeated commands cannot change a trip twice.
  Evidence or question: __________ Checked by/date: __________

- [ ] **ARC-03 Turn this checklist into work steps**
  **We will do:** Create a work list with dependencies, responsible people and tests.
  **Why:** We need to finish essential work before adding optional features.
  **Who:** Me, with your decisions
  **Finished when:** Every applicable checklist item has a work task and a clear way to prove it is complete.
  Evidence or question: __________ Checked by/date: __________

## 3 Connect and check the Howen hardware

- [ ] **HW-01 Record exactly which tablet we have**
  **We will do:** Record the serial number, hardware version, Android version, security update date and Howen software versions.
  **Why:** Different versions can behave differently and have different certificate coverage.
  **Who:** You and me, with Howen
  **Finished when:** Photos and exported versions match the equipment described in the approval documents.
  Evidence or question: __________ Checked by/date: __________

- [ ] **HW-02 Get a clear wiring diagram**
  **We will do:** Confirm the power, ignition, ground, speed-signal and accessory connections.
  **Why:** An unclear or incorrect connection can cause damage or wrong measurements.
  **Who:** Howen and the installer
  **Finished when:** Howen supplies an unambiguous diagram and a competent installer checks the wiring.
  Evidence or question: __________ Checked by/date: __________

- [ ] **HW-03 Confirm the allowed speed signal**
  **We will do:** Confirm voltage, pulse shape, frequency, polarity and the shortest pulse the input can read.
  **Why:** The stated 0–32 V range and frequency below 10 kHz do not describe every electrical detail.
  **Who:** Howen and the tester
  **Finished when:** The complete input specification is documented and the bench signal stays within it.
  Evidence or question: __________ Checked by/date: __________

- [ ] **HW-04 Understand what the pulse numbers mean**
  **We will do:** Check whether the software counts pulses or edges, how large the counter can become and when it resets.
  **Why:** A wrong conversion can double the distance or lose part of it.
  **Who:** Me
  **Finished when:** Known input counts match the tablet readings, including delayed, repeated and reset readings.
  Evidence or question: __________ Checked by/date: __________

- [ ] **HW-05 Test the tablet while it is busy**
  **We will do:** Send pulses while the tablet handles heavy work, screen-off, app crashes and Howen service restarts.
  **Why:** Normal background activity must not quietly change distance or time.
  **Who:** Me and the tester
  **Finished when:** An independent reference shows no unexplained missing or extra measurements in each test.
  Evidence or question: __________ Checked by/date: __________

- [ ] **HW-06 Check what the CAN Datahub really does**
  **We will do:** Find out whether this exact Datahub independently records distance and time while the tablet restarts.
  **Why:** A CAN connection does not itself prove it can recover lost distance.
  **Who:** Howen and the approval specialist
  **Finished when:** Its documents and a physical test demonstrate its behaviour; we do not assume an MCU filename proves anything.
  Evidence or question: __________ Checked by/date: __________

## 4 Make distance and time correct

- [ ] **MET-01 Convert pulses into distance correctly**
  **We will do:** Use the vehicle’s calibration number to convert accepted pulses into kilometres and speed.
  **Why:** Pulses are electrical signals, not kilometres by themselves.
  **Who:** Me
  **Finished when:** At a verified setting of 2500 pulses per kilometre, 2500 accepted pulses gives 1 km and 25 pulses per second represents 36 km/h.
  Evidence or question: __________ Checked by/date: __________

- [ ] **MET-02 Calibrate and protect each vehicle**
  **We will do:** Set the calibration number, called K, against an accepted distance reference and protect it from unauthorised changes.
  **Why:** Tyres and vehicle signals affect the reading; a driver must not freely alter it.
  **Who:** Installer and approval specialist
  **Finished when:** The calibration passes its test and dated changes remain available for two years. A tyre estimate alone is not our approval test.
  Evidence or question: __________ Checked by/date: __________

- [ ] **MET-03 Stop trips with invalid calibration**
  **We will do:** Bind the calibration to the correct vehicle and meter, and reject missing or impossible settings.
  **Why:** A correctly written fare app still gives a wrong price with a wrong distance setting.
  **Who:** Me
  **Finished when:** A trip cannot start with zero, invalid or mismatched calibration; authorised changes have a recorded reason.
  Evidence or question: __________ Checked by/date: __________

- [ ] **MET-04 Check the real clock**
  **We will do:** Verify the clock’s accuracy and the restrictions on correcting it, including seasonal clock changes.
  **Why:** The clock can affect both time records and tariff selection.
  **Who:** Howen and approval specialist
  **Finished when:** Tests meet the documented clock limits and the specialist approves how clock changes are handled during trips.
  Evidence or question: __________ Checked by/date: __________

- [ ] **MET-05 Keep trip timing stable**
  **We will do:** Measure elapsed trip time without letting a phone-style clock adjustment add or remove charged time.
  **Why:** Manual time changes, internet time correction and restarts can otherwise distort a journey.
  **Who:** Me
  **Finished when:** Tests for clock changes, timezone changes and reboots show correct timing or a clearly recorded fault.
  Evidence or question: __________ Checked by/date: __________

- [ ] **MET-06 Test distance time and price separately**
  **We will do:** Make it possible to check each measurement separately using suitable reference equipment.
  **Why:** One correct total fare can hide an incorrect distance or clock.
  **Who:** Me, tester and approval specialist
  **Finished when:** Independent tests pass the applicable limits, with different checks for the instrument and its vehicle installation.
  Evidence or question: __________ Checked by/date: __________

## 5 Driver login shifts and history

- [ ] **DRV-01 Register the tablet and driver**
  **We will do:** Connect each tablet to its authorised company, vehicle and licence, then allow assigned drivers to log in.
  **Why:** We need to know who drove each trip and prevent access from unknown devices.
  **Who:** Me, with your company details
  **Finished when:** Wrong or removed accounts are rejected; any offline login permission has an agreed expiry.
  Evidence or question: __________ Checked by/date: __________

- [ ] **DRV-02 Open a shift safely**
  **We will do:** Save the driver, vehicle, start time and opening meter totals when a shift starts.
  **Why:** All trips and payments need to belong to the right shift.
  **Who:** Me
  **Finished when:** Repeated taps create one shift, and restarting the app brings back that same saved shift.
  Evidence or question: __________ Checked by/date: __________

- [ ] **DRV-03 Close and reconcile a shift**
  **We will do:** Show the shift totals, money received and differences before closing the shift.
  **Why:** An unfinished trip or uncertain card payment must not disappear at closing time.
  **Who:** Me and your accountant
  **Finished when:** Open issues remain traceable and later corrections are added visibly rather than changing the original report silently.
  Evidence or question: __________ Checked by/date: __________

- [ ] **DRV-04 Handle driver changes**
  **We will do:** Provide a safe logout and handover process that preserves the current trip and shift records.
  **Why:** A change of driver or expired login must not erase a running fare.
  **Who:** Me
  **Finished when:** Handover and account-expiry tests keep records intact and restrict new work according to the agreed policy.
  Evidence or question: __________ Checked by/date: __________

- [ ] **DRV-05 Show useful trip history**
  **We will do:** Let authorised users find trips, receipts, shifts and payment status, and reprint a receipt.
  **Why:** Drivers and office staff need to answer customer questions without changing past journeys.
  **Who:** Me
  **Finished when:** The right users can find permitted records; original fares, payments and corrections remain clearly separate.
  Evidence or question: __________ Checked by/date: __________

- [ ] **DRV-06 Show device health and support details**
  **We will do:** Provide a simple screen showing app version, connections, pending uploads and faults.
  **Why:** Support needs useful information without giving the driver dangerous settings.
  **Who:** Me
  **Finished when:** A protected support export helps diagnose problems without exposing unnecessary customer details or allowing calibration changes.
  Evidence or question: __________ Checked by/date: __________

## 6 Start run and finish trips

- [ ] **TRP-01 Make the meter state obvious**
  **We will do:** Provide clear Available, Running and Stopped states with the correct charging behaviour.
  **Why:** The driver and passenger must know whether the meter is charging.
  **Who:** Me
  **Finished when:** Every change of state is tested; Available does not calculate a fare and Stopped stops at least time charging as assessed.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TRP-02 Prevent two trips starting together**
  **We will do:** Check readiness before Start and allow only one active trip per meter.
  **Why:** Double taps or repeated commands must not create two fares.
  **Who:** Me
  **Finished when:** Start checks the driver, shift, calibration, tariff, storage and required equipment; repeated requests create one trip.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TRP-03 Save the start before showing the trip**
  **We will do:** Save the trip identity, starting pulse reading, timing details and tariff together.
  **Why:** A crash immediately after Start must not leave an unrecorded journey.
  **Who:** Me
  **Finished when:** Stopping the app at each saving step restores one consistent trip or a clearly recorded fault.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TRP-04 Handle waiting correctly**
  **We will do:** Keep normal waiting inside the active trip and distinguish it from ending the trip.
  **Why:** Norwegian parallel pricing can charge time even when the car is not moving.
  **Who:** Me, with your tariff decisions
  **Finished when:** Waiting time is counted once; a casual Pause button cannot suppress required charges.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TRP-05 Keep cancellations and corrections**
  **We will do:** Record cancelled trips, mistakes, no-shows and unpaid trips with a reason.
  **Why:** Deleting a journey would hide business and measurement records.
  **Who:** Me and your accountant
  **Finished when:** Every adjustment keeps a link to the original trip, who made it and why; its effect on totals is approved.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TRP-06 Finish the meter before taking payment**
  **We will do:** Save the final measured result and then begin the payment process.
  **Why:** A card failure must not restart the trip or erase the sale.
  **Who:** Me
  **Finished when:** A failed or pending payment leaves the trip and its original fare safely recorded.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TRP-07 Explain faults to the driver**
  **We will do:** Show clear instructions when measurement cannot be trusted and prevent an unsafe return to normal charging.
  **Why:** The app must not present invented distance as a valid fare.
  **Who:** Me
  **Finished when:** The driver sees the problem and support details; unknown distance is not filled in using guesses or GPS without assessment approval.
  Evidence or question: __________ Checked by/date: __________

## 7 Calculate and protect the fare

- [ ] **FAR-01 Use the correct charging method**
  **We will do:** Provide the required meter calculation modes and lock the Norway setup to its approved pricing method.
  **Why:** Charging only distance while moving and only time while waiting is not the same as parallel charging.
  **Who:** Me and approval specialist
  **Finished when:** Tests prove the required modes; drivers cannot switch Norway trips into an unauthorised method.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FAR-02 Calculate money precisely**
  **We will do:** Use exact money arithmetic and one agreed rounding method.
  **Why:** Small rounding errors can grow over many readings and trips.
  **Who:** Me
  **Finished when:** Short, long and fractional-time journeys match independently calculated examples without rounding every incoming reading.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FAR-03 Respect quotes and fixed prices**
  **We will do:** Save applicable quotes and fixed prices alongside the meter total, then select the lowest applicable total under the Norwegian rules.
  **Why:** The customer should receive the applicable price protection.
  **Who:** Me, with your business rules
  **Finished when:** Tests cover each price being lowest, extras, ties and destination changes; any contract exception is documented.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FAR-04 Agree extras minimums and tax**
  **We will do:** Write down how minimum fares, tolls, extra charges, discounts, taxes and tips are handled.
  **Why:** The same journey must produce the same amount in the meter, receipt and accounts.
  **Who:** You, accountant and me
  **Finished when:** You approve calculation examples and the order of charges; tips never secretly increase the measured fare.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FAR-05 Agree calendar and passenger rules**
  **We will do:** Define day, evening, night, weekend, holiday and passenger-band rules using Norwegian time.
  **Why:** Ambiguous holiday wording or a boundary crossing can select the wrong tariff.
  **Who:** You, me and approval specialist
  **Finished when:** Examples before and after each boundary are approved, including whether a running trip keeps or changes its tariff.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FAR-06 Check legal maximum prices**
  **We will do:** Confirm which maximum-price rules apply to our operating area and services at launch.
  **Why:** Deluxe prices are company prices, not a national permission to charge them everywhere.
  **Who:** You and the pricing reviewer
  **Finished when:** There is an approved area/service list and tests against the applicable launch-date limits.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FAR-07 Send tariff updates securely**
  **We will do:** Give each approved tariff a version and start date, and reject unauthorised or altered tariff files.
  **Why:** A remote update must not secretly change the price of a running trip.
  **Who:** Me
  **Finished when:** Wrong-country, damaged, expired or replayed tariff files are rejected; running trips retain their approved pricing record.
  Evidence or question: __________ Checked by/date: __________

## 8 Agree the Deluxe tariff details

- [ ] **TAR-01 Approve our exact launch tariff**
  **We will do:** Confirm the ten Deluxe tariff rows, passenger bands, holiday dates, minimums, extras and effective date.
  **Why:** The public price page leaves business details that need an exact answer.
  **Who:** You
  **Finished when:** You sign off one complete tariff file after the applicable legal price checks.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TAR-02 Check every tariff with examples**
  **We will do:** Prepare expected fares for every tariff and important boundary.
  **Why:** Testing only the day rate could leave other prices wrong.
  **Who:** Me and tester
  **Finished when:** An independent calculation agrees with all ten rates, minimums, quotes and schedule boundaries.
  Evidence or question: __________ Checked by/date: __________

## 9 Handle crashes power cuts and missing signals

- [ ] **FLT-01 Treat each kind of failure separately**
  **We will do:** Distinguish an app crash, Howen-service failure, Android restart, short voltage dip and longer power loss.
  **Why:** They do not necessarily preserve the same measurements or permit the same recovery.
  **Who:** Me
  **Finished when:** Each failure has its own test, event record and agreed driver response.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FLT-02 Recover after an app crash**
  **We will do:** Use saved trip details and a verified continuing counter to recover the trip once.
  **Why:** The app should not lose or double-count readings that remain available.
  **Who:** Me
  **Finished when:** Crashes at different saving points produce no duplicated fares or totals, on the actual Howen software version.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FLT-03 Get a decision on Android reboot behaviour**
  **We will do:** Show the measured reboot gap and agree what the meter may do afterwards.
  **Why:** An app restart solution cannot recover pulses Android never counted.
  **Who:** Approval specialist, with Howen and me
  **Finished when:** The specialist records the accepted treatment of fare, totals, warnings and further operation; this question stays open until resolved.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FLT-04 Handle short and long power failures**
  **We will do:** Implement the assessed behaviour for temporary voltage drops and longer interruptions.
  **Why:** Automatically resuming every interrupted trip may be wrong.
  **Who:** Howen, me and approval specialist
  **Finished when:** Timed tests preserve the required data; longer failures end the measurement and return to Available as required by the accepted design.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FLT-05 Detect other measurement problems**
  **We will do:** Detect missing signals, reset counters, impossible readings, clock problems, full storage and damaged records.
  **Why:** A plausible-looking fare can still be incorrect.
  **Who:** Me
  **Finished when:** Each fault has a tested rule for warning, stopping new work and recovery; the app never hides unknown readings with estimates.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FLT-06 Evaluate another measurement arrangement if needed**
  **We will do:** If this setup cannot meet the accepted behaviour, assess an independent protected counter/clock or separate approved meter engine.
  **Why:** We need a workable product design if the present hardware is unsuitable.
  **Who:** You and approval specialist
  **Finished when:** Any replacement proves continuous counting, secure transfer and accepted assessment coverage; adding a box is not automatic approval.
  Evidence or question: __________ Checked by/date: __________

- [ ] **FLT-07 Measure backup power performance**
  **We will do:** Measure how long backup power lasts and whether saving finishes safely under heavy load.
  **Why:** Howen says backup is intended for saving and shutdown, not guaranteed continued metering.
  **Who:** Howen and tester
  **Finished when:** Tests record hold-up time and data survival; we do not claim the meter keeps operating unless proven.
  Evidence or question: __________ Checked by/date: __________

## 10 Make the tablet and accessories usable

- [ ] **UI-01 Make the fare visible to passengers**
  **We will do:** Show fare, meter state, units and extras clearly in daylight and darkness.
  **Why:** The passenger must be able to read the installed display.
  **Who:** Me and installer
  **Finished when:** Checks from the passenger seat confirm readability or establish that a separate passenger display is needed.
  Evidence or question: __________ Checked by/date: __________

- [ ] **UI-02 Design for the actual seven inch tablet**
  **We will do:** Use large clear controls and show the important trip information without clutter.
  **Why:** A desktop demo can look different on the real tablet.
  **Who:** Me, with your feedback
  **Finished when:** Actual-tablet tests cover touch accuracy, glare, long Norwegian text and payment/fault messages without hiding essential fare information.
  Evidence or question: __________ Checked by/date: __________

- [ ] **UI-03 Connect the required accessories**
  **We will do:** Connect the agreed display, printer, communications equipment, PAX and roof sign where used.
  **Why:** A working app alone does not prove the installed meter has the required equipment.
  **Who:** Howen, installer and me
  **Finished when:** The approved accessory list and disconnect tests match the required setup, including protected automatic prevention of operation where applicable.
  Evidence or question: __________ Checked by/date: __________

- [ ] **UI-04 Control the roof sign**
  **We will do:** Make the roof sign follow the required trip states when fitted.
  **Why:** The sign must not show the taxi as available during an occupied or stopped trip.
  **Who:** Installer and me
  **Finished when:** Tests show the sign off in Running and Stopped, including after recovery.
  Evidence or question: __________ Checked by/date: __________

- [ ] **UI-05 Remove test controls from driver use**
  **We will do:** Keep simulated distance buttons, fake payments and developer settings out of the production driver screen.
  **Why:** Test tools must not create real sales or manipulate distance.
  **Who:** Me
  **Finished when:** The release app and driver permissions cannot access these controls; test devices and records are clearly separate.
  Evidence or question: __________ Checked by/date: __________

- [ ] **UI-06 Provide Norwegian instructions**
  **We will do:** Prepare everyday operating instructions, fault guidance and installation information in Norwegian.
  **Why:** Drivers, installers and inspectors need to use the system correctly.
  **Who:** Me, with operator and installer review
  **Finished when:** A driver follows the guide through a trip and fault; the inspector can find the required identity and records.
  Evidence or question: __________ Checked by/date: __________

- [ ] **UI-07 Make screens easy and safe to use**
  **We will do:** Use readable text, good contrast, clear labels and suitable confirmation steps.
  **Why:** Small or confusing controls can cause mistakes in a moving vehicle.
  **Who:** Me, with driver feedback
  **Finished when:** Real-device review confirms easy operation; lengthy settings and data entry are reserved for appropriate stationary use.
  Evidence or question: __________ Checked by/date: __________

## 11 Take PAX and other payments reliably

- [ ] **PAY-01 Prepare live PAX payments**
  **We will do:** Keep the working integration and obtain the correct live merchant, terminal and software setup.
  **Why:** Successful test-card payments do not prove real money will settle correctly.
  **Who:** You, payment provider and me
  **Finished when:** The payment provider confirms production readiness and the final configuration is tested.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PAY-02 Prevent accidental double charges**
  **We will do:** Give each payment attempt a saved identity and send the exact amount and currency.
  **Why:** Repeated taps or reconnects must not start another charge by accident.
  **Who:** Me
  **Finished when:** Repeated payment requests do not create unintended extra transactions and stay linked to the right trip.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PAY-03 Check uncertain card results before retrying**
  **We will do:** Treat a missing response as unknown until we check the original transaction.
  **Why:** The card may have been charged even when the tablet did not receive the answer.
  **Who:** Me and payment provider
  **Finished when:** A connection-loss test finds the true result before another charge is attempted.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PAY-04 Accept only genuine payment responses**
  **We will do:** Check that the result belongs to our terminal, transaction, amount and currency.
  **Why:** Another app or a fake network message must not mark a trip paid.
  **Who:** Me
  **Finished when:** Forged or unrelated responses are rejected; the provider’s required connection protection is used.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PAY-05 Record different payment types clearly**
  **We will do:** Handle cash, card and authorised credit, with separate tips, refunds, reversals and outstanding money.
  **Why:** Revenue, collected money and money still owed are different.
  **Who:** Me, you and accountant
  **Finished when:** Shift and provider totals reconcile; refunds require permission and point back to the original sale.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PAY-06 Keep sensitive card details out of our app**
  **We will do:** Let the approved payment solution handle card entry and confirm our remaining payment-security duties.
  **Why:** We should not expose card numbers, PINs or other sensitive card information.
  **Who:** Payment provider and security reviewer
  **Finished when:** Inspection finds no such data in our app, logs or database, and the provider confirms the responsibility boundaries.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PAY-07 Handle payment and internet outages**
  **We will do:** Keep trip results and payment status safe when a connection is unavailable.
  **Why:** A payment outage must not erase the completed journey.
  **Who:** Me and operator
  **Finished when:** The approved fallback process works; the app never invents offline card approval or bypasses required accessory controls.
  Evidence or question: __________ Checked by/date: __________

## 12 Issue receipts and close the accounts

- [ ] **ACC-01 Create the proper taxi receipt**
  **We will do:** Build the Norwegian taxi sales receipt with required business, sale, tax and payment details.
  **Why:** A bank-terminal slip is not automatically the taxi’s complete sales receipt.
  **Who:** Me and accountant
  **Finished when:** The accountant checks the template against the applicable fields and every required sale produces its receipt.
  Evidence or question: __________ Checked by/date: __________

- [ ] **ACC-02 Print and reprint without duplicate sales**
  **We will do:** Handle empty paper, printer reconnection and clearly identified copies.
  **Why:** Retrying a print must not create another transaction.
  **Who:** Me
  **Finished when:** Reprints keep the original number and figures; printer failures leave a recoverable record.
  Evidence or question: __________ Checked by/date: __________

- [ ] **ACC-03 Produce a complete shift report**
  **We will do:** Include shift times, driver, licence, meter serial, trips, sales by payment type, tips, total/occupied kilometres and cumulative totals.
  **Why:** You need a complete record for each driver shift.
  **Who:** Me and accountant
  **Finished when:** Reports are sequentially numbered; the accountant verifies every field and the required number capacity.
  Evidence or question: __________ Checked by/date: __________

- [ ] **ACC-04 Compare the shift report with collected money**
  **We will do:** Provide a dated reconciliation showing who checked it and record differences; arrange the required signature on printed reports.
  **Why:** The report alone cannot tell us whether the cash actually matches.
  **Who:** You, driver, accountant and me
  **Finished when:** Counted money and payment records are compared with the report, with differences and signatures preserved.
  Evidence or question: __________ Checked by/date: __________

- [ ] **ACC-05 Prepare a manual report procedure**
  **We will do:** Keep the required pre-numbered manual shift records and explain when to use them.
  **Why:** A report-system outage still needs a documented business record.
  **Who:** You and accountant
  **Finished when:** A practice outage records the reason and reconciles the manual report afterwards; this is not permission to use an unapproved meter.
  Evidence or question: __________ Checked by/date: __________

- [ ] **ACC-06 Keep financial records for the required period**
  **We will do:** Store and retrieve the required shift and reconciliation records for five years after the accounting year ends.
  **Why:** Old records may be needed for accounts or inspection.
  **Who:** Me, operator and accountant
  **Finished when:** An archived report can be restored and reproduced; original records remain visible after corrections.
  Evidence or question: __________ Checked by/date: __________

- [ ] **ACC-07 Supply the taxi centre’s reporting totals**
  **We will do:** Provide the agreed yearly totals per licence, including sales and distance information.
  **Why:** The centre needs reliable figures for its reporting duties.
  **Who:** Me and taxi centre
  **Finished when:** A sample export matches the shift records, uses the required tax treatment and has a named reporting owner.
  Evidence or question: __________ Checked by/date: __________

## 13 Protect meter totals and the change history

- [ ] **REC-01 Keep protected lifetime totals**
  **We will do:** Maintain total vehicle distance, occupied distance, occupied trip count, extras and fares that drivers cannot reset.
  **Why:** Deleting a shift or reinstalling an app must not become a way to hide meter activity.
  **Who:** Me and approval specialist
  **Finished when:** Exceptional trips and recovery tests keep consistent totals; ordinary driver actions cannot clear them.
  Evidence or question: __________ Checked by/date: __________

- [ ] **REC-02 Keep totals through long power disconnection**
  **We will do:** Prove the instrument retains the protected totals for one year without external power.
  **Why:** Cloud storage alone does not prove the meter itself meets this requirement.
  **Who:** Howen and approval specialist
  **Finished when:** The storage design and accepted retention evidence cover the actual installed instrument.
  Evidence or question: __________ Checked by/date: __________

- [ ] **REC-03 Let inspectors read required meter information**
  **We will do:** Provide a protected way to read meter state, identity, totals, trip details, tariff and calibration information.
  **Why:** Inspection must be possible without guessing or changing the meter.
  **Who:** Me and approval specialist
  **Finished when:** The inspector’s export includes every required field in an agreed usable format.
  Evidence or question: __________ Checked by/date: __________

- [ ] **REC-04 Show software identity and protected changes**
  **We will do:** Make the important meter software identifiable and preserve required software/calibration changes and intervention history.
  **Why:** Inspectors need to know whether the assessed system was altered.
  **Who:** Me
  **Finished when:** The meter exposes the correct software identity and required two-year history; unauthorised changes are detected.
  Evidence or question: __________ Checked by/date: __________

- [ ] **REC-05 Keep a history that reveals tampering**
  **We will do:** Record who changed important data, when, why and what changed, with checks against deletion or reordering.
  **Why:** A simple editable log is not strong evidence.
  **Who:** Me and security reviewer
  **Finished when:** Tampering tests raise a detectable discrepancy; protected server copies supplement device records rather than relying on a local hash alone.
  Evidence or question: __________ Checked by/date: __________

- [ ] **REC-06 Save trips totals and upload tasks together**
  **We will do:** Make important updates complete together or recover consistently after interruption.
  **Why:** A sale could otherwise be saved without its totals, or counted twice.
  **Who:** Me
  **Finished when:** Power cuts between saving steps do not create missing sales or duplicate totals; storage capacity and wear are considered.
  Evidence or question: __________ Checked by/date: __________

- [ ] **REC-07 Give inspectors safe read access**
  **We will do:** Allow authorised inspection and exports without general editing power or unnecessary access to people’s information.
  **Why:** Inspection should not create a security or privacy weakness.
  **Who:** Me and security reviewer
  **Finished when:** Read-only access works when required, is logged and produces a verifiable export.
  Evidence or question: __________ Checked by/date: __________

## 14 Connect the database and work without internet

- [ ] **DAT-01 Record the required trip route**
  **We will do:** Save the required driver, vehicle, licence, trip times and location records, with an agreed approach to gaps.
  **Why:** Two endpoint locations may not provide the required trip record.
  **Who:** Me, operator and taxi centre
  **Finished when:** Route logging and upload are tested in poor reception and tunnels; location data is not used to invent missing billable pulses.
  Evidence or question: __________ Checked by/date: __________

- [ ] **DAT-02 Meet the centre’s record duties**
  **We will do:** Support its required route and financial retention, EEA storage, authority access and annual independent system review.
  **Why:** These duties extend beyond the tablet app.
  **Who:** Taxi centre and me
  **Finished when:** The centre accepts the process, including applicable 60-day route and five-year-after-year-end accounting periods and its review owner.
  Evidence or question: __________ Checked by/date: __________

- [ ] **DAT-03 Upload records without duplicates**
  **We will do:** Save outgoing records locally and retry safely when internet returns.
  **Why:** Connections can drop after the server has already received a record.
  **Who:** Me
  **Finished when:** Repeated and out-of-order uploads end with one correct copy of each trip, shift and event.
  Evidence or question: __________ Checked by/date: __________

- [ ] **DAT-04 Keep the database behind a secure service**
  **We will do:** Let the app request only permitted records through the server, without direct database passwords in the app.
  **Why:** A copied app or changed request must not expose the whole company database.
  **Who:** Me
  **Finished when:** Tests reject access to another driver’s private records or another company’s data.
  Evidence or question: __________ Checked by/date: __________

- [ ] **DAT-05 Set clear offline limits**
  **We will do:** Agree how long the app may work offline, how much data it stores and when new work must stop.
  **Why:** Unlimited offline use can leave expired permissions or full storage unnoticed.
  **Who:** You and me
  **Finished when:** A proposed 72-hour offline workload passes; operating limits are agreed separately and shown clearly to the driver.
  Evidence or question: __________ Checked by/date: __________

- [ ] **DAT-06 Keep the rules used for each trip**
  **We will do:** Save which tariff, calibration, price rules and meter software produced each result.
  **Why:** A new tariff must not rewrite the explanation of an old journey.
  **Who:** Me
  **Finished when:** An old trip still has the same original result and rule history after updates and database changes.
  Evidence or question: __________ Checked by/date: __________

- [ ] **DAT-07 Show missing and delayed uploads**
  **We will do:** Display pending uploads and monitor how far tablets are behind the server.
  **Why:** You need to know when the office view is incomplete.
  **Who:** Me
  **Finished when:** Only safely stored records are acknowledged, and recovery tests identify gaps after restoring the server or replacing a tablet.
  Evidence or question: __________ Checked by/date: __________

## 15 Secure the tablet

- [ ] **SEC-01 Check Howen’s Android protection**
  **We will do:** Check protection against unauthorised system changes, rooting and old security weaknesses, plus Howen’s update support.
  **Why:** An old or easily altered Android system weakens the whole product.
  **Who:** Howen and security reviewer
  **Finished when:** Actual device evidence and a support commitment are reviewed; serious unresolved weaknesses have an acceptable remedy.
  Evidence or question: __________ Checked by/date: __________

- [ ] **SEC-02 Give each tablet its own protected identity**
  **We will do:** Use a separate protected security key for each device, using verified secure hardware where available.
  **Why:** A stolen identity should not unlock every taxi.
  **Who:** Me
  **Finished when:** Copying device files does not create an authorised second meter, and a stolen device can be revoked.
  Evidence or question: __________ Checked by/date: __________

- [ ] **SEC-03 Protect saved personal information**
  **We will do:** Encrypt sensitive records and protect their keys, backups and support logs.
  **Why:** Someone who obtains stored files should not easily read customer or driver information.
  **Who:** Me
  **Finished when:** Stored-data and backup checks pass; ordinary database software alone is not mistaken for encryption.
  Evidence or question: __________ Checked by/date: __________

- [ ] **SEC-04 Protect communication connections**
  **We will do:** Use properly verified encrypted connections, with reviewed controls for any special PAX connection.
  **Why:** An attacker on a network must not quietly read or replace trusted messages.
  **Who:** Me
  **Finished when:** Fake, expired or wrong-server certificates fail; there is a safe plan for changing certificates later.
  Evidence or question: __________ Checked by/date: __________

- [ ] **SEC-05 Stop other apps controlling the meter**
  **We will do:** Restrict Android permissions, shared files, payment callbacks and entry points into the app.
  **Why:** An unrelated app must not start trips, change tariffs or fake a payment.
  **Who:** Me
  **Finished when:** Attack tests fail, and the release contains no open debugging or developer back doors.
  Evidence or question: __________ Checked by/date: __________

- [ ] **SEC-06 Restrict driver access to device settings**
  **We will do:** Use supported device management to limit installations, USB access and protected settings.
  **Why:** The driver’s tablet should remain an operational meter, not an unrestricted personal device.
  **Who:** You, Howen and me
  **Finished when:** A driver cannot change protected clock/calibration settings or install unauthorised apps; physical protection is also addressed.
  Evidence or question: __________ Checked by/date: __________

- [ ] **SEC-07 Test realistic attacks**
  **We will do:** Consider stolen tablets, dishonest users, compromised administrators, fake pulses and malicious updates.
  **Why:** Security needs to cover business abuse as well as internet attacks.
  **Who:** Me and security reviewer
  **Finished when:** Each important attack has tested controls and a recorded remaining risk, without destroying active-trip evidence.
  Evidence or question: __________ Checked by/date: __________

## 16 Secure accounts and the office connection

- [ ] **API-01 Protect logins**
  **We will do:** Use individual accounts, protected password recovery and an extra login check for administrators.
  **Why:** Shared passwords and weak recovery make unauthorised access easier.
  **Who:** Me
  **Finished when:** Repeated guessing, expired sessions and removed users are handled correctly; administrator accounts have strong additional protection.
  Evidence or question: __________ Checked by/date: __________

- [ ] **API-02 Check permission on every request**
  **We will do:** Give drivers, operators, accountants, installers and support staff only their necessary powers.
  **Why:** Hiding a button is not enough if someone can send the same request directly.
  **Who:** Me
  **Finished when:** Changing record IDs or calling a hidden function does not grant extra access; installer powers are separate from normal company administration.
  Evidence or question: __________ Checked by/date: __________

- [ ] **API-03 Reject harmful or repeated requests**
  **We will do:** Check all input, uploads, exports and remote commands on the server.
  **Why:** Bad data or a replayed command must not damage records or bypass a rule.
  **Who:** Me
  **Finished when:** Security tests for malicious input and repeated requests pass; remote commands expire and identify their intended device.
  Evidence or question: __________ Checked by/date: __________

- [ ] **API-04 Keep passwords and signing secrets safe**
  **We will do:** Store server credentials and app-signing keys in protected systems with controlled access and recovery.
  **Why:** A leaked release key or database password can compromise the fleet.
  **Who:** Me and release owner
  **Finished when:** Code and app scans find no production secrets; a rehearsal proves a leaked credential can be replaced safely.
  Evidence or question: __________ Checked by/date: __________

- [ ] **API-05 Get an independent security check**
  **We will do:** Use recognised web and Android security checklists and arrange an independent attack test.
  **Why:** Our own testing can miss weaknesses.
  **Who:** You, me and security reviewer
  **Finished when:** The agreed review is documented and serious exploitable findings are fixed and retested before launch.
  Evidence or question: __________ Checked by/date: __________

- [ ] **API-06 Separate testing from live operations**
  **We will do:** Use separate systems, payment accounts and credentials, with made-up customer data for development.
  **Why:** Testing in Pakistan must not accidentally expose live passengers or charge real customers.
  **Who:** Me and you
  **Finished when:** Test and production connections cannot be confused; live customer databases are not copied to development laptops.
  Evidence or question: __________ Checked by/date: __________

- [ ] **API-07 Watch important administrative activity**
  **We will do:** Record sensitive actions and alert on unusual access, device behaviour or fare discrepancies.
  **Why:** A problem needs to be noticed while it can still be investigated.
  **Who:** Me
  **Finished when:** A simulated misuse produces an actionable alert, and one administrator cannot silently alter all copies of the evidence.
  Evidence or question: __________ Checked by/date: __________

## 17 Protect people’s information

- [ ] **PRV-01 Explain why we collect each piece of data**
  **We will do:** Document what we collect, why it is allowed, who is responsible and which suppliers process it.
  **Why:** Customer and driver information needs a clear purpose and responsible owner.
  **Who:** You and privacy reviewer, with me
  **Finished when:** Notices, contracts and data lists are reviewed; driver consent is not assumed to justify every form of tracking.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PRV-02 Review the risks of tracking**
  **We will do:** Assess location monitoring and complete a formal privacy-impact review if required.
  **Why:** Trip routes can reveal sensitive information about people.
  **Who:** You and privacy reviewer
  **Finished when:** The required review is finished before live collection; unnecessary face recognition and camera features stay outside this release.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PRV-03 Check support access from Pakistan**
  **We will do:** Review who may see live data from Pakistan and what legal and technical safeguards apply.
  **Why:** Hosting in Europe does not automatically resolve overseas access questions.
  **Who:** You and privacy reviewer
  **Finished when:** The actual access arrangement is approved and documented before live-data access, with minimum permissions and required transfer safeguards.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PRV-04 Delete records when appropriate**
  **We will do:** Give different record types their own expiry and legal-hold rules, including backups.
  **Why:** Routes and accounting records do not all need the same storage period.
  **Who:** Me, accountant and privacy reviewer
  **Finished when:** Expiry tests remove eligible data without deleting records still legally needed; restored backups reapply the deletion rules.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PRV-05 Prepare for a personal-data incident**
  **We will do:** Write down how to investigate, preserve evidence and notify the responsible people and authorities when required.
  **Why:** A breach needs prompt decisions and clear ownership.
  **Who:** You and incident lead, with me
  **Finished when:** A rehearsal follows the applicable notification timetable, including the GDPR 72-hour authority rule where it applies.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PRV-06 Review European product cybersecurity duties**
  **We will do:** Determine whether the EU Cyber Resilience Act applies to the product and review Norway’s separate incorporation position.
  **Why:** Selling connected software can bring duties beyond taxi-meter rules.
  **Who:** Manufacturer and security reviewer
  **Finished when:** A written review identifies applicable duties, start dates and who handles vulnerability or incident reporting.
  Evidence or question: __________ Checked by/date: __________

- [ ] **PRV-07 Check the complete product’s other obligations**
  **We will do:** Review radio, electrical, interference, environmental and product-security obligations for the supplied setup.
  **Why:** A meter certificate does not answer every tablet and accessory compliance question.
  **Who:** Howen and approval specialist
  **Finished when:** The declarations and applicable requirements cover the exact product and its intended launch date.
  Evidence or question: __________ Checked by/date: __________

## 18 Install update and maintain the fleet

- [ ] **OPS-01 Choose how to install remotely**
  **We will do:** Prove a supported installation method on the actual tablet: managed distribution if available, otherwise controlled signed app installation.
  **Why:** We cannot assume Howen supports Google services or silent remote installs.
  **Who:** You, Howen and me
  **Finished when:** Enrollment and update are demonstrated, with any driver confirmation steps clearly explained.
  Evidence or question: __________ Checked by/date: __________

- [ ] **OPS-02 Keep updates authentic and continuous**
  **We will do:** Use the correct app identity and protected signing key for each release.
  **Why:** An update should preserve data and reject counterfeit app files.
  **Who:** Me and release owner
  **Finished when:** The tablet accepts our authorised update without uninstalling and rejects altered or wrongly signed packages.
  Evidence or question: __________ Checked by/date: __________

- [ ] **OPS-03 Review updates that affect the meter**
  **We will do:** Classify each change and get any required assessment before distribution.
  **Why:** Changing fare logic is not necessarily the same as changing an ordinary screen.
  **Who:** Approval specialist and me
  **Finished when:** The release has the required decisions and software-change history; app-store acceptance is not used as meter approval.
  Evidence or question: __________ Checked by/date: __________

- [ ] **OPS-04 Update only at a safe point**
  **We will do:** Stage updates outside active trips and unresolved payments, and test interruptions during installation and data conversion.
  **Why:** A remote update must not interrupt a fare or lose records.
  **Who:** Me
  **Finished when:** Power cuts during update recover into an authorised usable state with the required data intact.
  Evidence or question: __________ Checked by/date: __________

- [ ] **OPS-05 Roll out in small batches**
  **We will do:** Test on the bench, then a controlled vehicle, then a few tablets before the whole fleet.
  **Why:** One bad update should not affect every taxi at once.
  **Who:** You and me
  **Finished when:** We can see versions and health, pause distribution and use an authorised compatible recovery version if necessary.
  Evidence or question: __________ Checked by/date: __________

- [ ] **OPS-06 Handle lost broken or replaced tablets**
  **We will do:** Write procedures for theft, replacement, factory reset, seal break and company/vehicle changes.
  **Why:** Replacing hardware must not duplicate meter identities or erase required evidence.
  **Who:** You, installer and me
  **Finished when:** Records are preserved, old access is removed and required installation checks are arranged; two active meters never share cloned protected totals.
  Evidence or question: __________ Checked by/date: __________

- [ ] **OPS-07 Agree long-term support**
  **We will do:** Agree software support, hardware security updates, vulnerability reporting and end-of-life handling.
  **Why:** The fleet needs maintenance after the first release.
  **Who:** You, Howen and me
  **Finished when:** Named owners and support dates are documented, with a rehearsed response to an urgent security problem.
  Evidence or question: __________ Checked by/date: __________

## 19 Test the meter before road use

- [ ] **TST-01 Check calculations independently**
  **We will do:** Prepare expected results for fare, states, units, rounding and schedules independently of the app code.
  **Why:** Tests that repeat the same programming mistake will not catch it.
  **Who:** Me and tester
  **Finished when:** All ten tariff sets and agreed edge cases match a separately checked reference.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TST-02 Run the office pulse tests**
  **We will do:** Test slow, normal, fast, changing and stopped signals, then repeat with crashes and power interruptions.
  **Why:** The generator lets us test many situations before hiring a car.
  **Who:** Me and tester
  **Finished when:** Input and recorded counts agree or the fault is handled as approved, with an independent pulse reference still running.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TST-03 Obtain the required laboratory evidence**
  **We will do:** Arrange or reuse accepted tests for temperature, vibration, electrical interference, supply disturbances and durability.
  **Why:** Driving a rented car cannot prove all environmental requirements.
  **Who:** Howen, test laboratory and approval specialist
  **Finished when:** The accepted reports cover our exact hardware/software configuration and declared conditions.
  Evidence or question: __________ Checked by/date: __________

## 20 Test the complete business journey

- [ ] **TST-04 Run a trip from start to accounts**
  **We will do:** Test Start, fare, quote/minimum, PAX or cash, receipt, shift close and office upload together.
  **Why:** Individual screens may work while the complete process loses or changes information.
  **Who:** Me, tester and accountant
  **Finished when:** Measured fare, customer amount, tax, tips, payments and totals reconcile across all records.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TST-05 Practice everyday failures**
  **We will do:** Try payment timeout, no printer paper, lost location, full storage, no internet, expired login and wrong tariff.
  **Why:** Drivers need a predictable response to real problems.
  **Who:** Me and tester
  **Finished when:** Every case has a tested driver instruction and recoverable records, with no unauthorised bypass.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TST-06 Run long and fleet-sized tests**
  **We will do:** Run a proposed 72-hour mixed workload and simulate at least 30 enrolled tablets.
  **Why:** Problems may appear only after many trips or several devices connect.
  **Who:** Me and tester
  **Finished when:** No unexplained measurement drift, frozen app, growing memory use or uncontrolled upload backlog appears.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TST-07 Test in the real vehicle**
  **We will do:** Test the actual signal, tyres, calibration, wiring, display and accessories against an accepted reference.
  **Why:** Office tests do not prove the installed taxi measures correctly.
  **Who:** Installer, tester and approval specialist
  **Finished when:** Vehicle-specific results meet the applicable installed limits and the installation/seals are recorded.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TST-08 Restore backups and replace a device**
  **We will do:** Practice recovering server records and changing tablets without duplicating transactions.
  **Why:** A backup is useful only if we can restore it.
  **Who:** Me and operator
  **Finished when:** Records remain usable and gaps are identified. Proposed targets are at most 15 minutes of server-data loss and recovery within four hours, subject to agreement.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TST-09 Train drivers and practice support**
  **We will do:** Rehearse a normal trip, faults, support escalation and isolation of a compromised tablet.
  **Why:** People must know what to do when the app cannot complete the normal flow.
  **Who:** You and me, with security reviewer
  **Finished when:** Drivers can follow instructions, support ownership is clear and no test-payment credentials remain in live use.
  Evidence or question: __________ Checked by/date: __________

- [ ] **TST-10 Keep proof of every passed test**
  **We will do:** Keep results, screenshots/logs, defects, fixes and retests linked to checklist IDs.
  **Why:** A green tick without evidence will not help a reviewer or future investigation.
  **Who:** Me and release reviewer
  **Finished when:** Every applicable launch-critical item has accepted evidence and unresolved failures remain visible.
  Evidence or question: __________ Checked by/date: __________

## 21 Prepare the shared European foundation

- [ ] **EU-01 Map the European instrument requirements**
  **We will do:** Match our design and test evidence to all applicable shared meter requirements and the chosen approval route.
  **Why:** A type certificate alone is not always the whole production-conformity process.
  **Who:** Manufacturer and approval specialist, with me
  **Finished when:** The specialist accepts the complete requirement mapping, technical file, declaration, identity and production arrangements.
  Evidence or question: __________ Checked by/date: __________

- [ ] **EU-02 Agree the software assessment approach**
  **We will do:** Agree how the software, Android system, stored records, internet transfer and updates will be assessed.
  **Why:** Security features must be evaluated together with the measurement design.
  **Who:** Approval specialist and me
  **Finished when:** The applicable WELMEC guidance and tests are agreed; signing or hiding code alone is not claimed to prove conformity.
  Evidence or question: __________ Checked by/date: __________

- [ ] **EU-03 Review each new country separately**
  **We will do:** Prepare a country and local-area checklist before selling outside Norway.
  **Why:** Prices, tax records, receipts, inspections and operating rules differ.
  **Who:** You and local reviewer
  **Finished when:** The local reviewer closes that country’s requirements before the country can be enabled.
  Evidence or question: __________ Checked by/date: __________

- [ ] **EU-04 Keep country settings separate**
  **We will do:** Bind each installed meter to the correct approved country, software and pricing setup.
  **Why:** Changing a language must not silently load another country’s business rules.
  **Who:** Me
  **Finished when:** Wrong-country configurations are rejected and legal changes have named owners and start dates.
  Evidence or question: __________ Checked by/date: __________

## 22 Prepare later European country launches

These are preliminary country checklists. Norway is the detailed first target. No country is approved simply because we have filled out its software settings. Other European countries also need a separate local review before use.

- [ ] **CTY-SE Review Sweden before enabling it**
  **We will do:** Confirm approved equipment, installation checks and the reporting-centre connection.
  **Why:** Sweden has its own inspection and reporting arrangements.
  **Who:** You and Swedish reviewer
  **Finished when:** The current annual inspection, seal, data-transfer and applicable equipment rules are confirmed and implemented.
  Evidence or question: __________ Checked by/date: __________

- [ ] **CTY-DK Review Denmark before enabling it**
  **We will do:** Check the national fare ceiling, dispatch-office records and authorised installer paperwork.
  **Why:** The Norwegian tariff and report setup cannot simply be copied.
  **Who:** You and Danish reviewer
  **Finished when:** The current pricing, control-equipment, data and installation-certificate requirements are signed off locally.
  Evidence or question: __________ Checked by/date: __________

- [ ] **CTY-FI Review Finland before enabling it**
  **We will do:** Confirm the permitted meter/data-system arrangement, customer price information, receipts and record fields.
  **Why:** The permitted arrangement depends on the service and pricing used.
  **Who:** You and Finnish reviewer
  **Finished when:** The local reviewer approves the equipment route and required customer documents and languages.
  Evidence or question: __________ Checked by/date: __________

- [ ] **CTY-DE Review Germany before enabling it**
  **We will do:** Review the meter rules, protected tax-recording system, exports, receipts and local tariffs.
  **Why:** Tax recording is a separate workstream from measuring the fare.
  **Who:** You and German reviewer/provider
  **Finished when:** The current TSE security-device and prescribed export/reporting requirements are resolved for a new installation.
  Evidence or question: __________ Checked by/date: __________

- [ ] **CTY-FR Review France before enabling it**
  **We will do:** Check national meter requirements, local fare orders, receipts and periodic verification.
  **Why:** Local tariffs and in-service checks need their own implementation.
  **Who:** You and French reviewer
  **Finished when:** The current local rules and annual verification arrangements are documented and accepted.
  Evidence or question: __________ Checked by/date: __________

- [ ] **CTY-IE Review Ireland before enabling it**
  **We will do:** Check the national tariff and the required meter sealing and verification.
  **Why:** Norwegian installation evidence is not the local verification process.
  **Who:** You and Irish reviewer
  **Finished when:** The approved Irish tariff and installation pass the relevant local checks.
  Evidence or question: __________ Checked by/date: __________

- [ ] **CTY-GB Review Great Britain before enabling it**
  **We will do:** Check recognised product marking and the taxi licensing rules for the relevant council.
  **Why:** Great Britain has its own regime; Northern Ireland needs a separate review.
  **Who:** You and British reviewer
  **Finished when:** The product route, council tariffs and installation conditions are documented before launch.
  Evidence or question: __________ Checked by/date: __________

## 23 Keep legal evidence complete and current

- [ ] **LEG-01 Close the remaining Norwegian legal questions**
  **We will do:** Keep current official texts, full certificate attachments and written decisions for every unresolved requirement.
  **Why:** Search excerpts and informal replies are not the complete submission file.
  **Who:** You and approval specialist
  **Finished when:** The specialist reviews a controlled requirement-by-requirement record and resolves source or interpretation gaps.
  Evidence or question: __________ Checked by/date: __________

- [ ] **LEG-02 Recheck rules when the product changes**
  **We will do:** Review changes before entering a country or releasing a significant meter update.
  **Why:** An old decision may no longer fit the changed product or launch date.
  **Who:** You and me, with local reviewer
  **Finished when:** The review records what changed, when it applies and which tests or approvals must be repeated.
  Evidence or question: __________ Checked by/date: __________

## 24 Decide whether the product can launch

- [ ] **REL-01 Complete the product approval file**
  **We will do:** Assemble the design, software identity, risks, tests, standards, certificates and production controls.
  **Why:** The assessment must describe the product we actually ship.
  **Who:** Manufacturer and approval specialist, with me
  **Finished when:** All documents identify the same hardware/software configuration and the required conformity process is completed.
  Evidence or question: __________ Checked by/date: __________

- [ ] **REL-02 Complete the Norwegian vehicle arrangements**
  **We will do:** Arrange valid meter conformity, the required installation-control process, calibration, seals, accessories and Norwegian instructions.
  **Why:** A completed app is not the same as a taxi ready for paid service.
  **Who:** You and installer
  **Finished when:** The required installation approval or documented requested inspection conditions are met and the necessary evidence is available.
  Evidence or question: __________ Checked by/date: __________

- [ ] **REL-03 Prepare service and change notifications**
  **We will do:** Set procedures for repairs, broken seals, tyre-size changes and ownership changes.
  **Why:** Later changes can affect the validity of the installation or measurement.
  **Who:** You and installer
  **Finished when:** The responsible person knows when to notify, recalibrate, recheck or remove the meter from use.
  Evidence or question: __________ Checked by/date: __________

- [ ] **REL-04 Allow paid use only after the necessary checks**
  **We will do:** Check that all applicable launch-critical items and outside dependencies are accepted.
  **Why:** A deadline cannot turn an unresolved design into an approved meter.
  **Who:** You, with the responsible reviewers
  **Finished when:** The responsible product, installation, operator/centre, financial and security reviews are complete; reboot/certificate blockers are closed.
  Evidence or question: __________ Checked by/date: __________

- [ ] **REL-05 Keep a copy of exactly what we release**
  **We will do:** Archive the app file, code version, dependencies, firmware, tariffs, calibration/vehicle evidence and instructions.
  **Why:** We need to reproduce and explain the installed version later.
  **Who:** Me and release owner
  **Finished when:** The release record identifies the exact files and versions on each vehicle and includes support and training material.
  Evidence or question: __________ Checked by/date: __________

- [ ] **REL-06 Report the launch status honestly**
  **We will do:** Report software completion, testing completion and permission for commercial use as separate milestones.
  **Why:** Meeting the mid-December planning target must not hide unfinished external work.
  **Who:** You and me
  **Finished when:** Our release decision states which milestone is reached and what still blocks the next one.
  Evidence or question: __________ Checked by/date: __________

## Details we must keep with the checklist

### The Deluxe tariff starting point

The following are the published Deluxe rates recorded in our research, effective 15 January 2026. They still need your exact calendar and business-rule sign-off and the applicable maximum-price check. Amounts are NOK. Each line shows start fee / per minute / per kilometre / minimum.

1–4 passengers: Day 97 / 15.20 / 27.30 / 224; Evening 114 / 18.35 / 30.90 / 249; Night 126 / 20.14 / 32.50 / 275; Weekend 134 / 21.90 / 35.20 / 349; Holiday 153 / 26.20 / 41.90 / 420.

5–8 passengers: Day 214 / 17.65 / 48.50 / 420; Evening 245 / 22.30 / 60.50 / 510; Night 249 / 25.20 / 63.40 / 540; Weekend 325 / 26.40 / 68.20 / 620; Holiday 390 / 32.40 / 79.90 / 740.

Published normal schedule: day Monday–Friday 07:00–16:00; evening Monday–Thursday 16:00–21:00; night Monday–Thursday 21:00–07:00; weekend Friday 16:00–Monday 07:00. We must clarify holiday dates and times, Christmas wording, passenger changes and trips crossing a tariff boundary.

Example: day tariff for 1–4 people, 8 km and 13 minutes gives 97 + (8 × 27.30) + (13 × 15.20) = 513 NOK before extras or another applicable price limit. At 1 km and 2 minutes, the raw 154.70 NOK would become 224 NOK under the listed minimum. The public comparison price is not an extra charge.

The technical baseline records adopted Norwegian maximum-rate changes from 1 December 2026. We must use the actual applicable table, not add the average percentage to every Deluxe price.

### Exact measurement numbers stay in the test plan

You do not need to calculate these yourself. The tester and approval specialist must confirm and use them: clock accuracy 0.02%, correction limited to two minutes per week, and the required restrictions during trips. Instrument-test limits are time ±0.1% with a minimum allowance of 0.2 seconds; distance ±0.2% with a minimum 4 metres; fare ±0.1% with the stated smallest-display-digit allowance including rounding. Norwegian installed/use limits are time ±0.25%, distance ±3%, fare ±0.1%. The test conditions and accepted reference equipment matter.

The required shift fields include driver identification, licence, meter serial, dates/times, trip count, payment breakdown, cash/card tips, total/occupied distance and accumulated figures. The baseline specifies at least six digits for kilometres and nine for kroner. The accountant checks the full receipt and shift format.

### Understand our proposed test targets

The 72-hour offline/continuous tests and the proposed server recovery targets are engineering goals, not statements that the law requires those exact numbers. Unsynced records on a stolen or destroyed tablet may still be lost. We must agree acceptable operating limits and test the recovery plan.

Office pulse testing helps us develop the meter. A low-cost generator is not automatically an accepted calibrated approval reference. Pakistan road tests are development evidence and do not replace the required Norwegian vehicle installation process.

### Every European country needs its own decision

The shared EU/EEA instrument framework does not make tariffs, fiscal records, installation and taxi licensing identical. Countries not listed in the checklist, including the Netherlands, Italy, Spain, Switzerland and others, remain outside the accepted launch scope until reviewed individually. The seven country entries are starting points, not complete national legal assessments.

### How this document stays connected to the evidence

This document rewrites all 142 tracked items in the technical baseline, preserving their IDs. The technical checklist and CSV register hold the detailed source mapping. If wording here seems to conflict with an exact legal or certificate condition, the approval specialist must resolve it and we update both documents. Do not silently discard the condition.

Research baseline: 10 November 2026. This is a plain-language rewrite of the existing researched project plan, not a new legal approval or a fresh audit of the code. Some official texts were available only through indexed extracts; controlled current copies and certificate attachments remain required before submission.

## Source links for reviewers

You do not need to read every source to manage daily work. These are retained so the responsible reviewers can verify the plan. The technical checklist explains each source and the requirements it supports.

[NO-T — Norwegian taximeter regulation](https://lovdata.no/forskrift/2009-10-01-1226/%C2%A72)

[MID — Measuring Instruments Directive 2014/32/EU](https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:02014L0032-20150127)

[JV — Justervesenet taximeter guidance](https://www.justervesenet.no/tilsyn/taksametre/)

[BOOK — Norwegian bookkeeping regulation](https://lovdata.no/nav/forskrift/2004-12-01-1558)

[NO-Y — Passenger transport act](https://lovdata.no/lov/2002-06-21-45/%C2%A77)

[NO-R — Passenger transport regulation](https://lovdata.no/dokument/SF/forskrift/2003-03-26-401)

[PRICE — Norwegian taxi pricing regulation and official explanation](https://konkurransetilsynet.no/tema/drosje/ofte-stilte-sporsmal/)

[CAP — Current and forthcoming maximum-fare changes](https://konkurransetilsynet.no/tema/drosje/prisregulering-og-maksimalpriser/)

[INFO — Norwegian price information regulation](https://lovdata.no/dokument/SF/forskrift/2012-11-14-1066)

[TAX — Skatteetaten taxi intermediary reporting guide](https://www.skatteetaten.no/bedrift-og-organisasjon/rapportering-og-bransjer/tredjepartsopplysninger/andre-bransjer/drosjetjenester/rettledning/)

[DELUXE — Deluxe Taxi published prices](https://deluxetaxi.no/priser/)

[HOWEN — Howen AT5 V5 product page](https://www.howentech.com/at5-v5)

[OIML — OIML R21 Taximeters 2007](https://www.oiml.org/en/publications/recommendations/en/files/pdf_r/r021-e07.pdf)

[WELMEC — WELMEC Software Guide 7.2 2025](https://www.welmec.org/welmec/documents/guides/7.2/2025/WELMEC_Guide_7.2_2025.pdf)

[GDPR — General Data Protection Regulation](https://eur-lex.europa.eu/eli/reg/2016/679/oj/eng)

[TRANSFER — Datatilsynet transfers outside the EEA](https://www.datatilsynet.no/rettigheter-og-plikter/virksomhetenes-plikter/overforing-av-personopplysninger-ut-av-eos/?print=true)

[ASVS — OWASP Application Security Verification Standard](https://asvs.owasp.org/)

[MASVS — OWASP Mobile Application Security Verification Standard](https://mas.owasp.org/MASVS/)

[ANDROID — Android security and Keystore documentation](https://developer.android.com/privacy-and-security/keystore)

[CRA — European Commission Cyber Resilience Act guidance](https://digital-strategy.ec.europa.eu/en/policies/cyber-resilience-act)

[SE1 — Swedac requirements for taximeters](https://www.swedac.se/amnesomraden/krav-pa-taxameter/)

[SE2 — Transportstyrelsen taximeter guidance](https://www.transportstyrelsen.se/sv/vagtrafik/yrkestrafik/taxi/taxiforetag/taxameter/)

[SE3 — Swedish reporting and booking centres law](https://www.riksdagen.se/sv/dokument-och-lagar/dokument/svensk-forfattningssamling/lag-20141020-om-redovisningscentraler-och_sfs-2014-1020/)

[DK1 — Danish national taxi price ceiling](https://www.fstyr.dk/erhverv/taxi/koerselskontorer/takster-for-prisloft)

[DK2 — Danish taximeter installation guidance](https://www.fstyr.dk/erhverv/taxi/krav-til-vogn-og-indretning/taxameter-installatoer)

[DK3 — Danish detailed taxi data reporting](https://virk.dk/myndigheder/stat/fstyr/selvbetjening/Indberetning_af_detaljerede_koerselsdata_fra_koerselskontor_for_taxikoersel/)

[FI1 — Traficom taxi passenger and equipment guidance](https://traficom.fi/en/road-passengers/taxi-passengers)

[FI2 — Vero taxi entrepreneur guidance](https://www.vero.fi/en/businesses-and-corporations/business-operations/setting-up-a-business/taxi-entrepreneur/)

[DE — German BMF fiscal rules for EU taximeters](https://ao.bundesfinanzministerium.de/ao/2026/Abgabenordnung/Vierter-Teil/Zweiter-Abschnitt/Erster-Unterabschnitt/Paragraf-146a/inhalt.html)

[FR — French taximeter in-service controls](https://www.legifrance.gouv.fr/codes/section_lc/JORFTEXT000000406641/LEGISCTA000006083509/)

[IE — NSAI taximeter verification](https://www.nsai.ie/legal-metrology/find-an-authorised-verifier/taximeter/)

[GB — Measuring Instruments Regulations guidance for Great Britain](https://www.gov.uk/government/publications/measuring-instruments-regulations-2016/measuring-instruments-regulations-2016-great-britain)
