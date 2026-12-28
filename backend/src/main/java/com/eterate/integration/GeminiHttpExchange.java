package com.eterate.integration;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Pattern;

import com.eterate.integration.GeminiAssessmentModel.Reply;

/** A single attempt. The worker owns retries, cancellation and the remaining deadline. */
public final class GeminiHttpExchange implements GeminiAssessmentModel.Exchange {

    private static final URI MODELS = URI.create("https://generativelanguage.googleapis.com/v1beta/models/");
    private static final Pattern MODEL = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();
    private final String apiKey;
    private final URI models;

    public GeminiHttpExchange(String apiKey) {
        this(apiKey, MODELS);
    }

    GeminiHttpExchange(String apiKey, URI models) {
        if (apiKey == null || !apiKey.matches("[!-~]+")) {
            throw new IllegalArgumentException("Invalid Gemini API key");
        }
        this.apiKey = apiKey;
        this.models = models;
    }

    @Override
    public Reply generate(String model, String body, Duration timeout) throws IOException, InterruptedException {
        if (!MODEL.matcher(model).matches()) {
            throw new IllegalArgumentException("Invalid Gemini model ID");
        }
        HttpRequest request = HttpRequest.newBuilder(models.resolve("./" + model + ":generateContent"))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .timeout(timeout)
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = client.send(request, info -> info.statusCode() == 200
                ? HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8).apply(info)
                : HttpResponse.BodySubscribers.replacing(""));
        return new Reply(response.statusCode(), response.body());
    }
}
