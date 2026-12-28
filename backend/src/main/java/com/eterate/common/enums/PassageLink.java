package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PassageLink {

    DIRECT("direct"),
    TOPIC_ONLY("topic_only");

    @JsonValue
    private final String value;
}
