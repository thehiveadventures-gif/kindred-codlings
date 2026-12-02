# Kindred 0.3.1 — Living World Alpha

An integrated playable candidate for Android. **Physical Galaxy S26 / Android 17 acceptance remains open.** This is a prerelease, not a declaration that every device criterion has passed.

## Implemented experience

- Photo-camera, selected-gallery and manual UPC-A/EAN-13 Genesis; deterministic multiple-barcode DNA, checksum validation, deduplication and all twelve genre options.
- Distinct procedural 3D anatomy, faces, appendages, materials/patterns, jointed gestures, walking, resting, sleeping and visible evolution.
- One shared 3D biome with four independent residents, touch selection, orbit/pinch controls, environmental objects and genre theme families.
- Persistent temperament, needs, interests, preferences, mood, memories and activity journals; experience can alter personality traits.
- Autonomous relationships and eligible partnerships, inherited offspring, ancestry restrictions, persistent family history and capacity-blocked pending births. Offline catch-up is bounded to seven days and replay-safe.
- Exactly one persistent Primary, Android speech input/output, text fallback, microphone/voice/quiet controls and saved conversational memories.
- Optional real on-device language-model conversation and image description through Android AICore / ML Kit, **only when the device reports availability**. Explicit model download controls. No API key or paid service is required. The emulator does not include AICore.
- Optional user-owned private-LAN language model. Public/paid endpoints and redirects are rejected. With no supported model, clearly labeled local personality dialogue remains usable; preset dialogue is never called an LLM.
- Explicitly selected photo offerings. A user-confirmed description drives the reaction. Optional on-device suggestions are labeled and editable; unavailable recognition falls back to a manual description. Photos stay private on the phone.
- Optional animated, draggable Primary overlay with accessible Talk/Close controls and a stoppable foreground notification. No background microphone. Optional Accessibility text observation requires both Android approval and the in-app toggle; no screenshots or screen control.
- Optional real EGL living wallpaper, visible-only animation, battery-saver pacing, bounded-size last-good cache and renderer recovery.
- Home, Genesis, collection, profiles, Nursery, shared biome, Sanctuary, evolution history, family/relationships, journal, conversation, settings/privacy, tutorial and manual backup export/import.

## Save and update compatibility

The delivered candidate is a non-debuggable release APK. Instrumentation is run against that exact release APK using the same dedicated signing identity. Package `com.kindred.codlings`; version code **4**, version name **0.3.1-living-world-alpha**. Installs over stable-key 0.2.0 or 0.3.0 without uninstalling. The 0.3.1 patch keeps Send above the software keyboard and makes room for text conversation by hiding the 3D preview while typing. The install-over emulator test preserved an individual created and cared for through the 0.2 UI, including UUID, genome, care and first evolution. Legacy v1/v2 preferences remain untouched; the new v3 world uses Android AtomicFile and publishes mutations only after the candidate has been written.

The signing certificate SHA-256 is `8f2a081495846994dff972991e488c79b90d44a9694cb7577097e46856c107b5`. The private signing bundle is stored as a private repository Actions secret, never in source or artifacts. Old 0.1 runner-created APKs had ephemeral keys; compatibility with those artifacts is not guaranteed. **Do not uninstall or clear data to resolve a signing conflict.**

## Verification boundaries

JVM regression tests exercise deterministic DNA, scanning/rotation, schema migration, transactional failures, capacities, evolution, bounded simulation/replay, relationships, inheritance, kinship, blocked births, conversation and spatial motion. Android instrumentation separately exercises actual storage, process restart, activity recreation and OpenGL surfaces. Each build emits an APK digest/package/signature record; archive digests are distinct from APK digests.

Current local device evidence lives in `docs/evidence/2026-12-02/`. The local Android 15 / API 35 emulator uses software graphics and CPU emulation; it is not a Galaxy S26 and cannot establish Samsung camera, speech-service, AICore, Accessibility or battery behavior. A transient Quickstep launcher ANR was observed in that software-emulation environment and must not be presented as clean device performance evidence.

## Physical acceptance still required

1. Install over 0.2 if present; create/scan a Codling, restart the app and confirm its identity and care persist.
2. Populate the biome and verify appearance, gestures, touch selection, rotation and comfortable frame rate on the actual phone.
3. Try Samsung camera capture and selected-gallery import, voice recognition/output and quiet/microphone controls.
4. Check on-device AI availability; model support and model downloads depend on Android AICore and the device. Confirm conversation quality when available.
5. Enable the optional overlay through Android permission controls; drag it, open Talk and Close it. If desired, separately approve accessible-text observation.
6. Preview/apply the living wallpaper, hide/show it and observe stability and battery behavior.
7. Export a private backup, install a subsequent same-key update and confirm there is no data loss.

Relationships and births are autonomous time-based simulation, not generated language-model decisions. The procedural models are not image-to-3D reconstructions. Cosmetic refinement and phone-specific repairs remain eligible work after this checkpoint. Faith Screenlife has not been modified. Additional expenditure: **$0**.
