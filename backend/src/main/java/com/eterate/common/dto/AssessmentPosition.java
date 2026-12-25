package com.eterate.common.dto;

import java.time.Instant;
import java.util.UUID;

public record AssessmentPosition(UUID goalId, Instant createdAt, UUID id) {

    public static AssessmentPosition start(UUID goalId) {
        return new AssessmentPosition(goalId, UpdatedAtPosition.START.updatedAt(), UpdatedAtPosition.START.id());
    }
}
