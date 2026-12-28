package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

public record PlanOrderResponse(UUID goalId, UUID planRevisionId, List<UUID> actionIds) {
}
