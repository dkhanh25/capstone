package com.eterate.service.impl;

import java.util.UUID;

import com.eterate.common.dto.JobQueued;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.Job;
import com.eterate.common.enums.JobKind;
import com.eterate.filter.CorrelationIdFilter;
import com.eterate.repository.JobRepository;
import com.eterate.service.JobService;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobs;
    private final ApplicationEventPublisher events;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(InferenceRun run) {
        UUID correlationId = UUID.fromString(MDC.get(CorrelationIdFilter.MDC_KEY));
        jobs.save(new Job(JobKind.ASSESSMENT, run.getId(), run.getCreatedAt(), run.getDeadlineAt(), correlationId));
        events.publishEvent(new JobQueued(JobKind.ASSESSMENT));
    }
}
