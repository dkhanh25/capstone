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

import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.CriterionDraft;
import com.eterate.common.dto.CriterionMapping;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.dto.MappingDraft;
import com.eterate.common.dto.ModelResult;
import com.eterate.common.dto.RunCanceled;
import com.eterate.common.dto.RunInput;
import com.eterate.common.enums.JobKind;
import com.eterate.common.enums.RunReason;
import com.eterate.config.WorkerProperties;
import com.eterate.exception.InvalidAnswerException;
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
    private final ModelRunner models;
    private final AssessmentStep assessmentStep;
    private final MappingStep mappingStep;
    private final PlanningStep planningStep;
    private final TaskScheduler jobScheduler;
    private final WorkerProperties properties;
    private final Clock clock;
    private final Map<JobClaim, List<? extends Future<?>>> active = new ConcurrentHashMap<>();

    @TransactionalEventListener
    public void onCanceled(RunCanceled event) {
        active.forEach((claim, calls) -> {
            if (claim.runId().equals(event.runId())) {
                calls.forEach(call -> call.cancel(true));
            }
        });
    }

    public boolean processNext() {
        Optional<JobClaim> claim = jobs.claim(JobKind.INFERENCE);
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
            RunInput input = runs.prepare(claim.runId());
            switch (input.taskKind()) {
                case ASSESSMENT -> {
                    List<ModelResult<CriterionDraft>> results = runAll(claim, input.tasks(), assessmentStep);
                    runs.succeed(claim, new AssessmentDraft(originsOf(results), draftsOf(results)));
                }
                case MAPPING -> {
                    List<ModelResult<CriterionMapping>> results = runAll(claim, input.tasks(), mappingStep);
                    runs.succeed(claim, new MappingDraft(originsOf(results), draftsOf(results)));
                }
                case PLAN -> runs.succeed(claim, runAll(claim, List.of(input.plan()), planningStep).getFirst());
            }
        }
        catch (InvalidAnswerException ex) {
            runs.fail(claim, RunReason.INVALID_OUTPUT);
        }
        catch (ModelException ex) {
            runs.fail(claim, ex.getReason());
        }
    }

    private <D> String originsOf(List<ModelResult<D>> results) {
        return results.stream().map(ModelResult::modelOrigin).distinct().collect(Collectors.joining(", "));
    }

    private <D> List<D> draftsOf(List<ModelResult<D>> results) {
        return results.stream().map(ModelResult::draft).toList();
    }

    private <T, D> List<ModelResult<D>> runAll(JobClaim claim, List<T> tasks, ModelStep<T, D> step) {
        List<FutureTask<ModelResult<D>>> answers = tasks.stream()
                .map(task -> new FutureTask<>(() -> models.run(claim, task, step))).toList();
        ExecutorService calls = Executors.newVirtualThreadPerTaskExecutor();
        active.put(claim, answers);
        try {
            if (!jobs.renew(claim)) {
                throw new CancellationException();
            }
            answers.forEach(calls::execute);
            List<ModelResult<D>> results = new ArrayList<>();
            for (Future<ModelResult<D>> answer : answers) {
                results.add(await(answer, claim));
            }
            return results;
        }
        finally {
            active.remove(claim);
            calls.shutdownNow();
        }
    }

    private <T> T await(Future<T> answer, JobClaim claim) {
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
