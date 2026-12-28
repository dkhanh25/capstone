package com.eterate.service;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.JobClaim;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.enums.JobKind;

public interface JobService {

    void enqueue(InferenceRun run);

    Optional<JobClaim> claim(Set<JobKind> kinds);

    boolean renew(JobClaim claim);

    boolean finish(JobClaim claim);

    boolean cancel(UUID runId);

    void retireOverdue(Instant now);

    Optional<Instant> findNextDue(Set<JobKind> kinds);
}
