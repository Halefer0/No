# Female Gender Mod 5.0.0 + Over The Limits 1.1.8 — Fabric 1.17.1 port

This branch is a clean, separate port workspace. It does not reuse the previously converted 2.8.1 JAR or the unrelated FemaleForm project.

## Modules
- `female-gender/`: target mod ID `wildfire_gender`, based on the supplied Female Gender Mod 5.0.0-Beta.3+1.21.11 artifact.
- `overlimits/`: target mod ID `wildfireoverlimits`, based on the supplied Over The Limits 1.1.8 artifact; depends on the first module.

## Target
- Minecraft 1.17.1
- Fabric Loader 0.12.12+
- Java 16

## Port status
This commit establishes the separate Gradle modules, correct target metadata, independent artifact names, and CI verification for both JARs. It is an implementation scaffold, not a feature-complete port yet. The rendering/model/configuration behavior and Over The Limits hooks still need to be ported and tested before either artifact can be called finished.

The supplied 5.0.0 and 1.1.8 JARs are the behavioral references. Their Java 21 bytecode and newer Minecraft APIs are not copied into the 1.17.1 runtime.
