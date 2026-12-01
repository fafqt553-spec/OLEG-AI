package dev.fafqt.triggerbot;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TriggerBotConfig {
    public boolean enabled = false;
    public boolean attackPlayers = true;
    public boolean attackMobs = true;
    public boolean smartCrit = true;
    public double range = 3.0;
    public int delayTicks = 1;

    private Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("triggerbot.json");
    }

    public void load() {
        Path path = file();
        if (!Files.exists(path)) return;
        try {
            JsonObject json = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            enabled = getBoolean(json, "enabled", enabled);
            attackPlayers = getBoolean(json, "attackPlayers", attackPlayers);
            attackMobs = getBoolean(json, "attackMobs", attackMobs);
            smartCrit = getBoolean(json, "smartCrit", smartCrit);
            range = Math.max(1.0, Math.min(3.0, getDouble(json, "range", range)));
            delayTicks = Math.max(0, Math.min(20, getInt(json, "delayTicks", delayTicks)));
        } catch (Exception ignored) {
            // Keep safe defaults if the config is malformed.
        }
    }

    public void save() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("attackPlayers", attackPlayers);
        json.addProperty("attackMobs", attackMobs);
        json.addProperty("smartCrit", smartCrit);
        json.addProperty("range", range);
        json.addProperty("delayTicks", delayTicks);
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), json.toString());
        } catch (IOException ignored) {
            // Config saving is best-effort.
        }
    }

    private static boolean getBoolean(JsonObject o, String k, boolean d) {
        return o.has(k) ? o.get(k).getAsBoolean() : d;
    }

    private static double getDouble(JsonObject o, String k, double d) {
        return o.has(k) ? o.get(k).getAsDouble() : d;
    }

    private static int getInt(JsonObject o, String k, int d) {
        return o.has(k) ? o.get(k).getAsInt() : d;
    }
}
