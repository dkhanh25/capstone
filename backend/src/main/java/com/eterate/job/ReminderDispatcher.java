package com.eterate.job;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ScheduledFuture;

import com.eterate.common.dto.ReminderScheduled;
import com.eterate.service.ReminderDeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ReminderDispatcher {

    private static final Duration SHORTEST_DELAY = Duration.ofSeconds(1);

    private final ReminderWorker worker;
    private final ReminderDeliveryService deliveries;
    private final TaskExecutor reminderExecutor;
    private final TaskScheduler jobScheduler;
    private final Clock clock;

    private ScheduledFuture<?> nextRecovery;

    @TransactionalEventListener
    public void onScheduled(ReminderScheduled event) {
        wake();
    }

    @Scheduled(fixedDelayString = "${eterate.reminder.recovery-interval}")
    public void recover() {
        wake();
    }

    private void wake() {
        reminderExecutor.execute(this::drain);
    }

    private void drain() {
        deliveries.sweepExpired();
        boolean found = true;
        while (found) {
            found = worker.processNext();
        }
        deliveries.findNextDue().ifPresent(this::recoverAt);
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
