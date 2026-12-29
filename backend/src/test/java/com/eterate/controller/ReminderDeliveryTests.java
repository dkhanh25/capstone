package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.EmailMessage;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.job.ReminderWorker;
import com.eterate.service.ReminderDeliveryService;
import com.eterate.support.ApiClient;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import com.eterate.support.TestInbox;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.MailSendException;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class ReminderDeliveryTests {

    private static final String CONTRACT = "uc08a-reminders";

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
    ReminderWorker worker;

    @Autowired
    ReminderDeliveryService deliveryService;

    @Autowired
    JdbcClient jdbc;

    private UUID owner;
    private UUID stranger;
    private GoalSnapshot goal;

    @BeforeEach
    void setUp() {
        owner = accounts.create();
        stranger = accounts.create();
        goal = assessments.createGoal(owner);
        assessments.createEvidence(owner, goal, "PRIVATE_EVIDENCE_MARKER_XYZ");
    }

    @AfterEach
    void tearDown() {
        inbox.clearFailures();
    }

    @Test
    void fr13Ac03DueOptedInReminderSendsNeutralEmailWithReturnLink() throws Exception {
        String reminderId = saveReminder(goal.goal().id(), "2026-12-20T18:00:00", "Asia/Bangkok", true, "enabled");

        clock.advance(Duration.ofHours(1));
        assertThat(worker.processNext()).isTrue();
        assertThat(worker.processNext()).isFalse();

        List<EmailMessage> sent = inbox.messagesTo(TestAccounts.emailOf(owner));
        assertThat(sent).hasSize(1);
        assertThat(sent.getFirst().text())
                .contains("/today?goalId=" + goal.goal().id())
                .doesNotContain("PRIVATE_EVIDENCE_MARKER_XYZ");
        assertThat(sent.getFirst().html())
                .contains("/today?goalId=" + goal.goal().id())
                .doesNotContain("PRIVATE_EVIDENCE_MARKER_XYZ");

        JsonNode page = listDeliveries(reminderId);
        assertThat(page.get("items")).hasSize(1);
        assertThat(page.get("items").get(0).get("state").asString()).isEqualTo("submitted");
        assertThat(page.get("items").get(0).get("channel").asString()).isEqualTo("email");
    }

    @Test
    void fr13Ac04PreflightSuppressesPausedClosedAndReviewedGoals() throws Exception {
        GoalSnapshot paused = assessments.createGoal(owner);
        GoalSnapshot closed = assessments.createGoal(owner);
        GoalSnapshot reviewed = assessments.createGoal(owner);

        String rPaused = saveReminder(paused.goal().id(), "2026-12-20T11:00:00", "UTC", true, "enabled");
        String rClosed = saveReminder(closed.goal().id(), "2026-12-20T11:00:00", "UTC", true, "enabled");
        String rReviewed = saveReminder(reviewed.goal().id(), "2026-12-20T11:00:00", "UTC", true, "enabled");

        api.send(owner, post("/api/v1/goals/" + paused.goal().id() + "/transitions")
                .header(HttpHeaders.IF_MATCH, paused.etag()), "{\"event\":\"pause\"}");
        api.send(owner, post("/api/v1/goals/" + closed.goal().id() + "/transitions")
                .header(HttpHeaders.IF_MATCH, closed.etag()), "{\"event\":\"close\"}");

        clock.advance(Duration.ofHours(1));
        MockHttpServletResponse reviewedResponse = api.send(owner,
                post("/api/v1/goals/" + reviewed.goal().id() + "/reviews")
                        .header(ApiHeaders.IDEMPOTENCY_KEY, UUID.randomUUID().toString()),
                """
                        {"expectedPlanRevisionId":null,"actionId":null,"observation":"not_started","reflection":null,"obstacles":null,"evidenceRevisionId":null,"resultIds":[],"nextChoice":"keep_plan","nextReason":null}""");
        assertThat(reviewedResponse.getStatus()).as(reviewedResponse.getContentAsString()).isEqualTo(201);

        while (worker.processNext()) {
            // drain all preflight suppressions
        }

        assertThat(inbox.messagesTo(TestAccounts.emailOf(owner))).isEmpty();
        assertThat(firstDeliveryState(rPaused)).isEqualTo("suppressed");
        assertThat(firstDeliveryState(rClosed)).isEqualTo("suppressed");
        assertThat(firstDeliveryState(rReviewed)).isEqualTo("suppressed");
    }

    @Test
    void fr13Ac05TransientConnectFailureRetriesSameLogicalDeliveryThenFails() throws Exception {
        String reminderId = saveReminder(goal.goal().id(), "2026-12-20T11:00:00", "UTC", true, "enabled");
        inbox.failWith(
                new MailSendException("down", new ConnectException("refused")),
                new MailSendException("down", new ConnectException("refused")),
                new MailSendException("down", new ConnectException("refused")));

        clock.advance(Duration.ofHours(1));
        assertThat(worker.processNext()).isTrue();
        assertThat(firstDeliveryState(reminderId)).isEqualTo("pending");
        assertThat(worker.processNext()).isFalse();

        clock.advance(Duration.ofSeconds(15));
        assertThat(worker.processNext()).isTrue();
        assertThat(firstDeliveryState(reminderId)).isEqualTo("pending");

        clock.advance(Duration.ofSeconds(30));
        assertThat(worker.processNext()).isTrue();
        assertThat(firstDeliveryState(reminderId)).isEqualTo("failed");

        JsonNode page = listDeliveries(reminderId);
        assertThat(page.get("items")).hasSize(1);
        assertThat(inbox.messagesTo(TestAccounts.emailOf(owner))).isEmpty();
        Long attemptCount = jdbc.sql("""
                select count(*) from reminder_delivery_attempt a
                join reminder_delivery d on d.id = a.delivery_id
                where d.reminder_id = :id""").param("id", UUID.fromString(reminderId)).query(Long.class).single();
        assertThat(attemptCount).isEqualTo(3);
    }

    @Test
    void fr13Ac05TimeoutAndExpiredLeaseBecomeUnknownAndAreNeverResent() throws Exception {
        GoalSnapshot other = assessments.createGoal(owner);
        String rTimeout = saveReminder(goal.goal().id(), "2026-12-20T11:00:00", "UTC", true, "enabled");
        String rLease = saveReminder(other.goal().id(), "2026-12-20T11:00:00", "UTC", true, "enabled");
        inbox.failWith(new MailSendException("timeout", new SocketTimeoutException("read timed out")));

        clock.advance(Duration.ofHours(1));
        assertThat(worker.processNext()).isTrue();
        assertThat(firstDeliveryState(rTimeout)).isEqualTo("unknown");

        jdbc.sql("""
                update reminder_delivery
                set lease_until = :lease, claim_generation = 1, attempts = 1
                where reminder_id = :id""")
                .param("lease", java.sql.Timestamp.from(clock.instant().minusSeconds(1)))
                .param("id", UUID.fromString(rLease))
                .update();

        deliveryService.sweepExpired();
        assertThat(firstDeliveryState(rLease)).isEqualTo("unknown");
        assertThat(worker.processNext()).isFalse();
        assertThat(inbox.messagesTo(TestAccounts.emailOf(owner))).isEmpty();
    }

    @Test
    void nfr03Ac05ExpiredReminderAfterSleepIsSuppressedInsteadOfSent() throws Exception {
        String reminderId = saveReminder(goal.goal().id(), "2026-12-20T11:00:00", "UTC", true, "enabled");

        clock.advance(Duration.ofHours(1).plusMinutes(6));
        deliveryService.sweepExpired();

        assertThat(firstDeliveryState(reminderId)).isEqualTo("suppressed");
        assertThat(worker.processNext()).isFalse();
        assertThat(inbox.messagesTo(TestAccounts.emailOf(owner))).isEmpty();
    }

    @Test
    void listDeliveriesOrdersNewestDueFirstPaginatesAndHidesForeignReminders() throws Exception {
        String r1 = saveReminder(goal.goal().id(), "2026-12-21T10:00:00", "UTC", true, "enabled");
        saveReminder(goal.goal().id(), "2026-12-22T10:00:00", "UTC", true, "enabled");

        JsonNode page1 = api.expectBody(api.send(owner, get("/api/v1/reminders/" + r1 + "/deliveries")
                .param("limit", "1")), 200, CONTRACT, "DeliveryList");
        assertThat(page1.get("items")).hasSize(1);
        assertThat(page1.get("items").get(0).get("scheduleVersion").asInt()).isEqualTo(2);
        assertThat(page1.get("items").get(0).get("state").asString()).isEqualTo("pending");
        assertThat(page1.get("nextCursor").isNull()).isFalse();

        JsonNode page2 = api.expectBody(api.send(owner, get("/api/v1/reminders/" + r1 + "/deliveries")
                .param("limit", "1")
                .param("cursor", page1.get("nextCursor").asString())), 200, CONTRACT, "DeliveryList");
        assertThat(page2.get("items")).hasSize(1);
        assertThat(page2.get("items").get(0).get("scheduleVersion").asInt()).isEqualTo(1);
        assertThat(page2.get("items").get(0).get("state").asString()).isEqualTo("suppressed");
        assertThat(page2.get("nextCursor").isNull()).isTrue();

        api.expectProblem(api.send(stranger, get("/api/v1/reminders/" + r1 + "/deliveries")), 404,
                "resource_not_found", CONTRACT);
    }

    private String saveReminder(UUID goalId, String localDueAt, String timezone, boolean emailOptIn, String state)
            throws Exception {
        MockHttpServletResponse current = api.send(owner, get("/api/v1/goals/" + goalId + "/reminder"));
        String body = """
                {"localDueAt":"%s","timezone":"%s","emailOptIn":%s,"state":"%s"}"""
                .formatted(localDueAt, timezone, emailOptIn, state);
        MockHttpServletResponse saved = api.send(owner, put("/api/v1/goals/" + goalId + "/reminder")
                .header(HttpHeaders.IF_MATCH, current.getHeader(HttpHeaders.ETAG)), body);
        return api.expectBody(saved, 200, CONTRACT, "Reminder").get("id").asString();
    }

    private JsonNode listDeliveries(String reminderId) throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/reminders/" + reminderId + "/deliveries")), 200, CONTRACT,
                "DeliveryList");
    }

    private String firstDeliveryState(String reminderId) throws Exception {
        return listDeliveries(reminderId).get("items").get(0).get("state").asString();
    }
}
