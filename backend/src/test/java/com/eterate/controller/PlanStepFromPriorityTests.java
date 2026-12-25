package com.eterate.controller;

import static com.eterate.support.TestAssessments.draft;
import static com.eterate.support.TestAssessments.partial;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.SelectPriorityRequest;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.dto.response.GapResponse;
import com.eterate.common.dto.response.PriorityResponse;
import com.eterate.service.EvidenceService;
import com.eterate.service.PriorityService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.ContractFixtures;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class PlanStepFromPriorityTests {

    private static final String CONTRACT = "uc04";
    private static final JsonNode STEP = ContractFixtures.read(CONTRACT).at("/saveStep/request/body/step");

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
    TestCriteria criteria;

    @Autowired
    TestAssessments assessments;

    @Autowired
    EvidenceService evidence;

    @Autowired
    PriorityService priorities;

    private UUID owner;
    private UUID criterion;
    private GoalSnapshot goal;
    private EvidenceResponse item;
    private List<GapResponse> gaps;
    private PriorityResponse priority;

    @BeforeEach
    void setUp() {
        clock.reset();
        owner = accounts.create();
        criterion = criteria.createPublishedVersion();
        UUID other = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion, other);
        item = assessments.createEvidence(owner, goal, "Gửi 0 và yêu cầu từ chối.");
        UUID revision = item.current().revisionId();
        UUID run = assessments.admitRun(owner, goal, List.of(revision), criterion, other);
        assessments.record(owner, run, draft(partial(criterion, revision), partial(other, revision)));
        UUID assessment = jdbc.sql("select id from assessment where run_id = :run").param("run", run)
                .query(UUID.class).single();
        gaps = priorities.listGaps(owner, assessment).items();
        priority = choose(gaps.getFirst(), null);
    }

    @Test
    void fr08Ac06StepKeepsThePriorityItCameFrom() throws Exception {
        String manual = planOf(expectSaved(save("manual", null, null)));

        JsonNode saved = expectSaved(save("key", priority.id(), manual));

        assertThat(saved.get("previousPlanRevisionId").asString()).isEqualTo(manual);
        assertThat(saved.get("state").asString()).isEqualTo("planned");
        assertThat(saved.get("step")).isEqualTo(STEP);
        assertThat(saved.get("sourcePriority")).isEqualTo(json.valueToTree(priority));
        List<JsonNode> steps = listSteps();
        assertThat(steps).hasSize(2);
        assertThat(steps.getFirst().get("sourcePriority").isNull()).isTrue();
        assertThat(steps.getLast().get("id")).isEqualTo(saved.get("actionId"));
        assertThat(steps.getLast().get("sourcePriority")).isEqualTo(saved.get("sourcePriority"));
    }

    @Test
    void laterChangesDoNotRewriteTheSource() throws Exception {
        JsonNode saved = expectSaved(save("key", priority.id(), null));
        choose(gaps.getLast(), priority.id());
        editEvidence();

        assertThat(listSteps().getFirst().get("sourcePriority")).isEqualTo(saved.get("sourcePriority"));
    }

    @Test
    void outdatedBasisBlocksTheStepButManualSavingStillWorks() throws Exception {
        editEvidence();

        expectProblem(save("key", priority.id(), null), 409, "assessment_changed");
        assertThat(listSteps()).isEmpty();

        assertThat(expectSaved(save("key", null, null)).get("sourcePriority").isNull()).isTrue();
        assertThat(listSteps()).hasSize(1);
    }

    @Test
    void replacedPriorityCannotBeUsed() throws Exception {
        PriorityResponse newer = choose(gaps.getLast(), priority.id());

        expectProblem(save("key", priority.id(), null), 409, "priority_changed");
        assertThat(listSteps()).isEmpty();
        expectSaved(save("key", newer.id(), null));
    }

    @Test
    void planChangedInAnotherTabIs409() throws Exception {
        String plan = planOf(expectSaved(save("first", null, null)));

        expectProblem(save("key", priority.id(), null), 409, "plan_changed");
        expectProblem(save("key", priority.id(), UUID.randomUUID().toString()), 409, "plan_changed");
        assertThat(listSteps()).hasSize(1);
        expectSaved(save("key", priority.id(), plan));
    }

    @Test
    void repeatedSubmitReturnsTheFirstResponse() throws Exception {
        MockHttpServletResponse first = save("key", priority.id(), null);
        expectSaved(first);
        choose(gaps.getLast(), priority.id());

        assertThat(save("key", priority.id(), null).getContentAsString()).isEqualTo(first.getContentAsString());
        expectProblem(save("key", null, null), 409, "idempotency_conflict");
        assertThat(listSteps()).hasSize(1);
    }

    @Test
    void keysOfTheTwoSavingRoutesAreSeparate() throws Exception {
        String plan = planOf(expectSaved(save("key", priority.id(), null)));
        ObjectNode body = json.createObjectNode().put("expectedPlanRevisionId", plan);
        body.set("step", STEP);

        api.expectBody(api.send(owner, post(path(goalId(), "actions")).header(ApiHeaders.IDEMPOTENCY_KEY, "key"),
                body.toString()), 201, "uc05-progress", "ActionAppended");

        assertThat(listSteps()).hasSize(2);
    }

    @Test
    void twoTabsSaveOneStep() throws Exception {
        AtomicInteger tab = new AtomicInteger();

        List<MockHttpServletResponse> responses = Concurrently.run(2,
                () -> save("tab-" + tab.incrementAndGet(), priority.id(), null));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(201, 409);
        assertThat(listSteps()).hasSize(1);
    }

    @Test
    void priorityOfAnotherGoalIs422() throws Exception {
        UUID other = assessments.createGoal(owner, criterion).goal().id();

        JsonNode problem = expectProblem(submit(owner, other.toString(), "key",
                body(priority.id().toString(), null)), 422, "invalid_plan_step");

        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/priorityId");
    }

    @Test
    void unreadablePrioritiesAndGoalsLookTheSame() throws Exception {
        UUID otherOwner = accounts.create();
        String otherGoal = assessments.createGoal(otherOwner, criterion).goal().id().toString();
        String mine = priority.id().toString();
        List<String> bodies = new ArrayList<>();
        for (String id : List.of(UUID.randomUUID().toString(), "pr1")) {
            bodies.add(api.notFoundBody(submit(owner, goalId(), "key", body(id, null)), CONTRACT));
        }
        bodies.add(api.notFoundBody(submit(otherOwner, otherGoal, "key", body(mine, null)), CONTRACT));
        for (String id : List.of(goalId(), UUID.randomUUID().toString(), "g1")) {
            bodies.add(api.notFoundBody(submit(otherOwner, id, "key", body(null, null)), CONTRACT));
        }

        assertThat(bodies).hasSize(6).containsOnly(bodies.getFirst());
        assertThat(listSteps()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = { "priorityId", "expectedPlanRevisionId", "step" })
    void everyFieldMustBePresent(String field) throws Exception {
        ObjectNode body = (ObjectNode) json.readTree(body(priority.id().toString(), null));
        body.remove(field);

        expectProblem(submit(owner, goalId(), "key", body.toString()), 422, "invalid_plan_step");
    }

    @Test
    void databaseRejectsASourceFromAnotherGoal() {
        UUID other = assessments.createGoal(owner, criterion).goal().id();

        assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.sql("""
                insert into action (id, owner_id, goal_id, state, source_priority_id, created_at, updated_at, version)
                values (gen_random_uuid(), :owner, :goal, 'planned', :priority, now(), now(), 0)""")
                .param("owner", owner).param("goal", other).param("priority", priority.id()).update());
    }

    @Test
    void sessionIsRequired() throws Exception {
        expectProblem(mvc.perform(post(path(goalId(), "plan-revisions"))).andReturn().getResponse(), 401,
                "authentication_required");
    }

    private PriorityResponse choose(GapResponse gap, UUID expected) {
        return priorities.select(owner, goal.goal().id(), UUID.randomUUID().toString(),
                new SelectPriorityRequest(gap.basis().gapId(), expected, "Lý do của tôi")).priority();
    }

    private void editEvidence() {
        evidence.update(owner, item.id(), item.etag(), new UpdateEvidenceRequest(Change.absent(), Change.to("Khác"),
                Change.absent(), Change.absent(), Change.absent(), Change.absent()));
    }

    private String goalId() {
        return goal.goal().id().toString();
    }

    private String path(String goal, String resource) {
        return "/api/v1/goals/" + goal + "/" + resource;
    }

    private String body(String priorityId, String expectedPlan) {
        ObjectNode body = json.createObjectNode().put("priorityId", priorityId)
                .put("expectedPlanRevisionId", expectedPlan);
        body.set("step", STEP);
        return body.toString();
    }

    private MockHttpServletResponse save(String key, UUID priorityId, String expectedPlan) throws Exception {
        return submit(owner, goalId(), key, body(priorityId == null ? null : priorityId.toString(), expectedPlan));
    }

    private MockHttpServletResponse submit(UUID user, String goal, String key, String body) throws Exception {
        return api.send(user, post(path(goal, "plan-revisions")).header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private List<JsonNode> listSteps() throws Exception {
        return api.listAll(owner, path(goalId(), "actions"), "uc05-actions", "ActionList");
    }

    private String planOf(JsonNode saved) {
        return saved.get("planRevisionId").asString();
    }

    private JsonNode expectSaved(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 201, CONTRACT, "PlanStepSaved");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }
}
