package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CriterionScope {

    SHARED("shared"),
    PERSONAL("personal");

    @JsonValue
    private final String value;
}
