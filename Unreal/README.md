# Awakening — Unreal Engine 5 migration

## Objective

Replace the Filament/SceneView combat renderer with a dedicated Unreal Engine 5 mobile 3D combat runtime, while preserving the existing Kotlin/Jetpack Compose application and all gameplay/progression data.

This migration is deliberately additive. The current Android combat implementation remains the fallback until the Unreal Android package is built, installed, and validated.

## Current repository facts

- Android host: Kotlin, Jetpack Compose, application ID `com.awakening.calisthenics`.
- Existing combat renderer: Filament through SceneView in `BattleCinematic.kt`.
- Existing Android build: Gradle / GitHub Actions workflow `.github/workflows/android.yml`.
- Existing content pipeline generates and validates 144 deity GLB assets and deity-specific combat abilities.
- No Unreal project or Unreal Engine build toolchain is currently present in this repository.

## Target architecture

1. **Android host (Kotlin):** retains training, schedules, profile, XP, discipline, rewards, offline persistence, settings, and navigation.
2. **Unreal ASIS service runtime:** renders the 3D arena, player and boss presentation, animation, camera, lighting, VFX, and audio into a surface supplied by the native Android client.
3. **Native Android client:** the existing Compose app owns the interface and binds to the separate Unreal service package using Epic's Android Single Instance Service (ASIS) integration.
4. **Stable combat bridge:** exchanges versioned, data-only messages. Kotlin remains authoritative for progression and saved player state; Unreal reports combat events and receives the result of validated actions.
5. **Content pipeline:** reuses the existing 144-deity manifest and GLB source assets where compatible, with Unreal-specific import, material, rig, LOD, texture, and platform optimization steps.
6. **Fallback:** Filament remains available until Unreal integration passes functional and device tests.

The ASIS integration path and its source-engine requirements are recorded in [Android/ASIS-INTEGRATION.md](Android/ASIS-INTEGRATION.md).

## Mobile rendering policy

- Start with Unreal's Android mobile renderer and Vulkan where supported, with a compatible fallback path where required.
- Use scalable quality tiers, dynamic resolution where appropriate, texture/mesh LODs, compressed mobile textures, and controlled effects budgets.
- Do not make Nanite or Lumen prerequisites for Android gameplay. Their availability and cost depend on renderer, engine version, and device; visual quality must come from a mobile-ready art/rendering pipeline.
- Preserve the dark-fantasy visual direction, detailed silhouettes, readable boss telegraphs, responsive joystick, and action controls.

## Build and delivery constraints

The existing GitHub Actions workflow only installs JDK/Android SDK and runs Gradle. It cannot compile an Unreal project as currently configured. The selected ASIS route additionally requires a source-built Unreal Engine 5.8+ and the ASIS plugin, plus a separate Unreal service APK and native client APK. Unreal packaging uses Unreal Build Tool / Automation Tool and the matching Android SDK/NDK/JDK versions. The CI design must therefore be validated separately before it is made a required release path.

No Unreal APK will be described as buildable until an actual Unreal Android package has been produced and tested. Avoid checking in generated engine binaries, DerivedDataCache, intermediate build products, or proprietary engine distributions.

## Migration phases

- [ ] A. Record architecture and protect the working Android fallback.
- [ ] B. Establish a source-built Unreal Engine 5.8+ toolchain with ASIS and prove a minimal Unreal service package.
- [ ] C. Prove the existing Kotlin Compose app can bind to the ASIS service and display a minimal Unreal scene in a native surface.
- [ ] D. Build the combat vertical slice: arena, controllable hero, camera, touch controls, one boss, one complete encounter.
- [ ] E. Define and test the Kotlin ↔ Unreal combat bridge and preserve authoritative progression.
- [ ] F. Import and validate the existing 144-deity content, boss-specific abilities, arenas, and audio/lore data.
- [ ] G. Profile on the target phone, tune scalable quality tiers, battery/thermal behavior, memory, and load times.
- [ ] H. Run parity checks, switch combat entry point, and only then retire Filament if the Unreal path is stable.

## Non-negotiable preservation requirements

Do not remove or reset:
- the 12 mythologies and 144 individually identified deities/bosses;
- the four player classes and their skill trees;
- mythology towers and their floor/deity mapping;
- boss reactions, unique abilities, lore, and soundtrack mappings;
- training, XP, discipline, rewards, attendance, and local save data.

## First implementation gate

Before large-scale asset migration, prove all of the following with a small Unreal sample:
- Unreal project opens and builds with the selected engine version;
- Android package is produced through a documented, repeatable pipeline;
- package launches on a real Android device;
- touch input, Vulkan/fallback renderer, audio, and memory behavior are acceptable.

Only after this gate should the project invest in the full combat port.

## Implemented bridge foundation

The first C++ runtime service is `UAwakeningEncounterSubsystem`, a Game Instance Subsystem. It parses protocol-v1 JSON envelopes, bounds message size, checks the protocol version and required fields, validates the four existing player classes (including the app's localized labels), matches a terminal result to the active encounter and boss, and rejects repeated message IDs or a second terminal result.

This is the validation/state layer only. It does not yet open a native Android channel, launch an Unreal level, award XP, or prove that Unreal can be compiled or packaged. Kotlin remains the sole authority for saved progression and rewards.

## Native client protocol models

The Android host now has `CombatBridgeProtocol.kt`, which maps the four existing localized class labels to stable wire IDs, validates a start-request snapshot, serializes a protocol-v1 `StartEncounter` envelope, and parses a bounded-shape `EncounterFinished` result. Unit tests cover class mapping and invalid start data.

These models are transport-neutral. They are not yet connected to ASIS, do not read or mutate player saves by themselves, and do not grant rewards. The native Kotlin progression layer must still validate every result against its own active encounter before applying existing reward logic.
