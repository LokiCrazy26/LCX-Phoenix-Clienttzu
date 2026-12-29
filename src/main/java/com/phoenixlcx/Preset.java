package com.phoenixlcx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;

public enum Preset {
    ULTRA_LOW("ULTRA LOW", 4, 5, 0.5, "MINIMAL", "OFF", 60),
    BALANCED("BALANCED", 8, 6, 0.75, "DECREASED", "FAST", 90),
    HIGH("HIGH PERFORMANCE", 12, 8, 1.0, "DECREASED", "FAST", 144),
    EXTREME("EXTREME", 20, 12, 1.25, "ALL", "FANCY", 260);

    public final String label, particles, clouds;
    final int render, sim, fps;
    final double entity;
    private static Runnable undo;

    Preset(String label, int render, int sim, double entity, String particles, String clouds, int fps) {
        this.label = label; this.render = render; this.sim = sim; this.entity = entity;
        this.particles = particles; this.clouds = clouds; this.fps = fps;
    }

    public void apply(Minecraft mc) {
        var o = mc.options;
        if (undo == null) {
            var list = new OptionInstance<?>[] {o.renderDistance(), o.simulationDistance(),
                    o.entityDistanceScaling(), o.particles(), o.cloudStatus(), o.framerateLimit()};
            Runnable all = () -> {};
            for (var option : list) all = chain(all, remember(option));
            undo = all;
        }
        o.renderDistance().set(render);
        o.simulationDistance().set(sim);
        o.entityDistanceScaling().set(entity);
        setEnum(o.particles(), particles);
        setEnum(o.cloudStatus(), clouds);
        o.framerateLimit().set(fps);
        o.save();
    }

    boolean active(Minecraft mc) {
        return mc.options.renderDistance().get() == render && mc.options.simulationDistance().get() == sim
                && mc.options.framerateLimit().get() == fps;
    }

    public static void restore(Minecraft mc) {
        if (undo == null) return;
        undo.run();
        undo = null;
        mc.options.save();
    }

    private static <T> Runnable remember(OptionInstance<T> option) {
        T old = option.get();
        return () -> option.set(old);
    }

    private static Runnable chain(Runnable a, Runnable b) {
        return () -> { a.run(); b.run(); };
    }

    static <E extends Enum<E>> void setEnum(OptionInstance<E> option, String name) {
        option.set(Enum.valueOf(option.get().getDeclaringClass(), name));
    }

    // Çekirdek sayısı ve Java'ya ayrılan belleğe göre kaba bir öneri (GPU hesaba katılmaz)
    public static Preset recommend() {
        int cores = Runtime.getRuntime().availableProcessors();
        long mb = Runtime.getRuntime().maxMemory() >> 20;
        if (cores <= 2 || mb < 1800) return ULTRA_LOW;
        if (cores <= 4 || mb < 3500) return BALANCED;
        if (cores <= 8 || mb < 6000) return HIGH;
        return EXTREME;
    }

    public static Preset lower(Minecraft mc) {
        int current = mc.options.renderDistance().get();
        for (int i = values().length - 1; i >= 0; i--) {
            if (values()[i].render < current) return values()[i];
        }
        return ULTRA_LOW;
    }
}
