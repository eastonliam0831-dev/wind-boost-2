package com.elytrawindboost;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    public enum HandMode { EITHER, MAIN_HAND, OFF_HAND }

    // ---- Settings (defaults) ----
    public boolean enabled = true;
    public boolean requireWindCharge = true;
    public HandMode hand = HandMode.EITHER;
    public boolean requireUseKey = false;
    public boolean waterCountsAsGround = true;
    public double maxHeight = 4.0;       // blocks above ground that still count as "close"
    public double boostStrength = 0.12;  // speed added per pulse (blocks/tick)
    public int intervalTicks = 6;        // ticks between pulses
    public double maxSpeed = 1.8;        // boost never pushes you past this (blocks/tick)
    public double steering = 0.20;       // 0 = keep heading, 1 = snap to where you look
    public double lift = 0.02;           // small upward nudge per pulse so you don't scrape the ground
    public boolean particles = true;
    public boolean sound = true;
    public double soundVolume = 0.5;

    // ---- Load / save ----
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("elytrawindboost.json");
    private static ModConfig instance = new ModConfig();

    public static ModConfig get() {
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                ModConfig loaded = GSON.fromJson(Files.readString(FILE), ModConfig.class);
                if (loaded != null) instance = loaded;
            }
        } catch (Exception e) {
            System.err.println("[ElytraWindBoost] Could not read config, using defaults: " + e);
        }
        instance.sanitize();
        save();
    }

    public static void save() {
        instance.sanitize();
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[ElytraWindBoost] Could not save config: " + e);
        }
    }

    public static void resetToDefaults() {
        instance = new ModConfig();
        save();
    }

    private void sanitize() {
        if (hand == null) hand = HandMode.EITHER;
        maxHeight = clamp(maxHeight, 1.0, 256.0);
        boostStrength = clamp(boostStrength, 0.01, 50.0);
        intervalTicks = (int) clamp(intervalTicks, 1, 40);
        maxSpeed = clamp(maxSpeed, 0.5, 100.0);
        steering = clamp(steering, 0.0, 1.0);
        lift = clamp(lift, 0.0, 5.0);
        soundVolume = clamp(soundVolume, 0.0, 1.0);
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
