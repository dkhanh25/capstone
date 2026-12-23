package com.eterate.common.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "test_sample")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class TestSample extends BaseEntity {

    private String name;

    TestSample(String name) {
        this.name = name;
    }

    void rename(String name) {
        this.name = name;
    }
}
