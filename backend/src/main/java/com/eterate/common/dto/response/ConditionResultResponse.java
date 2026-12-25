package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.Finding;

public record ConditionResultResponse(String conditionRef, Finding finding, String reason,
        List<CitationResponse> citations, UUID gapId) {
}
