package dev.smoothfov.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder()
        .setPrettyPrinting()
        .disableHtmlEscaping()
        .create();

    private final Path path;
    private long lastModified;

    private ConfigManager(Path path) {
        this.path = path;
    }

    public static ConfigManager create() {
        return new ConfigManager(FabricLoader.getInstance().getConfigDir().resolve("smoothfov.json"));
    }

    public SmoothFovConfig load() {
        if (!Files.exists(path)) {
            SmoothFovConfig defaults = new SmoothFovConfig();
            defaults.validate();
            save(defaults);
            updateTimestamp();
            return defaults;
        }

        SmoothFovConfig config;
        boolean requiresMigration;
        try (Reader reader = Files.newBufferedReader(path)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            requiresMigration = !json.has("configVersion") || json.get("configVersion").getAsInt() < 3;
            config = GSON.fromJson(json, SmoothFovConfig.class);
            if (config == null) {
                throw new IOException("configuration is empty");
            }
            if (requiresMigration) {
                config.applyResponsiveDefaults();
            }
            config.validate();
        } catch (Exception exception) {
            System.err.println("[SmoothFOV] Could not read " + path + ": " + exception.getMessage());
            updateTimestamp();
            SmoothFovConfig defaults = new SmoothFovConfig();
            defaults.validate();
            return defaults;
        }

        if (requiresMigration) {
            save(config);
            System.out.println("[SmoothFOV] Updated configuration to the responsive 1.1.2 defaults");
        } else {
            updateTimestamp();
        }
        return config;
    }

    public boolean changedOnDisk() {
        try {
            return Files.exists(path) && Files.getLastModifiedTime(path).toMillis() != lastModified;
        } catch (IOException ignored) {
            return false;
        }
    }

    public void save(SmoothFovConfig config) {
        config.validate();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(config, writer);
            }
            updateTimestamp();
        } catch (IOException exception) {
            System.err.println("[SmoothFOV] Could not save " + path + ": " + exception.getMessage());
        }
    }

    private void updateTimestamp() {
        try {
            lastModified = Files.exists(path) ? Files.getLastModifiedTime(path).toMillis() : 0L;
        } catch (IOException ignored) {
            lastModified = 0L;
        }
    }
}
