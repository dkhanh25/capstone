package com.eterate.service;

import java.time.Instant;
import java.util.Optional;

import com.eterate.common.dto.ClaimResult;
import com.eterate.common.dto.DeliveryClaim;
import com.eterate.common.enums.DeliveryAttemptOutcome;

public interface ReminderDeliveryService {

    void sweepExpired();

    ClaimResult claimNext();

    void recordOutcome(DeliveryClaim claim, DeliveryAttemptOutcome outcome, boolean retryable, String failureCode);

    Optional<Instant> findNextDue();
}
