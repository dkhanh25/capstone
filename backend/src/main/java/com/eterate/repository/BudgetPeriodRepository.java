package com.eterate.repository;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.eterate.common.entity.BudgetPeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface BudgetPeriodRepository extends JpaRepository<BudgetPeriod, LocalDate> {

    @Modifying
    @Query("insert into BudgetPeriod (periodStart, reserved) values (:periodStart, 0) on conflict do nothing")
    int insertIfAbsent(LocalDate periodStart);

    @Modifying
    @Query("""
            update BudgetPeriod period set period.reserved = period.reserved + :amount
            where period.periodStart = :periodStart and period.reserved + :amount <= :limit""")
    int reserve(LocalDate periodStart, BigDecimal amount, BigDecimal limit);
}
