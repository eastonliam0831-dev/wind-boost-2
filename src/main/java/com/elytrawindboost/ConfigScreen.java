package com.elytrawindboost;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private static final int COL_W = 150;
    private static final int GAP = 10;
    private static final int STEP = 22;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Elytra Wind Boost"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModConfig c = ModConfig.get();
        int left = this.width / 2 - COL_W - GAP / 2;
        int right = this.width / 2 + GAP / 2;
        int y = 34;

        int titleW = this.font.width(this.title);
        addRenderableWidget(new StringWidget(this.width / 2 - titleW / 2, 14, titleW, 9, this.title, this.font));

        // Left column: toggles
        addRenderableWidget(toggle(left, y, "Mod enabled", () -> c.enabled, v -> c.enabled = v));
        addRenderableWidget(toggle(left, y + STEP, "Need wind charge", () -> c.requireWindCharge, v -> c.requireWindCharge = v));
        addRenderableWidget(handButton(left, y + STEP * 2, c));
        addRenderableWidget(toggle(left, y + STEP * 3, "Only while use key held", () -> c.requireUseKey, v -> c.requireUseKey = v));
        addRenderableWidget(toggle(left, y + STEP * 4, "Water counts as ground", () -> c.waterCountsAsGround, v -> c.waterCountsAsGround = v));
        addRenderableWidget(toggle(left, y + STEP * 5, "Particles", () -> c.particles, v -> c.particles = v));
        addRenderableWidget(toggle(left, y + STEP * 6, "Sound", () -> c.sound, v -> c.sound = v));

        // Right column: sliders
        addRenderableWidget(new Slider(right, y, "Max height", 1, 256, c.maxHeight, "%.1f blocks", v -> c.maxHeight = v));
        addRenderableWidget(new Slider(right, y + STEP, "Boost strength", 0.02, 50, c.boostStrength, "%.2f", v -> c.boostStrength = v));
        addRenderableWidget(new Slider(right, y + STEP * 2, "Pulse interval", 1, 20, c.intervalTicks, "%.0f ticks", v -> c.intervalTicks = (int) Math.round(v)));
        addRenderableWidget(new Slider(right, y + STEP * 3, "Max speed", 0.5, 100, c.maxSpeed, "%.2f b/t", v -> c.maxSpeed = v));
        addRenderableWidget(new Slider(right, y + STEP * 4, "Steering", 0, 1, c.steering, "%.2f", v -> c.steering = v));
        addRenderableWidget(new Slider(right, y + STEP * 5, "Lift", 0, 5, c.lift, "%.3f", v -> c.lift = v));
        addRenderableWidget(new Slider(right, y + STEP * 6, "Sound volume", 0, 1, c.soundVolume, "%.2f", v -> c.soundVolume = v));

        int bottom = this.height - 28;
        addRenderableWidget(Button.builder(Component.literal("Reset to defaults"), b -> {
            ModConfig.resetToDefaults();
            this.rebuildWidgets();
        }).bounds(this.width / 2 - 155, bottom, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(this.width / 2 + 5, bottom, 150, 20).build());
    }

    @Override
    public void onClose() {
        ModConfig.save();
        this.minecraft.gui.setScreen(parent);
    }

    // ---- widget helpers ----

    private static Component onOff(String label, boolean value) {
        return Component.literal(label + ": " + (value ? "ON" : "OFF"));
    }

    private Button toggle(int x, int y, String label, BooleanSupplier get, Consumer<Boolean> set) {
        return Button.builder(onOff(label, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(onOff(label, get.getAsBoolean()));
            ModConfig.save();
        }).bounds(x, y, COL_W, 20).build();
    }

    private static Component handText(ModConfig.HandMode mode) {
        String name = switch (mode) {
            case EITHER -> "Either hand";
            case MAIN_HAND -> "Main hand";
            case OFF_HAND -> "Off hand";
        };
        return Component.literal("Wind charge in: " + name);
    }

    private Button handButton(int x, int y, ModConfig c) {
        return Button.builder(handText(c.hand), b -> {
            ModConfig.HandMode[] all = ModConfig.HandMode.values();
            c.hand = all[(c.hand.ordinal() + 1) % all.length];
            b.setMessage(handText(c.hand));
            ModConfig.save();
        }).bounds(x, y, COL_W, 20).build();
    }

    private static class Slider extends AbstractSliderButton {
        private final String label;
        private final double min;
        private final double max;
        private final String format;
        private final DoubleConsumer setter;

        Slider(int x, int y, String label, double min, double max, double current, String format, DoubleConsumer setter) {
            super(x, y, COL_W, 20, Component.empty(), Math.cbrt(Math.max(0.0, Math.min(1.0, (current - min) / (max - min)))));
            this.label = label;
            this.min = min;
            this.max = max;
            this.format = format;
            this.setter = setter;
            updateMessage();
        }

        private double actual() {
            return min + (max - min) * this.value * this.value * this.value;
        }

        @Override
        protected void updateMessage() {
            if (label == null) return; // called from the super constructor before fields are set
            setMessage(Component.literal(label + ": " + String.format(format, actual())));
        }

        @Override
        protected void applyValue() {
            setter.accept(actual());
            ModConfig.save();
        }
    }
}
