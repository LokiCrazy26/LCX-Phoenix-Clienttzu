package com.phoenixlcx;

import static com.phoenixlcx.Ui.t;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private int shape;

    public CosmeticsScreen(Screen parent) {
        super(Component.literal("Cosmetics"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 170, y = height / 2 - 84, lang = t("tr", "en").equals("tr") ? 0 : 1;
        for (int i = 0; i < Cosmetics.SHAPES.length; i++) {
            int n = i;
            var b = new Ui.Btn(x, y + i * 17, 96, 15, Cosmetics.SHAPES[i][lang]
                    + (Cosmetics.style(i) >= 0 ? " ✔" : ""), null, () -> {
                        shape = n;
                        rebuildWidgets();
                    });
            b.selected = () -> shape == n;
            addRenderableWidget(b);
        }
        for (int i = 0; i < Cosmetics.STYLES.length; i++) {
            int n = i;
            var b = new Ui.Btn(x + 102 + i % 3 * 80, y + i / 3 * 22, 77, 19, Cosmetics.STYLES[i][lang], null, () -> {
                Config.set("cos.s." + shape, Cosmetics.style(shape) == n ? -1 : n);
                rebuildWidgets();
            });
            b.selected = () -> Cosmetics.style(shape) == n;
            addRenderableWidget(b);
        }
        addRenderableWidget(new Ui.Btn(x + 102, y + 124, 117, 18, t("Hepsini çıkar", "Remove all"), null, () -> {
            Config.reset("cos.");
            rebuildWidgets();
        }));
        addRenderableWidget(new Ui.Btn(x + 222, y + 124, 117, 18, t("Geri", "Back"), null, this::onClose));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x66000000);
        Ui.box(g, width / 2 - 178, height / 2 - 105, 356, 198, Ui.frame());
        Ui.box(g, width / 2 - 177, height / 2 - 104, 354, 196, 0xF50B0B0D);
        g.drawCenteredString(font, t("150 KOZMETİK  •  yalnızca sen görürsün", "150 COSMETICS  •  only you see them"),
                width / 2, height / 2 - 97, Ui.accent());
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
