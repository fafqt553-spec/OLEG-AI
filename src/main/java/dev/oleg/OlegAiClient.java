package dev.oleg;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.network.ServerPlayerEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.text.Text;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class OlegAiClient {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();
    private static final Map<UUID, ArrayDeque<String>> HISTORY = new ConcurrentHashMap<>();

    private OlegAiClient() {}

    public static void transcribeVoice(ServerPlayerEntity player, byte[] wav) {
        String key = OlegConfig.get().apiKey == null ? "" : OlegConfig.get().apiKey.trim();
        if (key.isEmpty()) {
            player.sendMessage(Text.literal("§bОлег: §fДля распознавания голоса добавь Groq API key в config/oleg-ai.json."), false);
            return;
        }

        String boundary = "OlegAiBoundary" + System.nanoTime();
        byte[] body;
        try {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            writeMultipart(out, boundary, "model", "whisper-large-v3-turbo");
            writeMultipart(out, boundary, "language", "ru");
            out.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
            out.write("Content-Disposition: form-data; name=\"file\"; filename=\"oleg-voice.wav\"\r\n".getBytes(StandardCharsets.UTF_8));
            out.write("Content-Type: audio/wav\r\n\r\n".getBytes(StandardCharsets.UTF_8));
            out.write(wav);
            out.write("\r\n".getBytes(StandardCharsets.UTF_8));
            out.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
            body = out.toByteArray();
        } catch (Exception e) {
            player.sendMessage(Text.literal("§cОлег: Не удалось подготовить запись голоса."), false);
            return;
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.groq.com/openai/v1/audio/transcriptions"))
                .timeout(Duration.ofSeconds(60))
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        player.sendMessage(Text.literal("§bОлег: §7Разбираю, что ты сказал..."), false);
        HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .whenComplete((response, error) -> {
                    String recognized;
                    if (error != null) {
                        recognized = "";
                    } else if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        String errorText = "Ошибка распознавания HTTP " + response.statusCode() + ". Проверь лимит Groq.";
                        if (player.getServer() != null) player.getServer().execute(() -> player.sendMessage(Text.literal("§cОлег: §f" + errorText), false));
                        return;
                    } else {
                        try {
                            recognized = JsonParser.parseString(response.body()).getAsJsonObject().get("text").getAsString().trim();
                        } catch (Exception e) {
                            recognized = "";
                        }
                    }

                    final String speech = recognized;
                    if (player.getServer() != null) {
                        player.getServer().execute(() -> {
                            if (speech.isBlank()) {
                                player.sendMessage(Text.literal("§bОлег: §fНе расслышал. Скажи ещё раз."), false);
                            } else {
                                player.sendMessage(Text.literal("§7Ты: " + speech), false);
                                ask(player, speech);
                            }
                        });
                    }
                });
    }

    private static void writeMultipart(java.io.ByteArrayOutputStream out, String boundary, String name, String value) throws java.io.IOException {
        out.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(value.getBytes(StandardCharsets.UTF_8));
        out.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }

    public static void ask(ServerPlayerEntity player, String prompt) {
        String key = OlegConfig.get().apiKey == null ? "" : OlegConfig.get().apiKey.trim();
        if (key.isEmpty()) {
            player.sendMessage(Text.literal("§bОлег: §fСначала добавь Groq API key в файл config/oleg-ai.json (поле apiKey), затем перезапусти мир."), false);
            return;
        }

        JsonArray messages = new JsonArray();
        JsonObject system = new JsonObject();
        system.addProperty("role", "system");
        system.addProperty("content", "Тебя зовут Олег. Ты живой по характеру компаньон игрока в Minecraft: говоришь только по-русски, коротко и естественно, с юмором и эмоциями. Помогай с Minecraft, объясняй планы и отвечай на вопросы. Не утверждай, что выполнил игровые действия, если игра их не выполнила.");
        messages.add(system);

        ArrayDeque<String> history = HISTORY.computeIfAbsent(player.getUuid(), id -> new ArrayDeque<>());
        synchronized (history) {
            for (String line : history) {
                JsonObject item = new JsonObject();
                item.addProperty("role", line.startsWith("U:") ? "user" : "assistant");
                item.addProperty("content", line.substring(2));
                messages.add(item);
            }
        }
        JsonObject user = new JsonObject();
        user.addProperty("role", "user");
        user.addProperty("content", prompt);
        messages.add(user);

        JsonObject body = new JsonObject();
        body.addProperty("model", "llama-3.3-70b-versatile");
        body.add("messages", messages);
        body.addProperty("temperature", 0.75);
        body.addProperty("max_tokens", 220);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.groq.com/openai/v1/chat/completions"))
                .timeout(Duration.ofSeconds(45))
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();

        player.sendMessage(Text.literal("§bОлег: §7Секунду, думаю..."), false);
        HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .whenComplete((response, error) -> {
                    String answer;
                    if (error != null) {
                        answer = "Не получилось связаться с ИИ: " + error.getClass().getSimpleName();
                    } else if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        answer = "ИИ вернул ошибку HTTP " + response.statusCode() + ". Проверь API key и лимит Groq.";
                    } else {
                        try {
                            answer = JsonParser.parseString(response.body()).getAsJsonObject()
                                    .getAsJsonArray("choices").get(0).getAsJsonObject()
                                    .getAsJsonObject("message").get("content").getAsString().trim();
                        } catch (Exception parseError) {
                            answer = "Я получил непонятный ответ от ИИ. Попробуй ещё раз.";
                        }
                    }

                    if (answer.length() > 900) answer = answer.substring(0, 900) + "…";
                    final String result = answer;
                    if (player.getServer() != null) {
                        player.getServer().execute(() -> {
                            player.sendMessage(Text.literal("§bОлег: §f" + result), false);
                            if ("Windows".equalsIgnoreCase(OlegConfig.get().voice) && ServerPlayNetworking.canSend(player, OlegSpeechPayload.ID)) {
                                ServerPlayNetworking.send(player, new OlegSpeechPayload(result));
                            }
                            if (error == null && response != null && response.statusCode() >= 200 && response.statusCode() < 300) {
                                synchronized (history) {
                                    history.addLast("U:" + prompt);
                                    history.addLast("A:" + result);
                                    while (history.size() > 12) history.removeFirst();
                                }
                            }
                        });
                    }
                });
    }
}
