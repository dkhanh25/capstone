package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SourceClaim {

    SOURCE_BACKED("source_backed"),
    LOCAL_ADAPTATION("local_adaptation");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
