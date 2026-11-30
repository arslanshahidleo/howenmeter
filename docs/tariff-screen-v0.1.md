# Tariff selection presentation v0.1 — 2026-11-19

Scope: user-supplied Configure Trip Parameters dialog; UI-02/UI-07, ENG-UI05/07/08 and ADR-014. No production tariff, fare, command or trip state implementation. ADR-017 records this update. Assumptions: initial transient selection 1–4 passengers and metered fare, as pictured. Both Start trip and tariff row open the dialog.

Acceptance: centered white dialog over dimmed screen; 1–4/5–8 passenger cards; metered/agreed-fixed-price cards; rate table; fixed amount input enabled only for fixed selection; anchored Cancel and disabled Engage button; close/back/recreation discard all drafts; responsive single column on narrow widths and scrolling for keyboard/small screens. Accessible radio selection semantics. No persisted amounts or actual trip transitions.

Reference rates are injected display strings only from debug sources, marked SAMPLE RATES ONLY. They are not verified tariffs and never become operational defaults. Maxi has no verified rate/surcharge data: display Not configured rather than assuming the pictured +35%. No legally binding fare claim. Authentication, authorised command path and tariff configuration remain OPEN; no regulatory decision in this increment.

Verification plan: relevant debug/release build, lint, existing unit suites and compilation of updated interaction tests covering selections, sample rate invalidation across passenger group, draft clearing and blocked trip activation. User performs visual review. Hardware disconnected per user; device execution/install pending.

Validation: BUILD SUCCESSFUL in 48s. Debug/release APKs assembled; both lint tasks passed; all 10 existing unit tests passed; updated Android interaction test APK compiled. Evidence: evidence/tariff-ui-2026-11-19/ (build log, unit XML, lint XML, debug APK hash). Interaction tests not executed and APK not installed: Howen disconnected per user. Visual/layout and touch review pending with user; no screenshots taken. No production tariff or trip activation claim.
