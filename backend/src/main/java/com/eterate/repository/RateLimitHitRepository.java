package com.eterate.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.eterate.common.entity.RateLimitHit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RateLimitHitRepository extends JpaRepository<RateLimitHit, UUID> {

    @Query(value = "select cast(pg_advisory_xact_lock(hashtextextended(:subjectHash, 0)) as text)", nativeQuery = true)
    String lock(String subjectHash);

    @Query("""
            select hit.createdAt from RateLimitHit hit
            where hit.subjectHash = :subjectHash and hit.createdAt > :since
            order by hit.createdAt""")
    List<Instant> findTimesSince(String subjectHash, Instant since);

    @Modifying
    @Query(value = """
            delete from rate_limit_hit where id in (
                select id from rate_limit_hit where created_at <= :cutoff
                order by created_at limit 100 for update skip locked)""", nativeQuery = true)
    int deleteSomeUntil(Instant cutoff);

    @Modifying
    @Query("delete from RateLimitHit where subjectHash = :subjectHash")
    int deleteAllFor(String subjectHash);
}
