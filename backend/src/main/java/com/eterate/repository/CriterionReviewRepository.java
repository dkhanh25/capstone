package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.CriterionReview;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CriterionReviewRepository extends JpaRepository<CriterionReview, UUID> {
}
