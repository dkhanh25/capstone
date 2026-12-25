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
public class RunCriterion {

    @Column(nullable = false)
    private UUID criterionId;

    @Column(nullable = false)
    private UUID criterionVersionId;

    public RunCriterion(GoalCriterion pin) {
        this.criterionId = pin.getCriterionId();
        this.criterionVersionId = pin.getCriterionVersionId();
    }
}
