package dev.totemcharm;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ConfigScreen extends Screen {
    public static final int[] TINTS = {0xFFFFFF, 0xFF6666, 0xFFB347, 0xFFF066, 0x77EE77, 0x66CCFF, 0xBB88FF};
    private static final String[] TINT_NAMES = {"None", "Red", "Orange", "Yellow", "Green", "Blue", "Purple"};

    private int slot;

    public ConfigScreen() {
        super(Component.literal("Totem Charm"));
    }

    @Override
    protected void init() {
        slot = 0;
        Config c = Config.INSTANCE;

        toggle("Enabled", () -> c.enabled, v -> c.enabled = v);
        number("Size", () -> c.size, v -> c.size = v, 0.05f, 0.1f, 1.5f);
        number("Thickness", () -> c.thickness, v -> c.thickness = v, 1f, 1f, 12f);
        number("Left/right", () -> c.x, v -> c.x = v, 0.05f, -1f, 1f);
        number("Up/down", () -> c.y, v -> c.y = v, 0.05f, -1f, 1f);
        number("Near/far", () -> c.z, v -> c.z = v, 0.05f, -1f, 1f);
        number("Tilt", () -> c.tilt, v -> c.tilt = v, 15f, -180f, 180f);
        number("Spin", () -> c.spin, v -> c.spin = v, 0.25f, -4f, 4f);
        number("Bob", () -> c.bob, v -> c.bob = v, 0.25f, 0f, 3f);
        number("Pulse", () -> c.pulse, v -> c.pulse = v, 0.25f, 0f, 3f);
        number("Wobble", () -> c.wobble, v -> c.wobble = v, 0.25f, 0f, 3f);
        toggle("Full bright", () -> c.glow, v -> c.glow = v);
        toggle("Rainbow", () -> c.rainbow, v -> c.rainbow = v);
        button("Tint: " + TINT_NAMES[Math.floorMod(c.tint, TINTS.length)],
                () -> c.tint = (Math.floorMod(c.tint, TINTS.length) + 1) % TINTS.length);
        button("Reload totem.png", CharmModel::reload);
        button("Reset all", () -> Config.INSTANCE = new Config());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 75, height - 26, 150, 20).build());
    }

    // Two columns of 150px cells.
    private int cellX() {
        return width / 2 - 154 + (slot % 2) * 158;
    }

    private int cellY() {
        return 24 + (slot / 2) * 21;
    }

    private void button(String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            action.run();
            rebuildWidgets();
        }).bounds(cellX(), cellY(), 150, 20).build());
        slot++;
    }

    private void toggle(String name, Supplier<Boolean> get, Consumer<Boolean> set) {
        button(name + ": " + (get.get() ? "On" : "Off"), () -> set.accept(!get.get()));
    }

    private void number(String name, Supplier<Float> get, Consumer<Float> set,
                        float step, float min, float max) {
        int x = cellX(), y = cellY();
        String label = name + ": " + String.format(Locale.ROOT, "%.2f", get.get());
        step(x, y, "-", get, set, -step, min, max);
        Button middle = Button.builder(Component.literal(label), b -> {}).bounds(x + 22, y, 106, 20).build();
        middle.active = false;
        addRenderableWidget(middle);
        step(x + 130, y, "+", get, set, step, min, max);
        slot++;
    }

    private void step(int x, int y, String text, Supplier<Float> get, Consumer<Float> set,
                      float delta, float min, float max) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> {
            float next = Math.round((get.get() + delta) * 100f) / 100f;
            set.accept(Math.max(min, Math.min(max, next)));
            rebuildWidgets();
        }).bounds(x, y, 20, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 9, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        Config.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
