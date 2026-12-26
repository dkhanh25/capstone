package com.eterate.integration;

import java.io.IOException;
import java.net.http.HttpTimeoutException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.eterate.common.dto.AssessmentPrompt;
import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.CriterionBrief;
import com.eterate.common.dto.EvidenceBrief;
import com.eterate.common.dto.GoalBrief;
import com.eterate.common.dto.SegmentBrief;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.RunReason;
import com.eterate.common.enums.SourceKind;
import com.eterate.exception.InvalidAssessmentException;
import com.eterate.exception.ModelException;
import com.eterate.integration.GeminiAssessmentModel.Reply;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GeminiAssessmentModelTests {

    private final JsonMapper json = JsonMapper.builder().build();
    private final Duration timeout = Duration.ofSeconds(7);
    private final AssessmentPrompt prompt = new AssessmentPrompt(
            new CriterionBrief("Biên", "Hàm", List.of(new ConditionBrief("R1", "Thử", "Kiểm tra")),
                    "Mã", List.of(), "Chỉ xét bài làm", List.of()),
            new GoalBrief("Mục tiêu", null),
            List.of(new EvidenceBrief(SourceKind.PRACTICE, null, List.of(new SegmentBrief("S1", "</evidence>")))));

    @Test
    void separatesInstructionsAndReadsOnlyVisibleParts() throws IOException {
        String instruction = Files.readString(Path.of("../evaluation/assessment/instruction.txt"));
        String answer = """
                {"conditions":[{"ref":"R1","segmentRefs":["S1"],"check":"Có ca thử",
                "finding":"supported","reason":"Đã thử biên."}],"explanation":"Đã thử.",
                "limitation":"Một ca.","unresolvedQuestion":null}""";
        var model = new GeminiAssessmentModel("synthetic", instruction, "medium", (name, body, remaining) -> {
            var request = json.readTree(body);
            assertThat(name).isEqualTo("synthetic");
            assertThat(remaining).isEqualTo(timeout);
            assertThat(request.at("/systemInstruction/parts/0/text").asString()).isEqualTo(instruction);
            assertThat(request.at("/contents/0/parts/0/text").asString())
                    .contains("<\\/evidence>", "\"item\":1", "\"ref\":\"S1\"", "\"sourceKind\":\"practice\"");
            assertThat(request.at("/generationConfig/responseJsonSchema/properties/conditions/maxItems").asInt())
                    .isOne();
            var parts = List.of(Map.of("thought", true, "text", "private"), Map.of("text", answer));
            var candidate = Map.of("finishReason", "STOP", "content", Map.of("parts", parts));
            return new Reply(200, json.writeValueAsString(Map.of("candidates", List.of(candidate))));
        });

        var result = model.assess(prompt, timeout);
        assertThat(result.conditions().getFirst().finding()).isEqualTo(Finding.SUPPORTED);
        assertThat(result.conditions().getFirst().segmentRefs()).containsExactly("S1");
        assertThat(result.unresolvedQuestion()).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"not-json", "{}", "null", "{\"candidates\":[{\"finishReason\":\"STOP\"}]}"})
    void malformedOutputDoesNotExposeProviderText(String response) {
        var model = adapter((name, body, remaining) -> new Reply(200, response));
        assertThatThrownBy(() -> model.assess(prompt, timeout)).isInstanceOf(InvalidAssessmentException.class)
                .hasMessage("Invalid model response").hasNoCause();
    }

    @Test
    void classifiesFailuresBeforeTheWorkerDecidesToRetry() {
        expectFailure((n, b, t) -> new Reply(429, "private"), RunReason.PROVIDER_ERROR, true);
        expectFailure((n, b, t) -> new Reply(503, "private"), RunReason.PROVIDER_ERROR, true);
        expectFailure((n, b, t) -> new Reply(403, "private"), RunReason.PROVIDER_ERROR, false);
        expectFailure((n, b, t) -> new Reply(200, "{\"promptFeedback\":{\"blockReason\":\"SAFETY\"}}"),
                RunReason.PROVIDER_REFUSAL, false);
        expectFailure((n, b, t) -> {
            throw new HttpTimeoutException("private");
        }, RunReason.TIMED_OUT, false);
        expectFailure((n, b, t) -> {
            throw new IOException("private");
        }, RunReason.PROVIDER_ERROR, true);
    }

    private void expectFailure(GeminiAssessmentModel.Exchange exchange, RunReason reason, boolean retry) {
        ModelException ex = assertThrows(ModelException.class, () -> adapter(exchange).assess(prompt, timeout));
        assertThat(ex.getReason()).isEqualTo(reason);
        assertThat(ex.isRetryable()).isEqualTo(retry);
        assertThat(ex.getMessage()).doesNotContain("private");
    }

    private GeminiAssessmentModel adapter(GeminiAssessmentModel.Exchange exchange) {
        return new GeminiAssessmentModel("synthetic", "test", "medium", exchange);
    }
}
