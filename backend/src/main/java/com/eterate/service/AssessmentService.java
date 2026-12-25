package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.response.AssessmentResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.entity.InferenceRun;

public interface AssessmentService {

    PageResponse<AssessmentResponse> list(UUID ownerId, UUID goalId, String cursor, int limit);

    void record(InferenceRun run, AssessmentDraft draft);
}
