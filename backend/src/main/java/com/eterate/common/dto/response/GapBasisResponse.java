package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

public record GapBasisResponse(UUID gapId, UUID assessmentId, UUID criterionVersionId, String conditionRef,
        List<UUID> evidenceRevisionIds) {
}
