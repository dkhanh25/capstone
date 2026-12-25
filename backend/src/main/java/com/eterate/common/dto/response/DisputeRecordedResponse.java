package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

public record DisputeRecordedResponse(UUID id, UUID assessmentId, String reason, Instant createdAt,
        ReviewDestinationResponse review) {
}
