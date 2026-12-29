package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.AppendStepRequest;
import com.eterate.common.dto.request.StepDraft;
import com.eterate.common.dto.response.StepAppendedResponse;
import com.eterate.service.GoalService;
import com.eterate.service.PlanService;
import com.eterate.support.ApiClient;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import com.eterate.support.TestCriteria;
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
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class GoalHistoryTests {

    private static final String CONTRACT = "uc06-reviews";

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
    PlanService plans;

    @Autowired
    GoalService goals;

    @Autowired
    TestCriteria criteria;

    @Autowired
    JdbcClient jdbc;

    private UUID owner;
    private UUID criterionId;
    private UUID criterion;
    private GoalSnapshot goal;
    private UUID goalId;
    private UUID planId;

    @BeforeEach
    void setUp() {
        owner = accounts.create();
        criterionId = criteria.createCriterion(TestCriteria.newCode());
        criterion = criteria.createVersion(criterionId, 1, "published");
        goal = assessments.createGoal(owner, criterion);
        goalId = goal.goal().id();
        planId = null;
    }

    @Test
    void fr09Ac04EveryKindOfWorkIsItsOwnEventNewestFirst() throws Exception {
        String goalTag = changeGoal(goal.etag(), "{\"title\": \"Kiểm thử biên\"}");
        moveGoal(moveGoal(goalTag, "pause"), "resume");
        UUID evidence = assessments.createEvidence(owner, goal, "Gửi 0.").current().revisionId();
        UUID step = appendStep("Viết ca 6");
        transition(step, "{\"event\": \"start\"}");
        String result = recordResult(step, "Ca 6 bị từ chối.").get("id").asString();
        String review = expectReview(review(reviewBody("in_progress", "keep_plan"))).get("id").asString();
        String assessment = assess("m1", evidence, criterion);
        dispute(assessment);

        List<JsonNode> events = history("?limit=3");

        assertThat(events).extracting(event -> event.get("summary").asString()).containsExactly(
                "Phản hồi kết quả đánh giá", "Đánh giá theo tiêu chí", "Tổng kết: đang làm",
                "Ghi kết quả bước: Viết ca 6", "Bắt đầu bước: Viết ca 6", "Lập kế hoạch, bản 1",
                "Thêm minh chứng: Bài test", "Tiếp tục mục tiêu", "Tạm dừng mục tiêu",
                "Sửa mục tiêu, bản 2: Kiểm thử biên", "Tạo mục tiêu: Kiểm thử");
        assertThat(events).extracting(event -> event.get("kind").asString()).containsExactly("dispute", "assessment",
                "review", "action_result", "action_transition", "plan_revision", "evidence", "goal_change",
                "goal_change", "goal_change", "goal_change");
        assertThat(events.get(1).get("resourceId").asString()).isEqualTo(assessment);
        assertThat(events.get(2).get("reviewId").asString()).isEqualTo(review);
        assertThat(events.get(2).get("planRevisionId").asString()).isEqualTo(planId.toString());
        assertThat(events.get(3).get("resourceId").asString()).isEqualTo(result);
        assertThat(events.get(5).get("planRevisionId").asString()).isEqualTo(planId.toString());
        assertThat(events.getLast().get("resourceId").asString()).isEqualTo(goalId.toString());
        assertThat(events).extracting(event -> event.get("eventId").asString()).doesNotHaveDuplicates();
        assertThat(events).extracting(event -> event.get("comparison").asString()).containsOnly("not_applicable");
    }

    @Test
    void fr09Ac06PlanChangesPointToTheReviewThatAskedForThem() throws Exception {
        UUID step = appendStep("Viết ca 6");
        String review = expectReview(review(reviewBody("blocked", "revise_plan"))).get("id").asString();
        editStep(step, "Viết ca 5 và 6");
        appendStep("Chạy lại");
        expectReview(review(reviewBody("in_progress", "keep_plan")));
        appendStep("Ghi chú");

        assertThat(history("")).filteredOn(event -> event.get("kind").asString().equals("plan_revision"))
                .extracting(event -> event.get("summary").asString() + " " + event.get("reviewId").asString(null))
                .containsExactly("Sửa kế hoạch, bản 4 null", "Sửa kế hoạch, bản 3 " + review,
                        "Sửa kế hoạch, bản 2 " + review, "Lập kế hoạch, bản 1 null");
    }

    @Test
    void fr09Ac03AssessmentsAreComparedOnlyWhenTheyMeasureTheSameThing() throws Exception {
        UUID evidence = assessments.createEvidence(owner, goal, "Gửi 0.").current().revisionId();
        assess("m1", evidence, criterion);
        assess("m1", evidence, criterion);
        assess("m2", evidence, criterion);
        UUID other = criteria.createPublishedVersion();
        String tag = changeGoal(goal.etag(), pins(criterion, other));
        assess("m2", evidence, criterion, other);
        tag = changeGoal(tag, "{\"skillContext\": \"CLI\"}");
        assess("m2", evidence, criterion, other);
        UUID next = criteria.createVersion(criterionId, 2, "published");
        changeGoal(tag, pins(next, other));
        assess("m2", evidence, next, other);

        assertThat(comparisons("?limit=1")).containsExactly("criterion_changed", "scope_changed", "scope_changed",
                "method_changed", "comparable", "not_applicable");
        assertThat(comparisons("?limit=100")).isEqualTo(comparisons("?limit=1"));
    }

    @Test
    void changedMethodVersionIsNotComparable() throws Exception {
        UUID evidence = assessments.createEvidence(owner, goal, "Gửi 0.").current().revisionId();
        assess("m1", evidence, criterion);
        jdbc.sql("update inference_run set method_version = 'assessment-v1' where goal_id = :goal")
                .param("goal", goalId).update();
        assess("m1", evidence, criterion);

        assertThat(comparisons("")).containsExactly("method_changed", "not_applicable");
    }

    @Test
    void eventsAtOtherGoalsStayThere() throws Exception {
        GoalSnapshot other = assessments.createGoal(owner);
        assessments.createEvidence(owner, other, "x");

        assertThat(history("")).hasSize(1);
        JsonNode page = api.expectBody(api.send(owner, get("/api/v1/goals/" + other.goal().id() + "/history?limit=1")),
                200, CONTRACT, "GoalHistory");
        expectProblem(api.send(owner, get("/api/v1/goals/" + goalId + "/history")
                .param("cursor", page.get("nextCursor").asString())), 400, "invalid_request");
        expectProblem(api.send(accounts.create(), get("/api/v1/goals/" + goalId + "/history")), 404,
                "resource_not_found");
        expectProblem(api.send(get("/api/v1/goals/" + goalId + "/history")), 401, "authentication_required");
    }

    @ParameterizedTest
    @ValueSource(strings = { "?limit=0", "?limit=101", "?cursor=x" })
    void invalidPagingIs400(String query) throws Exception {
        expectProblem(api.send(owner, get("/api/v1/goals/" + goalId + "/history" + query)), 400, "invalid_request");
    }

    private List<JsonNode> history(String query) throws Exception {
        return api.listAll(owner, "/api/v1/goals/" + goalId + "/history" + query, CONTRACT, "GoalHistory");
    }

    private List<String> comparisons(String query) throws Exception {
        return history(query).stream().filter(event -> event.get("kind").asString().equals("assessment"))
                .map(event -> event.get("comparison").asString()).toList();
    }

    private String assess(String model, UUID evidence, UUID... versions) {
        clock.advance(Duration.ofMinutes(3));
        GoalSnapshot current = goals.get(owner, goalId);
        UUID run = assessments.admitRun(owner, current, List.of(evidence), versions);
        assessments.record(owner, run, new AssessmentDraft(model, List.of(versions).stream()
                .map(version -> TestAssessments.partial(version, evidence)).toList()));
        return jdbc.sql("select id from assessment where run_id = :run").param("run", run).query(UUID.class).single()
                .toString();
    }

    private void dispute(String assessment) throws Exception {
        api.expectBody(api.send(owner, post("/api/v1/assessments/" + assessment + "/disputes")
                .header(ApiHeaders.IDEMPOTENCY_KEY, "k"), "{\"reason\": \"Thiếu ca\", \"reviewTarget\": \"evidence\"}"),
                201, "uc03-dispute", "DisputeRecorded");
    }

    private void editStep(UUID step, String task) throws Exception {
        planId = UUID.fromString(api.expectBody(api.send(owner, patch("/api/v1/actions/" + step)
                .header(HttpHeaders.IF_MATCH, tagOf(step)), "{\"task\": \"" + task + "\"}"), 200, "uc05-actions",
                "ActionChanged").get("planRevisionId").asString());
    }

    private String pins(UUID... versions) {
        ObjectNode body = json.createObjectNode();
        for (UUID version : versions) {
            body.withArray("criteria").addObject().put("criterionVersionId", version.toString()).put("role", "target");
        }
        return body.toString();
    }

    private String changeGoal(String tag, String body) throws Exception {
        return newTag(api.send(owner, patch("/api/v1/goals/" + goalId).header(HttpHeaders.IF_MATCH, tag), body));
    }

    private String moveGoal(String tag, String event) throws Exception {
        return newTag(api.send(owner, post("/api/v1/goals/" + goalId + "/transitions")
                .header(HttpHeaders.IF_MATCH, tag), "{\"event\": \"" + event + "\"}"));
    }

    private String newTag(MockHttpServletResponse response) throws Exception {
        assertThat(response.getStatus()).as(response.getContentAsString()).isEqualTo(200);
        return response.getHeader(HttpHeaders.ETAG);
    }

    private UUID appendStep(String task) {
        StepAppendedResponse saved = plans.appendManualStep(owner, goalId, UUID.randomUUID().toString(),
                new AppendStepRequest(planId, new StepDraft(task, "output", "condition", Change.absent())));
        planId = saved.planRevisionId();
        return saved.actionId();
    }

    private JsonNode transition(UUID step, String body) throws Exception {
        JsonNode changed = api.expectBody(api.send(owner, post("/api/v1/actions/" + step + "/transitions")
                .header(HttpHeaders.IF_MATCH, tagOf(step)), body), 200, "uc05-actions", "ActionChanged");
        return changed.get("action");
    }

    private JsonNode recordResult(UUID step, String note) throws Exception {
        return api.expectBody(api.send(owner, post("/api/v1/actions/" + step + "/results")
                .header(HttpHeaders.IF_MATCH, tagOf(step))
                .header(ApiHeaders.IDEMPOTENCY_KEY, UUID.randomUUID().toString()),
                "{\"note\": \"" + note + "\"}"), 201, "uc05-progress", "ActionResult");
    }

    private String tagOf(UUID step) throws Exception {
        return api.listAll(owner, "/api/v1/goals/" + goalId + "/actions", "uc05-actions", "ActionList").stream()
                .filter(item -> item.get("id").asString().equals(step.toString())).findFirst().orElseThrow()
                .get("etag").asString();
    }

    private ObjectNode reviewBody(String observation, String nextChoice) {
        ObjectNode body = json.createObjectNode()
                .put("expectedPlanRevisionId", planId == null ? null : planId.toString())
                .put("actionId", (String) null).put("observation", observation).put("reflection", (String) null)
                .put("obstacles", (String) null).put("evidenceRevisionId", (String) null)
                .put("nextChoice", nextChoice).put("nextReason", (String) null);
        body.putArray("resultIds");
        return body;
    }

    private MockHttpServletResponse review(ObjectNode body) throws Exception {
        return review(owner, UUID.randomUUID().toString(), body);
    }

    private MockHttpServletResponse review(UUID user, String key, ObjectNode body) throws Exception {
        return api.send(user, post("/api/v1/goals/" + goalId + "/reviews")
                .header(ApiHeaders.IDEMPOTENCY_KEY, key), body.toString());
    }

    private JsonNode expectReview(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 201, CONTRACT, "Review");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }
}
