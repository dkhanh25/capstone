package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.Currentness;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "suggestion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Suggestion extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "condition_result_id", updatable = false)
    private ConditionResult gap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "action_id", updatable = false)
    private Action action;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "latest_version_id")
    private SuggestionVersion latestVersion;

    public Suggestion(RunFocus focus) {
        this.ownerId = focus.getOwnerId();
        this.goalId = focus.getGoalId();
        this.gap = focus.getPriority() == null ? null : focus.getPriority().getGap();
        this.action = focus.getAction();
    }

    public UUID getActionId() {
        return action == null ? null : action.getId();
    }

    public Currentness getCurrentness() {
        return isCurrent() ? Currentness.CURRENT : Currentness.STALE;
    }

    public void moveTo(SuggestionVersion version) {
        this.latestVersion = version;
    }

    private boolean isCurrent() {
        if (action == null) {
            return gap.getCriterionResult().getCurrentness() == Currentness.CURRENT;
        }
        return !action.getState().isFinished()
                && action.getCurrentRevision().getId().equals(latestVersion.getBaseRevisionId());
    }
}
