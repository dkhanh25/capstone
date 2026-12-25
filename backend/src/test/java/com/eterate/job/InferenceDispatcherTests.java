package com.eterate.job;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.enums.JobKind;
import com.eterate.common.enums.RunState;
import com.eterate.service.InferenceRunService;
import com.eterate.service.JobService;
import com.eterate.support.LiveWorkerTest;
import com.eterate.support.MutableClock;
import com.eterate.support.ScriptedModel;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import com.eterate.support.TestCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

@LiveWorkerTest
class InferenceDispatcherTests {

    @Autowired
    InferenceDispatcher dispatcher;

    @Autowired
    InferenceRunService runs;

    @Autowired
    JobService jobs;

    @Autowired
    ScriptedModel model;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    MutableClock clock;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestCriteria criteria;

    @Autowired
    TestAssessments assessments;

    private UUID owner;
    private UUID criterion;
    private GoalSnapshot goal;
    private UUID revision;

    @BeforeEach
    void setUp() {
        clock.reset();
        model.answer(prompt -> ScriptedModel.partial("S1", "S2"));
        owner = accounts.create();
        criterion = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion);
        revision = assessments.createEvidence(owner, goal, "Một\nHai").current().revisionId();
    }

    @Test
    void admittedRunsFinishWithoutPolling() {
        List<UUID> admitted = List.of(admit(), admit());

        admitted.forEach(run -> awaitState(run, RunState.SUCCEEDED));
        assertThat(jobs.findNextDue(JobKind.ASSESSMENT)).isEmpty();
    }

    @Test
    void brokenAttemptIsRecoveredWhenItsLeaseEnds() {
        AtomicInteger calls = new AtomicInteger();
        model.answer(prompt -> {
            if (calls.incrementAndGet() == 1) {
                throw new IllegalStateException("broken");
            }
            return ScriptedModel.partial("S1", "S2");
        });
        UUID run = admit();
        await().atMost(Duration.ofSeconds(20)).until(() -> calls.get() == 1);

        clock.advance(Duration.ofSeconds(31));
        dispatcher.recover();

        awaitState(run, RunState.SUCCEEDED);
    }

    @Test
    void recoveryStoresExpiredRuns() {
        UUID run = admit();
        awaitState(run, RunState.SUCCEEDED);
        jdbc.sql("update inference_run set state = 'pending' where id = :run").param("run", run).update();
        clock.advance(Duration.ofMinutes(3));

        dispatcher.recover();

        assertThat(jdbc.sql("select state from inference_run where id = :run").param("run", run)
                .query(String.class).single()).isEqualTo("failed");
    }

    private UUID admit() {
        return assessments.admitRun(owner, goal, List.of(revision), criterion);
    }

    private void awaitState(UUID run, RunState state) {
        await().atMost(Duration.ofSeconds(20)).until(() -> runs.get(owner, run).state() == state);
    }
}
