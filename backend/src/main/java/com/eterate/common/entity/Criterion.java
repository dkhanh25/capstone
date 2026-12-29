package com.eterate.common.entity;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.CriterionScope;
import com.eterate.common.enums.PersonalCriterionState;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "criterion")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Criterion extends ImmutableEntity {

    @Column(updatable = false)
    private String code;

    @Column(updatable = false)
    private UUID ownerId;

    private Instant archivedAt;

    public Criterion(String code) {
        this.code = code;
    }

    public Criterion(UUID ownerId) {
        this.ownerId = ownerId;
    }

    public void archive(Instant now) {
        if (archivedAt == null) {
            this.archivedAt = now;
        }
    }

    public CriterionScope getScope() {
        return ownerId == null ? CriterionScope.SHARED : CriterionScope.PERSONAL;
    }

    public PersonalCriterionState getState() {
        return archivedAt == null ? PersonalCriterionState.ACTIVE : PersonalCriterionState.ARCHIVED;
    }
}
