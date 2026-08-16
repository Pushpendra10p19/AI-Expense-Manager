package com.pushpendra.expensemanager.infrastructure.ai.gemini;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Pattern;

import com.pushpendra.expensemanager.application.port.AiTextGenerator;

public final class GeminiRestClient implements AiTextGenerator {
    private static final Pattern TEXT_PATTERN = Pattern.compile("\\\"text\\\"\\s*:\\s*\\\"((?:\\\\.|[^\\\\\\\"])*)\\\"", Pattern.DOTALL);
    private final HttpClient client;
    private final String apiKey;
    private final String model;

    public GeminiRestClient(String apiKey, String model) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model == null || model.isBlank() ? "gemini-2.5-flash" : model.trim();
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
    }

    @Override
    public String generate(String prompt) {
        if (apiKey.isBlank()) throw new IllegalStateException("GEMINI_API_KEY is not configured");
        var endpoint = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent";
        var body = "{\"contents\":[{\"role\":\"user\",\"parts\":[{\"text\":" + jsonString(prompt) + "}]}]}";
        var request = HttpRequest.newBuilder(URI.create(endpoint))
                .timeout(Duration.ofSeconds(45))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Gemini API request failed with HTTP " + response.statusCode());
            }
            var matcher = TEXT_PATTERN.matcher(response.body());
            if (!matcher.find()) throw new IllegalStateException("Gemini API returned no text content");
            return unescapeJsonString(matcher.group(1));
        } catch (IOException e) {
            throw new IllegalStateException("Unable to reach Gemini API", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Gemini API request was interrupted", e);
        }
    }

    private static String jsonString(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t") + "\"";
    }

    private static String unescapeJsonString(String value) {
        return value.replace("\\n", "\n").replace("\\r", "\r").replace("\\t", "\t").replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
