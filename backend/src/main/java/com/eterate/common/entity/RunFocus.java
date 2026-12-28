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
@Table(name = "run_focus")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RunFocus extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @Column(nullable = false, updatable = false)
    private UUID runId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "priority_id", updatable = false)
    private PrioritySelection priority;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_id", updatable = false)
    private Action action;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_revision_id", updatable = false)
    private ActionRevision actionRevision;

    @Column(nullable = false, updatable = false)
    private int minutes;

    public RunFocus(InferenceRun run, PrioritySelection priority, int minutes) {
        this(run, minutes);
        this.priority = priority;
    }

    public RunFocus(InferenceRun run, Action action, int minutes) {
        this(run, minutes);
        this.action = action;
        this.actionRevision = action.getCurrentRevision();
    }

    private RunFocus(InferenceRun run, int minutes) {
        this.ownerId = run.getOwnerId();
        this.goalId = run.getGoalId();
        this.runId = run.getId();
        this.minutes = minutes;
    }

    public PrioritySelection getSourcePriority() {
        return action == null ? priority : action.getSourcePriority();
    }
}
