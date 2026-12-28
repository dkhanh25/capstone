package com.eterate.job;

import static com.eterate.support.ScriptedModel.answerOf;
import static com.eterate.support.ScriptedModel.missing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.CitationDraft;
import com.eterate.common.dto.ConditionAnswer;
import com.eterate.common.dto.CriterionDraft;
import com.eterate.common.dto.CriterionTask;
import com.eterate.common.enums.Finding;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.integration.AssessmentProtocol;
import com.eterate.integration.FakeModel;
import com.eterate.support.TestTasks;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

class AnswerCheckerTests {

    private final AnswerChecker checker = new AnswerChecker(
            Validation.buildDefaultValidatorFactory().getValidator());
    private final CriterionTask task = TestTasks.task();

    @Test
    void segmentRefsBecomeCitationsInTheEvidence() {
        CriterionDraft draft = checker.toDraft(task, answerOf(finding(Finding.SUPPORTED, "S2", "S3"),
                missing("R2"), missing("R3")));

        assertThat(draft.criterionVersionId()).isEqualTo(task.criterionVersionId());
        assertThat(draft.conditions().getFirst().citations()).extracting(CitationDraft::start, CitationDraft::end)
                .containsExactly(tuple(0, 6), tuple(7, 15));
    }

    @Test
    void fr11Ac03OpinionAloneNeverSupportsACondition() {
        expectInvalid(answerOf(finding(Finding.SUPPORTED, "S1"), missing("R2"), missing("R3")));

        assertThat(checker.toDraft(task, answerOf(finding(Finding.SUPPORTED, "S1", "S2"), missing("R2"),
                missing("R3")))).isNotNull();
        assertThat(checker.toDraft(task, answerOf(finding(Finding.CONFLICTING, "S1", "S2"), missing("R2"),
                missing("R3")))).isNotNull();
    }

    @Test
    void malformedAnswersAreRejected() {
        ConditionAnswer valid = finding(Finding.SUPPORTED, "S2");
        List<AssessmentAnswer> invalid = Arrays.asList(
                null,
                new AssessmentAnswer(null, "a", "a", null),
                answerOf(valid, missing("R2")),
                answerOf(valid, missing("R2"), missing("R2")),
                answerOf(valid, missing("R2"), missing("R3"), missing("R4")),
                answerOf(valid, missing("R2"), missing(null)),
                answerOf(finding(Finding.SUPPORTED, "S99"), missing("R2"), missing("R3")),
                answerOf(finding(Finding.SUPPORTED), missing("R2"), missing("R3")),
                answerOf(finding(Finding.UNMET), missing("R2"), missing("R3")),
                answerOf(finding(Finding.CONFLICTING, "S2"), missing("R2"), missing("R3")),
                answerOf(finding(Finding.SUPPORTED, "S2", "S2"), missing("R2"), missing("R3")),
                answerOf(finding(Finding.SUPPORTED, "S1", "S2", "S3", "S1", "S2"), missing("R2"), missing("R3")),
                answerOf(finding(null, "S2"), missing("R2"), missing("R3")),
                answerOf(new ConditionAnswer("R1", Finding.MISSING, null, "a"), missing("R2"), missing("R3")),
                answerOf(new ConditionAnswer("R1", Finding.MISSING, List.of(), " "), missing("R2"), missing("R3")),
                new AssessmentAnswer(List.of(valid, missing("R2"), missing("R3")), "a", null, null),
                new AssessmentAnswer(List.of(valid, missing("R2"), missing("R3")), "a", "a", ""));

        for (AssessmentAnswer answer : invalid) {
            expectInvalid(answer);
        }
    }

    @Test
    void nfr09Ac01TextWithALinkIsRejected() {
        List<ConditionAnswer> conditions = List.of(missing("R1"), missing("R2"), missing("R3"));

        expectInvalid(new AssessmentAnswer(conditions, "Xem HTTPS://example.test", "a", null));
        expectInvalid(new AssessmentAnswer(conditions, "a", "a", "Đọc www.example.test chưa?"));
        expectInvalid(answerOf(new ConditionAnswer("R1", Finding.MISSING, List.of(), "http://a.test"), missing("R2"),
                missing("R3")));
    }

    @Test
    void simulatedAnswerIsValidAndLabelled() {
        FakeModel fake = new FakeModel();

        CriterionDraft draft = checker.toDraft(task, fake.ask(new AssessmentProtocol(), task.prompt(),
                Duration.ofSeconds(1)));

        assertThat(draft.conditions()).extracting("finding")
                .containsExactly(Finding.SUPPORTED, Finding.MISSING, Finding.MISSING);
        assertThat(draft.explanation()).startsWith("Kết quả giả lập");
        assertThat(draft.conditions()).allSatisfy(condition ->
                assertThat(condition.reason()).startsWith("Kết quả giả lập"));
    }

    private ConditionAnswer finding(Finding finding, String... refs) {
        return new ConditionAnswer("R1", finding, List.of(refs), "Lý do");
    }

    private void expectInvalid(AssessmentAnswer answer) {
        assertThatExceptionOfType(InvalidAnswerException.class).as(String.valueOf(answer))
                .isThrownBy(() -> checker.toDraft(task, answer));
    }
}
