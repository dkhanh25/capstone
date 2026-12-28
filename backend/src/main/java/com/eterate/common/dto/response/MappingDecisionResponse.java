package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.MappingChoice;

public record MappingDecisionResponse(UUID decisionId, UUID proposalId, MappingChoice choice, String reason,
        AssociationResponse association, Instant createdAt) {
}
