package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

public record ActionListResponse(UUID goalId, UUID planRevisionId, List<ActionResponse> items, String nextCursor) {
}
