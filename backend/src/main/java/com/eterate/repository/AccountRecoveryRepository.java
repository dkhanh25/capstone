package com.eterate.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.AccountRecovery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AccountRecoveryRepository extends JpaRepository<AccountRecovery, UUID> {

    @Query("""
            select recovery.account.id from AccountRecovery recovery
            where recovery.id = :id and recovery.tokenHash = :tokenHash and recovery.linkExpiresAt > :now""")
    Optional<UUID> findAccountId(UUID id, String tokenHash, Instant now);

    @Modifying
    @Query("delete from AccountRecovery where account.id = :accountId and linkExpiresAt <= :now")
    int deleteExpired(UUID accountId, Instant now);

    @Modifying
    @Query("delete from AccountRecovery where account.id = :accountId")
    int deleteAllFor(UUID accountId);
}
