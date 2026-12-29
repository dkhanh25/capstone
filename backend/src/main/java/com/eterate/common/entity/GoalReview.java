package com.eterate.common.entity;

import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.request.CreateReviewRequest;
import com.eterate.common.enums.NextChoice;
import com.eterate.common.enums.ReviewObservation;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Getter
@Entity
@Immutable
@Table(name = "goal_review")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GoalReview extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @Column(updatable = false)
    private UUID planRevisionId;

    @Column(updatable = false)
    private UUID actionId;

    @ElementCollection
    @Column(name = "result_id")
    @CollectionTable(name = "goal_review_result", joinColumns = @JoinColumn(name = "goal_review_id"))
    private Set<UUID> resultIds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private ReviewObservation observation;

    @Column(updatable = false)
    private String reflection;

    @Column(updatable = false)
    private String obstacles;

    @Column(updatable = false)
    private UUID evidenceId;

    @Column(updatable = false)
    private UUID evidenceRevisionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private NextChoice nextChoice;

    @Column(updatable = false)
    private String nextReason;

    public GoalReview(GoalWorkspace workspace, CreateReviewRequest content, EvidenceRevision evidence) {
        this.ownerId = workspace.getOwnerId();
        this.goalId = workspace.getGoalId();
        this.planRevisionId = workspace.getCurrentPlanId();
        this.actionId = content.actionId();
        this.resultIds = Set.copyOf(content.resultIds());
        this.observation = content.observation();
        this.reflection = content.reflection();
        this.obstacles = content.obstacles();
        this.evidenceId = evidence == null ? null : evidence.getEvidenceId();
        this.evidenceRevisionId = evidence == null ? null : evidence.getId();
        this.nextChoice = content.nextChoice();
        this.nextReason = content.nextReason();
    }
}
