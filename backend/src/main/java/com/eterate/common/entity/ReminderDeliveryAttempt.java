package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.DeliveryAttemptOutcome;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Getter
@Entity
@Immutable
@Table(name = "reminder_delivery_attempt")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReminderDeliveryAttempt extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID deliveryId;

    @Column(nullable = false, updatable = false)
    private int attemptNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private DeliveryAttemptOutcome outcome;

    @Column(updatable = false)
    private String failureCode;

    public ReminderDeliveryAttempt(UUID ownerId, UUID deliveryId, int attemptNo, DeliveryAttemptOutcome outcome,
            String failureCode) {
        this.ownerId = ownerId;
        this.deliveryId = deliveryId;
        this.attemptNo = attemptNo;
        this.outcome = outcome;
        this.failureCode = failureCode;
    }
}
