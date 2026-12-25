package com.eterate.common.entity;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Getter
@Entity
@Immutable
@Table(name = "evidence_revision")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EvidenceRevision extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID evidenceId;

    @Column(nullable = false, updatable = false)
    private int revisionNo;

    @Column(nullable = false, updatable = false)
    private String title;

    @Column(nullable = false, updatable = false)
    private String text;

    @Column(updatable = false)
    private String contribution;

    @Column(updatable = false)
    private String sourceRef;

    @Column(updatable = false)
    private String referenceUrl;

    @Column(updatable = false)
    private LocalDate observedAt;

    public EvidenceRevision(Evidence evidence, int revisionNo, String title, String text, String contribution,
            String sourceRef, String referenceUrl, LocalDate observedAt) {
        this.ownerId = evidence.getOwnerId();
        this.evidenceId = evidence.getId();
        this.revisionNo = revisionNo;
        this.title = title;
        this.text = text;
        this.contribution = contribution;
        this.sourceRef = sourceRef;
        this.referenceUrl = referenceUrl;
        this.observedAt = observedAt;
    }
}
