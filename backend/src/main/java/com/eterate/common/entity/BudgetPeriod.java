package com.eterate.common.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "budget_period")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BudgetPeriod {

    @Id
    private LocalDate periodStart;

    @Column(nullable = false)
    private BigDecimal reserved;
}
