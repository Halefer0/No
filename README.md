# Female Gender Mod 5.0.0 + Over The Limits 1.1.8 — Fabric 1.17.1

A separate compatibility port for the exact supplied 5.0.0-Beta.3 and 1.1.8 JARs. It does not reuse the previous 2.8.1 conversion.

## Implemented
- Fabric 1.17.1 / Java 16 multi-module build producing two separate mods.
- Per-player configuration, a customization screen, gender selection, bust/offset/cleavage/voice sliders, and physics/armor/uniboob/hurt-sound toggles.
- Skin-mapped five-face breast mesh with base-skin and jacket-overlay UVs.
- Movement, jump and body-turn spring-damper physics with size smoothing and bounce/floppiness controls.
- Vanilla armor coverage and physics-resistance data, including hide/cover behavior.
- Original hurt-voice audio clips, gender-aware playback, and configurable voice pitch.
- Server-to-client synchronization of player appearance settings for multiplayer.
- Over The Limits extended ranges, enable config, local UUID override persistence, and optional past-limit mesh scaling.

## Still incomplete
- The full UV editor and custom per-player UV layouts.
- Vehicle-specific and arm-swing physics impulses, plus the remaining original physics edge cases.
- Armor tightness/texture overrides, armor-stand rendering, and custom-armor API integration.
- Complete original preset/editor screens and ModMenu integration.
- Over The Limits relay/authentication/server-storage features.
- Visual testing inside a running Minecraft 1.17.1 client; CI currently verifies compilation, metadata, refmap, and required classes/resources.

The two CI artifacts are development compatibility builds, not an officially supported upstream release.
