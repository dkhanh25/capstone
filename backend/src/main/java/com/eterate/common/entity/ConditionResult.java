package com.eterate.common.entity;

import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.Finding;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Getter
@Entity
@Immutable
@Table(name = "condition_result")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ConditionResult extends ImmutableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "criterion_result_id", updatable = false)
    private CriterionResult criterionResult;

    @Column(nullable = false, updatable = false)
    private int position;

    @Column(nullable = false, updatable = false)
    private String conditionRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Finding finding;

    @Column(nullable = false, updatable = false)
    private String reason;

    @ElementCollection
    @OrderColumn(name = "position")
    @CollectionTable(name = "condition_citation", joinColumns = @JoinColumn(name = "condition_result_id"))
    private List<Citation> citations;

    public ConditionResult(String conditionRef, Finding finding, String reason, List<Citation> citations) {
        this.conditionRef = conditionRef;
        this.finding = finding;
        this.reason = reason;
        this.citations = citations;
    }

    public UUID getGapId() {
        return finding == Finding.SUPPORTED ? null : getId();
    }

    void attachTo(CriterionResult criterionResult, int position) {
        this.criterionResult = criterionResult;
        this.position = position;
    }
}
