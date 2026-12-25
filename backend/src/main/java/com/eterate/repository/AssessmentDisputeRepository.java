package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.AssessmentDispute;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentDisputeRepository extends JpaRepository<AssessmentDispute, UUID> {
}
