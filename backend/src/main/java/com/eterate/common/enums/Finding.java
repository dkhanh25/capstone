package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Finding {

    SUPPORTED("supported", 1),
    MISSING("missing", 0),
    CONFLICTING("conflicting", 2),
    UNMET("unmet", 1);

    @JsonValue
    @EnumeratedValue
    private final String value;
    private final int minCitations;
}
