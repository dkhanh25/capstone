package com.eterate.common.dto.response;

import java.util.UUID;

public record CitationResponse(UUID evidenceRevisionId, int start, int end, String excerpt, String mappingStatus,
        Void mappingDecisionId) {
}
