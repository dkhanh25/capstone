package com.eterate.service;

import java.util.List;
import java.util.UUID;

import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.AssessmentTask;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.enums.RunReason;

public interface RunExecutionService {

    List<AssessmentTask> prepare(UUID runId);

    void succeed(JobClaim claim, AssessmentDraft draft);

    void fail(JobClaim claim, RunReason reason);

    void expireOverdue();
}
