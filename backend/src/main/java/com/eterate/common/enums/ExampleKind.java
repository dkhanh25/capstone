package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ExampleKind {

    SUFFICIENT("sufficient"),
    MISSING("missing"),
    CONFLICTING("conflicting");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
