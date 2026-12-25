package com.eterate.repository;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.GoalWorkspace;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface GoalWorkspaceRepository extends JpaRepository<GoalWorkspace, UUID> {

    Optional<GoalWorkspace> findByGoalIdAndOwnerId(UUID goalId, UUID ownerId);

    @Modifying
    @Query("insert into GoalWorkspace (goalId, ownerId) values (:goalId, :ownerId) on conflict do nothing")
    int insertIfAbsent(UUID goalId, UUID ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select workspace from GoalWorkspace workspace
            where workspace.goalId = :goalId and workspace.ownerId = :ownerId""")
    Optional<GoalWorkspace> findForUpdate(UUID goalId, UUID ownerId);

    default GoalWorkspace lockOrCreate(UUID goalId, UUID ownerId) {
        insertIfAbsent(goalId, ownerId);
        return findForUpdate(goalId, ownerId).orElseThrow();
    }
}
