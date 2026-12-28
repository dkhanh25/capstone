package com.eterate.job;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import com.eterate.common.dto.AssessedCriterion;
import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.AssessmentTask;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.dto.RunCanceled;
import com.eterate.common.enums.JobKind;
import com.eterate.common.enums.RunReason;
import com.eterate.config.WorkerProperties;
import com.eterate.exception.InvalidAssessmentException;
import com.eterate.exception.ModelException;
import com.eterate.filter.CorrelationIdFilter;
import com.eterate.service.JobService;
import com.eterate.service.RunExecutionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class InferenceWorker {

    private static final int RENEWALS_PER_LEASE = 3;

    private final JobService jobs;
    private final RunExecutionService runs;
    private final CriterionAssessor assessor;
    private final TaskScheduler jobScheduler;
    private final WorkerProperties properties;
    private final Clock clock;
    private final Map<JobClaim, List<FutureTask<AssessedCriterion>>> active = new ConcurrentHashMap<>();

    @TransactionalEventListener
    public void onCanceled(RunCanceled event) {
        active.forEach((claim, calls) -> {
            if (claim.runId().equals(event.runId())) {
                calls.forEach(call -> call.cancel(true));
            }
        });
    }

    public boolean processNext() {
        Optional<JobClaim> claim = jobs.claim(JobKind.ASSESSMENT);
        claim.ifPresent(this::process);
        return claim.isPresent();
    }

    private void process(JobClaim claim) {
        Duration interval = properties.lease().dividedBy(RENEWALS_PER_LEASE);
        ScheduledFuture<?> renewal = jobScheduler.scheduleAtFixedRate(() -> renew(claim),
                jobScheduler.getClock().instant().plus(interval), interval);
        try (MDC.MDCCloseable ignored = MDC.putCloseable(CorrelationIdFilter.MDC_KEY,
                claim.originCorrelationId().toString())) {
            execute(claim);
        }
        catch (CancellationException ex) {
            log.info("Run {} stopped at claim {}", claim.runId(), claim.generation());
        }
        catch (RuntimeException ex) {
            log.error("Run {} stopped at claim {} with {}", claim.runId(), claim.generation(),
                    ex.getClass().getSimpleName());
        }
        finally {
            renewal.cancel(false);
        }
    }

    private void renew(JobClaim claim) {
        if (!jobs.renew(claim)) {
            active.getOrDefault(claim, List.of()).forEach(call -> call.cancel(true));
        }
    }

    private void execute(JobClaim claim) {
        try {
            List<AssessedCriterion> criteria = assessAll(claim, runs.prepare(claim.runId()));
            String origins = criteria.stream().map(AssessedCriterion::modelOrigin).distinct()
                    .collect(Collectors.joining(", "));
            runs.succeed(claim, new AssessmentDraft(origins, criteria.stream().map(AssessedCriterion::draft).toList()));
        }
        catch (InvalidAssessmentException ex) {
            runs.fail(claim, RunReason.INVALID_OUTPUT);
        }
        catch (ModelException ex) {
            runs.fail(claim, ex.getReason());
        }
    }

    private List<AssessedCriterion> assessAll(JobClaim claim, List<AssessmentTask> tasks) {
        List<FutureTask<AssessedCriterion>> answers = tasks.stream()
                .map(task -> new FutureTask<>(() -> assessor.assess(claim, task))).toList();
        ExecutorService calls = Executors.newVirtualThreadPerTaskExecutor();
        active.put(claim, answers);
        try {
            if (!jobs.renew(claim)) {
                throw new CancellationException();
            }
            answers.forEach(calls::execute);
            List<AssessedCriterion> criteria = new ArrayList<>();
            for (Future<AssessedCriterion> answer : answers) {
                criteria.add(await(answer, claim));
            }
            return criteria;
        }
        finally {
            active.remove(claim);
            calls.shutdownNow();
        }
    }

    private AssessedCriterion await(Future<AssessedCriterion> answer, JobClaim claim) {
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
