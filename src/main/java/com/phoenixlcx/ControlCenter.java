package com.phoenixlcx;

import static com.phoenixlcx.Ui.t;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class ControlCenter extends Screen {
    private final Screen parent;
    private int tab, x, y, w, h, scroll;
    private String search = "", name = "", message = "";
    private int selected;
    private boolean confirm;

    public ControlCenter(Screen parent, int tab) {
        super(Component.literal("Phoenix Control Center"));
        this.parent = parent;
        this.tab = tab;
    }

    @Override
    protected void init() {
        w = Math.min(width - 16, 460);
        h = Math.min(height - 16, 232);
        x = Math.clamp((width - w) / 2 + (int) Config.num("win.x", 0), 0, Math.max(0, width - w));
        y = Math.clamp((height - h) / 2 + (int) Config.num("win.y", 0), 0, Math.max(0, height - h));
        String[] tabs = {t("Performans", "Performance"), "PvP / HUD", t("Tema", "Theme"),
                t("Profiller", "Profiles"), t("Grafik", "Graph"), t("Modlar", "Mods"), t("Hakkında", "About"), t("Ölümler", "Deaths"), "Extra", "PvP+", "PvP 25", t("El / Ateş", "Hand / Fire")};
        Item[] icons = {Items.BLAZE_POWDER, Items.DIAMOND_SWORD, Items.ORANGE_DYE, Items.WRITABLE_BOOK, Items.CLOCK, Items.CHEST, Items.BOOK, Items.SKELETON_SKULL, Items.NETHER_STAR, Items.SPYGLASS, Items.END_CRYSTAL, Items.SHIELD};
        for (int i = 0; i < tabs.length; i++) {
            int n = i;
            addRenderableWidget(new Ui.Btn(x + 6, y + 23 + i * 16, 90, 15, tabs[i], icons[i], () -> {
                tab = n;
                rebuildWidgets();
            }));
        }
        addRenderableWidget(new Ui.Btn(x + w - 118, y + 5, 72, 16, t("Arkadaşlar", "Friends"), null,
                () -> minecraft.setScreen(new FriendsScreen(this))));
        addRenderableWidget(new Ui.Btn(x + w - 196, y + 5, 74, 16, t("Kozmetik", "Cosmetics"), null,
                () -> minecraft.setScreen(new CosmeticsScreen(this))));
        int cx = x + 106, cw = w - 114, half = (cw - 4) / 2;
        var o = minecraft.options;
        if (tab == 0) {
            Preset[] p = Preset.values();
            for (int i = 0; i < p.length; i++) {
                Preset preset = p[i];
                var b = new Ui.Btn(cx + i % 2 * (half + 4), y + 30 + i / 2 * 19, half, 16,
                        preset.label, null, () -> preset.apply(minecraft));
                b.selected = () -> preset.active(minecraft);
                b.setTooltip(Tooltip.create(Component.literal("Render " + preset.render + ", Sim " + preset.sim
                        + ", FPS " + preset.fps)));
                addRenderableWidget(b);
            }
            slider(cx, y + 70, cw, "Render Distance", 2, 32, 1,
                    () -> o.renderDistance().get(), v -> o.renderDistance().set(v.intValue()));
            slider(cx, y + 89, cw, "Simulation Distance", 5, 32, 1,
                    () -> o.simulationDistance().get(), v -> o.simulationDistance().set(v.intValue()));
            slider(cx, y + 108, cw, "Entity Distance", 0.5, 5, 0.25,
                    () -> o.entityDistanceScaling().get(), v -> o.entityDistanceScaling().set(v));
            slider(cx, y + 127, cw, "FPS Limit", 30, 260, 10,
                    () -> o.framerateLimit().get(), v -> o.framerateLimit().set(v.intValue()));
            addRenderableWidget(new Ui.Btn(cx, y + 146, cw, 16,
                    t("Parçacık: ", "Particles: ") + o.particles().get().name(), null, () -> {
                        String next = switch (o.particles().get().name()) {
                            case "ALL" -> "DECREASED";
                            case "DECREASED" -> "MINIMAL";
                            default -> "ALL";
                        };
                        Preset.setEnum(o.particles(), next);
                        o.save();
                        rebuildWidgets();
                    }));
            toggle(cx, y + 165, cw, "Auto Optimizer", "optimizer", false);
            addRenderableWidget(new Ui.Btn(cx, y + 184, cw, 16,
                    t("Profil öncesine dön", "Undo preset"), null, () -> {
                        Preset.restore(minecraft);
                        rebuildWidgets();
                    }));
        } else if (tab == 1) {
            String[][] items = {{"fps", "FPS"}, {"ram", "RAM"}, {"ping", "Ping"}, {"xyz", t("Koordinat", "Coords")},
                    {"dir", t("Yön", "Direction")}, {"keys", "Keystrokes + CPS"},
                    {"armor", t("Zırh", "Armor")}, {"potions", t("İksir", "Potions")}, {"combat", "Combo/Totem"},
                    {"target", t("Hedef", "Target")}, {"death", t("Son ölüm", "Last death")}};
            for (int i = 0; i < items.length; i++) {
                toggle(cx + i % 2 * (half + 4), y + 30 + i / 2 * 19, half, items[i][1], items[i][0], true);
            }
            slider(cx, y + 146, cw, t("HUD arka plan %", "HUD background %"), 0, 100, 5,
                    () -> Config.num("alpha", 55), v -> Config.set("alpha", v.intValue()));
            toggle(cx, y + 192, cw, t("Target çerçevesi (kendi dünyan)", "Target box (your world)"), "targetbox", false);
            addRenderableWidget(new Ui.Btn(cx, y + 168, cw, 18, t("HUD Düzenleyici", "HUD Editor"),
                    Items.PAINTING, () -> minecraft.setScreen(new HudEditor(this))));
        } else if (tab == 2) {
            String[] names = {t("Turuncu", "Orange"), t("Kırmızı", "Red"), t("Mor", "Purple"),
                    t("Mavi", "Blue"), t("Yeşil", "Green")};
            for (int i = 0; i < names.length; i++) {
                int n = i;
                addRenderableWidget(new Ui.Btn(cx + i % 2 * (half + 4), y + 30 + i / 2 * 19, half, 16,
                        names[i], null, () -> Config.set("color", n)));
            }
            String[] keys = {"r", "g", "b"};
            int[] def = {255, 106, 0};
            for (int i = 0; i < 3; i++) {
                int n = i;
                slider(cx, y + 108 + i * 19, cw, t("Özel ", "Custom ") + keys[i].toUpperCase(), 0, 255, 1,
                        () -> Config.num(keys[n], def[n]), v -> {
                            Config.set(keys[n], v.intValue());
                            Config.set("color", 5);
                        });
            }
            var hex = new EditBox(font, cx, y + 168, half, 16, Component.literal("HEX"));
            hex.setMaxLength(7);
            hex.setValue(String.format("#%06X", Ui.accent() & 0xFFFFFF));
            hex.setResponder(v -> {
                String code = v.startsWith("#") ? v.substring(1) : v;
                if (!code.matches("[0-9a-fA-F]{6}")) return;
                int rgb = Integer.parseInt(code, 16);
                Config.set("r", rgb >> 16);
                Config.set("g", rgb >> 8 & 255);
                Config.set("b", rgb & 255);
                Config.set("color", 5);
            });
            addRenderableWidget(hex);
            addRenderableWidget(new Ui.Btn(cx + half + 4, y + 168, half, 16, t("Varsayılan", "Reset"), null, () -> {
                Config.set("color", 0);
                Config.set("r", 255);
                Config.set("g", 106);
                Config.set("b", 0);
                rebuildWidgets();
            }));
        } else if (tab == 3) {
            var list = Profiles.list();
            selected = list.isEmpty() ? 0 : Math.floorMod(selected, list.size());
            String cur = list.isEmpty() ? null : list.get(selected);
            var box = new EditBox(font, cx, y + 28, cw, 16, Component.literal("name"));
            box.setHint(Component.literal(t("Profil adı yaz...", "Type a profile name...")));
            box.setValue(name);
            box.setResponder(v -> name = v);
            addRenderableWidget(box);
            addRenderableWidget(new Ui.Btn(cx, y + 50, cw, 18, cur == null ? t("Profil yok", "No profiles")
                    : "< " + cur + " >  " + (selected + 1) + "/" + list.size(), null, () -> {
                        selected++;
                        confirm = false;
                        rebuildWidgets();
                    }));
            action(cx, y + 74, half, t("Oluştur", "Create"), true, () -> fresh() && Profiles.create(Profiles.clean(name), minecraft));
            action(cx + half + 4, y + 74, half, t("Yükle", "Load"), cur != null, () -> Profiles.load(cur, minecraft));
            action(cx, y + 94, half, t("Yeniden adlandır", "Rename"), cur != null, () -> fresh() && Profiles.rename(cur, Profiles.clean(name)));
            action(cx + half + 4, y + 94, half, t("Kopyala", "Duplicate"), cur != null, () -> fresh() && Profiles.copy(cur, Profiles.clean(name)));
            action(cx, y + 114, half, t("Panoya aktar", "Export"), cur != null, () -> Profiles.export(cur, minecraft));
            action(cx + half + 4, y + 114, half, t("Panodan al", "Import"), true, () -> fresh() && Profiles.importClipboard(Profiles.clean(name), minecraft));
            addRenderableWidget(new Ui.Btn(cx, y + 134, cw, 16,
                    confirm ? t("Silmek için tekrar bas", "Click again to delete") : t("Sil", "Delete"), null, () -> {
                        if (confirm) message = Profiles.delete(cur) ? t("Silindi", "Deleted") : t("Silinemedi", "Failed");
                        confirm = !confirm;
                        rebuildWidgets();
                    })).active = cur != null;
        } else if (tab == 11) {
            String[][] items = {{"shield", t("Kalkan", "Shield")}, {"totem", "Totem"}, {"sword", t("Kılıç", "Sword")},
                    {"axe", t("Balta", "Axe")}, {"other", t("Diğer eşyalar", "Other items")}};
            for (int i = 0; i < items.length; i++) {
                String key = "size." + items[i][0];
                slider(cx, y + 28 + i * 20, cw, items[i][1], 0.3, 1.5, 0.05,
                        () -> Config.num(key, 1), v -> Config.set(key, v));
            }
            slider(cx, y + 136, cw, t("Ateşi alçalt", "Lower fire"), 0, 0.6, 0.05,
                    () -> Config.num("fire", 0.3), v -> Config.set("fire", v));
            addRenderableWidget(new Ui.Btn(cx, y + 162, cw, 18, t("Sıfırla", "Reset"), null, () -> {
                Config.reset("size.");
                Config.reset("fire");
                rebuildWidgets();
            }));
        } else if (tab == 10) {
            int third = (cw - 4) / 3;
            for (int i = 0; i < Pvp25.NAMES.length; i++) {
                int n = i;
                toggle(cx + i % 3 * (third + 2), y + 26 + i / 3 * 18, third, Pvp25.NAMES[i], "p25." + n, false);
            }
            addRenderableWidget(new Ui.Btn(cx, y + 192, half, 16, t("Hepsini aç", "All on"), null,
                    () -> Pvp25.all(true)));
            addRenderableWidget(new Ui.Btn(cx + half + 4, y + 192, half, 16, t("Hepsini kapat", "All off"), null,
                    () -> Pvp25.all(false)));
        } else if (tab == 9) {
            String[][] items = {{"zoom", "Zoom (C)"}, {"looklock", "Free Look"}, {"armorbar", "Armor Bar"},
                    {"reach", "Reach Display"}, {"hitmark", "Hit / Damage"}, {"atkbar", "Attack Indicator"},
                    {"jump", "Jump Reset"}, {"tnt", "TNT Timer"}, {"play", "Playtime"}, {"speed", "Speed Meter"},
                    {"light", "Light Level"}, {"way", "Waypoint"}, {"reconnect", "Reconnect"}, {"blur", "Motion Blur"},
                    {"saturation", "Saturation"}};
            for (int i = 0; i < items.length; i++) {
                toggle(cx + i % 2 * (half + 4), y + 26 + i / 2 * 18, half, items[i][1], items[i][0],
                        java.util.Set.of("zoom", "reconnect", "reach", "jump", "play", "speed", "light", "way", "tnt")
                                .contains(items[i][0]));
            }
            addRenderableWidget(new Ui.Btn(cx, y + 172, half, 16, t("Kronometre ▶/■", "Stopwatch ▶/■"), null,
                    Extras::stopwatch));
            addRenderableWidget(new Ui.Btn(cx + half + 4, y + 172, half, 16, t("Kronometre 0", "Reset watch"), null,
                    Extras::resetWatch));
            addRenderableWidget(new Ui.Btn(cx, y + 192, half, 16, t("Waypoint koy", "Set waypoint"), null,
                    () -> Extras.setWaypoint(minecraft)));
            addRenderableWidget(new Ui.Btn(cx + half + 4, y + 192, half, 16, t("Waypoint sil", "Clear waypoint"), null,
                    () -> Config.reset("wp.")));
        } else if (tab == 8) {
            String[][] items = {{"bright", "Fullbright"}, {"nodrop", t("Drop koruması", "Drop guard")},
                    {"cross", "Crosshair"}, {"modules", "Active Modules"}, {"clock", t("Saat", "Clock")},
                    {"day", t("Gün sayacı", "Day counter")}, {"tps", "TPS"}, {"server", "Server Info"},
                    {"rainbow", "Rainbow"}, {"black", t("Siyah buton", "Black buttons")},
                    {"snow", t("Karlı menü", "Snow menu")}, {"heads", "Chat Heads"}};
            for (int i = 0; i < items.length; i++) {
                boolean def = i >= 4 && i <= 7 || i == 11;
                toggle(cx + i % 2 * (half + 4), y + 26 + i / 2 * 18, half, items[i][1], items[i][0], def);
            }
            slider(cx, y + 136, cw, "FOV", 30, 110, 1, () -> o.fov().get(), v -> o.fov().set(v.intValue()));
            slider(cx, y + 154, cw, t("Hasar sarsıntısı", "Hurt shake"), 0, 1, 0.05,
                    () -> o.damageTiltStrength().get(), v -> o.damageTiltStrength().set(v));
            slider(cx, y + 172, cw, t("Crosshair boyu", "Crosshair length"), 1, 12, 1,
                    () -> Config.num("cross.len", 4), v -> Config.set("cross.len", v.intValue()));
            slider(cx, y + 190, cw, t("Crosshair boşluğu", "Crosshair gap"), 0, 8, 1,
                    () -> Config.num("cross.gap", 2), v -> Config.set("cross.gap", v.intValue()));
        } else if (tab == 7) {
            addRenderableWidget(new Ui.Btn(cx, y + h - 24, cw, 16, t("Geçmişi temizle", "Clear history"), null,
                    Combat::clear));
        } else if (tab == 5) {
            var box = new EditBox(font, cx, y + 28, cw, 16, Component.literal("search"));
            box.setHint(Component.literal(t("Mod ara...", "Search mods...")));
            box.setValue(search);
            box.setResponder(v -> {
                search = v;
                scroll = 0;
            });
            addRenderableWidget(box);
        }
    }

    private boolean fresh() {
        String n = Profiles.clean(name);
        return !n.isEmpty() && !Profiles.exists(n);
    }

    private void action(int ax, int ay, int aw, String text, boolean enabled, java.util.function.BooleanSupplier run) {
        addRenderableWidget(new Ui.Btn(ax, ay, aw, 16, text, null, () -> {
            message = run.getAsBoolean() ? text + ": OK"
                    : t("Olmadı: yeni bir ad yaz / panoyu kontrol et", "Failed: use a new name / check clipboard");
            confirm = false;
            rebuildWidgets();
        })).active = enabled;
    }

    private void toggle(int tx, int ty, int tw, String name, String key, boolean def) {
        addRenderableWidget(new Ui.Toggle(tx, ty, tw, name,
                () -> Config.on(key, def), () -> Config.set(key, !Config.on(key, def))));
    }

    private void slider(int sx, int sy, int sw, String name, double min, double max, double step,
                        java.util.function.DoubleSupplier get, java.util.function.Consumer<Double> set) {
        addRenderableWidget(new Ui.Slider(sx, sy, sw, name, min, max, step, get, set));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.pose().pushMatrix();
        g.pose().translate(0, slide() * height);
        g.fill(0, 0, width, height, tab == 1 || tab == 2 ? 0x33000000 : 0x99000000);
        Ui.box(g, x - 1, y - 1, w + 2, h + 2, Ui.frame());
        Ui.box(g, x, y, w, h, 0xF80B0B0D);
        Ui.box(g, x, y, 102, h, 0xF2141418);
        Ui.box(g, x + 104, y + 24, w - 108, h - 28, 0xC0121218);
        g.fillGradient(x + 106, y + 25, x + w - 6, y + 60, 0x22000000 | Ui.accent() & 0xFFFFFF, 0);
        g.fill(x + 108, y + 22, x + w - 8, y + 23, 0x40000000 | Ui.accent() & 0xFFFFFF);
        g.fill(x + 7, y + 23 + tab * 16 + 2, x + 8, y + 23 + tab * 16 + 13, Ui.accent());
        g.pose().popMatrix();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.pose().pushMatrix();
        g.pose().translate(0, slide() * height);
        super.render(g, mx, my, delta);
        g.drawString(font, "PHOENIX LCX", x + 10, y + 10, Ui.accent());
        g.drawString(font, "CONTROL CENTER", x + 108, y + 10, 0xFFFFFFFF);
        int cx = x + 108, line = y + 30;
        if (tab == 7) {
            g.drawString(font, "Kill " + Combat.kills + "  Death " + Combat.deaths + "  K/D "
                    + String.format("%.2f", (double) Combat.kills / Math.max(1, Combat.deaths)), cx, line, Ui.accent());
            var rows = new java.util.ArrayList<String>();
            for (String d : Combat.DEATHS) for (String part : d.split(" \\| ")) rows.add(part);
            if (!Combat.FEED.isEmpty()) {
                rows.add(0, "");
                rows.addAll(0, Combat.FEED);
            }
            for (int i = 0; i < Math.min(rows.size(), (h - 70) / 11); i++) {
                if (!rows.get(i).isEmpty()) Ui.box(g, cx - 2, line + 12 + i * 11, w - 112, 10, 0xD01C1C24);
                g.drawString(font, font.plainSubstrByWidth(rows.get(i), w - 116), cx, line + 14 + i * 11, 0xFFD0D0D6);
            }
        } else if (tab == 2) {
            Ui.box(g, x + w - 40, y + 6, 32, 14, Ui.accent());
        } else if (tab == 3) {
            g.drawString(font, font.plainSubstrByWidth(message, w - 116), cx, y + 158, 0xFF92929B);
        } else if (tab == 4) {
            var frames = Phoenix.FRAMES.stream().mapToDouble(Float::doubleValue).toArray();
            graph(g, cx, y + 28, Phoenix.HISTORY.stream().mapToDouble(a -> a[0]).toArray(), "FPS");
            graph(g, cx, y + 88, frames, "Frame ms");
            graph(g, cx, y + 148, Phoenix.HISTORY.stream().mapToDouble(a -> a[1]).toArray(), "RAM MB");
            if (frames.length > 100) {
                var sorted = frames.clone();
                java.util.Arrays.sort(sorted);
                int worst = Math.max(1, sorted.length / 100);
                double low = java.util.Arrays.stream(sorted, sorted.length - worst, sorted.length).average().orElse(1);
                double avg = java.util.Arrays.stream(sorted).average().orElse(1);
                Runtime r = Runtime.getRuntime();
                long free = (r.maxMemory() - r.totalMemory() + r.freeMemory()) >> 20;
                g.drawString(font, String.format("AVG %.0f  1%% LOW %.0f  FREE %d MB", 1000 / avg, 1000 / low, free),
                        cx, y + 208, 0xFFFFFFFF);
            }
        } else if (tab == 5) {
            line = y + 50;
            var mods = FabricLoader.getInstance().getAllMods().stream()
                    .map(m -> m.getMetadata().getName() + "  " + m.getMetadata().getVersion().getFriendlyString())
                    .filter(s -> s.toLowerCase().contains(search.toLowerCase())).sorted().toList();
            int rows = (h - 60) / 11;
            scroll = Math.clamp(scroll, 0, Math.max(0, mods.size() - rows));
            for (int i = scroll; i < Math.min(mods.size(), scroll + rows); i++, line += 11) {
                Ui.box(g, cx - 2, line - 2, w - 112, 10, 0xD01C1C24);
                g.drawString(font, font.plainSubstrByWidth(mods.get(i), w - 116), cx, line, 0xFFD0D0D6);
            }
        } else if (tab == 6) {
            for (String s : new String[] {"PHOENIX LCX 2.6.0", "Rise Above Limits.", "",
                    t("Planlanan (henüz yok):", "Planned (not yet):"), "Kit Manager, Block Overlay",
                    "Custom Fog, Glint", t("Android arayüzü", "Android UI")}) {
                if (!s.isEmpty()) Ui.box(g, cx - 2, line - 2, w - 112, 11, 0xD01C1C24);
                g.drawString(font, s, cx, line, 0xFFD0D0D6);
                line += 12;
            }
        }
        g.pose().popMatrix();
    }

    private void graph(GuiGraphics g, int gx, int gy, double[] data, String label) {
        int gw = w - 114, gh = 56;
        Ui.box(g, gx, gy, gw, gh, 0xF016161B);
        if (data.length == 0) {
            g.drawString(font, label + ": " + t("veri için oyna", "play to collect"), gx + 6, gy + 6, 0xFF92929B);
            return;
        }
        int count = Math.min(data.length, gw - 8), from = data.length - count;
        double max = 1;
        for (int i = from; i < data.length; i++) max = Math.max(max, data[i]);
        for (int i = 0; i < count; i++) {
            int px = gx + 4 + i * (gw - 8) / count;
            g.fill(px, gy + gh - 3 - (int) (data[from + i] * (gh - 20) / max), px + 1, gy + gh - 3, Ui.accent());
        }
        g.drawString(font, String.format("%s: %.0f   max %.0f", label, data[data.length - 1], max),
                gx + 6, gy + 5, 0xFFFFFFFF);
    }

    private long openedAt = System.currentTimeMillis(), closeAt;

    // 0 = yerinde; açılırken aşağıdan gelir, kapanırken aşağı kayar
    private float slide() {
        long now = System.currentTimeMillis();
        float k = closeAt > 0 ? Math.min(1, (now - closeAt) / 160f) : 1 - Math.min(1, (now - openedAt) / 180f);
        return k * k;
    }

    @Override
    public void tick() {
        if (closeAt > 0 && System.currentTimeMillis() - closeAt >= 160) minecraft.setScreen(parent);
    }

    // Pencereyi üst çubuğundan tutup sürükle
    private boolean moving;

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent e, boolean dbl) {
        if (super.mouseClicked(e, dbl)) return true;
        moving = e.x() >= x && e.x() < x + w && e.y() >= y && e.y() < y + 24;
        return moving;
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent e, double dx, double dy) {
        if (!moving) return super.mouseDragged(e, dx, dy);
        int nx = (int) Math.clamp(x + dx, 0, Math.max(0, width - w));
        int ny = (int) Math.clamp(y + dy, 0, Math.max(0, height - h));
        Config.set("win.x", nx - (width - w) / 2);
        Config.set("win.y", ny - (height - h) / 2);
        rebuildWidgets();
        return true;
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent e) {
        moving = false;
        return super.mouseReleased(e);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (tab == 5) scroll -= (int) Math.signum(sy) * 2;
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (getFocused() instanceof EditBox) return super.keyPressed(event);
        if (Phoenix.open.matches(event) || Phoenix.open2.matches(event)) {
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
