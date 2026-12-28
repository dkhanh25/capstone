package com.eterate.config;

import java.net.URI;
import java.util.Optional;

import com.eterate.integration.AssessmentModel;
import com.eterate.integration.AssessmentModels;
import com.eterate.integration.AssessmentProtocol;
import com.eterate.integration.ChatAssessmentModel;
import com.eterate.integration.FakeAssessmentModel;
import com.eterate.integration.GeminiAssessmentModel;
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
    public AssessmentModel assessmentModel(ModelProperties models, AssessmentProtocol protocol,
            ModelTransport transport) {
        ModelEndpoint endpoint = models.primary();
        return models.live()
                ? new ChatAssessmentModel(endpoint, protocol,
                        transport.to(endpoint.url(), HttpHeaders.AUTHORIZATION, "Bearer " + endpoint.apiKey()))
                : new FakeAssessmentModel();
    }

    @Bean
    public AssessmentModels assessmentModels(AssessmentModel primary, ModelProperties models,
            AssessmentProtocol protocol, ModelTransport transport) {
        ModelEndpoint endpoint = models.backup();
        Optional<AssessmentModel> backup = models.live() && endpoint.hasKey()
                ? Optional.of(new GeminiAssessmentModel(endpoint, protocol,
                        transport.to(generateContent(endpoint), GEMINI_KEY_HEADER, endpoint.apiKey())))
                : Optional.empty();
        return new AssessmentModels(primary, backup, models.backupAfter());
    }

    private URI generateContent(ModelEndpoint endpoint) {
        return URI.create(endpoint.url() + "/models/" + endpoint.name() + ":generateContent");
    }
}
