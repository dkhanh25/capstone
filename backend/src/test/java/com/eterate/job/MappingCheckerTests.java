package com.eterate.job;

import static com.eterate.support.ScriptedModel.direct;
import static com.eterate.support.ScriptedModel.noMatch;
import static com.eterate.support.ScriptedModel.passages;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.Duration;
import java.util.List;

import com.eterate.common.dto.ConditionPassages;
import com.eterate.common.dto.CriterionMapping;
import com.eterate.common.dto.CriterionTask;
import com.eterate.common.dto.MappingAnswer;
import com.eterate.common.dto.PassageAnswer;
import com.eterate.common.enums.PassageLink;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.integration.FakeModel;
import com.eterate.integration.MappingProtocol;
import com.eterate.support.TestTasks;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

class MappingCheckerTests {

    private final MappingChecker checker = new MappingChecker(
            Validation.buildDefaultValidatorFactory().getValidator());
    private final CriterionTask task = TestTasks.task();

    @Test
    void rangeOfSegmentsBecomesOnePassage() {
        CriterionMapping mapping = checker.toMapping(task, answer(passages("R1", direct("S2", "S3"))));

        assertThat(mapping.proposals()).singleElement().satisfies(proposal -> {
            assertThat(proposal.criterionVersionId()).isEqualTo(task.criterionVersionId());
            assertThat(proposal.start()).isZero();
            assertThat(proposal.end()).isEqualTo(15);
        });
    }

    @Test
    void samePassageMaySpeakToTwoConditions() {
        assertThat(checker.toMapping(task, new MappingAnswer(List.of(passages("R1", direct("S2", "S2")),
                passages("R2", direct("S2", "S2")), passages("R3")), null)).proposals()).hasSize(2);
    }

    @Test
    void brokenAnswersAreRejected() {
        PassageAnswer valid = direct("S2", "S2");
        for (MappingAnswer answer : List.of(answer(passages("R1", direct("S3", "S2"))),
                answer(passages("R1", direct("S1", "S2"))), answer(passages("R1", direct("S2", "S9"))),
                answer(passages("R1", valid, valid)),
                answer(passages("R1", valid, direct("S3", "S3"), direct("S2", "S3"), direct("S1", "S1"), valid)),
                answer(passages("R1", new PassageAnswer("S2", "S2", PassageLink.DIRECT, " "))),
                answer(passages("R1", new PassageAnswer("S2", "S2", PassageLink.DIRECT, "Xem https://a.test"))),
                new MappingAnswer(List.of(passages("R1", valid), passages("R2")), null),
                new MappingAnswer(List.of(passages("R1", valid), passages("R2"), passages("R2")), null),
                new MappingAnswer(List.of(passages("R1", valid), passages("R2"), passages("R3")), "Không có."),
                noMatch(null), noMatch(" "))) {
            assertThatExceptionOfType(InvalidAnswerException.class).as(String.valueOf(answer))
                    .isThrownBy(() -> checker.toMapping(task, answer));
        }
    }

    @Test
    void simulatedAnswerIsValidAndLabelled() {
        CriterionMapping mapping = checker.toMapping(task, new FakeModel().ask(new MappingProtocol(), task.prompt(),
                Duration.ofSeconds(1)));

        assertThat(mapping.proposals()).singleElement()
                .satisfies(proposal -> assertThat(proposal.reason()).startsWith("Kết quả giả lập"));
    }

    private MappingAnswer answer(ConditionPassages first) {
        return new MappingAnswer(List.of(first, passages("R2"), passages("R3")), null);
    }
}
