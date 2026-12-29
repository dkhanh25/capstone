package com.eterate.common.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.ListIndexBase;

@Getter
@Entity
@Immutable
@Table(name = "plan_revision")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlanRevision extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @Column(nullable = false, updatable = false)
    private int revisionNo;

    @Column(updatable = false)
    private UUID reviewId;

    @ElementCollection
    @ListIndexBase(1)
    @OrderColumn(name = "position")
    @CollectionTable(name = "plan_action", joinColumns = @JoinColumn(name = "plan_revision_id"))
    private List<PlanAction> actions;

    public PlanRevision(Action firstAction) {
        this(firstAction.getOwnerId(), firstAction.getGoalId(), 1, List.of(new PlanAction(firstAction)));
    }

    private PlanRevision(UUID ownerId, UUID goalId, int revisionNo, List<PlanAction> actions) {
        this.ownerId = ownerId;
        this.goalId = goalId;
        this.revisionNo = revisionNo;
        this.actions = actions;
    }

    public PlanRevision append(Action action) {
        List<PlanAction> extended = new ArrayList<>(actions);
        extended.add(new PlanAction(action));
        return next(extended);
    }

    public PlanRevision revise(Action action) {
        List<PlanAction> revised = new ArrayList<>(actions);
        revised.replaceAll(entry -> entry.getActionId().equals(action.getId()) ? new PlanAction(action) : entry);
        return next(revised);
    }

    public PlanRevision split(Action first, Action second) {
        List<PlanAction> extended = new ArrayList<>(actions);
        int position = getActionIds().indexOf(first.getId());
        extended.set(position, new PlanAction(first));
        extended.add(position + 1, new PlanAction(second));
        return next(extended);
    }

    public PlanRevision reorder(List<UUID> actionIds) {
        return next(actions.stream()
                .sorted(Comparator.comparingInt(entry -> actionIds.indexOf(entry.getActionId()))).toList());
    }

    PlanRevision becauseOf(UUID reviewId) {
        this.reviewId = reviewId;
        return this;
    }

    public List<UUID> getActionIds() {
        return actions.stream().map(PlanAction::getActionId).toList();
    }

    private PlanRevision next(List<PlanAction> nextActions) {
        return new PlanRevision(ownerId, goalId, revisionNo + 1, nextActions);
    }
}
