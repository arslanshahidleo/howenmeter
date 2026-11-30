# Splash and driver login v0.1 — 2026-11-18

User decision: splash, then login. Kotlin/Compose with original NordCab red/charcoal direction. This replaces the commissioning placeholder as the launcher content; commissioning remains blocked.

Scope: Android launch splash + responsive driver login presentation. Related requirements: UI-02/07, DRV-01 (presentation only), SEC-05 and ENG-F02. Authentication/enrollment, offline login authority, credential protocol, session storage and shift creation remain OPEN. No connection or successful authentication is implied by entering text.

## Acceptance IDs

| ID | Acceptance | Initial status |
|---|---|---|
| ENG-UI01 | Branded system-compatible launch splash precedes login; no extra Activity, fake loading, timer or back-stack splash | IMPLEMENTED; cold-start check pending |
| ENG-UI02 | Red/charcoal branded landscape form at Howen 1024x600; portrait/narrow layout and IME scroll supported; labelled Driver ID/password and accessible visibility toggle | IMPLEMENTED; physical checks pending |
| ENG-UI03 | No fabricated identity, connected state, network authentication or login success; sign-in disabled while setup/authentication contract is absent; no meter/shift bypass | IMPLEMENTED; instrumentation/manifest checks pending |
| ENG-UI04 | Password initially concealed, held in transient Compose memory only, never saved/logged; recreation clears credentials | IMPLEMENTED; instrumentation pending |

Field choice (Driver ID/password) is provisional presentation pending DRV-01 authentication design. Sign-in remains disabled with a user-facing device-setup explanation. No forgot-password/reset flow is invented. Password and Driver ID are not rememberSaveable or persisted. Visibility is local UI state. No production data should be entered into this development form.

Splash: pinned androidx.core:core-splashscreen 1.2.0 (Apache-2.0 AndroidX library) for Android 11 compatibility and Android 12+ system behavior. Install before super.onCreate; Theme.SplashScreen transitions to app theme. No artificial hold. Logo is a native vector. No splash animation/network dependencies. Sources checked 2026-11-18: [Android splash guidance](https://developer.android.com/develop/ui/views/launch/splash-screen/), [AndroidX release](https://developer.android.com/jetpack/androidx/releases/core#core-splashscreen-1.2.0). Full dependency security/license review remains a release gate.

Acceptance evidence and actual limitations are recorded in [splash-login-validation.md](splash-login-validation.md). This does not verify DRV-01 authorization or close any conformity requirement.
