package com.eterate.common.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "goal_workspace")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GoalWorkspace {

    @Id
    private UUID goalId;

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_plan_revision_id")
    private PlanRevision currentPlan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_priority_id")
    private PrioritySelection currentPriority;

    public UUID getCurrentPlanId() {
        return currentPlan == null ? null : currentPlan.getId();
    }

    public UUID getCurrentPriorityId() {
        return currentPriority == null ? null : currentPriority.getId();
    }

    public PlanRevision planWith(Action action) {
        return currentPlan == null ? new PlanRevision(action) : currentPlan.append(action);
    }

    public void moveTo(PlanRevision plan) {
        this.currentPlan = plan;
    }

    public void focusOn(PrioritySelection priority) {
        this.currentPriority = priority;
    }
}
