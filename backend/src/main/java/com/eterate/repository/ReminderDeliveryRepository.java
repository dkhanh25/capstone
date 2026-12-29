package com.eterate.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.ReminderDelivery;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;

public interface ReminderDeliveryRepository extends JpaRepository<ReminderDelivery, UUID> {

    String LOCK_TIMEOUT = "jakarta.persistence.lock.timeout";
    String SKIP_LOCKED = "-2";

    @Query("""
            select d from ReminderDelivery d
            where d.ownerId = :ownerId and d.reminderId = :reminderId
              and (d.dueAt < :afterDueAt or (d.dueAt = :afterDueAt and d.id < :afterId))
            order by d.dueAt desc, d.id desc""")
    List<ReminderDelivery> findPageAfter(UUID ownerId, UUID reminderId, Instant afterDueAt, UUID afterId, Limit limit);

    @Modifying
    @Query("""
            update ReminderDelivery d
            set d.state = SUPPRESSED, d.leaseUntil = null, d.updatedAt = :now, d.version = d.version + 1
            where d.reminderId = :reminderId and d.ownerId = :ownerId
              and d.scheduleVersion < :scheduleVersion
              and d.state in (PENDING, FAILED)
              and d.leaseUntil is null""")
    int suppressUnclaimedBeforeVersion(UUID reminderId, UUID ownerId, int scheduleVersion, Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = LOCK_TIMEOUT, value = SKIP_LOCKED))
    @Query("""
            select d from ReminderDelivery d
            where d.state = PENDING and d.leaseUntil is null and d.availableAt <= :now
            order by d.availableAt asc, d.id asc""")
    List<ReminderDelivery> findClaimable(Instant now, Limit limit);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = LOCK_TIMEOUT, value = SKIP_LOCKED))
    @Query("""
            select d from ReminderDelivery d
            where d.state = PENDING and d.leaseUntil is not null and d.leaseUntil <= :now
            order by d.leaseUntil asc, d.id asc""")
    List<ReminderDelivery> findExpiredLeases(Instant now, Limit limit);

    @Modifying
    @Query("""
            update ReminderDelivery d
            set d.state = SUPPRESSED, d.updatedAt = :now, d.version = d.version + 1
            where d.state = PENDING and d.leaseUntil is null and d.dueAt < :cutoff""")
    int suppressExpiredPending(Instant cutoff, Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from ReminderDelivery d where d.id = :id")
    Optional<ReminderDelivery> findForUpdate(UUID id);

    @Query("""
            select min(case when d.leaseUntil is not null then d.leaseUntil else d.availableAt end)
            from ReminderDelivery d where d.state = PENDING""")
    Optional<Instant> findNextDue();
}
