package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.NextChoice;
import com.eterate.common.enums.ReviewObservation;

public record ReviewResponse(UUID id, UUID goalId, UUID planRevisionId, Instant createdAt, UUID actionId,
        List<UUID> resultIds, ReviewObservation observation, String reflection, String obstacles,
        UUID evidenceRevisionId, NextChoice nextChoice, String nextReason) {
}
