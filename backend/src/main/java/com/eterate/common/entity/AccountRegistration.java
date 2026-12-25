package com.eterate.common.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "account_registration")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountRegistration extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private String email;

    @Column(nullable = false, updatable = false)
    private String displayName;

    @Column(nullable = false, updatable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String tokenHash;

    @Column(nullable = false)
    private Instant linkExpiresAt;

    public AccountRegistration(String email, String displayName, String passwordHash, String tokenHash,
            Instant linkExpiresAt) {
        this.email = email;
        this.displayName = displayName;
        this.passwordHash = passwordHash;
        this.tokenHash = tokenHash;
        this.linkExpiresAt = linkExpiresAt;
    }

    public void replaceLink(String tokenHash, Instant linkExpiresAt) {
        this.tokenHash = tokenHash;
        this.linkExpiresAt = linkExpiresAt;
    }

    public boolean accepts(String tokenHash, Instant now) {
        return this.tokenHash.equals(tokenHash) && now.isBefore(linkExpiresAt);
    }
}
