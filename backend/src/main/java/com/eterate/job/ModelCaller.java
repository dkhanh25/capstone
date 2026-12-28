package com.eterate.job;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ThreadLocalRandom;

import com.eterate.common.dto.AssessedCriterion;
import com.eterate.common.dto.AssessmentTask;
import com.eterate.common.dto.CriterionDraft;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.enums.RunReason;
import com.eterate.config.WorkerProperties;
import com.eterate.exception.InvalidAssessmentException;
import com.eterate.exception.ModelException;
import com.eterate.filter.CorrelationIdFilter;
import com.eterate.integration.AssessmentModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ModelCaller {

    private static final int MAX_INVALID_ANSWERS = 2;

    private final AnswerChecker checker;
    private final WorkerProperties properties;
    private final Clock clock;

    public AssessedCriterion call(AssessmentModel model, JobClaim claim, AssessmentTask task) {
        try (MDC.MDCCloseable ignored = MDC.putCloseable(CorrelationIdFilter.MDC_KEY,
                claim.originCorrelationId().toString())) {
            return new AssessedCriterion(callWithRetry(model, claim, task), model.origin());
        }
    }

    private CriterionDraft callWithRetry(AssessmentModel model, JobClaim claim, AssessmentTask task) {
        int invalidAnswers = 0;
        for (int attempt = 1;; attempt++) {
            if (Thread.currentThread().isInterrupted()) {
                throw new CancellationException();
            }
            Duration remaining = timeLeft(claim.deadlineAt());
            if (!remaining.isPositive()) {
                throw new ModelException(RunReason.TIMED_OUT, false);
            }
            try {
                return checker.toDraft(task, model.assess(task.prompt(), remaining));
            }
            catch (InvalidAssessmentException ex) {
                log.warn("Run {} attempt {} returned an invalid answer", claim.runId(), attempt);
                invalidAnswers++;
                if (invalidAnswers == MAX_INVALID_ANSWERS || attempt >= properties.maxAttempts()) {
                    throw ex;
                }
            }
            catch (ModelException ex) {
                log.warn("Run {} attempt {} failed: {}", claim.runId(), attempt, ex.getReason().getValue());
                Duration pause = pauseAfter(attempt);
                if (!ex.isRetryable() || attempt >= properties.maxAttempts()
                        || pause.compareTo(timeLeft(claim.deadlineAt())) >= 0) {
                    throw ex;
                }
                sleep(pause);
            }
        }
    }

    private Duration timeLeft(Instant deadline) {
        return Duration.between(clock.instant(), deadline);
    }

    private Duration pauseAfter(int attempt) {
        long longest = properties.retryDelay().multipliedBy(1L << (attempt - 1)).toMillis();
        return Duration.ofMillis(ThreadLocalRandom.current().nextLong(longest / 2, longest + 1));
    }

    private void sleep(Duration pause) {
        try {
            Thread.sleep(pause);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting to retry", ex);
        }
    }
}
