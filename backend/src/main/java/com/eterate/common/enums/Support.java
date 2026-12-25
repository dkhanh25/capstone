package com.eterate.common.enums;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Support {

    SUPPORTED("supported"),
    PARTIAL("partial"),
    INSUFFICIENT("insufficient"),
    CONFLICTING("conflicting");

    @JsonValue
    @EnumeratedValue
    private final String value;

    public static Support of(List<Finding> findings) {
        if (findings.contains(Finding.CONFLICTING)) {
            return CONFLICTING;
        }
        if (!findings.contains(Finding.SUPPORTED)) {
            return INSUFFICIENT;
        }
        return findings.stream().allMatch(finding -> finding == Finding.SUPPORTED) ? SUPPORTED : PARTIAL;
    }
}
