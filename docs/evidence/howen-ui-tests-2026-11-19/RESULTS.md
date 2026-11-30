# Howen UI verification — 2026-11-19
Scope: current UI presentation regression (ENG-UI05/06/07/08), login and GPS lifecycle; no measurement, recovery or billing validation.
Device: Howen AT5 V5, serial 69308U71GR, Android 11.
Results: all 11 connected interaction tests passed, none skipped; existing 10 JVM unit tests passed (up-to-date in this run; freshly executed during preceding code review). Debug/release builds and lint passed; six existing lint warnings remain.
First run: 10/11 passed. Estimate test expected normal fare visibility while keyboard remained open. Test now explicitly closes keyboard and waits before asserting normal display visibility. This does not verify fare visibility with keyboard open; that remains a layout limitation.
Outstanding code review: estimator dimming overlay does not consume background map touches; fixed amount text lacks validation (trip application remains disabled). No screenshots or mounted passenger visibility assessment. No production readiness claim.
Evidence: checks.log first run; final.log passing rerun; copied XML reports. Latest preview reinstalled after runner cleanup.
