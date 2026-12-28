package com.eterate.repository;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.Action;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ActionRepository extends JpaRepository<Action, UUID> {

    Optional<Action> findByIdAndOwnerId(UUID id, UUID ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select action from Action action where action.id = :id and action.ownerId = :ownerId")
    Optional<Action> findForUpdate(UUID id, UUID ownerId);
}
