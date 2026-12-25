package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.CriterionRole;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GoalCriterion {

    @Column(nullable = false)
    private UUID criterionId;

    @Column(nullable = false)
    private UUID criterionVersionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CriterionRole role;
}
