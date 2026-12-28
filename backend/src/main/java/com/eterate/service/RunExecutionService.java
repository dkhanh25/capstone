package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.dto.MappingDraft;
import com.eterate.common.dto.ModelResult;
import com.eterate.common.dto.RunInput;
import com.eterate.common.dto.SuggestedStep;
import com.eterate.common.enums.RunReason;

public interface RunExecutionService {

    RunInput prepare(UUID runId);

    void succeed(JobClaim claim, AssessmentDraft draft);

    void succeed(JobClaim claim, MappingDraft draft);

    void succeed(JobClaim claim, ModelResult<SuggestedStep> suggestion);

    void fail(JobClaim claim, RunReason reason);

    void expireOverdue();
}
