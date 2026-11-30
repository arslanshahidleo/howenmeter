# Reference index — 2026-11-18

Precedence: AGENTS.md and later explicit user decisions; current engineering baseline and decision log; actual measured evidence; imported historical planning documents. This index does not establish legal applicability.

## Current local references

- [Engineering baseline v0.2](engineering-baseline.md)
- [Decisions](decisions.md)
- [Foundation acceptance](acceptance.md)
- [Threat model](threat-model.md)
- [Master checklist](meter-app-master-checklist.md)
- [Requirement register](meter-app-requirement-register.csv)
- [Historical Norway research](norway-taximeter-requirements.md)
- [Observed V5 bench findings](evidence/howen-v5-2026-11-17/RESULTS.md)
- [Original architecture, historical](reference/system-architecture-historical.md)
- [Original meter foundation, historical](reference/engineering-baseline-v0.1-historical.md)
- [Owner checklist](reference/meter-owner-complete-checklist.md)
- [Detailed Word checklist](reference/NordCab%20Meter%20App%20Requirements%20and%20Verification%20Checklist.docx)
- [Plain English checklist](reference/NordCab%20Complete%20Plain%20English%20Meter%20Checklist.docx)
- [Arslan guide](reference/NordCab%20Simple%20Guide%20for%20Arslan.docx)

Imported files are byte-preserved snapshots; their original absolute paths and relative links are historical citations, not build dependencies. Use the local links above for moved documents. SHA-256 hashes and original locations are in reference-provenance.json. Sources were copied on 2026-11-18; their research dates are unchanged. No statutory requirement was revalidated or closed during this foundation task.

Superseded prose includes reuse of the driver app as the production meter, tablet-only normal controls, XML UI, and untested hardware status. Current choices are a separate Compose meter and authenticated mobile commands with durable acknowledgements. The 17 November bench report supersedes claims that no physical tests exist; it does not establish calibration or conformity.

The bench report is a summary, not the raw evidence archive. Raw databases/CSV/JSON remain in the original diagnostic project and are not copied because they contain precise location data. Referenced SDK code, videos and original red design preview also remain external historical assets; no SDK or media is required to build this foundation. Reuse requires separate licensing/dependency review.

The source register's statuses are retained unchanged. Its older DESIGNED/TESTED vocabulary is historical; current evidence distinguishes OPEN, IMPLEMENTED, VERIFIED and external ACCEPTED. None of the imported requirements is closed by a foundation build.

- [Howen pulse/power/reboot response, recorded2026-11-19](evidence/howen-response-2026-11-19/HOWEN-RESPONSE.md): vendor statement plus screenshot, POWER-LOSS-01/GOV-03/GOV-04/FLT-03 still OPEN.
