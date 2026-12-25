package com.eterate.common.entity;

import java.util.Set;
import java.util.UUID;

import com.eterate.common.enums.SourceKind;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "evidence")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Evidence extends BaseEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private SourceKind sourceKind;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_revision_id")
    private EvidenceRevision currentRevision;

    @ElementCollection
    @CollectionTable(name = "goal_evidence", joinColumns = @JoinColumn(name = "evidence_id"))
    private Set<GoalLink> goalLinks;

    public Evidence(UUID ownerId, UUID goalId, SourceKind sourceKind) {
        this.ownerId = ownerId;
        this.sourceKind = sourceKind;
        this.goalLinks = Set.of(new GoalLink(ownerId, goalId));
    }

    public void moveTo(EvidenceRevision revision) {
        this.currentRevision = revision;
    }
}
