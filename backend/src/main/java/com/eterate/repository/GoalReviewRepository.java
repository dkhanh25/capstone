package com.eterate.repository;

import java.time.Instant;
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

    @Query("""
            select count(review) > 0 from GoalReview review
            where review.goalId = :goalId and review.createdAt >= :dueAt""")
    boolean existsByGoalIdAndCreatedAtGreaterThanEqual(UUID goalId, Instant dueAt);
}
