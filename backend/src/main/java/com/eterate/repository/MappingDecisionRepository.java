package com.eterate.repository;

import java.util.Collection;
import java.util.UUID;

import com.eterate.common.entity.MappingDecision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MappingDecisionRepository extends JpaRepository<MappingDecision, UUID> {

    int countByOwnerIdAndIdIn(UUID ownerId, Collection<UUID> ids);
}
