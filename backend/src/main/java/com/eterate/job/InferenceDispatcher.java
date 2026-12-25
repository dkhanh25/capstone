package com.eterate.job;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ScheduledFuture;

import com.eterate.common.dto.JobQueued;
import com.eterate.common.enums.JobKind;
import com.eterate.service.JobService;
import com.eterate.service.RunExecutionService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class InferenceDispatcher {

    private static final Duration SHORTEST_DELAY = Duration.ofSeconds(1);

    private final InferenceWorker worker;
    private final JobService jobs;
    private final RunExecutionService runs;
    private final TaskExecutor inferenceExecutor;
    private final TaskScheduler jobScheduler;
    private final Clock clock;

    private ScheduledFuture<?> nextRecovery;

    @TransactionalEventListener
    public void onQueued(JobQueued event) {
        wake();
    }

    @Scheduled(fixedDelayString = "${eterate.inference.worker.recovery-interval}")
    public void recover() {
        runs.expireOverdue();
        wake();
    }

    private void wake() {
        inferenceExecutor.execute(this::drain);
    }

    private void drain() {
        boolean found = true;
        while (found) {
            found = worker.processNext();
        }
        jobs.findNextDue(JobKind.ASSESSMENT).ifPresent(this::recoverAt);
    }

    private synchronized void recoverAt(Instant due) {
        if (nextRecovery != null) {
            nextRecovery.cancel(false);
        }
        Duration delay = Duration.between(clock.instant(), due);
        Duration wait = delay.compareTo(SHORTEST_DELAY) < 0 ? SHORTEST_DELAY : delay;
        nextRecovery = jobScheduler.schedule(this::recover, jobScheduler.getClock().instant().plus(wait));
    }
}
