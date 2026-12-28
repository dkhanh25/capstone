package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ActionResultResponse(UUID id, UUID actionRevisionId, String note, UUID evidenceRevisionId,
        Instant recordedAt) {
}
