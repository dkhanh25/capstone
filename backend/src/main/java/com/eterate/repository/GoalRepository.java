package com.eterate.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.Goal;
import com.eterate.common.enums.GoalState;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface GoalRepository extends JpaRepository<Goal, UUID> {

    Optional<Goal> findByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select goal from Goal goal where goal.id = :id and goal.ownerId = :ownerId")
    Optional<Goal> findForUpdate(UUID id, UUID ownerId);

    @Query("""
            select goal from Goal goal join fetch goal.currentRevision
            where goal.ownerId = :ownerId and goal.state in :states
              and (goal.updatedAt < :updatedAt or (goal.updatedAt = :updatedAt and goal.id < :id))
            order by goal.updatedAt desc, goal.id desc""")
    List<Goal> findPageAfter(UUID ownerId, Collection<GoalState> states, Instant updatedAt, UUID id, Limit limit);
}
