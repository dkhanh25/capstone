package com.eterate.service.impl;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.JobClaim;
import com.eterate.common.dto.JobQueued;
import com.eterate.common.dto.RunCanceled;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.Job;
import com.eterate.common.enums.JobKind;
import com.eterate.config.WorkerProperties;
import com.eterate.filter.CorrelationIdFilter;
import com.eterate.repository.JobRepository;
import com.eterate.service.JobService;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobs;
    private final ApplicationEventPublisher events;
    private final WorkerProperties properties;
    private final Clock clock;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(InferenceRun run) {
        UUID correlationId = UUID.fromString(MDC.get(CorrelationIdFilter.MDC_KEY));
        JobKind kind = JobKind.of(run.getTaskKind());
        jobs.save(new Job(kind, run.getId(), run.getCreatedAt(), run.getDeadlineAt(), correlationId));
        events.publishEvent(new JobQueued(kind));
    }

    @Override
    @Transactional
    public Optional<JobClaim> claim(Set<JobKind> kinds) {
        Instant now = clock.instant();
        return jobs.findClaimable(kinds, now, Limit.of(1)).stream().findFirst().map(job -> {
            job.claimUntil(leaseFrom(now, job.getDeadlineAt()));
            return new JobClaim(job.getId(), job.getRunId(), job.getClaimGeneration(), job.getDeadlineAt(),
                    job.getOriginCorrelationId());
        });
    }

    @Override
    @Transactional
    public boolean renew(JobClaim claim) {
        Instant now = clock.instant();
        return jobs.renew(claim.jobId(), claim.generation(), now, leaseFrom(now, claim.deadlineAt())) == 1;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean finish(JobClaim claim) {
        return jobs.finish(claim.jobId(), claim.generation(), clock.instant()) == 1;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean cancel(UUID runId) {
        if (jobs.cancel(runId, clock.instant()) == 0) {
            return false;
        }
        events.publishEvent(new RunCanceled(runId));
        return true;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void retireOverdue(Instant now) {
        jobs.retireOverdue(now);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Instant> findNextDue(Set<JobKind> kinds) {
        return jobs.findNextDue(kinds);
    }

    private Instant leaseFrom(Instant now, Instant deadline) {
        Instant leaseUntil = now.plus(properties.lease());
        return leaseUntil.isBefore(deadline) ? leaseUntil : deadline;
    }
}
