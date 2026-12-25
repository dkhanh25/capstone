package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RunState {

    PENDING("pending"),
    SUCCEEDED("succeeded"),
    FAILED("failed"),
    CANCELED("canceled");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
