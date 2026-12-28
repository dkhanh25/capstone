package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.MappingChoice;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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
@Table(name = "mapping_decision")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MappingDecision extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID proposalId;

    @Column(nullable = false, updatable = false)
    private UUID runId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private MappingChoice choice;

    @Column(updatable = false)
    private String reason;

    @Embedded
    private Association association;

    public MappingDecision(MappingProposal proposal, MappingChoice choice, String reason, Association association) {
        this.ownerId = proposal.getOwnerId();
        this.proposalId = proposal.getId();
        this.runId = proposal.getRunId();
        this.choice = choice;
        this.reason = reason;
        this.association = association;
    }
}
