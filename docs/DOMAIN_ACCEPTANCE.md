# Domain acceptance contract — Genesis and ecosystem v1

This contract defines testable behavior; it is not evidence of passing tests.

## DNA identity
- Normalize barcode inputs by removing display whitespace, retaining symbology and all significant digits including leading zeroes.
- Reject malformed checksums for supported UPC-A/EAN-13 formats, with a clearly labeled manual override when appropriate.
- Canonicalize multi-scan input by sorted (symbology, value) tuples; duplicate scans are recorded once for DNA and may be retained as scan history.
- Compute DNA seed as SHA-256 of a versioned canonical payload containing barcodes and selected gender/genre. The same payload produces identical baseline traits across app restarts.
- Product lookup metadata is optional, timestamped and separately sourced; changes must never silently rewrite an existing Codling's genome.
- Every created individual gets a unique instance ID even if another individual has the same genome. Inherited offspring use parent genomes plus an independently persisted conception seed.

## Geometry and provenance
- Persist status for reference image, multiview, reconstruction, mesh validation, rig, and Android export independently.
- An interim procedural mesh must be labeled procedural, not reconstructed from image.
- Compare silhouette/landmarks across views and reject missing major anatomy (e.g., wings, tails, horns, limb counts) when the reference specifies them.
- Preserve original references and mesh provenance; never claim generic mesh texture variants are distinct anatomy.

## Population invariants
- Each active biome has at most four residents, all compatible with that biome.
- Nursery has at most four newborns.
- Sanctuary and Education preserve identity, memories and lineage and are non-destructive.
- One and only one Primary Codling ID may be active globally, or none.
- Transferring a newborn from nursery into a compatible biome with space triggers evolution stage 1 exactly once, atomically with transfer.
- Full nursery blocks new births without deleting any character.
- Failed transfers leave source, destination and evolution stage unchanged.

## Social simulation
- Care changes interaction opportunity and mood but never guarantees friendship, partnership or reproduction.
- Relationship changes are persisted with event timestamps and reproducible random seeds.
- Offspring require an autonomous event from eligible, unrelated mature parents and a free nursery slot.
- Offspring preserve both parent IDs and a combined inheritable genome, with variation recorded.
- Offline catch-up is bounded, idempotent and cannot duplicate births when a simulation window is retried.

## Photo offerings and voice
- Photo picker is explicitly user initiated; no silent gallery access.
- A visual offering records image description, recipient, reaction, confidence, and memory association. Unsupported recognition reports uncertainty rather than fabricating identification.
- Voice-first Primary Codling retains optional accessible text fallback and quiet-mode controls.
- No hidden microphone or screen capture. Permissions use supported Android mechanisms.

## Wallpaper
- Wallpaper renders cached reusable animations, not a constantly running inference loop.
- Pause playback when not visible; retain last-good loop if daily refresh fails.
- Daily visual events derive from persisted social state and never mutate social state simply because a frame was played.

## Test requirements
1. Repeat genome test with reordered barcode scans and app restart.
2. Separate individual identity from shared genome test.
3. Full biome, full nursery and incompatible biome rejection tests.
4. Nursery transfer/evolution exactly-once test, including simulated crash and retry.
5. Sanctuary/Education roundtrip memory preservation test.
6. Primary switch uniqueness test.
7. Offline simulation idempotency and birth deduplication test.
8. Geometry provenance and missing-anatomy failure test.
9. Gallery permission and failed-recognition test.
10. Wallpaper invisible/pause and last-good fallback test.

Status: SPECIFIED; not implemented or verified by this document.
