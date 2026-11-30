# V5 bench test findings — 17 November 2026

## Decision

**Proceed with meter-app development and bench integration. Do not treat the present measurement system as production-ready or approval-ready.** The tests below are limited engineering observations, not calibration or conformity assessment.

Device: AT5 V5, Android 11. Diagnostic package: com.nordcab.diagnostics. Generator: user-operated PP1K, displayed 0.025 / 50%, nominal 25 Hz. Generator output was not independently measured with a calibrated counter or oscilloscope. The generator was requested to remain continuously powered; its supply was not instrumented.

## Results

| Test | Observation | Assessment |
|---|---|---|
| 10-minute ordinary pulse capture | 600 callbacks, each 25; total 15,000; independent elapsed 600.059 seconds | Stable delivery consistent with nominal 25 Hz; not proof of absolute accuracy |
| Ordinary callback spacing | Mean 1000.411 ms; min 686 ms; max 1313 ms | Delivery jitter; callback count must not be used as the timebase |
| OIML conversion | Vendor source divides total delta by 2; converted rate about 25.14976 pulses/s over its own first-to-last window | About 0.6% higher than the ordinary 25-per-second reading; rounding/measurement semantics need confirmation |
| OIML ordering | 9 backward steps in baseline, then higher values; one further backward step after reboot | Possible delayed/out-of-order callbacks; cause unproven, including possible diagnostic scheduling effects. Do not silently treat all negative deltas as resets or wrap |
| App-only force-stop | Last raw total 2,418,914; first after reopen 2,419,862; gap 18.846 seconds on same boot | Converted delta 474 pulses, about 25.1512/s. Consistent with counting continuing without this app |
| Android reboot | Boot count 14 to 15; last pre-reboot total 2,421,695; first new total 4,379 | Counter continuity fails. No recovered continuous total demonstrated. Exact pulses missed are unknown |
| Persistence | Pre-interruption SQLite rows remained readable; integrity_check passed; interruption markers stored | Passed these force-stop and orderly reboot cases; uncontrolled power-loss durability untested |
| GPS | 325 position fixes in baseline, up to 27 satellites visible; subsequent sessions up to 28 | Position reception works. Satellite-used-in-fix count was consistently zero despite GPS fixes: firmware/reporting inconsistency to investigate |
| GPS accuracy | Device reported sub-metre accuracy at times | Self-reported, not independently verified. No road, movement or signal-loss test |
| CAN, power loss, vehicle calibration | Not exercised | No result; requires Datahub protocol/test equipment and controlled physical setup |

## Source interpretation

Vendor `OimlActivity.java` lines 391 and 448 divide raw pulse values/deltas by 2; line 398 doubles the raw width for period calculation. This explains the approximately twofold raw scale. It does not explain all of the approximately 0.6% difference between ordinary and converted OIML rates. The ordinary callback may be a rounded rate rather than a lossless batch count; this remains an inference requiring Howen confirmation and an external reference.

Vendor `PluseActivity.java` increments its timer per callback and accumulates callback integers in memory. Those behaviours are not a durable measurement architecture.

## Reboot procedure detail and limits

Baseline was followed by a 15-second pre-force-stop capture, approximately 15 seconds with the app stopped, then reopen and a new capture. Android remained on boot 14.

A further capture preceded an ADB-requested Android reboot. ADB returned in about 27.5 seconds. The first activity launch reported unavailable during early startup; automation was stopped and the app was opened successfully later. The first post-reboot capture began at about 87.6 seconds uptime. This startup delay is included in the evidence and must not be misreported as pulse loss. Saved logs identify the interrupted prior session. Exact missing pulses cannot be derived by subtracting counters across the reset or using callback arrival times alone. No automatic reconstruction was attempted.

The app-only test was force-stop/reopen, not every possible crash or service-failure mode. One reboot does not cover all firmware reset paths. These tests do not establish recovery after vehicle power removal, brownouts, storage faults or watchdog resets.

## Required next steps

1. Ask Howen to confirm pulse and OIML units, edge counting, rounding, callback ordering, and the exact reset/persistence contract for total_distance_pulse.
2. Compare against an independent pulse counter or a verified exact-count generator mode at multiple rates. Do not use the ordinary callback sum as certified distance merely because it matched 15,000 here.
3. Choose and assess interruption behaviour or an independent persistent measurement source. Do not fabricate missing distance from GPS or elapsed time.
4. Meter development can proceed with hardware adapter isolation, monotonic timing, durable trip state, explicit measurement-fault state, protected configuration and separate payment state.
5. Test GPS outdoors/moving and clarify the zero used-in-fix flags. Obtain CAN protocol before CAN bench tests. Perform controlled power-loss and later vehicle calibration tests.

Evidence: baseline-final.db/csv/json, app-before.db/csv/json, app-after.db/csv/json, reboot-before.db/csv/json, reboot-after.db/csv/json and run.jsonl in this directory. CSV contains actual location coordinates; keep it private. Device wall clock and host clock differed by approximately 78 seconds, so host and device wall timestamps must not be mixed. Same-boot timing comparisons use elapsed_ms.
