package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

public record SuggestionListResponse(UUID goalId, List<SuggestionResponse> items, String nextCursor) {
}
