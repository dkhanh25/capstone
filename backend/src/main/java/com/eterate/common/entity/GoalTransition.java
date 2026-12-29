package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.GoalEvent;
import jakarta.persistence.Column;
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
@Table(name = "goal_transition")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GoalTransition extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID goalId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private GoalEvent event;

    public GoalTransition(Goal goal, GoalEvent event) {
        this.ownerId = goal.getOwnerId();
        this.goalId = goal.getId();
        this.event = event;
    }
}
