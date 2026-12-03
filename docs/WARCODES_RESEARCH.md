# Warcodes reference investigation — December 2, 2026

## Owner direction

The owner tested 0.5.0: improved graphics, but below the required quality. Warcodes is the reference for detailed fantasy characters and illustrated worlds where buildings open functions. The owner expressly approved detailed character illustrations **alongside real 3D companions**. Increasing triangle counts alone is not art acceptance.

## Evidence

| Finding | Source | Boundary / application |
| --- | --- | --- |
| AI-assisted world/UI art, refined through hands-on art direction. | [NeoPangea's project case study](https://www.neopangea.com/portfolio/warcodes/warcodes-armed-with-ai.html), accessed December 2. It identifies ChatGPT, Adobe Generative Fill/Firefly and Scenario in producing visual material subsequently composed/refined by the team. | Primary production account for maps/UI, **not** disclosure of the private monster model. Produce original illustrated environments and deliberate compositions. |
| Unity/C# systems development contributed to Warcodes. | [Luna Wolf Studios' project account](https://lunawolfstudios.com/services/unity-development/) identifies Warcodes achievements, progression and reusable C# systems work for Emergent Worlds. | Primary engineering account. Exact engine version/render pipeline is unverified. Do not discard Kindred's working Android systems merely to change engines. |
| Official descriptions advertise product-inspired AI creature creation. | [Google Play](https://play.google.com/store/apps/details?id=com.cozyorchards.warcodes), [developer App Store listing](https://apps.apple.com/us/app/warcodes-ai-rpg-game/id6670556885). | Feature claims, not an architecture specification. Provider, weights, private prompts, training data and API contracts remain unknown. |
| Detailed character paintings, broad creature variety and building navigation. | Owner screenshots. | Direct visual observation. Static images do not prove rigged realtime 3D. Preserve Kindred's real animated models and label illustrations accurately. |
| Public landing-page bundle contains React/Vite markers. | Public `warcodes.app` HTML and its referenced JS, inspected without authentication. | Website observation only; does not identify the Android renderer or private backend. No bundle/art is vendored. |
| Product metadata and equipped items may influence generation. | Community guides and developer discussion search results. | Research leads, not verified backend implementation. |

## Applied original artwork and working navigation

The original 1024×1536 `assets/world/kindred-valley-v1.png` is packaged offline with prompt/provenance/SHA-256. Native accessible buttons map to its six buildings using normalized image coordinates. Ambient motes honor Reduced Motion; one shared bitmap avoids per-building GL contexts.

| Building | Destination |
| --- | --- |
| Glasshouse / egg lights | Existing four-place Nursery and 3D residents |
| Crystal pavilion | Existing camera/gallery/manual/multiple-barcode Genesis |
| Ancient tree portal | Shared real 3D Living Biome |
| Book archive | Collection / Field Guide; Journal also in compact HUD |
| Companion Hearth | Primary text/voice conversation |
| Hill observatory | Sanctuary |
| Primary dock | Real 3D companion habitat and quick care |

Interior headers use corresponding original building artwork. The valley is **2D scenery**; headers alone do not finish interior redesign. Nursery/biome geometry still needs a substantial art pass.

`assets/portraits/nox-b171-study-v1.png` is an original detailed Nox study made from the owner's Kindred screenshot: green skin, golden horns, dark hair, violet garments, dark armor and tail. Full artwork is available in Field Guide → Illustrated art studies. A matching named Nox profile/collection card also shows it alongside 3D. The full owner UUID/genome was not supplied: matching uses the displayed name, Fantasy genre and genome prefix B171 and is explicitly a **study**, without changing any saved state. It is not a claim of exact full-genome matching or automatic unique portraits for every barcode. Other Codlings retain their actual 3D views. The screenshot/UI itself and Warcodes art are not shipped.

## Next production steps

1. Actual Android building touches, artwork pixels, portrait view, accessibility, reduced motion and stable-key signed update tests; inspect screenshots before release.
2. Full game interiors: four-place Nursery, skippable/reduced-motion Genesis reveal, illustrated field guide/journal and companion conversation. A painted header is not completion.
3. Repeatable original character pipeline: saved genome → versioned art brief → reviewed illustration → topology/UV/materials → rig/weights → animation → Android import/render checks. Preserve identity/history independently of asset revisions; never market a fixed portrait bank as per-barcode generation.
4. Raise actual 3D anatomy, faces, clothing, materials, silhouettes, lighting and movement across genres to the owner's reference. Nox's illustration sets a useful material/detail target; it does not replace the model.
5. Free runtime image/image-to-3D inference has **not** been verified. Built-in image generation supplies development art without invoking a paid external API, but does not establish a free per-player backend. Paid providers from a case study are not authorized by the zero-dollar budget.

No claim of recovered proprietary source, private model knowledge, finished character quality or physical Android17 acceptance is made. Continue autonomous implementation from real evidence.

## Zero-cost generation follow-up (not installed in this APK)

[stable-diffusion.cpp's primary Android build guide](https://github.com/leejet/stable-diffusion.cpp/blob/master/docs/build.md) documents an Android NDK/OpenCL path for Adreno GPUs. It is a credible experiment for local illustrations, not proof of acceptable speed, memory use or compatibility on this S26. Model weights have their own licenses and downloads; do not silently bundle unreviewed weights or promise Warcodes-quality output from an untested local model.

[Microsoft TRELLIS](https://github.com/microsoft/TRELLIS/blob/main/README.md) describes image-to-3D generation with a Linux/CUDA setup and at least 16 GB GPU memory; [TRELLIS.2](https://github.com/microsoft/TRELLIS.2) raises the documented requirement to 24 GB and supports PBR material output. Their code/model licenses do not automatically cover all separately licensed dependencies. Neither was run here. This Work environment has Blender and a C++ compiler, but no detected NVIDIA tool, Torch/CUDA runtime, CMake or Ninja. Public standard Actions and an unavailable Forge worker are not verified GPU capacity. No GPU rental, paid provider or service subscription was used.

Next unblocked experiment: pin and audit a suitable locally runnable image model/runtime, prove one complete illustration with measured memory/time and inspect its quality, then add a user-controlled optional art-generation path with cancel/fallback and identity-preserving asset storage. In parallel, Blender can validate/prepare original meshes and rigs without claiming an unavailable neural reconstruction stage is operating.
