package com.eterate.repository;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.EvidenceMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EvidenceMappingRepository extends JpaRepository<EvidenceMapping, UUID> {

    @Query("select mapping from EvidenceMapping mapping where mapping.run.id = :runId")
    Optional<EvidenceMapping> findByRun(UUID runId);
}
