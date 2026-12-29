package com.eterate.controller;

import static com.eterate.support.ScriptedModel.suggestion;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.AppendStepRequest;
import com.eterate.common.dto.request.StepDraft;
import com.eterate.job.InferenceWorker;
import com.eterate.service.PlanService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.ContractFixtures;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.ScriptedModel;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class SuggestionFeedbackTests {

    private static final String CONTRACT = "uc05-progress";

    @Autowired
    ApiClient api;

    @Autowired
    JsonMapper json;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    MutableClock clock;

    @Autowired
    InferenceWorker worker;

    @Autowired
    ScriptedModel model;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestAssessments assessments;

    @Autowired
    PlanService plans;

    private UUID owner;
    private GoalSnapshot goal;
    private UUID step;
    private JsonNode suggested;

    @BeforeEach
    void setUp() throws Exception {
        clock.reset();
        jdbc.sql("update job set state = 'dead', lease_until = null where state in ('ready', 'claimed')").update();
        model.suggest(prompt -> suggestion("Đọc lại ca gửi 0."));
        owner = accounts.create();
        goal = assessments.createGoal(owner);
        step = plans.appendManualStep(owner, goalId(), "step", new AppendStepRequest(null,
                new StepDraft("Đọc tài liệu.", "Ghi chú", "Đã ghi", Change.absent()))).actionId();
        suggested = suggest();
    }

    @Test
    void fr10Ac01RatingWithAReasonIsLinkedToTheVersion() throws Exception {
        JsonNode saved = expectSaved(rate("key", body(null, "not_useful", " Dài quá. ")));

        assertThat(saved.propertyNames()).containsExactlyInAnyOrderElementsOf(ContractFixtures.read(CONTRACT)
                .at("/scenarios/feedback/response/body").propertyNames());
        assertThat(saved.get("suggestionId")).isEqualTo(suggested.get("id"));
        assertThat(saved.get("suggestionVersionId")).isEqualTo(suggested.get("versionId"));
        assertThat(saved.get("reason").asString()).isEqualTo("Dài quá.");
        assertThat(listed().get("latestFeedback")).isEqualTo(saved);
    }

    @Test
    void fr10Ac02RatingCanBeRevisedAndWithdrawnWithoutLeavingTheReason() throws Exception {
        MockHttpServletResponse first = rate("first", body(null, "not_useful", "Dài quá."));
        JsonNode revised = expectSaved(rate("second", body(expectSaved(first), "useful", "Đọc lại thì ổn.")));

        JsonNode withdrawn = expectSaved(rate("third", body(revised, "withdrawn", null)));

        assertThat(withdrawn.get("reason").isNull()).isTrue();
        assertThat(listed().get("latestFeedback")).isEqualTo(withdrawn);
        assertThat(jdbc.sql("select rating from suggestion_feedback where owner_id = :owner order by id")
                .param("owner", owner).query(String.class).list()).containsExactly("not_useful", "useful", "withdrawn");
        assertThat(api.listAll(owner, "/api/v1/goals/" + goalId() + "/history", "uc06-reviews", "GoalHistory"))
                .filteredOn(event -> event.get("kind").asString().equals("feedback"))
                .extracting(event -> event.get("summary").asString()).containsExactly("Rút lại đánh giá gợi ý",
                        "Đánh giá gợi ý là hữu ích", "Đánh giá gợi ý là chưa hữu ích");
        assertThat(jdbc.sql("""
                select count(*) from suggestion_feedback where owner_id = :owner and reason is not null""")
                .param("owner", owner).query(Integer.class).single()).isZero();
        assertThat(jdbc.sql("""
                select count(*) from idempotency_receipt
                where actor_id = :owner and response_body like '%Dài quá%'""")
                .param("owner", owner).query(Integer.class).single()).isZero();
        JsonNode replayed = expectSaved(rate("first", body(null, "not_useful", "Dài quá.")));
        assertThat(replayed.get("id")).isEqualTo(json.readTree(first.getContentAsString()).get("id"));
        assertThat(replayed.get("reason").isNull()).isTrue();
        expectSaved(rate("fourth", body(withdrawn, "useful", null)));
    }

    @Test
    void fr10Ac03FeedbackChangesNoStep() throws Exception {
        List<JsonNode> before = steps();

        expectSaved(rate("key", body(null, "useful", null)));

        assertThat(steps()).isEqualTo(before);
    }

    @Test
    void fr10Ac04RepeatedSubmitIsSavedOnce() throws Exception {
        MockHttpServletResponse first = rate("key", body(null, "useful", null));
        expectSaved(first);

        assertThat(rate("key", body(null, "useful", null)).getContentAsString())
                .isEqualTo(first.getContentAsString());
        expectProblem(rate("key", body(null, "not_useful", null)), 409, "idempotency_conflict");
        expectProblem(rate("other", body(null, "useful", null)), 409, "feedback_changed");
        assertThat(count()).isOne();
    }

    @Test
    void twoTabsRateOnce() throws Exception {
        List<String> ratings = new ArrayList<>(List.of("useful", "not_useful"));

        List<MockHttpServletResponse> responses = Concurrently.run(2, () -> {
            String rating;
            synchronized (ratings) {
                rating = ratings.removeFirst();
            }
            return rate(rating, body(null, rating, null));
        });

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(201, 409);
        assertThat(count()).isOne();
    }

    @Test
    void newerVersionAsksForAReload() throws Exception {
        String old = body(null, "useful", null);
        suggested = suggest();

        expectProblem(rate("key", old), 409, "suggestion_changed");
        expectSaved(rate("key", body(null, "useful", null)));
    }

    @ParameterizedTest
    @ValueSource(strings = { "\"withdrawn\",\"reason\":null", "\"withdrawn\",\"reason\":\"Vì sao đó.\"" })
    void withdrawingNeedsARatingAndTakesNoReason(String fields) throws Exception {
        expectProblem(rate("key", """
                {"suggestionVersionId":"%s","expectedFeedbackId":null,"rating":%s}"""
                .formatted(suggested.get("versionId").asString(), fields)), 422, "invalid_feedback");
        assertThat(count()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = { "\"expectedFeedbackId\":null,\"rating\":\"great\",\"reason\":null",
            "\"expectedFeedbackId\":null,\"rating\":\"useful\",\"reason\":\" \"",
            "\"expectedFeedbackId\":null,\"rating\":\"useful\"", "\"rating\":\"useful\",\"reason\":null",
            "\"expectedFeedbackId\":null,\"reason\":null" })
    void brokenBodyIs422(String fields) throws Exception {
        expectProblem(rate("key", "{\"suggestionVersionId\":\"" + suggested.get("versionId").asString() + "\","
                + fields + "}"), 422, "invalid_input");
    }

    @Test
    void unreadableSuggestionsLookTheSame() throws Exception {
        UUID stranger = accounts.create();
        String valid = body(null, "useful", null);
        List<String> bodies = List.of(
                api.notFoundBody(rate(stranger, suggested.get("id").asString(), "key", valid), CONTRACT),
                api.notFoundBody(rate(owner, UUID.randomUUID().toString(), "key", valid), CONTRACT),
                api.notFoundBody(rate("key", valid.replace(suggested.get("versionId").asString(),
                        UUID.randomUUID().toString())), CONTRACT));

        assertThat(bodies).containsOnly(bodies.getFirst());
        api.expectProblem(api.send(post("/api/v1/suggestions/" + UUID.randomUUID() + "/feedback"), valid), 401,
                "authentication_required", CONTRACT);
    }

    private JsonNode suggest() throws Exception {
        api.expectBody(api.send(owner, post("/api/v1/goals/" + goalId() + "/inference-runs")
                .header(ApiHeaders.IDEMPOTENCY_KEY, UUID.randomUUID().toString()), """
                {"taskKind":"plan","goalRevisionId":"%s","focus":{"type":"action","id":"%s"},"availableMinutes":null}"""
                .formatted(goal.goal().revisionId(), step)), 202, "assessment", "PlanAccepted");
        worker.processNext();
        return listed();
    }

    private JsonNode listed() throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/goals/" + goalId() + "/suggestions")), 200, CONTRACT,
                "SuggestionPage").at("/items/0");
    }

    private List<JsonNode> steps() throws Exception {
        return api.listAll(owner, "/api/v1/goals/" + goalId() + "/actions", "uc05-actions", "ActionList");
    }

    private UUID goalId() {
        return goal.goal().id();
    }

    private int count() {
        return jdbc.sql("select count(*) from suggestion_feedback where owner_id = :owner").param("owner", owner)
                .query(Integer.class).single();
    }

    private String body(JsonNode previous, String rating, String reason) {
        return json.createObjectNode().put("suggestionVersionId", suggested.get("versionId").asString())
                .put("expectedFeedbackId", previous == null ? null : previous.get("id").asString())
                .put("rating", rating).put("reason", reason).toString();
    }

    private MockHttpServletResponse rate(String key, String body) throws Exception {
        return rate(owner, suggested.get("id").asString(), key, body);
    }

    private MockHttpServletResponse rate(UUID user, String suggestion, String key, String body) throws Exception {
        return api.send(user, post("/api/v1/suggestions/" + suggestion + "/feedback")
                .header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private JsonNode expectSaved(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 201, CONTRACT, "Feedback");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }
}
