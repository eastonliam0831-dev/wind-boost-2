package com.elytrawindboost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class ElytraWindBoostClient implements ClientModInitializer {
    public static final String MOD_ID = "elytrawindboost";

    @Override
    public void onInitializeClient() {
        ModConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(BoostHandler::tick);
    }
}
