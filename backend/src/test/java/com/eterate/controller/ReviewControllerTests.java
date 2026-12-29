package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.AppendStepRequest;
import com.eterate.common.dto.request.StepDraft;
import com.eterate.common.dto.response.StepAppendedResponse;
import com.eterate.service.PlanService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class ReviewControllerTests {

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
    JdbcClient jdbc;

    private UUID owner;
    private GoalSnapshot goal;
    private UUID goalId;
    private UUID planId;
    private UUID step;

    @BeforeEach
    void setUp() {
        owner = accounts.create();
        goal = assessments.createGoal(owner);
        goalId = goal.goal().id();
        planId = null;
        step = appendStep("Viết ca biên trên");
    }

    @Test
    void fr09Ac01BlockedStepIsReviewedWithoutNewEvidenceAndNothingElseChanges() throws Exception {
        String tag = tagOf(step);
        ObjectNode body = reviewBody("blocked", "keep_plan").put("actionId", step.toString())
                .put("obstacles", " Chưa có môi trường test. ").put("nextReason", "Mai thử lại.");

        JsonNode saved = expectReview(review(body));

        assertThat(saved.get("goalId").asString()).isEqualTo(goalId.toString());
        assertThat(saved.get("planRevisionId").asString()).isEqualTo(planId.toString());
        assertThat(saved.get("actionId").asString()).isEqualTo(step.toString());
        assertThat(saved.get("obstacles").asString()).isEqualTo("Chưa có môi trường test.");
        assertThat(saved.get("createdAt").asString()).isEqualTo(clock.instant().toString());
        assertThat(tagOf(step)).isEqualTo(tag);
        assertThat(resume().get("planRevisionId").asString()).isEqualTo(planId.toString());
    }

    @Test
    void fr09Ac01GoalWithoutAPlanCanBeReviewed() throws Exception {
        goalId = assessments.createGoal(owner).goal().id();
        planId = null;

        JsonNode saved = expectReview(review(reviewBody("not_started", "clarify")));

        assertThat(saved.get("planRevisionId").isNull()).isTrue();
        assertThat(resume().get("latestReview")).isEqualTo(saved);
    }

    @Test
    void reviewKeepsItsResultsAndEvidence() throws Exception {
        UUID evidence = assessments.createEvidence(owner, goal, "Gửi 6 và yêu cầu từ chối.").current().revisionId();
        String first = recordResult(step, "Ca 6 bị từ chối.").get("id").asString();
        String second = recordResult(step, "Ca 5 được nhận.").get("id").asString();
        ObjectNode body = reviewBody("completed", "reassess").put("actionId", step.toString())
                .put("evidenceRevisionId", evidence.toString());
        body.withArray("resultIds").add(second).add(first);

        JsonNode saved = expectReview(review(body));

        assertThat(saved.get("resultIds")).extracting(JsonNode::asString).containsExactly(first, second);
        assertThat(saved.get("evidenceRevisionId").asString()).isEqualTo(evidence.toString());
        assertThat(resume().get("latestReview")).isEqualTo(saved);
    }

    @Test
    void changedPlanIs409AndSavesNothing() throws Exception {
        ObjectNode body = reviewBody("in_progress", "keep_plan");
        appendStep("Bước hai");

        expectProblem(review(body), 409, "plan_changed");
        expectProblem(review(body.put("expectedPlanRevisionId", (String) null)), 409, "plan_changed");
        assertThat(savedReviews()).isZero();
    }

    @Test
    void repeatedAndSimultaneousSubmitsSaveOneReview() throws Exception {
        ObjectNode body = reviewBody("in_progress", "keep_plan").put("reflection", "Đang viết ca.");

        List<MockHttpServletResponse> responses = Concurrently.run(4, () -> review(owner, "key", body));
        appendStep("Bước hai");

        String saved = expectReview(responses.getFirst()).toString();
        assertThat(responses).allSatisfy(response ->
                assertThat(response.getContentAsString()).isEqualTo(responses.getFirst().getContentAsString()));
        assertThat(expectReview(review(owner, "key", body.put("reflection", " Đang viết ca. ")))).hasToString(saved);
        expectProblem(review(owner, "key", body.put("reflection", "Khác")), 409, "idempotency_conflict");
        assertThat(savedReviews()).isEqualTo(1);
    }

    @Test
    void stepAndResultsMustFitTogether() throws Exception {
        UUID other = appendStep("Bước hai");
        String result = recordResult(other, "Xong.").get("id").asString();
        ObjectNode body = reviewBody("completed", "keep_plan").put("actionId", step.toString());
        body.withArray("resultIds").add(result);

        assertThat(expectProblem(review(body), 422, "invalid_review").at("/errors/0/pointer").asString())
                .isEqualTo("#/resultIds");
        expectProblem(review(body.put("actionId", (String) null)), 422, "invalid_review");
        goalId = assessments.createGoal(owner).goal().id();
        ObjectNode elsewhere = reviewBody("completed", "keep_plan").put("actionId", step.toString());
        assertThat(expectProblem(review(elsewhere), 422, "invalid_review").at("/errors/0/pointer").asString())
                .isEqualTo("#/actionId");
    }

    @Test
    void foreignAndUnknownReferencesLookTheSame() throws Exception {
        UUID stranger = accounts.create();
        GoalSnapshot otherGoal = assessments.createGoal(stranger);
        UUID evidence = assessments.createEvidence(stranger, otherGoal, "x").current().revisionId();
        List<String> bodies = new ArrayList<>();

        bodies.add(api.notFoundBody(review(stranger, "k", reviewBody("blocked", "keep_plan")), CONTRACT));
        for (UUID id : List.of(evidence, UUID.randomUUID())) {
            bodies.add(api.notFoundBody(review(reviewBody("blocked", "keep_plan")
                    .put("evidenceRevisionId", id.toString())), CONTRACT));
            bodies.add(api.notFoundBody(review(reviewBody("blocked", "keep_plan")
                    .put("actionId", id.toString())), CONTRACT));
            ObjectNode withResult = reviewBody("blocked", "keep_plan");
            withResult.withArray("resultIds").add(id.toString());
            bodies.add(api.notFoundBody(review(withResult), CONTRACT));
        }
        bodies.add(api.notFoundBody(api.send(stranger, get("/api/v1/goals/" + goalId + "/resume")), CONTRACT));

        assertThat(bodies).hasSize(8).containsOnly(bodies.getFirst());
        assertThat(savedReviews()).isZero();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "observation | null",
            "observation | \"done\"",
            "nextChoice | \"continue\"",
            "reflection | \" \"",
            "resultIds | null",
            "state | \"completed\"" })
    void invalidBodyIs422(String field, String value) throws Exception {
        ObjectNode body = reviewBody("blocked", "keep_plan");
        body.set(field, json.readTree(value));

        expectProblem(review(body), 422, "invalid_review");
    }

    @Test
    void fr16Ac01ResumeShowsTheOpenStepTheReviewAndItsChoice() throws Exception {
        UUID second = appendStep("Bước hai");
        transition(second, "{\"event\": \"start\"}");
        JsonNode before = resume();
        assertThat(before.at("/action/actionId").asString()).isEqualTo(second.toString());
        assertThat(before.at("/action/state").asString()).isEqualTo("in_progress");
        assertThat(before.at("/action/task").asString()).isEqualTo("Bước hai");
        assertNextStep(before, "keep_plan", "Tiếp tục bước đang làm.", null);

        JsonNode saved = expectReview(review(reviewBody("in_progress", "revise_plan").put("nextReason", "Chia nhỏ.")));

        assertNextStep(resume(), "revise_plan", "Chia nhỏ.", saved.get("id").asString());
        transition(second, "{\"event\": \"block\", \"reason\": \"Thiếu máy\"}");
        JsonNode after = resume();
        assertThat(after.get("latestReview")).isEqualTo(saved);
        assertThat(after.at("/action/actionId").asString()).isEqualTo(step.toString());
        assertNextStep(after, "keep_plan", "Làm bước tiếp theo trong kế hoạch.", null);
        assertThat(after.get("hasRedactions").asBoolean()).isFalse();
    }

    @Test
    void reviewWithoutAReasonGetsAPlainOne() throws Exception {
        String saved = expectReview(review(reviewBody("paused", "pause"))).get("id").asString();

        assertNextStep(resume(), "pause", "Bạn đã chọn tạm nghỉ trong lần tổng kết gần nhất.", saved);
    }

    @Test
    void fr16Ac04ResumeGuidesAnEmptyBlockedOrFinishedPlanWithoutAnyModel() throws Exception {
        transition(step, "{\"event\": \"start\"}");
        transition(step, "{\"event\": \"block\", \"reason\": \"Thiếu máy\"}");
        assertNextStep(resume(), "clarify", "Bước đang gặp trở ngại. Làm rõ hoặc sửa bước để đi tiếp.", null);
        transition(step, "{\"event\": \"continue\"}");
        transition(step, "{\"event\": \"complete\", \"result\": {\"note\": \"Xong\"}}");
        JsonNode finished = resume();
        assertThat(finished.get("action").isNull()).isTrue();
        assertNextStep(finished, "revise_plan", "Không còn bước nào đang mở. Thêm bước mới hoặc đánh giá lại.", null);

        goalId = assessments.createGoal(owner).goal().id();
        JsonNode empty = resume();
        assertThat(empty.get("planRevisionId").isNull()).isTrue();
        assertThat(empty.get("draft").isNull()).isTrue();
        assertNextStep(empty, "clarify", "Chưa có bước nào. Thêm bước đầu tiên hoặc làm rõ mục tiêu.", null);
    }

    @Test
    void fr16Ac06PausedOrClosedGoalSaysSoAndKeepsItsReview() throws Exception {
        JsonNode saved = expectReview(review(reviewBody("paused", "keep_plan")));
        String tag = moveGoal(goal.etag(), "pause");
        assertNextStep(resume(), "pause", "Mục tiêu đang tạm dừng. Tiếp tục khi bạn sẵn sàng.", null);
        moveGoal(tag, "close");

        JsonNode closed = resume();

        assertNextStep(closed, "pause", "Mục tiêu đã đóng. Mở lại nếu bạn muốn làm tiếp.", null);
        assertThat(closed.get("latestReview")).isEqualTo(saved);
    }

    @Test
    void sessionIsRequired() throws Exception {
        String path = "/api/v1/goals/" + goalId;
        expectProblem(api.send(post(path + "/reviews"), "{}"), 401, "authentication_required");
        expectProblem(api.send(get(path + "/resume")), 401, "authentication_required");
        expectProblem(api.send(owner, post(path + "/reviews"), "{}"), 400, "invalid_request");
    }

    private JsonNode resume() throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/goals/" + goalId + "/resume")), 200, CONTRACT, "Resume");
    }

    private void assertNextStep(JsonNode resume, String choice, String reason, String reviewId) {
        assertThat(resume.at("/nextStep/choice").asString()).isEqualTo(choice);
        assertThat(resume.at("/nextStep/reason").asString()).isEqualTo(reason);
        assertThat(resume.at("/nextStep/basisReviewId")).isEqualTo(json.valueToTree(reviewId));
    }

    private String moveGoal(String tag, String event) throws Exception {
        MockHttpServletResponse response = api.send(owner, post("/api/v1/goals/" + goalId + "/transitions")
                .header(HttpHeaders.IF_MATCH, tag), "{\"event\": \"" + event + "\"}");
        assertThat(response.getStatus()).isEqualTo(200);
        return response.getHeader(HttpHeaders.ETAG);
    }

    private long savedReviews() {
        return jdbc.sql("select count(*) from goal_review where owner_id = :owner").param("owner", owner)
                .query(Long.class).single();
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
