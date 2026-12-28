package com.eterate.common.dto.response;

import java.util.UUID;

import com.eterate.common.enums.MappingStatus;

public record CitationResponse(UUID evidenceRevisionId, int start, int end, String excerpt,
        MappingStatus mappingStatus, UUID mappingDecisionId) {
}
