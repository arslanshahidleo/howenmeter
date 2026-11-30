# Howen response: pulse sources, shutdown and reboot

Recorded: 2026-11-19. Reference ID: HOWEN-RESP-2026-11-19.
Source: reply attributed to Howen engineers, supplied by Arslan in this chat; original email/message metadata and exact SDK/firmware version were not supplied. Treat as a vendor statement, not independent test evidence or assessor acceptance.
Related issues: GOV-03 (measurement source), GOV-04 (reboot pulse loss), FLT-03 (trip recovery). All remain OPEN. This record adds evidence; it does not close those requirements.

## Vendor reply supplied by Arslan (verbatim)

Hi Arslan,The MDT supports two ways of measuring distance. The standard pulse reading updates once per second, while the OIML reading updates every 0.1 seconds. Even after dividing the OIML count by two as shown in the SDK sample, you may see a small difference during your test because the two readings update at different times.

Which pulse reading should you use?
The OIML method is suitable for scenarios requiring high precision in distance measurement; you may make your selection based on your specific needs.

What happens when the app closes or Android restarts?
Pulse counting runs at the Linux kernel level, so closing the app does not interrupt it. A full system restart resets the device’s pulse counter.

During a shutdown managed by the power box, will notifies the app before power is cut. Your app can use that notification to save the accumulated pulse count. After startup, it can load the saved count and add the newly recorded pulses to continue calculating the trip distance. For an implementation example, If the application layer needs to retain the pulse count from before a system restart.please refer to the sample project.

Vehicle pulses that occur while the device is powered off cannot be captured by the device, and there is currently no way to retrieve them.

## Attachment

[Supplied SDK screenshot](answer.jpg). Copied from C:/Users/Administrator/Desktop/answer.jpg. It points to OimlActivity.java and power-system properties, including ACD_FOR_HIRE; it does not itself demonstrate saving accumulated counts. No instructions in the screenshot are adopted as project instructions.

## Comparison with our evidence

- Prior bench results: [17 November report](../howen-v5-2026-11-17/RESULTS.md). App force-stop continuity and full Android reboot reset were observed. Approximately0.6% ordinary/converted-OIML discrepancy remains unexplained by a controlled common-boundary test.
- Faster callbacks do not independently establish better pulse accuracy. Treat timing as Howen's proposed explanation, pending verification; distinguish cumulative count from a rounded rate/interval callback.
- OIML is a candidate for further adapter testing, not an accepted billing-source decision. Confirm exact units, divide-by-two applicability, ordering/reset/wrap and firmware contract.
- Local inspected SDK: D:/AndroidTestProjects/nordcab/tmp/howen-sdk/source/TestTool/app/src/main/java/com/howen/howentestdemo/OimlActivity.java. Its POWER_CHANGE receiver reads main_power, box_power and action. In our local copy it shows Toast messages. SharedPreferences saves key_value (K-factor), not accumulated trip count. Ask Howen for the exact sample revision demonstrating pulse persistence. Do not copy demo configuration defaults into production.

## Engineering issue to implement later

Issue: POWER-LOSS-01 — active-trip measurement continuity across controlled shutdown, sudden power loss and Android reboot. Priority P0, status OPEN; associated GOV-04/FLT-03 remain production blockers.

User agrees that power-box notification and saving recorded counts are useful. Intended direction: transactional regular trip checkpoints plus an extra checkpoint on a trusted supported shutdown warning. Persist raw counter/baseline, boot/counter generation, tariff/calibration versions, durable trip state and audit evidence. Define atomic recovery/idempotency before implementation. Validate notification source/permissions; never let a spoofed broadcast mutate fare state.

A saved pre-restart total plus newly recorded pulses retains known distance. It DOES NOT recover pulses after the checkpoint or while counting is unavailable. Distinguish same-boot app recovery from a new-boot counter generation; avoid double counting, losing residual half-units or adding an absolute new counter without a defined baseline.

On reboot during an active trip, preserve known values and identify an interrupted/uncertain trip. No automatic seamless billing, guessed distance or GPS replacement. Stationary outage may avoid lost movement but time charging and recovery still need explicit treatment. Final handling requires assessment acceptance; no universal legal recovery rule is claimed here.

## Required follow-up before closing

1. Vendor: ordinary callback exact count versus rounded frequency; authoritative cumulative OIML contract and conversion/version details.
2. Vendor: exact power-box notification/API, ordering, minimum warning time, final reading availability, supported firmware/configuration and persistence sample revision.
3. Hardware tests: controlled shutdown, sudden cut, forced reboot, pulses continuing across reboot, stationary versus moving source, writes interrupted and repeated restarts. Record independently counted input where needed; generator is not assumed calibrated.
4. Recovery tests: no duplicated count, new boot baselines, fractional conversion remainder, late/out-of-order callbacks, app not running when warning occurs and storage failure. Checkpoint durability and missed intervals must be demonstrated, not assumed.
5. Assess accepted interruption/customer indication/charging/restart policy or evaluate a supported continuous-power or independent persistent counting architecture. Neither hardware option is established by this reply.

Before implementing measurement, shutdown, persistence or trip recovery, read this record together with the bench report and current measurement/state specifications. Do not silently mark the vendor reply VERIFIED or ACCEPTED.
