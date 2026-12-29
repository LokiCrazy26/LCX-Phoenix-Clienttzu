package com.phoenixlcx;

import com.phoenixlcx.mixin.PostEffectInvoker;
import java.util.ArrayList;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

// 25 PvP göstergesi: yalnızca kendi verini gösterir, hiçbir şeyi otomatik yapmaz
public class Pvp25 {
    static final String[] NAMES = {"Health", "Absorption", "Food", "Armor Pts", "Item Dur.", "Arrows", "XP Bottles",
            "Crystals", "Obsidian", "Splash Pots", "Cobwebs", "Wind Chg.", "Low HP", "Low Totem", "Low Armor",
            "Shield", "Cooldown", "Fall Dist.", "Sprint", "Max Combo", "Hits", "Dmg Taken", "Dmg Dealt",
            "Killstreak", "Bow Charge"};
    private static final Identifier BLUR = Identifier.fromNamespaceAndPath("phoenixlcx", "motion_blur");
    private static final Identifier SATURATION = Identifier.fromNamespaceAndPath("phoenixlcx", "saturation");
    static float dealt;
    private static float lastHealth, taken;
    private static int hits, maxCombo;
    private static final java.util.Set<String> seen = new java.util.HashSet<>();

    static void init() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && player == Minecraft.getInstance().player && entity instanceof LivingEntity) hits++;
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            var renderer = mc.gameRenderer;
            var current = renderer.currentPostEffect();
            Identifier wanted = mc.level == null ? null : Config.on("blur", false) ? BLUR
                    : Config.on("saturation", false) ? SATURATION : null;
            boolean ours = BLUR.equals(current) || SATURATION.equals(current);
            if (ours && !current.equals(wanted)) renderer.clearPostEffect();
            if (wanted != null && renderer.currentPostEffect() == null && renderer instanceof PostEffectInvoker invoker) {
                invoker.phoenix$setPostEffect(wanted);
            }

            var p = mc.player;
            if (p == null) {
                lastHealth = 0;
                seen.clear();
                return;
            }
            float hp = p.getHealth() + p.getAbsorptionAmount();
            if (hp < lastHealth) taken = lastHealth - hp;
            lastHealth = hp;
            maxCombo = Math.max(maxCombo, Combat.combo);
            // Arkadaş sunucuya girince haber ver
            for (String friend : FriendsScreen.friends()) {
                boolean here = FriendsScreen.online(mc, friend);
                if (!here) seen.remove(friend);
                else if (seen.add(friend)) {
                    p.displayClientMessage(net.minecraft.network.chat.Component.literal("§6[Phoenix] §f" + friend
                            + Ui.t(" bu sunucuda", " is on this server")), false);
                }
            }
        });
    }

    static boolean on(int i) { return Config.on("p25." + i, false); }

    static void all(boolean value) {
        for (int i = 0; i < NAMES.length; i++) Config.set("p25." + i, value);
    }

    private static int count(Minecraft mc, Item item) {
        var inv = mc.player.getInventory();
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(item)) n += inv.getItem(i).getCount();
        return n;
    }

    private static String value(Minecraft mc, int i) {
        var p = mc.player;
        var held = p.getMainHandItem();
        return switch (i) {
            case 0 -> String.format("%.1f / %.0f", p.getHealth(), p.getMaxHealth());
            case 1 -> String.format("%.1f", p.getAbsorptionAmount());
            case 2 -> p.getFoodData().getFoodLevel() + String.format(" (%.1f)", p.getFoodData().getSaturationLevel());
            case 3 -> p.getArmorValue() + " T" + (int) p.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
            case 4 -> held.isDamageableItem() ? "" + (held.getMaxDamage() - held.getDamageValue()) : "-";
            case 5 -> {
                var inv = p.getInventory();
                int n = 0;
                for (int s = 0; s < inv.getContainerSize(); s++) {
                    if (inv.getItem(s).is(ItemTags.ARROWS)) n += inv.getItem(s).getCount();
                }
                yield "" + n;
            }
            case 6 -> "" + count(mc, Items.EXPERIENCE_BOTTLE);
            case 7 -> "" + count(mc, Items.END_CRYSTAL);
            case 8 -> "" + count(mc, Items.OBSIDIAN);
            case 9 -> "" + count(mc, Items.SPLASH_POTION);
            case 10 -> "" + count(mc, Items.COBWEB);
            case 11 -> "" + count(mc, Items.WIND_CHARGE);
            case 12 -> p.getHealth() <= 8 ? "!!" : "OK";
            case 13 -> count(mc, Items.TOTEM_OF_UNDYING) <= 1 ? "!!" : "OK";
            case 14 -> {
                String state = "OK";
                for (var slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    var a = p.getItemBySlot(slot);
                    if (a.isDamageableItem() && a.getDamageValue() > a.getMaxDamage() * 0.8) state = "!!";
                }
                yield state;
            }
            case 15 -> p.getCooldowns().isOnCooldown(new ItemStack(Items.SHIELD)) ? "DISABLED" : "READY";
            case 16 -> (int) (p.getCooldowns().getCooldownPercent(held, 0) * 100) + "%";
            case 17 -> String.format("%.1f", p.fallDistance);
            case 18 -> p.isSprinting() ? "ON" : "OFF";
            case 19 -> "" + maxCombo;
            case 20 -> "" + hits;
            case 21 -> String.format("%.1f", taken);
            case 22 -> String.format("%.1f", dealt);
            case 23 -> "" + Combat.streak;
            default -> p.isUsingItem() && p.getUseItem().is(Items.BOW)
                    ? Math.min(100, p.getTicksUsingItem() * 5) + "%" : "-";
        };
    }

    static java.util.List<String> hud(GuiGraphics g, Minecraft mc) {
        var lines = new ArrayList<String>();
        var warn = new ArrayList<String>();
        for (int i = 0; i < NAMES.length; i++) {
            if (!on(i)) continue;
            String v = value(mc, i);
            lines.add(NAMES[i] + ": " + v);
            if (v.equals("!!")) warn.add(NAMES[i] + "!");
        }
        g.pose().pushMatrix();
        g.pose().identity();
        for (int i = 0; i < warn.size(); i++) {
            g.drawCenteredString(mc.font, warn.get(i), g.guiWidth() / 2, g.guiHeight() / 2 + 22 + i * 10, 0xFFFF4444);
        }
        g.pose().popMatrix();
        return lines;
    }
}
