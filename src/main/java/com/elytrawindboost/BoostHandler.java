package com.elytrawindboost;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class BoostHandler {
    private static int cooldown = 0;

    private BoostHandler() {}

    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        ModConfig cfg = ModConfig.get();
        if (player == null || mc.level == null || !cfg.enabled) return;

        if (cooldown > 0) cooldown--;

        if (!player.isFallFlying()) {
            cooldown = 0;
            return;
        }
        if (cfg.requireWindCharge && !holdingWindCharge(player, cfg)) return;
        if (cfg.requireUseKey && !mc.options.keyUse.isDown()) return;
        if (cooldown > 0) return;
        if (!nearGround(player, mc.level, cfg)) return;

        boost(player, cfg);
        cooldown = cfg.intervalTicks;
    }

    private static boolean holdingWindCharge(LocalPlayer p, ModConfig cfg) {
        boolean main = p.getMainHandItem().is(Items.WIND_CHARGE);
        boolean off = p.getOffhandItem().is(Items.WIND_CHARGE);
        return switch (cfg.hand) {
            case MAIN_HAND -> main;
            case OFF_HAND -> off;
            case EITHER -> main || off;
        };
    }

    private static boolean nearGround(LocalPlayer p, Level level, ModConfig cfg) {
        Vec3 from = p.position();
        Vec3 to = from.add(0.0, -cfg.maxHeight, 0.0);
        ClipContext.Fluid fluid = cfg.waterCountsAsGround ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE;
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, fluid, p));
        return hit.getType() == HitResult.Type.BLOCK;
    }

    private static void boost(LocalPlayer p, ModConfig cfg) {
        Vec3 velocity = p.getDeltaMovement();
        Vec3 look = p.getLookAngle();
        double speed = velocity.length();

        // Heading: blend the current direction toward where the player is looking,
        // so the boost follows turns instead of pushing in a fixed straight line.
        Vec3 heading = speed > 1.0E-4 ? velocity.scale(1.0 / speed) : look;
        Vec3 newHeading = heading.lerp(look, cfg.steering);
        newHeading = newHeading.lengthSqr() < 1.0E-6 ? look : newHeading.normalize();

        // Speed: add the boost but never push past max speed (and never slow down a faster dive).
        double newSpeed = speed >= cfg.maxSpeed ? speed : Math.min(speed + cfg.boostStrength, cfg.maxSpeed);

        p.setDeltaMovement(newHeading.scale(newSpeed).add(0.0, cfg.lift, 0.0));

        Level level = p.level();
        if (cfg.particles) {
            level.addParticle(ParticleTypes.GUST, p.getX(), p.getY(), p.getZ(), 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.CLOUD, p.getX(), p.getY(), p.getZ(), 0.0, 0.0, 0.0);
        }
        if (cfg.sound && cfg.soundVolume > 0.0) {
            level.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.WIND_CHARGE_BURST.value(),
                    SoundSource.PLAYERS, (float) cfg.soundVolume, 1.0F, false);
        }
    }
}
