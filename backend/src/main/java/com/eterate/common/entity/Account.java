package com.eterate.common.entity;

import java.util.List;

import com.eterate.common.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "account")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private String email;

    @Column(nullable = false)
    private String displayName;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private boolean operator;

    public Account(AccountRegistration registration) {
        this.email = registration.getEmail();
        this.displayName = registration.getDisplayName();
        this.passwordHash = registration.getPasswordHash();
    }

    public void rename(String displayName) {
        this.displayName = displayName;
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public List<Role> getRoles() {
        return operator ? List.of(Role.LEARNER, Role.OPERATOR) : List.of(Role.LEARNER);
    }
}
