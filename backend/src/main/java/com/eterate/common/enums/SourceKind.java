package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SourceKind {

    PROJECT("project"),
    COURSEWORK("coursework"),
    PRACTICE("practice"),
    NOTE("note"),
    TASK_RESPONSE("task_response"),
    REFLECTION("reflection"),
    REPORTED_OPINION("reported_opinion");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
