package com.eterate.common.entity;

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
@Table(name = "action_result")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ActionResult extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID actionId;

    @Column(nullable = false, updatable = false)
    private UUID actionRevisionId;

    @Column(updatable = false)
    private String note;

    @Column(updatable = false)
    private UUID evidenceId;

    @Column(updatable = false)
    private UUID evidenceRevisionId;

    public ActionResult(Action action, String note, EvidenceRevision evidence) {
        this.ownerId = action.getOwnerId();
        this.actionId = action.getId();
        this.actionRevisionId = action.getCurrentRevision().getId();
        this.note = note;
        this.evidenceId = evidence == null ? null : evidence.getEvidenceId();
        this.evidenceRevisionId = evidence == null ? null : evidence.getId();
    }
}
