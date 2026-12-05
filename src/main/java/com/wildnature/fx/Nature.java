package com.wildnature.fx;

import com.wildnature.config.WNConfig;
import com.wildnature.config.WNConfig.Season;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** All ambient nature effects. Each method reads its own settings; nothing here is unconditional. */
public final class Nature {
    private static final int[] AUTUMN = {0xD9772B, 0xC0392B, 0xE3B23C, 0xA0522D, 0x9C3D1E};
    private static final int[] BLOSSOM = {0xF7C6D5, 0xFFD6E0, 0xF4A9C0};

    /** Called every WildNature interval. */
    public static void run() {
        WNConfig c = WNConfig.I;
        if (!Env.overworld) return;
        leaves(c);
        rainDrips(c);
        flowers(c);
        water(c);
        underwater(c);
        forest(c);
        biomeFx(c);
        weather(c);
        sounds(c);
    }

    // =============================================================== helpers
    private static DustParticleOptions dust(int rgb, float size) {
        return new DustParticleOptions(rgb, size);
    }

    private static int vary(int rgb, RandomSource r, int amount) {
        int rr = clamp(((rgb >> 16) & 255) + r.nextInt(amount * 2 + 1) - amount);
        int gg = clamp(((rgb >> 8) & 255) + r.nextInt(amount * 2 + 1) - amount);
        int bb = clamp((rgb & 255) + r.nextInt(amount * 2 + 1) - amount);
        return (rr << 16) | (gg << 8) | bb;
    }

    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }

    private static int rnd(int radius) { return Env.rng.nextInt(radius * 2 + 1) - radius; }

    // =============================================================== leaves
    private static double leafSeasonMult(WNConfig c) {
        double s = Env.seasonScale();
        return switch (Env.season) {
            case SPRING -> 0.8 * s;
            case SUMMER -> 0.4 * s;
            case AUTUMN -> 2.0 * s;
            case WINTER -> 0.1 * s;
            default -> 1.0;
        };
    }

    private static boolean deciduous(BlockState s) {
        return s.is(Blocks.OAK_LEAVES) || s.is(Blocks.BIRCH_LEAVES) || s.is(Blocks.DARK_OAK_LEAVES)
                || s.is(Blocks.MANGROVE_LEAVES) || s.is(Blocks.ACACIA_LEAVES);
    }

    private static int leafColor(BlockState s, WNConfig c) {
        RandomSource r = Env.rng;
        int col;
        if (Env.season == Season.AUTUMN && c.autumnColors && deciduous(s)) {
            col = AUTUMN[r.nextInt(AUTUMN.length)];
        } else if (Env.season == Season.SPRING && c.springPetals && deciduous(s)) {
            col = BLOSSOM[r.nextInt(BLOSSOM.length)];
        } else if (s.is(Blocks.BIRCH_LEAVES)) col = 0x80A755;
        else if (s.is(Blocks.JUNGLE_LEAVES)) col = 0x2FA52F;
        else if (s.is(Blocks.SPRUCE_LEAVES)) col = 0x426B3F;
        else if (s.is(Blocks.DARK_OAK_LEAVES)) col = 0x3E7D2A;
        else if (s.is(Blocks.MANGROVE_LEAVES)) col = 0x6E9B3C;
        else if (s.is(Blocks.ACACIA_LEAVES)) col = 0x7DA53C;
        else if (s.is(Blocks.AZALEA_LEAVES) || s.is(Blocks.FLOWERING_AZALEA_LEAVES)) col = 0x5F9A3A;
        else col = 0x4F8F2F;
        return c.leafColorVariation ? vary(col, r, 16) : col;
    }

    private static ParticleOptions leafParticle(BlockState s, WNConfig c) {
        if (s.is(Blocks.CHERRY_LEAVES)) return ParticleTypes.CHERRY_LEAVES;
        if (s.is(Blocks.PALE_OAK_LEAVES)) return ParticleTypes.PALE_OAK_LEAVES;
        return ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, leafColor(s, c));
    }

    private static void leaves(WNConfig c) {
        if (!c.fallingLeaves) return;
        double fm = leafSeasonMult(c);
        if ((Env.raining || Env.thundering) && c.stormLeaves) fm *= 1.8;
        double chance = c.leafFrequency / 100.0 * fm * 0.2;
        int attempts = Budget.scale(40);
        int R = c.leafRadius, V = c.scanHeight;
        double drift = c.leafWindDrift / 50.0;
        for (int i = 0; i < attempts; i++) {
            if (Env.rng.nextDouble() > chance) continue;
            int x = (int) Math.floor(Env.px) + rnd(R);
            int y = (int) Math.floor(Env.py) + rnd(V);
            int z = (int) Math.floor(Env.pz) + rnd(R);
            BlockState s = Env.level.getBlockState(Env.P.set(x, y, z));
            if (!s.is(BlockTags.LEAVES)) continue;
            if (!Env.level.getBlockState(Env.P.set(x, y - 1, z)).isAir()) continue;
            int n = 1 + Env.rng.nextInt(c.leafBurst);
            for (int j = 0; j < n; j++) {
                Budget.emit(leafParticle(s, c), x + Env.rng.nextDouble(), y - 0.05, z + Env.rng.nextDouble(),
                        Env.windX * drift * 6, -0.01, Env.windZ * drift * 6);
            }
        }
    }

    private static void rainDrips(WNConfig c) {
        if (!c.rainDrips || !(Env.raining || Env.thundering)) return;
        int attempts = Budget.scale(40);
        double chance = c.dripFrequency / 100.0 * 0.3;
        for (int i = 0; i < attempts; i++) {
            if (Env.rng.nextDouble() > chance) continue;
            int x = (int) Math.floor(Env.px) + rnd(c.leafRadius);
            int y = (int) Math.floor(Env.py) + rnd(c.scanHeight);
            int z = (int) Math.floor(Env.pz) + rnd(c.leafRadius);
            if (!Env.level.getBlockState(Env.P.set(x, y, z)).is(BlockTags.LEAVES)) continue;
            if (!Env.level.getBlockState(Env.P.set(x, y - 1, z)).isAir()) continue;
            Budget.emit(ParticleTypes.FALLING_WATER, x + Env.rng.nextDouble(), y - 0.1, z + Env.rng.nextDouble(),
                    0, 0, 0);
        }
    }

    // =============================================================== flowers
    private static void flowers(WNConfig c) {
        if (!(c.pollen || c.dandelionSeeds || c.ambientPollen)) return;
        if (!Env.day || Env.raining || Env.thundering) return;
        double pollenSeason = switch (Env.season) {
            case SPRING -> 1.5; case SUMMER -> 1.2; case AUTUMN -> 0.4; case WINTER -> 0.0; default -> 1.0;
        } * Env.seasonScale();
        int R = c.flowerRadius, V = c.scanHeight;

        if (c.pollen || c.dandelionSeeds) {
            int attempts = Budget.scale(40);
            for (int i = 0; i < attempts; i++) {
                int x = (int) Math.floor(Env.px) + rnd(R);
                int y = (int) Math.floor(Env.py) + rnd(V);
                int z = (int) Math.floor(Env.pz) + rnd(R);
                BlockState s = Env.level.getBlockState(Env.P.set(x, y, z));
                if (!s.is(BlockTags.FLOWERS)) continue;
                if (c.pollen && Env.rng.nextDouble() < c.pollenDensity / 100.0 * 0.5 * pollenSeason) {
                    Budget.emit(dust(0xF2E04A, 0.35f), x + Env.rng.nextDouble(), y + 0.8 + Env.rng.nextDouble() * 0.5,
                            z + Env.rng.nextDouble(), Env.windX * 4, 0.01, Env.windZ * 4);
                }
                if (c.dandelionSeeds && s.is(Blocks.DANDELION)
                        && Env.rng.nextDouble() < c.seedDensity / 100.0 * 0.6) {
                    Budget.emit(dust(0xFFFFFF, 0.4f), x + 0.5, y + 0.9, z + 0.5,
                            Env.windX * 9, 0.02, Env.windZ * 9);
                }
            }
        }

        if (c.ambientPollen && pollenSeason > 0) {
            int n = Budget.scale(c.pollenDensity / 100.0 * 3 * pollenSeason);
            for (int i = 0; i < n; i++) {
                int x = (int) Math.floor(Env.px) + rnd(R);
                int z = (int) Math.floor(Env.pz) + rnd(R);
                int gy = Env.groundY(x, z);
                Holder<Biome> b = Env.biomeAt(x, gy, z);
                if (!(Env.forest(b) || Env.meadow(b))) continue;
                Budget.emit(dust(0xF2E27A, 0.3f), x + Env.rng.nextDouble(), gy + 0.4 + Env.rng.nextDouble() * 2.0,
                        z + Env.rng.nextDouble(), Env.windX * 3, 0.005, Env.windZ * 3);
            }
        }
    }

    // =============================================================== water
    /** Ripples are tracked objects so they can expand over time. */
    private static final class Ripple { double x, y, z; int age; }
    private static final List<Ripple> RIPPLES = new ArrayList<>();
    private static final int RIPPLE_LIFE = 18;

    private static void addRipple(double x, double y, double z) {
        if (RIPPLES.size() > 80) return;
        Ripple r = new Ripple();
        r.x = x; r.y = y; r.z = z;
        RIPPLES.add(r);
    }

    /** Runs every client tick so ripples animate smoothly regardless of the update interval. */
    public static void tickRipples() {
        if (RIPPLES.isEmpty()) return;
        WNConfig c = WNConfig.I;
        for (Iterator<Ripple> it = RIPPLES.iterator(); it.hasNext(); ) {
            Ripple r = it.next();
            r.age++;
            if (r.age > RIPPLE_LIFE) { it.remove(); continue; }
            double radius = c.rippleRadius * r.age / (double) RIPPLE_LIFE;
            int points = 6 + (int) (radius * 6);
            for (int k = 0; k < points; k++) {
                double a = Math.PI * 2 * k / points;
                Budget.emit(ParticleTypes.BUBBLE_POP, r.x + Math.cos(a) * radius, r.y + 0.02,
                        r.z + Math.sin(a) * radius, 0, 0, 0);
            }
        }
    }

    public static void clearRipples() { RIPPLES.clear(); }

    private static boolean fallingWater(FluidState f) {
        return f.is(FluidTags.WATER) && !f.isSource() && f.hasProperty(FlowingFluid.FALLING)
                && f.getValue(FlowingFluid.FALLING);
    }

    private static void water(WNConfig c) {
        if (!(c.rainRipples || c.ambientRipples || c.shoreFoam || c.surfaceBubbles || c.waterfallMist)) return;
        int attempts = Budget.scale(30);
        int R = c.waterRadius;
        boolean wet = Env.raining || Env.thundering;
        for (int i = 0; i < attempts; i++) {
            int x = (int) Math.floor(Env.px) + rnd(R);
            int z = (int) Math.floor(Env.pz) + rnd(R);
            int y = Env.topY(x, z) - 1;
            FluidState f = Env.level.getFluidState(Env.P.set(x, y, z));
            if (!f.is(FluidTags.WATER)) continue;

            // Waterfall: walk down to the base of a falling column.
            if (fallingWater(f)) {
                if (!c.waterfallMist) continue;
                int by = y;
                for (int d = 0; d < 48; d++) {
                    FluidState below = Env.level.getFluidState(Env.P.set(x, by - 1, z));
                    if (!fallingWater(below)) break;
                    by--;
                }
                if (Env.rng.nextDouble() < c.mistDensity / 100.0 * 0.8) {
                    Budget.emit(ParticleTypes.CLOUD, x + 0.5 + (Env.rng.nextDouble() - 0.5) * 0.8, by + 0.3,
                            z + 0.5 + (Env.rng.nextDouble() - 0.5) * 0.8, 0, 0.03, 0);
                    Budget.emit(ParticleTypes.SPLASH, x + 0.5, by + 0.5, z + 0.5, 0, 0.1, 0);
                }
                continue;
            }

            double sy = y + 0.9;
            double fx = x + Env.rng.nextDouble(), fz = z + Env.rng.nextDouble();

            if (wet && c.rainRipples && Env.level.canSeeSky(Env.P.set(x, y + 1, z))
                    && Env.rng.nextDouble() < c.rippleFrequency / 100.0 * 0.12) {
                addRipple(fx, sy, fz);
            } else if (!wet && c.ambientRipples && Env.rng.nextDouble() < c.rippleFrequency / 100.0 * 0.04) {
                addRipple(fx, sy, fz);
            }

            if (c.surfaceBubbles && Env.rng.nextDouble() < c.bubbleDensity / 100.0 * 0.03) {
                Budget.emit(ParticleTypes.BUBBLE_POP, fx, sy + 0.05, fz, 0, 0, 0);
            }

            if (c.shoreFoam && f.isSource() && Env.rng.nextDouble() < c.foamDensity / 100.0) {
                Holder<Biome> b = Env.biomeAt(x, y, z);
                if (Env.shore(b)) {
                    int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    for (int[] d : dirs) {
                        BlockPos n = new BlockPos(x + d[0], y, z + d[1]);
                        if (Env.level.getFluidState(n).is(FluidTags.WATER)) continue;
                        Budget.emit(dust(0xF4FBFF, 0.45f), x + 0.5 + d[0] * 0.45 + (Env.rng.nextDouble() - 0.5) * 0.4,
                                sy + 0.05, z + 0.5 + d[1] * 0.45 + (Env.rng.nextDouble() - 0.5) * 0.4,
                                Env.windX, 0, Env.windZ);
                        break;
                    }
                }
            }
        }
    }

    private static void underwater(WNConfig c) {
        if (!Env.player.isUnderWater()) return;
        double d = c.underwaterDensity / 100.0;
        if (c.underwaterBubbles) {
            int n = Budget.scale(d * 2);
            for (int i = 0; i < n; i++) {
                Budget.emit(ParticleTypes.BUBBLE, Env.px + (Env.rng.nextDouble() - 0.5) * 8,
                        Env.py + 0.5 + (Env.rng.nextDouble() - 0.5) * 4, Env.pz + (Env.rng.nextDouble() - 0.5) * 8,
                        0, 0.03, 0);
            }
        }
        if (c.underwaterMotes) {
            int n = Budget.scale(d * 6);
            for (int i = 0; i < n; i++) {
                Budget.emit(ParticleTypes.UNDERWATER, Env.px + (Env.rng.nextDouble() - 0.5) * 12,
                        Env.py + 1 + (Env.rng.nextDouble() - 0.5) * 6, Env.pz + (Env.rng.nextDouble() - 0.5) * 12,
                        0, 0, 0);
            }
        }
    }

    // =============================================================== forest atmosphere
    private static void forest(WNConfig c) {
        int R = c.forestRadius;
        if (c.ambientFireflies && Env.night && !Env.raining) {
            int n = Budget.scale(c.fireflyGlowDensity / 100.0 * 3);
            for (int i = 0; i < n; i++) {
                int x = (int) Math.floor(Env.px) + rnd(R);
                int z = (int) Math.floor(Env.pz) + rnd(R);
                int gy = Env.groundY(x, z);
                Holder<Biome> b = Env.biomeAt(x, gy, z);
                if (!(Env.forest(b) || Env.swamp(b) || Env.meadow(b))) continue;
                Budget.emit(ParticleTypes.FIREFLY, x + Env.rng.nextDouble(), gy + 0.5 + Env.rng.nextDouble() * 2.5,
                        z + Env.rng.nextDouble(), 0, 0, 0);
            }
        }

        if (c.dustMotes && Env.day && !Env.raining && !Env.thundering) {
            int n = Budget.scale(c.dustMoteDensity / 100.0 * 4);
            for (int i = 0; i < n; i++) {
                int x = (int) Math.floor(Env.px) + rnd(R);
                int z = (int) Math.floor(Env.pz) + rnd(R);
                int gy = Env.groundY(x, z);
                int y = gy + 1 + Env.rng.nextInt(3);
                if (!Env.level.getBlockState(Env.P.set(x, y, z)).isAir()) continue;
                boolean canopy = false;
                for (int dy = 1; dy <= 8; dy++) {
                    if (Env.level.getBlockState(Env.P.set(x, y + dy, z)).is(BlockTags.LEAVES)) { canopy = true; break; }
                }
                if (!canopy) continue;
                Budget.emit(dust(0xFFE9A8, 0.25f), x + Env.rng.nextDouble(), y + Env.rng.nextDouble(),
                        z + Env.rng.nextDouble(), Env.windX, 0.002, Env.windZ);
            }
        }

        if (c.swampSpores) {
            int n = Budget.scale(c.sporeDensity / 100.0 * 4);
            for (int i = 0; i < n; i++) {
                int x = (int) Math.floor(Env.px) + rnd(R);
                int z = (int) Math.floor(Env.pz) + rnd(R);
                int gy = Env.groundY(x, z);
                if (!Env.swamp(Env.biomeAt(x, gy, z))) continue;
                Budget.emit(dust(0x8DB04A, 0.35f), x + Env.rng.nextDouble(), gy + 0.3 + Env.rng.nextDouble() * 1.5,
                        z + Env.rng.nextDouble(), Env.windX * 2, 0.006, Env.windZ * 2);
            }
        }
    }

    // =============================================================== biome effects
    private static void biomeFx(WNConfig c) {
        Holder<Biome> here = Env.biomeAt((int) Math.floor(Env.px), (int) Math.floor(Env.py), (int) Math.floor(Env.pz));

        if (c.mountainWind && (Env.mountain(here) || Env.py >= c.windMinY)) {
            int n = Budget.scale(c.windParticleDensity / 100.0 * 3);
            for (int i = 0; i < n; i++) {
                Budget.emit(dust(0xFFFFFF, 0.5f), Env.px + (Env.rng.nextDouble() - 0.5) * 24,
                        Env.py + (Env.rng.nextDouble() - 0.3) * 8, Env.pz + (Env.rng.nextDouble() - 0.5) * 24,
                        Env.windX * 14, 0.0, Env.windZ * 14);
            }
        }

        if (c.desertDust && Env.arid(here) && !Env.raining) {
            int n = Budget.scale(c.desertDustDensity / 100.0 * 3);
            for (int i = 0; i < n; i++) {
                int x = (int) Math.floor(Env.px) + rnd(16);
                int z = (int) Math.floor(Env.pz) + rnd(16);
                int gy = Env.groundY(x, z);
                Budget.emit(dust(0xD9C28A, 0.5f), x + Env.rng.nextDouble(), gy + 0.2 + Env.rng.nextDouble(),
                        z + Env.rng.nextDouble(), Env.windX * 10, 0.0, Env.windZ * 10);
            }
        }
    }

    // =============================================================== weather and winter snow
    private static void weather(WNConfig c) {
        Holder<Biome> here = Env.biomeAt((int) Math.floor(Env.px), (int) Math.floor(Env.py), (int) Math.floor(Env.pz));
        boolean precip = Env.raining || Env.thundering;

        double density = 0;
        if (c.snowBoost && precip && Env.snowy(here)) density = c.snowDensity / 100.0;
        else if (c.winterSnowfall && Env.season == Season.WINTER && !precip && !Env.warm(here) && !Env.swamp(here)) {
            density = c.winterSnowDensity / 100.0 * Env.seasonScale();
        }
        if (density <= 0) return;

        int n = Budget.scale(density * 6);
        for (int i = 0; i < n; i++) {
            double x = Env.px + (Env.rng.nextDouble() - 0.5) * 28;
            double y = Env.py + 2 + Env.rng.nextDouble() * 8;
            double z = Env.pz + (Env.rng.nextDouble() - 0.5) * 28;
            if (!Env.level.canSeeSky(Env.P.set((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)))) continue;
            Budget.emit(ParticleTypes.SNOWFLAKE, x, y, z, Env.windX * 3, -0.05, Env.windZ * 3);
        }
    }

    // =============================================================== sounds
    private static void sounds(WNConfig c) {
        if (!c.ambientSounds || c.soundVolume <= 0) return;
        if (Env.tick % 20 != 0) return;
        if (Env.rng.nextDouble() > c.soundFrequency / 100.0 * 0.25) return;
        float vol = c.soundVolume / 100f;
        int px = (int) Math.floor(Env.px), py = (int) Math.floor(Env.py), pz = (int) Math.floor(Env.pz);
        Holder<Biome> here = Env.biomeAt(px, py, pz);

        if (c.beeSounds && Env.day && !Env.raining) {
            for (int i = 0; i < 12; i++) {
                int x = px + rnd(6), y = py + rnd(3), z = pz + rnd(6);
                if (Env.level.getBlockState(Env.P.set(x, y, z)).is(BlockTags.FLOWERS)) {
                    play(SoundEvents.BEE_LOOP, x + 0.5, y + 0.5, z + 0.5, 0.25f * vol, 1.0f);
                    return;
                }
            }
        }
        if (c.frogSounds && Env.night && Env.swamp(here)) {
            play(SoundEvents.FROG_AMBIENT, Env.px + rnd(8), Env.py, Env.pz + rnd(8), 0.4f * vol, 1.0f);
            return;
        }
        if (c.tropicalBirds && Env.day && !Env.raining && Env.jungle(here)) {
            play(SoundEvents.PARROT_AMBIENT, Env.px + rnd(14), Env.py + 6, Env.pz + rnd(14), 0.3f * vol,
                    0.9f + Env.rng.nextFloat() * 0.3f);
        }
    }

    private static void play(SoundEvent s, double x, double y, double z, float vol, float pitch) {
        Env.level.playLocalSound(x, y, z, s, SoundSource.AMBIENT, vol, pitch, false);
    }

    private Nature() { }
}
