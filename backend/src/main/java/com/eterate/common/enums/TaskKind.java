package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TaskKind {

    ASSESSMENT("assessment"),
    MAPPING("mapping"),
    PLAN("plan");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
