# Architecture

## Application boundary

Separate Android package `com.kindred.codlings`, minimum API31, target35 initially.
Native Android host owns permissions, speech, image import, storage, overlay and wallpaper.
The domain engine owns versioned DNA, immutable origins, identity, memory, population and social rules.
Rendering receives snapshots; it cannot force relationships or mutate lineage.

## Reuse plan

Adapt Faith's native-host/renderer separation, guarded asynchronous conversation epochs,
explicit speech lifecycle, safe overlay permission/bounds, foreground lifecycle and renderer recovery.
Reuse inspected geometry validation utilities with provenance. Keep character assets original to Codlings.
Avoid carrying Faith-specific personality, user data or signing material into this repository.
System TextToSpeech/SpeechRecognizer provide zero-cost voices/input first; neural assets remain an optional later module.
Free compatible model endpoints are optional and must be configured explicitly; no paid default.

## State and determinism

Versioned JSON in app-private storage using atomic replacement and last-good backup.
Canonical sorted barcode sources feed SHA256 DNA v1. Metadata is separately sourced/timestamped,
does not silently alter an existing identity. Same DNA plus creation preferences reproduces traits.
Codex records IDs, origins, gender/genre, anatomy, voice, personality, memories, points,
relationships, lineage, evolution, compatibility and location. Export/import is user initiated.
Primary is a single ID, never duplicate boolean flags. State migrations are explicit.

## Production pipeline

DNA → description → multiview references → reconstructed mesh → geometry/silhouette validation
→ rig → animations → Android asset. Every stage has a status, hashes, inputs and errors.
Procedural geometry supplies a usable interim character with differing anatomy; it does not
complete the required image reconstruction stage. Missing workers/models remain visible in the job record.

## Ecosystem

Five initial biomes, capacity4 each; nursery4; unbounded non-destructive Sanctuary/Education.
One simulated daily window at a time with bounded catch-up, persistent clock and deterministic pair events.
Offspring require independent eligible positive relationships, mature unrelated parents and free nursery space.
Moving nursery children into a compatible active biome triggers evolution1. Care influences probabilities.

## Wallpaper

Android WallpaperService displays a cached daily selection of reusable frames, decoupled from simulation.
Pause when invisible, bound frame rate and memory, retain last-good frames, no continuous inference.
Initial rendering quality/performance must be measured before claiming battery readiness.

## Privacy

Local operation by default. Product lookup sends only barcode after an explicit action.
An explicitly configured model endpoint receives the selected character's bounded context and user input.
No automatic screenshot capture or hidden microphone activation. Standard Android permission screens only.
