package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReviewObservation {

    NOT_STARTED("not_started"),
    IN_PROGRESS("in_progress"),
    BLOCKED("blocked"),
    PAUSED("paused"),
    SKIPPED("skipped"),
    COMPLETED("completed");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
