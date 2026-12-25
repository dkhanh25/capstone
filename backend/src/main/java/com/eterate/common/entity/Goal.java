package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.GoalState;
import jakarta.persistence.Column;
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
@Table(name = "goal")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Goal extends BaseEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GoalState state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_revision_id")
    private GoalRevision currentRevision;

    public Goal(UUID ownerId) {
        this.ownerId = ownerId;
        this.state = GoalState.ACTIVE;
    }

    public void moveTo(GoalRevision revision) {
        this.currentRevision = revision;
    }

    public void changeState(GoalState state) {
        this.state = state;
    }
}
