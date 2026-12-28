package com.eterate.common.dto;

import java.util.UUID;

public record ProposalPosition(UUID runId, UUID id) {

    public static ProposalPosition start(UUID runId) {
        return new ProposalPosition(runId, new UUID(0, 0));
    }
}
