package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.request.CreateDisputeRequest;
import com.eterate.common.dto.response.DisputeRecordedResponse;

public interface DisputeService {

    DisputeRecordedResponse create(UUID ownerId, UUID assessmentId, String idempotencyKey,
            CreateDisputeRequest request);
}
