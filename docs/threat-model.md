# Threat model v0.1 — 2026-11-18

Scope: meter, phone commands, backend/configuration, PAX and maintenance. Design inventory, not implemented controls or penetration-test evidence. Assets: authoritative measurements/results/totals, tariff/calibration identity, credentials, audit trail and personal data. Actors include drivers, passengers, installers, admins, attackers and compromised services.

| Threat | Planned controls and boundary | Required evidence / residual limitation |
|---|---|---|
| Driver repeats/forges start or stop; stolen phone targets another taxi | Enrolled identity, vehicle/tenant binding, explicit authorization, expected trip revision and durable deduplication | Replay, reordered/concurrent command and wrong-vehicle tests; offline credential expiry/revocation policy OPEN |
| Malicious app invokes exported component | Minimal permissions/components; launcher renders only; future command ingress authenticated | Release manifest inspection and forged-intent tests once ingress exists; launcher currently has no business actions |
| Driver alters tariff, clock or calibration | Authenticated versioned config, restricted service roles, frozen trip snapshots, clock anomaly detection, audited interventions | Downgrade/config tamper/DST tests; device management and physical seals OPEN |
| Forged, missing, reset or reordered pulse readings | Raw evidence with generation/boot/quality, validated measurement contract and explicit uncertainty | Independent reference and physical interruption/load tests; Android cannot reconstruct uncounted pulses |
| Stolen/rooted tablet or compromised firmware | Per-device Keystore credentials, revocation, platform checks, minimized storage, protected server audit anchors | Verify hardware-backed keys/boot support; app cannot secure a fully compromised OS |
| Network attacker or malicious backend config | Normal TLS validation; authenticated authorized config; role separation; no backend overwrite of measurement history | Wrong-host/expired-cert tests, compromised-admin scenarios; no custom crypto; signing/rotation design OPEN |
| Company A reads company B | Server-derived scope on APIs, SQL, exports, caches and background work | Two-tenant authorization tests across every entry point; backend not implemented |
| Lost PAX response or forged approval | Durable attempt ID, provider-supported reconciliation, origin/amount/currency checks; UNKNOWN on timeout | Disconnect after authorization; no blind repeat charge; actual transport OPEN |
| Admin rewrites audit/history | Attributable append-only corrections, protected keys, server anchors/restricted archives | Deletion/reorder/restore evidence; local hash chain is insufficient alone |
| Update tampering/downgrade or migration failure | Protected release signing, compatibility policy, safe maintenance state, migrations and staged rollout | Signed artifact rejection, interrupted update/restore; no release keys configured now |
| Data leak via logs, backups, diagnostics or support | Purpose-specific minimization/retention, access controls, redaction, both backup exclusions | Storage/backup/transfer tests; raw historical GPS logs not imported; privacy policy OPEN |
| Disk full, crash or offline queue exhaustion | Transactional commit before acknowledgment; bounded durable outbox; readiness/fault policy | Injected write failures and process kills; offline limits OPEN |

Use OWASP MASVS/MASTG and ASVS as engineering checklists, with selected version/control mappings before security implementation. No certificate is implied. Independent security review and operational incident/revocation drills remain required before production.

## Map/GPS increment — 2026-11-18

The foreground display now requests fine/coarse location and internet/network-state permissions. GPS is an independent display source; it cannot mutate fare measurements. Spoofed/mock fixes are visibly labelled; that label is not a security guarantee against a compromised OS. Missing, stale, invalid and out-of-order fixes do not render as current. Android source subscriptions are scoped to visible-screen lifecycle, with no background service or route persistence.

Google Maps is a new third-party network boundary: SDK viewport requests and SDK-managed telemetry/cache may disclose viewed location area to Google. No NordCab logging, saved camera state, route database, analytics or backend upload is added. A fleet privacy notice, provider terms/EEA review and actual-device permission/security review remain release gates. Restricted Android API keys are necessarily packaged client credentials; Android signing/package plus API restrictions limit use, while separate development/release keys support revocation. Missing-key builds instantiate no MapView.
