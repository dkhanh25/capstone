package com.eterate.common.entity;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.ReminderState;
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
@Table(name = "reminder")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reminder extends BaseEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @Column(nullable = false)
    private int scheduleVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReminderState state;

    @Column(nullable = false)
    private boolean emailOptIn;

    private String localDueAt;

    private String timezone;

    private Instant dueAt;

    public Reminder(UUID ownerId, UUID goalId) {
        this.ownerId = ownerId;
        this.goalId = goalId;
        this.scheduleVersion = 0;
        this.state = ReminderState.DISABLED;
        this.emailOptIn = false;
    }

    public void update(String localDueAt, String timezone, boolean emailOptIn, ReminderState state, Instant dueAt) {
        this.scheduleVersion++;
        this.localDueAt = localDueAt;
        this.timezone = timezone;
        this.emailOptIn = emailOptIn;
        this.state = state;
        this.dueAt = dueAt;
    }
}
