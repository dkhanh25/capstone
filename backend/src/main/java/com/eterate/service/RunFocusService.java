package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.PlanTask;
import com.eterate.common.dto.request.PlanFocus;
import com.eterate.common.dto.request.PlanRunRequest;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.RunFocus;

public interface RunFocusService {

    boolean isReadable(UUID ownerId, PlanFocus focus);

    RunFocus pin(InferenceRun run, PlanRunRequest request);

    PlanTask describe(InferenceRun run);
}
