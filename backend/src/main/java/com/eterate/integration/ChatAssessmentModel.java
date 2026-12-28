package com.eterate.integration;

import java.util.List;
import java.util.Map;

import com.eterate.common.dto.AssessmentPrompt;
import com.eterate.common.enums.RunReason;
import com.eterate.config.ModelEndpoint;
import com.eterate.exception.InvalidAssessmentException;
import com.eterate.exception.ModelException;
import tools.jackson.databind.JsonNode;

public final class ChatAssessmentModel extends HttpAssessmentModel {

    private static final String OUTPUT_FORMAT = """


            # Output format

            Return one JSON object and nothing else. It must match this JSON Schema, with the fields in this order:
            """;
    private static final String EVENT_PREFIX = "data:";
    private static final String END_OF_STREAM = "[DONE]";
    private static final int MAX_TOKENS = 32_000;

    public ChatAssessmentModel(ModelEndpoint endpoint, AssessmentProtocol protocol, ModelExchange exchange) {
        super(endpoint, protocol, exchange);
    }

    @Override
    protected String request(AssessmentPrompt prompt) {
        String system = protocol.instruction() + OUTPUT_FORMAT + protocol.answerSchema(prompt);
        return json.writeValueAsString(Map.of(
                "model", endpoint.name(),
                "reasoning_effort", endpoint.effort(),
                "temperature", 1,
                "top_p", 0.95,
                "max_tokens", MAX_TOKENS,
                "stream", true,
                "messages", List.of(Map.of("role", "system", "content", system),
                        Map.of("role", "user", "content", protocol.message(prompt)))));
    }

    @Override
    protected String answerText(String body) {
        StringBuilder text = new StringBuilder();
        String finish = "";
        for (String line : body.lines().map(String::strip).toList()) {
            if (line.startsWith(EVENT_PREFIX) && !line.endsWith(END_OF_STREAM)) {
                JsonNode event = json.readTree(line.substring(EVENT_PREFIX.length()));
                if (event.has("error")) {
                    throw new ModelException(RunReason.PROVIDER_ERROR, true);
                }
                JsonNode choice = event.at("/choices/0");
                text.append(choice.at("/delta/content").asString(""));
                finish = choice.path("finish_reason").asString(finish);
            }
        }
        requireFinished(finish);
        return text.toString();
    }

    private void requireFinished(String finish) {
        switch (finish) {
            case "stop" -> { }
            case "content_filter" -> throw new ModelException(RunReason.PROVIDER_REFUSAL, false);
            case "" -> throw new ModelException(RunReason.PROVIDER_ERROR, true);
            default -> throw new InvalidAssessmentException("Invalid model response");
        }
    }
}
