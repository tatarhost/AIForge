package dev.aiforge.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class AIServiceClient {
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(15))
        .build();

    private AIServiceClient() {}

    public static boolean isAllowedItemId(String value) {
        Identifier id = Identifier.tryParse(value);
        if (id == null || !id.getNamespace().equals("minecraft")
            || id.equals(Identifier.of("minecraft", "air")) || !Registries.ITEM.containsId(id)) return false;
        String path = id.getPath();
        return !(path.contains("sword") || path.contains("bow") || path.contains("crossbow")
            || path.contains("trident") || path.contains("mace") || path.contains("axe")
            || path.contains("shield") || path.contains("arrow"));
    }

    public static CompletableFuture<List<AIItemVariant>> generateCreation(List<String> ingredients) {
        String prompt = """
            Design exactly three different, balanced Minecraft utility items using these crafting ingredients:
            %s

            The designs must be non-combat items for building, decoration, storage, food, farming or utility.
            Do not create weapons, ammunition, armor, combat gear or items intended to hurt entities.
            Each base_item must be an existing vanilla Minecraft item identifier beginning with minecraft:.
            Do not use air, spawn eggs, command blocks, barriers, portal blocks or unobtainable technical items.
            Keep name under 40 characters, description under 140 characters and stats under 100 characters.
            Return only a JSON object with exactly three entries in this shape:
            {"variants":[{"name":"...","base_item":"minecraft:iron_ingot","description":"...","stats":"..."},
            {"name":"...","base_item":"minecraft:iron_ingot","description":"...","stats":"..."},
            {"name":"...","base_item":"minecraft:iron_ingot","description":"...","stats":"..."}]}
            """.formatted(String.join("\n", ingredients));
        return complete(prompt);
    }

    public static CompletableFuture<List<AIItemVariant>> generateUpgrade(String itemId, String itemName, String prompt) {
        if (!isAllowedItemId(itemId)) {
            return CompletableFuture.failedFuture(new IllegalStateException("Эта категория предметов не поддерживается для ИИ-улучшения."));
        }
        String request = """
            Design exactly three alternative utility upgrades for this existing Minecraft item.
            Item identifier: %s
            Current item name: %s
            Player's requested changes: %s

            Keep each variant appropriate to the existing non-combat item. Do not add combat, damage or weapon functions.
            The base_item must be exactly %s in all three entries.
            Do not invent mechanics that cannot be represented in a short description and stats line.
            Keep name under 40 characters, description under 140 characters and stats under 100 characters.
            Return only a JSON object with exactly three entries in this shape:
            {"variants":[{"name":"...","base_item":"%s","description":"...","stats":"..."},
            {"name":"...","base_item":"%s","description":"...","stats":"..."},
            {"name":"...","base_item":"%s","description":"...","stats":"..."}]}
            """.formatted(itemId, itemName, prompt, itemId, itemId, itemId, itemId);
        return complete(request);
    }

    public static CompletableFuture<Void> testConnection() {
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", "Reply with OK.");
        JsonArray messages = new JsonArray();
        messages.add(message);
        JsonObject body = baseBody(messages);
        body.addProperty("max_tokens", 8);
        return send(body).thenApply(response -> {
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(errorMessage(response));
            }
            return null;
        });
    }

    private static CompletableFuture<List<AIItemVariant>> complete(String prompt) {
        if (AIClientConfig.getApiKey().isBlank()) {
            return CompletableFuture.failedFuture(new IllegalStateException("Сначала укажи API-ключ в настройках ИИ."));
        }

        JsonObject system = new JsonObject();
        system.addProperty("role", "system");
        system.addProperty("content", "You design safe non-combat Minecraft utility items. Follow the requested JSON format exactly. Do not include markdown fences or commentary.");
        JsonObject user = new JsonObject();
        user.addProperty("role", "user");
        user.addProperty("content", prompt);
        JsonArray messages = new JsonArray();
        messages.add(system);
        messages.add(user);

        JsonObject body = baseBody(messages);
        JsonObject format = new JsonObject();
        format.addProperty("type", "json_object");
        body.add("response_format", format);
        body.addProperty("max_tokens", 1400);
        body.addProperty("temperature", 0.8);

        return send(body).thenApply(response -> {
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(errorMessage(response));
            }
            JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
            return root.getAsJsonArray("choices").get(0).getAsJsonObject()
                .getAsJsonObject("message").get("content").getAsString();
        }).thenApply(AIServiceClient::parseVariants);
    }

    private static JsonObject baseBody(JsonArray messages) {
        JsonObject body = new JsonObject();
        body.addProperty("model", AIClientConfig.getModel());
        body.add("messages", messages);
        return body;
    }

    private static CompletableFuture<HttpResponse<String>> send(JsonObject body) {
        String key = AIClientConfig.getApiKey();
        String endpoint = AIClientConfig.getEndpoint();
        if (key.isBlank()) return CompletableFuture.failedFuture(
            new IllegalStateException("Укажи API-ключ в настройках ИИ."));
        if (endpoint.isBlank() || !(endpoint.startsWith("https://") || endpoint.startsWith("http://localhost")
                || endpoint.startsWith("http://127.0.0.1"))) {
            return CompletableFuture.failedFuture(
                new IllegalStateException("API URL должен использовать HTTPS (или localhost для локального сервера)."));
        }
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                .timeout(Duration.ofSeconds(90))
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
            return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception exception) {
            return CompletableFuture.failedFuture(new IllegalStateException("Неверный API URL: " + exception.getMessage()));
        }
    }

    private static String errorMessage(HttpResponse<String> response) {
        try {
            JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
            if (root.has("error")) {
                JsonElement error = root.get("error");
                if (error.isJsonObject() && error.getAsJsonObject().has("message")) {
                    return "API " + response.statusCode() + ": " + error.getAsJsonObject().get("message").getAsString();
                }
            }
        } catch (Exception ignored) {
        }
        return "Ошибка API: HTTP " + response.statusCode();
    }

    private static List<AIItemVariant> parseVariants(String raw) {
        try {
            String json = raw.trim();
            int start = json.indexOf('{');
            int end = json.lastIndexOf('}');
            if (start >= 0 && end > start) json = json.substring(start, end + 1);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonArray values = root.getAsJsonArray("variants");
            if (values == null || values.size() != 3) {
                throw new IllegalStateException("ИИ должен вернуть ровно 3 варианта. Попробуй ещё раз.");
            }

            List<AIItemVariant> result = new ArrayList<>(3);
            for (JsonElement element : values) {
                JsonObject item = element.getAsJsonObject();
                String name = clean(item, "name", 40);
                String base = clean(item, "base_item", 128);
                String description = clean(item, "description", 140);
                String stats = clean(item, "stats", 100);
                if (!isAllowedItemId(base)) base = "minecraft:iron_ingot";
                if (name.isBlank()) name = "Предмет ИИ";
                if (description.isBlank()) description = "Создано AI Forge";
                if (stats.isBlank()) stats = "Особые свойства";
                result.add(new AIItemVariant(name, base, description, stats));
            }
            return result;
        } catch (IllegalStateException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalStateException("Не удалось разобрать ответ ИИ. Проверь модель и повтори запрос.");
        }
    }

    private static String clean(JsonObject object, String field, int max) {
        if (!object.has(field) || object.get(field).isJsonNull()) return "";
        String value = object.get(field).getAsString().replaceAll("[\\r\\n\\t]", " ").trim();
        if (value.length() > max) value = value.substring(0, max);
        return value;
    }
}
