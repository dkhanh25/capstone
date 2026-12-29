package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.DraftKind;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "work_draft")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkDraft extends BaseEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private DraftKind kind;

    private UUID actionId;

    @Column(nullable = false)
    private String text;

    public WorkDraft(UUID ownerId, UUID goalId, DraftKind kind) {
        this.ownerId = ownerId;
        this.goalId = goalId;
        this.kind = kind;
    }

    public void write(UUID actionId, String text) {
        this.actionId = actionId;
        this.text = text;
    }
}
