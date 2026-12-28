package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.ActionTransition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionTransitionRepository extends JpaRepository<ActionTransition, UUID> {
}
