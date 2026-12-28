package com.eterate.common.dto.response;

import java.util.UUID;

public record ActionSplitResponse(UUID goalId, UUID planRevisionId, ActionResponse first, ActionResponse second) {
}
