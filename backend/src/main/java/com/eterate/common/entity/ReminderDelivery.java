package com.eterate.common.entity;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.DeliveryChannel;
import com.eterate.common.enums.DeliveryState;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "reminder_delivery")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReminderDelivery extends BaseEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID reminderId;

    @Column(nullable = false, updatable = false)
    private int scheduleVersion;

    @Column(nullable = false, updatable = false)
    private Instant dueAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private DeliveryChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryState state;

    @Column(nullable = false)
    private Instant availableAt;

    private Instant leaseUntil;

    @Column(nullable = false)
    private int claimGeneration;

    @Column(nullable = false)
    private int attempts;

    public ReminderDelivery(UUID ownerId, UUID reminderId, int scheduleVersion, Instant dueAt,
            DeliveryChannel channel) {
        this.ownerId = ownerId;
        this.reminderId = reminderId;
        this.scheduleVersion = scheduleVersion;
        this.dueAt = dueAt;
        this.channel = channel;
        this.state = DeliveryState.PENDING;
        this.availableAt = dueAt;
        this.claimGeneration = 0;
        this.attempts = 0;
    }

    public void claimUntil(Instant leaseUntil) {
        this.leaseUntil = leaseUntil;
        this.claimGeneration++;
        this.attempts++;
    }

    public void markSubmitted() {
        this.state = DeliveryState.SUBMITTED;
        this.leaseUntil = null;
    }

    public void markFailed() {
        this.state = DeliveryState.FAILED;
        this.leaseUntil = null;
    }

    public void markUnknown() {
        this.state = DeliveryState.UNKNOWN;
        this.leaseUntil = null;
    }

    public void markSuppressed() {
        this.state = DeliveryState.SUPPRESSED;
        this.leaseUntil = null;
    }

    public void retryAt(Instant availableAt) {
        this.state = DeliveryState.PENDING;
        this.leaseUntil = null;
        this.availableAt = availableAt;
    }
}
