package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.util.List;
import java.util.UUID;

import com.eterate.common.dto.GoalSnapshot;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.ContractFixtures;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import com.eterate.support.TestInbox;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class ReminderControllerTests {

    private static final String CONTRACT = "uc08a-reminders";
    private static final JsonNode FIXTURE = ContractFixtures.read(CONTRACT).get("scenarios");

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
    TestInbox inbox;

    @Autowired
    JdbcClient jdbc;

    private UUID owner;
    private UUID stranger;
    private GoalSnapshot goal;
    private UUID goalId;

    @BeforeEach
    void setUp() {
        owner = accounts.create();
        stranger = accounts.create();
        goal = assessments.createGoal(owner);
        goalId = goal.goal().id();
    }

    @Test
    void fr13Ac01UnreadGoalReturnsDisabledDefaultWithEtag() throws Exception {
        MockHttpServletResponse response = api.send(owner, get(path(goalId)));

        JsonNode body = api.expectBody(response, 200, CONTRACT, "Reminder");
        assertThat(body.get("goalId").asString()).isEqualTo(goalId.toString());
        assertThat(body.get("scheduleVersion").asInt()).isZero();
        assertThat(body.get("localDueAt").isNull()).isTrue();
        assertThat(body.get("timezone").isNull()).isTrue();
        assertThat(body.get("emailOptIn").asBoolean()).isFalse();
        assertThat(body.get("state").asString()).isEqualTo("disabled");
        assertThat(body.get("dueAt").isNull()).isTrue();
        assertThat(response.getHeader(HttpHeaders.ETAG))
                .isEqualTo("\"" + body.get("id").asString() + "-0\"");
    }

    @Test
    void fr13Ac01FirstSaveRescheduleAndEmailOptInMatchFixtureBehavior() throws Exception {
        MockHttpServletResponse read = api.send(owner, get(path(goalId)));
        String initialTag = read.getHeader(HttpHeaders.ETAG);
        String reminderId = json.readTree(read.getContentAsString()).get("id").asString();

        MockHttpServletResponse first = putReminder(owner, goalId, initialTag,
                scenarioBody("firstSave"));
        JsonNode saved = api.expectBody(first, 200, CONTRACT, "Reminder");
        assertThat(saved.get("id").asString()).isEqualTo(reminderId);
        assertThat(saved.get("scheduleVersion").asInt()).isEqualTo(1);
        assertThat(saved.get("dueAt").asString()).isEqualTo("2026-12-21T12:00:00Z");
        assertThat(saved.get("emailOptIn").asBoolean()).isFalse();
        assertThat(first.getHeader(HttpHeaders.ETAG)).isEqualTo("\"" + reminderId + "-1\"");
        assertThat(deliveryCount(reminderId)).isZero();

        MockHttpServletResponse optedIn = putReminder(owner, goalId, first.getHeader(HttpHeaders.ETAG),
                scenarioBody("enableEmail"));
        JsonNode optedBody = api.expectBody(optedIn, 200, CONTRACT, "Reminder");
        assertThat(optedBody.get("scheduleVersion").asInt()).isEqualTo(2);
        assertThat(optedBody.get("emailOptIn").asBoolean()).isTrue();
        assertThat(deliveryCount(reminderId)).isEqualTo(1);
        assertThat(inbox.messagesTo(TestAccounts.emailOf(owner))).isEmpty();
    }

    @Test
    void fr13Ac02DisableSuppressesPendingDelivery() throws Exception {
        MockHttpServletResponse initial = api.send(owner, get(path(goalId)));
        String reminderId = json.readTree(initial.getContentAsString()).get("id").asString();
        MockHttpServletResponse optedIn = putReminder(owner, goalId, initial.getHeader(HttpHeaders.ETAG),
                scenarioBody("enableEmail"));

        MockHttpServletResponse disabled = putReminder(owner, goalId, optedIn.getHeader(HttpHeaders.ETAG),
                scenarioBody("disable"));
        JsonNode body = api.expectBody(disabled, 200, CONTRACT, "Reminder");
        assertThat(body.get("state").asString()).isEqualTo("disabled");
        assertThat(body.get("scheduleVersion").asInt()).isEqualTo(2);
        assertThat(body.get("dueAt").isNull()).isTrue();

        List<String> states = jdbc.sql("select state from reminder_delivery where reminder_id = :id")
                .param("id", UUID.fromString(reminderId)).query(String.class).list();
        assertThat(states).containsExactly("suppressed");
    }

    @Test
    void fr13Ac02RescheduleAndPauseSuppressEarlierPendingDelivery() throws Exception {
        MockHttpServletResponse initial = api.send(owner, get(path(goalId)));
        String reminderId = json.readTree(initial.getContentAsString()).get("id").asString();
        MockHttpServletResponse first = putReminder(owner, goalId, initial.getHeader(HttpHeaders.ETAG),
                scenarioBody("enableEmail"));

        String moved = """
                {"localDueAt":"2026-12-22T19:00:00","timezone":"Asia/Bangkok","emailOptIn":true,"state":"enabled"}""";
        MockHttpServletResponse second = putReminder(owner, goalId, first.getHeader(HttpHeaders.ETAG), moved);
        api.expectBody(second, 200, CONTRACT, "Reminder");

        String paused = """
                {"localDueAt":"2026-12-22T19:00:00","timezone":"Asia/Bangkok","emailOptIn":true,"state":"paused"}""";
        MockHttpServletResponse third = putReminder(owner, goalId, second.getHeader(HttpHeaders.ETAG), paused);
        JsonNode pausedBody = api.expectBody(third, 200, CONTRACT, "Reminder");
        assertThat(pausedBody.get("state").asString()).isEqualTo("paused");

        List<String> states = jdbc.sql("select state from reminder_delivery where reminder_id = :id")
                .param("id", UUID.fromString(reminderId)).query(String.class).list();
        assertThat(states).containsExactly("suppressed", "suppressed");
    }

    @Test
    void fr13Ac02PausedAndClosedGoalsStillAcceptSavingReminder() throws Exception {
        MockHttpServletResponse pausedGoal = api.send(owner,
                post("/api/v1/goals/" + goalId + "/transitions").header(HttpHeaders.IF_MATCH, goal.etag()),
                "{\"event\":\"pause\"}");
        assertThat(pausedGoal.getStatus()).isEqualTo(200);
        String pausedTag = pausedGoal.getHeader(HttpHeaders.ETAG);

        String tag = api.send(owner, get(path(goalId))).getHeader(HttpHeaders.ETAG);
        MockHttpServletResponse savedOnPaused = putReminder(owner, goalId, tag, scenarioBody("firstSave"));
        api.expectBody(savedOnPaused, 200, CONTRACT, "Reminder");

        MockHttpServletResponse closedGoal = api.send(owner,
                post("/api/v1/goals/" + goalId + "/transitions").header(HttpHeaders.IF_MATCH, pausedTag),
                "{\"event\":\"close\"}");
        assertThat(closedGoal.getStatus()).isEqualTo(200);

        MockHttpServletResponse savedOnClosed = putReminder(owner, goalId,
                savedOnPaused.getHeader(HttpHeaders.ETAG), scenarioBody("enableEmail"));
        api.expectBody(savedOnClosed, 200, CONTRACT, "Reminder");
    }

    @Test
    void fr13Ac02StaleMissingMalformedHeadersAndUnsupportedMediaTypeAreRejected() throws Exception {
        MockHttpServletResponse initial = api.send(owner, get(path(goalId)));
        String tag = initial.getHeader(HttpHeaders.ETAG);
        String reminderId = json.readTree(initial.getContentAsString()).get("id").asString();

        api.expectProblem(api.send(owner, put(path(goalId)), scenarioBody("firstSave")), 400, "invalid_request",
                CONTRACT);
        api.expectProblem(putReminder(owner, goalId, "unquoted", scenarioBody("firstSave")), 400, "invalid_request",
                CONTRACT);
        api.expectProblem(api.send(owner,
                put(path(goalId)).header(HttpHeaders.IF_MATCH, tag).contentType(MediaType.TEXT_PLAIN).content("x")),
                415, "unsupported_media_type", CONTRACT);

        MockHttpServletResponse stale = putReminder(owner, goalId, "\"" + reminderId + "-9\"",
                scenarioBody("firstSave"));
        api.expectProblem(stale, 412, "stale_revision", CONTRACT);
    }

    @Test
    void fr13Ac02ConcurrentSavesAllowExactlyOneWinner() throws Exception {
        String tag = api.send(owner, get(path(goalId))).getHeader(HttpHeaders.ETAG);
        String body = scenarioBody("firstSave");

        List<Integer> statuses = Concurrently.run(2, () -> putReminder(owner, goalId, tag, body).getStatus());

        assertThat(statuses).containsExactlyInAnyOrder(200, 412);
    }

    @Test
    void fr13Ac01InvalidSchedulesReportFieldPointers() throws Exception {
        String tag = api.send(owner, get(path(goalId))).getHeader(HttpHeaders.ETAG);

        assertInvalid(tag, scenarioBody("savePastTime"), "#/localDueAt");
        assertInvalid(tag, """
                {"localDueAt":"2026-12-20T17:00:00","timezone":"Asia/Bangkok","emailOptIn":false,"state":"enabled"}""",
                "#/localDueAt");
        assertInvalid(tag, scenarioBody("enableWithoutTime"), "#/localDueAt");
        assertInvalid(tag, """
                {"localDueAt":"2026-12-21T19:00:00","timezone":null,"emailOptIn":false,"state":"enabled"}""",
                "#/timezone");
        assertInvalid(tag, """
                {"localDueAt":"2026-12-21T19:00:00","timezone":"Mars/Olympus","emailOptIn":false,"state":"enabled"}""",
                "#/timezone");
        assertInvalid(tag, """
                {"localDueAt":"2026-12-21T19:00:00","timezone":"+07:00","emailOptIn":false,"state":"enabled"}""",
                "#/timezone");
        assertInvalid(tag, """
                {"localDueAt":"2026-03-08T02:30:00","timezone":"America/New_York","emailOptIn":false,"state":"enabled"}""",
                "#/localDueAt");
        assertInvalid(tag, """
                {"localDueAt":"2026-02-30T10:00:00","timezone":"UTC","emailOptIn":false,"state":"enabled"}""",
                "#/localDueAt");
        assertInvalid(tag, """
                {"localDueAt":"2026-12-21T19:00:00","timezone":null,"emailOptIn":false,"state":"paused"}""",
                "#/timezone");
        api.expectProblem(putReminder(owner, goalId, tag, """
                {"timezone":"Asia/Bangkok","emailOptIn":false,"state":"disabled"}"""), 422, "invalid_schedule",
                CONTRACT);
    }

    @ParameterizedTest
    @ValueSource(strings = { "not-a-uuid", "00000000-0000-0000-0000-000000000000" })
    void foreignUnknownAndMalformedGoalIdsReturnIdentical404(String otherId) throws Exception {
        String foreignBody = api.notFoundBody(api.send(stranger, get(path(goalId))), CONTRACT);
        String otherBody = api.notFoundBody(api.send(owner, get("/api/v1/goals/" + otherId + "/reminder")), CONTRACT);
        assertThat(otherBody).isEqualTo(foreignBody);

        String foreignPut = api.notFoundBody(putReminder(stranger, goalId, "\"rem-0\"", scenarioBody("firstSave")),
                CONTRACT);
        assertThat(foreignPut).isEqualTo(foreignBody);
    }

    @Test
    void unauthenticatedRequestsReturn401WithBearerChallenge() throws Exception {
        MockHttpServletResponse response = api.send(get(path(goalId)));
        api.expectProblem(response, 401, "authentication_required", CONTRACT);
        assertThat(response.getHeader(HttpHeaders.WWW_AUTHENTICATE)).isEqualTo("Bearer realm=\"eterate\"");
    }

    private void assertInvalid(String tag, String body, String expectedPointer) throws Exception {
        JsonNode problem = api.expectProblem(putReminder(owner, goalId, tag, body), 422, "invalid_schedule", CONTRACT);
        assertThat(problem.get("errors").valueStream().map(error -> error.get("pointer").asString()).toList())
                .contains(expectedPointer);
    }

    private MockHttpServletResponse putReminder(UUID user, UUID id, String tag, String body) throws Exception {
        return api.send(user, put(path(id)).header(HttpHeaders.IF_MATCH, tag), body);
    }

    private String scenarioBody(String name) {
        ObjectNode node = (ObjectNode) FIXTURE.get(name).get("request").get("body");
        return node.toString();
    }

    private long deliveryCount(String reminderId) {
        return jdbc.sql("select count(*) from reminder_delivery where reminder_id = :id")
                .param("id", UUID.fromString(reminderId)).query(Long.class).single();
    }

    private String path(UUID id) {
        return "/api/v1/goals/" + id + "/reminder";
    }
}
