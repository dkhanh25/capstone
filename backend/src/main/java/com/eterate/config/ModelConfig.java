package com.eterate.config;

import java.net.URI;
import java.util.Optional;

import com.eterate.integration.ChatModel;
import com.eterate.integration.FakeModel;
import com.eterate.integration.GeminiModel;
import com.eterate.integration.LanguageModel;
import com.eterate.integration.LanguageModels;
import com.eterate.integration.ModelTransport;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;

@Configuration
@EnableConfigurationProperties(ModelProperties.class)
public class ModelConfig {

    private static final String GEMINI_KEY_HEADER = "x-goog-api-key";

    @Bean
    public LanguageModel primaryModel(ModelProperties models, ModelTransport transport) {
        ModelEndpoint endpoint = models.primary();
        return models.live()
                ? new ChatModel(endpoint,
                        transport.to(endpoint.url(), HttpHeaders.AUTHORIZATION, "Bearer " + endpoint.apiKey()))
                : new FakeModel();
    }

    @Bean
    public LanguageModels languageModels(LanguageModel primary, ModelProperties models, ModelTransport transport) {
        ModelEndpoint endpoint = models.backup();
        Optional<LanguageModel> backup = models.live() && endpoint.hasKey()
                ? Optional.of(new GeminiModel(endpoint,
                        transport.to(generateContent(endpoint), GEMINI_KEY_HEADER, endpoint.apiKey())))
                : Optional.empty();
        return new LanguageModels(primary, backup, models.backupAfter());
    }

    private URI generateContent(ModelEndpoint endpoint) {
        return URI.create(endpoint.url() + "/models/" + endpoint.name() + ":generateContent");
    }
}
