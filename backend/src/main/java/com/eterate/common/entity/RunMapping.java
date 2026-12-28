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
public class RunMapping {

    @Column(nullable = false)
    private UUID ownerId;

    @Column(nullable = false)
    private UUID proposalId;

    private UUID decisionId;

    public RunMapping(MappingProposal proposal) {
        this.ownerId = proposal.getOwnerId();
        this.proposalId = proposal.getId();
        this.decisionId = proposal.getLatestDecisionId();
    }
}
