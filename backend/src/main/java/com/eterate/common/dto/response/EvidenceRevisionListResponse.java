package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.SourceKind;

public record EvidenceRevisionListResponse(UUID id, SourceKind sourceKind, String etag, UUID currentRevisionId,
        List<EvidenceRevisionResponse> items, String nextCursor) {
}
