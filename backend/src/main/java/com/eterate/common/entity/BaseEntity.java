package com.eterate.common.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.Getter;
import org.springframework.data.annotation.LastModifiedDate;

@Getter
@MappedSuperclass
public abstract class BaseEntity extends ImmutableEntity {

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;

    @Version
    private long version;
}
