package com.phoenixlcx;

import static com.phoenixlcx.Ui.t;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

// Menü 640x360'lık sanal tuvale çizilir ve ekrana sığacak şekilde ölçeklenir
public class MainMenu extends Screen {
    private float s = 1;
    private int ox, oy;
    private final java.util.List<net.minecraft.client.gui.components.AbstractWidget> quick = new java.util.ArrayList<>();
    private final java.util.List<Integer> quickX = new java.util.ArrayList<>();
    private float hidden = Config.on("menu.qshide", false) ? 1 : 0;

    public MainMenu() { super(Component.literal("PHOENIX LCX")); }

    private void open(Screen screen) { minecraft.setScreen(screen); }
    private void center(int tab) { open(new ControlCenter(this, tab)); }

    @Override
    protected void init() {
        s = Math.min(width / 640f, height / 360f);
        ox = (int) ((width - 640 * s) / 2);
        oy = (int) ((height - 360 * s) / 2);
        var o = minecraft.options;
        Runnable single = () -> open(new SelectWorldScreen(this));
        Runnable multi = () -> open(new JoinMultiplayerScreen(this));
        Runnable settings = () -> open(new OptionsScreen(this, o));

        String[] names = {"Dashboard", "Performance", "PvP Center", "HUD Editor", "Graphics", "Mods",
                "Settings", "Cosmetics", "Statistics", "About Phoenix"};
        Item[] icons = {Items.CAMPFIRE, Items.BLAZE_POWDER, Items.IRON_SWORD, Items.PAINTING, Items.GLOWSTONE_DUST,
                Items.CHEST, Items.COMPARATOR, Items.ARMOR_STAND, Items.CLOCK, Items.BOOK};
        Runnable[] actions = {() -> { }, () -> center(0), () -> center(1), () -> open(new HudEditor(this)), settings,
                () -> center(5), settings, () -> open(new CosmeticsScreen(this)), () -> center(4), () -> center(6)};
        for (int i = 0; i < names.length; i++) {
            var b = new Ui.Btn(6, 74 + i * 23, 96, 21, names[i], icons[i], actions[i] == null ? () -> { } : actions[i]);
            b.active = actions[i] != null;
            if (i == 0) b.selected = () -> true;
            addRenderableWidget(b);
        }

        card(0, "Singleplayer", t("Tek başına oyna", "Play alone"), Items.PLAYER_HEAD, single);
        card(1, "Multiplayer", t("Arkadaşlarınla oyna", "Play with friends"), Items.ENDER_PEARL, multi);
        card(2, "Performance Center", t("Performansını ayarla", "Tune performance"), Items.BLAZE_POWDER, () -> center(0));
        card(3, "Settings", t("Ayarlarını düzenle", "Edit settings"), Items.COMPARATOR, settings);
        card(4, "Mods", t("Yüklü modlar", "Installed mods"), Items.CHEST, () -> center(5));
        card(5, "Cosmetics", t("Alev efektleri", "Flame effects"), Items.BRUSH, () -> open(new CosmeticsScreen(this)));
        addRenderableWidget(new Card(152, 298, 320, 34, "PHOENIX CONTROL CENTER",
                t("Tüm ayarlarına tek yerden eriş!", "All settings in one place!"), Items.NETHER_STAR, () -> center(0)));

        addRenderableWidget(new Ui.Btn(404, 4, 76, 16, "Quick Settings", null,
                () -> Config.set("menu.qshide", !Config.on("menu.qshide", false))));
        int before = children().size();
        int x = 488, w = 140;
        addRenderableWidget(new Ui.Btn(x + 80, 36, 60, 15, t("Fazlası >", "More >"), null, () -> center(0)));
        addRenderableWidget(new Ui.Slider(x, 56, w, "Render", 2, 32, 1,
                () -> o.renderDistance().get(), v -> o.renderDistance().set(v.intValue())));
        addRenderableWidget(new Ui.Slider(x, 76, w, "FPS Limit", 30, 260, 10,
                () -> o.framerateLimit().get(), v -> o.framerateLimit().set(v.intValue())));
        addRenderableWidget(new Ui.Slider(x, 96, w, "Simulation", 5, 32, 1,
                () -> o.simulationDistance().get(), v -> o.simulationDistance().set(v.intValue())));
        String active = t("Özel", "Custom");
        for (Preset p : Preset.values()) if (p.active(minecraft)) active = p.label;
        addRenderableWidget(new Ui.Btn(x, 118, w, 18, "< " + active + " >", null, () -> {
            Preset[] all = Preset.values();
            int next = 0;
            for (Preset p : all) if (p.active(minecraft)) next = (p.ordinal() + 1) % all.length;
            all[next].apply(minecraft);
            rebuildWidgets();
        }));
        addRenderableWidget(new Ui.Toggle(x, 140, w, "Auto Optimizer", () -> Config.on("optimizer", false),
                () -> Config.set("optimizer", !Config.on("optimizer", false))));
        addRenderableWidget(new Ui.Toggle(x, 160, w, "VSync", () -> o.enableVsync().get(), () -> {
            o.enableVsync().set(!o.enableVsync().get());
            o.save();
        }));
        quick.clear();
        quickX.clear();
        for (var child : children().subList(before, children().size())) {
            var widget = (net.minecraft.client.gui.components.AbstractWidget) child;
            quick.add(widget);
            quickX.add(widget.getX());
        }
        addRenderableWidget(new Ui.Btn(x + 112, 4, 28, 16, "X", null, () -> minecraft.stop()));
    }

    private void card(int i, String title, String sub, Item icon, Runnable action) {
        var c = new Card(152 + i % 2 * 164, 160 + i / 2 * 45, 156, 39, title, sub, icon, action);
        c.active = action != null;
        addRenderableWidget(c);
    }

    private static class Card extends Ui.Base {
        private final String sub;
        private final ItemStack icon;
        private final Runnable action;

        Card(int x, int y, int w, int h, String title, String sub, Item icon, Runnable action) {
            super(x, y, w, h, title);
            this.sub = sub;
            this.icon = new ItemStack(icon);
            this.action = action;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
            background(g, false);
            Ui.box(g, getX(), getY(), width, height, Ui.frame());
            Ui.box(g, getX() + 1, getY() + 1, width - 2, height - 2, isHovered() ? 0xF52A160A : 0xF00F0B0A);
            var font = net.minecraft.client.Minecraft.getInstance().font;
            g.renderItem(icon, getX() + 9, getY() + (height - 16) / 2);
            g.drawString(font, getMessage(), getX() + 32, getY() + height / 2 - 10, active ? 0xFFFFFFFF : 0xFF77777D);
            g.drawString(font, sub, getX() + 32, getY() + height / 2 + 2, 0xFF92929B);
            g.drawString(font, ">", getX() + width - 12, getY() + height / 2 - 4, Ui.accent());
        }

        @Override
        public void onClick(MouseButtonEvent e, boolean dbl) { action.run(); }
    }

    private static void image(GuiGraphics g, String name, int x, int y, int w, int h, int tw, int th) {
        g.blit(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("phoenixlcx", "textures/" + name + ".png"),
                x, y, 0, 0, w, h, tw, th, tw, th);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF0B0706, 0xFF1E0B02);
        image(g, "bg_left", 0, 0, width * 2 / 5, height, 148, 790);
        image(g, "bg_right", width * 3 / 5, 0, width * 2 / 5, height, 111, 790);
        boolean snow = Config.on("snow", false);
        if (snow) g.fillGradient(0, 0, width, height, 0xFF0A1428, 0xFF5A7090);
        long time = System.currentTimeMillis();
        if (snow) {
            for (int i = 0; i < 120; i++) {
                int y = (int) ((time * (12 + i % 5 * 6) / 1000 + i * 41L) % height);
                int x = Math.floorMod(i * 83 + (int) (Math.sin(time / 1200.0 + i) * 12), width);
                g.fill(x, y, x + 1 + i % 3 / 2, y + 1 + i % 3 / 2, 0xDDFFFFFF);
            }
            for (int x = 0; x < width; x += 4) g.fill(x, height - 12 - (int) (Math.sin(x / 40.0) * 5), x + 4, height, 0xFFE8EEF5);
            g.drawString(font, "2027", width - 30, height - 40, 0xFFFFFFFF);
            return;
        }
        int count = minecraft.getFps() < 45 ? 15 : 60;
        for (int i = 0; i < count; i++) {
            int y = height - (int) ((time * (10 + i % 7 * 4) / 1000 + i * 53L) % height);
            int x = Math.floorMod(i * 97 + (int) (Math.sin(time / 900.0 + i) * 8), width);
            g.fill(x, y, x + 1 + i % 2, y + 1 + i % 2, 0x99FF7A18);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.pose().pushMatrix();
        g.pose().translate(ox, oy);
        g.pose().scale(s, s);
        Ui.box(g, 2, 2, 104, 340, 0xE60B0706);
        hidden += ((Config.on("menu.qshide", false) ? 1 : 0) - hidden) * Math.min(1, delta * 0.35f);
        int shift = Math.round(hidden * 170);
        for (int i = 0; i < quick.size(); i++) {
            quick.get(i).setX(quickX.get(i) + shift);
            quick.get(i).visible = hidden < 0.9f;
        }
        g.pose().pushMatrix();
        g.pose().translate(shift, 0);
        if (hidden < 0.9f) Ui.box(g, 482, 26, 152, 310, 0xE60B0706);
        g.pose().popMatrix();
        image(g, "mark", 14, 6, 80, 56, 206, 144);
        image(g, "logo", 205, 20, 214, 127, 560, 332);
        g.drawString(font, "Minecraft 1.21.11  |  Fabric", 114, 8, 0xFFFFFFFF);
        String user = minecraft.getUser().getName();
        g.drawString(font, user, 590 - font.width(user), 8, Ui.accent());
        if (hidden < 0.9f) g.drawString(font, "Quick Settings", 490 + shift, 40, Ui.accent());

        Runtime r = Runtime.getRuntime();
        String ram = String.format("RAM: %.1f GB", (r.totalMemory() - r.freeMemory()) / 1073741824.0);
        g.drawString(font, "FPS: " + minecraft.getFps(), 114, 346, 0xFF36C979);
        g.drawString(font, ram, 180, 346, 0xFFB45CFF);
        g.drawString(font, "PHOENIX v2.6.0", 552, 346, Ui.accent());
        g.pose().pushMatrix();
        g.pose().translate(shift, 0);
        if (hidden < 0.9f) {
        g.drawString(font, t("Performans", "Performance"), 490, 188, 0xFFFFFFFF);
        var data = Phoenix.HISTORY.stream().mapToInt(a -> a[0]).toArray();
        if (data.length == 0) g.drawString(font, t("Oynayınca dolar", "Play to fill"), 490, 204, 0xFF92929B);
        for (int i = 0; i < data.length; i++) {
            int bar = Math.min(60, data[i] / 4);
            g.fill(490 + i * 136 / 100, 262 - bar, 491 + i * 136 / 100, 262, Ui.accent());
        }
        g.drawString(font, "FPS " + minecraft.getFps() + "   " + ram, 490, 270, 0xFFD0D0D6);
        }
        g.pose().popMatrix();

        super.render(g, (int) ((mx - ox) / s), (int) ((my - oy) / s), delta);
        g.pose().popMatrix();
    }

    private MouseButtonEvent scaled(MouseButtonEvent e) {
        return new MouseButtonEvent((e.x() - ox) / s, (e.y() - oy) / s, e.buttonInfo());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { return super.mouseClicked(scaled(e), dbl); }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        return super.mouseDragged(scaled(e), dx / s, dy / s);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        minecraft.options.save();
        return super.mouseReleased(scaled(e));
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
