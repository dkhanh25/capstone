package com.eterate.repository;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.GoalReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface GoalReviewRepository extends JpaRepository<GoalReview, UUID> {

    @Query("""
            select review from GoalReview review where review.goalId = :goalId
            order by review.createdAt desc, review.id desc limit 1""")
    Optional<GoalReview> findLatest(UUID goalId);
}
