# Splash/login validation — 2026-11-18

Scope: splash and driver login presentation; no authentication, commissioning, trip or payment implementation.

## Actual outcomes

- PASS: debug and unsigned release builds, lintDebug and lintRelease. [Final build/test log](evidence/splash-login-2026-11-18/build-and-tests.log). Build completed in 1m38s including connected tests; previous full compile in 2m52s is retained separately.
- PASS: **2 on-device instrumentation tests, 0 failures/errors/skips** on Howen AT5 V5, Android 11, 1024x600 at 160 dpi. [JUnit evidence](evidence/splash-login-2026-11-18/device-tests.xml). Tests show entering synthetic credentials cannot enable Sign in; visibility toggles; Activity recreation clears the password and restores concealment. No real credentials were used.
- PASS: physical screenshot review at the actual landscape size. Corrected a decorative Canvas overflow by clipping the brand panel and restored explicit heading/description line breaks. [Final screenshot](evidence/splash-login-2026-11-18/login-final.png); initial screenshot retained as before-fix evidence.
- PASS: actual cold start shows branded splash then login. [Video](evidence/splash-login-2026-11-18/cold-launch.mp4), [contact sheet](evidence/splash-login-2026-11-18/launch-contact-sheet.png), [launch output](evidence/splash-login-2026-11-18/cold-launch.txt). Latest measured debug launch was 4293ms; no artificial delay is added. This is one development-device observation, not a release performance benchmark.
- PASS: packaged release manifest retains backup/cleartext restrictions, the reserved application ID, non-debuggable configuration, no extra Activities or network/location/hardware permissions. AndroidX signature guard, internal initialization provider and DUMP-protected profile receiver remain. [Manifest](evidence/splash-login-2026-11-18/manifest-release.xml).
- Installed and left the development APK open on the login screen. The connected-test runner uninstalled its test deployment, so the verified app was reinstalled afterward. An initial capture of the previous diagnostic screen was removed rather than retained with its location data. Diagnostic app/data were not modified.

Lint: **0 errors, 5 warnings per variant**: OldTargetApi, VectorRaster, AndroidGradlePluginVersion, GradleDependency and NewerVersionAvailable. The 288dp splash vector follows the [Android splash dimensions](https://developer.android.com/develop/ui/views/launch/splash-screen/#splash-screen-dimensions); the general VectorRaster recommendation warns above 200dp. Existing target/tooling/library update warnings are retained deliberately. No checks or assertions were weakened or suppressed. New AndroidX SplashScreen 1.2.0 is pinned; broader dependency/license/security review remains OPEN.

## Acceptance disposition

ENG-UI01 VERIFIED for the observed Android 11 cold-start sequence; Android 12+ runtime remains OPEN. ENG-UI02 IMPLEMENTED and landscape visually verified; portrait, font scaling, IME/accessibility and daylight/night usability matrix remain OPEN. ENG-UI03 VERIFIED for the disabled UI gate; DRV-01 authentication/authorization remains OPEN. ENG-UI04 VERIFIED for password clearing/concealment after Activity recreation; this does not establish protection against privileged memory/device access.

No production readiness, compliance or secure authentication claim is made. Driver ID/password remain provisional UI fields until enrollment/authentication contracts are agreed. No login success, saved session, driver assignment or shift is fabricated. No fare engine, Howen measurement, PAX integration or backend was changed.

[Artifact hashes and exact lint messages](evidence/splash-login-2026-11-18/verification.json). Device firmware/build identity is recorded there. Prior foundation evidence is historical; it does not verify this changed APK. No Git commit, remote push or fleet deployment was performed.
