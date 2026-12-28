package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.ActionEvent;
import com.eterate.common.enums.ActionState;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "action")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Action extends BaseEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionState state;

    private String stateReason;

    @Enumerated(EnumType.STRING)
    private ActionState pausedFrom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_revision_id")
    private ActionRevision currentRevision;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_priority_id", updatable = false)
    private PrioritySelection sourcePriority;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "latest_result_id")
    private ActionResult latestResult;

    public Action(UUID ownerId, UUID goalId, PrioritySelection sourcePriority) {
        this.ownerId = ownerId;
        this.goalId = goalId;
        this.state = ActionState.PLANNED;
        this.sourcePriority = sourcePriority;
    }

    public void moveTo(ActionRevision revision) {
        this.currentRevision = revision;
    }

    public void record(ActionResult result) {
        this.latestResult = result;
    }

    public void apply(ActionEvent event, String reason) {
        switch (event) {
            case PAUSE -> {
                pausedFrom = state;
                state = ActionState.PAUSED;
            }
            case RESUME -> {
                state = pausedFrom;
                pausedFrom = null;
            }
            case START, CONTINUE -> changeState(ActionState.IN_PROGRESS, null);
            case BLOCK -> changeState(ActionState.BLOCKED, reason);
            case COMPLETE -> changeState(ActionState.COMPLETED, null);
            case SKIP -> changeState(ActionState.SKIPPED, reason);
            case REOPEN -> changeState(ActionState.PLANNED, null);
        }
    }

    private void changeState(ActionState target, String reason) {
        this.state = target;
        this.stateReason = reason;
    }
}
