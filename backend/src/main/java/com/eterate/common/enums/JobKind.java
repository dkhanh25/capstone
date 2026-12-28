package com.eterate.common.enums;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum JobKind {

    ASSESSMENT("assessment"),
    MAPPING("mapping"),
    PLAN("plan");

    public static final Set<JobKind> INFERENCE = Set.of(ASSESSMENT, MAPPING, PLAN);

    @JsonValue
    @EnumeratedValue
    private final String value;

    public static JobKind of(TaskKind task) {
        return switch (task) {
            case ASSESSMENT -> ASSESSMENT;
            case MAPPING -> MAPPING;
            case PLAN -> PLAN;
        };
    }
}
