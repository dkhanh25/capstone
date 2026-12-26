package com.eterate.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.AccessSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AccessSessionRepository extends JpaRepository<AccessSession, UUID> {

    @Modifying
    @Query("""
            update AccessSession session
            set session.idleExpiresAt = least(:idleExpiresAt, session.absoluteExpiresAt)
            where session.tokenHash = :tokenHash
              and session.idleExpiresAt > :now and session.absoluteExpiresAt > :now""")
    int extend(String tokenHash, Instant now, Instant idleExpiresAt);

    @Query("select session from AccessSession session join fetch session.account where session.tokenHash = :tokenHash")
    Optional<AccessSession> findByTokenHash(String tokenHash);

    @Query("select session from AccessSession session join fetch session.account where session.id = :id")
    Optional<AccessSession> findWithAccount(UUID id);

    @Modifying
    @Query("delete from AccessSession where account.id = :accountId and idleExpiresAt <= :now")
    int deleteExpired(UUID accountId, Instant now);

    @Modifying
    @Query("delete from AccessSession where id = :id")
    int revoke(UUID id);

    @Modifying
    @Query("delete from AccessSession where account.id = :accountId")
    int revokeAll(UUID accountId);
}
