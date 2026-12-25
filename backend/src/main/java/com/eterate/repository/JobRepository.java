package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, UUID> {
}
