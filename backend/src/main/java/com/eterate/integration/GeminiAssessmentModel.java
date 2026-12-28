package com.eterate.integration;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.eterate.common.dto.AssessmentPrompt;
import com.eterate.common.enums.RunReason;
import com.eterate.config.ModelEndpoint;
import com.eterate.exception.InvalidAssessmentException;
import com.eterate.exception.ModelException;
import tools.jackson.databind.JsonNode;

public final class GeminiAssessmentModel extends HttpAssessmentModel {

    private static final Set<String> REFUSALS = Set.of("SAFETY", "RECITATION", "BLOCKLIST", "PROHIBITED_CONTENT",
            "SPII");

    public GeminiAssessmentModel(ModelEndpoint endpoint, AssessmentProtocol protocol, ModelExchange exchange) {
        super(endpoint, protocol, exchange);
    }

    @Override
    protected String request(AssessmentPrompt prompt) {
        return json.writeValueAsString(Map.of(
                "systemInstruction", Map.of("parts", parts(protocol.instruction())),
                "contents", List.of(Map.of("role", "user", "parts", parts(protocol.message(prompt)))),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseJsonSchema", protocol.answerSchema(prompt),
                        "thinkingConfig", Map.of("thinkingLevel", endpoint.effort()))));
    }

    @Override
    protected String answerText(String body) {
        JsonNode reply = json.readTree(body);
        JsonNode candidate = reply.at("/candidates/0");
        String finish = candidate.path("finishReason").asString("");
        if (reply.at("/promptFeedback/blockReason").isString() || REFUSALS.contains(finish)) {
            throw new ModelException(RunReason.PROVIDER_REFUSAL, false);
        }
        if (!"STOP".equals(finish)) {
            throw new InvalidAssessmentException("Invalid model response");
        }
        StringBuilder text = new StringBuilder();
        for (JsonNode part : candidate.at("/content/parts")) {
            if (!part.path("thought").asBoolean(false)) {
                text.append(part.path("text").asString(""));
            }
        }
        return text.toString();
    }

    private List<Map<String, String>> parts(String text) {
        return List.of(Map.of("text", text));
    }
}
