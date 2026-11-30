# Supplied screen implementation — 2026-11-19

User supplied Stitch reference and requested implementation with automated checks, leaving visual review to user. Scope UI-01/02/07, ENG-UI05/10: white40% fare console, slate typography, compact two-row header, outlined tariff/metric groups, bottom anchored controls/navigation, existing map/estimator. Native safe insets retained; no fake Android status/nav drawing. No manual screenshots in this increment.

Preserve actual integration states: no METER COMMISSIONED / terminal-connected / Taximeter Active claims without evidence. Dummy fare values remain only in debug entry and visibly labelled. Tax amount/rates and route polyline in reference are illustrative, not operational requirements; no invented VAT or route recording added. Keep actual Google map/GPS and attribution. Uncommissioned trip confirmation remains disabled.

Acceptance: debug/release builds and lint, existing GPS unit tests, device interaction regression plus default bottom-nav visibility and dummy-data labelling test. These do not establish mounted passenger legibility; user performs visual review. No actual fare engine or tariff calculations added.

Validation: final debug/release build+lint,6 GPS unit tests and9 Howen interaction tests passed (BUILD SUCCESSFUL1m38s); device and unit XML/logs in evidence/stitch-screen-2026-11-19/. Added visibility test for History/Shift/More with dummy-value label and disabled Stop. First attempt failed because new header duplicated exact location message; changed header prefix to disambiguate without weakening assertions. No manual UI screenshots/checks, per user request. Visual fidelity, font scale, mounted-view and compact-layout review left to user; automated tests do not prove full UI correctness.
