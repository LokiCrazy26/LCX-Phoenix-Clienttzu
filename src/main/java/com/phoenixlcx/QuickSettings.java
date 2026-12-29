package com.phoenixlcx;

import static com.phoenixlcx.Ui.t;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class QuickSettings extends Screen {
    public QuickSettings() { super(Component.literal("Quick Settings")); }

    @Override
    protected void init() {
        var o = minecraft.options;
        int x = width - 166, y = 30;
        addRenderableWidget(new Ui.Slider(x, y, 160, "Render", 2, 32, 1,
                () -> o.renderDistance().get(), v -> o.renderDistance().set(v.intValue())));
        addRenderableWidget(new Ui.Slider(x, y + 20, 160, "FPS Limit", 30, 260, 10,
                () -> o.framerateLimit().get(), v -> o.framerateLimit().set(v.intValue())));
        addRenderableWidget(new Ui.Slider(x, y + 40, 160, "Simulation", 5, 32, 1,
                () -> o.simulationDistance().get(), v -> o.simulationDistance().set(v.intValue())));
        for (Preset p : Preset.values()) {
            var b = new Ui.Btn(x, y + 60 + p.ordinal() * 18, 160, 16, p.label, null, () -> p.apply(minecraft));
            b.selected = () -> p.active(minecraft);
            addRenderableWidget(b);
        }
        addRenderableWidget(new Ui.Toggle(x, y + 134, 160, "Auto Optimizer",
                () -> Config.on("optimizer", false),
                () -> Config.set("optimizer", !Config.on("optimizer", false))));
        addRenderableWidget(new Ui.Btn(x, y + 154, 160, 16, t("Profil öncesine dön", "Undo preset"), null,
                () -> Preset.restore(minecraft)));
        addRenderableWidget(new Ui.Btn(x, y + 172, 160, 16, t("Tüm ayarlar", "All settings"), null,
                () -> minecraft.setScreen(new ControlCenter(null, 0))));
    }

    private long openedAt = System.currentTimeMillis(), closeAt;

    private float slide() {
        long now = System.currentTimeMillis();
        float k = closeAt > 0 ? Math.min(1, (now - closeAt) / 160f) : 1 - Math.min(1, (now - openedAt) / 180f);
        return k * k * 180;
    }

    @Override
    public void tick() {
        if (closeAt > 0 && System.currentTimeMillis() - closeAt >= 160) minecraft.setScreen(null);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.pose().pushMatrix();
        g.pose().translate(slide(), 0);
        super.render(g, mx, my, delta);
        g.pose().popMatrix();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.pose().pushMatrix();
        g.pose().translate(slide(), 0);
        Ui.box(g, width - 172, 12, 172, 212, 0xE60B0B0D);
        g.drawString(font, "QUICK SETTINGS", width - 166, 18, Ui.accent());
        g.pose().popMatrix();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (Phoenix.quick.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.options.save();
        if (closeAt == 0) closeAt = System.currentTimeMillis();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
