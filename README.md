# AuramAtlas

AuramAtlas owns [surface tile generation and streaming](docs/SURFACE_MAP.md), map and minimap rendering, dimension restrictions, claims, destinations, Waystones and RTP. It integrates with JourneyMap, FTB Chunks, FTB Essentials and Waystones when installed.

The rotating FTB Chunks minimap follows the rendered camera in third person, including Shoulder Surfing. First person keeps its smoothed heading. North-locked and square maps stay north-up.

Install the AuramAtlas release jar together with AuramCore 1.0.432 or newer, AuramInterface 1.x and AuramAtmos 1.0.1 or later on both sides. Earlier Core releases contain the same hooks. Core supplies the existing `auram-server.toml` builder, forwards its config events, and connects the menu and weather integrations. Atlas owns the `dimensionMaps` and `surfaceMap` sections. Keep the `auram:` channel, data and asset names. Cubism targets classes in `art.arcane.auram.map` and its client package by binary name.

Use Java 17 and `./gradlew clean build --no-daemon` for Minecraft 1.20.1 and Forge 47.4.10. The production jar in `build/libs` includes MixinExtras. The `-slim` jar is not the distribution. Change `mod_version` in `gradle.properties` for subsequent releases.
