package com.wildnature.critters;

import com.wildnature.config.WNConfig;
import com.wildnature.config.WNConfig.SpeciesConfig;
import com.wildnature.config.WNConfig.TimeMode;
import com.wildnature.fx.Budget;
import com.wildnature.fx.Env;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

/**
 * WildNature: Cosy Critters Expansion.
 *
 * Small creatures simulated on the client and drawn as particles. They are not entities, so nothing is registered,
 * nothing is sent to a server and no existing Cosy Critters content can be overwritten or duplicated.
 */
public final class Critters {
    public enum Style { FLY_FLOWER, FLY_WATER, FLY_FLOAT, CRAWL, HOP, SWIM, GLOW_CAVE }

    public record Def(String id, String name, int color, float size, Style style, TimeMode time, int max,
                      double speed, boolean needsFlowers, boolean prefersLeaves, boolean rainSensitive,
                      boolean glow, Predicate<Holder<Biome>> habitat) { }

    public static final List<Def> DEFS = new ArrayList<>();

    private static Predicate<Holder<Biome>> any() { return b -> true; }
    private static Predicate<Holder<Biome>> flowery() {
        return b -> Env.meadow(b) || Env.forest(b) || b.is(net.minecraft.world.level.biome.Biomes.SAVANNA);
    }
    private static Predicate<Holder<Biome>> notFrozen() { return b -> !Env.snowy(b) && !Env.arid(b); }

    static {
        DEFS.add(new Def("monarch", "Monarch Butterfly", 0xE8751A, 0.55f, Style.FLY_FLOWER, TimeMode.DAY, 6, 0.9, true, false, true, false, flowery()));
        DEFS.add(new Def("blue_butterfly", "Blue Butterfly", 0x3C8CFF, 0.5f, Style.FLY_FLOWER, TimeMode.DAY, 6, 0.9, true, false, true, false, flowery()));
        DEFS.add(new Def("yellow_butterfly", "Yellow Butterfly", 0xF5E04A, 0.5f, Style.FLY_FLOWER, TimeMode.DAY, 6, 0.9, true, false, true, false, flowery()));
        DEFS.add(new Def("firefly", "Firefly", 0xC8FF5A, 0.5f, Style.FLY_FLOAT, TimeMode.NIGHT, 10, 0.35, false, false, false, true, b -> Env.forest(b) || Env.swamp(b) || Env.meadow(b)));
        DEFS.add(new Def("ladybug", "Ladybug", 0xD92B2B, 0.3f, Style.CRAWL, TimeMode.DAY, 5, 0.25, false, true, true, false, notFrozen()));
        DEFS.add(new Def("honeybee", "Honeybee", 0xF2B825, 0.4f, Style.FLY_FLOWER, TimeMode.DAY, 5, 1.4, true, false, true, false, flowery()));
        DEFS.add(new Def("bumblebee", "Bumblebee", 0xC98A12, 0.5f, Style.FLY_FLOWER, TimeMode.DAY, 4, 1.1, true, false, true, false, flowery()));
        DEFS.add(new Def("dragonfly", "Dragonfly", 0x2FB5C9, 0.4f, Style.FLY_WATER, TimeMode.DAY, 5, 1.5, false, false, true, false, notFrozen()));
        DEFS.add(new Def("damselfly", "Damselfly", 0x2C6FD6, 0.3f, Style.FLY_WATER, TimeMode.DAY, 5, 1.2, false, false, true, false, notFrozen()));
        DEFS.add(new Def("mantis", "Praying Mantis", 0x6DBE45, 0.4f, Style.CRAWL, TimeMode.DAY, 3, 0.2, false, true, true, false, notFrozen()));
        DEFS.add(new Def("grasshopper", "Grasshopper", 0x8BC34A, 0.35f, Style.HOP, TimeMode.DAY, 5, 1.0, false, false, true, false, b -> Env.meadow(b) || Env.forest(b)));
        DEFS.add(new Def("cricket", "Cricket", 0x3B2F20, 0.3f, Style.HOP, TimeMode.NIGHT, 5, 0.9, false, false, true, false, notFrozen()));
        DEFS.add(new Def("caterpillar", "Caterpillar", 0x9ACD32, 0.4f, Style.CRAWL, TimeMode.DAY, 4, 0.12, false, true, true, false, notFrozen()));
        DEFS.add(new Def("snail", "Snail", 0xA67C52, 0.4f, Style.CRAWL, TimeMode.BOTH, 3, 0.06, false, false, false, false, notFrozen()));
        DEFS.add(new Def("garden_spider", "Garden Spider", 0x4A3B2A, 0.3f, Style.CRAWL, TimeMode.BOTH, 3, 0.2, false, true, false, false, notFrozen()));
        DEFS.add(new Def("ant", "Ant", 0x1A1A1A, 0.2f, Style.CRAWL, TimeMode.DAY, 6, 0.3, false, false, true, false, notFrozen()));
        DEFS.add(new Def("beetle", "Beetle", 0x1E5D4B, 0.35f, Style.CRAWL, TimeMode.BOTH, 4, 0.15, false, false, false, false, notFrozen()));
        DEFS.add(new Def("glowworm", "Glowworm", 0x7FFFD4, 0.35f, Style.GLOW_CAVE, TimeMode.BOTH, 8, 0.0, false, false, false, true, any()));
        DEFS.add(new Def("moth", "Moth", 0xC9B79C, 0.4f, Style.FLY_FLOAT, TimeMode.NIGHT, 5, 0.6, false, false, false, false, notFrozen()));
        DEFS.add(new Def("shrimp", "Freshwater Shrimp", 0xF08A7A, 0.25f, Style.SWIM, TimeMode.BOTH, 5, 0.1, false, false, false, false, b -> Env.swamp(b) || b.is(net.minecraft.tags.BiomeTags.IS_RIVER) || Env.forest(b) || Env.meadow(b)));
    }

    /** True if a Cosy Critters mod is installed (id is checked loosely, since the id is not guaranteed). */
    public static boolean cosyCrittersLoaded() {
        return FabricLoader.getInstance().getAllMods().stream().anyMatch(m -> {
            String id = m.getMetadata().getId().toLowerCase();
            return id.contains("cosy") && id.contains("critter");
        });
    }
    private static final boolean COSY = cosyCrittersLoaded();

    public static SpeciesConfig cfg(Def d) {
        SpeciesConfig s = new SpeciesConfig();
        s.max = d.max();
        s.time = d.time();
        return WNConfig.species(d.id(), s);
    }

    // ================================================================== simulation
    private static final class C {
        Def d; double x, y, z, tx, ty, tz, vx, vy, vz, phase, ax, az, ay;
        int state, timer, life;
        boolean landing;
    }
    private static final int MOVE = 0, REST = 1, AIR = 2;
    private static final List<C> LIST = new ArrayList<>();

    public static void clear() { LIST.clear(); }
    public static int activeCount() { return LIST.size(); }

    public static void tick() {
        WNConfig c = WNConfig.I;
        if (!c.enabled || !c.crittersEnabled || !Env.overworld) { LIST.clear(); return; }
        int dt = Math.max(1, c.updateInterval);
        if (Env.tick % dt != 0) return;

        double global = c.critterSpeed * dt;
        Iterator<C> it = LIST.iterator();
        int[] counts = new int[DEFS.size()];
        while (it.hasNext()) {
            C k = it.next();
            SpeciesConfig sc = cfg(k.d);
            double dx = k.x - Env.px, dz = k.z - Env.pz;
            boolean timeBad = !timeOk(sc.time);
            k.life -= dt * (timeBad ? 20 : 1) * (k.d.rainSensitive() && (Env.raining || Env.thundering) ? 15 : 1);
            if (!sc.enabled || k.life <= 0 || dx * dx + dz * dz > Math.pow(c.critterRadius + 8, 2)) {
                it.remove();
                continue;
            }
            step(k, sc.speed * global, dt, c);
            counts[DEFS.indexOf(k.d)]++;
        }

        // spawn
        if (Env.rng.nextDouble() < c.critterSpawnRate / 100.0 * 0.5) {
            Def d = DEFS.get(Env.rng.nextInt(DEFS.size()));
            SpeciesConfig sc = cfg(d);
            if (sc.enabled && timeOk(sc.time)) {
                double overlap = (COSY && c.reduceWithCosyCritters) ? c.cosyOverlapPercent / 100.0 : 1.0;
                int cap = (int) Math.round(sc.max * overlap);
                if (counts[DEFS.indexOf(d)] < cap && !(d.rainSensitive() && (Env.raining || Env.thundering))) {
                    trySpawn(d, c);
                }
            }
        }
    }

    private static boolean timeOk(TimeMode m) {
        return m == TimeMode.BOTH || (m == TimeMode.DAY && Env.day) || (m == TimeMode.NIGHT && Env.night);
    }

    private static void trySpawn(Def d, WNConfig c) {
        RandomSource r = Env.rng;
        int R = c.critterRadius;
        for (int attempt = 0; attempt < 6; attempt++) {
            int x = (int) Math.floor(Env.px) + r.nextInt(R * 2 + 1) - R;
            int z = (int) Math.floor(Env.pz) + r.nextInt(R * 2 + 1) - R;
            if (Math.abs(x - Env.px) < 4 && Math.abs(z - Env.pz) < 4) continue;
            if (!Env.level.hasChunkAt(new BlockPos(x, 64, z))) continue;
            int top = Env.topY(x, z), gy = Env.groundY(x, z);
            Holder<Biome> b = Env.biomeAt(x, gy, z);
            if (!d.habitat().test(b)) continue;

            C k = new C();
            k.d = d; k.life = 600 + r.nextInt(1800); k.phase = r.nextDouble() * 6.28;
            switch (d.style()) {
                case FLY_FLOWER -> {
                    double[] f = findFlower(x, gy, z, 8);
                    if (f == null && d.needsFlowers()) continue;
                    if (f != null) { x = (int) Math.floor(f[0]); z = (int) Math.floor(f[2]); gy = Env.groundY(x, z); }
                    k.x = x + 0.5; k.y = gy + 1.0 + r.nextDouble() * 1.5; k.z = z + 0.5;
                }
                case FLY_WATER -> {
                    boolean found = false;
                    for (int i = 0; i < 10 && !found; i++) {
                        int wx = x + r.nextInt(17) - 8, wz = z + r.nextInt(17) - 8;
                        int wy = Env.topY(wx, wz) - 1;
                        if (Env.level.getFluidState(Env.P.set(wx, wy, wz)).is(FluidTags.WATER)) {
                            k.x = wx + 0.5; k.y = wy + 1.2; k.z = wz + 0.5; found = true;
                        }
                    }
                    if (!found) continue;
                }
                case FLY_FLOAT -> { k.x = x + 0.5; k.y = gy + 0.8 + r.nextDouble() * 2.5; k.z = z + 0.5; }
                case CRAWL -> {
                    double[] p = d.prefersLeaves() ? findLeafTop(x, gy, z) : null;
                    if (p != null) { k.x = p[0]; k.y = p[1]; k.z = p[2]; }
                    else {
                        if (Env.level.getFluidState(Env.P.set(x, gy - 1, z)).is(FluidTags.WATER)) continue;
                        k.x = x + 0.5; k.y = gy + 0.05; k.z = z + 0.5;
                    }
                }
                case HOP -> {
                    if (Env.level.getFluidState(Env.P.set(x, gy - 1, z)).is(FluidTags.WATER)) continue;
                    k.x = x + 0.5; k.y = gy + 0.05; k.z = z + 0.5;
                }
                case SWIM -> {
                    int wy = top - 1;
                    if (!Env.level.getFluidState(Env.P.set(x, wy, z)).is(FluidTags.WATER)) continue;
                    int floor = Env.level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
                    if (wy - floor > 4) continue;   // freshwater shrimp live in shallows
                    k.x = x + 0.5; k.y = floor + 0.15; k.z = z + 0.5;
                }
                case GLOW_CAVE -> {
                    int y = (int) Math.floor(Env.py) + r.nextInt(17) - 8;
                    BlockPos p = new BlockPos(x, y, z);
                    if (!Env.level.getBlockState(p).isAir()) continue;
                    if (!Env.level.getBlockState(p.above()).isSolid()) continue;
                    if (Env.level.getMaxLocalRawBrightness(p) > 3) continue;
                    k.x = x + 0.5; k.y = y + 0.85; k.z = z + 0.5;
                }
            }
            k.ax = k.x; k.ay = k.y; k.az = k.z; k.tx = k.x; k.ty = k.y; k.tz = k.z;
            LIST.add(k);
            return;
        }
    }

    private static double[] findFlower(int cx, int cy, int cz, int range) {
        RandomSource r = Env.rng;
        for (int i = 0; i < 10; i++) {
            int x = cx + r.nextInt(range * 2 + 1) - range, z = cz + r.nextInt(range * 2 + 1) - range;
            int y = cy + r.nextInt(5) - 2;
            if (Env.level.getBlockState(Env.P.set(x, y, z)).is(BlockTags.FLOWERS)) {
                return new double[]{x + 0.5, y + 0.9, z + 0.5};
            }
        }
        return null;
    }

    private static double[] findLeafTop(int cx, int cy, int cz) {
        RandomSource r = Env.rng;
        for (int i = 0; i < 12; i++) {
            int x = cx + r.nextInt(9) - 4, z = cz + r.nextInt(9) - 4, y = cy + r.nextInt(7) - 1;
            if (Env.level.getBlockState(Env.P.set(x, y, z)).is(BlockTags.LEAVES)
                    && Env.level.getBlockState(Env.P.set(x, y + 1, z)).isAir()) {
                return new double[]{x + 0.2 + r.nextDouble() * 0.6, y + 1.05, z + 0.2 + r.nextDouble() * 0.6};
            }
        }
        return null;
    }

    private static boolean moveToward(C k, double speed) {
        double dx = k.tx - k.x, dy = k.ty - k.y, dz = k.tz - k.z;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 0.25) return true;
        double s = Math.min(dist, speed * 0.1);
        k.x += dx / dist * s; k.y += dy / dist * s; k.z += dz / dist * s;
        return false;
    }

    private static void emit(C k, double size, WNConfig c) {
        double sz = size * c.critterSize;
        if (k.d.glow() && k.d.style() == Style.FLY_FLOAT) {
            Budget.emit(ParticleTypes.FIREFLY, k.x, k.y, k.z, 0, 0, 0);
            return;
        }
        Budget.emit(new DustParticleOptions(k.d.color(), (float) Math.max(0.1, sz)), k.x, k.y, k.z, 0, 0, 0);
    }

    private static void step(C k, double speed, int dt, WNConfig c) {
        RandomSource r = Env.rng;
        k.phase += 0.35 * dt;
        switch (k.d.style()) {
            case FLY_FLOWER -> {
                if (k.state == REST) {
                    k.timer -= dt;
                    if (k.timer % 5 < dt) emit(k, k.d.size(), c);
                    if (k.timer <= 0) k.state = MOVE;
                    return;
                }
                if (moveToward(k, speed) || r.nextInt(120) == 0) {
                    if (k.landing) { k.state = REST; k.timer = 40 + r.nextInt(100); k.landing = false; return; }
                    double[] f = r.nextDouble() < 0.35 ? findFlower((int) k.x, (int) k.y - 1, (int) k.z, 6) : null;
                    if (f != null) { k.tx = f[0]; k.ty = f[1]; k.tz = f[2]; k.landing = true; }
                    else {
                        k.tx = k.ax + r.nextInt(13) - 6; k.tz = k.az + r.nextInt(13) - 6;
                        k.ty = Env.groundY((int) Math.floor(k.tx), (int) Math.floor(k.tz)) + 1 + r.nextDouble() * 2.5;
                    }
                }
                k.x += Math.cos(k.phase * 3) * 0.02 * dt;
                k.y += Math.sin(k.phase * 2) * 0.03 * dt;
                emit(k, (float) (k.d.size() * (0.6 + 0.5 * Math.abs(Math.sin(k.phase * 3)))), c);
            }
            case FLY_WATER -> {
                if (k.state == REST) {
                    k.timer -= dt;
                    if (k.timer % 6 < dt) emit(k, k.d.size(), c);
                    if (k.timer <= 0) k.state = MOVE;
                    return;
                }
                if (moveToward(k, speed) || r.nextInt(80) == 0) {
                    if (k.landing) { k.state = REST; k.timer = 30 + r.nextInt(80); k.landing = false; return; }
                    if (r.nextDouble() < 0.2) {
                        int lx = (int) Math.floor(k.ax) + r.nextInt(11) - 5, lz = (int) Math.floor(k.az) + r.nextInt(11) - 5;
                        k.tx = lx + 0.5; k.tz = lz + 0.5; k.ty = Env.groundY(lx, lz) + 0.15; k.landing = true;
                    } else {
                        k.tx = k.ax + r.nextInt(13) - 6; k.tz = k.az + r.nextInt(13) - 6;
                        k.ty = k.ay - 0.4 + r.nextDouble() * 1.2;
                    }
                }
                k.x += (r.nextDouble() - 0.5) * 0.05 * dt;
                k.z += (r.nextDouble() - 0.5) * 0.05 * dt;
                emit(k, k.d.size(), c);
            }
            case FLY_FLOAT -> {
                if (moveToward(k, speed) || r.nextInt(100) == 0) {
                    k.tx = k.ax + r.nextInt(13) - 6; k.tz = k.az + r.nextInt(13) - 6;
                    k.ty = Env.groundY((int) Math.floor(k.tx), (int) Math.floor(k.tz)) + 0.8 + r.nextDouble() * 2.5;
                }
                k.y += Math.sin(k.phase) * 0.01 * dt;
                // glow cycle: blink on and off
                boolean on = !k.d.glow() || Math.sin(k.phase * 0.6) > 0.2;
                if (on && Env.tick % (k.d.glow() ? 6 : 1) < dt) emit(k, (float) (k.d.size() * (0.7 + 0.4 * Math.abs(Math.sin(k.phase * 4)))), c);
            }
            case CRAWL -> {
                if (k.state == REST) {
                    k.timer -= dt;
                    if (k.timer % 8 < dt) emit(k, k.d.size(), c);
                    if (k.timer <= 0) k.state = MOVE;
                    return;
                }
                if (moveToward(k, speed)) {
                    if (r.nextDouble() < 0.4) { k.state = REST; k.timer = 40 + r.nextInt(120); return; }
                    double[] p = k.d.prefersLeaves() ? findLeafTop((int) Math.floor(k.x), (int) Math.floor(k.y) - 1, (int) Math.floor(k.z)) : null;
                    if (p != null) { k.tx = p[0]; k.ty = p[1]; k.tz = p[2]; }
                    else {
                        k.tx = k.x + r.nextInt(7) - 3; k.tz = k.z + r.nextInt(7) - 3;
                        k.ty = Env.groundY((int) Math.floor(k.tx), (int) Math.floor(k.tz)) + 0.05;
                    }
                }
                if (Env.tick % 3 < dt) emit(k, k.d.size(), c);
            }
            case HOP -> {
                if (k.state == AIR) {
                    k.x += k.vx * dt; k.z += k.vz * dt; k.y += k.vy * dt; k.vy -= 0.08 * dt;
                    int g = Env.groundY((int) Math.floor(k.x), (int) Math.floor(k.z));
                    if (k.y <= g + 0.05) { k.y = g + 0.05; k.state = MOVE; k.timer = 15 + r.nextInt(50); }
                    emit(k, k.d.size(), c);
                } else {
                    k.timer -= dt;
                    if (k.timer % 10 < dt) emit(k, k.d.size(), c);
                    if (k.timer <= 0) {
                        double a = r.nextDouble() * Math.PI * 2, sp = (0.1 + r.nextDouble() * 0.12) * Math.max(0.3, speed / dt);
                        k.vx = Math.cos(a) * sp; k.vz = Math.sin(a) * sp; k.vy = 0.3;
                        k.state = AIR;
                    }
                }
            }
            case SWIM -> {
                if (moveToward(k, speed) || r.nextInt(60) == 0) {
                    double nx = k.x + r.nextInt(5) - 2, nz = k.z + r.nextInt(5) - 2;
                    int bx = (int) Math.floor(nx), bz = (int) Math.floor(nz);
                    int fl = Env.level.getHeight(Heightmap.Types.OCEAN_FLOOR, bx, bz);
                    if (Env.level.getFluidState(Env.P.set(bx, fl, bz)).is(FluidTags.WATER)) {
                        k.tx = nx; k.tz = nz; k.ty = fl + 0.15;
                    }
                }
                if (Env.tick % 2 < dt && Env.level.getFluidState(Env.P.set((int) Math.floor(k.x), (int) Math.floor(k.y), (int) Math.floor(k.z))).is(FluidTags.WATER)) {
                    emit(k, k.d.size(), c);
                }
            }
            case GLOW_CAVE -> {
                if (Env.tick % 4 < dt) {
                    double pulse = 0.6 + 0.4 * Math.sin(k.phase * 0.5);
                    emit(k, (float) (k.d.size() * pulse), c);
                }
            }
        }
    }
}
