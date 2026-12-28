package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.request.AppendStepRequest;
import com.eterate.common.dto.request.ReorderActionsRequest;
import com.eterate.common.dto.request.SavePlanStepRequest;
import com.eterate.common.dto.response.ActionListResponse;
import com.eterate.common.dto.response.PlanOrderResponse;
import com.eterate.common.dto.response.StepAppendedResponse;
import com.eterate.common.enums.ActionState;

public interface PlanService {

    ActionListResponse listSteps(UUID ownerId, UUID goalId, ActionState state, String cursor, int limit);

    StepAppendedResponse appendManualStep(UUID ownerId, UUID goalId, String idempotencyKey, AppendStepRequest request);

    StepAppendedResponse saveStep(UUID ownerId, UUID goalId, String idempotencyKey, SavePlanStepRequest request);

    PlanOrderResponse reorder(UUID ownerId, UUID goalId, ReorderActionsRequest request);
}
