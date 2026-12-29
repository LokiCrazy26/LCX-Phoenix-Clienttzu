package com.phoenixlcx;

import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

public class Profiles {
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("phoenixlcx-profiles");

    public static String clean(String name) {
        String s = name.replaceAll("[^\\p{L}\\p{N} _-]", "").trim();
        return s.length() > 24 ? s.substring(0, 24) : s;
    }
    private static Path file(String name) { return DIR.resolve(name + ".properties"); }
    public static boolean exists(String name) { return Files.exists(file(name)); }

    public static List<String> list() {
        try (var files = Files.list(DIR)) {
            return files.map(f -> f.getFileName().toString()).filter(f -> f.endsWith(".properties"))
                    .map(f -> f.substring(0, f.length() - 11)).sorted().toList();
        } catch (Exception e) { return List.of(); }
    }

    private static Properties current(Minecraft mc) {
        var p = new Properties();
        p.putAll(Config.P);
        var o = mc.options;
        p.setProperty("gfx.render", "" + o.renderDistance().get());
        p.setProperty("gfx.sim", "" + o.simulationDistance().get());
        p.setProperty("gfx.entity", "" + o.entityDistanceScaling().get());
        p.setProperty("gfx.fps", "" + o.framerateLimit().get());
        p.setProperty("gfx.particles", o.particles().get().name());
        return p;
    }

    private static void write(String name, Properties p) throws Exception {
        Files.createDirectories(DIR);
        try (var out = Files.newBufferedWriter(file(name))) { p.store(out, "PHOENIX LCX"); }
    }
    private static Properties read(String name) throws Exception {
        var p = new Properties();
        try (var in = Files.newBufferedReader(file(name))) { p.load(in); }
        return p;
    }

    // Hepsi başarılıysa true döner; hata olursa hiçbir şeyi "oldu" diye göstermez
    public static boolean create(String name, Minecraft mc) {
        try { write(name, current(mc)); return true; } catch (Exception e) { return false; }
    }
    public static boolean copy(String from, String to) {
        try { Files.copy(file(from), file(to)); return true; } catch (Exception e) { return false; }
    }
    public static boolean rename(String from, String to) {
        try { Files.move(file(from), file(to)); return true; } catch (Exception e) { return false; }
    }
    public static boolean delete(String name) {
        try { Files.delete(file(name)); return true; } catch (Exception e) { return false; }
    }
    public static boolean export(String name, Minecraft mc) {
        try {
            var out = new StringWriter();
            read(name).store(out, "PHOENIX LCX");
            mc.keyboardHandler.setClipboard(out.toString());
            return true;
        } catch (Exception e) { return false; }
    }
    public static boolean importClipboard(String name, Minecraft mc) {
        try {
            var p = new Properties();
            p.load(new StringReader(mc.keyboardHandler.getClipboard()));
            if (!p.containsKey("gfx.render")) return false;
            write(name, p);
            return true;
        } catch (Exception e) { return false; }
    }

    public static boolean load(String name, Minecraft mc) {
        try {
            var p = read(name);
            var o = mc.options;
            o.renderDistance().set(Integer.parseInt(p.getProperty("gfx.render")));
            o.simulationDistance().set(Integer.parseInt(p.getProperty("gfx.sim")));
            o.entityDistanceScaling().set(Double.parseDouble(p.getProperty("gfx.entity")));
            o.framerateLimit().set(Integer.parseInt(p.getProperty("gfx.fps")));
            Preset.setEnum(o.particles(), p.getProperty("gfx.particles"));
            o.save();
            Config.P.clear();
            for (String k : p.stringPropertyNames()) {
                if (!k.startsWith("gfx.")) Config.P.setProperty(k, p.getProperty(k));
            }
            Config.save();
            return true;
        } catch (Exception e) { return false; }
    }
}
