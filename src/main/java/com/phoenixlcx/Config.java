package com.phoenixlcx;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("phoenixlcx.properties");
    static final Properties P = new Properties();

    public static void load() {
        try (var in = Files.newInputStream(FILE)) { P.load(in); } catch (Exception ignored) { }
    }
    public static boolean on(String key, boolean def) {
        return Boolean.parseBoolean(P.getProperty(key, "" + def));
    }
    public static double num(String key, double def) {
        try { return Double.parseDouble(P.getProperty(key, "" + def)); } catch (Exception e) { return def; }
    }
    public static void set(String key, Object value) {
        P.setProperty(key, "" + value);
        save();
    }
    public static void reset(String prefix) {
        P.keySet().removeIf(k -> k.toString().startsWith(prefix));
        save();
    }
    static void save() {
        try (var out = Files.newOutputStream(FILE)) { P.store(out, "PHOENIX LCX"); }
        catch (Exception e) { System.err.println("PHOENIX LCX: ayar kaydedilemedi: " + e); }
    }
}
