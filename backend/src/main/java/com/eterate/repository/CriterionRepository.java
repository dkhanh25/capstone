package com.eterate.repository;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.Criterion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface CriterionRepository extends JpaRepository<Criterion, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select criterion from Criterion criterion where criterion.id = :id and criterion.ownerId is null")
    Optional<Criterion> findSharedForUpdate(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select criterion from Criterion criterion where criterion.id = :id and criterion.ownerId = :ownerId")
    Optional<Criterion> findOwnedForUpdate(UUID id, UUID ownerId);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);
}
