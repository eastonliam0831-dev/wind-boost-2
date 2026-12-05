package com.wildnature.config;

import com.wildnature.config.WNConfig.Season;

import java.util.LinkedHashMap;
import java.util.Map;

/** Complete visual presets. Each starts from defaults, then changes what makes it distinct. */
public final class Presets {
    public static final Map<String, Runnable> ALL = new LinkedHashMap<>();

    private static WNConfig fresh() {
        WNConfig old = WNConfig.I;
        WNConfig c = new WNConfig();
        // keep the player's critter species tuning and master switches across presets
        c.species = old.species;
        c.enabled = old.enabled;
        WNConfig.I = c;
        return c;
    }

    static {
        ALL.put("Realistic Nature", () -> {
            WNConfig c = fresh();
            c.leafFrequency = 25; c.pollenDensity = 20; c.dustMoteDensity = 25;
            c.seasonIntensity = 80; c.rippleFrequency = 35; c.soundVolume = 35;
        });
        ALL.put("Lush Forest", () -> {
            WNConfig c = fresh();
            c.leafFrequency = 55; c.leafBurst = 3; c.dustMoteDensity = 55; c.pollenDensity = 45;
            c.fireflyGlowDensity = 50; c.sporeDensity = 40; c.critterSpawnRate = 60;
            c.season = Season.SUMMER;
        });
        ALL.put("Tropical Paradise", () -> {
            WNConfig c = fresh();
            c.shoreFoam = true; c.foamDensity = 60; c.surfaceBubbles = true; c.bubbleDensity = 35;
            c.underwaterDensity = 60; c.waterfallMist = true; c.mistDensity = 60;
            c.pollenDensity = 50; c.tropicalBirds = true; c.season = Season.SUMMER;
            c.winterSnowfall = false; c.critterSpawnRate = 55;
        });
        ALL.put("Peaceful Countryside", () -> {
            WNConfig c = fresh();
            c.leafFrequency = 20; c.pollenDensity = 45; c.ambientPollen = true; c.seedDensity = 55;
            c.windStrength = 70; c.beeSounds = true; c.soundVolume = 45; c.season = Season.SPRING;
        });
        ALL.put("Autumn Forest", () -> {
            WNConfig c = fresh();
            c.season = Season.AUTUMN; c.autumnColors = true; c.leafFrequency = 70; c.leafBurst = 4;
            c.windStrength = 130; c.pollenDensity = 5; c.seasonIntensity = 130; c.dustMoteDensity = 40;
        });
        ALL.put("Winter Wonderland", () -> {
            WNConfig c = fresh();
            c.season = Season.WINTER; c.winterSnowfall = true; c.winterSnowDensity = 65;
            c.snowBoost = true; c.snowDensity = 65; c.leafFrequency = 8; c.pollen = false;
            c.dandelionSeeds = false; c.crittersEnabled = false; c.windStrength = 90;
        });
        ALL.put("Enchanted Nature", () -> {
            WNConfig c = fresh();
            c.season = Season.SPRING; c.springPetals = true; c.fireflyGlowDensity = 70;
            c.dustMoteDensity = 60; c.pollenDensity = 60; c.seedDensity = 60; c.sporeDensity = 55;
            c.critterSpawnRate = 70; c.critterSize = 1.3; c.leafFrequency = 50;
        });
        ALL.put("Performance Friendly", () -> {
            WNConfig c = fresh();
            c.particleMultiplier = 35; c.particleCap = 50; c.updateInterval = 4; c.leafRadius = 14;
            c.flowerRadius = 12; c.waterRadius = 12; c.forestRadius = 12; c.critterRadius = 16;
            c.critterSpawnRate = 20; c.ambientRipples = false; c.waterfallMist = false;
            c.underwaterMotes = false; c.dustMotes = false; c.mountainWind = false;
        });
    }

    public static void apply(String name) {
        Runnable r = ALL.get(name);
        if (r != null) {
            r.run();
            WNConfig.save();
        }
    }

    private Presets() { }
}
