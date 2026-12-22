package com.eterate.common.entity;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface TestSampleRepository extends JpaRepository<TestSample, UUID> {
}
