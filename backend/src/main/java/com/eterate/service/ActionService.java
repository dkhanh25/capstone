package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.ActionResultSnapshot;
import com.eterate.common.dto.request.RecordResultRequest;
import com.eterate.common.dto.request.SplitActionRequest;
import com.eterate.common.dto.request.TransitionActionRequest;
import com.eterate.common.dto.request.UpdateActionRequest;
import com.eterate.common.dto.response.ActionChangedResponse;
import com.eterate.common.dto.response.ActionSplitResponse;

public interface ActionService {

    ActionChangedResponse update(UUID ownerId, UUID actionId, String ifMatch, UpdateActionRequest request);

    ActionSplitResponse split(UUID ownerId, UUID actionId, String ifMatch, SplitActionRequest request);

    ActionChangedResponse transition(UUID ownerId, UUID actionId, String ifMatch, TransitionActionRequest request);

    ActionResultSnapshot recordResult(UUID ownerId, UUID actionId, String ifMatch, String idempotencyKey,
            RecordResultRequest request);
}
