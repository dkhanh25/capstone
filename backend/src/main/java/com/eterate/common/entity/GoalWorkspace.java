package com.eterate.common.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.NextChoice;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ListIndexBase;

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

    private UUID revisingReviewId;

    @ManyToMany
    @ListIndexBase(1)
    @OrderColumn(name = "position")
    @JoinTable(name = "goal_next_priority", joinColumns = @JoinColumn(name = "goal_id"),
            inverseJoinColumns = @JoinColumn(name = "priority_id"))
    private List<PrioritySelection> nextPriorities;

    public UUID getCurrentPlanId() {
        return currentPlan == null ? null : currentPlan.getId();
    }

    public UUID getCurrentPriorityId() {
        return currentPriority == null ? null : currentPriority.getId();
    }

    public PlanRevision planWith(Action action) {
        return explain(currentPlan == null ? new PlanRevision(action) : currentPlan.append(action));
    }

    public PlanRevision explain(PlanRevision next) {
        return next.becauseOf(revisingReviewId);
    }

    public void follow(GoalReview review) {
        this.revisingReviewId = review.getNextChoice() == NextChoice.REVISE_PLAN ? review.getId() : null;
    }

    public void moveTo(PlanRevision plan) {
        this.currentPlan = plan;
    }

    public void focusOn(PrioritySelection priority) {
        List<PrioritySelection> order = new ArrayList<>(List.of(priority));
        getPriorities().stream()
                .filter(other -> other.isCurrent() && !other.getGap().equals(priority.getGap()))
                .forEach(order::add);
        rank(order);
    }

    public void rank(List<PrioritySelection> order) {
        this.currentPriority = order.getFirst();
        this.nextPriorities = new ArrayList<>(order.subList(1, order.size()));
    }

    public List<PrioritySelection> getPriorities() {
        if (currentPriority == null) {
            return List.of();
        }
        List<PrioritySelection> order = new ArrayList<>(List.of(currentPriority));
        order.addAll(nextPriorities);
        return order;
    }
}
