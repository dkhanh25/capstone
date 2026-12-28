package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.request.SavePriorityOrderRequest;
import com.eterate.common.dto.request.SelectPriorityRequest;
import com.eterate.common.dto.response.AssessmentGapsResponse;
import com.eterate.common.dto.response.PriorityOrderResponse;
import com.eterate.common.dto.response.PrioritySelectedResponse;

public interface PriorityService {

    AssessmentGapsResponse listGaps(UUID ownerId, UUID assessmentId);

    PrioritySelectedResponse select(UUID ownerId, UUID goalId, String idempotencyKey, SelectPriorityRequest request);

    PriorityOrderResponse getOrder(UUID ownerId, UUID goalId);

    PriorityOrderResponse saveOrder(UUID ownerId, UUID goalId, SavePriorityOrderRequest request);
}
