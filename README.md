# WildNature Ultimate

Client-side Fabric mod for Minecraft Java 26.3 (Java 25, Fabric Loader 0.19.5+, Fabric API 0.169.0+26.3).
Mod Menu opens the config screen. Nothing is required on the server.

## What is implemented (every setting maps to a working feature)
- **Leaves and trees**: extra falling leaves from real leaf undersides with per-species and per-season colors, wind drift, storm boost, rain drips.
- **Flowers and plants**: pollen over real flowers and in forests/plains, drifting dandelion seeds.
- **Water**: expanding rain and ambient ripples, shoreline foam (ocean, beach, river), surface bubbles, underwater bubbles and floating motes, waterfall mist at the base of falling water.
- **Forest atmosphere**: ambient firefly glow at night, sunlight dust motes under canopies, swamp spores.
- **Biomes and weather**: mountain/high-altitude wind streaks, desert and badlands dust, wind that strengthens in rain and thunderstorms, extra snowfall.
- **Ambient sounds**: bees at flowers, night frogs in swamps, tropical birds in jungles (vanilla sound events only).
- **Seasons**: automatic by real date or fixed; changes leaf palettes, pollen, leaf rate and winter snowfall.
- **Critter expansion** (20 species, tiny creatures only): simulated on the client and drawn with particles, so no entities are registered and Cosy Critters content is never touched. Per-species enable, max count, speed and day/night mode.
- **Presets** (8), **Performance** controls (particle multiplier, per-tick cap, update interval, respects vanilla "Minimal" particles).

## Not implemented, and why
These need rendering changes (mixins, shaders or a custom render pipeline) that this first version deliberately avoids:
leaf/grass sway animation, new leaf/grass/flower textures, water recoloring and reflections, custom fog, tree shadow quality, custom ambient audio files (crickets etc. need shipped .ogg assets), real critter entities and models.

## Build
Push to GitHub; `.github/workflows/build.yml` builds with Gradle 9.6.0 on Java 25 and uploads the jar.
Locally: install Gradle 9.6.0 (or generate a wrapper with `gradle wrapper`) and run `gradle build`.
