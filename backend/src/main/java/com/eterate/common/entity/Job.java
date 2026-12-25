package com.eterate.common.entity;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.JobKind;
import com.eterate.common.enums.JobState;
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
@Table(name = "job")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Job extends ImmutableEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private JobKind kind;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobState state;

    @Column(nullable = false, updatable = false)
    private UUID runId;

    @Column(nullable = false)
    private Instant availableAt;

    @Column(nullable = false, updatable = false)
    private Instant deadlineAt;

    @Column(nullable = false, updatable = false)
    private UUID originCorrelationId;

    private Instant leaseUntil;

    @Column(nullable = false)
    private int claimGeneration;

    @Column(nullable = false)
    private int attempts;

    public Job(JobKind kind, UUID runId, Instant availableAt, Instant deadlineAt, UUID originCorrelationId) {
        this.kind = kind;
        this.state = JobState.READY;
        this.runId = runId;
        this.availableAt = availableAt;
        this.deadlineAt = deadlineAt;
        this.originCorrelationId = originCorrelationId;
    }

    public void claimUntil(Instant leaseUntil) {
        this.state = JobState.CLAIMED;
        this.leaseUntil = leaseUntil;
        this.claimGeneration++;
        this.attempts++;
    }
}
