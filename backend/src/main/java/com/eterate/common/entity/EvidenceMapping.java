package com.eterate.common.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Getter
@Entity
@Immutable
@Table(name = "evidence_mapping")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EvidenceMapping extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "run_id", updatable = false)
    private InferenceRun run;

    @Column(nullable = false, updatable = false)
    private String modelOrigin;

    @Column(updatable = false)
    private String noMatchReason;

    public EvidenceMapping(InferenceRun run, String modelOrigin, String noMatchReason) {
        this.ownerId = run.getOwnerId();
        this.goalId = run.getGoalId();
        this.run = run;
        this.modelOrigin = modelOrigin;
        this.noMatchReason = noMatchReason;
    }
}
