package com.eterate.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.eterate.common.entity.ActionRevision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ActionRevisionRepository extends JpaRepository<ActionRevision, UUID> {

    @Query("""
            select revision from ActionRevision revision
            where revision.suggestionVersionId in :versionIds order by revision.id""")
    List<ActionRevision> findBySuggestionVersionIdIn(Collection<UUID> versionIds);
}
