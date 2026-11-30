# Foundation validation — 2026-11-18

Historical foundation artifact. For the current splash/login increment see [splash/login validation](splash-login-validation.md).

Scope: MeterApp Compose foundation only. Not commissioned, production-ready or assessor ACCEPTED. No prior XML APK evidence is reused as proof of this artifact.

## Actual results

- PASS: `:app:assembleDebug :app:lintDebug :app:assembleRelease :app:lintRelease :app:assembleDebugAndroidTest`. Final build completed in 16 seconds using JBR 21.0.10, AGP 9.2.1, Gradle 9.4.1, Kotlin/Compose compiler 2.2.10, SDK 37; target 36, minimum 30. See [build log](evidence/foundation-2026-11-18/build.log).
- PASS: debug APK signing verification. Release verification fails with missing signature as expected for the deliberately unsigned release APK; see release-signature.txt. No release key created.
- PASS: APK manifests show correct distinct identities, backup/cleartext disabled, no network/location/hardware permissions or business command/service endpoints. AndroidX adds its app-scoped signature guard, a non-exported startup provider and a DUMP-protected profiling receiver. Debug-only PreviewActivity is absent from release. Source manifest alone would not reveal all these components.
- PASS: optimized release backup XML contains explicit exclusions for all nine supported data domains in legacy, cloud and device-transfer rules. This is packaged configuration verification, not proof of OEM behavior.
- PASS: release dependency graph excludes interactive Compose tooling, UI test and JUnit libraries. Preview annotations are retained; they expose no release preview Activity.
- PASS: all ten imported reference snapshot hashes match the import manifest. Active README/reference-index links resolve locally. Original source documents and private raw logs remain in the original project.
- Lint: **0 errors, 4 warnings in each variant**: OldTargetApi, AndroidGradlePluginVersion, GradleDependency and NewerVersionAvailable. Target 36 and pinned starter tooling/BOM/compiler are retained deliberately; evaluate upgrades in a separate change with compatibility/license/security review. Unused starter color resources were removed. No lint baseline, ignored error or disabled check was added.

## Build findings and corrections

Generated debug labels required `resValues=true` under AGP 9. The user's starter dependencies required compile SDK 37, while the starter selected 36.1; corrected to installed SDK 37 without changing target/minimum. One edit retry did not match Windows line endings and repeated the metadata failure, then was corrected. Removing the library profiling receiver through merge rules caused MissingClass lint; reverted and retained the permission-protected library component. The unused UI test-manifest dependency was removed. Original failures and intermediate successful build logs are retained under the evidence folder. Resource optimization renamed release XML files; inspection resolved them through the APK resource table rather than assuming filenames.

## Acceptance status

ENG-F01 VERIFIED for independent build/identity. ENG-F02 IMPLEMENTED; physical layout and runtime checks OPEN. ENG-F03 VERIFIED for packaged configuration, physical OEM behavior OPEN. ENG-F04 IMPLEMENTED as initial architecture, detailed domain/security/measurement contracts and review OPEN. ENG-F05 VERIFIED for local references/provenance. ENG-F06 VERIFIED for unsigned/non-debuggable release and dependency boundaries. ENG-F07 VERIFIED for this recorded build/static evidence. No regulatory requirement was closed and nothing is assessor ACCEPTED.

## Not run / remaining limits

The instrumentation test APK compiled; the test was **not executed**. No Howen install, runtime/screen/font-scale/orientation check, physical backup/transfer, measurement, fare, command/persistence, PAX, backend or conformity test was performed in this task. No domain unit test is claimed; the trivial generated arithmetic test was removed. Relevant future tests are mapped in acceptance.md.

GOV-02/03/04/06 remain production blockers. Phone transport/enrollment, emergency policy, durable store, tariff/time/rounding, payment reconciliation, hardware security and privacy contracts remain OPEN. This screen has no route to commissioning or billing.

Git initialized locally on codex/foundation; no commit, remote push or deployment. Existing driver/PAX/diagnostic and older meter source files were not modified. No global environment or Git safety settings changed.

Artifact hashes, exact lint messages and static checks: [verification.json](evidence/foundation-2026-11-18/verification.json). APK manifests, dependency graph, signature output and packaged backup-rule dumps are in the same evidence folder. Generated APKs/reports remain under app/build and are not version-controlled.
