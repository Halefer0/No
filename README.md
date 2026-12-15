# Female Gender Mod 5.0.0 + Over The Limits 1.1.8 — Fabric 1.17.1

Separate port workspace for the exact supplied JARs. The previous 2.8.1 conversion is not used as the implementation base.

## Implemented in this port
- Fabric 1.17.1 / Java 16 multi-module build.
- Per-player settings file and native customization screen.
- Female torso mesh with five skin-mapped faces per side and the original 5.0 default UV coordinates.
- Base skin and jacket-overlay UV handling.
- Vanilla armor coverage and physics-resistance data loaded from the original armor JSON resources.
- Movement/jump/body-turn spring-damper motion with bust-size smoothing and configurable bounce/floppiness.
- Over The Limits limit configuration, enable toggle, UUID local-override read/write bridge, and the original optional past-limit mesh scaling behavior.
- Server-to-client synchronization of player appearance settings, including remote players.
- Original Female Gender hurt-voice clips, gender-aware playback, and configurable voice pitch.

## Still pending
- Vehicle-specific and arm-swing physics impulses from 5.0.
- Remaining armor tightness/texture integrations and exact hiding behavior.
- UV editor, complete preset UI, networking/config synchronization and remote-player config transfer.
- Voice/sound behavior and remaining 5.0 customization options.
- Full in-game visual testing on Minecraft 1.17.1.
- Over The Limits relay/server synchronization features.

The project builds as two separate JARs, but this is still an incomplete compatibility port and not a final release.
