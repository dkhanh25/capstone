package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.PrioritySelection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrioritySelectionRepository extends JpaRepository<PrioritySelection, UUID> {
}
