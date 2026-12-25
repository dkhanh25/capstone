package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.GoalRevision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoalRevisionRepository extends JpaRepository<GoalRevision, UUID> {

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);
}
