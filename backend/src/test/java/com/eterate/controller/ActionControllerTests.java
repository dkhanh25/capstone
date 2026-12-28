package com.eterate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.AppendStepRequest;
import com.eterate.common.dto.request.StepDraft;
import com.eterate.common.dto.response.StepAppendedResponse;
import com.eterate.service.PlanService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.ContractFixtures;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class ActionControllerTests {

    private static final String CONTRACT = "uc05-actions";
    private static final String RESULT_CONTRACT = "uc05-progress";
    private static final String NOTE = "{\"note\":\"Ca 0 bị từ chối.\"}";
    private static final String COMPLETE = "{\"event\":\"complete\",\"result\":" + NOTE + "}";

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
    TestAssessments assessments;

    @Autowired
    PlanService plans;

    private UUID owner;
    private GoalSnapshot goal;
    private UUID planId;
    private UUID first;
    private UUID action;

    @BeforeEach
    void setUp() {
        clock.reset();
        owner = accounts.create();
        goal = assessments.createGoal(owner);
        first = appendStep("a");
        action = appendStep("b");
    }

    @Test
    void fr08Ac02EditAppendsAPlanRevisionAndKeepsTheOthers() throws Exception {
        JsonNode example = ContractFixtures.read(CONTRACT).at("/scenarios/update/response/body");
        JsonNode before = step(action);

        MockHttpServletResponse response = update(action, tag(before),
                "{\"task\":\" b2 \",\"estimatedMinutes\":10}");
        JsonNode changed = expectChanged(response);

        assertThat(changed.propertyNames()).containsExactlyInAnyOrderElementsOf(example.propertyNames());
        assertThat(changed.get("action").propertyNames())
                .containsExactlyInAnyOrderElementsOf(example.get("action").propertyNames());
        assertThat(changed.at("/action/step")).isEqualTo(json.readTree("""
                {"task":"b2","expectedOutput":"output","completionCondition":"condition","estimatedMinutes":10}"""));
        assertThat(changed.at("/action/revisionNo").asInt()).isEqualTo(2);
        assertThat(changed.at("/action/position").asInt()).isEqualTo(2);
        assertThat(changed.at("/action/state")).isEqualTo(before.get("state"));
        assertThat(changed.get("planRevisionId").asString()).isNotEqualTo(planId.toString());
        assertThat(response.getHeader(HttpHeaders.ETAG)).isEqualTo(tag(changed.get("action")))
                .isNotEqualTo(tag(before));
        assertThat(step(action)).isEqualTo(changed.get("action"));
        assertThat(savedPlans()).containsExactly("1:a", "2:a,b", "3:a,b2");
    }

    @Test
    void fr08Ac04EditKeepsTheStateAndTheResultOfTheEarlierContent() throws Exception {
        expectChanged(transition(event("start")));
        JsonNode result = expectResult(record("key", NOTE));

        JsonNode edited = expectChanged(update(action, currentTag(), "{\"task\":\"b2\"}")).get("action");

        assertThat(edited.get("state").asString()).isEqualTo("in_progress");
        assertThat(edited.get("latestResult")).isEqualTo(result);
        assertThat(edited.get("latestResult").get("actionRevisionId")).isNotEqualTo(edited.get("revisionId"));
    }

    @Test
    void staleTagIs412AndWritesNothing() throws Exception {
        String old = currentTag();
        expectChanged(update(action, old, "{\"task\":\"b2\"}"));

        expectProblem(update(action, old, "{\"task\":\"b3\"}"), 412, "stale_revision");
        expectProblem(transition(old, event("start")), 412, "stale_revision");
        expectProblem(transition(old, COMPLETE), 412, "stale_revision");
        expectResultProblem(record(old, "key", NOTE), 412, "stale_revision");

        assertThat(savedPlans()).containsExactly("1:a", "2:a,b", "3:a,b2");
        assertThat(count("action_result")).isZero();
        assertThat(count("action_transition")).isZero();
    }

    @Test
    void twoTabsEditingOneStepSaveOnce() throws Exception {
        String tag = currentTag();

        List<MockHttpServletResponse> responses = Concurrently.run(2,
                () -> update(action, tag, "{\"task\":\"x\"}"));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(200, 412);
        assertThat(savedPlans()).hasSize(3);
    }

    @Test
    void twoTabsEditingDifferentStepsKeepBothEdits() throws Exception {
        List<UUID> targets = List.of(first, action);
        List<String> tags = List.of(tag(step(first)), tag(step(action)));
        AtomicInteger tab = new AtomicInteger();

        List<MockHttpServletResponse> responses = Concurrently.run(2, () -> {
            int index = tab.getAndIncrement();
            return update(targets.get(index), tags.get(index), "{\"task\":\"edited\"}");
        });

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsOnly(200);
        assertThat(savedPlans()).hasSize(4).last().isEqualTo("4:edited,edited");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "{} | -",
            "{\"task\":\" \"} | #/task",
            "{\"task\":null} | #/task",
            "{\"expectedOutput\":\"\"} | #/expectedOutput",
            "{\"completionCondition\":null} | #/completionCondition",
            "{\"estimatedMinutes\":0} | #/estimatedMinutes",
            "{\"estimatedMinutes\":null} | #/estimatedMinutes",
            "{\"state\":\"completed\"} | -" })
    void invalidEditIs422(String body, String pointer) throws Exception {
        JsonNode problem = expectProblem(update(action, currentTag(), body), 422, "invalid_plan_step");

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
        assertThat(savedPlans()).hasSize(2);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "planned | start,pause,complete,skip",
            "in_progress | block,pause,complete",
            "blocked | continue,pause",
            "paused | resume",
            "completed | reopen",
            "skipped | reopen" })
    void st02OnlyTheListedEventsAreAllowed(String state, String allowed) throws Exception {
        for (String event : List.of("start", "block", "continue", "pause", "resume", "complete", "skip", "reopen")) {
            UUID step = appendStep(event);
            setState(step, state);
            MockHttpServletResponse response = transition(step, tag(step(step)), bodyFor(event));

            if (List.of(allowed.split(",")).contains(event)) {
                assertThat(expectChanged(response).at("/action/state").asString()).isNotEqualTo(state);
            }
            else {
                expectProblem(response, 409, "invalid_transition");
                assertThat(step(step).get("state").asString()).isEqualTo(state);
            }
        }
    }

    @Test
    void fr08Ac04CompletingStoresTheResultAndLeavesThePlanAlone() throws Exception {
        expectChanged(transition(event("start")));

        JsonNode changed = expectChanged(transition("{\"event\":\"complete\",\"result\":{\"note\":\" Đã xong. \"}}"));

        assertThat(changed.get("planRevisionId").asString()).isEqualTo(planId.toString());
        assertThat(changed.at("/action/state").asString()).isEqualTo("completed");
        assertThat(changed.at("/action/latestResult/note").asString()).isEqualTo("Đã xong.");
        assertThat(changed.at("/action/latestResult/evidenceRevisionId").isNull()).isTrue();
        assertThat(changed.at("/action/latestResult/actionRevisionId")).isEqualTo(changed.at("/action/revisionId"));
        assertThat(changed.at("/action/latestResult/recordedAt").asString()).isEqualTo("2026-12-20T10:00:00Z");
        assertThat(savedPlans()).hasSize(2);
        assertThat(savedTransitions()).containsExactly("start:planned>in_progress", "complete:in_progress>completed");
    }

    @Test
    void workDoneElsewhereCanBeCompletedWithEvidence() throws Exception {
        UUID revision = assessments.createEvidence(owner, goal, "assert not is_valid(0)").current().revisionId();

        JsonNode changed = expectChanged(transition("""
                {"event":"complete","result":{"evidenceRevisionId":"%s"}}""".formatted(revision)));

        assertThat(changed.at("/action/latestResult/evidenceRevisionId").asString()).isEqualTo(revision.toString());
        assertThat(changed.at("/action/latestResult/note").isNull()).isTrue();
    }

    @Test
    void savedResultCompletesTheStepWithoutASecondResult() throws Exception {
        JsonNode result = expectResult(record("key", NOTE));

        JsonNode changed = expectChanged(transition(completeWith(result)));

        assertThat(changed.at("/action/state").asString()).isEqualTo("completed");
        assertThat(changed.at("/action/latestResult")).isEqualTo(result);
        assertThat(count("action_result")).isEqualTo(1);
    }

    @Test
    void savedResultMustBelongToTheCurrentContentOfThisStep() throws Exception {
        JsonNode result = expectResult(record("key", NOTE));

        expectProblem(transition(first, tag(step(first)), completeWith(result)), 404, "resource_not_found");
        expectChanged(update(action, currentTag(), "{\"task\":\"b2\"}"));
        expectProblem(transition(completeWith(result)), 422, "result_required");
        assertThat(step(action).get("state").asString()).isEqualTo("planned");
    }

    @Test
    void pausingRemembersTheObstacleAndResumingReturnsToIt() throws Exception {
        expectChanged(transition(event("start")));
        JsonNode blocked = expectChanged(transition("{\"event\":\"block\",\"reason\":\" Chưa cài được. \"}"));
        assertThat(blocked.at("/action/stateReason").asString()).isEqualTo("Chưa cài được.");

        JsonNode paused = expectChanged(transition(event("pause")));
        assertThat(paused.at("/action/state").asString()).isEqualTo("paused");
        assertThat(paused.at("/action/stateReason").isNull()).isTrue();
        assertThat(step(action)).isEqualTo(paused.get("action"));

        JsonNode resumed = expectChanged(transition(event("resume")));
        assertThat(resumed.at("/action/state").asString()).isEqualTo("blocked");
        assertThat(resumed.at("/action/stateReason").asString()).isEqualTo("Chưa cài được.");

        JsonNode continued = expectChanged(transition(event("continue")));
        assertThat(continued.at("/action/state").asString()).isEqualTo("in_progress");
        assertThat(continued.at("/action/stateReason").isNull()).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = { "planned", "in_progress" })
    void resumingReturnsToTheStateBeforeThePause(String origin) throws Exception {
        setState(action, origin);
        expectChanged(transition(event("pause")));

        assertThat(expectChanged(transition(event("resume"))).at("/action/state").asString()).isEqualTo(origin);
    }

    @Test
    void fr08Ac04ReopeningKeepsEarlierResultsAndSkips() throws Exception {
        expectChanged(transition("{\"event\":\"skip\",\"reason\":\"Đã học ở lớp.\"}"));
        JsonNode reopened = expectChanged(transition(event("reopen")));
        assertThat(reopened.at("/action/state").asString()).isEqualTo("planned");
        assertThat(reopened.at("/action/stateReason").isNull()).isTrue();

        expectChanged(transition(COMPLETE));
        JsonNode again = expectChanged(transition(event("reopen")));
        assertThat(again.at("/action/latestResult/note").asString()).isEqualTo("Ca 0 bị từ chối.");
        expectChanged(transition("{\"event\":\"complete\",\"result\":{\"note\":\"Lần hai.\"}}"));

        assertThat(count("action_result")).isEqualTo(2);
        assertThat(savedTransitions()).containsExactly("skip:planned>skipped", "reopen:skipped>planned",
                "complete:planned>completed", "reopen:completed>planned", "complete:planned>completed");
        assertThat(jdbc.sql("select reason from action_transition where event = 'skip' and action_id = :action")
                .param("action", action).query(String.class).single()).isEqualTo("Đã học ở lớp.");
    }

    @Test
    void doubleSubmitCompletesOnce() throws Exception {
        String tag = currentTag();

        List<MockHttpServletResponse> responses = Concurrently.run(4, () -> transition(tag, COMPLETE));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus)
                .containsExactlyInAnyOrder(200, 412, 412, 412);
        assertThat(count("action_result")).isEqualTo(1);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "{} | invalid_input | #/event",
            "{\"event\":null} | invalid_input | #/event",
            "{\"event\":\"finish\"} | invalid_input | -",
            "{\"event\":\"block\"} | invalid_input | #/reason",
            "{\"event\":\"block\",\"reason\":\" \"} | invalid_input | #/reason",
            "{\"event\":\"skip\",\"reason\":null} | invalid_input | #/reason",
            "{\"event\":\"start\",\"reason\":\"x\"} | invalid_input | #/reason",
            "{\"event\":\"start\",\"result\":{\"note\":\"x\"}} | invalid_input | #/result",
            "{\"event\":\"start\",\"resultId\":\"01890000-0000-7000-8000-000000000000\"} | invalid_input | #/resultId",
            "{\"event\":\"complete\"} | result_required | -",
            "{\"event\":\"complete\",\"result\":{}} | result_required | -",
            "{\"event\":\"complete\",\"result\":null} | invalid_input | #/result",
            "{\"event\":\"complete\",\"resultId\":null} | invalid_input | #/resultId",
            "{\"event\":\"complete\",\"result\":{\"note\":\" \"}} | invalid_input | #/result/note",
            "{\"event\":\"complete\",\"result\":{\"note\":\"x\",\"evidenceRevisionId\":null}}"
                    + " | invalid_input | #/result/evidenceRevisionId",
            "{\"event\":\"complete\",\"result\":{\"note\":\"x\"},\"resultId\":\"01890000-0000-7000-8000-000000000000\"}"
                    + " | invalid_input | #/resultId",
            "{\"event\":\"start\",\"extra\":1} | invalid_input | -" })
    void invalidTransitionBodyIs422(String body, String code, String pointer) throws Exception {
        JsonNode problem = expectProblem(transition(body), 422, code);

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
        assertThat(step(action).get("state").asString()).isEqualTo("planned");
    }

    @ParameterizedTest
    @ValueSource(strings = { "planned", "in_progress", "blocked" })
    void savingAResultKeepsTheStateAndChangesTheTag(String state) throws Exception {
        JsonNode example = ContractFixtures.read(RESULT_CONTRACT).at("/scenarios/result/response/body");
        setState(action, state);
        String before = currentTag();

        MockHttpServletResponse response = record("key", "{\"note\":\" Ca 6 bị từ chối. \"}");
        JsonNode result = expectResult(response);

        JsonNode listed = step(action);
        assertThat(result.propertyNames()).containsExactlyInAnyOrderElementsOf(example.propertyNames());
        assertThat(result.get("note").asString()).isEqualTo("Ca 6 bị từ chối.");
        assertThat(listed.get("latestResult")).isEqualTo(result);
        assertThat(listed.get("state").asString()).isEqualTo(state);
        assertThat(response.getHeader(HttpHeaders.ETAG)).isEqualTo(tag(listed)).isNotEqualTo(before);
        assertThat(count("action_transition")).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = { "paused", "completed", "skipped" })
    void resultNeedsAnActiveStep(String state) throws Exception {
        setState(action, state);

        expectResultProblem(record("key", NOTE), 409, "invalid_transition");
        assertThat(count("action_result")).isZero();
    }

    @Test
    void repeatedResultReturnsTheFirstResponse() throws Exception {
        String tag = currentTag();
        MockHttpServletResponse saved = record(tag, "key", NOTE);
        expectChanged(transition(COMPLETE));

        MockHttpServletResponse repeated = record(tag, "key", "{\"note\":\"Ca 0 bị từ chối. \"}");

        assertThat(repeated.getStatus()).isEqualTo(201);
        assertThat(repeated.getContentAsString()).isEqualTo(saved.getContentAsString());
        assertThat(repeated.getHeader(HttpHeaders.ETAG)).isEqualTo(saved.getHeader(HttpHeaders.ETAG));
        assertThat(count("action_result")).isEqualTo(2);
        expectResultProblem(record(tag, "key", "{\"note\":\"Khác\"}"), 409, "idempotency_conflict");
    }

    @Test
    void simultaneousSubmitsSaveOneResult() throws Exception {
        String tag = currentTag();

        List<MockHttpServletResponse> responses = Concurrently.run(4, () -> record(tag, "key", NOTE));

        for (MockHttpServletResponse response : responses) {
            assertThat(response.getStatus()).isEqualTo(201);
            assertThat(response.getContentAsString()).isEqualTo(responses.getFirst().getContentAsString());
        }
        assertThat(count("action_result")).isEqualTo(1);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "{} | result_required",
            "{\"note\":\"\"} | invalid_input",
            "{\"note\":null} | invalid_input",
            "{\"note\":\"x\",\"state\":\"completed\"} | invalid_input" })
    void invalidResultIs422(String body, String code) throws Exception {
        expectResultProblem(record("key", body), 422, code);
    }

    @Test
    void evidenceOutsideTheGoalCannotBeUsed() throws Exception {
        UUID otherOwner = accounts.create();
        GoalSnapshot otherGoal = assessments.createGoal(owner);
        List<String> bodies = new ArrayList<>();

        for (UUID revision : List.of(UUID.randomUUID(),
                assessments.createEvidence(owner, otherGoal, "x").current().revisionId(),
                assessments.createEvidence(otherOwner, assessments.createGoal(otherOwner), "x").current()
                        .revisionId())) {
            String result = "{\"evidenceRevisionId\":\"" + revision + "\"}";
            bodies.add(api.notFoundBody(record("key", result), RESULT_CONTRACT));
            bodies.add(api.notFoundBody(transition("{\"event\":\"complete\",\"result\":" + result + "}"), CONTRACT));
        }

        assertThat(bodies).hasSize(6).containsOnly(bodies.getFirst());
        assertThat(step(action).get("state").asString()).isEqualTo("planned");
    }

    @Test
    void foreignUnknownAndMalformedStepsLookTheSame() throws Exception {
        UUID otherOwner = accounts.create();
        String tag = currentTag();
        List<String> bodies = new ArrayList<>();

        for (String target : List.of(action.toString(), UUID.randomUUID().toString(), "a1")) {
            String path = "/api/v1/actions/" + target;
            bodies.add(api.notFoundBody(api.send(otherOwner, ifMatch(patch(path), tag), "{\"task\":\"x\"}"), CONTRACT));
            bodies.add(api.notFoundBody(api.send(otherOwner, ifMatch(post(path + "/transitions"), tag),
                    event("start")), CONTRACT));
            bodies.add(api.notFoundBody(api.send(otherOwner, ifMatch(post(path + "/results"), tag)
                    .header(ApiHeaders.IDEMPOTENCY_KEY, "key"), NOTE), RESULT_CONTRACT));
        }

        assertThat(bodies).hasSize(9).containsOnly(bodies.getFirst());
        assertThat(currentTag()).isEqualTo(tag);
    }

    @Test
    void missingOrMalformedHeadersAre400() throws Exception {
        String path = "/api/v1/actions/" + action;
        expectProblem(api.send(owner, patch(path), "{\"task\":\"x\"}"), 400, "invalid_request");
        expectProblem(update(action, "a1-1", "{\"task\":\"x\"}"), 400, "invalid_request");
        expectProblem(transition("W/\"1\"", event("start")), 400, "invalid_request");
        expectProblem(transition("{"), 400, "invalid_request");
        expectResultProblem(record("bad key", NOTE), 400, "invalid_request");
        expectResultProblem(api.send(owner, ifMatch(post(path + "/results"), currentTag()), NOTE), 400,
                "invalid_request");
    }

    @Test
    void sessionIsRequired() throws Exception {
        MockHttpServletRequestBuilder request = ifMatch(patch("/api/v1/actions/" + action), currentTag());
        expectProblem(mvc.perform(request).andReturn().getResponse(), 401, "authentication_required");
    }

    private UUID appendStep(String task) {
        StepAppendedResponse saved = plans.appendManualStep(owner, goal.goal().id(), UUID.randomUUID().toString(),
                new AppendStepRequest(planId, new StepDraft(task, "output", "condition", Change.absent())));
        planId = saved.planRevisionId();
        return saved.actionId();
    }

    private void setState(UUID step, String state) {
        jdbc.sql("""
                update action set state = :state, paused_from = case when :state = 'paused' then 'planned' end
                where id = :id""").param("state", state).param("id", step).update();
    }

    private String event(String event) {
        return "{\"event\":\"" + event + "\"}";
    }

    private String bodyFor(String event) {
        return switch (event) {
            case "block" -> "{\"event\":\"block\",\"reason\":\"x\"}";
            case "complete" -> COMPLETE;
            default -> event(event);
        };
    }

    private String completeWith(JsonNode result) {
        return "{\"event\":\"complete\",\"resultId\":\"" + result.get("id").asString() + "\"}";
    }

    private MockHttpServletRequestBuilder ifMatch(MockHttpServletRequestBuilder request, String tag) {
        return request.header(HttpHeaders.IF_MATCH, tag);
    }

    private MockHttpServletResponse update(UUID step, String tag, String body) throws Exception {
        return api.send(owner, ifMatch(patch("/api/v1/actions/" + step), tag), body);
    }

    private MockHttpServletResponse transition(String body) throws Exception {
        return transition(currentTag(), body);
    }

    private MockHttpServletResponse transition(String tag, String body) throws Exception {
        return transition(action, tag, body);
    }

    private MockHttpServletResponse transition(UUID step, String tag, String body) throws Exception {
        return api.send(owner, ifMatch(post("/api/v1/actions/" + step + "/transitions"), tag), body);
    }

    private MockHttpServletResponse record(String key, String body) throws Exception {
        return record(currentTag(), key, body);
    }

    private MockHttpServletResponse record(String tag, String key, String body) throws Exception {
        return api.send(owner, ifMatch(post("/api/v1/actions/" + action + "/results"), tag)
                .header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private JsonNode step(UUID step) throws Exception {
        JsonNode page = api.expectBody(api.send(owner, get("/api/v1/goals/" + goal.goal().id() + "/actions?limit=100")),
                200, CONTRACT, "ActionList");
        for (JsonNode item : page.get("items")) {
            if (item.get("id").asString().equals(step.toString())) {
                return item;
            }
        }
        throw new AssertionError("Step is not in the plan");
    }

    private String tag(JsonNode step) {
        return step.get("etag").asString();
    }

    private String currentTag() throws Exception {
        return tag(step(action));
    }

    private List<String> savedPlans() {
        return jdbc.sql("""
                select plan.revision_no || ':' || string_agg(revision.task, ',' order by entry.position)
                from plan_revision plan
                    join plan_action entry on entry.plan_revision_id = plan.id
                    join action_revision revision on revision.id = entry.action_revision_id
                where plan.goal_id = :goal group by plan.revision_no order by plan.revision_no""")
                .param("goal", goal.goal().id()).query(String.class).list();
    }

    private List<String> savedTransitions() {
        return jdbc.sql("""
                select event || ':' || from_state || '>' || to_state from action_transition
                where action_id = :action order by id""").param("action", action).query(String.class).list();
    }

    private int count(String table) {
        return jdbc.sql("select count(*) from " + table + " where owner_id = :owner").param("owner", owner)
                .query(Integer.class).single();
    }

    private JsonNode expectChanged(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 200, CONTRACT, "ActionChanged");
    }

    private JsonNode expectResult(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 201, RESULT_CONTRACT, "ActionResult");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }

    private JsonNode expectResultProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, RESULT_CONTRACT);
    }
}
