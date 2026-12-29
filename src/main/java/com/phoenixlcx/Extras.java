package com.phoenixlcx;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class Extras {
    private static KeyMapping zoom;
    private static ServerData lastServer;
    private static LivingEntity target;
    private static float health, damage;
    private static double reach;
    private static long hitAt, watchStart, watchTotal, joined;
    private static int sinceHurt = 99, jumpTicks = -1;
    private static boolean jumpDown;

    static void init() {
        zoom = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.phoenixlcx.zoom",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("phoenixlcx", "extra"))));

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && player == Minecraft.getInstance().player && entity instanceof LivingEntity e) {
                var box = e.getBoundingBox();
                var eye = player.getEyePosition();
                reach = Math.sqrt(box.distanceToSqr(eye));
                target = e;
                health = e.getHealth();
                damage = 0;
                hitAt = System.currentTimeMillis();
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            var p = mc.player;
            if (mc.getCurrentServer() != null) lastServer = mc.getCurrentServer();
            if (p == null) {
                joined = 0;
                target = null;
                return;
            }
            if (joined == 0) joined = System.currentTimeMillis();
            if (target != null && target.getHealth() < health) {
                damage = health - target.getHealth();
                Pvp25.dealt += damage;
                health = target.getHealth();
            }
            // Jump reset: hasar aldıktan kaç tick sonra zıpladın
            sinceHurt = p.hurtTime > 0 && p.hurtTime == p.hurtDuration - 1 ? 0 : sinceHurt + 1;
            boolean jump = mc.options.keyJump.isDown();
            if (jump && !jumpDown && sinceHurt <= 10) jumpTicks = sinceHurt;
            jumpDown = jump;
        });

        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (!(screen instanceof DisconnectedScreen) || lastServer == null || !Config.on("reconnect", true)) return;
            ServerData server = lastServer;
            Screens.getButtons(screen).add(new Ui.Btn(w / 2 - 100, h - 28, 200, 20, "Reconnect", Items.ENDER_PEARL,
                    () -> ConnectScreen.startConnecting(new TitleScreen(), mc,
                            ServerAddress.parseString(server.ip), server, false, null)));
        });
    }

    public static boolean zooming() {
        return zoom != null && zoom.isDown() && Config.on("zoom", true) && Minecraft.getInstance().screen == null;
    }

    static void stopwatch() {
        if (watchStart == 0) watchStart = System.currentTimeMillis();
        else {
            watchTotal += System.currentTimeMillis() - watchStart;
            watchStart = 0;
        }
    }
    static void resetWatch() { watchStart = watchTotal = 0; }

    static void setWaypoint(Minecraft mc) {
        if (mc.player == null) return;
        Config.set("wp.x", mc.player.getBlockX());
        Config.set("wp.y", mc.player.getBlockY());
        Config.set("wp.z", mc.player.getBlockZ());
        Config.set("wp.on", true);
    }

    static java.util.List<String> hud(GuiGraphics g, Minecraft mc) {
        var p = mc.player;
        long now = System.currentTimeMillis();
        var lines = new ArrayList<String>();
        if (Config.on("reach", true)) lines.add(String.format("Reach %.2f", reach));
        if (Config.on("jump", true)) lines.add("Jump reset: " + (jumpTicks < 0 ? "-" : jumpTicks + " tick"));
        if (Config.on("play", true) && joined > 0) lines.add("Play " + time(now - joined));
        long watch = watchTotal + (watchStart == 0 ? 0 : now - watchStart);
        if (watch > 0) lines.add("Timer " + time(watch));
        if (Config.on("speed", true)) {
            double dx = p.getX() - p.xOld, dz = p.getZ() - p.zOld;
            lines.add(String.format("Speed: %.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20));
        }
        if (Config.on("light", true)) lines.add("Light " + p.level().getMaxLocalRawBrightness(p.blockPosition()));
        if (Config.on("way", true) && Config.on("wp.on", false)) {
            int x = (int) Config.num("wp.x", 0), y = (int) Config.num("wp.y", 0), z = (int) Config.num("wp.z", 0);
            lines.add("WP: " + x + " " + y + " " + z + " (" + (int) Math.sqrt(p.distanceToSqr(x, y, z)) + "m)");
        }
        if (Config.on("tnt", true)) {
            for (var tnt : p.level().getEntitiesOfClass(PrimedTnt.class, p.getBoundingBox().inflate(16))) {
                lines.add(String.format("TNT: %.1f s", tnt.getFuse() / 20.0));
                break;
            }
        }
        // Ekran ortasına göre çizilenler (HUD öğesi konumundan bağımsız)
        g.pose().pushMatrix();
        g.pose().identity();
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
        if (Config.on("hitmark", false) && now - hitAt < 600) {
            for (int i = 3; i < 7; i++) {
                for (int sx : new int[] {-1, 1}) for (int sy : new int[] {-1, 1}) {
                    g.fill(cx + sx * i, cy + sy * i, cx + sx * i + 1, cy + sy * i + 1, 0xFFFFFFFF);
                }
            }
            if (damage > 0) g.drawString(mc.font, String.format("-%.1f", damage), cx + 10, cy - 12, 0xFFFF5555);
        }
        if (Config.on("atkbar", false)) {
            float charge = p.getAttackStrengthScale(0);
            g.fill(cx - 15, cy + 12, cx + 15, cy + 14, 0x90000000);
            g.fill(cx - 15, cy + 12, cx - 15 + (int) (30 * charge), cy + 14, Ui.accent());
        }
        if (Config.on("armorbar", false)) {
            int i = 0;
            for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                var stack = p.getItemBySlot(slot);
                int x = cx - 91 + i++ * 46, y = g.guiHeight() - 62;
                if (!stack.isDamageableItem()) continue;
                float left = 1f - (float) stack.getDamageValue() / stack.getMaxDamage();
                g.fill(x, y, x + 44, y + 3, 0xC0000000);
                g.fill(x, y, x + (int) (44 * left), y + 3, left > 0.5f ? 0xFF36C979 : left > 0.2f ? 0xFFE7AE38 : 0xFFE64C4C);
            }
        }
        g.pose().popMatrix();
        return lines;
    }

    private static String time(long ms) {
        long s = ms / 1000;
        return String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
    }
}
