# Female Gender Mod 5.0.0 + Over The Limits 1.1.8 — Fabric 1.17.1

A separate compatibility port for the exact supplied 5.0.0-Beta.3 and 1.1.8 JARs. It does not reuse the previous 2.8.1 conversion.

## Implemented
- Fabric 1.17.1 / Java 16 multi-module build producing two separate mods.
- Per-player configuration screen, gender selection, bust/offset/cleavage/voice sliders, and physics/armor/uniboob/hurt-sound toggles.
- Skin-independent five-face breast mesh, textured from the player's skin with jacket-overlay UVs. The mesh is rendered separately from the Steve/Alex player model, so it is not dependent on the skin model type.
- Movement, jump and body-turn spring-damper physics with size smoothing and bounce/floppiness controls.
- Vanilla chest-armor mesh pass using the equipped armor texture, plus vanilla armor coverage and physics-resistance data.
- Original hurt-voice audio clips, gender-aware playback, and configurable voice pitch.
- Server-to-client synchronization of player appearance settings for multiplayer.
- Over The Limits extended ranges, enable config, UUID local-override persistence, and optional past-limit mesh scaling.

## Still incomplete
- Full UV editor and custom per-player UV layouts.
- Vehicle-specific and arm-swing physics impulses, plus remaining original physics edge cases.
- Leather armor dye/overlay tint, armor tightness, armor-stand rendering, and custom-armor API integration.
- Complete original preset/editor screens and ModMenu integration.
- Over The Limits relay/authentication/server-storage features.
- Visual testing inside a running Minecraft 1.17.1 client. CI verifies compilation, manifests, mixin refmap, required classes, and sound resources, but cannot replace in-game testing.

## Installation for a test
Install Fabric Loader for Minecraft 1.17.1 and Fabric API, then put both generated JARs in the mods folder. Join a world and press **G** to open the customization screen.
