package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ActionState {

    PLANNED("planned"),
    IN_PROGRESS("in_progress"),
    BLOCKED("blocked"),
    PAUSED("paused"),
    COMPLETED("completed"),
    SKIPPED("skipped");

    @JsonValue
    @EnumeratedValue
    private final String value;

    public boolean isFinished() {
        return this == COMPLETED || this == SKIPPED;
    }

    public boolean isActive() {
        return this == PLANNED || this == IN_PROGRESS || this == BLOCKED;
    }
}
