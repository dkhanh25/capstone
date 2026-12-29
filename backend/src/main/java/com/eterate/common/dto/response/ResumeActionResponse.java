package com.eterate.common.dto.response;

import java.util.UUID;

import com.eterate.common.enums.ActionState;

public record ResumeActionResponse(UUID actionId, UUID revisionId, ActionState state, String task) {
}
