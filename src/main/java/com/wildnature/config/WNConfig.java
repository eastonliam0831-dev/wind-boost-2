package com.wildnature.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Single source of truth for every setting. The config screen is generated from the @Opt fields. */
public final class WNConfig {
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface Opt {
        String cat();
        String name();
        double min() default 0;
        double max() default 100;
        double step() default 1;
    }

    public enum Season { AUTO, SPRING, SUMMER, AUTUMN, WINTER }
    public enum TimeMode { DAY, NIGHT, BOTH }

    public static final class SpeciesConfig {
        public boolean enabled = true;
        public int max = 6;
        public double speed = 1.0;
        public TimeMode time = TimeMode.BOTH;
    }

    /** Category id -> title, in display order. "critters" and "presets" get custom pages in the screen. */
    public static final Map<String, String> CATS = new LinkedHashMap<>();
    static {
        CATS.put("overview", "Overview");
        CATS.put("leaves", "Leaves and Trees");
        CATS.put("flowers", "Flowers and Plants");
        CATS.put("water", "Water and Oceans");
        CATS.put("forest", "Forest Atmosphere");
        CATS.put("biomes", "Biomes");
        CATS.put("weather", "Weather and Wind");
        CATS.put("sounds", "Ambient Sounds");
        CATS.put("critters", "Insects and Critters");
        CATS.put("addon", "Cosy Critters Addon");
        CATS.put("seasons", "Seasonal System");
        CATS.put("performance", "Performance");
        CATS.put("presets", "Presets");
        CATS.put("advanced", "Advanced Settings");
    }

    // ---------------------------------------------------------------- overview
    @Opt(cat = "overview", name = "Enable WildNature") public boolean enabled = true;

    // ---------------------------------------------------------------- leaves
    @Opt(cat = "leaves", name = "Falling leaves") public boolean fallingLeaves = true;
    @Opt(cat = "leaves", name = "Falling leaf frequency", min = 1, max = 100) public int leafFrequency = 35;
    @Opt(cat = "leaves", name = "Leaves per event", min = 1, max = 6) public int leafBurst = 2;
    @Opt(cat = "leaves", name = "Leaf effect radius", min = 8, max = 40) public int leafRadius = 24;
    @Opt(cat = "leaves", name = "Leaf color variation") public boolean leafColorVariation = true;
    @Opt(cat = "leaves", name = "Leaf wind drift", min = 0, max = 100) public int leafWindDrift = 50;
    @Opt(cat = "leaves", name = "More leaves in storms") public boolean stormLeaves = true;
    @Opt(cat = "leaves", name = "Rain drips from leaves") public boolean rainDrips = true;
    @Opt(cat = "leaves", name = "Drip frequency", min = 1, max = 100) public int dripFrequency = 25;

    // ---------------------------------------------------------------- flowers
    @Opt(cat = "flowers", name = "Flower pollen") public boolean pollen = true;
    @Opt(cat = "flowers", name = "Pollen density", min = 1, max = 100) public int pollenDensity = 30;
    @Opt(cat = "flowers", name = "Ambient pollen (forest, plains)") public boolean ambientPollen = true;
    @Opt(cat = "flowers", name = "Dandelion seeds") public boolean dandelionSeeds = true;
    @Opt(cat = "flowers", name = "Dandelion seed density", min = 1, max = 100) public int seedDensity = 25;
    @Opt(cat = "flowers", name = "Flower effect radius", min = 8, max = 32) public int flowerRadius = 20;

    // ---------------------------------------------------------------- water
    @Opt(cat = "water", name = "Rain ripples") public boolean rainRipples = true;
    @Opt(cat = "water", name = "Ambient ripples") public boolean ambientRipples = true;
    @Opt(cat = "water", name = "Ripple frequency", min = 1, max = 100) public int rippleFrequency = 40;
    @Opt(cat = "water", name = "Ripple max radius", min = 0.5, max = 3, step = 0.1) public double rippleRadius = 1.4;
    @Opt(cat = "water", name = "Shoreline foam") public boolean shoreFoam = true;
    @Opt(cat = "water", name = "Foam density", min = 1, max = 100) public int foamDensity = 35;
    @Opt(cat = "water", name = "Surface bubbles") public boolean surfaceBubbles = true;
    @Opt(cat = "water", name = "Surface bubble density", min = 1, max = 100) public int bubbleDensity = 20;
    @Opt(cat = "water", name = "Underwater bubbles") public boolean underwaterBubbles = true;
    @Opt(cat = "water", name = "Underwater floating motes") public boolean underwaterMotes = true;
    @Opt(cat = "water", name = "Underwater density", min = 1, max = 100) public int underwaterDensity = 40;
    @Opt(cat = "water", name = "Waterfall mist") public boolean waterfallMist = true;
    @Opt(cat = "water", name = "Mist density", min = 1, max = 100) public int mistDensity = 40;
    @Opt(cat = "water", name = "Water effect radius", min = 8, max = 32) public int waterRadius = 20;

    // ---------------------------------------------------------------- forest
    @Opt(cat = "forest", name = "Ambient firefly glow") public boolean ambientFireflies = true;
    @Opt(cat = "forest", name = "Firefly glow density", min = 1, max = 100) public int fireflyGlowDensity = 30;
    @Opt(cat = "forest", name = "Sunlight dust motes") public boolean dustMotes = true;
    @Opt(cat = "forest", name = "Dust mote density", min = 1, max = 100) public int dustMoteDensity = 30;
    @Opt(cat = "forest", name = "Swamp spores") public boolean swampSpores = true;
    @Opt(cat = "forest", name = "Spore density", min = 1, max = 100) public int sporeDensity = 30;
    @Opt(cat = "forest", name = "Atmosphere radius", min = 8, max = 32) public int forestRadius = 18;

    // ---------------------------------------------------------------- biomes
    @Opt(cat = "biomes", name = "Mountain wind streaks") public boolean mountainWind = true;
    @Opt(cat = "biomes", name = "Wind streak density", min = 1, max = 100) public int windParticleDensity = 25;
    @Opt(cat = "biomes", name = "Wind above height", min = 60, max = 200) public int windMinY = 120;
    @Opt(cat = "biomes", name = "Desert and badlands dust") public boolean desertDust = true;
    @Opt(cat = "biomes", name = "Desert dust density", min = 1, max = 100) public int desertDustDensity = 25;

    // ---------------------------------------------------------------- weather
    @Opt(cat = "weather", name = "Base wind strength %", min = 0, max = 200) public int windStrength = 100;
    @Opt(cat = "weather", name = "Rain wind multiplier", min = 1, max = 3, step = 0.1) public double rainWind = 1.5;
    @Opt(cat = "weather", name = "Thunderstorm wind multiplier", min = 1, max = 4, step = 0.1) public double stormWind = 2.0;
    @Opt(cat = "weather", name = "Extra snowfall in snowy biomes") public boolean snowBoost = true;
    @Opt(cat = "weather", name = "Snowfall density", min = 1, max = 100) public int snowDensity = 40;

    // ---------------------------------------------------------------- sounds
    @Opt(cat = "sounds", name = "Ambient sounds") public boolean ambientSounds = true;
    @Opt(cat = "sounds", name = "Bees near flowers") public boolean beeSounds = true;
    @Opt(cat = "sounds", name = "Frogs in swamps at night") public boolean frogSounds = true;
    @Opt(cat = "sounds", name = "Tropical birds in jungles") public boolean tropicalBirds = true;
    @Opt(cat = "sounds", name = "Ambient sound volume", min = 0, max = 100) public int soundVolume = 40;
    @Opt(cat = "sounds", name = "Ambient sound frequency", min = 1, max = 100) public int soundFrequency = 30;

    // ---------------------------------------------------------------- critters addon (global)
    @Opt(cat = "addon", name = "Enable critter expansion") public boolean crittersEnabled = true;
    @Opt(cat = "addon", name = "Critter spawn radius", min = 12, max = 48) public int critterRadius = 28;
    @Opt(cat = "addon", name = "Critter spawn rate", min = 1, max = 100) public int critterSpawnRate = 40;
    @Opt(cat = "addon", name = "Global critter speed", min = 0.25, max = 3, step = 0.05) public double critterSpeed = 1.0;
    @Opt(cat = "addon", name = "Critter size", min = 0.3, max = 2, step = 0.1) public double critterSize = 1.0;
    @Opt(cat = "addon", name = "Fewer critters if Cosy Critters is installed") public boolean reduceWithCosyCritters = true;
    @Opt(cat = "addon", name = "Cosy Critters overlap %", min = 10, max = 100) public int cosyOverlapPercent = 60;

    // ---------------------------------------------------------------- seasons
    @Opt(cat = "seasons", name = "Season") public Season season = Season.AUTO;
    @Opt(cat = "seasons", name = "Seasonal intensity %", min = 0, max = 200) public int seasonIntensity = 100;
    @Opt(cat = "seasons", name = "Autumn leaf colors") public boolean autumnColors = true;
    @Opt(cat = "seasons", name = "Spring blossom petals") public boolean springPetals = true;
    @Opt(cat = "seasons", name = "Winter snowfall particles") public boolean winterSnowfall = true;
    @Opt(cat = "seasons", name = "Winter snow density", min = 1, max = 100) public int winterSnowDensity = 35;

    // ---------------------------------------------------------------- performance
    @Opt(cat = "performance", name = "Particle multiplier %", min = 10, max = 200) public int particleMultiplier = 100;
    @Opt(cat = "performance", name = "Particles per tick cap", min = 20, max = 600) public int particleCap = 160;
    @Opt(cat = "performance", name = "Update interval (ticks)", min = 1, max = 10) public int updateInterval = 2;
    @Opt(cat = "performance", name = "Respect vanilla Minimal particles") public boolean respectVanillaParticleSetting = true;
    @Opt(cat = "performance", name = "Pause in spectator mode") public boolean disableInSpectator = true;

    // ---------------------------------------------------------------- advanced
    @Opt(cat = "advanced", name = "Wind pattern seed", min = 0, max = 9999) public int windSeed = 0;
    @Opt(cat = "advanced", name = "Vertical scan range", min = 4, max = 24) public int scanHeight = 12;
    @Opt(cat = "advanced", name = "Log stats to console") public boolean verboseLogging = false;

    // ---------------------------------------------------------------- critter species (per-species page)
    public Map<String, SpeciesConfig> species = new LinkedHashMap<>();

    // ================================================================= plumbing
    public static WNConfig I = new WNConfig();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("wildnature.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                WNConfig loaded = GSON.fromJson(Files.readString(f), WNConfig.class);
                if (loaded != null) I = loaded;
            }
        } catch (Exception e) {
            System.err.println("[WildNature] Could not read config, using defaults: " + e);
        }
        if (I.species == null) I.species = new LinkedHashMap<>();
        if (I.season == null) I.season = Season.AUTO;
        save();
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(I));
        } catch (IOException e) {
            System.err.println("[WildNature] Could not save config: " + e);
        }
    }

    public static SpeciesConfig species(String id, SpeciesConfig defaults) {
        return I.species.computeIfAbsent(id, k -> defaults);
    }

    public static List<Field> optFields(String cat) {
        List<Field> out = new ArrayList<>();
        for (Field f : WNConfig.class.getFields()) {
            Opt o = f.getAnnotation(Opt.class);
            if (o != null && o.cat().equals(cat)) out.add(f);
        }
        return out;
    }

    /** Restore one category to defaults (species page resets the species map). */
    public static void resetCategory(String cat) {
        WNConfig defaults = new WNConfig();
        try {
            if (cat.equals("critters")) {
                I.species.clear();
            } else {
                for (Field f : optFields(cat)) f.set(I, f.get(defaults));
            }
        } catch (IllegalAccessException ignored) { }
        save();
    }

    public static void resetAll() {
        I = new WNConfig();
        save();
    }
}
