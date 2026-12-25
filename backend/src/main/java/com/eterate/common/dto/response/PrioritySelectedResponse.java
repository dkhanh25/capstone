package com.eterate.common.dto.response;

import java.util.UUID;

public record PrioritySelectedResponse(UUID goalId, PriorityResponse priority, UUID basePlanRevisionId) {
}
