package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

public record AssessmentGapsResponse(UUID assessmentId, UUID goalId, UUID currentPriorityId, UUID currentPlanRevisionId,
        List<GapResponse> items) {
}
