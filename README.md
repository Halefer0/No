# Female Form — Fabric 1.17.1 port

A compatibility reconstruction of the Female Form player-proportion mod for Minecraft Java 1.17.1 (Fabric).

## Current implementation
- Fabric 1.17.1 / Java 16 project setup.
- Client-only **K** keybind and in-game proportion editor.
- Persistent JSON configuration in `.minecraft/config/femaleform.json`.
- Initial player renderer compatibility layer with configurable torso and leg proportions.
- GitHub Actions build workflow.

## Porting notes
The supplied 2.0.0 JAR was compiled for Minecraft 26.3 and contains bytecode rather than source. Its renderer depends on newer model/render-state APIs. This port reimplements client integration against the 1.17.1 Yarn API. The current renderer is a first compatibility layer: it does not yet reproduce the original profiled torso/leg geometry, separate chest/butt meshes, clothing/armor hooks, or spring physics.

## Build
Requires JDK 16 and Gradle 7.3.3.

```sh
gradle build
```

The built mod JAR is in `build/libs/`. Press **K** in-game to open the editor. Click the left/right side of a setting row to decrease/increase it; **E** toggles the mod and **P** toggles the physics setting.

## License
The supplied mod includes an MIT license. See [LICENSE](LICENSE).
