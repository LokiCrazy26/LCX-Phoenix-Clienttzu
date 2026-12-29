package com.phoenixlcx;

import static com.phoenixlcx.Ui.t;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditor extends Screen {
    private final Screen parent;
    private int drag = -1;
    private double offX, offY;

    public HudEditor(Screen parent) {
        super(Component.literal("HUD Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(new Ui.Btn(width / 2 - 104, height - 24, 100, 18,
                t("Varsayılan", "Reset"), null, () -> Config.reset("hud.")));
        addRenderableWidget(new Ui.Btn(width / 2 + 4, height - 24, 100, 18,
                t("Bitti", "Done"), null, this::onClose));
    }

    private int at(double mx, double my) {
        for (int i = 0; i < PvpHud.IDS.length; i++) {
            int x = PvpHud.x(i, width), y = PvpHud.y(i, height);
            float s = PvpHud.scale(i);
            if (mx >= x && my >= y && mx < x + PvpHud.SIZE[i][0] * s && my < y + PvpHud.SIZE[i][1] * s) return i;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        if (super.mouseClicked(e, dbl)) return true;
        drag = at(e.x(), e.y());
        if (drag < 0) return false;
        offX = e.x() - PvpHud.x(drag, width);
        offY = e.y() - PvpHud.y(drag, height);
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (drag < 0) return super.mouseDragged(e, dx, dy);
        Config.set("hud." + PvpHud.IDS[drag] + ".x", Math.clamp((e.x() - offX) / width, 0, 0.95));
        Config.set("hud." + PvpHud.IDS[drag] + ".y", Math.clamp((e.y() - offY) / height, 0, 0.95));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        drag = -1;
        return super.mouseReleased(e);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int i = at(mx, my);
        if (i < 0) return false;
        Config.set("hud." + PvpHud.IDS[i] + ".s", Math.clamp(PvpHud.scale(i) + Math.signum(sy) * 0.1, 0.5, 2));
        return true;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x55000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        for (int i = 0; i < PvpHud.IDS.length; i++) {
            int x = PvpHud.x(i, width), y = PvpHud.y(i, height);
            int w = (int) (PvpHud.SIZE[i][0] * PvpHud.scale(i)), h = (int) (PvpHud.SIZE[i][1] * PvpHud.scale(i));
            g.fill(x, y, x + w, y + h, 0x40FF6A00);
            g.drawString(font, PvpHud.IDS[i], x + 2, y + 2, 0xFFFFFFFF);
        }
        g.drawCenteredString(font, t("Sürükle: taşı  •  Tekerlek: boyut", "Drag: move  •  Scroll: resize"),
                width / 2, height - 38, 0xFFFFFFFF);
        super.render(g, mx, my, delta);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
