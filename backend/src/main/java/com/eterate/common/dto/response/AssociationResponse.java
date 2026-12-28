package com.eterate.common.dto.response;

import java.util.UUID;

public record AssociationResponse(UUID criterionVersionId, String conditionRef, UUID evidenceRevisionId, int start,
        int end, String excerpt) {
}
