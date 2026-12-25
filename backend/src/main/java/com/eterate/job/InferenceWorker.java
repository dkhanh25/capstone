package com.eterate.job;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.AssessmentTask;
import com.eterate.common.dto.CriterionDraft;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.enums.JobKind;
import com.eterate.common.enums.RunReason;
import com.eterate.config.WorkerProperties;
import com.eterate.exception.InvalidAssessmentException;
import com.eterate.exception.ModelException;
import com.eterate.filter.CorrelationIdFilter;
import com.eterate.integration.AssessmentModel;
import com.eterate.service.JobService;
import com.eterate.service.RunExecutionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InferenceWorker {

    private static final int RENEWALS_PER_LEASE = 3;

    private final JobService jobs;
    private final RunExecutionService runs;
    private final CriterionAssessor assessor;
    private final AssessmentModel model;
    private final TaskScheduler jobScheduler;
    private final WorkerProperties properties;
    private final Clock clock;

    public boolean processNext() {
        Optional<JobClaim> claim = jobs.claim(JobKind.ASSESSMENT);
        claim.ifPresent(this::process);
        return claim.isPresent();
    }

    private void process(JobClaim claim) {
        Duration interval = properties.lease().dividedBy(RENEWALS_PER_LEASE);
        ScheduledFuture<?> renewal = jobScheduler.scheduleAtFixedRate(() -> jobs.renew(claim),
                jobScheduler.getClock().instant().plus(interval), interval);
        try (MDC.MDCCloseable ignored = MDC.putCloseable(CorrelationIdFilter.MDC_KEY,
                claim.originCorrelationId().toString())) {
            execute(claim);
        }
        catch (RuntimeException ex) {
            log.error("Run {} stopped at claim {}", claim.runId(), claim.generation(), ex);
        }
        finally {
            renewal.cancel(false);
        }
    }

    private void execute(JobClaim claim) {
        try {
            List<CriterionDraft> criteria = assessAll(claim, runs.prepare(claim.runId()));
            runs.succeed(claim, new AssessmentDraft(model.origin(), criteria));
        }
        catch (InvalidAssessmentException ex) {
            runs.fail(claim, RunReason.INVALID_OUTPUT);
        }
        catch (ModelException ex) {
            runs.fail(claim, ex.getReason());
        }
    }

    private List<CriterionDraft> assessAll(JobClaim claim, List<AssessmentTask> tasks) {
        ExecutorService calls = Executors.newVirtualThreadPerTaskExecutor();
        try {
            List<Future<CriterionDraft>> answers = tasks.stream()
                    .map(task -> calls.submit(() -> assessor.assess(claim, task))).toList();
            List<CriterionDraft> criteria = new ArrayList<>();
            for (Future<CriterionDraft> answer : answers) {
                criteria.add(await(answer, claim));
            }
            return criteria;
        }
        finally {
            calls.shutdownNow();
        }
    }

    private CriterionDraft await(Future<CriterionDraft> answer, JobClaim claim) {
        try {
            long millis = Duration.between(clock.instant(), claim.deadlineAt()).toMillis();
            return answer.get(millis, TimeUnit.MILLISECONDS);
        }
        catch (TimeoutException ex) {
            throw new ModelException(RunReason.TIMED_OUT, false);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for the model", ex);
        }
        catch (ExecutionException ex) {
            if (ex.getCause() instanceof RuntimeException) {
                throw (RuntimeException) ex.getCause();
            }
            throw new IllegalStateException(ex.getCause());
        }
    }
}
