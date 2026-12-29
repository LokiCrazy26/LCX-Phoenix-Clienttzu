package com.phoenixlcx;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

// 10 şekil x 15 efekt = 150 kozmetik. Yalnızca senin ekranında görünür.
public class Cosmetics {
    static final String[][] SHAPES = {{"Hale", "Halo"}, {"Kanat", "Wings"}, {"İz", "Trail"}, {"Taç", "Crown"},
            {"Yörünge", "Orbit"}, {"Sarmal", "Spiral"}, {"Aura", "Aura"}, {"Kuyruk", "Tail"},
            {"Boynuz", "Horns"}, {"Ayak halkası", "Foot ring"}};
    static final String[][] STYLES = {{"Alev", "Flame"}, {"Ruh ateşi", "Soul fire"}, {"Kor", "Ember"},
            {"Yıldız", "Star"}, {"Kalp", "Heart"}, {"Zümrüt", "Emerald"}, {"Büyü", "Enchant"}, {"Portal", "Portal"},
            {"Nota", "Note"}, {"Kar", "Snow"}, {"Sakura", "Sakura"}, {"Şimşek", "Spark"}, {"Altın", "Gold"},
            {"Turkuaz", "Teal"}, {"Totem", "Totem"}};
    private static final SimpleParticleType[] PARTICLES = {ParticleTypes.FLAME, ParticleTypes.SOUL_FIRE_FLAME,
            ParticleTypes.SMALL_FLAME, ParticleTypes.END_ROD, ParticleTypes.HEART, ParticleTypes.HAPPY_VILLAGER,
            ParticleTypes.ENCHANT, ParticleTypes.PORTAL, ParticleTypes.NOTE, ParticleTypes.SNOWFLAKE,
            ParticleTypes.CHERRY_LEAVES, ParticleTypes.ELECTRIC_SPARK, ParticleTypes.WAX_ON,
            ParticleTypes.SCRAPE, ParticleTypes.TOTEM_OF_UNDYING};
    private static int ticks;

    static int style(int shape) { return (int) Config.num("cos.s." + shape, -1); }

    static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            var p = mc.player;
            if (p == null || mc.level == null || mc.isPaused() || p.isInvisible() || ++ticks % 4 != 0) return;
            double yaw = Math.toRadians(p.yBodyRot), t = ticks * 0.08;
            double fx = -Math.sin(yaw), fz = Math.cos(yaw), sx = fz, sz = -fx;
            double top = p.getBbHeight();
            for (int shape = 0; shape < SHAPES.length; shape++) {
                int st = style(shape);
                if (st < 0 || st >= PARTICLES.length) continue;
                // Noktalar oyuncuya göre: (yan, yükseklik, ileri)
                double[][] pts = switch (shape) {
                    case 0 -> ring(10, 0.35, top + 0.3, t);
                    case 1 -> {
                        double[][] w = new double[28][];
                        for (int i = 0; i < 28; i++) {
                            int n = i / 4 + 1, side = i % 2 == 0 ? 1 : -1;
                            w[i] = new double[] {side * n * 0.15,
                                    1.15 + Math.sin(n / 7.0 * Math.PI) * 0.45 - (i / 2 % 2) * 0.22, -0.3};
                        }
                        yield w;
                    }
                    case 2 -> new double[][] {{0, 0.1, -0.4}, {0.15, 0.3, -0.5}};
                    case 3 -> {
                        double[][] c = ring(8, 0.3, top + 0.1, 0);
                        for (int i = 0; i < 8; i += 2) c[i][1] += 0.18;
                        yield c;
                    }
                    case 4 -> new double[][] {{Math.cos(t * 3) * 0.9, 1, Math.sin(t * 3) * 0.9},
                            {-Math.cos(t * 3) * 0.9, 1, -Math.sin(t * 3) * 0.9}};
                    case 5 -> {
                        double h = (ticks % 80) / 80.0 * top;
                        yield new double[][] {{Math.cos(t * 4) * 0.6, h, Math.sin(t * 4) * 0.6},
                                {-Math.cos(t * 4) * 0.6, h, -Math.sin(t * 4) * 0.6}};
                    }
                    case 6 -> new double[][] {{(Math.random() - 0.5) * 1.2, Math.random() * top, (Math.random() - 0.5) * 1.2},
                            {(Math.random() - 0.5) * 1.2, Math.random() * top, (Math.random() - 0.5) * 1.2}};
                    case 7 -> {
                        double[][] tail = new double[6][];
                        for (int i = 0; i < 6; i++) {
                            tail[i] = new double[] {Math.sin(t * 2 + i * 0.6) * 0.1 * i, 0.8 - i * 0.07, -0.3 - i * 0.18};
                        }
                        yield tail;
                    }
                    case 8 -> new double[][] {{0.25, top + 0.05, 0}, {0.35, top + 0.2, 0}, {0.38, top + 0.36, 0},
                            {-0.25, top + 0.05, 0}, {-0.35, top + 0.2, 0}, {-0.38, top + 0.36, 0}};
                    default -> ring(14, 0.8, 0.08, -t);
                };
                for (double[] q : pts) {
                    mc.level.addParticle(PARTICLES[st], p.getX() + sx * q[0] + fx * q[2], p.getY() + q[1],
                            p.getZ() + sz * q[0] + fz * q[2], 0, 0, 0);
                }
            }
        });
    }

    private static double[][] ring(int n, double radius, double height, double spin) {
        double[][] out = new double[n][];
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + spin;
            out[i] = new double[] {Math.cos(a) * radius, height, Math.sin(a) * radius};
        }
        return out;
    }
}
