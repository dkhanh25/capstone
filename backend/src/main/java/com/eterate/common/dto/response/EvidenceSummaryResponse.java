package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.SourceKind;

public record EvidenceSummaryResponse(UUID id, SourceKind sourceKind, String etag, UUID revisionId, int revisionNo,
        String title, boolean inUse, Instant updatedAt) {
}
