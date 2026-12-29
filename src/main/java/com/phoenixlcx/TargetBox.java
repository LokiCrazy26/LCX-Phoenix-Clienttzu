package com.phoenixlcx;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.LivingEntity;

// Animasyonlu mavi gövde çerçevesi: antrenman için, yalnızca kendi dünyanda
public class TargetBox {
    private static LivingEntity target;
    private static int keep, ticks;

    static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            var p = mc.player;
            if (p == null || mc.level == null || mc.isPaused() || !mc.hasSingleplayerServer()
                    || !Config.on("targetbox", false)) {
                target = null;
                return;
            }
            if (mc.crosshairPickEntity instanceof LivingEntity e) {
                target = e;
                keep = 60;
            }
            if (target == null || --keep <= 0 || !target.isAlive() || target.isInvisible()
                    || target.level() != mc.level || !p.hasLineOfSight(target)) {
                target = null;
                return;
            }
            if (++ticks % 2 != 0) return;
            double dx = target.getX() - p.getX(), dz = target.getZ() - p.getZ();
            double len = Math.max(0.01, Math.sqrt(dx * dx + dz * dz));
            double sx = -dz / len, sz = dx / len;                       // bakışa dik yön
            double front = target.getBbWidth() / 2 + 0.05;
            double cx = target.getX() - dx / len * front, cz = target.getZ() - dz / len * front;
            double h = target.getBbHeight(), low = target.getY() + h * 0.38, high = target.getY() + h * 0.78;
            double half = target.getBbWidth() / 2 * (1.0 + 0.12 * Math.sin(ticks * 0.3)); // nabız gibi
            var blue = new DustParticleOptions(0x2E8BFF, 0.45f);
            var light = new DustParticleOptions(0x8FE3FF, 0.45f);
            for (int i = 0; i <= 6; i++) {
                double side = -half + half * 2 * i / 6, up = low + (high - low) * i / 6;
                mc.level.addParticle(blue, cx + sx * side, low, cz + sz * side, 0, 0, 0);
                mc.level.addParticle(blue, cx + sx * side, high, cz + sz * side, 0, 0, 0);
                mc.level.addParticle(blue, cx + sx * half, up, cz + sz * half, 0, 0, 0);
                mc.level.addParticle(blue, cx - sx * half, up, cz - sz * half, 0, 0, 0);
            }
            double scan = low + (high - low) * ((ticks % 20) / 20.0);     // tarama çizgisi
            for (int i = 1; i < 6; i++) {
                double side = -half + half * 2 * i / 6;
                mc.level.addParticle(light, cx + sx * side, scan, cz + sz * side, 0, 0, 0);
            }
        });
    }
}
