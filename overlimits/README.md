# Over The Limits — Fabric 1.20.1

A compatibility port of the supplied Over The Limits 1.1.8 JAR for **Minecraft 1.20.1 Fabric** and **Female Gender Mod 3.0.1**.

## Requirements

- Minecraft 1.20.1
- Fabric Loader and Fabric API
- Female Gender Mod Fabric 3.0.1

The addon does not bundle or replace Female Gender Mod.

## Configuration

After the first launch, edit:

- `config/boobaoverlimit/mod_config.json` — master enable/disable toggle.
- `config/boobaoverlimit/boobs_limits.json` — extended slider limits and scale-past-limit toggle.

Restart Minecraft after changing the limits file. The FGM 3.0.1 configuration keys for bust size, offsets, bounce and floppy multipliers are extended. This FGM generation does not expose the later `voice_pitch` key, so that newer setting is not part of this 1.20.1 port.

The extended values are saved through Female Gender Mod's own player configuration; this addon does not create a second copy of those values.

## Local profile persistence

Values outside FGM 3.0.1's stock ranges are also preserved per UUID in
`config/FemaleGenderMod/local_overrides/<uuid>.json`. The addon writes this
file when FGM saves the local player's profile and restores it when that
profile is loaded. Other players' profiles are not modified by this local
persistence hook.
