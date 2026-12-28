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

import com.eterate.common.dto.ModelResult;
import com.eterate.common.enums.RunReason;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.exception.ModelException;
import com.eterate.integration.LanguageModel;
import com.eterate.integration.LanguageModels;
import org.junit.jupiter.api.Test;

class ModelRunnerTests {

    private static final Duration PATIENT = Duration.ofSeconds(20);
    private static final Duration IMPATIENT = Duration.ofMillis(50);

    private final ModelCaller caller = mock(ModelCaller.class);
    private final LanguageModel primary = mock(LanguageModel.class);
    private final LanguageModel backup = mock(LanguageModel.class);
    private final ModelResult<Object> fromPrimary = new ModelResult<>(null, "primary");
    private final ModelResult<Object> fromBackup = new ModelResult<>(null, "backup");
    private final CountDownLatch stopped = new CountDownLatch(1);

    @Test
    void backupIsNotAskedWhenThePrimaryAnswersInTime() {
        when(caller.call(primary, null, null, null)).thenReturn(fromPrimary);

        assertThat(runner(PATIENT).run(null, null, null)).isEqualTo(fromPrimary);
        verify(caller, never()).call(backup, null, null, null);
    }

    @Test
    void backupTakesOverAtOnceWhenThePrimaryFails() {
        when(caller.call(primary, null, null, null)).thenThrow(new ModelException(RunReason.PROVIDER_ERROR, false));
        when(caller.call(backup, null, null, null)).thenReturn(fromBackup);

        assertThat(runner(PATIENT).run(null, null, null)).isEqualTo(fromBackup);
    }

    @Test
    void slowPrimaryIsStoppedOnceTheBackupAnswers() throws Exception {
        when(caller.call(primary, null, null, null)).thenAnswer(call -> waitUntilStopped());
        when(caller.call(backup, null, null, null)).thenReturn(fromBackup);

        assertThat(runner(IMPATIENT).run(null, null, null)).isEqualTo(fromBackup);
        stopped.await();
    }

    @Test
    void slowPrimaryStillWinsWhenTheBackupFails() {
        CountDownLatch backupFailed = new CountDownLatch(1);
        when(caller.call(primary, null, null, null)).thenAnswer(call -> {
            backupFailed.await();
            return fromPrimary;
        });
        when(caller.call(backup, null, null, null)).thenAnswer(call -> {
            backupFailed.countDown();
            throw new InvalidAnswerException("broken");
        });

        assertThat(runner(IMPATIENT).run(null, null, null)).isEqualTo(fromPrimary);
    }

    @Test
    void failureOfBothModelsIsReported() {
        when(caller.call(primary, null, null, null)).thenThrow(new ModelException(RunReason.PROVIDER_ERROR, false));
        when(caller.call(backup, null, null, null)).thenThrow(new ModelException(RunReason.TIMED_OUT, false));

        assertThat(catchThrowableOfType(ModelException.class, () -> runner(PATIENT).run(null, null, null)).getReason())
                .isEqualTo(RunReason.TIMED_OUT);
    }

    @Test
    void cancelingStopsBothCalls() throws Exception {
        when(caller.call(any(), any(), any(), any())).thenAnswer(call -> waitUntilStopped());
        Thread assessment = Thread.ofVirtual().start(() -> runner(IMPATIENT).run(null, null, null));
        verify(caller, timeout(5_000)).call(backup, null, null, null);

        assessment.interrupt();

        assertThat(assessment.join(Duration.ofSeconds(5))).isTrue();
        stopped.await();
    }

    private ModelResult<Object> waitUntilStopped() throws InterruptedException {
        try {
            Thread.sleep(PATIENT);
            return fromPrimary;
        }
        catch (InterruptedException ex) {
            stopped.countDown();
            throw ex;
        }
    }

    private ModelRunner runner(Duration backupAfter) {
        return new ModelRunner(new LanguageModels(primary, Optional.of(backup), backupAfter), caller);
    }
}
