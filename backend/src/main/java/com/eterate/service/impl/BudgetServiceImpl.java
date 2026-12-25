package com.eterate.service.impl;

import java.time.LocalDate;
import java.time.ZoneOffset;

import com.eterate.common.entity.BudgetReservation;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.enums.ErrorCode;
import com.eterate.config.BudgetProperties;
import com.eterate.exception.ConflictException;
import com.eterate.repository.BudgetPeriodRepository;
import com.eterate.repository.BudgetReservationRepository;
import com.eterate.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetPeriodRepository periods;
    private final BudgetReservationRepository reservations;
    private final BudgetProperties budget;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void reserve(InferenceRun run) {
        LocalDate periodStart = LocalDate.ofInstant(run.getCreatedAt(), ZoneOffset.UTC).withDayOfMonth(1);
        if (!budget.isConfigured() || !reserveIn(periodStart)) {
            throw new ConflictException(ErrorCode.BUDGET_UNAVAILABLE);
        }
        reservations.save(new BudgetReservation(run.getId(), periodStart, budget.perRun()));
    }

    private boolean reserveIn(LocalDate periodStart) {
        periods.insertIfAbsent(periodStart);
        return periods.reserve(periodStart, budget.perRun(), budget.perPeriod()) == 1;
    }
}
