package com.eterate.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.CriterionVersion;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface CriterionVersionRepository extends JpaRepository<CriterionVersion, UUID> {

    @Query("""
            select version from CriterionVersion version join fetch version.criterion criterion
            where version.status = PUBLISHED
              and (criterion.code > :code or (criterion.code = :code and version.versionNo < :versionNo))
            order by criterion.code, version.versionNo desc""")
    List<CriterionVersion> findPublishedAfter(String code, int versionNo, Limit limit);

    @Query("""
            select version from CriterionVersion version join fetch version.criterion
            where version.id in :ids and version.status <> DRAFT""")
    List<CriterionVersion> findVisibleByIds(Collection<UUID> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select version from CriterionVersion version where version.id = :id")
    Optional<CriterionVersion> findForUpdate(UUID id);

    boolean existsByCriterionIdAndVersionLabel(UUID criterionId, String versionLabel);

    @Query("select max(version.versionNo) from CriterionVersion version where version.criterion.id = :criterionId")
    int findLastVersionNo(UUID criterionId);
}
