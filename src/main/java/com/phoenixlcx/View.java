package com.phoenixlcx;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

// Free look
public class View {
    public static boolean look;
    public static float yaw, pitch;
    private static KeyMapping lookKey;

    static void init(KeyMapping.Category cat) {
        lookKey = key("freelook", GLFW.GLFW_KEY_LEFT_ALT, cat);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            var p = mc.player;
            boolean wantLook = p != null && (Config.on("looklock", false) || mc.screen == null && lookKey.isDown());
            if (wantLook && !look) start(p.getYRot(), p.getXRot());
            look = wantLook;
        });
    }

    private static void start(float y, float x) { yaw = y; pitch = x; }

    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }

    // Kameranın olacağı yer; null ise vanilla kamera kalır
    public static Vec3 position() {
        var mc = Minecraft.getInstance();
        if (mc.player == null) return null;
        Vec3 forward = Vec3.directionFromRotation(pitch, yaw);
        if (!look) return null;
        Vec3 eye = mc.player.getEyePosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        // Duvarın arkasını göstermemek için kamera bloğa çarpınca yaklaşır
        var hit = mc.player.level().clip(new ClipContext(eye, eye.add(forward.scale(-4.3)),
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        double distance = hit.getType() == HitResult.Type.MISS ? 4 : Math.max(0, hit.getLocation().distanceTo(eye) - 0.3);
        return eye.add(forward.scale(-distance));
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category cat) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.phoenixlcx." + name, InputConstants.Type.KEYSYM, code, cat));
    }
}
