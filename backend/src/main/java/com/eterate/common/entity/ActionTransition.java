package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.ActionEvent;
import com.eterate.common.enums.ActionState;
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
@Table(name = "action_transition")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ActionTransition extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID actionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private ActionEvent event;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private ActionState fromState;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private ActionState toState;

    @Column(updatable = false)
    private String reason;

    @Column(updatable = false)
    private UUID resultId;

    public ActionTransition(Action action, ActionEvent event, ActionState fromState, String reason, UUID resultId) {
        this.ownerId = action.getOwnerId();
        this.actionId = action.getId();
        this.event = event;
        this.fromState = fromState;
        this.toState = action.getState();
        this.reason = reason;
        this.resultId = resultId;
    }
}
