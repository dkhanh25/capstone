package com.eterate.controller;

import static com.eterate.support.ScriptedModel.partial;
import static com.eterate.support.TestAssessments.draft;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.enums.JobKind;
import com.eterate.exception.TooManyRequestsException;
import com.eterate.job.InferenceWorker;
import com.eterate.service.JobService;
import com.eterate.service.RunExecutionService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.ScriptedModel;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import com.eterate.support.TestCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;

@IntegrationTest
class RunCancelTests {

    private static final String CONTRACT = "uc03-cancel";

    @Autowired
    MockMvc mvc;

    @Autowired
    ApiClient api;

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

    @Autowired
    ScriptedModel model;

    @Autowired
    InferenceWorker worker;

    @Autowired
    JobService jobs;

    @Autowired
    RunExecutionService execution;

    private UUID owner;
    private UUID criterion;
    private UUID revision;
    private GoalSnapshot goal;

    @BeforeEach
    void setUp() {
        clock.reset();
        jdbc.sql("update job set state = 'dead', lease_until = null where state in ('ready', 'claimed')").update();
        model.answer(prompt -> partial("S1", "S1"));
        owner = accounts.create();
        criterion = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion);
        revision = assessments.createEvidence(owner, goal, "Gửi 0 và yêu cầu từ chối.").current().revisionId();
    }

    @Test
    void nfr03Ac04CanceledRunIsNeverProcessed() throws Exception {
        UUID run = admit();
        clock.advance(Duration.ofSeconds(30));

        JsonNode canceled = cancel(run);

        expectState(canceled, "canceled", "canceled_by_owner");
        assertThat(canceled.get("deadlineAt").asString()).isEqualTo("2026-12-20T10:02:00Z");
        assertThat(canceled.get("resultRefs").size()).isZero();
        assertThat(worker.processNext()).isFalse();
        assertThat(cancel(run)).isEqualTo(canceled);
        clock.advance(Duration.ofMinutes(5));
        assertThat(cancel(run)).isEqualTo(canceled);
        execution.expireOverdue();
        assertThat(read(run)).isEqualTo(canceled);
    }

    @Test
    void lateAnswerOfACanceledRunIsNotStored() throws Exception {
        UUID run = admit();
        JobClaim claim = jobs.claim(JobKind.ASSESSMENT).orElseThrow();

        cancel(run);
        execution.succeed(claim, draft(TestAssessments.partial(criterion, revision)));

        assertThat(jobs.renew(claim)).isFalse();
        expectState(read(run), "canceled", "canceled_by_owner");
        assertThat(assessmentCount(run)).isZero();
    }

    @Test
    void finishedRunKeepsItsResult() throws Exception {
        UUID run = admit();
        worker.processNext();

        JsonNode finished = cancel(run);

        expectState(finished, "succeeded", null);
        assertThat(finished.at("/resultRefs/0/currentness").asString()).isEqualTo("current");
        assertThat(finished).isEqualTo(read(run));
    }

    @Test
    void runPastItsDeadlineReadsAsTimedOut() throws Exception {
        UUID run = admit();
        clock.advance(Duration.ofSeconds(120));

        expectState(cancel(run), "failed", "timed_out");
        execution.expireOverdue();
        expectState(cancel(run), "failed", "timed_out");
    }

    @Test
    void cancelingMakesRoomForAnotherRun() throws Exception {
        UUID first = admit();
        admit();
        assertThatExceptionOfType(TooManyRequestsException.class).isThrownBy(this::admit);

        cancel(first);

        assertThat(admit()).isNotNull();
    }

    @Test
    void cancelRacingWithTheResultHasOneWinner() throws Exception {
        for (int round = 0; round < 8; round++) {
            UUID run = admit();
            JobClaim claim = jobs.claim(JobKind.ASSESSMENT).orElseThrow();
            AtomicInteger turn = new AtomicInteger();
            List<String> answers = Concurrently.run(2, () -> {
                if (turn.getAndIncrement() == 0) {
                    execution.succeed(claim, draft(TestAssessments.partial(criterion, revision)));
                    return null;
                }
                return cancel(run).get("state").asString();
            });

            String state = read(run).get("state").asString();
            assertThat(answers).contains(state);
            assertThat(state).isIn("canceled", "succeeded");
            assertThat(assessmentCount(run)).isEqualTo(state.equals("succeeded") ? 1 : 0);
            clock.advance(Duration.ofSeconds(1));
        }
    }

    @Test
    void foreignUnknownAndMalformedRunsLookTheSame() throws Exception {
        UUID run = admit();
        UUID otherOwner = accounts.create();
        List<String> bodies = new ArrayList<>();
        for (String id : List.of(run.toString(), UUID.randomUUID().toString(), "run1")) {
            bodies.add(api.notFoundBody(api.send(otherOwner, post(path(id))), CONTRACT));
        }

        assertThat(bodies).hasSize(3).containsOnly(bodies.getFirst());
        expectState(read(run), "pending", null);
    }

    @Test
    void sessionIsRequired() throws Exception {
        api.expectProblem(mvc.perform(post(path(UUID.randomUUID().toString()))).andReturn().getResponse(), 401,
                "authentication_required", CONTRACT);
    }

    private UUID admit() {
        return assessments.admitRun(owner, goal, List.of(revision), criterion);
    }

    private String path(String run) {
        return "/api/v1/inference-runs/" + run + "/cancel";
    }

    private JsonNode cancel(UUID run) throws Exception {
        return api.expectBody(api.send(owner, post(path(run.toString()))), 200, CONTRACT, "RunStatus");
    }

    private JsonNode read(UUID run) throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/inference-runs/" + run)), 200, "assessment",
                "AssessmentRunStatus");
    }

    private void expectState(JsonNode run, String state, String reason) {
        assertThat(run.get("state").asString()).isEqualTo(state);
        assertThat(run.get("reason").isNull() ? null : run.get("reason").asString()).isEqualTo(reason);
    }

    private int assessmentCount(UUID run) {
        return jdbc.sql("select count(*) from assessment where run_id = :run").param("run", run)
                .query(Integer.class).single();
    }
}
