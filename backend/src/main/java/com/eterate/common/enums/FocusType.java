package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FocusType {

    PRIORITY("priority"),
    ACTION("action");

    @JsonValue
    private final String value;
}
