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

## Verified Epic client-library API surface (UE 5.8/5.9 documentation)

The following names and call shapes are documented by Epic's ASIS Client Library guide. They are reference points for the adapter, not code that can be compiled in this repository yet; the generated AAR version and sample shipped by the actual source-built engine remain authoritative.

### Generated Android artifacts

The Unreal packaging step is expected to generate the client libraries in the project's Android AAR output, including:

- `asiscommon-<version>.aar`
- `asisclientlib-<version>.aar`

Epic's example client uses local Gradle file dependencies in the app module:

```kotlin
dependencies {
    implementation(files("libs/asiscommon-<version>.aar"))
    implementation(files("libs/asisclientlib-<version>.aar"))
}
```

Do not add these dependencies with guessed version strings. Copy the exact AARs generated by the matching Unreal project into the client module's `libs/` directory, record their versions/checksums, and then replace the placeholders with the actual filenames.

### Connection setup

Epic documents the client package `com.epicgames.asis.asisclientlib` and the builder shape below:

```java
new ASISConnection.ConnectionBuilder(context)
    .withServicePackageName(BuildConfig.ASISPackageName)
    .withServiceClassName("com.epicgames.asis.UnrealSharedInstanceService")
    .withConnectionId("mainActivity")
    .withConnectionListener(connectionCallbacks)
    .withEngineMessageListener(engineMessagesListener)
    .withOverridePropagateAlpha(true)
    .build();
```

The documented callback interface is `ASISConnection.ASISConnectionCallBacks`, including `onConnectionSuccess()` and `onServiceDisconnected()`. Engine messages are delivered through `ASISConnection.EngineMessagesListener` and `onEngineMessage(Message)`.

The service package name must come from the generated project's `BuildConfig.ASISPackageName`; do not infer it from the native client's application ID. The documented service class name is shown above, but it must still be checked against the generated sample for the exact engine/plugin build.

### Render surface

Epic's sample creates the primary client view with the documented builder shape:

```java
new ASISMainViewClient.Builder(serviceConnection, surfaceView)
    .withTransparency(true)
    .withTouchSupport()
    .build();
```

The returned `ASISView` exposes view lifecycle operations including `activateView()`, `deActivateView()`, and `doCleanup()`. The guide also documents `forceResurface()` and `reInitView(View)` for surface recovery. Use the generated sample to confirm exact return types, ownership, and cleanup ordering before implementing the production adapter.

### Android lifecycle and data channel

Epic's example binds from the Activity's `onStart()` and releases the connection from `onStop()`. The documented connection also exposes `sendData(...)` for client-to-engine messages. Awakening will route only protocol-v1 encounter messages through this channel; Kotlin will validate all returned terminal results before applying rewards.

### Adapter implementation gate

The next implementation step is not to guess Java/Kotlin signatures. First obtain the matching source-built engine's generated AARs and `ExampleUseCase_<Project>` sample. Then implement the adapter against those exact artifacts, including:
- service package and manifest declarations from generated output;
- listener method signatures and threading behavior;
- view attach, activation, resize/resurface, deactivation, cleanup, and detach order;
- engine message encoding/decoding and error handling;
- Activity/Compose lifecycle ownership.

Until then, `CombatRuntimeCoordinator` remains a transport-neutral lifecycle coordinator and the app must continue selecting Filament.

## Gradle AAR intake is prepared

The Android module now declares optional local file-tree dependencies for both ASIS libraries under `app/libs/`:

- `app/libs/asiscommon-<same-version>.aar`
- `app/libs/asisclientlib-<same-version>.aar`

The `verifyAsisArtifacts` Gradle task accepts either no AARs (normal Filament fallback build) or exactly one matching pair. It fails clearly if only one library is present, if duplicates are present, or if their version suffixes differ. The normal Android build remains possible without ASIS artifacts while the fallback is active.

Once the matching Unreal source-built project has generated the AARs, copy both exact files into `app/libs/` and run:

```bash
./gradlew :app:verifyAsisArtifacts
./gradlew :app:assembleDebug
```

Do not commit or rename Epic-generated binaries unless the applicable Unreal/Epic license and the project's distribution policy explicitly permit it. For CI, provide the exact AAR pair through an approved private artifact mechanism and copy it into `app/libs/` before Gradle runs.

**Still blocked:** the repository currently contains no ASIS AARs, generated Unreal service package, or version-matched `ExampleUseCase_<Project>` sample. Therefore this commit only prepares and validates AAR intake; it does not yet compile an ASIS adapter or establish a working Unreal connection. The next concrete integration change requires those exact generated artifacts and sample sources.
