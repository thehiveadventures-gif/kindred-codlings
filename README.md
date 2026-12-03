# Kindred: Codlings

**Born from a code. Raised by you.** An Android barcode companion ecosystem, developed with $0 additional expenditure.

The **0.7.0 Illustrated Companions Alpha** candidate makes detailed paintings the active presentation across the companion, Nursery, Biome, conversation, overlay and wallpaper. Barcode DNA supplies a versioned art brief and seed for a connected **free on-phone Nightmare Mobile artist**, plus persistent personality, care, player bonds, autonomous Codling relationships and inherited offspring. Existing Nox art is bundled; other paintings require phone artist setup or an imported picture. The 3D infrastructure is retained for later, outside active gameplay. Check the recovery ledger for the last actually published version and evidence.

- [Release candidate and phone acceptance](docs/RELEASE_CANDIDATE.md)
- [Current recovery ledger](docs/RECOVERY_LEDGER.md)
- [Ordered execution plan](docs/AUTONOMOUS_PIPELINE.md)
- [Android verification evidence](docs/evidence/2026-12-02)
- [Published APKs](https://github.com/thehiveadventures-gif/kindred-codlings/releases)

## Run and build

Use JDK 17, Gradle 8.11.1 and Android SDK/platform/build-tools 35. Run:

```sh
gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest
```

For install-over builds, supply the existing private `KINDRED_KEYSTORE` path and `KINDRED_KEY_PASSWORD`. CI reads `KINDRED_SIGNING_BUNDLE` from repository Actions secrets and refuses to create an ephemeral CI signer. Never commit or regenerate the established signing key. Contributor debug APKs without that key are not compatible update artifacts.

The delivered APK uses the non-debuggable release variant; the same signed release APK is used for cloud Android acceptance. The public-only Actions pipeline builds and verifies the package, signature, APK digest and JVM reports. Manual dispatch can also run Android emulator acceptance and then publish a prerelease. Private-repository hosted jobs are gated off. No paid runners, API credits or subscription services are enabled.

## How the application is organized

`WorldRepository` owns one transactional AtomicFile world shared by activities, overlay and wallpaper. `WorldState`, `CodlingLife`, `LifeSimulation` and `FamilyLife` implement identity, care, bounded simulation, kinship and births. `IllustratedPainter`/`IllustratedSceneView` share the active 2D presentation. `PortraitStore` saves paintings independently and atomically; `CodlingArtBrief` and `PortraitGenerator` connect barcode identity to the user-configured local artist. The prior `SceneRenderer`/`SceneView` and character assets remain parked. `ConversationActivity` coordinates Android speech, optional AICore inference and private-LAN inference with an honest local-dialogue fallback. Photos remain private and user-selected.

A v3 world imports existing v1/v2 preferences while retaining the original saves. Backup import merges identities rather than replacing an existing individual. Birth event IDs, pending births and daily replay markers are written atomically with all effects.

## Conversation and privacy

Default personality dialogue is rule-based and explicitly labeled. Real language-model inference is optional: Android AICore/ML Kit when supported, or a free model the user already runs on a private numeric LAN address. Availability is checked, model downloads are explicit, and an unavailable model never prevents basic use. The app requires no paid model API key. Android voice capabilities depend on installed speech services.

Overlay and accessible-screen-text observation each require user-controlled Android approval. There is no background microphone, screenshot capture or screen control. Wallpaper frames do not run inference or advance the simulation. Backups contain private memories and should remain private.

## Verification limits

JVM tests are domain evidence. Emulator rendering and lifecycle checks are separate evidence. Neither establishes physical GPU, camera, speech, AICore or battery behavior on a Galaxy S26. The local art API protocol fixture does not prove actual neural inference, portrait quality or render latency; these require Nightmare setup and a real installed image model on the phone. See the recovery ledger for exact commits and completed versus pending checks.

## Main dependencies

ZXing Core (Apache 2.0), AndroidX Core (Apache 2.0), JUnit (EPL 1.0 for tests), Android SDK and optional [ML Kit GenAI Prompt](https://developers.google.com/ml-kit/genai/prompt/android/get-started). No Faith source, credentials, signing key or user data are bundled or modified.
