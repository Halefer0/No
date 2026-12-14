# Wildfire + So-Big 250 — Minecraft 1.17.1

This project builds two separate Fabric JARs:

- **Wildfire Female Gender Mod 2.8.1** — the official Fabric release for Minecraft 1.17.1, fetched from Curse Maven (file 3565824).
- **So-Big 250** — a Java 16 / Minecraft 1.17.1 add-on that raises the bust-size slider maximum to 2.5 (250%).

The add-on changes the maximum argument passed to Wildfire's existing `WildfireSlider` constructor. It does not replace the player's stored value, renderer, physics, or configuration system. Wildfire continues to save and use the value.

## Build

From this directory, with JDK 16 and Gradle 7.3.3:

```sh
gradle build
```

The build produces the So-Big add-on and copies the official Wildfire 1.17.1 JAR into `build/libs`.

## Compatibility

- Minecraft 1.17.1
- Fabric Loader 0.12.12+
- Java 16
- Wildfire Female Gender Mod 2.8.1 for 1.17.1

The uploaded Wildfire JAR declares Minecraft 1.18.x internally, so it cannot run on 1.17.1. This project uses the official 1.17.1 release instead.
