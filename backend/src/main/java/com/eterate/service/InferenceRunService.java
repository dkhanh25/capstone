package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.request.CreateRunRequest;
import com.eterate.common.dto.response.RunAcceptedResponse;
import com.eterate.common.dto.response.RunStatusResponse;

public interface InferenceRunService {

    RunAcceptedResponse create(UUID ownerId, UUID goalId, String idempotencyKey, CreateRunRequest request);

    RunStatusResponse get(UUID ownerId, UUID runId);

    RunStatusResponse cancel(UUID ownerId, UUID runId);
}
