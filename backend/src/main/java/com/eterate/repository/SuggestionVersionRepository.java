package com.eterate.repository;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.SuggestionVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SuggestionVersionRepository extends JpaRepository<SuggestionVersion, UUID> {

    @Query("""
            select version from SuggestionVersion version join fetch version.suggestion
            where version.id = :id and version.ownerId = :ownerId""")
    Optional<SuggestionVersion> findOwned(UUID id, UUID ownerId);
}
