# Female Gender Mod 5.0.0 + Over The Limits 1.1.8 — Fabric 1.17.1 port

A clean, separate port workspace. It does not reuse the previously converted 2.8.1 JAR or the unrelated FemaleForm project.

## Modules
- `female-gender/`: target mod ID `wildfire_gender`, based on the supplied Female Gender Mod 5.0.0-Beta.3+1.21.11 artifact.
- `overlimits/`: target mod ID `wildfireoverlimits`, based on the supplied Over The Limits 1.1.8 artifact; depends on the first module.

## Ported groundwork in this branch
- Separate Fabric 1.17.1 Gradle modules and independent JAR metadata.
- Female Gender default preset JSON data copied from the supplied 5.0.0 artifact.
- Over The Limits 1.1.8 limit-file contract and defaults (`config/boobaoverlimit/boobs_limits.json`).
- Per-player local override file layout, supported config keys, and metadata (`config/FemaleGenderMod/local_overrides/<uuid>.json`).

## Still not ported
- Female Gender's player model/mesh rendering, physics, armor integration, UV editor, customization UI, networking, and sync.
- Over The Limits' runtime config-key injection, application of stored overrides to player configs, and its optional relay/server features.
- In-game launch and visual verification.

## Target
- Minecraft 1.17.1
- Fabric Loader 0.12.12+
- Java 16

The supplied 5.0.0 and 1.1.8 JARs are the behavioral references. Their Java 21 bytecode and newer Minecraft APIs are not copied into the 1.17.1 runtime. The current branch is an active port scaffold, not a finished release.
