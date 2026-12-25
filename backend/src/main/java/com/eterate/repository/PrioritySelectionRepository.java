package com.eterate.repository;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.PrioritySelection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrioritySelectionRepository extends JpaRepository<PrioritySelection, UUID> {

    Optional<PrioritySelection> findByIdAndOwnerId(UUID id, UUID ownerId);
}
