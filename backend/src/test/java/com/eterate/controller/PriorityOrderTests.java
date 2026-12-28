package com.eterate.controller;

import static com.eterate.support.TestAssessments.criterion;
import static com.eterate.support.TestAssessments.draft;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.eterate.common.dto.Change;
import com.eterate.common.dto.ConditionDraft;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.SavePlanStepRequest;
import com.eterate.common.dto.request.SelectPriorityRequest;
import com.eterate.common.dto.request.StepDraft;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.dto.response.StepAppendedResponse;
import com.eterate.common.enums.Finding;
import com.eterate.service.EvidenceService;
import com.eterate.service.PlanService;
import com.eterate.service.PriorityService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.ContractFixtures;
import com.eterate.support.IntegrationTest;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import com.eterate.support.TestCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class PriorityOrderTests {

    private static final String CONTRACT = "uc04";
    private static final StepDraft STEP = new StepDraft("task", "output", "condition", Change.absent());

    @Autowired
    ApiClient api;

    @Autowired
    JsonMapper json;

    @Autowired
    JdbcClient jdbc;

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

    @Autowired
    PlanService plans;

    private UUID owner;
    private UUID criterion;
    private GoalSnapshot goal;
    private EvidenceResponse item;
    private List<UUID> gaps;

    @BeforeEach
    void setUp() {
        owner = accounts.create();
        criterion = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion);
        item = assessments.createEvidence(owner, goal, "Gửi 0 và yêu cầu từ chối.");
        gaps = assess(item.current().revisionId());
    }

    @Test
    void goalWithoutPriorityHasAnEmptyOrder() throws Exception {
        JsonNode order = readOrder();

        assertThat(order.get("goalId").asString()).isEqualTo(goalId().toString());
        assertThat(order.get("items").size()).isZero();
        assertThat(order.get("basePlanRevisionId").isNull()).isTrue();
    }

    @Test
    void fr07Ac03FirstGapOfTheOrderBecomesTheCurrentPriority() throws Exception {
        JsonNode example = ContractFixtures.read(CONTRACT).at("/scenarios/saveOrder/response/body");

        JsonNode saved = expectOrder(save(null, gaps.get(1), gaps.get(2), gaps.get(0)));

        assertThat(saved.propertyNames()).containsExactlyInAnyOrderElementsOf(example.propertyNames());
        assertThat(saved.at("/items/0").propertyNames())
                .containsExactlyInAnyOrderElementsOf(example.at("/items/0").propertyNames());
        assertThat(conditions(saved)).containsExactly("R2", "R3", "R1");
        assertThat(saved.at("/items/0/reason").asString()).isEqualTo("Lý do 0");
        assertThat(saved.at("/items/2/currentness").asString()).isEqualTo("current");
        assertThat(readOrder()).isEqualTo(saved);

        JsonNode swapped = expectOrder(save(currentId(saved), gaps.get(0), gaps.get(1)));
        assertThat(conditions(swapped)).containsExactly("R1", "R2");
        assertThat(readOrder()).isEqualTo(swapped);
    }

    @Test
    void orderLeavesThePlanAndTheSourceOfSavedStepsAlone() throws Exception {
        UUID selected = select(gaps.get(0), null);
        StepAppendedResponse step = plans.saveStep(owner, goalId(), "step",
                new SavePlanStepRequest(selected, null, STEP, null));

        JsonNode saved = expectOrder(save(selected.toString(), gaps.get(1), gaps.get(0)));

        assertThat(saved.get("basePlanRevisionId").asString()).isEqualTo(step.planRevisionId().toString());
        assertThat(plans.listSteps(owner, goalId(), null, null, 20).items().getFirst().sourcePriority())
                .isEqualTo(step.sourcePriority());
        assertThat(plans.saveStep(owner, goalId(), "next", new SavePlanStepRequest(
                UUID.fromString(currentId(saved)), step.planRevisionId(), STEP, null)).sourcePriority().basis().gapId())
                .isEqualTo(gaps.get(1));
    }

    @Test
    void choosingOnePriorityMovesItToTheFront() throws Exception {
        JsonNode saved = expectOrder(save(null, gaps.get(0), gaps.get(1)));

        UUID chosen = select(gaps.get(2), currentId(saved));
        assertThat(conditions(readOrder())).containsExactly("R3", "R1", "R2");

        select(gaps.get(1), chosen.toString());
        assertThat(conditions(readOrder())).containsExactly("R2", "R3", "R1");
    }

    @Test
    void fr07Ac02OutdatedPrioritiesStayVisibleUntilANewChoice() throws Exception {
        JsonNode saved = expectOrder(save(null, gaps.get(0), gaps.get(1)));
        EvidenceResponse edited = evidence.update(owner, item.id(), item.etag(), new UpdateEvidenceRequest(
                Change.absent(), Change.to("Gửi 6."), Change.absent(), Change.absent(), Change.absent(),
                Change.absent()));

        assertThat(readOrder().get("items")).hasSize(2)
                .allSatisfy(entry -> assertThat(entry.get("currentness").asString()).isEqualTo("stale"));
        expectProblem(save(currentId(saved), gaps.get(1), gaps.get(0)), 409, "assessment_changed");

        List<UUID> newer = assess(edited.current().revisionId());
        select(newer.get(1), currentId(saved));
        assertThat(conditions(readOrder())).containsExactly("R2");
    }

    @Test
    void orderChangedInAnotherTabIs409() throws Exception {
        JsonNode saved = expectOrder(save(null, gaps.get(0), gaps.get(1), gaps.get(2)));
        JsonNode newer = expectOrder(save(currentId(saved), gaps.get(0), gaps.get(2), gaps.get(1)));

        expectProblem(save(null, gaps.get(1)), 409, "priority_changed");
        expectProblem(save(currentId(saved), gaps.get(1)), 409, "priority_changed");

        assertThat(readOrder()).isEqualTo(newer);
    }

    @Test
    void twoTabsSavingAtOnceKeepOneOrder() throws Exception {
        List<MockHttpServletResponse> responses = Concurrently.run(2, () -> save(null, gaps.get(0), gaps.get(1)));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(200, 409);
        assertThat(jdbc.sql("select count(*) from priority_selection where goal_id = :goal")
                .param("goal", goalId()).query(Integer.class).single()).isEqualTo(2);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "{} | -",
            "{\"expectedPriorityId\":null,\"items\":[]} | #/items",
            "{\"expectedPriorityId\":null,\"items\":null} | #/items",
            "{\"expectedPriorityId\":null,\"items\":[null]} | #/items/0",
            "{\"items\":[{\"gapId\":\"GAP\",\"reason\":\"x\"}]} | -",
            "{\"expectedPriorityId\":null,\"items\":[{\"gapId\":\"GAP\",\"reason\":\" \"}]} | #/items/0/reason",
            "{\"expectedPriorityId\":null,\"items\":[{\"reason\":\"x\"}]} | #/items/0/gapId",
            "{\"expectedPriorityId\":null,\"items\":[{\"gapId\":\"GAP\",\"reason\":\"x\"},"
                    + "{\"gapId\":\"GAP\",\"reason\":\"y\"}]} | #/items/1/gapId" })
    void invalidOrderIs422(String body, String pointer) throws Exception {
        JsonNode problem = expectProblem(api.send(owner, put(path(goalId())),
                body.replace("GAP", gaps.getFirst().toString())), 422, "invalid_priority");

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
        assertThat(readOrder().get("items").size()).isZero();
    }

    @Test
    void gapOfAnotherGoalIs422AndForeignOnesAre404() throws Exception {
        UUID otherOwner = accounts.create();
        UUID otherGoal = assessments.createGoal(owner).goal().id();
        UUID foreignGoal = assessments.createGoal(otherOwner).goal().id();
        List<String> bodies = new ArrayList<>();

        JsonNode problem = expectProblem(api.send(owner, put(path(otherGoal)), body(null, gaps.get(0))), 422,
                "invalid_priority");
        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/items/0/gapId");
        bodies.add(api.notFoundBody(save(null, gaps.get(0), UUID.randomUUID()), CONTRACT));
        bodies.add(api.notFoundBody(api.send(otherOwner, put(path(foreignGoal)), body(null, gaps.get(0))), CONTRACT));
        for (UUID target : List.of(goalId(), UUID.randomUUID())) {
            bodies.add(api.notFoundBody(api.send(otherOwner, get(path(target))), CONTRACT));
            bodies.add(api.notFoundBody(api.send(otherOwner, put(path(target)), body(null, gaps.get(0))), CONTRACT));
        }

        assertThat(bodies).hasSize(6).containsOnly(bodies.getFirst());
        assertThat(readOrder().get("items").size()).isZero();
    }

    @Test
    void sessionIsRequired() throws Exception {
        expectProblem(api.send(get(path(goalId()))), 401, "authentication_required");
        expectProblem(api.send(put(path(goalId())), body(null, gaps.get(0))), 401, "authentication_required");
    }

    private List<UUID> assess(UUID revision) {
        UUID run = assessments.admitRun(owner, goal, List.of(revision), criterion);
        assessments.record(owner, run, draft(criterion(criterion,
                new ConditionDraft("R1", Finding.MISSING, "Thiếu đầu vào.", List.of()),
                new ConditionDraft("R2", Finding.MISSING, "Thiếu assertion.", List.of()),
                new ConditionDraft("R3", Finding.MISSING, "Thiếu giới hạn.", List.of()))));
        UUID assessment = jdbc.sql("select id from assessment where run_id = :run").param("run", run)
                .query(UUID.class).single();
        return priorities.listGaps(owner, assessment).items().stream().map(gap -> gap.basis().gapId()).toList();
    }

    private UUID select(UUID gap, String expected) {
        return priorities.select(owner, goalId(), UUID.randomUUID().toString(), new SelectPriorityRequest(gap,
                expected == null ? null : UUID.fromString(expected), "Lý do")).priority().id();
    }

    private UUID goalId() {
        return goal.goal().id();
    }

    private String path(UUID target) {
        return "/api/v1/goals/" + target + "/priorities";
    }

    private String body(String expected, UUID... order) {
        ObjectNode body = json.createObjectNode().put("expectedPriorityId", expected);
        for (int i = 0; i < order.length; i++) {
            body.withArray("items").addObject().put("gapId", order[i].toString()).put("reason", " Lý do " + i);
        }
        return body.toString();
    }

    private MockHttpServletResponse save(String expected, UUID... order) throws Exception {
        return api.send(owner, put(path(goalId())), body(expected, order));
    }

    private JsonNode readOrder() throws Exception {
        return expectOrder(api.send(owner, get(path(goalId()))));
    }

    private String currentId(JsonNode order) {
        return order.at("/items/0/id").asString();
    }

    private List<String> conditions(JsonNode order) {
        return order.get("items").valueStream().map(entry -> entry.at("/basis/conditionRef").asString()).toList();
    }

    private JsonNode expectOrder(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 200, CONTRACT, "PriorityOrder");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }
}
