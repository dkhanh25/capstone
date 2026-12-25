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
public class RunEvidence {

    @Column(nullable = false)
    private UUID ownerId;

    @Column(nullable = false)
    private UUID evidenceId;

    @Column(nullable = false)
    private UUID evidenceRevisionId;

    public RunEvidence(Evidence evidence) {
        this.ownerId = evidence.getOwnerId();
        this.evidenceId = evidence.getId();
        this.evidenceRevisionId = evidence.getCurrentRevision().getId();
    }
}
