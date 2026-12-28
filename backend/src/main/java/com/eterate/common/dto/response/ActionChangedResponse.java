package com.eterate.common.dto.response;

import java.util.UUID;

public record ActionChangedResponse(UUID goalId, UUID planRevisionId, ActionResponse action) {
}
