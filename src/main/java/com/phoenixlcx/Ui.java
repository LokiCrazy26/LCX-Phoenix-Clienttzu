package com.phoenixlcx;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class Ui {
    public static String t(String tr, String en) {
        return Minecraft.getInstance().options.languageCode.startsWith("tr") ? tr : en;
    }
    static final int[] THEMES = {0xFF6A00, 0xE64C4C, 0xB45CFF, 0x3D8BFF, 0x36C979};
    public static int accent() {
        int i = (int) Config.num("color", 0);
        if (i >= 0 && i < THEMES.length) return 0xFF000000 | THEMES[i];
        return 0xFF000000 | (int) Config.num("r", 255) << 16
                | (int) Config.num("g", 106) << 8 | (int) Config.num("b", 0);
    }
    static int frame() {
        if (!Config.on("rainbow", false)) return accent();
        return java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, 0.85f, 1f);
    }
    // Yuvarlatılmış köşeli kutu
    public static void box(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + h, color);
        g.fill(x, y + 2, x + 2, y + h - 2, color);
        g.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    abstract static class Base extends AbstractWidget {
        float hover;
        Base(int x, int y, int w, int h, String text) { super(x, y, w, h, Component.literal(text)); }
        void background(GuiGraphics g, boolean active) {
            hover += ((isHovered() ? 1 : 0) - hover) * 0.25f;
            if (hover > 0.05f) box(g, getX() - 1, getY() - 1, width + 2, height + 2,
                    (int) (hover * 230) << 24 | frame() & 0xFFFFFF);
            box(g, getX(), getY(), width, height, active ? 0xF0262630 : Config.on("black", false) ? 0xF0000000 : 0xE016161B);
            g.fillGradient(getX() + 2, getY() + 1, getX() + width - 2, getY() + height - 1, 0x1AFFFFFF, 0x00000000);
            g.fill(getX() + 2, getY(), getX() + width - 2, getY() + 1, 0x33FFFFFF);
            if (active) g.fill(getX(), getY() + 3, getX() + 2, getY() + height - 3, accent());
        }
        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
    }

    public static class Btn extends Base {
        private final Runnable action;
        private final ItemStack icon;
        private long pressed;
        BooleanSupplier selected;
        Btn(int x, int y, int w, int h, String text, Item icon, Runnable action) {
            super(x, y, w, h, text);
            this.action = action;
            this.icon = icon == null ? null : new ItemStack(icon);
        }
        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
            boolean on = selected != null && selected.getAsBoolean();
            background(g, on || System.currentTimeMillis() - pressed < 150);
            if (on) g.fill(getX() + 3, getY() + height - 2, getX() + width - 3, getY() + height - 1, accent());
            var font = Minecraft.getInstance().font;
            int ty = getY() + (height - 8) / 2;
            int color = active ? 0xFFFFFFFF : 0xFF66666D;
            if (icon == null) g.drawCenteredString(font, getMessage(), getX() + width / 2, ty, color);
            else {
                g.renderItem(icon, getX() + 5, getY() + (height - 16) / 2);
                g.drawString(font, getMessage(), getX() + 26, ty, color);
            }
        }
        @Override
        public void onClick(MouseButtonEvent e, boolean dbl) {
            pressed = System.currentTimeMillis();
            action.run();
        }
    }

    public static class Toggle extends Base {
        private final BooleanSupplier get;
        private final Runnable flip;
        private float knob = -1;
        Toggle(int x, int y, int w, String text, BooleanSupplier get, Runnable flip) {
            super(x, y, w, 16, text);
            this.get = get;
            this.flip = flip;
        }
        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
            boolean v = get.getAsBoolean();
            background(g, v);
            g.drawString(Minecraft.getInstance().font, getMessage(), getX() + 6, getY() + 4, 0xFFFFFFFF);
            box(g, getX() + width - 26, getY() + 3, 22, 10, v ? accent() : 0xFF3A3A42);
            float target = v ? 1 : 0;
            knob = knob < 0 ? target : knob + (target - knob) * 0.3f;
            box(g, getX() + width - 24 + Math.round(knob * 10), getY() + 4, 8, 8, 0xFFFFFFFF);
        }
        @Override
        public void onClick(MouseButtonEvent e, boolean dbl) { flip.run(); }
    }

    public static class Slider extends Base {
        private final String name;
        private final double min, max, step;
        private final DoubleSupplier get;
        private final Consumer<Double> set;
        Slider(int x, int y, int w, String name, double min, double max, double step,
               DoubleSupplier get, Consumer<Double> set) {
            super(x, y, w, 16, name);
            this.name = name; this.min = min; this.max = max; this.step = step;
            this.get = get; this.set = set;
        }
        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
            background(g, false);
            double v = get.getAsDouble();
            int fill = (int) ((width - 8) * Math.clamp((v - min) / (max - min), 0, 1));
            g.fill(getX() + 4, getY() + 13, getX() + width - 4, getY() + 15, 0xFF3A3A42);
            g.fill(getX() + 4, getY() + 13, getX() + 4 + fill, getY() + 15, accent());
            String text = name + ": " + (step < 1 ? String.format("%.2f", v) : "" + (int) v);
            g.drawString(Minecraft.getInstance().font, text, getX() + 6, getY() + 3, 0xFFFFFFFF);
        }
        private void move(double mx) {
            double f = Math.clamp((mx - getX() - 4) / (width - 8), 0, 1);
            set.accept(min + Math.round(f * (max - min) / step) * step);
        }
        @Override
        public void onClick(MouseButtonEvent e, boolean dbl) { move(e.x()); }
        @Override
        protected void onDrag(MouseButtonEvent e, double dx, double dy) { move(e.x()); }
    }
}
