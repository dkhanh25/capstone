package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.ReviewTarget;

public record ReviewDestinationResponse(ReviewTarget target, UUID goalId, UUID goalRevisionId,
        List<UUID> criterionVersionIds, List<UUID> evidenceRevisionIds, List<UUID> mappingProposalIds,
        List<UUID> mappingDecisionIds) {
}
