package com.eterate.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.AccountRegistration;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AccountRegistrationRepository extends JpaRepository<AccountRegistration, UUID> {

    Optional<AccountRegistration> findFirstByEmailOrderByCreatedAtDescIdDesc(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select registration from AccountRegistration registration where registration.id = :id")
    Optional<AccountRegistration> findForUpdate(UUID id);

    @Modifying
    @Query("delete from AccountRegistration where email = :email and linkExpiresAt <= :now")
    int deleteExpired(String email, Instant now);

    @Modifying
    @Query("delete from AccountRegistration where email = :email")
    int deleteAllFor(String email);
}
