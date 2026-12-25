package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.GoalState;

public record GoalSummaryResponse(UUID id, UUID revisionId, GoalState state, String title,
        Integer minutesPerSession, long evidenceCount, Instant updatedAt) {
}
