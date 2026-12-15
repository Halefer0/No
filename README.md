# Female Gender Mod 5.0.0 + Over The Limits 1.1.8 — Fabric 1.17.1

Separate port workspace for the exact two supplied JARs. The old 2.8.1 conversion is not used as the implementation base.

## Current implementation
- Fabric Loom multi-module project targeting Minecraft 1.17.1 / Java 16.
- Female Gender module metadata and bootstrap entrypoints.
- Per-player JSON configuration using the 5.0.0 setting names and default preset data.
- Native 1.17.1 customization screen with sliders and toggles; player settings save to config/FemaleGenderMod/<uuid>.json.
- Over The Limits module with the original 1.1.8 limit fields/defaults, mod enable toggle, and local override JSON key layout.
- Over The Limits configured ranges are applied to the shared setting-range API in the core module.

## Not finished
- Breast geometry renderer and skin/jacket UV mapping.
- Runtime spring/damper breast physics.
- Armor-aware rendering, UV editor, full preset UI, and network synchronization.
- Applying/restoring local over-limit overrides to the live player configuration.
- In-game testing.

The current branch is active port work. Neither JAR should be treated as a complete release until the renderer, physics, override application, and build verification are complete.
