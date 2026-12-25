package com.eterate.common.dto.response;

import java.util.UUID;

import com.eterate.common.enums.ActionState;

public record StepAppendedResponse(UUID goalId, UUID previousPlanRevisionId, UUID planRevisionId, UUID actionId,
        ActionState state, PriorityResponse sourcePriority, StepResponse step) {
}
