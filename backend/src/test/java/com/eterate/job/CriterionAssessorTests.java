package com.eterate.job;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;

import com.eterate.common.dto.AssessedCriterion;
import com.eterate.common.enums.RunReason;
import com.eterate.exception.InvalidAssessmentException;
import com.eterate.exception.ModelException;
import com.eterate.integration.AssessmentModel;
import com.eterate.integration.AssessmentModels;
import org.junit.jupiter.api.Test;

class CriterionAssessorTests {

    private static final Duration PATIENT = Duration.ofSeconds(20);
    private static final Duration IMPATIENT = Duration.ofMillis(50);

    private final ModelCaller caller = mock(ModelCaller.class);
    private final AssessmentModel primary = mock(AssessmentModel.class);
    private final AssessmentModel backup = mock(AssessmentModel.class);
    private final AssessedCriterion fromPrimary = new AssessedCriterion(null, "primary");
    private final AssessedCriterion fromBackup = new AssessedCriterion(null, "backup");
    private final CountDownLatch stopped = new CountDownLatch(1);

    @Test
    void backupIsNotAskedWhenThePrimaryAnswersInTime() {
        when(caller.call(primary, null, null)).thenReturn(fromPrimary);

        assertThat(assessor(PATIENT).assess(null, null)).isEqualTo(fromPrimary);
        verify(caller, never()).call(backup, null, null);
    }

    @Test
    void backupTakesOverAtOnceWhenThePrimaryFails() {
        when(caller.call(primary, null, null)).thenThrow(new ModelException(RunReason.PROVIDER_ERROR, false));
        when(caller.call(backup, null, null)).thenReturn(fromBackup);

        assertThat(assessor(PATIENT).assess(null, null)).isEqualTo(fromBackup);
    }

    @Test
    void slowPrimaryIsStoppedOnceTheBackupAnswers() throws Exception {
        when(caller.call(primary, null, null)).thenAnswer(call -> waitUntilStopped());
        when(caller.call(backup, null, null)).thenReturn(fromBackup);

        assertThat(assessor(IMPATIENT).assess(null, null)).isEqualTo(fromBackup);
        stopped.await();
    }

    @Test
    void slowPrimaryStillWinsWhenTheBackupFails() {
        CountDownLatch backupFailed = new CountDownLatch(1);
        when(caller.call(primary, null, null)).thenAnswer(call -> {
            backupFailed.await();
            return fromPrimary;
        });
        when(caller.call(backup, null, null)).thenAnswer(call -> {
            backupFailed.countDown();
            throw new InvalidAssessmentException("broken");
        });

        assertThat(assessor(IMPATIENT).assess(null, null)).isEqualTo(fromPrimary);
    }

    @Test
    void failureOfBothModelsIsReported() {
        when(caller.call(primary, null, null)).thenThrow(new ModelException(RunReason.PROVIDER_ERROR, false));
        when(caller.call(backup, null, null)).thenThrow(new ModelException(RunReason.TIMED_OUT, false));

        assertThat(catchThrowableOfType(ModelException.class, () -> assessor(PATIENT).assess(null, null)).getReason())
                .isEqualTo(RunReason.TIMED_OUT);
    }

    @Test
    void cancelingStopsBothCalls() throws Exception {
        when(caller.call(any(), any(), any())).thenAnswer(call -> waitUntilStopped());
        Thread assessment = Thread.ofVirtual().start(() -> assessor(IMPATIENT).assess(null, null));
        verify(caller, timeout(5_000)).call(backup, null, null);

        assessment.interrupt();

        assertThat(assessment.join(Duration.ofSeconds(5))).isTrue();
        stopped.await();
    }

    private AssessedCriterion waitUntilStopped() throws InterruptedException {
        try {
            Thread.sleep(PATIENT);
            return fromPrimary;
        }
        catch (InterruptedException ex) {
            stopped.countDown();
            throw ex;
        }
    }

    private CriterionAssessor assessor(Duration backupAfter) {
        return new CriterionAssessor(new AssessmentModels(primary, Optional.of(backup), backupAfter), caller);
    }
}
