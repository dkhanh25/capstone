package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.CreateGoalRequest;
import com.eterate.common.dto.request.UpdateGoalRequest;
import com.eterate.common.dto.response.GoalSummaryResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.enums.GoalEvent;
import com.eterate.common.enums.GoalState;

public interface GoalService {

    PageResponse<GoalSummaryResponse> list(UUID ownerId, GoalState state, String cursor, int limit);

    GoalSnapshot get(UUID ownerId, UUID goalId);

    GoalSnapshot create(UUID ownerId, String idempotencyKey, CreateGoalRequest request);

    GoalSnapshot update(UUID ownerId, UUID goalId, String ifMatch, UpdateGoalRequest request);

    GoalSnapshot transition(UUID ownerId, UUID goalId, String ifMatch, GoalEvent event);
}
