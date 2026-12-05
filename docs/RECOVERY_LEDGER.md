## Exact-head Android verification and release gates — December 4, 2026 UTC

- **Verified:** candidate source `e1e28501997765a513c862ed19bc562abf70c921` passed [workflow_dispatch run 47393457518](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47393457518), with both assemble and API35 emulator jobs successful. Push, pull_request and schedule searches for this SHA returned no runs. Publication jobs intentionally skipped. This **supersedes** the historical "UNVERIFIED CANDIDATE" heading immediately below; retain it as chronological history, not current status.
- Draft PR #7 remains 29 commits ahead / zero behind production `721d2c257e2c03551a11201974ec218319fd3260`. Production execution lease is released. The source includes portable ZIP artwork, aggregate 48 MB bound, AtomicFile pending-import journal and startup reconciliation.
- The candidate remains **unreleased**. Required before promotion: explicit signed install-over retention of portrait bytes, complete ZIP round-trip/restart evidence, next versionName >0.7.0 and versionCode >=9, then exact rebuilt APK signer/hash and real screenshot review. Existing code8 candidate is not a valid new update. Physical Samsung acceptance and actual Nightmare neural model inference are distinct, still pending.
- Preserve original painted active UI, parked 3D, package/signing certificate, saved world and relationship invariants, same-phone private artist token, $0 cost, and Faith independence. No APK release is claimed by this documentation checkpoint.

## UNVERIFIED CANDIDATE — durable portable portrait import recovery — 2026-12-04

On draft PR #7, source changes `61ef204`, `5b7bc2e`, and Android regression `0ef2424` add an AtomicFile-backed pending portrait-key journal before artwork writes, reconciliation against the last durable world at WorldRepository startup, and cleanup after successful import. Recovery preserves artwork for existing or durably committed identities while deleting only uncommitted orphan records. Android acceptance now simulates an interrupted import with both orphan and existing artwork and asserts world and painting preservation. The existing 48 MB aggregate import/export limit remains.

**Not yet verified:** these commits have no fresh successful Android workflow run. The GitHub connector available in this execution supports workflow reads and reruns but not dispatching a new workflow, so no Android compile/emulator claim or APK is made. Review failure cases, run full CI (including signed upgrade and real screenshot review), inspect exact APK/certificate, and only then merge/release a version greater than 0.7.0 with code >=9. Last confirmed successful earlier candidate run: 47239850205 at source 545cb6d; published release remains 0.7.0. No owner data, model credentials, active 3D or Faith changes.

## Portable portrait export consistency — verification confirmed 2026-12-04 UTC

Candidate source `545cb6db9b9a72613817c8782303731adbc2e99d` passed [GitHub Actions workflow_dispatch 47239850205](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47239850205). Assemble and API35 emulator jobs both completed **success**; publication jobs were intentionally skipped. This verifies the synchronized portrait/world snapshot and 300-identity export-bound change at that exact source, in addition to existing Android backup integrity tests. Artifact archives: Android acceptance ID 15791855995 (ZIP SHA256 41cfc68f1de2b7394870ad8cc75bf77d4982a77c835a9f9a596dc284254fb7ea); test reports ID 15791277495 (ZIP SHA256 c799fc1e66dad745dd89a7699eb4205c20a51434a4621b1100868ea41f658e22); verified build ID 15791237003 (ZIP SHA256 b042ed33cdcc5012bdb5a7df69a00ef165085ac1885eb30e0488b0c512b8ecbc). These are **archive** hashes, not APK hashes. Checked workflow_dispatch, push and pull_request: only workflow_dispatch returned this run. Production and candidate compare: 22 commits ahead, zero behind, as checked before this ledger-only commit.

**Not released:** Process-death ZIP import recovery, signed install-over portrait preservation, independent extracted APK signature/hash inspection and actual current screenshots still require review. Do not merge/publish merely on green CI. PR7 stays draft; 0.7.0/code8 remains public. Real Nightmare neural inference and Galaxy physical acceptance remain separate checks. No expenditure, owner data reset, credential exposure, Faith modification or active 3D restoration.

## December 4 UTC — portable backup export consistency follow-up

- Verified production lease remains released, PR #7 draft and ahead of production with no behind commits; latest preceding green dispatch run 47223660065 verified the forged-checksum regression at 071470c7.
- Implemented source commit `545cb6db9b9a72613817c8782303731adbc2e99d`: synchronize portable ZIP export's world JSON and portrait identity snapshot under the repository lock, preventing concurrent world mutations from creating mismatched archives. Enforce the 300-identity export cap even when portrait records are absent. No change to saved-world format, existing artwork, credentials, signer or active 3D.
- Submitted free public-runner workflow_dispatch against `feature/portable-portrait-backup-20261203`, run_device_tests=true and publish_release=false. Dispatch API returned success without a run ID; **verification is pending**, do not claim this source passed until the new exact-head run and jobs are confirmed.
- Remaining release gates: process-death import recovery, signed install-over preservation, APK signature/digest and actual screenshot review; next version >0.7.0 code >=9. No new release authorized yet.

## Verified latest portable-backup candidate CI — 2026-12-04 00:00 UTC

- Independently read production ledger, active lease, pipeline, illustrated-companion design, issues #1/#2 and actual draft PR #7/source. Production lease is **released**; PR7 head **071470c7eeabf403b3589b4a1e30c889cafb73ec**, 19 commits ahead / zero behind production **721d2c257e2c03551a11201974ec218319fd3260**.
- Newly identified [workflow_dispatch run 47223660065](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47223660065) completed **success** on that exact PR head. Assemble job **144672171870** and actual API35 emulator job **144673727856** both succeeded. This supersedes the prior uncertainty about whether the forged-checksum regression was CI-verified; it is included in this source. Promotion and prerelease jobs were intentionally skipped.
- Candidate artifacts: test reports **15783815141**, verified build **15783615882**, Android acceptance **15783341639**. Listed artifact ZIP SHA-256 values are **not APK hashes**; no candidate APK/signature/screenshot manual inspection or release claimed in this checkpoint.
- Outstanding before merge/release: durable process-death recovery/journaling for portrait ZIP import; explicit signed install-over portrait retention; independent review of candidate APK identity/certificate/digest and real screenshot contents; version >0.7.0/code>=9 with stable signer. Physical Samsung/Nightmare model inference remains device-only. Published 0.7.0 stays unchanged. No spending, owner-data reset, active 3D or Faith changes.

## Portable backup integrity regression — 2026-12-03 UTC (candidate only)

- Production lease is released; production head `721d2c257e2c03551a11201974ec218319fd3260`, draft PR #7 ahead with no behind commits. The latest verified Android workflow_dispatch run [47179659206](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47179659206) passed for source `bf1aaa3c457f1f6343a0f1028a4e1102c4f09fc6`; that success predates this new test.
- Added an actual Android instrumentation regression in commit `905e866cb964a03f9a84e28204b4d5eabd4b1848`: reconstruct a structurally valid portable ZIP with a forged portrait SHA-256, reject it and verify the existing world and painted portrait checksum remain unchanged. The synthetic fixture is disposable; no owner art or save is touched. **This new test is not yet verified by CI.**
- No release or merge: process-death import reconciliation, signed install-over portrait preservation, exact candidate APK inspection and screenshot review remain gates. Maintain 0.7.0/code8 as published; next release >0.7.0/code>=9, established signer/package, zero spend, illustrated-only presentation and no Faith changes.

## Verified missing-art portable ZIP restoration — 2026-12-03 19:59 UTC

- Independently checked all-event workflow evidence for candidate source **bf1aaa3c457f1f6343a0f1028a4e1102c4f09fc6**. [workflow_dispatch run 47179659206](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47179659206) completed successfully: assemble job 144515066639 and API35 emulator job 144517242613 both succeeded; promote and prerelease skipped intentionally. Push/PR event searches returned no additional runs for this SHA.
- Newly verified disposable Android fixture deletes a synthetic portrait record, imports the ZIP, asserts one missing painting is recreated with the exact original checksum and unchanged complete gameplay JSON. Prior round-trip, existing-art protection and malformed-archive regression checks remain in the same passing Android phase. This is **not** physical Samsung or actual neural image inference evidence.
- Candidate artifact IDs: Android acceptance **15763176067**, test reports **15761403220**, verified build **15761333232**. Their published SHA-256 digests are ZIP archive digests, **not** individual APK digests. Candidate 15 commits ahead/zero behind production when checked; production lease released; draft PR7 remains open.
- **Release still blocked** by process-death import journal/recovery, explicit signed install-over portrait retention, inspection of actual APK identity/signature and real screenshots, version code >=9 and version >0.7.0. Keep published 0.7.0 unchanged; no uninstall/reset, paid service, Faith modification or active 3D. Hourly cadence remains enabled.

## Portable ZIP missing-art restoration regression — 2026-12-03 18:58 UTC

- Inspected latest production docs/lease/issues, draft PR7, candidate backup/portrait source, and workflow_dispatch/push/PR evidence. Production lease is released. Candidate is 12 commits ahead, zero behind, at inspection; production source remains unchanged. The latest previously verified workflow_dispatch run 47157603188 passed against a413cc9; this does **not** verify today's new test.
- Committed Android instrumentation **bf1aaa3c457f1f6343a0f1028a4e1102c4f09fc6**: on disposable API35 synthetic Nox fixture, export ZIP, remove only the fixture portrait AtomicFile, restore from ZIP, assert exactly one painting recreated, exact SHA-256 preserved and complete world JSON unchanged. Existing-art non-overwrite and malformed archive checks remain. No owner phone data touched.
- Successfully requested free public GitHub Actions workflow_dispatch on candidate branch, with run_device_tests=true and publish_release=false. **Run [47179659206](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47179659206) identified** at exact test source bf1aaa3; conclusion pending at inspection. No new APK released. Next recovery must locate run by branch/head SHA across all events, inspect Android logs and candidate artifacts/screenshots, and repair failures.
- Outstanding: durable process-death import journal/recovery, explicit signed install-over portrait preservation, APK identity/signature/digest and actual screenshot inspection, then version code >=9/version >0.7.0 before any publication. Physical Galaxy/Nightmare neural inference remains handset-only. $0 additional spend, no 3D reactivation, Faith modification or save reset.

## Verified candidate portrait ZIP Android regression — 2026-12-03 17:06 UTC

[Workflow 47157603188](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47157603188) completed **success** on candidate head `a413cc996f44ee60e32d38f0845c0b9d6da5bb43` (workflow_dispatch). Assemble job `144435897129` and real API35 emulator job `144437792356` both succeeded; publication/promote skipped. Artifacts: Android acceptance `15753700139`, JVM/test reports `15753170491`, verified candidate build `15751629999`. The actual instrumented source includes portable ZIP round-trip, existing-art checksum preservation, unchanged world JSON, and malformed archive rejection checks. This is a **verified candidate test milestone, not a released APK**. Artifact ZIP sizes/digests must not be misreported as APK digests.

Draft [PR7](https://github.com/thehiveadventures-gif/kindred-codlings/pull/7) remains open; production `721d2c257e2c03551a11201974ec218319fd3260`, candidate 11 commits ahead / zero behind. Execution lease released. Remaining release blockers: process-death journal/recovery during art staging/world commit, explicit signed install-over portrait preservation, actual candidate APK/screenshot inspection and exact versioned signed publication. Physical Galaxy S26/Nightmare neural inference still require device checks. No save reset, active 3D, Faith change or spending. Keep hourly cadence enabled.

## Portable backup Android regression coverage added — 2026-12-03 16:xx UTC

- Candidate commit `66a396d7ac4efc44532dcf18990875c7a7f862ac` adds real Android API35 instrumentation to the existing `illustrated-portraits` phase. It exports a ZIP after saving the actual Nox PNG HTTP fixture, imports it back, checks no existing painting is overwritten, verifies the entire world JSON and exact portrait checksum, and rejects invalid ZIP, malformed world JSON and unexpected/path-traversal entry while confirming both world and artwork remain intact.
- **NOT YET VERIFIED:** these new assertions have not passed CI; the last green workflow_dispatch 47111187687 predates the test commit. Run the full free public Android workflow against the new exact candidate SHA, inspect the instrumentation logs, APK and screenshots. Process-death recovery and signed install-over for portable artwork remain outstanding. Keep PR #7 draft, no publication, code 8 unchanged. No paid resources, credential sharing, 3D activation or Faith changes.

## Portable backup current CI evidence — 2026-12-03 15:00 UTC

- Independently queried `workflow_dispatch`, `push` and `pull_request` for candidate source `3216d9da18d3bb250db719119f05cda9efb6caa6`. Only workflow_dispatch returned [run 47111187687](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47111187687), completed **success**: assemble job `144270133796` and actual API35 emulator job `144272078370` succeeded; promote and prerelease skipped intentionally. This verifies general compilation and Android suite for the transactional staging change, NOT dedicated portable ZIP feature acceptance or APK publication.
- Read current `PortraitBackup`, `PortraitStore` and `WorldRepository`: imported ZIP is bounded and checked before world merge; newly staged art rolls back on ordinary exceptions, existing art is never intentionally overwritten. Process-death gap remains between art staging and world commit; no dedicated malformed ZIP, exact pixel round-trip, crash-recovery or signed install-over tests were observed. Do not merge draft PR #7 or release version code 9 until those gates pass. The prior 0.7.0 signed release remains the only published APK. No spending, Faith changes, 3D restoration or save reset.

## Portable backup partial-commit repair — 2026-12-03 12:xx UTC

- Candidate commit `2062939d8dd254c855a93693d957443bc812b805` changes `PortraitBackup.importFrom` to validate the full ZIP first, stage only missing AtomicFile portrait records, then merge the world. On an exception it deletes only records created by this import; existing paintings are never overwritten. Repository monitor serializes this operation against world mutations. This repairs the previously identified *world-first* partial-commit path in ordinary exception handling; sudden process death between staging and merge still needs recovery design and device verification.
- **NOT VERIFIED:** no targeted ZIP round-trip/malformed/archive/rollback Android tests or install-over verification were completed for this commit. Do not merge PR #7 or publish a new APK yet. Verify compilation and exact run SHA (including workflow_dispatch), add tests and inspect screenshots. Existing 0.7.0 remains published. No spending or Faith changes.

## Portable backup verification checkpoint — 2026-12-03 11:00 UTC

- Confirmed **workflow_dispatch** [47080808643](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47080808643) for source `d0ba1ad4841ee30e29e8ff5c266a701370fe5519`: `assemble` and actual API35 `emulator` jobs completed **success**; promotion/prerelease skipped by design. Evidence artifact `kindred-android-acceptance` ID `15707015698` (archive digest `sha256:a18a7b551d667854e18177ac2d91f3fb7d39edf42d2f013b3fbe3f2544e47ba5`); verified APK bundle ID `15706129239` (archive digest `sha256:e02e78f667e870460e26cf6a8a64088e12eec61b5551b10b8f4e357c99842926`). These are **ZIP artifact digests, not APK SHA-256**.
- Inspected `PortraitBackup.java`: existing world is imported before portrait AtomicFile writes, so a subsequent storage failure can leave the world updated without all imported art. This does **not** yet satisfy fully transactional combined restore. The generic emulator success does not establish actual ZIP round-trip, malformed ZIP rejection, portrait pixel preservation, or signed install-over for this feature; no new APK release is authorized. Add targeted tests and repair the partial-commit path before merging PR #7.
- Production lease remains released, PR #7 remains draft and candidate is five commits ahead/zero behind production. Keep 0.7.0 as the published version until specific feature gates, screenshot review, code >=9 and established signer are verified. No additional expenditure or Faith changes.

## Portable backup CI repair — 2026-12-03 09:55 UTC

- Inspected failed [workflow_dispatch run 47071839585](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47071839585), source `5074849eabad3f14f4ab20769da01dc72cf8f8ce`: assemble failed Java compilation with four missing `EXPORT_ART`/`IMPORT_ART` request-code references in `MainActivity.java`; emulator and release stages skipped, no APK artifact. This is not a passing verification.
- Repaired the two missing activity result request constants (4408/4409) in commit `d0ba1ad4841ee30e29e8ff5c266a701370fe5519` on draft PR #7. Dispatched the existing free public Android workflow with `run_device_tests=true`, `publish_release=false` on the candidate branch; verification pending, not a release.
- Next: inspect newest workflow_dispatch run, fix any new compile/runtime failures, add archive round-trip and malformed-input tests plus real Android ZIP import/export and install-over preservation, review actual screenshots and artifact before any merge/release. Keep signer, world data, parked 3D, and local credentials unchanged.

## Portable illustrated portrait backup candidate — 2026-12-03 09:01 UTC

- Source branch `feature/portable-portrait-backup-20261203` from production `721d2c257e2c03551a11201974ec218319fd3260`; draft [PR #7](https://github.com/thehiveadventures-gif/kindred-codlings/pull/7). Commits `89242a7f587b8f9229cc070588c89597e969d6f4` (bounded ZIP codec) and `5074849eabad3f14f4ab20769da01dc72cf8f8ce` (Settings export/import).
- The new optional ZIP exports world.json plus each existing genome-keyed portrait AtomicFile record. It validates portrait PNG digest/dimensions and genome before export/import, enforces ZIP entry count and byte limits, rejects unrecognized entries, and excludes local Nightmare credentials. Import validates the archive before merging world identities, preserves existing artwork, and atomically adds missing portraits. Existing JSON backup remains available.
- [Android verification run 47071839585](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47071839585) dispatched with `run_device_tests=true`, `publish_release=false`; **queued at checkpoint, NOT YET PASSED**. No release, version increment, or APK acceptance claimed. Must inspect run, repair compiler/runtime failures, add malformed/archive/round-trip tests and actual Android ZIP interaction/upgrade acceptance before merging. Physical S26 inference remains pending. No Faith changes or expenditure.

## VERIFIED AND PUBLISHED — 0.7.0 Illustrated Companions — 2026-12-03T04:28:14Z

**Latest downloadable APK:** [Kindred 0.7.0 Illustrated Companions Alpha](https://github.com/thehiveadventures-gif/kindred-codlings/releases/download/v0.7.0-alpha/Kindred-0.7.0-Illustrated-Companions-Alpha.apk). Public release `v0.7.0-alpha`, ID `467253693`. Anonymous download was independently retrieved and matched the exact reviewed artifact.

- Released source **`170b3cf176ef798233916acbbd3a8aee82282aed`**; verification [47034397623](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47034397623) **success**; exact-artifact publication [47035250110](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47035250110) **success**, no rebuild. [PR #6](https://github.com/thehiveadventures-gif/kindred-codlings/pull/6) merged to production as `aad33549a2fb16c45b441c9b04dba29087fcb907`.
- APK **12,522,337 bytes**, SHA-256 **`d3d89cf01d43629578c93af1580301fa0052d4d79b9ec5e7cea8f81d89e9bd4b`**. Package `com.kindred.codlings`, code **8**, version `0.7.0-illustrated-companions-alpha`, non-debuggable. Established certificate SHA-256 **`8f2a081495846994dff972991e488c79b90d44a9694cb7577097e46856c107b5`**, independently verified locally against the actual APK.
- **76 JVM cases per variant / 152 executions, no failures; release lint 0 errors / 46 warnings. Thirteen real API35 Android phases passed.** Full populated signed upgrades from **0.3.1, 0.5.0 and 0.6.0** retained the complete JSON world and settings. Persistent UUID/genome, conversation/restart, care, Primary and capacity rules, barcode gallery/import/export, keyboard Send, overlay drag/Close and Canvas wallpaper preview/pause passed in emulator.
- Actual village, Studio portrait, companion Home, four-place Nursery, close chat and keyboard screenshots were reviewed. Home current-layout pixels **5624/5624**, Nursery **6364/6364**, chat **2280/2280**; original Nox painting reference **112/117**. This repaired the stale-screen issue discovered after the previous green run. Five reviewed captures and full verification JSON are durable release assets. No Android GL/3D acceptance is claimed or required for this owner-directed 2D milestone.

**Owner direction delivered:** detailed paintings now replace every active character surface; subtle drift/motes honor Reduced Motion. Short panels show face/upper body; full companion views show the entire figure. Original valley/building navigation and Nox artwork are packaged offline. The prior 3D source, geometry/assets and replaced EGL wallpaper source remain parked for possible later work, with old position data intact. No Faith changes or expenditure.

**New generation and relationships:** full saved genome/genre/gender produce a versioned art brief and seed. The Portrait Atelier can use an existing picture or connect to the free same-phone Nightmare Mobile API with explicit local setup. One rotation-safe local job saves a PNG/provenance AtomicFile record separately from world state. HTTP auth/body/seed/redirect/error checks, storage and failure/cancellation isolation passed. Player trust develops per individual through real care, offerings and conversation. Existing autonomous relationships, kinship checks, partnerships, inherited newborns, replay-safe simulation and full-Nursery pending births remain unchanged.

**Honest limitations / next unblocked work:** actual Nightmare image-model inference, diverse barcode art quality, latency/heat and Android17 background scheduling require the phone and an installed suitable model; the CI artist is explicitly an HTTP fixture returning the reviewed Nox painting, **not neural inference**. No stock portrait bank is described as unique generation. Unpainted individuals are clearly awaiting a painting. In Nightmare select an installed model, enable Settings → Advanced → API → Listen on the local network; in Kindred Portrait atelier → Phone artist setup, copy its token inside the app and Save/check, then Paint this Codling. Never request the token in chat/GitHub. Initial app/model installation may be needed; none is automatically downloaded or paid for. The JSON world backup does not yet carry portrait pixels/artist credentials. Killed jobs can be retried; existing art and world survive.

Physical S26 update/Nox preservation, inference quality, camera/picker, voice/AICore, overlay, wallpaper and battery acceptance remain device checks. Install **over** the existing app; never tell the owner to uninstall/reset. Continue independent art/personality/relationship/breeding presentation improvements within the illustrated direction, guided by actual phone feedback; do not restore 3D without a new request. Next release must increment beyond code **8** / version **0.7.0** and retain the signer. Hourly recovery remains enabled; the implementation lease is released in this checkpoint. Read latest branch, full ledger, all-event Actions and artifacts before starting. Do not repeat a handoff/approval merely because a lease expired or is released.

## Visual review and capture repair — 2026-12-03 04:18 UTC

Candidate `3e62636b373c349b8e358a46b7c22560da047dc4`, workflow [47033282670](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47033282670): signed APK build, lint (0 errors/46 warnings), 76 JVM cases per variant and all thirteen Android phases **passed**. Candidate digest `954309aadc1b86f3d12f8c36a72d7355d858991678638c777ff902bf64bf1f7b`, 12,522,197 bytes, stable signer/package/code 8 independently inspected. **Not released:** human review found `game-home` still showed the preceding village, and `game-nursery` still showed the preceding companion screen. The generic nonblank screenshot gate was insufficient despite test success. Actual Studio portrait matched 112/117 reference pixels and showed the intended detailed painting, not 3D. Replaced the generic capture gate with a current-Canvas-layout reference comparison against the Android compositor before saving. Also improved wide short chat/card panels to frame the head/upper body instead of an undersized full figure. Full companion/Studio views retain the uncropped figure. Run the complete build/emulator suite again, inspect correctly labeled captures, then promote exact verified artifacts. Actual Nightmare inference remains a handset check; HTTP fixture results are not neural generation evidence.

## Android test fixture compatibility repair — 2026-12-03 04:10 UTC

Candidate `7892dc73f8917f883d97ee19de85c8d03df01fd6`, workflow [47032930719](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47032930719): **failed** during Android unit-test compilation because the AGP Java bootclasspath excludes desktop `com.sun.net.httpserver`. Main application compilation succeeded before the test failure; no Android rendering or signed APK success claimed. Replaced the desktop-only HTTP fixture with standard ServerSocket, preserving actual Bearer/body/error/redirect assertions. Local eight-case suite passed before initial CI; rerun after this fix, then dispatch the complete pipeline again. No app/save changes in this repair.

## Illustrated companion implementation candidate — 2026-12-03 04:08 UTC

Owner pivot implemented on `feature/illustrated-companions-20261203`, candidate 0.7.0 code 8. Every active character surface now shares Canvas paintings; prior 3D source/assets and EGL wallpaper source retained for later. Added full-genome portrait brief/seed, same-phone authenticated Nightmare A1111 client, Studio setup/import/rotation-safe jobs, atomic separate portrait storage, subtle reduced-motion-aware animation and player bonds. Existing world schema, all identities/history, capacity/Primary and autonomous social/birth simulation preserved. Added tests and expanded actual Android acceptance to three signed baselines / thirteen phases. **Implementation candidate only: no build, render or inference success claimed.** Next run CI, repair failures, inspect screenshots/APK, then promote exact verified run. Real Nightmare inference and Samsung acceptance require device setup. Full details/limitations in `ILLUSTRATED_COMPANIONS.md`.

## ACTIVE: Owner pivots to illustrated companions — December 2, 2026, 21:43 Central

- Physical 0.6.0 screenshots confirm the detailed illustration is desired; the messy 3D presentation is rejected. Owner now directs illustrated companions with minimal characteristic movement/effects, barcode/personality/player bonds/Codling relationships and breeding as the core game. Preserve the 3D infrastructure for possible future work, but remove its active presentation. This supersedes earlier instructions to show 3D alongside art.
- All existing Nox UUID/genome/gender, memories, conversations, relationships, care, journal, capacities and Primary rules remain mandatory. No save reset, no Faith change, $0 additional expenditure. New release must advance beyond code7.
- First slice: replace active 3D views across companion/profile/chat/Nursery/biome/overlay/wallpaper with illustrated presentations, subtle optional personality effects and native accessibility; preserve and improve the social/care loop. Build a truthful genome-driven original art-generation path; do not mislabel a fixed portrait bank or placeholder as unique generated art.
- Source starts from verified 0.6.0 production c4a9dc7; latest production CI47028334581 passed. Active branch feature/illustrated-companions-20261203; lease through05:45Z. Implement, test actual Android views, inspect screenshots/APK, publish versioned update and record exact evidence. Current pivot is not yet implemented/verified.

## PUBLISHED: 0.6.0 Illustrated Valley Alpha — December 2, 2026, 21:28 Central

- **Download:** [signed install-over APK](https://github.com/thehiveadventures-gif/kindred-codlings/releases/download/v0.6.0-alpha/Kindred-0.6.0-Illustrated-Valley-Alpha.apk); [release and eight actual Android captures](https://github.com/thehiveadventures-gif/kindred-codlings/releases/tag/v0.6.0-alpha); [verification JSON](https://github.com/thehiveadventures-gif/kindred-codlings/releases/download/v0.6.0-alpha/Kindred-0.6.0-Verification.json). Public anonymous download independently checked against the reviewed artifact: **12,508,545 bytes**.
- **Exact released source:** `25391b931c345668881e33505f0dcad49124df85`; version **0.6.0-illustrated-valley-alpha**, code **7**, package `com.kindred.codlings`. APK SHA-256 **`4b05da23624e1685effcb7c7498e2211928edcce4aa56024a3593c73ae7cdda9`**. Established certificate SHA-256 `8f2a081495846994dff972991e488c79b90d44a9694cb7577097e46856c107b5`; non-debuggable.
- **[Verification 46999921769](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46999921769): completed/success.** All **68 JVM cases per variant (136 executions)** passed without failures/errors/skips; release lint zero errors/35 warnings; actual packaged character/village/portrait hashes and package/signature checks passed. **All eleven actual API35 phases passed:** prepare/verify signed install-over from 0.3.1; current-prepare/current-verify from 0.5.0; shared scene/lifecycle; full restart; keyboard; media/backup; overlay/wallpaper; four-genre graphics; game UI.
- Both actual signed updates preserved the complete **synthetic** Nox world/settings: UUIDs, genomes, memories, conversations, relationships, care, journals, homes and Primary. The owner's actual phone save was never accessed/reset. Install over the existing stable-key app without uninstalling; physical retention of the owner's Nox still requires the handset.
- Actual game acceptance confirmed six unobscured building nameplates, real touches to destinations, original Nox portrait on display (**110/117 reference points matched**), Primary identity, attention exactly once, orbit/pinch safety, quick Feed, four Nursery controls, direct Nursery resident/profile, empty nest→Genesis, saved Reduced Motion/no ambient redraw loop, and landscape restoration/Genesis reachability. Eight real captures were inspected: village, portrait, companion, Nursery and Demonic/Fantasy/Robotic/Angelic. These are actual Android screenshots, not the generated source paintings alone.
- **[Publication 47027889107](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/47027889107): completed/success.** Promoted those exact reviewed APK/screenshot artifacts without rebuilding. Public release ID `467214064`, tag `v0.6.0-alpha`. Actual public APK digest and verification record match. Failed candidates below remain failed; superseded run 46999727283 was cancelled for the density-correct verification change, not counted as acceptance.
- **What changed:** original offline illustrated Kindred Valley, six building entrances, matching illustrated destination headers, compact Primary dock and original detailed Nox portrait study alongside retained true 3D. **Limits remain:** only the reviewed Nox study is provided; automatic unique art for every barcode, full room redesign and higher quality true 3D anatomy/clothing/silhouettes/materials/animation are unfinished. Nursery/biome geometry remains basic. Warcodes' private model is unknown; no copied Warcodes assets, paid inference or fake 3D claims.
- **Production integrated:** PR5 merged as `60055dc0fcc525b9e38d31ed04c049da80f988ab`, after PR4's prior integration. Compared the merge against released `25391b9`: only execution-lease metadata differed; app/scripts/workflow runtime is identical. This following checkpoint updates documentation/coordination only. Canonical source is production `feature/foundation-genesis-20261201`; read fresh refs and any newer open PRs.
- **Recovery correction:** hourly verification had missed the successful **workflow_dispatch** run by querying only push/PR runs and treated an expired lease as requiring manual handoff. Always inspect Actions across **all event types**, including workflow_dispatch, before declaring CI absent. Known successful run 46999921769 is direct evidence; an old ledger failure is superseded by the actual newer result. An expired lease does not require an extra user confirmation; compare refs, claim a new lease and proceed within standing authorization.
- Hourly recovery remains enabled. Execution lease released by this checkpoint. $0 additional expenditure, Faith unchanged, source/assets/prompts/provenance preserved. **Next:** full game interiors and repeatable genome→art brief→illustration/mesh/rig pipeline, retaining all working systems. New releases require **code 8 or higher** and a new version/tag. S26/Android17 update, new UI/art, real voice/model, camera/gallery, overlay/wallpaper and performance acceptance remain open; independent development continues while waiting.

## Actual artwork review and display-test repair — December 2, 18:00 Central

- Source `0f10657b15259adfabdf6db2bf34ae43060d3b70`, run [46998408657](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46998408657): assemble/JVM/lint/signing/assets passed. Real emulator passed both signed update baselines, shared GL/restart, repaired keyboard, media, overlay/wallpaper and four detailed genre renders. Game UI reached the village, tree portal, archive and original Nox study, then failed its generic portrait brightness threshold. No release.
- Inspected actual Android village, Nox and keyboard screenshots. Nox was visibly correct; letterboxed side margins reduced the full ImageView's bright sample ratio to 23.6%, below the arbitrary 25% gate. Replaced that assumption with image-matrix-aware reference matching: at least 80% of 117 points must match the actual packaged portrait. This verifies the original image on screen rather than a generic color count.
- Visual review also exposed the sixth building label below the portrait viewport. Changed the home to a full illustrated stage with floating HUD/Primary dock, and added explicit checks that all six nameplates are unobscured without scrolling. Other interactions still require the remaining game-UI checks; repeat the full pipeline.

## Keyboard regression repair — December 2, 17:51 Central

- Source `bc733ca587806a2e176a0538730ae9c55bfbcea4`, run [46997453160](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46997453160): assemble, 68 JVM tests in each variant, lint zero errors/39 warnings, exact art packaging and stable signature **passed**. Candidate APK `af0252f6d9b29d0c43233b7cfb9494306f1f7c2183a17f105e338c472ee88c8f` was inspected but is NOT released.
- Real emulator tests proved both 0.3.1→0.6 and 0.5.0→0.6 signed update paths preserve the complete synthetic world/settings, shared 3D residents/rotation, conversation persistence and full restart. The existing keyboard test then **failed**: the illustrated header consumed the screen height and pushed Send below the keyboard. Later phases did not run and are not accepted.
- The actual failure screenshot exposed the measurement cause: a MATCH_PARENT decorative View inside a wrap-content FrameLayout expanded the header to the available screen height. Replaced that child with a background Drawable, measured only from the native title/caption. This repairs all destination headers. Also collapse decorative chat content while typing, retain a compact name, and restore the art when the keyboard closes. Existing Send visibility assertion is unchanged. Repeat the full suite before release.

## Verification repair checkpoint — December 2, 17:45 Central

- First illustrated-valley source `38da5a1f53dba3f7bc05809a5d2f5460bbbca82b`, PR5, run [46996852541](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46996852541) **failed release lint**: AppCompatCustomView on an anonymous Button subclass. Build/unit stages ran, but no emulator or release was accepted. No success claim.
- Repaired the cause: ordinary native Button now renders its own text/accessibility, with a separate decorative Drawable. No lint rule was disabled. Added portrait eligibility/immutability regression and landscape building reachability. Added a second digest-pinned signed update fixture from the owner's current 0.5.0 alongside 0.3.1; cleanup is explicitly blocked outside a disposable emulator. Publication now requires all eleven reports and both illustrated pixel gates.
- NEXT: commit this repair, repeat the full required pipeline, inspect actual APK/captures and promote exact verified artifacts. No release yet.

## ACTIVE: Warcodes direction / original illustrated valley and Nox study — December 2, 17:40 Central

- Owner installed 0.5.0: improvement confirmed, **art quality not accepted**. Warcodes is the reference for detailed fantasy characters and building-based world navigation. Owner approved detailed illustrations alongside moving real 3D companions. See docs/WARCODES_RESEARCH.md for primary sources and private-backend unknowns.
- PR4 merged as `cee7ceb970326d2cef9e78d3bf3c60703c64c527` after the 23:30Z lease expired and production refs were checked unchanged. Coordination commit `00cc935` reserves `feature/illustrated-village-20261202` until 2026-12-03T01:30Z. Respect the active lease; independent verification is welcome.
- Implementing 0.6.0/code7: original offline 1024×1536 fantasy valley; six working native building entrances; illustrated destination identities; compact Primary dock; saved Reduced Motion support. Original detailed Nox portrait study in Field Guide and matching Nox profile/cards, alongside retained genuine 3D. This is one reviewed study, NOT automatic illustrations for every new barcode or recovered Warcodes source. Character mesh quality and full interiors remain open.
- Added real-touch routes, portrait/map pixel gates and packaged raster hashes alongside the existing care/gesture, keyboard, update, media, overlay/wallpaper and graphics regressions. Current source is **not yet CI/emulator verified**. Inspect actual captures before release.
- Hourly recovery stays enabled with this new direction. Budget $0, same package/signer/schema, no phone save accessed/reset, Faith untouched.
- NEXT: commit, run Android verification, repair failures, inspect APK/captures, publish exact reviewed artifacts with version/hash/evidence. Then continue full interiors and repeatable original character production.

## PUBLISHED: 0.5.0 Living Habitat Alpha — December 2, 2026

- **Meaningful deliverable ready:** [direct install-over APK](https://github.com/thehiveadventures-gif/kindred-codlings/releases/download/v0.5.0-alpha/Kindred-0.5.0-Living-Habitat-Alpha.apk); [release, six actual captures and verification record](https://github.com/thehiveadventures-gif/kindred-codlings/releases/tag/v0.5.0-alpha); [exact machine-readable evidence](https://github.com/thehiveadventures-gif/kindred-codlings/releases/download/v0.5.0-alpha/Kindred-0.5.0-Verification.json). Published at **16:40 Central**. Independently downloaded the anonymous public APK and verified its bytes against the reviewed candidate.
- **Exact released source:** `4f5526925ec9a2f1e2859187b37ccd4b90e516c3`, isolated branch `repair/graphics-recovery-20261202`, PR #4. Package `com.kindred.codlings`; version **0.5.0-living-habitat-alpha**, code **6**; non-debuggable; established Kindred signer SHA-256 `8f2a081495846994dff972991e488c79b90d44a9694cb7577097e46856c107b5`. APK SHA-256 **`64a4aeb3467ce8c10f9439e8cf37c383f1d2293820097d72ba89f9552b862089`**.
- **Verified run [46985893696](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46985893696): completed/success.** All **65 distinct JVM tests passed in each variant (130 executions), no failures/errors/skips**; release lint zero errors (33 existing warnings); actual package/signature/digest and both APKs' packaged anatomy/material checks passed. **All nine API35 Android phases passed:** signed 0.3.1 prepare-upgrade and verify-upgrade, shared scene/lifecycle, full restart, keyboard, selected-gallery/backup media, overlay/wallpaper, detailed graphics and game UI.
- The signed install-over retained the **complete synthetic world and settings**, including a synthetic Nox-B171, UUIDs, genomes, care, Primary, conversations, memories, relationships and journals. The owner's actual phone save was not accessed or reset. Test fixtures are only in the instrumentation APK; the published APK is the release app.
- **Actual visual acceptance evidence:** inspected the final six captures (home, four-nest Nursery, Demonic/Fantasy/Robotic/Angelic). Both habitat captures required visible composited scene pixels. The previously failing real orbit/pinch regression now passes: gestures do not mutate care; genuine taps persist attention exactly once. Nursery tap-to-profile, empty-place→Genesis, quick care, accessibility/keyboard controls and saved reduced motion passed.
- **Publication [46987237569](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46987237569): completed/success.** Promoted the exact reviewed APK and screenshots without rebuilding, after exact-source and successful assemble/emulator job validation. The APK hash matches the public release asset and anonymous download. Six PNGs and their SHA-256 hashes are attached with the verification JSON. Earlier failed runs remain below; they have not been relabeled as passing.
- **Known limits:** physical **Galaxy S26 / Android17 acceptance is pending**. This is an alpha; mostly humanoid body variants, garment fit, angular wings and procedural gait still need art work. Very tall/horned profiles may require pinch-to-zoom to fit. Home/Nursery are the first redesigned screens; Genesis reveal, Collection/Journal field guide, conversation presentation and further biome polish remain open. New graphics, Samsung camera/gallery, real voice/model availability, overlay/wallpaper and battery/frame-rate need the handset.
- **Coordination:** production branch still at `e8c239e13918ecc5b1ef80eae986a55ba86cfad9` and its other execution's lease remains intact through **23:30 UTC / 17:30 Central**. Do not overwrite that lease or force-push. Merge verified PR #4 after the lease expires/releases, comparing fresh refs and preserving any newer work. This following checkpoint is documentation only; the exact tested/released runtime remains `4f55269`. Future releases must use **version code 7 or higher** and a new version/tag.
- **Continuation:** existing hourly automation verified enabled and updated to inspect PR #4 / this newer branch before duplicating old work. After safe integration, implement optional Genesis reveal with Skip/Reduced Motion, then field-guide Collection/Journal, companion conversation presentation and remaining approved roadmap. Continue independent tasks while physical acceptance is pending. No new spending, Faith edits, credential publication, data resets or unverified Forge-worker claims.

## Visible-scene and gesture regression — December 2, 2026

- Integrated 0.5.0 source **`6d0106234f16297d2dd8252e9b68cf4e3f969adc`**, Actions **46982582978**, passed the initial nine Android phases and build/JVM/lint/identity gates. Direct Primary attention, quick care, UUID/genome retention, four Nursery controls, direct Nursery resident selection, empty nest→Genesis and saved Reduced Motion all passed. Inspected Nursery image; first home image was blank even though its CPU-side frame flag had advanced.
- Strengthened the Android visual gate at **`d0d06abe9972bf8fc756bbdcf282eafe3b085063`**, run **46983977560**, to wait for actual composited scene pixels. The home gate passed and its actual habitat screenshot was inspected. The new real orbit/pinch test **FAILED** because these gestures advanced care when their last finger returned near its starting point. Preserve this failure; the earlier positive tap tests did not prove gesture safety.
- Repaired selection by tracking movement history and multiple pointers through the whole gesture. Only a single, unmoved tap can give attention or open a profile. Existing orbit/pinch controls remain available; parent interception is released before navigation. Added torso coverage to prevent hidden anatomy from protruding through the garment. Local nine geometry/layout tests pass; the new full Android verification is still required.
- Release publication now requires all nine successful Android reports, both composited habitat captures and the gesture-safety result. Attach the six actual scene/character captures and their hashes beside the APK and verification JSON for durable review. Keep 0.5.0 code 6 unpublished until all gates and screenshot inspection complete.

## Native habitat and four-place Nursery — December 2, 2026

- Graphics refinement commit **`1fcd6be7d8427ae245bea8e996d7fa4584746e49`**, Actions **46980967015**, passed both JVM variants (**64 distinct cases each**), release lint/identity/asset checks and all eight API35 Android phases. Inspected the actual four genre captures; hair/accessory lighting now works. Smoothed the new garment silhouette further for the next candidate; that additional source change still requires verification.
- Implemented the first native game-interface slice: Primary-focused scenic 3D home, real tap-for-attention, compact Mood/Energy/Satiety display, quick care tray, Talk/Explore, icon navigation, four actual 3D nursery nests with direct resident selection and keyboard/TalkBack alternatives. Empty places open existing Genesis. One shared renderer/surface; original world/identity/storage invariants retained. Added saved Reduced Motion setting and respect for Android's animation setting.
- Preparing **0.5.0-living-habitat-alpha**, version code **6**, combining the recovered graphics with home/Nursery. No 0.4.0 release has been published or overwritten. The additional game-ui Android phase exercises real injected resident touches, persisted care exactly once, UUID/genome preservation, nursery/empty-place navigation and reduced motion. Implementation is not a passing claim; full candidate verification is next.
- Work remains isolated from the still-reserved production branch in PR #4. After green Android checks: inspect captures, publish the signed versioned APK, record exact digest/run, and link the new authoritative checkpoint from the canonical issue. Full six-screen game-UI acceptance and physical Galaxy testing remain open.

## Independent graphics recovery — December 2, 2026

- Production head `e8c239e13918ecc5b1ef80eae986a55ba86cfad9` and its valid execution lease are preserved. Recovery work is isolated on `repair/graphics-recovery-20261202`, [PR #4](https://github.com/thehiveadventures-gif/kindred-codlings/pull/4); hourly recovery is enabled. No Faith changes or expenditure.
- Diagnostic `9aec46f6b6eb2f49ad2e0c6637b6a71c792cc77e`, Actions **46977610063**, reproduced the original failure and captured `FileNotFoundException: characters/anatomy-v1.bin.gz`. Both actual APKs contained the expanded, renamed `.bin` file. Preserved failed logs and source evidence in `docs/evidence/2026-12-02/graphics-recovery.md`.
- Fixed asset packaging with opaque `.knd` extension at **`b0d2088fcec8a481e8e9bcbecfc608f046fb3769`**. **Actions 46978728057 passed**: 63 JVM cases in each variant, release lint, package/certificate/hash, packaged anatomy and texture integrity in both APKs, and **eight real API35 Android phases**. The install-over phases installed digest-pinned signed 0.3.1, persisted a synthetic Nox world, then updated without uninstalling and verified the complete world plus settings. This is not the owner's actual phone save.
- Real shared four-resident rendering/rotation, process restart, Send/keyboard, gallery URI and backup, overlay drag/Close, EGL wallpaper and four detailed genre frames passed. AICore was honestly unavailable. Test APK SHA-256 `b89af265a12844baa7567a565fe14b227b86b6bf36056adf59ce731233c7cff0`; **not yet published**. Emulator success is not Android17/S26 acceptance.
- Inspected four actual graphics screenshots. Found accessory triangle winding opposed its vertex lighting normals and clothing followed anatomical contours too closely. New regression test failed on material 4 before repair, then **all five CharacterGeometry tests passed locally** after orienting generated triangles, adding a loose skinned tunic and contrasting garment colors. Other source invariants/saved genomes unchanged. These refinements require a new full Android pass and screenshot inspection before release.
- Next: verify this refinement commit in the full workflow, inspect revised captures, publish signed versioned 0.4.0 only after success, then begin native game home and four-place Nursery integration. Merge PR #4 only once the production lease allows it; retain the exact release commit and artifact evidence.

## Galaxy feedback and detailed anatomy upgrade — December 2, 2026, 12:15 Central

- **Physical result supplied by James:** 0.3.0 downloaded, installed/launched and generated a Codling from a barcode on the Galaxy S26. He stopped there. Raised 3D surface detail is promising, but the overall creature/graphics are too simplistic and have **not** passed visual acceptance. Other physical features remain untested. Improve graphics using the proven Faith character-manufacturing techniques as the immediate priority.
- 0.3.1 keyboard repair, source `cfc1b63b5fc78a5a0232d2e539069234aebfcd14`, Actions **46934496150**: assemble, all five Android suites and prerelease publication completed successfully. The earlier keyboard failure remains recorded below.
- Implementing 0.4.0 with retained CC0 MakeHuman anatomical topology, authored normalized skin weights, distinct female/male surfaces, deterministic genome morphology, real blink/smile surface targets, fitted raised wardrobe/armor, layered hair, curved horns/tails/wings, native GPU skinning and textured lighting. All scenes retain the shared native renderer, including overlay and wallpaper. No Faith source, data, credentials or signing identity has been changed; only compatible licensed anatomy/pipeline techniques are reused.
- Local first compilation and all 63 debug JVM tests passed. These are **not** proof of Android shader execution or acceptable visual quality. New real Android graphics screenshots and six-suite verification are required before publishing the new candidate. Preserve UUIDs, genomes, world schema and the existing Kindred signer. Version code 5; name `0.4.0-detailed-characters-alpha`.

## Keyboard regression found and repaired — December 2, 2026

- Published verified 0.3.0 alpha from commit `6db40c3fe624f700b235c5346a094164445a2f24`, Actions **46933007499**. Both JVM variants passed all 59 cases; release lint had zero errors; four Android suites passed (shared scene/lifecycle, restart, real selected-gallery URI and backup transfer, real overlay drag/Close and wallpaper preview/pause). Actual APK SHA-256 `3be531bf67db6f97d1288d678606763655968f051cd835f971d803422e24041b`. Direct APK delivered for early phone testing. Release certificate remains the stable Kindred certificate.
- Additional keyboard regression at test-only commit `d6048c71e76b696f70f6acf31e765ab35638839f`, Actions **46933900605**, found a real 0.3.0 defect: software keyboard opens but covers the conversation Send control. Preserve this failed result; publication was disabled for that test run. Existing positive tests are not proof of keyboard usability.
- Implemented a 0.3.1 patch: explicit edge-to-edge inset handling uses the larger of system-bar and IME bottom insets; the conversation 3D preview temporarily hides while typing so the message and Send controls have room. Raised version code to **4**, version name **0.3.1-living-world-alpha**, preserving package, schema and signing identity. A new release is required; never overwrite the 0.3.0 release.
- Next: verify the 0.3.1 patch in the full five-suite public-runner pipeline, publish only after success, deliver the updated APK and exact verification details, update issue #1 and this ledger, and clear the interactive lease. User has been given the 0.3.0 download link and asked for the indispensable physical Galaxy opening/data check; no physical result has been received yet.

## Verified living-world Android acceptance — December 2, 2026, 11:00 Central

- Integrated implementation committed as `d896e5c34bc9185278c505edd429ff21b3122ff7`.
- **Verified GitHub run 46930030980:** assemble and KVM Android-emulator jobs both completed successfully; prerelease job intentionally skipped because publication was not requested on that verification run. Android logs directly confirmed shared four-resident GL rendering, rotation restoration, conversation persistence, full process restart, backup merge, honest AICore-unavailable status, foreground overlay start, accessible Close, Close stopping the service, EGL wallpaper preview and hidden-wallpaper pause.
- The earlier local software emulator external-feature attempt failed at overlay interaction while System UI/Quickstep displayed ANRs. Preserve that failure; do not relabel it a clean local performance pass. The subsequent public-runner KVM test passed the same interaction checks. This is still Android 15/API35 emulator evidence, not physical Samsung/Android17 acceptance.
- Local tests have since increased to **59 distinct JVM cases, passing in both debug and release variants (118 executions)**, including autonomous daily-life reproduction and failed-birth-write retry safety. Added real Android gallery-content-URI and backup export/import tests for the final candidate; their cloud result is not yet verified at this checkpoint.
- Preparing a **non-debuggable release APK** for delivery. The release variant uses the established Kindred certificate. Newer standalone lint 9.3.0 was tested successfully with the existing AGP and eliminates ML Kit Kotlin 2.3 metadata analysis errors; no lint checks were disabled. Critical lint errors remain build-blocking.
- Next: commit the final media/release checks, run the public-only workflow with emulator acceptance and prerelease publication, inspect actual APK digest/package/certificate and release assets, deliver APK plus evidence, release the interactive lease, then request only physical Galaxy acceptance. Keep hourly recovery enabled, $0 spend and Faith unchanged.

## Interactive integrated production — December 2, 2026

- STARTED: continuing the full production handoff autonomously. Authoritative plan/ledger/issue read first; old runs 46919992067 and 46920021983 verified successful. Latest recovery run 46921238357 initially failed dependency resolution, then passed on requested retry; no compiler repair was invented for a dependency outage.
- Foundation stable signing and release evidence committed in `0d5be26adfbe41aecce746147a42fbc050a8e887`; CI **46922686857 passed**, 39 JVM tests. Actual early APK SHA-256 `8df57a8c6de33a42aeb79aa83c8e1c917208bf71072675745b674ebd1a93c285`; version 0.2.0 code 2, package com.kindred.codlings. Dedicated private signing secret created without overwriting an existing key (repository secret list was empty). Certificate SHA-256 `8f2a081495846994dff972991e488c79b90d44a9694cb7577097e46856c107b5`. Early playable APK delivered as a checkpoint; not treated as the stopping point.
- Implemented integrated v3 AtomicFile world repository/migration, single Primary invariants, distinct procedural anatomy and shared biome, personality/needs/memory, autonomous social relationships, kinship/inherited offspring and durable pending births, care/evolution, journals/family UI, private photo offerings, speech/text conversation, optional private-LAN model, optional Android AICore/ML Kit model, overlay/Accessibility and EGL wallpaper. This is implemented code, with verification boundaries below.
- **Local JVM tests: 57 passed, zero failures/errors/skips** at the current verification checkpoint. Later edits require re-running these before release. Android app and test APK build succeeded; lint reported no fatal issue, with tool-version metadata diagnostics and normal warnings recorded for follow-up.
- **Actual Android 15/API35 emulator evidence:** legacy UI Genesis/care/transfer passed; install-over to v3 retained UUID/genome/care/evolution; shared GL scene produced four resident frames; rotation restored world scene; conversation persisted; microphone stayed off by default; full process restart retained Primary and conversation. Raw logs in docs/evidence/2026-12-02. Software CPU/GPU emulator, not Galaxy acceptance. Quickstep launcher ANR observed in this constrained environment; don't label it a clean performance pass.
- IN PROGRESS: validate overlay controls, AICore-unavailable fallback, live-wallpaper preview/visibility/cache, selected-gallery URI handling; add public-only optional emulator/release CI path, commit integrated slice, verify CI and publish candidate APK. See docs/RELEASE_CANDIDATE.md for physical-device acceptance steps and precise limitations.
- Existing hourly automation verified enabled. Forge still has four unavailable workers and only the Forge repository registered; no unsupported Kindred job queued. Interactive execution lease prevents concurrent scheduled edits while this release is being verified. No expenditure, Faith edits, credential publication or financial/private user-data publication.

## Scheduled recovery cycle — December 2, 2026, 09:58 Central

- Read canonical pipeline, recovery ledger, issue #1; checked Forge live registry: four workers `available=false`, no Kindred queue. Faith untouched, no expenditure.
- **Verified current CI green:** [run 46919992067](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46919992067) for replay tests and [run 46920021983](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46920021983) for ledger head `50773cfebbe81480b706b98faf35de0b64276193`, both `completed/success`. Run 46920021983 job `assemble` passed Android SDK install, domain unit tests, debug APK build and artifact upload. Artifact ID `15628060359`, name `kindred-codlings-foundation-debug`, archive digest **sha256:53e2167c644cd589b14892b3639d9ab6cb5059bc303fc24add36efa0f9a2366c**, expires December 9. This is ZIP archive digest, **not inner APK digest**.
- Implemented reusable deep-copy/write-before-publish transaction helper `CodlingTransaction.java` commit `a351d909f5677c0a297947918644a374afdb28ce`; integrated startup offline simulation commit `b3812f5166610a13b0196fe16a7f0f49a3f06481`; added three failure-injection JVM tests for successful commit, failed writer rollback, and mutation failure commit `ee997add88656d668e2521e93a4d57cc467a4461`.
- **New code not yet verified:** immediate push-run lookup for `ee997add88656d668e2521e93a4d57cc467a4461` returned no runs. No emulator, Galaxy test, inner APK SHA-256 or signing fingerprint verified.
- **Next:** verify push-triggered CI for `ee997add88656d668e2521e93a4d57cc467a4461` and this ledger head; repair failures. Extend transaction helper to care/Genesis/transfer and test. Obtain artifact contents and inner APK digest/signature using authorized runner or Work environment. Continue shared biome and physical device acceptance; no release claim yet.

## Interactive continuation — December 2, 2026, approximately 09:52 Central

- Read canonical pipeline, ledger, and issue #1; inspected source and Forge live worker registry. Four Forge agents report available=false; no Kindred job queued. No spending or Faith changes.
- **Verified** push-triggered GitHub Actions run [46908520527](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46908520527), conclusion success, for transactional Genesis/care commit `b322f30b0f4dd192a44034b0a8fd4997bbb0891b`. This is CI only, not Galaxy/device testing.
- Fixed offline simulation startup to deep-copy Codlings, persist the simulated snapshot first, and replace live residents only after successful write: `533e77970697d9b115af173b4a077a2da4ae4d87`. Failed writes now preserve the existing in-memory snapshot and disable mutations for recovery.
- Prevented system-clock rollback from rewinding `lastSocialDay` and replaying already-accounted days: `3d9475345e203f893d794d30724d2c1f27f87c28`. Added regression tests for clock rollback and repeated seven-day replay: `b331c117371600d88035cc69748a888c560faa8c`.
- **Verification pending** for the three new commits: initial push-run lookup for `b331c117371600d88035cc69748a888c560faa8c` returned no runs yet. No new APK digest, emulator, or physical Galaxy result. Do not label these commits green.
- **Next:** inspect push-triggered Actions for `b331c117371600d88035cc69748a888c560faa8c` and this ledger commit, repair any failure; add failure-injection tests for transactional persistence using an extracted testable coordinator; obtain inner APK SHA-256/signature and physical GPU/camera acceptance when available.

## Scheduled recovery cycle — December 2, 2026, 08:56 Central

- Read authoritative pipeline, ledger, and issue #1 first. Issue opening body remains stale. Checked Forge worker registry: four registered workers, all `available=false`; no Kindred job queued.
- GitHub commit-run lookup for prior test commit `ec362343fb142e1137a03cc534ea48a4d6660dca` returned zero runs because connector only exposes pull-request-triggered runs. Public Actions page was inaccessible in this runtime. **Latest CI status is unverified**, not green. Last independently verified build remains run 46876420010; artifact archive SHA-256 `b0b7e4b86bfa7dad95416f150eeeb5d0315007cead2e11d38b5e4f288f5211ed`, NOT inner APK SHA-256.
- Inspected current `MainActivity.java` and found a literal escaped `\\n` in the transfer method after `selectedIndex`, a Java syntax defect. Repaired it. Made barcode Genesis and care changes persist a detached candidate snapshot before changing the live collection; added shared `persistSnapshot` helper, reused in transfers. Commit **`b322f30b0f4dd192a44034b0a8fd4997bbb0891b`**.
- Verification: GitHub file update succeeded, but no Android/JUnit/physical device test could be executed or confirmed this cycle; the new commit's Actions run ID, artifact and APK digest are **unknown**. No paid runner enabled, no Faith changes.
- **Next:** obtain latest push-triggered Actions run and compiler/JUnit logs, repair any failures, confirm build and APK SHA-256/signature; add tests for Genesis/care write failures and SocialSimulation replay safety; pursue actual free Android device/emulator test. Keep no-release claim until verified.

## Scheduled recovery cycle — December 2, 2026, 08:03 Central

- FIRST read ordered pipeline, recovery ledger and issue #1. Issue #1 opening body remains outdated. Verified earlier run 46876420010 job `assemble` succeeded, but current transfer-policy runs could not be independently identified using the available connector (commit-run lookup only covers pull requests). **Do not infer latest CI success.**
- Checked live Forge: four registered workers, all `available=false`; capabilities v0.3.0 accept only `thehiveadventures-gif/catalyst-forge`, not Kindred, so no job queued.
- Implemented detached, capacity-checked transfer snapshot helper `CodlingTransfer.prepare` commit `2c4cfb1b6cd5e3ff1545d6d26e27e1712b0223e3`. MainActivity now commits the candidate v2 snapshot before replacing its in-memory collection, preventing a failed transfer write from falsely advancing the Codling's home or first evolution: commit `c2327bfdc2a93a5681b5db1ad5f5afc58495f18a5`.
- Added three regression tests for first-evolution replay, full-biome rejection, and invalid/unrelated selection: commit `ec362343fb142e1137a03cc534ea48a4d6660dca`.
- **Verification:** code committed; new JVM/Android CI result not yet observed, physical Galaxy test not run. Previous known artifact archive digest `sha256:b0b7e4b86bfa7dad95416f150eeeb5d0315007cead2e11d38b5e4f288f5211ed` belongs to run 46876420010 and is **not** the new APK or inner APK digest.
- **Next:** inspect latest Actions run for `ec362343fb142e1137a03cc534ea48a4d6660dca`, repair any compile/JUnit failures; obtain actual APK SHA-256/signature; make Genesis/care mutations similarly transactional; then develop shared spatial biome. Zero additional spending; Faith unchanged.

## Scheduled recovery cycle — December 2, 2026, 07:04 Central

- Read ordered pipeline, recovery ledger and issue #1 before modifications. Issue opening body remains stale relative to source. Checked live Forge registry: four agents `available=false`; Forge supports only `thehiveadventures-gif/catalyst-forge`; did not queue Kindred jobs.
- **VERIFIED** Sanctuary regression build [46876399228](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46876399228) head `553e9e366530f77e368054d7a07d2ab9b895a0a3` and subsequent ledger build [46876420010](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46876420010) head `56ece8fe6aaddaf8425f83234fd6fb8c616b67a5` both concluded success. This verifies CI/JVM build only; no Galaxy/device testing.
- Artifact from run 46876420010: `kindred-codlings-foundation-debug`, artifact ID `15601895131`, **GitHub artifact archive digest** `sha256:b0b7e4b86bfa7dad95416f150eeeb5d0315007cead2e11d38b5e4f288f5211ed`, size 2,486,914 bytes, expires December 9. **This is not the inner APK SHA-256**; no APK package/signature or physical test yet.
- **Implemented:** Removed inconsistent duplicated Nursery/biome transfer branches from MainActivity and routed both through the existing centralized HabitatPolicy and moveHome (which performs first evolution). Also centralized nursery count. Commit `19c56b61b5170f36c1c9b1c72201932793767c21`. Added regression tests for Nursery→Biome and Sanctuary→Nursery at full capacity and with one free slot, commit `1a9edcdd92484f5031c5f24f9b029730cb03eb30`.
- **New code unverified:** latest Actions runs for these two commits still pending at checkpoint. No source failure confirmed. No Faith changes, paid runners or spending.
- **Next:** verify latest transfer-policy CI, repair any compiler/JVM failures; inspect downloadable artifact and compute inner APK SHA-256/signature; add crash-safe first evolution and primary identity tests, then shared spatial biome. Do not call it release-ready until device verification.

## Scheduled recovery cycle — December 2, 2026, 05:56 Central

- Read canonical plan and ledger and GitHub issue #1 before edits. Checked latest workflow results and Forge live registry. Four Forge agents remain `available=false`; supported repository list still only `thehiveadventures-gif/catalyst-forge`; no Kindred job queued.
- **VERIFIED** previous biome locomotion CI [46867254615](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46867254615): Android SDK installation, Gradle unit tests, debug APK build and upload all succeeded, head `3820e10faf69bfd6f0cf5216b6e6d8c92fc764a3`. No device GPU test or APK SHA-256 recorded.
- **CI incident:** next ledger-only [46867294275](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46867294275) failed during Gradle dependency resolution: Maven Central HTTP **429 Too Many Requests** for Kotlin dependencies. This is an upstream transient rate limit, not a reported source/test failure; avoid speculative code changes and verify next run.
- **Implemented first remaining P1 compatibility slice:** `HabitatPolicy.java` centralized capacity checks (Nursery 4, Biome 4, Sanctuary unlimited), commit `2ae7ee20003449a72a76b6fab0846352e76f6f2d`. `MainActivity.java` now offers Sanctuary screen and transfer in/out while retaining existing Codling identity, genome, care and stage; returning to Biome honors occupancy and initial evolution, commit `1995c459f03d11a59856d2598a1597b12247ac8a`. Added three JVM capacity/return tests, commit `553e9e366530f77e368054d7a07d2ab9b895a0a3`.
- **Verification pending:** new code not yet proven by CI or on-device. No artifact SHA-256/signature or physical device result; no APK release claim. Existing save schema unchanged, Faith untouched, no additional expenditure.
- **Next:** inspect GitHub Actions for the Sanctuary test commit and this ledger commit, distinguish Maven 429 from code failures, repair any actual compiler/test failures, obtain SHA-256 from verified debug APK artifact, then continue toward shared four-resident spatial biome, reliable Android GPU test, and Sanctuary/Education persistence acceptance.

## Scheduled recovery cycle — December 2, 2026, 05:02 Central

- FIRST read ordered pipeline, ledger and issue #1. Issue #1 opening body is stale. Confirmed branch `feature/foundation-genesis-20261201`.
- **VERIFIED** previous OpenGL eyes/appendages build: [Actions run 46857230456](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46857230456), job `assemble`, `completed/success`, all Android SDK, Gradle unit tests/build and artifact upload steps succeeded. This does NOT verify GPU/device rendering. Artifact SHA-256 not yet available from CI summary.
- Forge checked: four agents `available=false`; supported repository list remains only `thehiveadventures-gif/catalyst-forge`; no Kindred job queued.
- **Fixed real missing vertical slice:** Living Biome had still rendered the obsolete 2D `CreatureView` even though Codling detail rendered OpenGL. Replaced with tracked `Codling3DView` for each biome resident, commit `63f1d169617e264da760db61df63050f60fed2d0`.
- Implemented deterministic, bounded, genome-dependent wandering and alternating step offsets in `CodlingMotion.java`, commit `2f3aad37c817a06c2c3c22394c9b822e47c9be41`; connected biome-mode animation to OpenGL renderer commit `69ed3407b8f768de4b75a19505715320a02ac0ed` and enabled it in biome UI commit `a91a482cf223ebe6006b8e18288473dfd0797546`. This is animated movement within each resident's own viewport, **not** a shared 3D spatial biome.
- Added three JVM motion regression tests (bounded/reproducible movement, alternating feet, non-finite time guard), commit `3820e10faf69bfd6f0cf5216b6e6d8c92fc764a3`. Tests authored but **not yet verified** at this checkpoint.
- Latest [CI run 46867254615](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46867254615) for `3820e10faf69bfd6f0cf5216b6e6d8c92fc764a3` was pending; prior run `46867236280` also pending. No APK SHA-256 or device GPU test result; do not notify as release-ready.
- **Next:** verify latest CI and repair any compile/test failure first. Inspect and hash uploaded debug APK, confirm actual Android GL lifecycle and performance on free emulator/device if available, then build a shared spatial four-resident biome and real interaction feedback. No spending, Faith unchanged.

## Scheduled recovery cycle — December 2, 2026, 04:02 Central

- FIRST read `docs/AUTONOMOUS_PIPELINE.md`, this ledger, and issue #1; issue opening body remains stale. Inspected latest 3D anatomy source and prior CI.
- **VERIFIED** prior anatomy CI [46847175112](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46847175112): job `assemble` concluded `success`, including `Run domain unit tests and build debug APK` and `Upload debug APK`. This verifies CI build/JVM tests, **not actual GPU rendering or Galaxy S26 testing**.
- Inspected live Catalyst Forge capabilities: only `thehiveadventures-gif/catalyst-forge` supported, all four workers `available=false`. No Kindred job submitted.
- Implemented distinct visible genome-derived **3D eye and limb mesh instances**, transformed and drawn independently in the existing OpenGL ES renderer; shares current indexed body mesh and follows touch orbit/idle transforms. Commit `78ea8d078d24bb09811a1c374e136f411aaabf46` in `Codling3DView.java`. This is basic geometry, not skeletal rigging or gait animation. Eye and limb counts derive from `CodlingAnatomy` and are already covered for valid bounds by JVM anatomy tests; **new renderer behavior lacks GPU/instrumentation tests**.
- New Android Actions [46857230456](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46857230456) was **in_progress** at inspection, not yet green. No artifact digest obtained; no physical test.
- **Next:** inspect run 46857230456 and repair any failures before expanding features. Add Android GL smoke tests where free emulator capacity is verified, improve separate eye/limb primitive geometry/normals, then implement actual biome locomotion and interaction feedback. No spending, no Faith changes.

## Scheduled recovery cycle — December 2, 2026, 03:02 Central

- FIRST read authoritative pipeline, ledger, issue #1 and current 3D renderer source. Issue #1 opening body remains stale. Forge live capabilities only accept `thehiveadventures-gif/catalyst-forge`, and four registered workers all report `available=false`; no Kindred job was queued.
- **VERIFIED previous 3D CI success:** Android GitHub Actions [46836804489](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46836804489), head `c01724122a7e734a77a63b02ab66d0e5054adad5`, concluded `success`; [46836837413](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46836837413), head `8be17d32758a981853574ff3bd85851f84d1c9be`, also `success`. These verify Android compilation/JVM tests, **not GPU runtime or physical device**.
- Implemented `CodlingAnatomy.java`, genome-derived width, height, head/waist/lower-body radii and reserved eye/limb/silhouette traits: commit `b1ed3bf869c4640ba090cc9b025dc7121397ddea`.
- Wired genome-specific 3D silhouette cross-sections into OpenGL mesh: commit `232a7a99eb8f83ec6e5d87aaee910a4a24639648`.
- Added JVM anatomy determinism/range/shape tests: commit `be60dd0acfd0b5752afeb2d9c04bbedd818337a5`. Smoothed head/waist/lower transitions to avoid abrupt geometry seams: commit `d9a01817d1ae817e98e83555ca66c1e1dad8cc66`.
- CI runs [46847159134](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46847159134) and [46847175112](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46847175112) **pending** when checked. Final smoothing commit may trigger another run. No passing claim for new anatomy changes; APK artifact SHA-256 and device verification unavailable.
- **Next:** verify latest CI and repair failures first; improve anatomical geometry with separately meshed eyes/limbs and shaded normals, then add 4-resident biome movement and Android GL lifecycle/device tests. Keep $0 budget, Faith untouched, and continue hourly development without pretending Forge has an available host.

## Scheduled recovery cycle — December 2, 2026, 01:55 Central

- Read authoritative plan, ledger and issue #1; issue's opening body remains stale. Inspected Forge: repository list only `thehiveadventures-gif/catalyst-forge`, all four registered workers `available=false`; did not enqueue Kindred.
- VERIFIED full-resolution camera CI: run [46829457076](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46829457076) head `4ee4d856718488f98189d175d0bc120908b36e5e` **success**, and ledger run [46829484354](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46829484354) head `d8d1d8063cdf65a0efdeea74fb030b28448995af` **success**. Build/JVM test only; no physical camera acceptance or APK SHA-256 recorded.
- Implemented **real OpenGL ES 2.0 3D mesh renderer** in `Codling3DView.java`, commit `b48f6214a6c64ba301f1104d1fac66c8f3573538`: deterministic genome-derived width/height/color/spikes, perspective and depth testing, shaded triangles, horizontal touch orbit, bobbing and slow rotation. This is a first mesh, not a complete anatomical character system; geometry has no face/limbs/rig.
- Integrated GL views into Codling details and Living Biome, including lifecycle pause/resume, commit `c01724122a7e734a77a63b02ab66d0e5054adad5`. The previous 2D CreatureView remains unused as fallback source, not rendered.
- New Android CI [46836804489](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46836804489) for `c01724122a7e734a77a63b02ab66d0e5054adad5` **pending** at inspection; intermediate renderer-only run `46836789936` also pending. Do not claim this 3D slice passes CI or runs on Galaxy until verified.
- **Next:** inspect CI and repair any compile/build failures. Then extract/test deterministic mesh geometry, improve anatomy with eyes/limbs and distinct silhouettes, validate GL lifecycle on Android emulator/device, preserve storage and barcode workflow. Avoid paid/private runner compute; Faith unchanged.

## Scheduled recovery cycle — December 2, 2026, 01:02 Central

- Read authoritative production plan, recovery ledger and issue #1. Issue #1's opening body remains stale; latest branch and ledger are authoritative. Forge live capabilities only register `thehiveadventures-gif/catalyst-forge`; all four workers `available=false`. No Kindred job enqueued there.
- VERIFIED latest prior multi-scan CI: run [46821633102](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46821633102) for `61d9cd51f1682dce02ad1bdfa756ceda468941b7` **success**, and run [46821672166](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46821672166) for ledger commit `5d8240a60567714d6c455b22cba4c404962736d3` **success**. These confirm build/JVM CI, not on-device camera reliability.
- Implemented full-resolution camera photo acquisition via restricted FileProvider: AndroidX core dependency commit `2c11d73874efd63f9b319dd66f3c8ae8a97786bd`, private cache path XML `126e10d00ab3b5347bd4fb9cd01367e506f954c6`, provider manifest `188419b8451b5b96a3ee31ceab372fc44409d5cc`, and MainActivity capture/restore/cleanup plus bounded two-pass decode `4ee4d856718488f98189d175d0bc120908b36e5e`.
- Camera now requests an output URI instead of relying on a low-resolution intent thumbnail. Temporary images are stored in the app cache, deleted after capture processing, and a bounded inSampleSize is used for image decoding. Camera app and photo gallery still require physical device validation. No CAMERA permission added because capture delegates to the installed camera app.
- New CI run [46829457076](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46829457076) for `4ee4d856718488f98189d175d0bc120908b36e5e` was **in progress** (setup step) at inspection. Do not claim new camera slice passed; artifact digest not yet available.
- NEXT: inspect run `46829457076` and repair failures. Then add tests for camera lifecycle/URI behavior where feasible and begin actual procedural 3D renderer with orbit/animation. Preserve existing versioned saves, Faith and $0 hard limit.

## Scheduled recovery cycle — December 2, 2026, 00:02 Central

- Read authoritative plan, ledger and issue #1; issue remains stale relative to current branch. Inspected Forge capabilities and live worker registry: only Forge repository registered and all workers `available=false`. Do not enqueue Kindred jobs there.
- **VERIFIED** persistence CI: run [46814199849](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46814199849) head `dab5e02d4b851849999a7d0749bed3bb7a366325` concluded **success**; subsequent ledger commit run [46814235410](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46814235410) head `cee9840f255535f5cdb377537f5a6ce7c3e2b555` also **success**. This establishes CI verification for versioned save migration, not on-device persistence.
- Implemented `BarcodeSession.java` at `1daf1d7402d2bf3e1b3946226deda0232541910a`: validated UPC-A/EAN-13 multi-scan, stable deduplication, explicit checksum rejection.
- Added five `BarcodeSessionTest` JUnit cases at `9f3b98983933af096b7b8d896149e5df3af800f1`: repeat scan, order/leading zeroes, checksum rejection, empty input and deterministic order-independent DNA.
- Wired camera/gallery imports and manual Genesis input through the same session at `61d9cd51f1682dce02ad1bdfa756ceda468941b7`. Duplicate scans now report that no duplicate was added.
- New CI run [46821633102](https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46821633102) head `61d9cd51f1682dce02ad1bdfa756ceda468941b7` was pending when checked. **Do not claim this new slice passed** until CI concludes. No new artifact digest or device result verified.
- NEXT: inspect latest CI and fix failures. Then implement robust full-resolution camera capture (current ACTION_IMAGE_CAPTURE thumbnail may be too low resolution) and proceed to genuine procedural 3D mesh with animation. Preserve strict $0 budget, Faith unchanged, versioned save compatibility.

## Scheduled recovery cycle — December 1, 2026, 23:01 Central

- FIRST read authoritative `docs/AUTONOMOUS_PIPELINE.md`, recovery ledger and issue #1. Issue body is stale; current branch/ledger govern. Checked Forge: only `thehiveadventures-gif/catalyst-forge` registered, all workers `available=false`; no Kindred Forge job queued.
- VERIFIED scanner CI run `46806224678` head `98fb70cd02acf1e4ec5ccbd6c051016b04dcffd7` **success**, and subsequent run `46806256292` head `afae015d2dfe143d78caad3a5060be581a431f8f` **success**. These are JVM/build verification, not camera/device tests.
- Implemented versioned v2 Codling JSON snapshots in `CodlingStore.java` commit `301fba9e7c25b5942afe1b36a7233a71a8d6e2ab`; preserves UUID, genome, biome, care, mood, day and activity fields. Rejects unsupported versions, incomplete entries and duplicate IDs.
- Added five persistence JUnit tests in commit `d1d2bdfc39c3637bab983cd5f778b4c61e053587`: v2 round trip, v1 migration, duplicate rejection, unsupported version and malformed legacy rejection.
- Integrated versioned storage into `MainActivity.java` commit `dab5e02d4b851849999a7d0749bed3bb7a366325`. Legacy `codlings-v1` remains untouched as rollback; v2 writes use synchronous commit and failed decoding disables modifications rather than silently overwriting data. Note that a failed write can still leave the in-memory state changed until restart; UI shows failure warning.
- Latest Android CI run `46814199849` for head `dab5e02d4b851849999a7d0749bed3bb7a366325` was **in progress** with Gradle setup underway at inspection: https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46814199849 . No passing claim for new persistence yet; no artifact digest available for this run.
- NEXT: inspect CI `46814199849`, repair failures first. Then improve camera scan reliability and implement actual 3D geometry. No real device/emulator verified, and no additional expenditure authorized.

## Scheduled recovery cycle — December 1, 2026, 21:55 Central

- Read authoritative `docs/AUTONOMOUS_PIPELINE.md`, this ledger and issue #1; issue body is stale and this ledger remains current. Inspected Forge: no available workers, registered repository remains Forge only. No Forge job submitted for Kindred.
- VERIFIED preceding Android CI run `46805419039` (head `c8315b374d885d92b1e354e3482ef22defe7649d`) **completed successfully**, including Android SDK installation, Gradle domain unit tests, APK assembly and artifact upload: https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46805419039 . This does not prove device operation.
- Implemented camera snapshot and explicit photo-picker barcode acquisition using offline ZXing core 3.5.3, appending valid UPC-A/EAN-13 codes to multi-scan text. Dependency `1290bdff4d13498d368d32eb6df4ac608d352bc6`; UI `8a85aab1fd07ebd19ec9fde362b6fb60a31842d3`.
- Extracted testable `BarcodeDecoder.java` `bb9bd50923d055982d03fad138fbc93b40761f0b`, integrated in UI `f93f12b5f1631dbf24bac6371532a68ecc17f3df`; added rendered EAN-13 image decode and malformed-buffer JUnit tests `9252135a1945bc218fb34f1917d51c28fb19ecb3`; updated home copy `98fb70cd02acf1e4ec5ccbd6c051016b04dcffd7`.
- Latest CI run `46806224678` for head `98fb70cd02acf1e4ec5ccbd6c051016b04dcffd7` was **in progress** at inspection: https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46806224678 . Do not call new scanner tested or deliver an APK yet.
- Camera uses standard ACTION_IMAGE_CAPTURE returned thumbnail, not a continuous live scanner. No storage permission requested; gallery import uses system chooser. Some camera apps provide no thumbnail; manual input remains fallback.
- **Next:** verify newest CI, repair failures before new features, then improve scanner robustness, versioned persistence and real 3D. Obtain physical Galaxy camera/gallery validation before declaring scanner production-ready. Preserve zero-cost constraint and Faith.

## Parallel Kindred + Forge development — December 1, 2026

- Kindred daily activity is now recorded deterministically with the mood tick in `SocialSimulation.java`, commit `1e8afcbf2341b72d176a2170505512618b122faa`.
- Codling details and biome list now show latest activity and mood, commit `e989c3db48d94eae4b4e1381ff4b1ceb31f04dc6`.
- Android CI runs `46805377048` and `46805384391` were still pending at inspection. Do not claim these changes passed until runs conclude.
- Catalyst Forge added `catalyst_forge/work_modes.py` (commit `c29a06901070cd4f6f4b0100d04ab470263f1453`) and tests `tests/test_work_modes.py` (commit `0a3ecb9a9c3cb005d68177d82cd061b8ffa082d7`). These define conservative overnight and interactive policies; they are not yet wired to hosted queue or Android worker. Tests not yet executed.
- Both hourly schedules remain independent; neither should be disabled when developing the other.
- Next: confirm CI, wire mode policy to real job creation/queue with explicit host gating, implement phone worker prototype, and continue Kindred barcode acquisition.

## Persistent-worker activation work — December 1, 2026

- Inspected Forge source and live hosted worker registry. All four listed Forge workers report `available=false`; there is no verified always-on host.
- Created safe Windows worker launcher in Catalyst Forge main branch commit `40b63f1e075e6daa61c1832660ebb9779db25277`, `scripts/start-windows-worker.ps1`. It requires preexisting authenticated process environment and local Qwen model; it does not register startup or store secrets.
- Created activation/acceptance runbook in Forge main commit `0da9762cd22c662cf06c097f024a20dfbb06ccef`, `docs/WINDOWS_UNATTENDED_WORKER.md`. Actual persistent Windows activation still requires an authorized PC execution session and safe credential provision.
- Added Kindred JVM tests for simulation replay idempotency, 7-day catch-up, nursery exclusion and deterministic outcomes, commit `fb632af35caa81ada6dc6be0de3e602705a7db9a`; real JSON dependency commit `0983fdd33f11b9b15444db7ad0169bcf559001c5`.
- Latest Android CI runs `46804309142` and `46804300438` pending when checked; inspect their results and fix failures.
- **Do not claim 24/7 worker active** until actual unattended job success after authoring session. Forge currently accepts only its own repository; Kindred cannot yet be directly processed by Forge.

## Autonomous production pipeline established — December 1, 2026

- Added executable ordered backlog and coordination contract at `docs/AUTONOMOUS_PIPELINE.md`, commit `74e743554acedd388eb6fbda6de62ed7a127f670`.
- Updated existing hourly Kindred automation `Automation_c5933756025c8191b7dfafdb75dc1966` to read plan first and execute successive unblocked tasks autonomously, not just report status.
- Inspected Catalyst Forge current hosted state: persistent queue operational, but every registered worker reports `available=false`; Forge initially only supports its own repository. A truly continuous 24/7 Kindred worker is NOT verified. First operational priority is securing a safe $0 persistent worker and proving unattended job completion; scheduled GitHub-connected execution remains fallback.
- User requests waking up to meaningful functional APK, not shell builds. Preserve strict acceptance and device verification.

## On-demand autonomous development run — December 1, 2026

- User asked for continuous background development. Explained that chat cannot run indefinitely; enabled existing hourly recovery automation and invoked its run-now action. The invocation executed inline in chat, not as a verified always-on worker.
- Implemented bounded deterministic offline mood simulation in `SocialSimulation.java` (commit `0662b17a36761256eabb3fb20708d7831695b817`): up to seven daily steps for biome residents, seeded per individual/day, capped mood 0–100, persistent day marker.
- Wired simulation to app startup and mood display in `MainActivity.java` (commit `4dbf3b03ad9e202a7f0313b57e50b41d88b0f774`).
- CI runs `46803593101` and `46803600930` were pending when inspected. Do not claim passing build until confirmed.
- This is only mood progression, NOT autonomous relationships, offspring, AI conversation or full social simulation. Next: add domain tests for idempotency/bounded catch-up, then relationships and camera scan.
- Background continuity requires scheduled automation and/or an actual persistent worker. No always-on worker was verified during this run.

## Standing autonomous execution authority — December 1, 2026

The user authorizes independent sequencing, design and execution of non-monetary development decisions. Do not stop at a small checkpoint to request approval for obvious next steps. At every run: read this ledger, inspect current branch and latest CI, fix failures, choose highest-impact remaining functional milestone, implement it, run tests, record outcomes, then continue while execution capacity remains. Interrupt only for genuinely required external approval, expenditure, security-sensitive changes or device-only tests. Budget $0. Do not claim work continues between sessions except through actual scheduled automation. Do not deliver foundation-only APK as finished app.

### Recent implementation and verification

- Unit-test-gated CI passed in runs `46801894444` and `46801918670`. This is compilation and JVM unit tests, not device validation.
- Fixed nursery capacity independent of total population and newline parsing for multi-barcode entry: `5bd87e1f3601299d228111a58d12325a4f6d0543`.
- Added persistent single Primary selection UI: `eeb71ae2eb4d8b295216d66eb6f3c405371f0f71`.
- Next: inspect latest CI, implement camera barcode acquisition, population tests, persisted social simulation, and character interaction. Real 3D, voice, offspring, wallpaper remain required gaps.

## Genesis tests and multi-barcode milestone — December 1, 2026

- VERIFIED CI success for interactive Genesis commit `9c640be7be76afff56b04acd0115aaf9f8089024` (run `46801558122`) and ledger follow-up `eabaa772843a855c8aba03e916ed8dc56bb35c75` (run `46801589884`). These compile checks do not establish device functionality.
- Added JUnit genome tests in `3c0fd6b1f1ccf36093cc6911f12013144aec1a31`: checksum acceptance/rejection, scan order and duplicate invariance, genre/gender variation, bounded deterministic traits.
- Enabled JUnit dependency `fddf9f80cd185c70e621511436657d5f23321b80`.
- Updated CI to run `testDebugUnitTest` before assembling/uploading APK, commit `7dfe3d869396a589b5955959492cf247374f3c57`.
- Added comma/newline-separated multi-barcode entry and validation, commit `97bbd4196d66ffc59c4ab66946b45aeff833c888`.
- Latest CI run `46801894444` was pending/in progress at last check: https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46801894444. Do NOT claim tests passed until run verified.
- Next: check CI, fix tests/compiler errors, add camera barcode scanning, expand state invariants and simulation; test on Android device before user-ready deliverable.

## Interactive Genesis MVP implementation — December 1, 2026

- User clarified delivery criterion: do NOT hand over shell APK as functioning app; deliver only after useful core gameplay is implemented, build passes and core behavior is verified. Further features must be tracked honestly.
- Added `Genome.java` in commit `fea0cbfb8cb634b8fc1f2ae43d89717ecff46106`: normalized barcodes, UPC-A/EAN-13 checksum validation, versioned SHA-256 genome based on sorted input and genre/gender, deterministic trait extraction.
- Replaced `MainActivity.java` in commit `9c640be7be76afff56b04acd0115aaf9f8089024`: native interactive creation, persistent SharedPreferences JSON, separate UUID identities, procedurally distinct Canvas creatures, care counter, four-place nursery and biome, exactly-once evolution on first transfer, navigation.
- **Not yet implemented:** camera/photo/multi-scan input, real 3D geometry, voice, autonomous simulation, offspring, wallpaper, compatibility and advanced population storage. No device or behavioral test passed yet.
- Build triggered by commits; inspect latest GitHub Actions runs, fix compiler errors, add automated domain tests, then expand feature coverage before declaring deliverable.
- Do not call current MVP feature-complete or deliver as finished game.

## First successful APK build — December 1, 2026

- VERIFIED GitHub Actions run `46800996715` completed with conclusion `success`: https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46800996715
- VERIFIED uploaded artifact `kindred-codlings-foundation-debug`, artifact ID `15567175110`, GitHub-reported size 3907 bytes, digest `sha256:5924f104468cd657f0c71c14c170f2be71533e33963111dc55e837d7587001c3`, expiration December 9 2026 UTC.
- Composio GitHub artifact download returned `kindred-codlings-foundation-debug.zip` successfully. This is a ZIP containing the debug APK, not a direct .apk download.
- Build succeeded, artifact verified by GitHub. Device installation, launch and behavior NOT tested; first app is foundation splash/title screen only, not full Codlings functionality.
- Next: extract APK from artifact, install on Samsung Galaxy S26, validate launch; continue barcode DNA/persistence implementation. Preserve signing identity for updates.

# Kindred: Codlings recovery ledger

Canonical issue: https://github.com/thehiveadventures-gif/kindred-codlings/issues/1

Started December 1, 2026 (America/Chicago). Budget: $0 additional expenditure.
Branch: `feature/foundation-genesis-20261201`.

## CI diagnosis and repair — December 1, 2026

- Confirmed failed run `46799486243`: `android-actions/setup-android@v3` invokes sdkmanager to install obsolete package `tools`, resulting in `Warning: Failed to find package 'tools'` and exit 1. Build compilation skipped.
- Removed setup-android action; CI now resolves sdkmanager from `$ANDROID_HOME/cmdline-tools`, accepts SDK licenses and installs `platforms;android-35` and `build-tools;35.0.0`.
- Fix commit `c303863240888d2c0c2ad14b4bc3216f5196e0c4`; push run https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46800996715 was in progress at last check.
- Next: inspect outcome, identify any Gradle compile errors, fix and rerun. No APK verified yet.

## Manual check and CI repair — December 1, 2026

- Inspected run 46799242300: FAILED at Install Android SDK 35, exit 127, `sdkmanager: command not found`. Gradle provisioning passed; compiler never ran.
- Fixed workflow by restoring `android-actions/setup-android@v3` before `sdkmanager`. Commit `15175270c46df5d0ef40127bb1103556e736038e`.
- Push-triggered run: https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46799486243 — pending/in progress at last check; not yet verified successful.
- Next action: inspect latest run jobs/logs, correct any subsequent compiler/configuration failure, verify uploaded APK artifact.
- Existing hourly Kindred development automation remains the scheduled continuation mechanism.

## Chat-mode Android build checkpoint — December 1, 2026

- IMPLEMENTED minimal native Android Java foundation with separate package `com.kindred.codlings`, Gradle configuration, manifest and first title screen.
- COMMITTED GitHub Actions workflow `.github/workflows/android.yml` (commit `1b72291c6f9cef703660b26664a8ddda788fdb98`) for Java17, SDK35, Gradle8.11.1, debug APK build and seven-day artifact upload.
- DISPATCHED workflow successfully through active Composio GitHub connection.
- BUILD RUN `46798936260`: https://github.com/thehiveadventures-gif/kindred-codlings/actions/runs/46798936260 — status in_progress at last check; no passing build or downloadable APK yet verified.
- An additional push-triggered run `46798921954` was also in progress. Inspect latest run conclusion and logs before claiming success.
- Next: inspect run status, diagnose any failed step, fix and rerun; once green, retrieve artifact and verify APK package before providing installation instructions.
- No barcode scanning, DNA implementation, geometry, voice or wallpaper is implemented in this foundation commit. No device test performed.
- Development standard: requirements → implementation plan → discover connected plugins/Composio/CI capabilities → select $0 tools → commit → build/test → deliver → update ledger.

## Chat-mode checkpoint — December 1, 2026

- VERIFIED repository and canonical Issue #1, plus feature branch and existing architecture/roadmap/journal.
- COMMITTED acceptance contract at `docs/DOMAIN_ACCEPTANCE.md`, commit `876d63b3a5bf48cebda8d8ec72bee9dfa127eaf5`.
- This is a specification checkpoint only: no new Android code, passing tests or APK claimed in this Chat session.
- Next: inspect exact source tree and implement Android skeleton/domain classes against the acceptance contract, then run build/tests with an available execution worker.

## Current checkpoint

Foundation STARTED. Repository and canonical issue exist. No Codlings APK built yet.
Last verified working application commit: none. APK version/location: none.
All product requirements are designed; implementation and verification are pending.

## Faith audit

Read the actual Faith 0.7 source at `bcee4cb9207993a7effe6f85c70f0b2298fdcf0f`,
branch `feature/faith-motion-vision-neural-20261130`, including recovery documentation,
CharacterView, CompanionService, Conversation, NeuralVoice, WebGL runtime and build files.
Faith main is older. Faith's runtime/test source is `9ab640ff0fde27f7884d1c34e3d1ffb8dd5aa3c2`.
Its physical Galaxy acceptance remains open; its emulator results do not transfer to Codlings.
Faith repository, installation, signing identity and data remain untouched.

## Available tools

- GitHub connector: repository reads, files, issues, Git data, workflow results.
- Composio: authorized GitHub account `thehiveadventures-gif`; repository creation and atomic multi-file commits.
- Work: Java21, Python3, existing SDK platform35/build tools; no `/dev/kvm` observed.
- Faith private source is readable through the connector; local private clone lacks credentials.
- Public Git clone works. No spending or paid inference authorized.

## Next executable action

Commit architecture, roadmap, audit and journal. Build separate `com.kindred.codlings`
Android skeleton with durable deterministic identity; run domain checks and produce first APK.
Continue barcode import, genuinely different procedural geometry, voice, biomes and simulation.
Reference reconstruction is a separate required pipeline: do not relabel procedural geometry as image-to-3D.

## Resume protocol

1. Read this document, canonical issue and latest comments, and actual branch head.
2. Record STARTED with exact files and checks before major work.
3. Commit small checkpoints. Record SHA, built APK digest/location and actual verification results.
4. Keep designed / implemented / built / tested / device-verified distinct.
5. On interruption, record BLOCKED and the exact next command; do not erase failed results.
6. Chat mode can read/edit/commit with GitHub or Composio. Work or an available Forge worker
   executes builds; a queued job alone does not mean execution. Never rely only on chat history.
7. Never publish credentials, signing material, private tokens, financial information or user conversations.
8. Retain the Codlings signing identity for updates; never reuse Faith's key or package.

## Outstanding verification

All Codlings build/runtime/persistence/voice/barcode/photo/geometry/wallpaper checks pending.
Physical Samsung Galaxy S26 / Android17 not connected. No device testing claimed.
