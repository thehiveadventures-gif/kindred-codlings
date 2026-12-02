# Kindred: Codlings — autonomous production pipeline

Status: EXECUTION PLAN, not proof of a running 24/7 worker.
Budget: **$0 additional expenditure**. Canonical branch: `feature/foundation-genesis-20261201`.
User's standing instruction: execute all ordinary development decisions autonomously, in sequence; interrupt only for indispensable approval, financial risk, authentication, or physical device action. Preserve Faith.

## Definition of success

A downloadable Android APK that launches and offers a coherent playable experience on the Galaxy S26: scan or import barcodes, generate distinct persistent Codlings, inspect 3D bodies, interact with them, nurture them in populated biomes, observe time-based autonomous behavior, designate a voice-capable Primary, and use a working living-biome presentation. Clearly label any unfinished advanced feature. A CI success alone is not user acceptance.

## Coordination architecture

1. **Planner / orchestrator:** the hourly Kindred recovery automation reads this plan, current source, CI and recovery ledger. It chooses and executes the next unblocked task without asking for permission. The planner is not itself an always-on process.
2. **Durable source of truth:** GitHub issue #1, this plan, `docs/RECOVERY_LEDGER.md`, commits, branches, test reports and artifact digests. Never depend on conversation history alone.
3. **Code executor:** GitHub-connected coding agent and, when verified, Catalyst Forge offline worker. Forge currently supports only the registered Forge repository and bounded edits to existing files; do not assume it can build Kindred.
4. **CI/build executor:** GitHub Actions `.github/workflows/android.yml`, JDK 17, Android SDK 35, JUnit and debug APK artifact. CI must remain $0-safe; do not enable private hosted runners with unverified hard spending stop.
5. **Verification:** unit tests, instrumented/emulator tests if an authorized Android device/emulator is available, APK package/signature inspection, and a physical Galaxy acceptance pass.
6. **Release and reporting:** publish candidate APK with exact digest, version, signing identity, changelog, known limitations; notify user only for installable meaningful milestone or true blocker.

## Execution rules

- Before mutating the branch, read `docs/ACTIVE_EXECUTION.json` if present. While an unexpired interactive execution lease exists, perform read-only CI/worker checks and leave the branch available to that execution. The hourly schedule stays enabled. An expired lease never blocks recovery. This prevents one run overwriting another run's pending edits.

- On every invocation: inspect the latest branch and ledger; inspect the most recent CI run, logs and artifacts; fix red builds before new features.
- Select the first **unblocked** item below. Implement a complete vertical slice, including tests and UI, in an isolated commit/branch where possible.
- After each commit: run or await CI; diagnose and repair failures with bounded attempts; record SHA, run ID, pass/fail and precise next action. If a job cannot finish, persist its state and choose another independent task.
- Preserve identity, memories and schema migrations. Do not silently wipe user data or reuse Faith signing/package.
- Never represent a 2D procedural illustration as a reconstructed 3D mesh, scripted moods as AI conversations, or a queue entry as a running worker.
- Keep credentials private; do not buy API credits or incur hosting charges.
- Repeat until acceptance criteria are met; don't stop merely because a commit succeeded. Scheduled runs resume where the ledger says to.

## Current production checkpoint — December 2, 2026

The integrated living-world application is implemented at `d896e5c34bc9185278c505edd429ff21b3122ff7`. GitHub run **46930030980** passed its JVM/build and KVM Android emulator checks, including actual shared GL rendering, lifecycle/restart, overlay Close and wallpaper preview/pause. Subsequent release/media checks are in active verification; use the latest ledger and Actions result rather than assuming a later commit is green. A stable-key 0.2 playable APK has already been delivered.

The historical P1–P4 items below now exist in code. Their unchecked boxes are not evidence that the features are missing. Reference-image reconstruction is optional research and must not be confused with the implemented procedural 3D system.

Next work is to finish the verified non-debuggable release APK, exact digest/package/signature record and prerelease delivery; then complete **physical Galaxy S26 / Android17 acceptance and phone-specific repairs**. Before any subsequent app release, increase both version code and version name, retain the existing signer, and verify save migration. The publish script derives its alpha tag and filenames from the recorded version; it never overwrites a release.

Android speech/AICore model availability, real Samsung camera/picker behavior and battery/frame-rate acceptance require the handset. All ordinary independent implementation is authorized. Keep the hourly recovery schedule enabled and preserve the source; do not call the app complete while physical acceptance is open. The absence of a persistent Forge host does not block GitHub Actions development and does not justify claiming an always-on worker.

## Ordered implementation backlog

### P0 — operational unattended pipeline
- [ ] Verify latest CI after social simulation changes and fix any failures.
- [ ] Add automated tests for bounded offline simulation and replay idempotency.
- [ ] Inspect Forge live queue/worker heartbeats and capability constraints.
- [ ] Obtain an **actual authorized, non-billable persistent host** for Forge worker, or use hourly ChatGPT + Actions as fallback. Prove unattended execution by a queued job completed after the initiating chat closes.
- [ ] Register Kindred repository and Android test suite with Forge only after supported repo registration and sandboxing are implemented; otherwise keep GitHub-connected execution as fallback.
- [ ] Build a status report recording last commit, last green CI, queued/running job, next backlog item and blockers.

### P1 — barcode genesis and persistence
- [ ] Camera barcode scanning using supported Android camera permissions and offline decoding (UPC-A/EAN-13); keep manual entry.
- [ ] Photo/gallery import with explicit user selection and barcode decoding.
- [ ] Multi-scan session: symbology-preserving canonicalization, deduplication and checksum errors.
- [ ] Durable versioned storage/migration for individuals, genomes, biome assignment, care and identity; restart tests.
- [ ] Nursery/biome compatibility, capacity, Sanctuary/Education round-trip, Primary uniqueness and crash-safe first evolution tests.

### P2 — characters and presentation
- [ ] Distinct **actual 3D** procedural geometry with multiple silhouettes/anatomy, camera orbit and idle animation; persist anatomy parameters from genome.
- [ ] Biome renderer with four residents, locomotion/idle behavior and interaction feedback.
- [ ] Optional reference-to-3D reconstruction pipeline, provenance tracking, rig validation; do not block useful procedural 3D on this research.

### P3 — autonomous life
- [ ] Individual personality, interests, mood, needs and long-term memory.
- [ ] Deterministic bounded offline simulation, relationship events and reproducible seeds.
- [ ] Autonomous compatible partnerships, unrelated parent eligibility, inherited offspring, nursery birth-blocking and replay-safe deduplication.
- [ ] Time-based biome activity and event journal with visible explanation of creature actions.

### P4 — companion integration
- [ ] Primary Codling voice-first conversation with optional text fallback, consentful microphone handling, quiet mode and graceful offline/unavailable behavior.
- [ ] Photo offerings with explicit picker and honest confidence/recognition status.
- [ ] Overlay companion and accessibility/permission walkthrough, reusing Faith techniques without modifying Faith.
- [ ] Cached living wallpaper, visibility pause and last-good animation fallback.

### P5 — release
- [ ] Automated JVM tests, Android UI/instrumented tests where possible, performance and crash checks.
- [ ] Preserve stable signing key for updates; document debug vs production signing.
- [ ] Build and inspect release candidate APK, record SHA-256 and exact download artifact.
- [ ] Physical Galaxy S26 installation, camera, persistence, audio and battery tests; request user help only for steps requiring device interaction.
- [ ] Fix critical issues, publish functional APK, update recovery ledger and continue subsequent enhancements.

## Operational reality at plan creation

Forge hosted queue works; its reported registered workers have `available=false`, and it initially only accepts `thehiveadventures-gif/catalyst-forge` as a job repository. A queued job does not imply running compute. The hourly Kindred automation is enabled. CI has previously passed for the initial interactive application. SocialSimulation was recently committed but its newest CI was not yet confirmed at plan creation.

## Overnight wake-up contract

If unattended compute is available, process tasks sequentially with checkpointing and bounded retries. If no persistent host exists, the scheduled planner should still advance tasks during each run and report accurately. Never promise an overnight finished APK without verified execution capacity and completed acceptance tests.
