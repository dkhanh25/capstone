package com.eterate.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.CriterionVersion;
import com.eterate.common.enums.CriterionStatus;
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
            select version from CriterionVersion version join fetch version.criterion criterion
            where version.id in :ids and version.status <> DRAFT
              and (criterion.ownerId is null or criterion.ownerId = :readerId)""")
    List<CriterionVersion> findVisibleByIds(Collection<UUID> ids, UUID readerId);

    @Query("""
            select version from CriterionVersion version join fetch version.criterion criterion
                left join fetch version.validReview
            where criterion.ownerId is null and version.status in :statuses
              and (:criterionId is null or criterion.id = :criterionId) and version.id < :versionId
            order by version.id desc""")
    List<CriterionVersion> findCatalogBefore(Collection<CriterionStatus> statuses, UUID criterionId, UUID versionId,
            Limit limit);

    @Query("""
            select version from CriterionVersion version join fetch version.criterion criterion
            where criterion.ownerId = :ownerId and version.id < :versionId
              and (:active = true and criterion.archivedAt is null
                or :archived = true and criterion.archivedAt is not null)
              and version.versionNo = (select max(other.versionNo) from CriterionVersion other
                                       where other.criterion = criterion)
            order by version.id desc""")
    List<CriterionVersion> findLatestPersonal(UUID ownerId, boolean active, boolean archived, UUID versionId,
            Limit limit);

    @Query("""
            select version from CriterionVersion version join fetch version.criterion criterion
            where criterion.id = :criterionId and version.id < :versionId
            order by version.id desc""")
    List<CriterionVersion> findPageOf(UUID criterionId, UUID versionId, Limit limit);

    @Query("""
            select version from CriterionVersion version join fetch version.criterion criterion
            where criterion.id = :criterionId
            order by version.versionNo desc limit 1""")
    CriterionVersion findLatest(UUID criterionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select version from CriterionVersion version where version.id = :id and version.status <> PERSONAL")
    Optional<CriterionVersion> findSharedForUpdate(UUID id);

    @Query("select version from CriterionVersion version where version.id = :id and version.status <> PERSONAL")
    Optional<CriterionVersion> findShared(UUID id);

    boolean existsByCriterionIdAndVersionLabel(UUID criterionId, String versionLabel);

    @Query("select max(version.versionNo) from CriterionVersion version where version.criterion.id = :criterionId")
    int findLastVersionNo(UUID criterionId);
}
