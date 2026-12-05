package com.wildnature.fx;

import com.wildnature.config.WNConfig;
import com.wildnature.config.WNConfig.Season;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

import java.time.LocalDate;

/** Per-tick shared context: level, player, time of day, weather, wind, season. */
public final class Env {
    public static ClientLevel level;
    public static LocalPlayer player;
    public static RandomSource rng;
    public static double px, py, pz;
    public static int tick;
    public static boolean day, night, raining, thundering, overworld;
    public static Season season = Season.SUMMER;
    public static double windX, windZ;
    public static final BlockPos.MutableBlockPos P = new BlockPos.MutableBlockPos();

    public static void update(ClientLevel lvl, LocalPlayer p, int t) {
        WNConfig c = WNConfig.I;
        level = lvl; player = p; rng = lvl.getRandom(); tick = t;
        px = p.getX(); py = p.getY(); pz = p.getZ();
        overworld = lvl.dimension() == Level.OVERWORLD;
        raining = lvl.isRaining();
        thundering = lvl.isThundering();

        // Time of day from the light level at an open-sky position. This follows the world clock whatever
        // the game version calls it, and also darkens in storms.
        int sx = (int) Math.floor(px), sz = (int) Math.floor(pz);
        int top = lvl.getHeight(Heightmap.Types.MOTION_BLOCKING, sx, sz);
        int bright = lvl.getMaxLocalRawBrightness(P.set(sx, top, sz));
        day = bright >= 9;
        night = bright <= 5;

        season = resolveSeason(c);

        double seed = c.windSeed * 0.37;
        double time = t * 0.01 + seed;
        double base = (c.windStrength / 100.0) * (0.015 + 0.01 * Math.sin(time * 0.7));
        double mult = thundering ? c.stormWind : (raining ? c.rainWind : 1.0);
        double gust = 1.0 + 0.6 * Math.max(0, Math.sin(time * 2.3 + 1.7));
        double ang = 0.6 * Math.sin(time * 0.13) + seed;
        windX = Math.cos(ang) * base * mult * gust;
        windZ = Math.sin(ang) * base * mult * gust;
    }

    private static Season resolveSeason(WNConfig c) {
        if (c.season != Season.AUTO) return c.season;
        int m = LocalDate.now().getMonthValue();
        if (m >= 3 && m <= 5) return Season.SPRING;
        if (m >= 6 && m <= 8) return Season.SUMMER;
        if (m >= 9 && m <= 11) return Season.AUTUMN;
        return Season.WINTER;
    }

    public static double seasonScale() {
        return WNConfig.I.seasonIntensity / 100.0;
    }

    public static int topY(int x, int z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
    }

    public static int groundY(int x, int z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    public static Holder<Biome> biomeAt(int x, int y, int z) {
        return level.getBiome(new BlockPos(x, y, z));
    }

    // ------------------------------------------------------------------ biome classification
    public static boolean forest(Holder<Biome> b) {
        return b.is(BiomeTags.IS_FOREST) || b.is(BiomeTags.IS_TAIGA) || b.is(Biomes.CHERRY_GROVE)
                || b.is(Biomes.PALE_GARDEN);
    }
    public static boolean jungle(Holder<Biome> b) { return b.is(BiomeTags.IS_JUNGLE); }
    public static boolean swamp(Holder<Biome> b) { return b.is(Biomes.SWAMP) || b.is(Biomes.MANGROVE_SWAMP); }
    public static boolean meadow(Holder<Biome> b) {
        return b.is(Biomes.PLAINS) || b.is(Biomes.SUNFLOWER_PLAINS) || b.is(Biomes.MEADOW)
                || b.is(Biomes.FLOWER_FOREST);
    }
    public static boolean mountain(Holder<Biome> b) { return b.is(BiomeTags.IS_MOUNTAIN); }
    public static boolean shore(Holder<Biome> b) {
        return b.is(BiomeTags.IS_OCEAN) || b.is(BiomeTags.IS_BEACH) || b.is(BiomeTags.IS_RIVER);
    }
    public static boolean arid(Holder<Biome> b) { return b.is(Biomes.DESERT) || b.is(BiomeTags.IS_BADLANDS); }
    public static boolean warm(Holder<Biome> b) {
        return arid(b) || b.is(BiomeTags.IS_JUNGLE) || b.is(BiomeTags.IS_SAVANNA);
    }
    public static boolean snowy(Holder<Biome> b) {
        return b.is(Biomes.SNOWY_PLAINS) || b.is(Biomes.SNOWY_TAIGA) || b.is(Biomes.SNOWY_SLOPES)
                || b.is(Biomes.GROVE) || b.is(Biomes.FROZEN_PEAKS) || b.is(Biomes.JAGGED_PEAKS)
                || b.is(Biomes.ICE_SPIKES) || b.is(Biomes.SNOWY_BEACH);
    }

    private Env() { }
}
