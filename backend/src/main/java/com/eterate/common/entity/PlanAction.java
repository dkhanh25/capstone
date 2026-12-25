package com.eterate.common.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlanAction {

    @Column(nullable = false)
    private UUID goalId;

    @Column(nullable = false)
    private UUID actionId;

    @Column(nullable = false)
    private UUID actionRevisionId;

    public PlanAction(Action action) {
        this.goalId = action.getGoalId();
        this.actionId = action.getId();
        this.actionRevisionId = action.getCurrentRevision().getId();
    }
}
