package com.eterate.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.Reminder;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ReminderRepository extends JpaRepository<Reminder, UUID> {

    @Query("""
            select r from Reminder r join Goal g on g.id = r.goalId and g.ownerId = r.ownerId
            where r.goalId = :goalId and r.ownerId = :ownerId""")
    Optional<Reminder> findByGoalIdAndOwnerId(UUID goalId, UUID ownerId);

    @Query("""
            select r from Reminder r join Goal g on g.id = r.goalId and g.ownerId = r.ownerId
            where r.id = :id and r.ownerId = :ownerId""")
    Optional<Reminder> findByIdAndOwnerId(UUID id, UUID ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select r from Reminder r join Goal g on g.id = r.goalId and g.ownerId = r.ownerId
            where r.goalId = :goalId and r.ownerId = :ownerId""")
    Optional<Reminder> findForUpdate(UUID goalId, UUID ownerId);

    @Query("""
            select r from Reminder r join Goal g on g.id = r.goalId and g.ownerId = r.ownerId
            where r.ownerId = :ownerId
              and r.state = ENABLED
              and g.state = ACTIVE
              and r.dueAt >= :from and r.dueAt < :to
              and not exists (
                  select 1 from GoalReview v
                  where v.goalId = r.goalId and v.createdAt >= r.dueAt)
              and (r.dueAt > :afterDueAt or (r.dueAt = :afterDueAt and r.id > :afterId))
            order by r.dueAt asc, r.id asc""")
    List<Reminder> findCheckpoints(UUID ownerId, Instant from, Instant to, Instant afterDueAt, UUID afterId,
            Limit limit);
}
