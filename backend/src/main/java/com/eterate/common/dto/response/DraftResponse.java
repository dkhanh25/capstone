package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.DraftKind;

public record DraftResponse(UUID draftId, DraftKind kind, UUID actionId, String text, Instant updatedAt) {
}
