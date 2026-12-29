package com.eterate.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.ActionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ActionResultRepository extends JpaRepository<ActionResult, UUID> {

    Optional<ActionResult> findByIdAndActionId(UUID id, UUID actionId);

    @Query("select result from ActionResult result where result.id in :ids and result.ownerId = :ownerId")
    List<ActionResult> findOwned(Collection<UUID> ids, UUID ownerId);
}
