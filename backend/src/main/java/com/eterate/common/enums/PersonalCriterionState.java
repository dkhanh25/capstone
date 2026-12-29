package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PersonalCriterionState {

    ACTIVE("active"),
    ARCHIVED("archived");

    @JsonValue
    private final String value;
}
