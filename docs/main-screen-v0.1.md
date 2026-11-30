# Main meter screen v0.1 — 2026-11-18

Scope: approved light meter console, map surface and on-demand fare estimator presentation. No navigation, billing, Google requests, location collection or auth changes. Related ARC-01, UI-02/05/07, SEC-05, DRV-01 (remains OPEN). UI-02 historical tablet start/stop wording is superseded by ADR-003 phone authority.

Acceptance:
- ENG-UI05: warm light console, separate fare/distance/duration/tariff, adaptive landscape and compact layout.
- ENG-UI06: estimator initially closed; button opens it, close and Android Back dismiss it; transient A/B fields; no fabricated route or tariff result.
- ENG-UI07: no active measurement/auth/configuration is implied; show unavailable values and explicit setup status. Sample map lives only in debug source set with permanent illustrative label.
- ENG-UI08: debug-only preview launcher, separate from login and absent from release. No sign-in bypass, trip command, secrets, network or location permission.

Map integration is a composable slot. Google project/key, actual Howen Play services/GPS support, permissions/privacy, route backend and authenticated tariff/estimate contracts remain OPEN. The approved mockup's green linked/standby/zero/default tariff values cannot represent this uncommissioned build. Use disconnected/unavailable labels instead. Estimate calculation is disabled with explanation until providers exist; editable fields are not persisted. No invented estimate range or production tariff defaults.

User-facing development access: separate launcher named Meter UI Preview. Normal NordCab launcher retains splash then disabled login. Preview is UI review only and does not authenticate. No production entry added. All reference documents required by AGENTS.md exist; relevant UI/system-boundary sections reviewed. No regulatory decision or measurement change in this increment.

Validation pending; record actual build/lint and UI outcomes in main-screen-validation.md.
