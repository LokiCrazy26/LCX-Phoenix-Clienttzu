package com.phoenixlcx;

import static com.phoenixlcx.Ui.t;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;

public class PvpHud {
    public static final String[] IDS = {"info", "keys", "armor", "potions", "combat", "target", "death",
            "world", "extra", "pvp25"};
    public static final int[][] SIZE = new int[10][2];
    private static final int[][] POS = new int[10][2];
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean leftDown, rightDown;

    public static int x(int i, int width) { return POS[i][0]; }
    public static int y(int i, int height) { return POS[i][1]; }
    public static float scale(int i) { return (float) Config.num("hud." + IDS[i] + ".s", 1); }

    public static void render(GuiGraphics g, Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean l = mc.options.keyAttack.isDown(), r = mc.options.keyUse.isDown();
        if (l && !leftDown) LEFT.add(now);
        if (r && !rightDown) RIGHT.add(now);
        leftDown = l;
        rightDown = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();

        int w = g.guiWidth(), h = g.guiHeight();
        // Otomatik dizilim: sol sütun(lar) ve sağ sütun(lar), üst üste binmez
        int leftX = 4, leftY = 4, leftW = 0, rightEdge = w - 4, rightY = 4, rightW = 0;
        for (int i : new int[] {0, 4, 6, 8, 9, 7, 3, 1, 2, 5}) {
            float s = scale(i);
            int cw = (int) (SIZE[i][0] * s), ch = (int) (SIZE[i][1] * s), px, py;
            boolean leftSide = i == 0 || i == 4 || i == 6 || i == 8 || i == 9;
            if (leftSide) {
                if (leftY + ch > h - 96 && leftY > 4) {
                    leftX += leftW + 4;
                    leftY = 4;
                    leftW = 0;
                }
                px = leftX;
                py = leftY;
            } else if (i == 7 || i == 3) {
                if (rightY + ch > h - 90 && rightY > 4) {
                    rightEdge -= rightW + 4;
                    rightY = 4;
                    rightW = 0;
                }
                px = rightEdge - cw;
                py = rightY;
            } else if (i == 1) {
                px = 4;
                py = h - ch - 4;
            } else if (i == 2) {
                px = w - cw - 4;
                py = h - ch - 4;
            } else {
                px = (w - cw) / 2;
                py = h / 2 + 34;
            }
            boolean custom = Config.P.containsKey("hud." + IDS[i] + ".x");
            if (custom) {
                px = (int) (Config.num("hud." + IDS[i] + ".x", 0) * w);
                py = (int) (Config.num("hud." + IDS[i] + ".y", 0) * h);
            }
            POS[i][0] = px;
            POS[i][1] = py;
            g.pose().pushMatrix();
            g.pose().translate(px, py);
            g.pose().scale(s, s);
            draw(g, mc, i);
            g.pose().popMatrix();
            if (!custom && SIZE[i][1] > 0) {
                int realW = (int) (SIZE[i][0] * s), used = (int) (SIZE[i][1] * s) + 4;
                if (leftSide) {
                    leftY += used;
                    leftW = Math.max(leftW, realW);
                } else if (i == 7 || i == 3) {
                    rightY += used;
                    rightW = Math.max(rightW, realW);
                }
            }
        }
    }

    private static void draw(GuiGraphics g, Minecraft mc, int i) {
        SIZE[i][0] = SIZE[i][1] = 0;
        switch (i) {
            case 0 -> card(g, mc, i, t("SİSTEM", "SYSTEM"), info(mc));
            case 1 -> { if (Config.on("keys", true)) keys(g, mc); }
            case 2 -> { if (Config.on("armor", true)) armor(g, mc); }
            case 3 -> { if (Config.on("potions", true)) potions(g, mc); }
            case 4 -> { if (Config.on("combat", true)) card(g, mc, i, t("SAVAŞ", "COMBAT"), combat(mc)); }
            case 5 -> { if (Config.on("target", true)) target(g, mc); }
            case 6 -> { if (Config.on("death", true)) death(g, mc); }
            case 7 -> card(g, mc, i, t("DÜNYA", "WORLD"), Modules.info(mc));
            case 8 -> card(g, mc, i, t("ARAÇLAR", "TOOLS"), Extras.hud(g, mc));
            default -> card(g, mc, i, "PVP", Pvp25.hud(g, mc));
        }
    }

    private static int bg() { return (int) (Config.num("alpha", 55) * 2.55) << 24 | 0x0B0B0F; }

    private static void frame(GuiGraphics g, Minecraft mc, int i, String title, int w, int h) {
        Ui.box(g, 0, 0, w, h, bg());
        g.fill(2, 0, w - 2, 1, Ui.frame());
        g.drawString(mc.font, title, 5, 4, Ui.accent());
        SIZE[i][0] = w;
        SIZE[i][1] = h;
    }

    // "Etiket: değer" satırlarını solda etiket, sağda değer olarak çizer
    private static void card(GuiGraphics g, Minecraft mc, int i, String title, List<String> lines) {
        if (lines.isEmpty()) return;
        var rows = new ArrayList<String[]>();
        int width = mc.font.width(title) + 12;
        for (String line : lines) {
            int cut = line.indexOf(": "), skip = 2;
            if (cut < 0) {
                cut = line.lastIndexOf(' ');
                skip = 1;
            }
            String[] row = cut < 0 ? new String[] {line, ""} : new String[] {line.substring(0, cut), line.substring(cut + skip)};
            rows.add(row);
            width = Math.max(width, mc.font.width(row[0]) + mc.font.width(row[1]) + 22);
        }
        frame(g, mc, i, title, width, 17 + rows.size() * 11);
        int y = 15;
        for (String[] row : rows) {
            g.fill(3, y - 1, width - 3, y, 0x18FFFFFF);
            g.drawString(mc.font, row[0], 5, y + 1, 0xFFAAAAB2);
            g.drawString(mc.font, row[1], width - 5 - mc.font.width(row[1]), y + 1, 0xFFFFFFFF);
            y += 11;
        }
    }

    private static List<String> info(Minecraft mc) {
        var lines = new ArrayList<String>();
        Runtime r = Runtime.getRuntime();
        var p = mc.player;
        var entry = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(p.getUUID());
        if (Config.on("fps", true)) lines.add("FPS: " + mc.getFps());
        if (Config.on("ram", true)) lines.add("RAM: " + ((r.totalMemory() - r.freeMemory()) >> 20) + " MB");
        if (Config.on("ping", true)) lines.add("Ping: " + (entry == null ? "-" : entry.getLatency() + " ms"));
        if (Config.on("xyz", true)) lines.add("XYZ: " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ());
        if (Config.on("dir", true)) lines.add(t("Yön: ", "Facing: ") + p.getDirection().getName().toUpperCase());
        return lines;
    }

    private static List<String> combat(Minecraft mc) {
        var inv = mc.player.getInventory();
        int totem = 0, apple = 0, pearl = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var st = inv.getItem(i);
            if (st.is(Items.TOTEM_OF_UNDYING)) totem += st.getCount();
            if (st.is(Items.GOLDEN_APPLE) || st.is(Items.ENCHANTED_GOLDEN_APPLE)) apple += st.getCount();
            if (st.is(Items.ENDER_PEARL)) pearl += st.getCount();
        }
        return List.of("Combo: " + Combat.combo, "Totem: " + totem, "Gapple: " + apple, "Pearl: " + pearl);
    }

    private static void potions(GuiGraphics g, Minecraft mc) {
        int y = 0;
        for (var e : mc.player.getActiveEffects()) {
            int sec = e.getDuration() / 20;
            boolean ending = !e.isInfiniteDuration() && sec < 10;
            String name = e.getEffect().value().getDisplayName().getString()
                    + (e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "");
            String time = e.isInfiniteDuration() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
            int tint = e.getEffect().value().getColor() & 0xFFFFFF;
            Ui.box(g, 0, y, 124, 24, bg());
            g.fillGradient(2, y + 1, 122, y + 23, 0x55000000 | tint, 0x10000000 | tint);
            g.fill(0, y + 3, 2, y + 21, 0xFF000000 | tint);
            Ui.box(g, 2, y + 2, 20, 20, 0x70000000);
            g.blitSprite(RenderPipelines.GUI_TEXTURED, Gui.getMobEffectSprite(e.getEffect()), 3, y + 3, 18, 18);
            g.drawString(mc.font, mc.font.plainSubstrByWidth(name, 96), 25, y + 4, 0xFFFFFFFF);
            boolean blink = ending && System.currentTimeMillis() / 300 % 2 == 0;
            g.drawString(mc.font, time, 25, y + 14, ending ? (blink ? 0xFFFF4444 : 0xFFFFAAAA) : 0xFFAAAAB2);
            float left = e.isInfiniteDuration() ? 1 : Math.min(1f, sec / 180f);
            g.fill(58, y + 17, 118, y + 19, 0x40FFFFFF);
            g.fill(58, y + 17, 58 + (int) (60 * left), y + 19, ending ? 0xFFFF4444 : Ui.accent());
            y += 27;
        }
        SIZE[3][0] = y == 0 ? 0 : 124;
        SIZE[3][1] = y == 0 ? 0 : y - 3;
    }

    private static void armor(GuiGraphics g, Minecraft mc) {
        var slots = new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        boolean any = false;
        for (var slot : slots) any |= !mc.player.getItemBySlot(slot).isEmpty();
        if (!any) return;
        frame(g, mc, 2, t("ZIRH", "ARMOR"), 62, 89);
        int y = 15;
        for (var slot : slots) {
            var stack = mc.player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                g.renderItem(stack, 4, y);
                if (stack.isDamageableItem()) {
                    float left = 1f - (float) stack.getDamageValue() / stack.getMaxDamage();
                    int color = left > 0.5f ? 0xFF36C979 : left > 0.2f ? 0xFFE7AE38 : 0xFFE64C4C;
                    g.drawString(mc.font, "" + (stack.getMaxDamage() - stack.getDamageValue()), 24, y + 3, color);
                    g.fill(24, y + 13, 24 + (int) (32 * left), y + 14, color);
                }
            }
            y += 18;
        }
    }

    private static void target(GuiGraphics g, Minecraft mc) {
        if (!(mc.crosshairPickEntity instanceof LivingEntity e) || e.isInvisible()) return;
        String name = mc.font.plainSubstrByWidth(e.getName().getString(), 110);
        frame(g, mc, 5, name, 124, 38);
        g.fill(5, 16, 119, 21, 0x40FFFFFF);
        g.fill(5, 16, 5 + (int) (114 * Math.clamp(e.getHealth() / e.getMaxHealth(), 0, 1)), 21, 0xFFE64C4C);
        g.drawString(mc.font, String.format("HP %.1f", e.getHealth()), 5, 26, 0xFFFFFFFF);
        String right = String.format("%.1f m", mc.player.distanceTo(e));
        g.drawString(mc.font, right, 119 - mc.font.width(right), 26, 0xFFAAAAB2);
    }

    private static void death(GuiGraphics g, Minecraft mc) {
        if (Combat.DEATHS.isEmpty()) return;
        String[] last = Combat.DEATHS.get(0).split(" \\| ", 2);
        frame(g, mc, 6, t("SON ÖLÜM", "LAST DEATH"), 170, 39);
        g.drawString(mc.font, mc.font.plainSubstrByWidth(last[0], 160), 5, 16, 0xFFFFFFFF);
        if (last.length > 1) g.drawString(mc.font, mc.font.plainSubstrByWidth(last[1], 160), 5, 27, 0xFFAAAAB2);
    }

    private static void keys(GuiGraphics g, Minecraft mc) {
        var o = mc.options;
        key(g, mc, "W", o.keyUp, 22, 0, 20);
        key(g, mc, "A", o.keyLeft, 0, 22, 20);
        key(g, mc, "S", o.keyDown, 22, 22, 20);
        key(g, mc, "D", o.keyRight, 44, 22, 20);
        key(g, mc, "L " + LEFT.size(), o.keyAttack, 0, 44, 31);
        key(g, mc, "R " + RIGHT.size(), o.keyUse, 33, 44, 31);
        key(g, mc, "___", o.keyJump, 0, 66, 64);
        SIZE[1][0] = 64;
        SIZE[1][1] = 86;
    }

    private static void key(GuiGraphics g, Minecraft mc, String text, KeyMapping k, int x, int y, int w) {
        Ui.box(g, x, y, w, 20, k.isDown() ? Ui.accent() : bg());
        g.fill(x + 2, y + 19, x + w - 2, y + 20, k.isDown() ? 0xFFFFFFFF : 0x30FFFFFF);
        g.drawCenteredString(mc.font, text, x + w / 2, y + 6, 0xFFFFFFFF);
    }
}
