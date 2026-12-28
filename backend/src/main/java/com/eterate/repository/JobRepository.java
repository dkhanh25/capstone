package com.eterate.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.Job;
import com.eterate.common.enums.JobKind;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;

public interface JobRepository extends JpaRepository<Job, UUID> {

    String LOCK_TIMEOUT = "jakarta.persistence.lock.timeout";
    String SKIP_LOCKED = "-2";
    String HELD_CLAIM = """
            where job.id = :id and job.state = CLAIMED and job.claimGeneration = :generation
              and job.leaseUntil > :now and job.deadlineAt > :now""";

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = LOCK_TIMEOUT, value = SKIP_LOCKED))
    @Query("""
            select job from Job job
            where job.kind in :kinds and job.deadlineAt > :now
              and ((job.state = READY and job.availableAt <= :now)
                or (job.state = CLAIMED and job.leaseUntil <= :now))
            order by job.availableAt, job.id""")
    List<Job> findClaimable(Collection<JobKind> kinds, Instant now, Limit limit);

    @Modifying
    @Query("update Job job set job.leaseUntil = :leaseUntil " + HELD_CLAIM)
    int renew(UUID id, int generation, Instant now, Instant leaseUntil);

    @Modifying
    @Query("update Job job set job.state = DONE, job.leaseUntil = null " + HELD_CLAIM)
    int finish(UUID id, int generation, Instant now);

    @Modifying
    @Query("""
            update Job job set job.state = DEAD, job.leaseUntil = null
            where job.runId = :runId and job.state in (READY, CLAIMED) and job.deadlineAt > :now""")
    int cancel(UUID runId, Instant now);

    @Modifying
    @Query("""
            update Job job set job.state = DEAD, job.leaseUntil = null
            where job.state in (READY, CLAIMED) and job.deadlineAt <= :now""")
    int retireOverdue(Instant now);

    @Query("""
            select min(case when job.state = CLAIMED then job.leaseUntil else job.availableAt end)
            from Job job where job.kind in :kinds and job.state in (READY, CLAIMED)""")
    Optional<Instant> findNextDue(Collection<JobKind> kinds);
}
