package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.Currentness;
import com.eterate.common.enums.SuggestionKind;

public record SuggestionResponse(UUID id, UUID versionId, int versionNo, UUID runId, Currentness currentness,
        GapBasisResponse basis, UUID actionId, SuggestionKind kind, StepResponse step, String reason,
        List<SuggestionSourceResponse> sources, FeedbackResponse latestFeedback, UUID savedActionId,
        Instant createdAt) {
}
