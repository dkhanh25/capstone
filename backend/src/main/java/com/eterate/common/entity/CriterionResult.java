package com.eterate.common.entity;

import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.Currentness;
import com.eterate.common.enums.Support;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "criterion_result")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CriterionResult extends ImmutableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_id", updatable = false)
    private Assessment assessment;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @Column(nullable = false, updatable = false)
    private int position;

    @Column(nullable = false, updatable = false)
    private UUID criterionId;

    @Column(nullable = false, updatable = false)
    private UUID criterionVersionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Support support;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Currentness currentness;

    @Column(nullable = false, updatable = false)
    private String explanation;

    @Column(nullable = false, updatable = false)
    private String limitation;

    @Column(updatable = false)
    private String unresolvedQuestion;

    @OrderBy("position")
    @OneToMany(mappedBy = "criterionResult", cascade = CascadeType.PERSIST)
    private List<ConditionResult> conditions;

    public CriterionResult(RunCriterion criterion, Currentness currentness, String explanation, String limitation,
            String unresolvedQuestion, List<ConditionResult> conditions) {
        this.criterionId = criterion.getCriterionId();
        this.criterionVersionId = criterion.getCriterionVersionId();
        this.support = Support.of(conditions.stream().map(ConditionResult::getFinding).toList());
        this.currentness = currentness;
        this.explanation = explanation;
        this.limitation = limitation;
        this.unresolvedQuestion = unresolvedQuestion;
        this.conditions = conditions;
        for (int i = 0; i < conditions.size(); i++) {
            conditions.get(i).attachTo(this, i);
        }
    }

    void attachTo(Assessment assessment, int position) {
        this.assessment = assessment;
        this.goalId = assessment.getGoalId();
        this.position = position;
    }
}
