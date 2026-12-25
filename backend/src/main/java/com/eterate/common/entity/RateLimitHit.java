package com.eterate.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "rate_limit_hit")
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RateLimitHit extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private String subjectHash;
}
