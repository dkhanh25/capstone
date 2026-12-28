package com.eterate.job;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.eterate.common.dto.FocusBrief;
import com.eterate.common.dto.PlanPrompt;
import com.eterate.common.dto.PlanTask;
import com.eterate.common.dto.StepAnswer;
import com.eterate.common.dto.SuggestedStep;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.SuggestionKind;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.integration.FakeModel;
import com.eterate.integration.PlanProtocol;
import com.eterate.support.TestPrompts;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

class StepCheckerTests {

    private final StepChecker checker = new StepChecker(Validation.buildDefaultValidatorFactory().getValidator());
    private final PlanTask task = new PlanTask(TestPrompts.nextStep(), Map.of("D1", 0, "D3", 2, "D4", 3));

    @Test
    void sourceRefsBecomePositions() {
        SuggestedStep step = checker.toStep(task, answer(SuggestionKind.CLARIFY, "Đọc lại.", 15, "D3", "D1"));

        assertThat(step.sourcePositions()).containsExactly(2, 0);
        assertThat(step.task()).isEqualTo("Đọc lại.");
    }

    @Test
    void brokenAnswersAreRejected() {
        for (StepAnswer answer : List.of(answer(SuggestionKind.CLARIFY, "Đọc lại.", 16),
                answer(SuggestionKind.CLARIFY, "Đọc lại.", 0), answer(SuggestionKind.CLARIFY, " ", 5),
                answer(SuggestionKind.CLARIFY, "a".repeat(801), 5),
                answer(SuggestionKind.CLARIFY, "Xem https://a.test", 5),
                answer(SuggestionKind.CLARIFY, "Đọc lại.", 5, "D2"),
                answer(SuggestionKind.CLARIFY, "Đọc lại.", 5, "D1", "D1"),
                answer(SuggestionKind.CLARIFY, "Đọc lại.", 5, "D1", "D3", "D4"))) {
            assertThatExceptionOfType(InvalidAnswerException.class).as(String.valueOf(answer))
                    .isThrownBy(() -> checker.toStep(task, answer));
        }
    }

    @Test
    void conflictingEvidenceIsOnlyClarified() {
        PlanPrompt prompt = task.prompt();
        PlanTask conflict = new PlanTask(new PlanPrompt(prompt.criterion(), prompt.goal(),
                new FocusBrief("R3", Finding.CONFLICTING, "Trái nhau."), prompt.passages(), null, List.of(), null, 15),
                Map.of());

        assertThat(checker.toStep(conflict, answer(SuggestionKind.CLARIFY, "Đối chiếu.", 5)).kind())
                .isEqualTo(SuggestionKind.CLARIFY);
        assertThatExceptionOfType(InvalidAnswerException.class)
                .isThrownBy(() -> checker.toStep(conflict, answer(SuggestionKind.PRACTICE, "Thử lại.", 5)));
    }

    @Test
    void simulatedAnswerIsValidAndLabelled() {
        SuggestedStep step = checker.toStep(task, new FakeModel().ask(new PlanProtocol(), task.prompt(),
                Duration.ofSeconds(1)));

        assertThat(List.of(step.task(), step.expectedOutput(), step.completionCondition(), step.reason()))
                .allSatisfy(text -> assertThat(text).startsWith("Kết quả giả lập"));
    }

    private StepAnswer answer(SuggestionKind kind, String text, int minutes, String... sources) {
        return new StepAnswer(kind, text, "Hai câu.", "Đã có hai câu.", minutes, "Chưa nêu giới hạn.",
                List.of(sources));
    }
}
