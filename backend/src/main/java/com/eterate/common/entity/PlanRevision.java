package com.eterate.common.entity;

import java.util.ArrayList;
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

    @ElementCollection
    @ListIndexBase(1)
    @OrderColumn(name = "position")
    @CollectionTable(name = "plan_action", joinColumns = @JoinColumn(name = "plan_revision_id"))
    private List<PlanAction> actions;

    public PlanRevision(Action firstAction) {
        this(firstAction, 1, List.of(new PlanAction(firstAction)));
    }

    private PlanRevision(Action action, int revisionNo, List<PlanAction> actions) {
        this.ownerId = action.getOwnerId();
        this.goalId = action.getGoalId();
        this.revisionNo = revisionNo;
        this.actions = actions;
    }

    public PlanRevision append(Action action) {
        List<PlanAction> extended = new ArrayList<>(actions);
        extended.add(new PlanAction(action));
        return new PlanRevision(action, revisionNo + 1, extended);
    }
}
