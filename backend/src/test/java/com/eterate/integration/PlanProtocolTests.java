package com.eterate.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.eterate.common.dto.StepAnswer;
import com.eterate.common.enums.SuggestionKind;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.support.TestPrompts;
import org.junit.jupiter.api.Test;

class PlanProtocolTests {

    private static final String ANSWER = """
            {"check":"private","kind":"practice","task":"Tính lại.","expectedOutput":"Một bảng.",
            "completionCondition":"Bảng đủ hai dòng.","estimatedMinutes":10,"reason":"Kết quả chưa khớp.",
            "sourceRefs":["D1"]}""";

    private final PlanProtocol protocol = new PlanProtocol();

    @Test
    void sendsTheInstructionThatWasTried() throws IOException {
        assertThat(protocol.instruction().lines())
                .containsExactlyElementsOf(Files.readAllLines(Path.of("../evaluation/planning/instruction.txt")));
    }

    @Test
    void messageHasEveryPartAndEscapesClosingTags() {
        String message = protocol.message(TestPrompts.nextStep());

        assertThat(message).containsSubsequence("<criterion>", "<goal>", "<focus>", "<passages>", "<currentStep>",
                "<otherSteps>", "<previous>", "<minutes>\n15\n</minutes>", "<task>");
        assertThat(message).contains("<\\/passages>", "\"gap\":\"missing\"").endsWith("</task>");
    }

    @Test
    void schemaAsksForTheCheckFirstAndLimitsTheMinutes() {
        assertThat(protocol.answerSchema(TestPrompts.nextStep()).get("properties").propertyNames()).containsExactly(
                "check", "kind", "task", "expectedOutput", "completionCondition", "estimatedMinutes", "reason",
                "sourceRefs");
        assertThat(protocol.answerSchema(TestPrompts.nextStep()).at("/properties/estimatedMinutes/maximum").asInt())
                .isEqualTo(15);
    }

    @Test
    void readsTheStepAndDropsThePrivateCheck() {
        StepAnswer answer = protocol.read("```json\n" + ANSWER + "\n```");

        assertThat(answer.kind()).isEqualTo(SuggestionKind.PRACTICE);
        assertThat(answer.sourceRefs()).containsExactly("D1");
        assertThat(answer.toString()).doesNotContain("private");
    }

    @Test
    void answerInTheWrongShapeIsInvalid() {
        for (String text : List.of("", "{}", ANSWER.replace("practice", "study"), ANSWER.replace("10", "\"10\""),
                ANSWER.replace("10", "9.5"), ANSWER.replace("[\"D1\"]", "\"D1\""), ANSWER.replace("[\"D1\"]", "[null]"),
                ANSWER.replace("\"check\":\"private\",", ""), ANSWER.replace("\"reason\"", "\"why\""))) {
            assertThatExceptionOfType(InvalidAnswerException.class).as(text).isThrownBy(() -> protocol.read(text));
        }
    }
}
