package com.wildnature.fx;

import com.wildnature.config.WNConfig;
import net.minecraft.core.particles.ParticleOptions;

/** Scales and caps every particle WildNature emits. */
public final class Budget {
    private static int left;
    private static double mult = 1.0;
    public static int emittedThisSecond;

    public static void begin() {
        WNConfig c = WNConfig.I;
        left = c.particleCap;
        mult = c.particleMultiplier / 100.0;
    }

    /** Scales an average event count by the performance multiplier, rounding probabilistically. */
    public static int scale(double base) {
        double v = base * mult;
        int n = (int) v;
        if (Env.rng.nextDouble() < v - n) n++;
        return n;
    }

    public static boolean has() {
        return left > 0;
    }

    public static void emit(ParticleOptions o, double x, double y, double z, double vx, double vy, double vz) {
        if (left <= 0) return;
        left--;
        emittedThisSecond++;
        Env.level.addParticle(o, x, y, z, vx, vy, vz);
    }

    private Budget() { }
}
