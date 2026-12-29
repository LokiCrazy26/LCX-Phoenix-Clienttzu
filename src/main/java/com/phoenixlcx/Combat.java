package com.phoenixlcx;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

public class Combat {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("phoenixlcx-deaths.txt");
    static final List<String> DEATHS = new ArrayList<>(), FEED = new ArrayList<>();
    static int kills, deaths, combo, streak;
    private static int target, idle, wait;
    private static boolean dead;
    private static String cause = "?", place = "";

    static void init() {
        try { DEATHS.addAll(Files.readAllLines(FILE)); } catch (Exception ignored) { }

        // Sadece sayar; saldırıyı değiştirmez veya otomatik vurmaz
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && player == Minecraft.getInstance().player && entity instanceof LivingEntity) {
                combo = entity.getId() == target ? combo + 1 : 1;
                target = entity.getId();
                idle = 0;
            }
            return InteractionResult.PASS;
        });

        // Vanilla ölüm mesajlarından kill feed ve ölüm sebebi
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            var mc = Minecraft.getInstance();
            if (overlay || mc.player == null || !(message.getContents() instanceof TranslatableContents c)
                    || !c.getKey().startsWith("death.")) return;
            Object[] args = c.getArgs();
            if (args.length == 0) return;
            String me = mc.player.getName().getString();
            add(FEED, message.getString(), 5);
            if (text(args[0]).contains(me)) cause = message.getString();
            else if (args.length > 1 && text(args[1]).contains(me)) {
                kills++;
                streak++;
            }
        });
    }

    static void tick(Minecraft mc) {
        var p = mc.player;
        if (p == null) {
            dead = false;
            return;
        }
        if (++idle > 60 || p.hurtTime > 0) combo = 0;
        if (p.isDeadOrDying() && !dead) {
            deaths++;
            streak = 0;
            combo = 0;
            String dim = p.level().dimension().toString().replaceAll(".* / |\\]", "").replace("minecraft:", "");
            place = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM HH:mm")) + "  " + dim
                    + "  " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
            wait = 20; // ölüm mesajının gelmesini bekle
        }
        dead = p.isDeadOrDying();
        if (wait > 0 && --wait == 0) {
            add(DEATHS, place + " | " + cause, 50);
            cause = "?";
            save();
        }
    }

    static void clear() {
        DEATHS.clear();
        save();
    }

    private static String text(Object o) { return o instanceof Component c ? c.getString() : String.valueOf(o); }

    private static void add(List<String> list, String entry, int max) {
        list.add(0, entry);
        if (list.size() > max) list.remove(list.size() - 1);
    }

    private static void save() {
        try { Files.write(FILE, DEATHS); }
        catch (Exception e) { System.err.println("PHOENIX LCX: ölüm geçmişi kaydedilemedi: " + e); }
    }
}
