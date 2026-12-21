package dev.aiforge.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AIClientConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("aiforge-client.properties");
    private static final Properties VALUES = new Properties();
    private static boolean loaded;

    private AIClientConfig() {}

    private static synchronized void load() {
        if (loaded) return;
        loaded = true;
        if (Files.isRegularFile(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE)) {
                VALUES.load(reader);
            } catch (IOException exception) {
                System.err.println("[AI Forge] Could not read client settings: " + exception.getMessage());
            }
        }
    }

    public static synchronized String getApiKey() {
        load();
        return VALUES.getProperty("apiKey", "").trim();
    }

    public static synchronized String getEndpoint() {
        load();
        return VALUES.getProperty("endpoint", "https://api.groq.com/openai/v1/chat/completions").trim();
    }

    public static synchronized String getModel() {
        load();
        return VALUES.getProperty("model", "qwen/qwen3.8-27b").trim();
    }

    public static synchronized void save(String apiKey, String endpoint, String model) throws IOException {
        load();
        VALUES.setProperty("apiKey", apiKey == null ? "" : apiKey.trim());
        VALUES.setProperty("endpoint", endpoint == null ? "" : endpoint.trim());
        VALUES.setProperty("model", model == null ? "" : model.trim());
        Files.createDirectories(FILE.getParent());
        try (Writer writer = Files.newBufferedWriter(FILE)) {
            VALUES.store(writer, "AI Forge client settings. Keep this file private.");
        }
    }
}
