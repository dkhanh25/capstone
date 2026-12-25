package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.ReviewTarget;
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
@Table(name = "assessment_dispute")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssessmentDispute extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID assessmentId;

    @Column(nullable = false, updatable = false)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private ReviewTarget reviewTarget;

    public AssessmentDispute(Assessment assessment, String reason, ReviewTarget reviewTarget) {
        this.ownerId = assessment.getOwnerId();
        this.assessmentId = assessment.getId();
        this.reason = reason;
        this.reviewTarget = reviewTarget;
    }
}
