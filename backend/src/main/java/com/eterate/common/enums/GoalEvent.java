package com.eterate.common.enums;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GoalEvent {

    PAUSE("pause", Set.of(GoalState.ACTIVE), GoalState.PAUSED),
    RESUME("resume", Set.of(GoalState.PAUSED), GoalState.ACTIVE),
    CLOSE("close", Set.of(GoalState.ACTIVE, GoalState.PAUSED), GoalState.CLOSED),
    REOPEN("reopen", Set.of(GoalState.CLOSED), GoalState.ACTIVE);

    @JsonValue
    @EnumeratedValue
    private final String value;
    private final Set<GoalState> sources;
    private final GoalState target;

    public boolean isAllowedFrom(GoalState state) {
        return sources.contains(state);
    }
}
