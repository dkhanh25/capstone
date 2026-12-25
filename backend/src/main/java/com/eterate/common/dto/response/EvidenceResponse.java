package com.eterate.common.dto.response;

import java.util.UUID;

import com.eterate.common.enums.SourceKind;

public record EvidenceResponse(UUID id, SourceKind sourceKind, String etag, EvidenceRevisionResponse current) {
}
