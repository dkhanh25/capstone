package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.MappingDraft;
import com.eterate.common.dto.request.DecideMappingRequest;
import com.eterate.common.dto.response.MappingDecisionResponse;
import com.eterate.common.dto.response.MappingProposalsResponse;
import com.eterate.common.entity.InferenceRun;

public interface MappingService {

    void record(InferenceRun run, MappingDraft draft);

    MappingProposalsResponse listProposals(UUID ownerId, UUID runId, String cursor, int limit);

    MappingDecisionResponse decide(UUID ownerId, UUID proposalId, String idempotencyKey,
            DecideMappingRequest request);
}
