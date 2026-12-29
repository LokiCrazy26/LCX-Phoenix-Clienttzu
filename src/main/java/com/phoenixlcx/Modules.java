package com.phoenixlcx;

import static com.phoenixlcx.Ui.t;

import java.time.LocalTime;
import java.util.ArrayList;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.HitResult;

public class Modules {
    static void init() {
        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            // Drop koruması: değerli eşyada Q tuşunu yutar
            var held = mc.player.getMainHandItem();
            if (Config.on("nodrop", false) && (held.isDamageableItem() || held.is(Items.TOTEM_OF_UNDYING))) {
                while (mc.options.keyDrop.consumeClick()) { }
            }
            // Fullbright: yalnızca istemcide gece görüşü
            var effect = mc.player.getEffect(MobEffects.NIGHT_VISION);
            boolean ours = effect != null && effect.getAmplifier() == 4;
            if (Config.on("bright", false)) {
                if (effect == null || (ours && effect.getDuration() < 300)) {
                    mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 4, false, false, false));
                }
            } else if (ours) mc.player.removeEffect(MobEffects.NIGHT_VISION);
        });

        // ESC menüsünde "Bağlantıyı Kes" düğmesinin üstüne ayar düğmesi
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof PauseScreen)) return;
            var widgets = Screens.getButtons(screen);
            AbstractWidget last = null;
            for (var widget : widgets) if (last == null || widget.getY() > last.getY()) last = widget;
            if (last == null) return;
            int y = last.getY();
            last.setY(y + 24);
            widgets.add(new Ui.Btn(w / 2 - 102, y, 204, 20, "Phoenix LCX Client Settings", Items.BLAZE_POWDER,
                    () -> client.setScreen(new ControlCenter(screen, 0))));
        });

        HudElementRegistry.replaceElement(VanillaHudElements.STATUS_EFFECTS, old -> (g, delta) -> {
            if (!Config.on("potions", true)) old.render(g, delta);
        });

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, old -> (g, delta) -> {
            if (!Config.on("cross", false)) {
                old.render(g, delta);
                return;
            }
            int x = g.guiWidth() / 2, y = g.guiHeight() / 2;
            int len = (int) Config.num("cross.len", 4), gap = (int) Config.num("cross.gap", 2), c = Ui.accent();
            g.fill(x - gap - len, y, x - gap, y + 1, c);
            g.fill(x + gap + 1, y, x + gap + len + 1, y + 1, c);
            g.fill(x, y - gap - len, x + 1, y - gap, c);
            g.fill(x, y + gap + 1, x + 1, y + gap + len + 1, c);
        });
    }

    // Saat, gün, TPS, sunucu ve aktif modüller
    static java.util.List<String> info(Minecraft mc) {
        var lines = new ArrayList<String>();
        if (Config.on("clock", true)) lines.add(t("Saat ", "Time ") + LocalTime.now().toString().substring(0, 5));
        if (Config.on("day", true)) lines.add(t("Gün ", "Day ") + mc.level.getDayTime() / 24000);
        if (Config.on("tps", true)) {
            var server = mc.getSingleplayerServer();
            lines.add("TPS " + (server == null ? "-"
                    : String.format("%.1f", Math.min(20, 1e9 / Math.max(1, server.getAverageTickTimeNanos())))));
        }
        if (Config.on("server", true)) {
            var data = mc.getCurrentServer();
            lines.add("Server: " + (data == null ? t("Tek oyunculu", "Singleplayer") : data.ip));
        }
        if (Config.on("modules", false)) {
            String[][] mods = {{"bright", "Fullbright"},
                    {"nodrop", "Drop Guard"}, {"cross", "Crosshair"}};
            for (String[] m : mods) if (Config.on(m[0], false)) lines.add("+ " + m[1]);
        }
        return lines;
    }
}
