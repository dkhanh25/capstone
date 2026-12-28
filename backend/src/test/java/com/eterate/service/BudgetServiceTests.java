package com.eterate.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.request.CreateGoalRequest;
import com.eterate.common.entity.Goal;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.enums.TaskKind;
import com.eterate.config.BudgetProperties;
import com.eterate.exception.ConflictException;
import com.eterate.repository.BudgetPeriodRepository;
import com.eterate.repository.BudgetReservationRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.InferenceRunRepository;
import com.eterate.service.impl.BudgetServiceImpl;
import com.eterate.support.Concurrently;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionTemplate;

@IntegrationTest
class BudgetServiceTests {

    private static final String PERIOD = "2037-12-01";

    @Autowired
    BudgetPeriodRepository periods;

    @Autowired
    BudgetReservationRepository reservations;

    @Autowired
    InferenceRunRepository runs;

    @Autowired
    GoalRepository goalRepository;

    @Autowired
    GoalService goals;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TransactionTemplate transactions;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    MutableClock clock;

    private UUID owner;
    private UUID goalId;

    @BeforeEach
    void setUp() {
        clock.reset();
        clock.advance(Duration.ofDays(4_000));
        jdbc.sql("delete from budget_reservation where period_start = cast(:period as date)")
                .param("period", PERIOD).update();
        jdbc.sql("delete from budget_period where period_start = cast(:period as date)")
                .param("period", PERIOD).update();
        owner = accounts.create();
        goalId = goals.create(owner, "goal", new CreateGoalRequest("Kiểm thử", null, null, List.of())).goal().id();
    }

    @Test
    void lastAmountGoesToOneOfSeveralRequests() throws Exception {
        BudgetService budget = budgetOf("4", "10");

        List<Boolean> admitted = Concurrently.run(5, () -> admit(budget));

        assertThat(admitted).containsExactlyInAnyOrder(true, true, false, false, false);
        assertThat(reserved()).isEqualByComparingTo("8");
        assertThat(jdbc.sql("select sum(amount) from budget_reservation where period_start = cast(:period as date)")
                .param("period", PERIOD).query(BigDecimal.class).single()).isEqualByComparingTo("8");
    }

    @Test
    void exactBudgetIsUsedFully() {
        BudgetService budget = budgetOf("2.5", "5");

        assertThat(List.of(admit(budget), admit(budget), admit(budget))).containsExactly(true, true, false);
        assertThat(reserved()).isEqualByComparingTo("5");
    }

    @Test
    void missingBoundAdmitsNothing() {
        assertThat(admit(new BudgetServiceImpl(periods, reservations, new BudgetProperties(null, BigDecimal.TEN))))
                .isFalse();
        assertThat(admit(new BudgetServiceImpl(periods, reservations, new BudgetProperties(BigDecimal.ONE, null))))
                .isFalse();
    }

    private BudgetService budgetOf(String perRun, String perPeriod) {
        return new BudgetServiceImpl(periods, reservations,
                new BudgetProperties(new BigDecimal(perRun), new BigDecimal(perPeriod)));
    }

    private boolean admit(BudgetService budget) {
        try {
            transactions.executeWithoutResult(status -> {
                Goal goal = goalRepository.findByIdAndOwnerId(goalId, owner).orElseThrow();
                budget.reserve(runs.save(new InferenceRun(goal, TaskKind.ASSESSMENT, "test",
                        clock.instant().plusSeconds(120), Set.of(), Set.of(), Set.of())));
            });
            return true;
        }
        catch (ConflictException ex) {
            return false;
        }
    }

    private BigDecimal reserved() {
        return jdbc.sql("select reserved from budget_period where period_start = cast(:period as date)")
                .param("period", PERIOD).query(BigDecimal.class).single();
    }
}
