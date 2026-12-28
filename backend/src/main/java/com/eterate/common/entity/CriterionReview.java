package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.ReviewOutcome;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Getter
@Entity
@Immutable
@Table(name = "criterion_review")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CriterionReview extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID criterionVersionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private ReviewOutcome outcome;

    @Column(nullable = false, updatable = false)
    private UUID reviewerId;

    @Column(nullable = false, updatable = false)
    private String reviewerName;

    @Column(nullable = false, updatable = false)
    private String reviewerRole;

    @Column(nullable = false, updatable = false)
    private String note;

    public CriterionReview(CriterionVersion version, Account reviewer, String reviewerRole, ReviewOutcome outcome,
            String note) {
        this.criterionVersionId = version.getId();
        this.reviewerId = reviewer.getId();
        this.reviewerName = reviewer.getDisplayName();
        this.reviewerRole = reviewerRole;
        this.outcome = outcome;
        this.note = note;
    }

    public boolean approves() {
        return outcome == ReviewOutcome.APPROVED;
    }
}
