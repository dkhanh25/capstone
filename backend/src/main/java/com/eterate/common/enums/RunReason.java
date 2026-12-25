package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RunReason {

    TIMED_OUT("timed_out"),
    INVALID_OUTPUT("invalid_output"),
    PROVIDER_REFUSAL("provider_refusal"),
    PROVIDER_ERROR("provider_error"),
    BUDGET_EXHAUSTED("budget_exhausted"),
    CANCELED_BY_OWNER("canceled_by_owner");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
