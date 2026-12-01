package dev.oleg;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class OlegConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("oleg-ai.json");

    public String apiKey = "";
    public String language = "ru";
    public String voice = "Windows";
    public int anger = 0;
    public boolean follow = true;

    private static OlegConfig instance = new OlegConfig();

    private OlegConfig() {}

    public static OlegConfig get() { return instance; }

    public static void load() {
        if (Files.exists(FILE)) {
            try {
                OlegConfig loaded = GSON.fromJson(Files.readString(FILE), OlegConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                OlegCompanion.LOGGER.error("Could not read OLEG AI config; using defaults.", e);
            }
        } else {
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            OlegCompanion.LOGGER.error("Could not save OLEG AI config.", e);
        }
    }

    public static void changeAnger(int amount) {
        instance.anger = Math.max(0, Math.min(100, instance.anger + amount));
        save();
    }
}
