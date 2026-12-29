package com.eterate.service.impl;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.eterate.common.dto.ClaimResult;
import com.eterate.common.dto.DeliveryClaim;
import com.eterate.common.dto.EmailMessage;
import com.eterate.common.entity.Account;
import com.eterate.common.entity.Goal;
import com.eterate.common.entity.Reminder;
import com.eterate.common.entity.ReminderDelivery;
import com.eterate.common.entity.ReminderDeliveryAttempt;
import com.eterate.common.enums.DeliveryAttemptOutcome;
import com.eterate.common.enums.DeliveryState;
import com.eterate.common.enums.GoalState;
import com.eterate.common.enums.ReminderState;
import com.eterate.config.AccountProperties;
import com.eterate.config.ReminderProperties;
import com.eterate.repository.AccountRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.GoalReviewRepository;
import com.eterate.repository.ReminderDeliveryAttemptRepository;
import com.eterate.repository.ReminderDeliveryRepository;
import com.eterate.repository.ReminderRepository;
import com.eterate.service.ReminderDeliveryService;
import com.eterate.util.EmailTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReminderDeliveryServiceImpl implements ReminderDeliveryService {

    private static final int SWEEP_BATCH = 100;
    private static final String SUBJECT = "Lời nhắc rà soát mục tiêu trên Eterate";
    private static final EmailTemplate TEMPLATE = new EmailTemplate("review-reminder");
    private static final String LEASE_EXPIRED = "lease_expired";

    private final ReminderDeliveryRepository deliveries;
    private final ReminderDeliveryAttemptRepository attempts;
    private final ReminderRepository reminders;
    private final GoalRepository goals;
    private final AccountRepository accounts;
    private final GoalReviewRepository reviews;
    private final ReminderProperties properties;
    private final AccountProperties accountProperties;
    private final Clock clock;

    @Override
    @Transactional
    public void sweepExpired() {
        Instant now = now();
        List<ReminderDelivery> expired;
        do {
            expired = deliveries.findExpiredLeases(now, Limit.of(SWEEP_BATCH));
            for (ReminderDelivery delivery : expired) {
                delivery.markUnknown();
                attempts.save(new ReminderDeliveryAttempt(delivery.getOwnerId(), delivery.getId(),
                        delivery.getAttempts(), DeliveryAttemptOutcome.UNKNOWN, LEASE_EXPIRED));
            }
            if (!expired.isEmpty()) {
                deliveries.flush();
            }
        } while (expired.size() == SWEEP_BATCH);
        deliveries.suppressExpiredPending(now.minus(properties.deliveryWindow()), now);
    }

    @Override
    @Transactional
    public ClaimResult claimNext() {
        Instant now = now();
        List<ReminderDelivery> candidates = deliveries.findClaimable(now, Limit.of(1));
        if (candidates.isEmpty()) {
            return ClaimResult.NONE;
        }
        ReminderDelivery delivery = candidates.getFirst();
        Reminder reminder = reminders.findByIdAndOwnerId(delivery.getReminderId(), delivery.getOwnerId()).orElse(null);
        Goal goal = reminder == null ? null : goals.findByIdAndOwnerId(reminder.getGoalId(), delivery.getOwnerId()).orElse(null);
        Account account = goal == null ? null : accounts.findById(delivery.getOwnerId()).orElse(null);
        if (reminder == null || goal == null || account == null || !isEligible(reminder, goal, delivery, now)) {
            delivery.markSuppressed();
            return ClaimResult.SUPPRESSED;
        }
        delivery.claimUntil(now.plus(properties.lease()));
        EmailMessage message = buildMessage(account, goal, reminder);
        return ClaimResult.claimed(new DeliveryClaim(delivery.getId(), delivery.getClaimGeneration(),
                delivery.getAttempts(), message));
    }

    @Override
    @Transactional
    public void recordOutcome(DeliveryClaim claim, DeliveryAttemptOutcome outcome, boolean retryable,
            String failureCode) {
        ReminderDelivery delivery = deliveries.findForUpdate(claim.deliveryId()).orElse(null);
        if (delivery == null || delivery.getState() != DeliveryState.PENDING
                || delivery.getClaimGeneration() != claim.generation()) {
            return;
        }
        attempts.save(new ReminderDeliveryAttempt(delivery.getOwnerId(), delivery.getId(), claim.attemptNo(), outcome,
                failureCode));
        switch (outcome) {
            case SUBMITTED -> delivery.markSubmitted();
            case UNKNOWN -> delivery.markUnknown();
            case FAILED -> handleFailure(delivery, retryable);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Instant> findNextDue() {
        return deliveries.findNextDue();
    }

    private void handleFailure(ReminderDelivery delivery, boolean retryable) {
        Instant now = now();
        Reminder reminder = reminders.findByIdAndOwnerId(delivery.getReminderId(), delivery.getOwnerId()).orElse(null);
        Goal goal = reminder == null ? null : goals.findByIdAndOwnerId(reminder.getGoalId(), delivery.getOwnerId()).orElse(null);
        if (reminder == null || goal == null || !isEligible(reminder, goal, delivery, now)) {
            delivery.markSuppressed();
            return;
        }
        if (retryable && delivery.getAttempts() < properties.maxAttempts()) {
            long factor = 1L << Math.min(delivery.getAttempts() - 1, 10);
            Instant nextAt = now.plus(properties.retryDelay().multipliedBy(factor));
            if (!nextAt.isAfter(delivery.getDueAt().plus(properties.deliveryWindow()))) {
                delivery.retryAt(nextAt);
                return;
            }
        }
        delivery.markFailed();
    }

    private boolean isEligible(Reminder reminder, Goal goal, ReminderDelivery delivery, Instant now) {
        return reminder.getState() == ReminderState.ENABLED
                && reminder.isEmailOptIn()
                && reminder.getScheduleVersion() == delivery.getScheduleVersion()
                && goal.getState() == GoalState.ACTIVE
                && !now.isAfter(delivery.getDueAt().plus(properties.deliveryWindow()))
                && !reviews.existsByGoalIdAndCreatedAtGreaterThanEqual(goal.getId(), delivery.getDueAt());
    }

    private EmailMessage buildMessage(Account account, Goal goal, Reminder reminder) {
        String scheduledAt = reminder.getLocalDueAt().replace('T', ' ');
        String link = "%s/today?goalId=%s".formatted(accountProperties.webUrl(), goal.getId());
        String scheduleLink = "%s/schedule?goalId=%s".formatted(accountProperties.webUrl(), goal.getId());
        Map<String, String> values = Map.of(
                "subject", SUBJECT,
                "goalTitle", goal.getCurrentRevision().getTitle(),
                "scheduledAt", scheduledAt,
                "timezone", reminder.getTimezone(),
                "link", link,
                "scheduleLink", scheduleLink);
        return new EmailMessage(account.getEmail(), SUBJECT, TEMPLATE.text(values), TEMPLATE.html(values));
    }

    private Instant now() {
        return clock.instant().truncatedTo(ChronoUnit.MICROS);
    }
}
