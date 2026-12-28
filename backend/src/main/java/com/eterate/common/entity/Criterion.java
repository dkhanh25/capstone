package com.eterate.common.entity;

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

    @Column(nullable = false, updatable = false)
    private String code;

    public Criterion(String code) {
        this.code = code;
    }
}
