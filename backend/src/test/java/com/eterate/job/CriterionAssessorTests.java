package com.eterate.job;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.enums.RunReason;
import com.eterate.config.WorkerProperties;
import com.eterate.exception.InvalidAssessmentException;
import com.eterate.exception.ModelException;
import com.eterate.support.MutableClock;
import com.eterate.support.ScriptedModel;
import com.eterate.support.TestTasks;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

class CriterionAssessorTests {

    private static final AssessmentAnswer VALID = ScriptedModel.partial("S2", "S3");
    private static final AssessmentAnswer INVALID = ScriptedModel.partial("S99", "S3");

    private final MutableClock clock = new MutableClock();
    private final ScriptedModel model = new ScriptedModel();
    private final AtomicInteger calls = new AtomicInteger();
    private final JobClaim claim = TestTasks.claimUntil(clock.instant().plusSeconds(120));

    @Test
    void busyModelIsAskedAgain() {
        model.answer(prompt -> {
            if (calls.incrementAndGet() < 3) {
                throw new ModelException(RunReason.PROVIDER_ERROR, true);
            }
            return VALID;
        });

        assertThat(assess(Duration.ofMillis(2))).isTrue();
        assertThat(calls).hasValue(3);
    }

    @Test
    void attemptsAreLimited() {
        failWith(new ModelException(RunReason.PROVIDER_ERROR, true));

        expectFailure(RunReason.PROVIDER_ERROR, Duration.ofMillis(2));
        assertThat(calls).hasValue(4);
    }

    @Test
    void refusalIsFinal() {
        failWith(new ModelException(RunReason.PROVIDER_REFUSAL, false));

        expectFailure(RunReason.PROVIDER_REFUSAL, Duration.ofMillis(2));
        assertThat(calls).hasValue(1);
    }

    @Test
    void retryNeverWaitsPastTheDeadline() {
        failWith(new ModelException(RunReason.PROVIDER_ERROR, true));

        expectFailure(RunReason.PROVIDER_ERROR, Duration.ofSeconds(240));
        assertThat(calls).hasValue(1);
    }

    @Test
    void invalidAnswerGetsOneMoreChance() {
        model.answer(prompt -> calls.incrementAndGet() == 1 ? INVALID : VALID);
        assertThat(assess(Duration.ofMillis(2))).isTrue();

        calls.set(0);
        model.answer(prompt -> {
            calls.incrementAndGet();
            return INVALID;
        });
        assertThatExceptionOfType(InvalidAssessmentException.class).isThrownBy(() -> assess(Duration.ofMillis(2)));
        assertThat(calls).hasValue(2);
    }

    private void failWith(ModelException failure) {
        model.answer(prompt -> {
            calls.incrementAndGet();
            throw failure;
        });
    }

    private void expectFailure(RunReason reason, Duration retryDelay) {
        assertThatExceptionOfType(ModelException.class).isThrownBy(() -> assess(retryDelay))
                .extracting(ModelException::getReason).isEqualTo(reason);
    }

    private boolean assess(Duration retryDelay) {
        WorkerProperties properties = new WorkerProperties(2, Duration.ofSeconds(30), 4, retryDelay,
                Duration.ofMinutes(30));
        AnswerChecker checker = new AnswerChecker(Validation.buildDefaultValidatorFactory().getValidator());
        return new CriterionAssessor(model, checker, properties, clock).assess(claim, TestTasks.task()) != null;
    }
}
