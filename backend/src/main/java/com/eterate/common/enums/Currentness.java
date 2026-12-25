package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Currentness {

    CURRENT("current"),
    STALE("stale"),
    HISTORICAL("historical");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
