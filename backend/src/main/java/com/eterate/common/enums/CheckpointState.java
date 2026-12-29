package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CheckpointState {

    DUE("due"),
    UPCOMING("upcoming");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
