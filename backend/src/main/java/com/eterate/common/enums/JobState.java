package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum JobState {

    READY("ready"),
    CLAIMED("claimed"),
    DONE("done"),
    DEAD("dead");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
