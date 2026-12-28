package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FeedbackRating {

    USEFUL("useful"),
    NOT_USEFUL("not_useful"),
    WITHDRAWN("withdrawn");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
