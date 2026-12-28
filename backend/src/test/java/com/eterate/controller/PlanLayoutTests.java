package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import com.eterate.common.dto.Change;
import com.eterate.common.dto.request.AppendStepRequest;
import com.eterate.common.dto.request.RecordResultRequest;
import com.eterate.common.dto.request.StepDraft;
import com.eterate.common.dto.response.ActionResponse;
import com.eterate.common.dto.response.StepAppendedResponse;
import com.eterate.service.ActionService;
import com.eterate.service.PlanService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.ContractFixtures;
import com.eterate.support.IntegrationTest;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class PlanLayoutTests {

    private static final String CONTRACT = "uc05-actions";
    private static final JsonNode EXAMPLES = ContractFixtures.read(CONTRACT).get("scenarios");

    @Autowired
    ApiClient api;

    @Autowired
    JsonMapper json;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestAssessments assessments;

    @Autowired
    PlanService plans;

    @Autowired
    ActionService actions;

    private UUID owner;
    private UUID goalId;
    private UUID planId;
    private UUID a;
    private UUID b;
    private UUID c;

    @BeforeEach
    void setUp() {
        owner = accounts.create();
        goalId = assessments.createGoal(owner).goal().id();
        planId = null;
        a = appendStep("a");
        b = appendStep("b");
        c = appendStep("c");
    }

    @Test
    void fr08Ac02ReorderingMovesStepsAndChangesNothingElse() throws Exception {
        actions.recordResult(owner, b, step(b).etag(), "result",
                new RecordResultRequest(Change.to("Đã thử."), Change.absent()));
        ActionResponse before = step(b);

        JsonNode saved = expectOrder(reorder(planId, c, b, a));

        assertThat(saved.propertyNames())
                .containsExactlyInAnyOrderElementsOf(EXAMPLES.at("/reorder/response/body").propertyNames());
        assertThat(saved.get("actionIds")).isEqualTo(json.valueToTree(List.of(c, b, a)));
        assertThat(saved.get("planRevisionId").asString()).isNotEqualTo(planId.toString());
        assertThat(tasks()).containsExactly("1:c", "2:b", "3:a");
        assertThat(step(b)).isEqualTo(before);
        assertThat(savedPlans()).hasSize(4).last().isEqualTo("4:c,b,a");
        assertThat(savedPlans().get(2)).isEqualTo("3:a,b,c");
    }

    @Test
    void currentOrderWritesNothing() throws Exception {
        JsonNode saved = expectOrder(reorder(planId, a, b, c));

        assertThat(saved.get("planRevisionId").asString()).isEqualTo(planId.toString());
        assertThat(savedPlans()).hasSize(3);
    }

    @Test
    void planChangedInAnotherTabIs409() throws Exception {
        UUID old = planId;
        appendStep("d");

        expectProblem(reorder(old, c, b, a), 409, "plan_changed");
        UUID empty = assessments.createGoal(owner).goal().id();
        expectProblem(api.send(owner, put(orderPath(empty)), orderBody(old, a)), 409, "plan_changed");

        assertThat(tasks()).containsExactly("1:a", "2:b", "3:c", "4:d");
    }

    @Test
    void twoTabsReorderingAtOnceSaveOnce() throws Exception {
        List<MockHttpServletResponse> responses = Concurrently.run(2, () -> reorder(planId, c, b, a));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(200, 409);
        assertThat(savedPlans()).hasSize(4);
    }

    @Test
    void orderMustListEveryStepOfThePlanOnce() throws Exception {
        for (UUID[] order : List.of(new UUID[] { a, b }, new UUID[] { a, b, b }, new UUID[] { a, b, c, c },
                new UUID[] { a, b, UUID.randomUUID() }, new UUID[] { a, b, c, UUID.randomUUID() })) {
            JsonNode problem = expectProblem(reorder(planId, order), 422, "invalid_plan_step");
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/actionIds");
        }
        assertThat(savedPlans()).hasSize(3);
    }

    @ParameterizedTest
    @ValueSource(strings = { "{}", "{\"expectedPlanRevisionId\":null,\"actionIds\":[]}",
            "{\"expectedPlanRevisionId\":\"PLAN\",\"actionIds\":[]}",
            "{\"expectedPlanRevisionId\":\"PLAN\",\"actionIds\":[null]}",
            "{\"expectedPlanRevisionId\":\"PLAN\",\"actionIds\":\"a\"}" })
    void invalidOrderBodyIs422(String body) throws Exception {
        expectProblem(api.send(owner, put(orderPath(goalId)), body.replace("PLAN", planId.toString())), 422,
                "invalid_plan_step");
    }

    @Test
    void fr08Ac02SplittingKeepsTheStepAndInsertsTheSecondPartAfterIt() throws Exception {
        setState(b, "in_progress");
        actions.recordResult(owner, b, step(b).etag(), "result",
                new RecordResultRequest(Change.to("Đã thử."), Change.absent()));
        ActionResponse before = step(b);
        JsonNode body = EXAMPLES.at("/split/request/body");

        MockHttpServletResponse response = split(b, before.etag(), body.toString());
        JsonNode saved = expectSplit(response);

        assertThat(saved.propertyNames())
                .containsExactlyInAnyOrderElementsOf(EXAMPLES.at("/split/response/body").propertyNames());
        assertThat(saved.at("/first/id").asString()).isEqualTo(b.toString());
        assertThat(saved.at("/first/step")).isEqualTo(body.get("first"));
        assertThat(saved.at("/first/state").asString()).isEqualTo("in_progress");
        assertThat(saved.at("/first/position").asInt()).isEqualTo(2);
        assertThat(saved.at("/first/revisionNo").asInt()).isEqualTo(2);
        assertThat(saved.at("/first/latestResult")).isEqualTo(json.valueToTree(before.latestResult()));
        assertThat(saved.at("/second/step")).isEqualTo(body.get("second"));
        assertThat(saved.at("/second/state").asString()).isEqualTo("planned");
        assertThat(saved.at("/second/position").asInt()).isEqualTo(3);
        assertThat(saved.at("/second/revisionNo").asInt()).isEqualTo(1);
        assertThat(saved.at("/second/latestResult").isNull()).isTrue();
        assertThat(response.getHeader(HttpHeaders.ETAG)).isEqualTo(saved.at("/first/etag").asString())
                .isNotEqualTo(before.etag());
        assertThat(json.<JsonNode>valueToTree(step(b))).isEqualTo(saved.get("first"));
        assertThat(tasks()).containsExactly("1:a", "2:Dự đoán kết quả với 0 và 6.",
                "3:Chạy hai ca và giải thích phạm vi.", "4:c");
        assertThat(savedPlans()).hasSize(4);
    }

    @ParameterizedTest
    @CsvSource({ "planned, 200", "in_progress, 200", "blocked, 200", "paused, 200", "completed, 409", "skipped, 409" })
    void onlyAnOpenStepCanBeSplit(String state, int status) throws Exception {
        setState(b, state);

        MockHttpServletResponse response = split(b, step(b).etag(), splitBody().toString());

        if (status == 200) {
            assertThat(expectSplit(response).at("/first/state").asString()).isEqualTo(state);
        }
        else {
            expectProblem(response, 409, "invalid_transition");
            assertThat(tasks()).hasSize(3);
        }
    }

    @Test
    void doubleSubmitSplitsOnce() throws Exception {
        String tag = step(b).etag();

        List<MockHttpServletResponse> responses = Concurrently.run(2, () -> split(b, tag, splitBody().toString()));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(200, 412);
        assertThat(tasks()).containsExactly("1:a", "2:b1", "3:b2", "4:c");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "second | null | #/second",
            "first | {\"task\":\" \",\"expectedOutput\":\"x\",\"completionCondition\":\"y\"} | #/first/task",
            "second | {\"task\":\"x\",\"expectedOutput\":\"x\"} | #/second/completionCondition" })
    void invalidSplitIs422(String part, String value, String pointer) throws Exception {
        ObjectNode body = splitBody();
        body.set(part, json.readTree(value));

        JsonNode problem = expectProblem(split(b, step(b).etag(), body.toString()), 422, "invalid_plan_step");

        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        assertThat(tasks()).hasSize(3);
    }

    @Test
    void foreignAndUnknownTargetsLookTheSame() throws Exception {
        UUID otherOwner = accounts.create();
        String tag = step(b).etag();
        List<String> bodies = new ArrayList<>();

        for (UUID target : List.of(goalId, UUID.randomUUID())) {
            bodies.add(api.notFoundBody(api.send(otherOwner, put(orderPath(target)), orderBody(planId, c, b, a)),
                    CONTRACT));
        }
        for (UUID target : List.of(b, UUID.randomUUID())) {
            bodies.add(api.notFoundBody(api.send(otherOwner, post("/api/v1/actions/" + target + "/split")
                    .header(HttpHeaders.IF_MATCH, tag), splitBody().toString()), CONTRACT));
        }

        assertThat(bodies).hasSize(4).containsOnly(bodies.getFirst());
        assertThat(tasks()).containsExactly("1:a", "2:b", "3:c");
    }

    @Test
    void sessionIsRequired() throws Exception {
        expectProblem(api.send(put(orderPath(goalId)), orderBody(planId, c, b, a)), 401, "authentication_required");
        expectProblem(api.send(post("/api/v1/actions/" + b + "/split").header(HttpHeaders.IF_MATCH, "\"x\""),
                splitBody().toString()), 401, "authentication_required");
    }

    private UUID appendStep(String task) {
        StepAppendedResponse saved = plans.appendManualStep(owner, goalId, UUID.randomUUID().toString(),
                new AppendStepRequest(planId, new StepDraft(task, "output", "condition", Change.absent())));
        planId = saved.planRevisionId();
        return saved.actionId();
    }

    private void setState(UUID action, String state) {
        jdbc.sql("""
                update action set state = :state, paused_from = case when :state = 'paused' then 'planned' end
                where id = :id""").param("state", state).param("id", action).update();
    }

    private List<ActionResponse> steps() {
        return plans.listSteps(owner, goalId, null, null, 100).items();
    }

    private ActionResponse step(UUID action) {
        return steps().stream().filter(step -> step.id().equals(action)).findFirst().orElseThrow();
    }

    private List<String> tasks() {
        return steps().stream().map(step -> step.position() + ":" + step.step().task()).toList();
    }

    private List<String> savedPlans() {
        return jdbc.sql("""
                select plan.revision_no || ':' || string_agg(revision.task, ',' order by entry.position)
                from plan_revision plan
                    join plan_action entry on entry.plan_revision_id = plan.id
                    join action_revision revision on revision.id = entry.action_revision_id
                where plan.goal_id = :goal group by plan.revision_no order by plan.revision_no""")
                .param("goal", goalId).query(String.class).list();
    }

    private String orderPath(UUID goal) {
        return "/api/v1/goals/" + goal + "/actions/order";
    }

    private String orderBody(UUID plan, UUID... order) {
        ObjectNode body = json.createObjectNode().put("expectedPlanRevisionId", plan.toString());
        Arrays.stream(order).forEach(id -> body.withArray("actionIds").add(id.toString()));
        return body.toString();
    }

    private MockHttpServletResponse reorder(UUID plan, UUID... order) throws Exception {
        return api.send(owner, put(orderPath(goalId)), orderBody(plan, order));
    }

    private ObjectNode splitBody() {
        return (ObjectNode) json.readTree("""
                {"first":{"task":" b1 ","expectedOutput":"x","completionCondition":"y"},
                "second":{"task":"b2","expectedOutput":"x","completionCondition":"y","estimatedMinutes":10}}""");
    }

    private MockHttpServletResponse split(UUID action, String tag, String body) throws Exception {
        return api.send(owner, post("/api/v1/actions/" + action + "/split").header(HttpHeaders.IF_MATCH, tag), body);
    }

    private JsonNode expectOrder(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 200, CONTRACT, "PlanOrder");
    }

    private JsonNode expectSplit(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 200, CONTRACT, "ActionSplit");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }
}
