package com.eterate.common.dto.response;

import java.util.UUID;

public record MappingProposalResponse(UUID proposalId, AssociationResponse original, String reason,
        MappingDecisionResponse latestDecision) {
}
