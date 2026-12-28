package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.Currentness;

public record MappingProposalsResponse(UUID runId, UUID goalRevisionId, String methodVersion, Currentness currentness,
        List<MappingProposalResponse> items, String nextCursor, String noAssociationReason) {
}
