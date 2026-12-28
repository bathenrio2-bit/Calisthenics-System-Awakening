# Android integration decision — Unreal ASIS

## Decision

Use Epic's Android Single Instance Service (ASIS) as the preferred integration path to keep Awakening's existing Kotlin / Jetpack Compose application as the owner of the user interface and embed Unreal-rendered combat into a native Android surface.

This is a target architecture, not an implemented integration. Keep the existing Filament combat screen operational until the ASIS proof of concept passes on the target phone.

## Why ASIS fits this application

Epic documents ASIS as a way to run Unreal Engine in a long-lived Android service while a separate native Android client supplies and sizes the rendering surface. The client can continue to own its native Android UI. This matches the current Compose host better than replacing the entire app entry point with Unreal's full-screen GameActivity.

## Required deployment shape

The expected Android delivery has two cooperating packages:

1. **Awakening native client APK** — existing application ID `com.awakening.calisthenics`; owns Compose navigation, training, profile, player saves, XP, discipline, rewards, settings, and the combat screen container/surface.
2. **Awakening Unreal service APK** — a separate Unreal Android package; owns the Unreal runtime, combat world, player/boss rendering, animation, effects, camera, and audio.

The client binds to the Unreal service, attaches a supported Android surface, sends versioned encounter data, receives runtime/encounter events, and releases the surface/service connection safely. Exact binding, surface, and client APIs must follow the ASIS plugin's version-matched sample/API rather than a guessed custom interface.

## Engine and toolchain gate

Epic's UE 5.9 ASIS overview states that ASIS requires a source build of Unreal Engine 5.8 or later, because the plugin modifies Android engine runtime and Java GameActivity integration. The plugin is not assumed to exist in a standard prebuilt Launcher engine installation.

Before writing production client binding code, establish:
- access to the matching Unreal Engine source and ASIS plugin under Epic's licensing/access conditions;
- a source-built engine version compatible with this project's `EngineAssociation`;
- the ASIS sample/template and its exact Android client library/API;
- Turnkey-provisioned Android SDK, NDK, and JDK versions matching that engine;
- a repeatable service-APK and native-client-APK build path.

Do not invent ASIS class names, manifest declarations, AIDL contracts, or Gradle artifacts. Derive them from the exact plugin source/sample once available.

## Lifecycle and failure behavior

- If ASIS is unavailable, fails to bind, or cannot create its render surface, return to the existing Filament combat screen.
- Releasing the combat screen must detach/release the surface and client connection; it must not delete Kotlin progression.
- Activity recreation, service death, process death, or device rotation must never be interpreted as a victory.
- A reconnect must not replay an already accepted terminal result.
- Kotlin remains authoritative for all progression and rewards.
- The Unreal service must not independently grant XP or mutate native app saves.

## Proof-of-concept acceptance checklist

- [ ] Build the Unreal ASIS service package with the source-built engine.
- [ ] Build the existing native Kotlin client without changing its application identity or save format.
- [ ] Bind/unbind reliably and attach/detach a surface.
- [ ] Render a minimal Unreal test scene inside a Compose combat container.
- [ ] Verify touch controls, pause/resume, background/foreground, rotation, and service death handling.
- [ ] Measure startup latency, memory, thermal behavior, battery use, and Vulkan/fallback compatibility on the actual phone.
- [ ] Exercise protocol v1 start, event, and terminal-result messages.
- [ ] Keep Filament fallback until every acceptance item passes.

## Important limitations

ASIS is not a simple Gradle dependency and does not make the normal Android GitHub Actions workflow capable of compiling Unreal. A successful Gradle APK build only validates the native client. Unreal service packaging requires the matching Unreal source build and Android toolchain. Do not report the ASIS integration as working until both packages run together on a real device.
