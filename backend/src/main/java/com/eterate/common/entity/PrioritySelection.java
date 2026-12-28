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
import org.hibernate.annotations.Immutable;

@Getter
@Entity
@Immutable
@Table(name = "priority_selection")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PrioritySelection extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "condition_result_id", updatable = false)
    private ConditionResult gap;

    @Column(nullable = false, updatable = false)
    private String reason;

    public PrioritySelection(UUID ownerId, ConditionResult gap, String reason) {
        this.ownerId = ownerId;
        this.goalId = gap.getCriterionResult().getGoalId();
        this.gap = gap;
        this.reason = reason;
    }

    public boolean isCurrent() {
        return gap.getCriterionResult().getCurrentness() == Currentness.CURRENT;
    }
}
