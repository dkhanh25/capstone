package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Role {

    LEARNER("learner"),
    OPERATOR("operator");

    @JsonValue
    private final String value;
}
