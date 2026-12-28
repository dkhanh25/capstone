package com.eterate.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.CriterionPrompt;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.RunReason;
import com.eterate.config.ModelEndpoint;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.exception.ModelException;
import com.eterate.support.TestPrompts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class GeminiModelTests {

    private static final Duration TIMEOUT = Duration.ofSeconds(7);

    private final JsonMapper json = new JsonMapper();
    private final CriterionPrompt prompt = TestPrompts.oneCondition();
    private final AssessmentProtocol protocol = new AssessmentProtocol();

    @Test
    void separatesInstructionsAndReadsOnlyVisibleParts() throws IOException {
        AtomicReference<JsonNode> sent = new AtomicReference<>();
        LanguageModel model = model((body, timeout) -> {
            sent.set(json.readTree(body));
            return new ModelReply(200, reply("STOP", Map.of("thought", true, "text", "private"),
                    Map.of("text", TestPrompts.ANSWER)));
        });

        AssessmentAnswer answer = model.ask(protocol, prompt, TIMEOUT);

        assertThat(answer.conditions().getFirst().finding()).isEqualTo(Finding.SUPPORTED);
        assertThat(answer.conditions().getFirst().segmentRefs()).containsExactly("S1");
        assertThat(answer.unresolvedQuestion()).isNull();
        assertThat(sent.get().at("/systemInstruction/parts/0/text").asString().lines())
                .containsExactlyElementsOf(Files.readAllLines(Path.of("../evaluation/assessment/instruction.txt")));
        assertThat(sent.get().at("/contents/0/parts/0/text").asString())
                .contains("<\\/evidence>", "\"item\":1", "\"ref\":\"S1\"", "\"sourceKind\":\"practice\"");
        assertThat(sent.get().at("/generationConfig/thinkingConfig/thinkingLevel").asString()).isEqualTo("medium");
    }

    @Test
    void schemaAsksForTheCheckBeforeTheFinding() {
        AtomicReference<JsonNode> sent = new AtomicReference<>();
        model((body, timeout) -> {
            sent.set(json.readTree(body));
            return new ModelReply(200, reply("STOP", Map.of("text", TestPrompts.ANSWER)));
        }).ask(protocol, prompt, TIMEOUT);

        JsonNode conditions = sent.get().at("/generationConfig/responseJsonSchema/properties/conditions");
        assertThat(conditions.at("/items/properties").propertyNames())
                .containsExactly("ref", "segmentRefs", "check", "finding", "reason");
        assertThat(conditions.at("/items/properties/ref/enum").toString()).isEqualTo("[\"R1\"]");
        assertThat(conditions.get("maxItems").asInt()).isOne();
    }

    @ParameterizedTest
    @ValueSource(strings = { "not-json", "{}", "null", "{\"candidates\":[{\"finishReason\":\"STOP\"}]}",
            "{\"candidates\":[{\"finishReason\":\"MAX_TOKENS\"}]}" })
    void malformedOutputDoesNotExposeProviderText(String response) {
        LanguageModel model = model((body, timeout) -> new ModelReply(200, response));

        assertThatThrownBy(() -> model.ask(protocol, prompt, TIMEOUT)).isInstanceOf(InvalidAnswerException.class)
                .hasMessage("Invalid model response").hasNoCause();
    }

    @Test
    void classifiesFailuresBeforeTheWorkerDecidesToRetry() {
        expectFailure((body, timeout) -> new ModelReply(429, "private"), RunReason.PROVIDER_ERROR, true);
        expectFailure((body, timeout) -> new ModelReply(503, "private"), RunReason.PROVIDER_ERROR, true);
        expectFailure((body, timeout) -> new ModelReply(403, "private"), RunReason.PROVIDER_ERROR, false);
        expectFailure((body, timeout) -> new ModelReply(200, "{\"promptFeedback\":{\"blockReason\":\"SAFETY\"}}"),
                RunReason.PROVIDER_REFUSAL, false);
        expectFailure((body, timeout) -> {
            throw new HttpTimeoutException("private");
        }, RunReason.TIMED_OUT, false);
        expectFailure((body, timeout) -> {
            throw new IOException("private");
        }, RunReason.PROVIDER_ERROR, true);
    }

    private void expectFailure(ModelExchange exchange, RunReason reason, boolean retry) {
        ModelException failure = catchThrowableOfType(ModelException.class,
                () -> model(exchange).ask(protocol, prompt, TIMEOUT));
        assertThat(failure.getReason()).isEqualTo(reason);
        assertThat(failure.isRetryable()).isEqualTo(retry);
        assertThat(failure.getMessage()).doesNotContain("private");
    }

    @SafeVarargs
    private String reply(String finish, Map<String, Object>... parts) {
        return json.writeValueAsString(Map.of("candidates", List.of(
                Map.of("finishReason", finish, "content", Map.of("parts", List.of(parts))))));
    }

    private LanguageModel model(ModelExchange exchange) {
        return new GeminiModel(new ModelEndpoint(URI.create("https://model.test"), "synthetic", "key",
                "medium", 1), exchange);
    }
}
