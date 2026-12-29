package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DeliveryState {

    PENDING("pending"),
    SUBMITTED("submitted"),
    FAILED("failed"),
    UNKNOWN("unknown"),
    SUPPRESSED("suppressed");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
