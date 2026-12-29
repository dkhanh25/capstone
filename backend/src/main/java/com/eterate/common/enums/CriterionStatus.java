package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CriterionStatus {

    DRAFT("draft"),
    PUBLISHED("published"),
    RETIRED("retired"),
    PERSONAL("personal");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
