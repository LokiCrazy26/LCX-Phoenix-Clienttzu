package com.phoenixlcx;

import static com.phoenixlcx.Ui.t;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FriendsScreen extends Screen {
    private final Screen parent;
    private String name = "";
    private int page;

    public FriendsScreen(Screen parent) {
        super(Component.literal("Friends"));
        this.parent = parent;
    }

    static List<String> friends() {
        return new ArrayList<>(Arrays.stream(Config.P.getProperty("friends", "").split(","))
                .filter(s -> !s.isEmpty()).toList());
    }

    static boolean online(Minecraft mc, String friend) {
        var c = mc.getConnection();
        return c != null && c.getOnlinePlayers().stream()
                .anyMatch(p -> p.getProfile().name().equalsIgnoreCase(friend));
    }

    @Override
    protected void init() {
        int x = width / 2 - 130, y = height / 2 - 90;
        var box = new EditBox(font, x, y + 20, 180, 18, Component.literal("name"));
        box.setHint(Component.literal(t("Oyuncu adı...", "Player name...")));
        box.setMaxLength(16);
        box.setValue(name);
        box.setResponder(v -> name = v);
        addRenderableWidget(box);
        addRenderableWidget(new Ui.Btn(x + 184, y + 20, 76, 18, t("Ekle", "Add"), null, () -> {
            var list = friends();
            if (name.matches("[A-Za-z0-9_]{3,16}") && !list.contains(name)) {
                list.add(name);
                Config.set("friends", String.join(",", list));
                name = "";
                rebuildWidgets();
            }
        }));
        var list = friends();
        page = list.isEmpty() ? 0 : Math.floorMod(page, (list.size() + 5) / 6);
        for (int i = page * 6; i < Math.min(list.size(), page * 6 + 6); i++) {
            String friend = list.get(i);
            int row = y + 44 + (i - page * 6) * 20;
            boolean here = online(minecraft, friend);
            addRenderableWidget(new Ui.Btn(x + 150, row, 62, 17, t("Mesaj", "Message"), null,
                    () -> minecraft.setScreen(new ChatScreen("/msg " + friend + " ", false)))).active = here;
            addRenderableWidget(new Ui.Btn(x + 216, row, 44, 17, t("Sil", "Del"), null, () -> {
                var updated = friends();
                updated.remove(friend);
                Config.set("friends", String.join(",", updated));
                rebuildWidgets();
            }));
        }
        addRenderableWidget(new Ui.Btn(x, y + 168, 128, 16, t("Sonraki sayfa", "Next page"), null, () -> {
            page++;
            rebuildWidgets();
        }));
        addRenderableWidget(new Ui.Btn(x + 132, y + 168, 128, 16, t("Geri", "Back"), null, this::onClose));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x99000000);
        Ui.box(g, width / 2 - 139, height / 2 - 99, 278, 192, Ui.frame());
        Ui.box(g, width / 2 - 138, height / 2 - 98, 276, 190, 0xF80B0B0D);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        int x = width / 2 - 130, y = height / 2 - 90;
        g.drawString(font, t("ARKADAŞLAR (bu sunucuda)", "FRIENDS (on this server)"), x, y + 4, Ui.accent());
        var list = friends();
        for (int i = page * 6; i < Math.min(list.size(), page * 6 + 6); i++) {
            boolean here = online(minecraft, list.get(i));
            g.drawString(font, (here ? "● " : "○ ") + list.get(i), x + 4, y + 49 + (i - page * 6) * 20,
                    here ? 0xFF36C979 : 0xFF92929B);
        }
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
