# Main-screen revision — 2026-11-19

User requests bare bold fare, removal of top setup badge, tablet Start/Stop and tariff choice at start. Related UI-01/02/07, DRV-01, ENG-UI05. ENG-UI10: no fare card or badge; Start opens Fixed/Flexible draft chooser, Fixed accepts draft amount; Cancel/Back discards draft; confirm start and Stop disabled pending authoritative trip integration. No tariff selected before start, no billing/session mutation.

Evidence: existing driver MainActivity.kt advanceTripState at365 and showTariffOptions at614: Start checks shift/meter, then chooser; Fixed opens amount dialog, Flexible confirms then beginTrip. Inspected code only, no business logic copied. Other chat reviewed: Choose an iOS app approach, including handover and phone/Howen command discussion. That later architecture uses phone normal controls and emergency tablet controls. Latest request authorizes tablet UI; normal tablet command authority/security/state contract remains OPEN and requires an explicit decision before operational implementation.

Acceptance: build/lint and relevant device UI tests; actual Howen fare/controls inspection. Uncommissioned status remains as plain text under fare; no fake fare/start/stop success. Earlier test references to Setup required badge update to Meter not commissioned. Not regulatory acceptance.

Validation: assembleDebug/lintDebug and8 instrumentation tests on Howen passed (BUILD SUCCESSFUL1m7s). Actual1024x600 screen inspected: fare card/badge absent; Start/Stop visible, bare bold Fare plus metrics fit. GPS and Google tiles confirmed after reinstall. Tariff draft/disabled confirmation/cancel reset tested. Build/test evidence: docs/evidence/main-revision-2026-11-19/checks.log and device-tests.xml. No operational trip-control claim.

2026-11-19 colour refinement: user requested a more attractive sidebar. Use soft rose #F8E9ED behind the meter console, retaining dark fare/metric text. Presentation only; related UI-07/ENG-UI05.

Design review2026-11-19: user explicitly requests dummy values and smaller text for Stitch reference. Values248,50NOK/8,42km/18:36/Day1–4 are supplied only by debug source set; permanent DUMMY VALUES header, uncommissioned status retained. No operational fare/tariff selection or state transition. Fare60sp, metrics26sp; tighter spacing to show bottom nav. Acceptance: build and actual1024x600 screenshot with all shortcuts visible.
