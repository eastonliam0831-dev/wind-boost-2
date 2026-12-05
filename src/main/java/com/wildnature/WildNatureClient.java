package com.wildnature;

import com.wildnature.config.WNConfig;
import com.wildnature.critters.Critters;
import com.wildnature.fx.Budget;
import com.wildnature.fx.Env;
import com.wildnature.fx.Nature;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ParticleStatus;

public final class WildNatureClient implements ClientModInitializer {
    public static final String MOD_ID = "wildnature";
    private static int tick;

    @Override
    public void onInitializeClient() {
        WNConfig.load();
        for (Critters.Def d : Critters.DEFS) Critters.cfg(d);   // make sure every species has a config entry
        WNConfig.save();
        ClientTickEvents.END_CLIENT_TICK.register(WildNatureClient::onTick);
        System.out.println("[WildNature] Loaded. Cosy Critters detected: " + Critters.cosyCrittersLoaded());
    }

    private static void onTick(Minecraft mc) {
        WNConfig c = WNConfig.I;
        ClientLevel level = mc.level;
        LocalPlayer p = mc.player;
        if (!c.enabled || level == null || p == null) {
            Nature.clearRipples();
            Critters.clear();
            return;
        }
        if (mc.isPaused()) return;
        if (c.respectVanillaParticleSetting && mc.options.particles().get() == ParticleStatus.MINIMAL) return;
        if (c.disableInSpectator && p.isSpectator()) return;

        tick++;
        Env.update(level, p, tick);
        Budget.begin();
        if (tick % Math.max(1, c.updateInterval) == 0) Nature.run();
        Nature.tickRipples();
        Critters.tick();

        if (c.verboseLogging && tick % 200 == 0) {
            System.out.println("[WildNature] particles in last 10s: " + Budget.emittedThisSecond
                    + ", critters: " + Critters.activeCount() + ", season: " + Env.season
                    + ", day=" + Env.day + " night=" + Env.night);
            Budget.emittedThisSecond = 0;
        }
    }
}
