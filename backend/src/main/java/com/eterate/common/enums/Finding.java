package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Finding {

    SUPPORTED("supported"),
    MISSING("missing"),
    CONFLICTING("conflicting"),
    UNMET("unmet");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
