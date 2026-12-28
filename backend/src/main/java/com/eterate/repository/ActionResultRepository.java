package com.eterate.repository;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.ActionResult;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionResultRepository extends JpaRepository<ActionResult, UUID> {

    Optional<ActionResult> findByIdAndActionId(UUID id, UUID actionId);
}
