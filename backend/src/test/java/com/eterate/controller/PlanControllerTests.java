package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.request.CreateGoalRequest;
import com.eterate.service.GoalService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.ContractFixtures;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class PlanControllerTests {

    private static final String READ_CONTRACT = "uc05-actions";
    private static final String APPEND_CONTRACT = "uc05-progress";

    @Autowired
    MockMvc mvc;

    @Autowired
    ApiClient api;

    @Autowired
    JsonMapper json;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    MutableClock clock;

    @Autowired
    TestAccounts accounts;

    @Autowired
    GoalService goals;

    private UUID owner;
    private UUID goalId;

    @BeforeEach
    void setUp() {
        clock.reset();
        owner = accounts.create();
        goalId = createGoal(owner, "goal");
    }

    @Test
    void goalWithoutPlanHasNoSteps() throws Exception {
        JsonNode page = readPage("");

        assertThat(page.get("goalId").asString()).isEqualTo(goalId.toString());
        assertThat(page.get("planRevisionId").isNull()).isTrue();
        assertThat(page.get("items").size()).isZero();
        assertThat(page.get("nextCursor").isNull()).isTrue();
    }

    @Test
    void fr08Ac02ManualStepNeedsNoAssessmentAndMatchesTheContractExample() throws Exception {
        JsonNode example = ContractFixtures.read(APPEND_CONTRACT).at("/scenarios/append");
        JsonNode step = example.at("/request/body/step");

        JsonNode saved = expectSaved(append("key", body(null, step)));

        assertThat(saved.propertyNames()).containsExactlyInAnyOrderElementsOf(
                example.at("/response/body").propertyNames());
        assertThat(saved.get("goalId").asString()).isEqualTo(goalId.toString());
        assertThat(saved.get("previousPlanRevisionId").isNull()).isTrue();
        assertThat(saved.get("state").asString()).isEqualTo("planned");
        assertThat(saved.get("sourcePriority").isNull()).isTrue();
        assertThat(saved.get("step")).isEqualTo(step);

        JsonNode page = readPage("");
        JsonNode listed = page.at("/items/0");
        assertThat(page.get("planRevisionId")).isEqualTo(saved.get("planRevisionId"));
        assertThat(listed.get("id")).isEqualTo(saved.get("actionId"));
        assertThat(listed.get("position").asInt()).isEqualTo(1);
        assertThat(listed.get("revisionNo").asInt()).isEqualTo(1);
        assertThat(listed.get("step")).isEqualTo(step);
        assertThat(listed.get("updatedAt").asString()).isEqualTo("2026-12-20T10:00:00Z");
    }

    @Test
    void stepTextIsTrimmedAndMinutesAreKept() throws Exception {
        JsonNode saved = expectSaved(append("key", """
                {"expectedPlanRevisionId":null,"step":{"task":" a ","expectedOutput":"b\\n","completionCondition":"c",
                "estimatedMinutes":15}}"""));

        assertThat(saved.get("step")).isEqualTo(json.readTree("""
                {"task":"a","expectedOutput":"b","completionCondition":"c","estimatedMinutes":15}"""));
        assertThat(readPage("").at("/items/0/step")).isEqualTo(saved.get("step"));
    }

    @Test
    void fr08Ac06EachStepIsAppendedAndEarlierPlansSurvive() throws Exception {
        String goalTag = goals.get(owner, goalId).etag();
        JsonNode first = expectSaved(append("first", body(null, "a")));
        JsonNode firstListed = readPage("").at("/items/0");
        JsonNode second = expectSaved(append("second", body(plan(first), "b")));
        JsonNode third = expectSaved(append("third", body(plan(second), "c")));

        assertThat(second.get("previousPlanRevisionId")).isEqualTo(first.get("planRevisionId"));
        assertThat(third.get("previousPlanRevisionId")).isEqualTo(second.get("planRevisionId"));
        assertThat(tasks("")).containsExactly("1:a", "2:b", "3:c");
        assertThat(readPage("").at("/items/0")).isEqualTo(firstListed);
        assertThat(savedPlans()).containsExactly("1:a", "2:a,b", "3:a,b,c");
        assertThat(goals.get(owner, goalId).etag()).isEqualTo(goalTag);
    }

    @Test
    void outdatedExpectationIs409AndWritesNothing() throws Exception {
        expectProblem(append("early", body(UUID.randomUUID().toString(), "x")), 409, "plan_changed");
        JsonNode first = expectSaved(append("first", body(null, "a")));
        expectSaved(append("second", body(plan(first), "b")));

        expectProblem(append("retry", body(null, "x")), 409, "plan_changed");
        expectProblem(append("retry", body(plan(first), "x")), 409, "plan_changed");

        assertThat(tasks("")).containsExactly("1:a", "2:b");
        assertThat(savedPlans()).hasSize(2);
        assertThat(savedActionCount()).isEqualTo(2);
    }

    @Test
    void repeatedSubmitReturnsTheFirstResponseEvenAfterThePlanMovedOn() throws Exception {
        MockHttpServletResponse first = append("key", body(null, " a"));
        expectSaved(append("other", body(plan(expectSaved(first)), "b")));

        MockHttpServletResponse repeated = append("key", body(null, "a "));

        assertThat(repeated.getStatus()).isEqualTo(201);
        assertThat(repeated.getContentAsString()).isEqualTo(first.getContentAsString());
        assertThat(tasks("")).containsExactly("1:a", "2:b");
    }

    @Test
    void sameKeyWithAnotherStepExpectationOrGoalIs409() throws Exception {
        JsonNode saved = expectSaved(append("key", body(null, "a")));
        UUID otherGoal = createGoal(owner, "other");

        expectProblem(append("key", body(null, "b")), 409, "idempotency_conflict");
        expectProblem(append("key", body(plan(saved), "a")), 409, "idempotency_conflict");
        expectProblem(append(owner, otherGoal, "key", body(null, "a")), 409, "idempotency_conflict");
    }

    @Test
    void simultaneousSubmitsAppendOneStep() throws Exception {
        List<MockHttpServletResponse> responses = Concurrently.run(8, () -> append("key", body(null, "a")));

        for (MockHttpServletResponse response : responses) {
            assertThat(response.getStatus()).isEqualTo(201);
            assertThat(response.getContentAsString()).isEqualTo(responses.getFirst().getContentAsString());
        }
        assertThat(tasks("")).containsExactly("1:a");
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void twoTabsWithOneExpectationSaveOneStep(boolean firstPlan) throws Exception {
        String expected = firstPlan ? null : plan(expectSaved(append("start", body(null, "start"))));
        AtomicInteger tab = new AtomicInteger();

        List<MockHttpServletResponse> responses = Concurrently.run(2,
                () -> append("tab-" + tab.incrementAndGet(), body(expected, "a")));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(201, 409);
        assertThat(tasks("")).hasSize(firstPlan ? 1 : 2);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "task | \" \" | #/step/task",
            "task | null | #/step/task",
            "expectedOutput | \"\" | #/step/expectedOutput",
            "completionCondition | null | #/step/completionCondition",
            "estimatedMinutes | 0 | #/step/estimatedMinutes",
            "estimatedMinutes | null | #/step/estimatedMinutes",
            "estimatedMinutes | 1.5 | -",
            "estimatedMinutes | \"15\" | -",
            "estimatedMinutes | 99999999999 | -",
            "state | \"completed\" | -" })
    void invalidStepIs422(String field, String value, String pointer) throws Exception {
        ObjectNode body = (ObjectNode) json.readTree(body(null, "a"));
        ((ObjectNode) body.get("step")).set(field, json.readTree(value));

        JsonNode problem = expectProblem(append("key", body.toString()), 422, "invalid_plan_step");

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
        assertThat(tasks("")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = { "{}", "{\"expectedPlanRevisionId\":null}", "{\"expectedPlanRevisionId\":null,\"step\":null}",
            "{\"expectedPlanRevisionId\":null,\"step\":{\"task\":\"a\",\"expectedOutput\":\"b\"}}",
            "{\"step\":{\"task\":\"a\",\"expectedOutput\":\"b\",\"completionCondition\":\"c\"}}",
            "{\"expectedPlanRevisionId\":\"\",\"step\":{\"task\":\"a\",\"expectedOutput\":\"b\",\"completionCondition\":\"c\"}}",
            "{\"expectedPlanRevisionId\":null,\"priorityId\":null,\"step\":{\"task\":\"a\",\"expectedOutput\":\"b\",\"completionCondition\":\"c\"}}" })
    void incompleteOrUnknownBodyIs422(String body) throws Exception {
        expectProblem(append("key", body), 422, "invalid_plan_step");
    }

    @Test
    void brokenJsonOrKeyIs400() throws Exception {
        expectProblem(append("key", "{"), 400, "invalid_request");
        expectProblem(append("bad key", body(null, "a")), 400, "invalid_request");
        expectProblem(api.send(owner, post(path(goalId)), body(null, "a")), 400, "invalid_request");
    }

    @Test
    void stateFilterKeepsThePositionInTheWholePlan() throws Exception {
        String expected = null;
        for (String task : List.of("a", "b", "c", "d")) {
            expected = plan(expectSaved(append(task, body(expected, task))));
        }
        jdbc.sql("""
                update action set state = 'in_progress' where goal_id = :goal and current_revision_id in
                    (select id from action_revision where task in ('b', 'd'))""").param("goal", goalId).update();

        assertThat(tasks("limit=1")).containsExactly("1:a", "2:b", "3:c", "4:d");
        assertThat(tasks("limit=3")).containsExactly("1:a", "2:b", "3:c", "4:d");
        assertThat(tasks("state=in_progress&limit=1")).containsExactly("2:b", "4:d");
        assertThat(tasks("state=planned")).containsExactly("1:a", "3:c");
        JsonNode none = readPage("state=completed");
        assertThat(none.get("items").size()).isZero();
        assertThat(none.get("planRevisionId").asString()).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = { "state=done", "limit=0", "limit=101", "cursor=x", "cursor=e30" })
    void invalidQueryIs400(String query) throws Exception {
        api.expectProblem(api.send(owner, get(path(goalId) + "?" + query)), 400, "invalid_request", READ_CONTRACT);
    }

    @Test
    void foreignUnknownAndMalformedGoalsLookTheSame() throws Exception {
        JsonNode saved = expectSaved(append("key", body(null, "a")));
        UUID otherOwner = accounts.create();
        List<String> bodies = new ArrayList<>();

        for (String target : List.of(goalId.toString(), UUID.randomUUID().toString(), "g1")) {
            String path = "/api/v1/goals/" + target + "/actions";
            bodies.add(api.notFoundBody(api.send(otherOwner, get(path)), READ_CONTRACT));
            bodies.add(api.notFoundBody(api.send(otherOwner, post(path).header(ApiHeaders.IDEMPOTENCY_KEY, "key"),
                    body(plan(saved), "a")), APPEND_CONTRACT));
        }

        assertThat(bodies).hasSize(6).containsOnly(bodies.getFirst());
        assertThat(tasks("")).containsExactly("1:a");
    }

    @Test
    void databaseRejectsAStepFromAnotherGoalsPlan() throws Exception {
        UUID otherOwner = accounts.create();
        UUID otherGoal = createGoal(otherOwner, "goal");
        JsonNode mine = expectSaved(append("key", body(null, "a")));
        JsonNode theirs = expectSaved(append(otherOwner, otherGoal, "key", body(null, "b")));

        for (UUID linkGoal : List.of(goalId, otherGoal)) {
            assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.sql("""
                    insert into plan_action (plan_revision_id, position, goal_id, action_id, action_revision_id)
                    select cast(:plan as uuid), 2, :goal, id, current_revision_id
                    from action where id = cast(:action as uuid)""")
                    .param("plan", plan(mine)).param("goal", linkGoal)
                    .param("action", theirs.get("actionId").asString()).update());
        }
    }

    @Test
    void sessionIsRequired() throws Exception {
        expectProblem(mvc.perform(get(path(goalId))).andReturn().getResponse(), 401, "authentication_required");
    }

    private UUID createGoal(UUID user, String key) {
        return goals.create(user, key, new CreateGoalRequest("Kiểm thử", null, null, List.of())).goal().id();
    }

    private String path(UUID goal) {
        return "/api/v1/goals/" + goal + "/actions";
    }

    private String body(String expectedPlanId, String task) {
        return body(expectedPlanId, json.createObjectNode().put("task", task).put("expectedOutput", "output")
                .put("completionCondition", "condition"));
    }

    private String body(String expectedPlanId, JsonNode step) {
        return json.createObjectNode().put("expectedPlanRevisionId", expectedPlanId).set("step", step).toString();
    }

    private String plan(JsonNode saved) {
        return saved.get("planRevisionId").asString();
    }

    private MockHttpServletResponse append(String key, String body) throws Exception {
        return append(owner, goalId, key, body);
    }

    private MockHttpServletResponse append(UUID user, UUID goal, String key, String body) throws Exception {
        return api.send(user, post(path(goal)).header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private JsonNode readPage(String query) throws Exception {
        return api.expectBody(api.send(owner, get(path(goalId) + "?" + query)), 200, READ_CONTRACT, "ActionList");
    }

    private List<String> tasks(String query) throws Exception {
        return api.listAll(owner, path(goalId) + "?" + query, READ_CONTRACT, "ActionList").stream()
                .map(item -> item.get("position").asInt() + ":" + item.at("/step/task").asString()).toList();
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

    private int savedActionCount() {
        return jdbc.sql("select count(*) from action where goal_id = :goal").param("goal", goalId)
                .query(Integer.class).single();
    }

    private JsonNode expectSaved(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 201, APPEND_CONTRACT, "ActionAppended");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, APPEND_CONTRACT);
    }
}
