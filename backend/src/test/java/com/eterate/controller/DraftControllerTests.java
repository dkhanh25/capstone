package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.Change;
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
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class DraftControllerTests {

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

    private UUID owner;
    private UUID goalId;
    private UUID planId;
    private UUID step;

    @BeforeEach
    void setUp() {
        owner = accounts.create();
        goalId = assessments.createGoal(owner).goal().id();
        planId = null;
        step = appendStep("Viết ca biên trên");
    }

    @Test
    void fr16Ac02DraftIsKeptOnTheServerAndReplacedByTheNextSave() throws Exception {
        JsonNode first = expectDraft(save("result", step, "Đang viết"));
        clock.advance(Duration.ofMinutes(1));
        JsonNode second = expectDraft(save("result", step, "Đang viết ca 6 "));

        assertThat(second.get("draftId")).isEqualTo(first.get("draftId"));
        assertThat(second.get("text").asString()).isEqualTo("Đang viết ca 6 ");
        assertThat(second.get("updatedAt").asString()).isEqualTo(clock.instant().toString());
        assertThat(drafts()).containsExactly(second);
        assertThat(resumedDraft()).isEqualTo(second);
    }

    @Test
    void eachStepHasItsOwnResultDraftAndTheGoalHasOneReviewDraft() throws Exception {
        UUID other = appendStep("Bước hai");
        JsonNode result = expectDraft(save("result", step, "a"));
        clock.advance(Duration.ofMinutes(1));
        JsonNode otherResult = expectDraft(save("result", other, "b"));
        clock.advance(Duration.ofMinutes(1));
        expectDraft(save("review", step, "c"));
        JsonNode review = expectDraft(save("review", null, "d"));

        assertThat(review.get("actionId").isNull()).isTrue();
        assertThat(drafts()).containsExactly(review, otherResult, result);
        assertThat(resumedDraft()).isEqualTo(review);
    }

    @Test
    void simultaneousFirstSavesKeepOneDraft() throws Exception {
        List<MockHttpServletResponse> responses = Concurrently.run(4, () -> save("review", null, "a"));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsOnly(200);
        assertThat(drafts()).hasSize(1);
    }

    @Test
    void submittingAReviewRemovesOnlyItsDraft() throws Exception {
        JsonNode result = expectDraft(save("result", step, "a"));
        expectDraft(save("review", null, "b"));
        ObjectNode body = reviewBody("in_progress", "keep_plan");

        expectReview(review(owner, "key", body));
        assertThat(drafts()).containsExactly(result);

        JsonNode later = expectDraft(save("review", null, "Lần sau"));
        expectReview(review(owner, "key", body));
        assertThat(drafts()).contains(later);
    }

    @Test
    void savingAResultRemovesTheDraftOfThatStep() throws Exception {
        UUID other = appendStep("Bước hai");
        expectDraft(save("result", step, "a"));
        JsonNode kept = expectDraft(save("result", other, "b"));

        recordResult(step, "Xong");
        assertThat(drafts()).containsExactly(kept);

        transition(other, "{\"event\": \"complete\", \"result\": {\"note\": \"Xong\"}}");
        assertThat(drafts()).isEmpty();
        assertThat(resumedDraft().isNull()).isTrue();
    }

    @Test
    void discardedDraftIsGone() throws Exception {
        String draft = expectDraft(save("review", null, "a")).get("draftId").asString();
        UUID stranger = accounts.create();
        expectProblem(api.send(stranger, delete("/api/v1/drafts/" + draft)), 404, "resource_not_found");

        assertThat(api.send(owner, delete("/api/v1/drafts/" + draft)).getStatus()).isEqualTo(204);

        assertThat(drafts()).isEmpty();
        expectProblem(api.send(owner, delete("/api/v1/drafts/" + draft)), 404, "resource_not_found");
    }

    @Test
    void anotherLearnerCannotReadOrWriteDrafts() throws Exception {
        expectDraft(save("review", null, "a"));
        UUID stranger = accounts.create();
        String path = "/api/v1/goals/" + goalId + "/drafts";
        String body = draftBody("review", null, "b");

        String expected = api.notFoundBody(api.send(stranger, get("/api/v1/goals/" + UUID.randomUUID() + "/drafts")),
                CONTRACT);
        assertThat(api.notFoundBody(api.send(stranger, get(path)), CONTRACT)).isEqualTo(expected);
        assertThat(api.notFoundBody(api.send(stranger, put(path), body), CONTRACT)).isEqualTo(expected);
        goalId = assessments.createGoal(stranger).goal().id();
        assertThat(api.notFoundBody(api.send(stranger, put("/api/v1/goals/" + goalId + "/drafts"),
                draftBody("result", step, "b")), CONTRACT)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "kind | null | #/kind",
            "actionId | null | #/actionId",
            "text | \" \" | #/text",
            "text | null | #/text" })
    void invalidDraftIs422(String field, String value, String pointer) throws Exception {
        ObjectNode body = (ObjectNode) json.readTree(draftBody("result", step, "a"));
        body.set(field, json.readTree(value));

        JsonNode problem = expectProblem(api.send(owner, put("/api/v1/goals/" + goalId + "/drafts"), body.toString()),
                422, "invalid_input");

        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        assertThat(drafts()).isEmpty();
    }

    @Test
    void draftHasTheSameLimitAsEvidenceAndItsStepMustBelongToTheGoal() throws Exception {
        expectDraft(save("review", null, "a".repeat(20_000)));
        expectProblem(save("review", null, "a".repeat(20_001)), 422, "invalid_input");
        goalId = assessments.createGoal(owner).goal().id();
        expectProblem(save("result", step, "a"), 422, "invalid_input");
    }

    @Test
    void sessionIsRequired() throws Exception {
        expectProblem(api.send(get("/api/v1/goals/" + goalId + "/drafts")), 401, "authentication_required");
        expectProblem(api.send(delete("/api/v1/drafts/" + UUID.randomUUID())), 401, "authentication_required");
    }

    private MockHttpServletResponse save(String kind, UUID action, String text) throws Exception {
        return api.send(owner, put("/api/v1/goals/" + goalId + "/drafts"), draftBody(kind, action, text));
    }

    private String draftBody(String kind, UUID action, String text) {
        return json.createObjectNode().put("kind", kind).put("actionId", action == null ? null : action.toString())
                .put("text", text).toString();
    }

    private List<JsonNode> drafts() throws Exception {
        return api.listAll(owner, "/api/v1/goals/" + goalId + "/drafts?limit=2", CONTRACT, "DraftList");
    }

    private JsonNode resumedDraft() throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/goals/" + goalId + "/resume")), 200, CONTRACT, "Resume")
                .get("draft");
    }

    private JsonNode expectDraft(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 200, CONTRACT, "Draft");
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
