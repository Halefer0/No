# Female Gender Mod 5.0.0 + Over The Limits 1.1.8 — Fabric 1.17.1 port

A clean, separate port workspace. It does not reuse the previously converted 2.8.1 JAR or the unrelated FemaleForm project.

## Modules
- `female-gender/`: mod ID `wildfire_gender`, based on the supplied Female Gender Mod 5.0.0-Beta.3+1.21.11 artifact.
- `overlimits/`: mod ID `wildfireoverlimits`, based on the supplied Over The Limits 1.1.8 artifact; depends on the first module.

## Ported groundwork
- Separate Fabric 1.17.1 Gradle modules and independent JAR metadata.
- Female Gender default preset JSON data from the supplied 5.0.0 artifact.
- Shared 1.17.1 setting-range API, with Over The Limits applying its configured ranges.
- Over The Limits 1.1.8 limit-file contract and defaults.
- Per-player override file path, eight supported keys, and JSON metadata.

## Remaining implementation
- Female Gender player model/mesh rendering, physics, armor integration, UV editor, customization UI, networking, and sync.
- Applying saved local overrides to live player configuration, and optional relay/server features.
- Full compile and in-game launch/visual verification.

Target: Minecraft 1.17.1, Fabric Loader 0.12.12+, Java 16.

The supplied 5.0.0 and 1.1.8 JARs are the behavioral references. Their Java 21 bytecode and newer Minecraft APIs are not copied into the 1.17.1 runtime. This is active port work, not a finished release.
