package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.ActionState;

public record ActionResponse(UUID id, String etag, UUID revisionId, int revisionNo, int position, ActionState state,
        Void stateReason, StepResponse step, PriorityResponse sourcePriority, Void latestResult, Instant updatedAt) {
}
