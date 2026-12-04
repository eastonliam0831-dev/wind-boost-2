# Elytra Wind Boost

Client-side Fabric mod for Minecraft Java 26.3 (Mod Menu compatible).

While gliding with an elytra, hold a wind charge and fly close to the ground (or water) and you get repeated
boost pulses, no fireworks needed. Pulses push along a blend of your current heading and where you are
looking, so you can turn and go anywhere.

Everything is configurable from Mod Menu (or `config/elytrawindboost.json`): enable toggle, hand rule,
max height above ground, boost strength, pulse interval, max speed, steering, lift, particles, sound.

Note: the mod is client side, so the wind charge is not consumed. Don't right click while holding it, or you'll throw it.

## Build
```
gradle wrapper --gradle-version 9.6.0   # first time only, if gradlew is missing
./gradlew build
```
Jar: `build/libs/elytra-wind-boost-1.0.0.jar`. Needs JDK 25, Fabric Loader 0.19.5+, Fabric API.
