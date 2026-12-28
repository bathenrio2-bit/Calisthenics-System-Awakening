# AwakeningCombat source module

This is the first C++ project skeleton for the UE 5.9 combat runtime.

- `AwakeningCombat.uproject` declares the Unreal project and runtime module.
- `Source/AwakeningCombat` contains the C++ module entry point and build rules.
- `Config/DefaultEngine.ini` selects a mobile-first rendering baseline and Android ARM64/Vulkan settings.
- `Config/DefaultGame.ini` contains project metadata.

## Current scope

This commit intentionally creates only a buildable project structure. It does not yet implement a playable scene, player controller, boss actor, Kotlin bridge, or asset import pipeline. Those are subsequent milestones after validating the exact engine/toolchain.

## Android profile

- ARM64 target.
- Minimum Android API 26.
- Target Android API 35.
- Vulkan enabled, Vulkan SM5 disabled.
- OpenGL ES 3.1 build path enabled as a compatibility option.
- Mobile renderer baseline; no dependency on Nanite, Lumen, or desktop renderer.

The Android SDK/NDK/JDK versions must match the installed Unreal Engine release. Prefer Epic's Turnkey setup for the selected engine version rather than reusing the Gradle workflow's Android toolchain blindly.
