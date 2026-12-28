package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.ModelResult;
import com.eterate.common.dto.SuggestedStep;
import com.eterate.common.dto.request.RateSuggestionRequest;
import com.eterate.common.dto.response.FeedbackResponse;
import com.eterate.common.dto.response.SuggestionListResponse;
import com.eterate.common.entity.Action;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.PrioritySelection;

public interface SuggestionService {

    void record(InferenceRun run, ModelResult<SuggestedStep> result);

    SuggestionListResponse list(UUID ownerId, UUID goalId, String cursor, int limit);

    FeedbackResponse rate(UUID ownerId, UUID suggestionId, String idempotencyKey, RateSuggestionRequest request);

    void requireNewStep(UUID ownerId, UUID versionId, UUID goalId, PrioritySelection priority);

    void requireChangeOf(Action action, UUID versionId);
}
