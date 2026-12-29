package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.support.ApiClient;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class CheckpointControllerTests {

    private static final String CONTRACT = "uc08a-checkpoints";

    @Autowired
    ApiClient api;

    @Autowired
    JsonMapper json;

    @Autowired
    MutableClock clock;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestAssessments assessments;

    @Autowired
    JdbcClient jdbc;

    private UUID owner;
    private UUID stranger;

    @BeforeEach
    void setUp() {
        owner = accounts.create();
        stranger = accounts.create();
    }

    @Test
    void fr13Ac06WindowIsHalfOpenAndReportsDueAtEqualityWithoutSideEffects() throws Exception {
        GoalSnapshot g1 = assessments.createGoal(owner);
        GoalSnapshot g2 = assessments.createGoal(owner);
        GoalSnapshot g3 = assessments.createGoal(owner);
        GoalSnapshot foreign = assessments.createGoal(stranger);

        String r1 = enableReminder(owner, g1.goal().id(), "2026-12-20T18:00:00", "Asia/Bangkok", false);
        String r2 = enableReminder(owner, g2.goal().id(), "2026-12-20T19:00:00", "Asia/Bangkok", false);
        enableReminder(owner, g3.goal().id(), "2026-12-21T00:00:00", "UTC", false);
        enableReminder(stranger, foreign.goal().id(), "2026-12-20T18:00:00", "Asia/Bangkok", false);

        clock.advance(Duration.ofHours(1));

        JsonNode page = api.expectBody(api.send(owner, get("/api/v1/checkpoints")
                .param("from", "2026-12-20T11:00:00Z")
                .param("to", "2026-12-21T00:00:00Z")), 200, CONTRACT, "CheckpointList");

        assertThat(page.get("nextCursor").isNull()).isTrue();
        assertThat(page.get("items")).hasSize(2);
        assertThat(page.get("items").get(0).get("reminderId").asString()).isEqualTo(r1);
        assertThat(page.get("items").get(0).get("state").asString()).isEqualTo("due");
        assertThat(page.get("items").get(0).get("dueAt").asString()).isEqualTo("2026-12-20T11:00:00Z");
        assertThat(page.get("items").get(1).get("reminderId").asString()).isEqualTo(r2);
        assertThat(page.get("items").get(1).get("state").asString()).isEqualTo("upcoming");

        Long deliveries = jdbc.sql("select count(*) from reminder_delivery where owner_id = :owner")
                .param("owner", owner).query(Long.class).single();
        assertThat(deliveries).isZero();
    }

    @Test
    void fr13Ac06AcceptsOffsetTimestampsAndExcludesPausedOrClosedGoals() throws Exception {
        GoalSnapshot active = assessments.createGoal(owner);
        GoalSnapshot paused = assessments.createGoal(owner);
        GoalSnapshot closed = assessments.createGoal(owner);

        String activeReminder = enableReminder(owner, active.goal().id(), "2026-12-21T19:00:00", "Asia/Bangkok",
                false);
        enableReminder(owner, paused.goal().id(), "2026-12-21T19:00:00", "Asia/Bangkok", false);
        enableReminder(owner, closed.goal().id(), "2026-12-21T19:00:00", "Asia/Bangkok", false);

        api.send(owner, post("/api/v1/goals/" + paused.goal().id() + "/transitions")
                .header(HttpHeaders.IF_MATCH, paused.etag()), "{\"event\":\"pause\"}");
        api.send(owner, post("/api/v1/goals/" + closed.goal().id() + "/transitions")
                .header(HttpHeaders.IF_MATCH, closed.etag()), "{\"event\":\"close\"}");

        JsonNode page = api.expectBody(api.send(owner, get("/api/v1/checkpoints")
                .param("from", "2026-12-21T18:00:00+07:00")
                .param("to", "2026-12-21T20:00:00+07:00")), 200, CONTRACT, "CheckpointList");

        assertThat(page.get("items")).hasSize(1);
        assertThat(page.get("items").get(0).get("reminderId").asString()).isEqualTo(activeReminder);
    }

    @Test
    void fr13Ac06ReviewAtOrAfterDueAtHidesCheckpointWhileEarlierReviewKeepsIt() throws Exception {
        GoalSnapshot goal = assessments.createGoal(owner);
        String reminderId = enableReminder(owner, goal.goal().id(), "2026-12-20T12:00:00", "UTC", false);

        clock.advance(Duration.ofHours(1));
        recordReview(goal.goal().id());

        clock.advance(Duration.ofHours(1));
        JsonNode beforeReviewEffect = api.expectBody(api.send(owner, get("/api/v1/checkpoints")
                .param("from", "2026-12-20T10:00:00Z")
                .param("to", "2026-12-21T00:00:00Z")), 200, CONTRACT, "CheckpointList");
        assertThat(beforeReviewEffect.get("items")).hasSize(1);
        assertThat(beforeReviewEffect.get("items").get(0).get("reminderId").asString()).isEqualTo(reminderId);
        assertThat(beforeReviewEffect.get("items").get(0).get("state").asString()).isEqualTo("due");

        recordReview(goal.goal().id());
        JsonNode afterReview = api.expectBody(api.send(owner, get("/api/v1/checkpoints")
                .param("from", "2026-12-20T10:00:00Z")
                .param("to", "2026-12-21T00:00:00Z")), 200, CONTRACT, "CheckpointList");
        assertThat(afterReview.get("items")).isEmpty();
    }

    @Test
    void fr13Ac06PaginatesDeterministicallyByDueAtThenReminderId() throws Exception {
        GoalSnapshot g1 = assessments.createGoal(owner);
        GoalSnapshot g2 = assessments.createGoal(owner);
        GoalSnapshot g3 = assessments.createGoal(owner);

        String r1 = enableReminder(owner, g1.goal().id(), "2026-12-21T12:00:00", "UTC", false);
        String r2 = enableReminder(owner, g2.goal().id(), "2026-12-21T12:00:00", "UTC", false);
        String r3 = enableReminder(owner, g3.goal().id(), "2026-12-21T13:00:00", "UTC", false);

        List<String> expectedFirstTwo = List.of(r1, r2).stream().sorted().toList();

        JsonNode first = api.expectBody(api.send(owner, get("/api/v1/checkpoints")
                .param("from", "2026-12-21T00:00:00Z")
                .param("to", "2026-12-22T00:00:00Z")
                .param("limit", "2")), 200, CONTRACT, "CheckpointList");
        assertThat(first.get("items").valueStream().map(i -> i.get("reminderId").asString()).toList())
                .containsExactlyElementsOf(expectedFirstTwo);
        assertThat(first.get("nextCursor").isNull()).isFalse();

        JsonNode second = api.expectBody(api.send(owner, get("/api/v1/checkpoints")
                .param("from", "2026-12-21T00:00:00Z")
                .param("to", "2026-12-22T00:00:00Z")
                .param("limit", "2")
                .param("cursor", first.get("nextCursor").asString())), 200, CONTRACT, "CheckpointList");
        assertThat(second.get("items").valueStream().map(i -> i.get("reminderId").asString()).toList())
                .containsExactly(r3);
        assertThat(second.get("nextCursor").isNull()).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "from=2026-12-24T10:00:00Z&to=2026-12-23T00:00:00Z",
            "from=2026-12-24T10:00:00Z&to=2026-12-24T10:00:00Z",
            "from=2026-12-24T10:00:00&to=2026-12-25T00:00:00Z",
            "from=2026-12-24T10:00:00Z",
            "from=2026-12-24T10:00:00Z&to=2026-12-25T00:00:00Z&cursor=%20%20",
            "from=2026-12-24T10:00:00Z&to=2026-12-25T00:00:00Z&cursor=bad-cursor"
    })
    void invalidWindowsAndCursorsReturn400(String query) throws Exception {
        api.expectProblem(api.send(owner, get("/api/v1/checkpoints?" + query)), 400, "invalid_request", CONTRACT);
    }

    @Test
    void unauthenticatedCheckpointReadReturns401() throws Exception {
        MockHttpServletResponse response = api.send(get("/api/v1/checkpoints")
                .param("from", "2026-12-24T10:00:00Z")
                .param("to", "2026-12-25T00:00:00Z"));
        api.expectProblem(response, 401, "authentication_required", CONTRACT);
        assertThat(response.getHeader(HttpHeaders.WWW_AUTHENTICATE)).isEqualTo("Bearer realm=\"eterate\"");
    }

    private String enableReminder(UUID user, UUID goalId, String localDueAt, String timezone, boolean emailOptIn)
            throws Exception {
        MockHttpServletResponse current = api.send(user, get("/api/v1/goals/" + goalId + "/reminder"));
        String body = """
                {"localDueAt":"%s","timezone":"%s","emailOptIn":%s,"state":"enabled"}"""
                .formatted(localDueAt, timezone, emailOptIn);
        MockHttpServletResponse saved = api.send(user, put("/api/v1/goals/" + goalId + "/reminder")
                .header(HttpHeaders.IF_MATCH, current.getHeader(HttpHeaders.ETAG)), body);
        return api.expectBody(saved, 200, "uc08a-reminders", "Reminder").get("id").asString();
    }

    private void recordReview(UUID goalId) throws Exception {
        String body = """
                {"expectedPlanRevisionId":null,"actionId":null,"observation":"not_started","reflection":null,"obstacles":null,"evidenceRevisionId":null,"resultIds":[],"nextChoice":"keep_plan","nextReason":null}""";
        MockHttpServletResponse response = api.send(owner, post("/api/v1/goals/" + goalId + "/reviews")
                .header(ApiHeaders.IDEMPOTENCY_KEY, UUID.randomUUID().toString()), body);
        assertThat(response.getStatus()).as(response.getContentAsString()).isEqualTo(201);
    }
}
