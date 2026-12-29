package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.GoalTransition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoalTransitionRepository extends JpaRepository<GoalTransition, UUID> {
}
