package com.eterate.common.enums;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ActionEvent {

    START("start", Set.of(ActionState.PLANNED)),
    BLOCK("block", Set.of(ActionState.IN_PROGRESS)),
    CONTINUE("continue", Set.of(ActionState.BLOCKED)),
    PAUSE("pause", Set.of(ActionState.PLANNED, ActionState.IN_PROGRESS, ActionState.BLOCKED)),
    RESUME("resume", Set.of(ActionState.PAUSED)),
    COMPLETE("complete", Set.of(ActionState.PLANNED, ActionState.IN_PROGRESS)),
    SKIP("skip", Set.of(ActionState.PLANNED)),
    REOPEN("reopen", Set.of(ActionState.COMPLETED, ActionState.SKIPPED));

    @JsonValue
    @EnumeratedValue
    private final String value;
    private final Set<ActionState> sources;

    public boolean isAllowedFrom(ActionState state) {
        return sources.contains(state);
    }

    public boolean takesReason() {
        return this == BLOCK || this == SKIP;
    }
}
