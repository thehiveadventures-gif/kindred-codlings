# Detailed-character recovery, December 2, 2026

Production base: `e8c239e13918ecc5b1ef80eae986a55ba86cfad9`.
Independent repair branch: `repair/graphics-recovery-20261202`.
The production lease remains reserved until 23:30 UTC; no production ref or lease was overwritten.

## Reproduction and cause

Original Android run 46936095862 failed at first-frame acceptance without preserving the renderer exception. Diagnostic commit `9aec46f6b6eb2f49ad2e0c6637b6a71c792cc77e`, run **46977610063**, reproduced the same failure and retained Android logcat:

```
E KindredRenderer: Character initialization failed
E KindredRenderer: java.io.FileNotFoundException: characters/anatomy-v1.bin.gz
at com.kindred.codlings.DetailedCharacterRenderer.<init>(DetailedCharacterRenderer.java:67)
```

Both actual APKs contained expanded `assets/characters/anatomy-v1.bin` (2,034,184 bytes), with no `.gz` entry. Android asset packaging expands and renames gzip inputs, whereas the runtime expects compressed data at the original path. This occurred before shader initialization. A separate host Mesa shader compilation/link probe succeeded; it is not Android acceptance.

## Repair and gates

Use the opaque `anatomy-v1.knd` filename so the exact compressed bytes survive packaging. Runtime loading, deterministic asset builder and JVM fixture paths agree. The new APK inspection gate validates the asset and material hashes against packaged provenance and decompresses/checks the expected anatomy header in **both** APK variants. This gate failed on the diagnostic APK before repair.

Also exercise a real install-over chain from the digest-pinned signed 0.3.1 release. Persist a synthetic Nox-B171 with UUID, genome, care, memories, conversation, relationship and journal; update with `adb install -r`; assert structural equality of the complete world and retained settings. The fixture is not the owner's actual phone save.

Verification of the repair is pending. Keep original failures; inspect real Android screenshots before publication. No physical Galaxy S26/Android17 graphics acceptance is claimed.

## First repaired Android pass and visual review

Run **46978728057**, commit `b0d2088fcec8a481e8e9bcbecfc608f046fb3769`, passed every phase, including the actual signed upgrade, real shared GL, and four repeated detailed-genre captures. Both packaged-asset gates passed on the downloaded APKs.

Visual review found unlit-looking accessories. A new geometry regression failed on the existing hair cap: accessory material 4 had inward-facing triangle winding opposed to its authored outward lighting normals. Generated triangles now agree with their normals, and the identical five-test CharacterGeometry suite passes locally. Added a loose skinned tunic and distinct cloth palette to avoid painted anatomical contours. Revised Android screenshots remain required.

## Native interface and gesture evidence

Integrated source `6d0106234f16297d2dd8252e9b68cf4e3f969adc`, run **46982582978**, passed initial nine Android phases. Its first home screenshot was blank despite the draw-side flag. Stronger composited-pixel acceptance at `d0d06abe9972bf8fc756bbdcf282eafe3b085063`, run **46983977560**, captured and verified the visible home habitat. The same run failed the newly injected orbit/pinch regression: care advanced when a moving/multiple-pointer gesture ended near its starting coordinate. The repair tracks movement and pointer history, preserving only genuine single taps for selection. Identical Android regression awaits rerun. No null-parent crash was observed or claimed.
