package com.eterate.job;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.time.Duration;
import java.util.UUID;

import com.eterate.common.dto.GoalSnapshot;
import com.eterate.support.ApiClient;
import com.eterate.support.LiveWorkerTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import com.eterate.support.TestInbox;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;

@LiveWorkerTest
class ReminderDispatcherTests {

    @Autowired
    ReminderDispatcher dispatcher;

    @Autowired
    ApiClient api;

    @Autowired
    MutableClock clock;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestAssessments assessments;

    @Autowired
    TestInbox inbox;

    private UUID owner;
    private GoalSnapshot goal;

    @BeforeEach
    void setUp() {
        owner = accounts.create();
        goal = assessments.createGoal(owner);
    }

    @Test
    void scheduledReminderIsDispatchedWhenRecoveryRunsAtDueTime() throws Exception {
        MockHttpServletResponse current = api.send(owner, get("/api/v1/goals/" + goal.goal().id() + "/reminder"));
        String body = """
                {"localDueAt":"2026-12-20T10:00:30","timezone":"UTC","emailOptIn":true,"state":"enabled"}""";
        MockHttpServletResponse saved = api.send(owner, put("/api/v1/goals/" + goal.goal().id() + "/reminder")
                .header(HttpHeaders.IF_MATCH, current.getHeader(HttpHeaders.ETAG)), body);
        String reminderId = api.expectBody(saved, 200, "uc08a-reminders", "Reminder").get("id").asString();

        clock.advance(Duration.ofSeconds(31));
        dispatcher.recover();

        await().atMost(Duration.ofSeconds(10)).until(() -> {
            JsonNode page = api.expectBody(api.send(owner, get("/api/v1/reminders/" + reminderId + "/deliveries")),
                    200, "uc08a-reminders", "DeliveryList");
            return "submitted".equals(page.get("items").get(0).get("state").asString());
        });
        assertThat(inbox.messagesTo(TestAccounts.emailOf(owner))).hasSize(1);
    }
}
