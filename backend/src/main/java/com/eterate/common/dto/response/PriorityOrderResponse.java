package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

public record PriorityOrderResponse(UUID goalId, List<RankedPriorityResponse> items, UUID basePlanRevisionId) {
}
