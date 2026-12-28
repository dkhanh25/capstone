package com.eterate.common.entity;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.eterate.common.enums.MappingChoice;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "mapping_proposal")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MappingProposal extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mapping_id", updatable = false)
    private EvidenceMapping mapping;

    @Column(nullable = false, updatable = false)
    private UUID runId;

    @Embedded
    private Association original;

    @Column(nullable = false, updatable = false)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "latest_decision_id")
    private MappingDecision latestDecision;

    public MappingProposal(EvidenceMapping mapping, Association original, String reason) {
        this.ownerId = mapping.getOwnerId();
        this.mapping = mapping;
        this.runId = mapping.getRun().getId();
        this.original = original;
        this.reason = reason;
    }

    public UUID getLatestDecisionId() {
        return latestDecision == null ? null : latestDecision.getId();
    }

    public Set<UUID> getCriterionVersionIds() {
        return Stream.of(original, latestDecision == null ? null : latestDecision.getAssociation())
                .filter(Objects::nonNull).map(Association::getCriterionVersionId).collect(Collectors.toSet());
    }

    public boolean differsFrom(UUID pinnedDecisionId) {
        boolean onlyConfirmed = pinnedDecisionId == null && latestDecision != null
                && latestDecision.getChoice() == MappingChoice.CONFIRM;
        return !onlyConfirmed && !Objects.equals(getLatestDecisionId(), pinnedDecisionId);
    }

    public void decide(MappingDecision decision) {
        this.latestDecision = decision;
    }
}
