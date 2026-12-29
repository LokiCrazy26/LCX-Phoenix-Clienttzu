package com.phoenixlcx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class Phoenix implements ClientModInitializer {
    static KeyMapping open, open2, quick, editor;
    static final java.util.ArrayDeque<int[]> HISTORY = new java.util.ArrayDeque<>();
    private static int ticks, lowSeconds, cooldown;
    private static Preset suggestion;

    static final java.util.ArrayDeque<Float> FRAMES = new java.util.ArrayDeque<>();
    private static long lastFrame;

    @Override
    public void onInitializeClient() {
        Config.load();
        Combat.init();
        Modules.init();
        Extras.init();
        TargetBox.init();
        Cosmetics.init();
        Pvp25.init();
        ChatHeads.init();
        KeyMapping.Category cat = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("phoenixlcx", "main"));
        View.init(cat);
        open = key("key.phoenixlcx.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, cat);
        open2 = key("key.phoenixlcx.menu2", GLFW.GLFW_KEY_DELETE, cat);
        quick = key("key.phoenixlcx.quick", GLFW.GLFW_KEY_J, cat);
        editor = key("key.phoenixlcx.hud", GLFW.GLFW_KEY_F6, cat);
        KeyMapping accept = key("key.phoenixlcx.accept", GLFW.GLFW_KEY_Y, cat);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen) mc.setScreen(new MainMenu());
            Combat.tick(mc);
            boolean pressed = false;
            while (open.consumeClick()) pressed = true;
            while (open2.consumeClick()) pressed = true;
            while (editor.consumeClick()) if (mc.screen == null) mc.setScreen(new HudEditor(null));
            if (pressed && mc.screen == null) mc.setScreen(new ControlCenter(null, 0));
            while (accept.consumeClick()) {
                if (suggestion != null) { suggestion.apply(mc); suggestion = null; }
            }
            while (quick.consumeClick()) if (mc.screen == null) mc.setScreen(new QuickSettings());
            if (++ticks % 20 == 0) watch(mc);
            if (ticks % 10 == 0 && mc.player != null) {
                Runtime r = Runtime.getRuntime();
                HISTORY.add(new int[] {mc.getFps(), (int) ((r.totalMemory() - r.freeMemory()) >> 20)});
                if (HISTORY.size() > 100) HISTORY.poll();
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("phoenixlcx", "hud"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            long now = System.nanoTime();
            float ms = (now - lastFrame) / 1_000_000f;
            lastFrame = now;
            if (ms < 1000 && mc.screen == null) {
                FRAMES.add(ms);
                if (FRAMES.size() > 2000) FRAMES.poll();
            }
            if (mc.player != null && !mc.options.hideGui) PvpHud.render(g, mc);
        });
    }

    // Saniyede bir: FPS 10 sn boyunca düşükse SADECE öneri gösterir, onaysız değiştirmez.
    private static void watch(Minecraft mc) {
        if (cooldown > 0) cooldown--;
        if (!Config.on("optimizer", false) || mc.player == null || mc.screen != null || !mc.isWindowActive()) {
            lowSeconds = 0;
            return;
        }
        lowSeconds = mc.getFps() < Math.min(40, mc.options.framerateLimit().get() - 5) ? lowSeconds + 1 : 0;
        if (lowSeconds >= 10 && cooldown == 0) {
            suggestion = Preset.lower(mc);
            mc.player.displayClientMessage(Component.translatable("phoenixlcx.suggest", suggestion.label), false);
            lowSeconds = 0;
            cooldown = 120;
        }
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category cat) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(name, InputConstants.Type.KEYSYM, code, cat));
    }
}
