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
@Table(name = "action_revision")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ActionRevision extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID actionId;

    @Column(nullable = false, updatable = false)
    private int revisionNo;

    @Column(nullable = false, updatable = false)
    private String task;

    @Column(nullable = false, updatable = false)
    private String expectedOutput;

    @Column(nullable = false, updatable = false)
    private String completionCondition;

    @Column(updatable = false)
    private Integer estimatedMinutes;

    @Column(updatable = false)
    private UUID suggestionVersionId;

    public ActionRevision(Action action, int revisionNo, String task, String expectedOutput,
            String completionCondition, Integer estimatedMinutes, UUID suggestionVersionId) {
        this.ownerId = action.getOwnerId();
        this.actionId = action.getId();
        this.revisionNo = revisionNo;
        this.task = task;
        this.expectedOutput = expectedOutput;
        this.completionCondition = completionCondition;
        this.estimatedMinutes = estimatedMinutes;
        this.suggestionVersionId = suggestionVersionId;
    }
}
