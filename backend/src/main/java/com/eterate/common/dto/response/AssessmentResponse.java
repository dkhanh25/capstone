package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AssessmentResponse(UUID assessmentId, UUID runId, UUID goalRevisionId, Instant createdAt,
        String methodVersion, String modelOrigin, List<UUID> evidenceRevisionIds, List<UUID> mappingDecisionIds,
        List<CriterionResultResponse> criteria) {
}
