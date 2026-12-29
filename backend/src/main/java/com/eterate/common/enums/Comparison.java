package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Comparison {

    NOT_APPLICABLE("not_applicable"),
    COMPARABLE("comparable"),
    CRITERION_CHANGED("criterion_changed"),
    METHOD_CHANGED("method_changed"),
    SCOPE_CHANGED("scope_changed");

    @JsonValue
    private final String value;
}
