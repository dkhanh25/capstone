package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.GoalState;

public record GoalResponse(UUID id, UUID revisionId, int revisionNo, GoalState state, String title,
        String skillContext, Integer minutesPerSession, List<GoalCriterionResponse> criteria, Instant createdAt,
        Instant updatedAt) {
}
