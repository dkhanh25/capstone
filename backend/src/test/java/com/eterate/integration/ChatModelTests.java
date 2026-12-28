package com.eterate.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.CriterionPrompt;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.RunReason;
import com.eterate.config.ModelEndpoint;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.exception.ModelException;
import com.eterate.support.Concurrently;
import com.eterate.support.TestPrompts;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class ChatModelTests {

    private static final Duration TIMEOUT = Duration.ofSeconds(7);

    private final JsonMapper json = new JsonMapper();
    private final CriterionPrompt prompt = TestPrompts.oneCondition();
    private final AssessmentProtocol protocol = new AssessmentProtocol();

    @Test
    void joinsStreamedTextAndLeavesTheReasoningOut() {
        AtomicReference<JsonNode> sent = new AtomicReference<>();
        String answer = TestPrompts.ANSWER;
        LanguageModel model = model((body, timeout) -> {
            sent.set(json.readTree(body));
            return new ModelReply(200, event(Map.of("reasoning_content", "private {"), null)
                    + event(Map.of("content", "```json\n" + answer.substring(0, 40)), null)
                    + event(Map.of("content", answer.substring(40) + "\n```"), "stop")
                    + "data: {\"choices\":[],\"usage\":{\"total_tokens\":9}}\n\ndata: [DONE]\n\n");
        });

        AssessmentAnswer result = model.ask(protocol, prompt, TIMEOUT);

        assertThat(result.conditions().getFirst().finding()).isEqualTo(Finding.SUPPORTED);
        assertThat(result.explanation()).isEqualTo("Đã thử.");
        assertThat(sent.get().get("model").asString()).isEqualTo("synthetic");
        assertThat(sent.get().get("reasoning_effort").asString()).isEqualTo("high");
        assertThat(sent.get().at("/messages/0/content").asString()).contains("# Trust boundary", "# Output format",
                "\"enum\":[\"R1\"]").doesNotContain("Biên");
        assertThat(sent.get().at("/messages/1/content").asString()).contains("Biên", "<\\/evidence>");
    }

    @Test
    void streamThatBreaksOffIsTriedAgain() {
        expectFailure(event(Map.of("content", TestPrompts.ANSWER), null), RunReason.PROVIDER_ERROR, true);
        expectFailure("data: {\"error\":{\"message\":\"private\"}}\n\n", RunReason.PROVIDER_ERROR, true);
        expectFailure(event(Map.of("content", ""), "content_filter"), RunReason.PROVIDER_REFUSAL, false);
    }

    @Test
    void answerInTheWrongShapeIsInvalid() {
        for (String text : List.of("no json", "{}", "{\"conditions\":[{\"ref\":\"R1\"}]}",
                TestPrompts.ANSWER.replace("supported", "excellent"), TestPrompts.ANSWER + "]}")) {
            LanguageModel model = model((body, timeout) ->
                    new ModelReply(200, event(Map.of("content", text), "stop")));

            assertThatThrownBy(() -> model.ask(protocol, prompt, TIMEOUT)).as(text)
                    .isInstanceOf(InvalidAnswerException.class).hasMessage("Invalid model response");
        }
    }

    @Test
    void neverSendsMoreThanTheProviderAcceptsAtOnce() throws Exception {
        AtomicInteger active = new AtomicInteger();
        AtomicInteger most = new AtomicInteger();
        LanguageModel model = model((body, timeout) -> {
            most.accumulateAndGet(active.incrementAndGet(), Math::max);
            Thread.sleep(50);
            active.decrementAndGet();
            return new ModelReply(200, event(Map.of("content", TestPrompts.ANSWER), "stop"));
        });

        assertThat(Concurrently.run(6, () -> model.ask(protocol, prompt, TIMEOUT))).hasSize(6);

        assertThat(most).hasValue(2);
    }

    private void expectFailure(String stream, RunReason reason, boolean retry) {
        ModelException failure = catchThrowableOfType(ModelException.class,
                () -> model((body, timeout) -> new ModelReply(200, stream)).ask(protocol, prompt, TIMEOUT));
        assertThat(failure.getReason()).isEqualTo(reason);
        assertThat(failure.isRetryable()).isEqualTo(retry);
    }

    private String event(Map<String, String> delta, String finish) {
        JsonNode choice = json.createObjectNode().put("index", 0).put("finish_reason", finish)
                .set("delta", json.valueToTree(delta));
        return "data: " + json.writeValueAsString(Map.of("choices", List.of(choice))) + "\n\n";
    }

    private LanguageModel model(ModelExchange exchange) {
        return new ChatModel(new ModelEndpoint(URI.create("https://model.test"), "synthetic", "key", "high",
                2), exchange);
    }
}
