package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.BudgetReservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BudgetReservationRepository extends JpaRepository<BudgetReservation, UUID> {
}
