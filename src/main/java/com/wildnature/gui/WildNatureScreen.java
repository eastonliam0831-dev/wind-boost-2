package com.wildnature.gui;

import com.wildnature.config.Presets;
import com.wildnature.config.WNConfig;
import com.wildnature.config.WNConfig.Opt;
import com.wildnature.config.WNConfig.SpeciesConfig;
import com.wildnature.config.WNConfig.TimeMode;
import com.wildnature.critters.Critters;
import com.wildnature.fx.Env;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

/**
 * Config screen generated from the @Opt fields in WNConfig, so every control is bound to a real setting.
 * Left: category list. Right: paged options for the selected category.
 */
public final class WildNatureScreen extends Screen {
    private static final int ROW = 24;
    private final Screen parent;
    private String cat = "overview";
    private int page = 0;

    public WildNatureScreen(Screen parent) {
        super(Component.literal("WildNature Ultimate"));
        this.parent = parent;
    }

    // ------------------------------------------------------------------ widgets
    private static final class Slider extends AbstractSliderButton {
        private final String label;
        private final double min, max, step;
        private final boolean integer;
        private final DoubleConsumer setter;

        Slider(int x, int y, int w, String label, double min, double max, double step, boolean integer,
               DoubleSupplier getter, DoubleConsumer setter) {
            super(x, y, w, 20, Component.empty(), (getter.getAsDouble() - min) / (max - min));
            this.label = label; this.min = min; this.max = max; this.step = step;
            this.integer = integer; this.setter = setter;
            updateMessage();
        }

        private double current() {
            double v = min + this.value * (max - min);
            v = Math.round(v / step) * step;
            return Math.max(min, Math.min(max, v));
        }

        @Override
        protected void updateMessage() {
            double v = current();
            String s = integer ? Integer.toString((int) Math.round(v)) : String.format("%.2f", v);
            setMessage(Component.literal(label + ": " + s));
        }

        @Override
        protected void applyValue() {
            setter.accept(current());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void addOption(Field f, Opt o, int x, int y, int w) {
        WNConfig cfg = WNConfig.I;
        Class<?> t = f.getType();
        try {
            if (t == boolean.class) {
                addRenderableWidget(Button.builder(label(o.name(), f.getBoolean(cfg) ? "ON" : "OFF"), b -> {
                    try {
                        f.setBoolean(WNConfig.I, !f.getBoolean(WNConfig.I));
                        b.setMessage(label(o.name(), f.getBoolean(WNConfig.I) ? "ON" : "OFF"));
                    } catch (IllegalAccessException ignored) { }
                }).bounds(x, y, w, 20).build());
            } else if (t == int.class) {
                addRenderableWidget(new Slider(x, y, w, o.name(), o.min(), o.max(), 1, true,
                        () -> { try { return f.getInt(WNConfig.I); } catch (IllegalAccessException e) { return o.min(); } },
                        v -> { try { f.setInt(WNConfig.I, (int) Math.round(v)); } catch (IllegalAccessException ignored) { } }));
            } else if (t == double.class) {
                addRenderableWidget(new Slider(x, y, w, o.name(), o.min(), o.max(), o.step(), false,
                        () -> { try { return f.getDouble(WNConfig.I); } catch (IllegalAccessException e) { return o.min(); } },
                        v -> { try { f.setDouble(WNConfig.I, v); } catch (IllegalAccessException ignored) { } }));
            } else if (t.isEnum()) {
                Object[] values = t.getEnumConstants();
                addRenderableWidget(Button.builder(label(o.name(), String.valueOf(f.get(cfg))), b -> {
                    try {
                        Object cur = f.get(WNConfig.I);
                        Object next = values[(((Enum) cur).ordinal() + 1) % values.length];
                        f.set(WNConfig.I, next);
                        b.setMessage(label(o.name(), String.valueOf(next)));
                    } catch (IllegalAccessException ignored) { }
                }).bounds(x, y, w, 20).build());
            }
        } catch (IllegalAccessException ignored) { }
    }

    private static Component label(String name, String value) {
        return Component.literal(name + ": " + value);
    }

    // ------------------------------------------------------------------ layout
    @Override
    protected void init() {
        List<String> ids = new ArrayList<>(WNConfig.CATS.keySet());
        int top = 38;
        int gap = Math.max(14, Math.min(22, (this.height - top - 36) / ids.size()));
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            String title = (id.equals(cat) ? "> " : "") + WNConfig.CATS.get(id);
            addRenderableWidget(Button.builder(Component.literal(title), b -> {
                cat = id; page = 0; rebuildWidgets();
            }).bounds(8, top + i * gap, 132, gap - 2).build());
        }

        int x0 = 152;
        int areaW = this.width - x0 - 12;
        int rows = Math.max(1, (this.height - top - 40) / ROW);

        int total;
        switch (cat) {
            case "critters" -> total = Critters.DEFS.size();
            case "presets" -> total = Presets.ALL.size() + 1;
            default -> total = WNConfig.optFields(cat).size();
        }
        int pages = Math.max(1, (total + rows - 1) / rows);
        page = Math.min(page, pages - 1);
        int from = page * rows, to = Math.min(total, from + rows);

        int y = top;
        if (cat.equals("critters")) {
            int w = Math.min(areaW, 560);
            int wToggle = (int) (w * 0.34), wMax = (int) (w * 0.22), wSpeed = (int) (w * 0.24), wTime = w - wToggle - wMax - wSpeed - 6;
            for (int i = from; i < to; i++) {
                Critters.Def d = Critters.DEFS.get(i);
                SpeciesConfig sc = Critters.cfg(d);
                int x = x0;
                addRenderableWidget(Button.builder(label(d.name(), sc.enabled ? "ON" : "OFF"), b -> {
                    sc.enabled = !sc.enabled;
                    b.setMessage(label(d.name(), sc.enabled ? "ON" : "OFF"));
                }).bounds(x, y, wToggle, 20).build());
                x += wToggle + 2;
                addRenderableWidget(new Slider(x, y, wMax, "Max", 0, 20, 1, true, () -> sc.max, v -> sc.max = (int) Math.round(v)));
                x += wMax + 2;
                addRenderableWidget(new Slider(x, y, wSpeed, "Speed", 0.25, 3, 0.05, false, () -> sc.speed, v -> sc.speed = v));
                x += wSpeed + 2;
                addRenderableWidget(Button.builder(Component.literal(timeLabel(sc.time)), b -> {
                    TimeMode[] v = TimeMode.values();
                    sc.time = v[(sc.time.ordinal() + 1) % v.length];
                    b.setMessage(Component.literal(timeLabel(sc.time)));
                }).bounds(x, y, wTime, 20).build());
                y += ROW;
            }
        } else if (cat.equals("presets")) {
            int w = Math.min(areaW, 300);
            List<Map.Entry<String, Runnable>> entries = new ArrayList<>(Presets.ALL.entrySet());
            for (int i = from; i < to; i++) {
                if (i < entries.size()) {
                    String name = entries.get(i).getKey();
                    addRenderableWidget(Button.builder(Component.literal("Apply: " + name), b -> {
                        Presets.apply(name); rebuildWidgets();
                    }).bounds(x0, y, w, 20).build());
                } else {
                    addRenderableWidget(Button.builder(Component.literal("Reset EVERYTHING to defaults"), b -> {
                        WNConfig.resetAll();
                        Critters.DEFS.forEach(Critters::cfg);
                        rebuildWidgets();
                    }).bounds(x0, y, w, 20).build());
                }
                y += ROW;
            }
        } else {
            List<Field> fields = WNConfig.optFields(cat);
            int w = Math.min(areaW, 320);
            for (int i = from; i < to; i++) {
                Field f = fields.get(i);
                addOption(f, f.getAnnotation(Opt.class), x0, y, w);
                y += ROW;
            }
        }

        int by = this.height - 28;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> { page = Math.max(0, page - 1); rebuildWidgets(); })
                .bounds(x0, by, 24, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> { page = Math.min(pages - 1, page + 1); rebuildWidgets(); })
                .bounds(x0 + 26, by, 24, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Reset this page's category"), b -> {
            WNConfig.resetCategory(cat);
            Critters.DEFS.forEach(Critters::cfg);
            rebuildWidgets();
        }).bounds(x0 + 56, by, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(this.width - 112, by, 100, 20).build());
    }

    private static String timeLabel(TimeMode m) {
        return switch (m) { case DAY -> "Day"; case NIGHT -> "Night"; case BOTH -> "Day+Night"; };
    }

    @Override
    public void onClose() {
        WNConfig.save();
        this.minecraft.gui.setScreen(parent);
    }

    // ------------------------------------------------------------------ painting
    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);

        // Header band and a softly pulsing accent line. Drawn only where no widget lives.
        int pulse = (int) (150 + 60 * Math.sin(System.currentTimeMillis() / 700.0));
        g.fill(0, 0, this.width, 30, 0xE0102A16);
        g.fill(0, 30, this.width, 32, 0xFF000000 | (0x30 << 16) | (pulse << 8) | 0x40);
        g.text(this.font, "WildNature Ultimate", 12, 11, 0xFFB6F2A0, true);
        g.text(this.font, WNConfig.CATS.get(cat), 152, 11, 0xFFE6F7DA, false);

        // Column divider
        g.fill(144, 36, 145, this.height - 34, 0x806FBF5A);

        int x = 152, y = this.height - 42;
        if (cat.equals("overview")) {
            int ty = 44;
            String[] lines = {
                    "Client-side only. Nothing here needs a server or other players to have the mod.",
                    "Cosy Critters detected: " + (Critters.cosyCrittersLoaded() ? "yes" : "no"),
                    "Active critters right now: " + Critters.activeCount(),
                    "Current season: " + (Env.level == null ? "(join a world)" : Env.season.name()),
                    "Every control in these pages is bound to a real setting; changes save when you press Done.",
            };
            for (String s : lines) { g.text(this.font, s, x, ty, 0xFFCFE8C4, false); ty += 14; }
        }
        if (cat.equals("critters")) {
            g.text(this.font, "Per species: enable, max visible, speed, and when it appears.", x, y, 0xFF9FD08F, false);
        }
    }
}
