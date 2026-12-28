package com.eterate.common.entity;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.enums.RunReason;
import com.eterate.common.enums.RunState;
import com.eterate.common.enums.TaskKind;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "inference_run")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InferenceRun extends BaseEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @Column(nullable = false, updatable = false)
    private UUID goalRevisionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private TaskKind taskKind;

    @Column(nullable = false, updatable = false)
    private String methodVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RunState state;

    @Enumerated(EnumType.STRING)
    private RunReason reason;

    @Column(nullable = false, updatable = false)
    private Instant deadlineAt;

    @ElementCollection
    @CollectionTable(name = "run_evidence", joinColumns = @JoinColumn(name = "run_id"))
    private Set<RunEvidence> evidence;

    @ElementCollection
    @CollectionTable(name = "run_criterion", joinColumns = @JoinColumn(name = "run_id"))
    private Set<RunCriterion> criteria;

    @ElementCollection
    @CollectionTable(name = "run_mapping", joinColumns = @JoinColumn(name = "run_id"))
    private Set<RunMapping> mappings;

    public InferenceRun(Goal goal, TaskKind taskKind, String methodVersion, Instant deadlineAt,
            Set<RunEvidence> evidence, Set<RunCriterion> criteria, Set<RunMapping> mappings) {
        this.ownerId = goal.getOwnerId();
        this.goalId = goal.getId();
        this.goalRevisionId = goal.getCurrentRevision().getId();
        this.taskKind = taskKind;
        this.methodVersion = methodVersion;
        this.state = RunState.PENDING;
        this.deadlineAt = deadlineAt;
        this.evidence = evidence;
        this.criteria = criteria;
        this.mappings = mappings;
    }

    public void succeed() {
        this.state = RunState.SUCCEEDED;
    }

    public void fail(RunReason reason) {
        this.state = RunState.FAILED;
        this.reason = reason;
    }

    public void cancel() {
        this.state = RunState.CANCELED;
        this.reason = RunReason.CANCELED_BY_OWNER;
    }

    public RunState stateAt(Instant now) {
        return hasTimedOutAt(now) ? RunState.FAILED : state;
    }

    public RunReason reasonAt(Instant now) {
        return hasTimedOutAt(now) ? RunReason.TIMED_OUT : reason;
    }

    private boolean hasTimedOutAt(Instant now) {
        return state == RunState.PENDING && !now.isBefore(deadlineAt);
    }
}
