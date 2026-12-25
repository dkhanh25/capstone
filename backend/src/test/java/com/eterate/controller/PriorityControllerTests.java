package com.eterate.controller;

import static com.eterate.support.TestAssessments.criterion;
import static com.eterate.support.TestAssessments.draft;
import static com.eterate.support.TestAssessments.partial;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.CitationDraft;
import com.eterate.common.dto.ConditionDraft;
import com.eterate.common.dto.CriterionDraft;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.AppendStepRequest;
import com.eterate.common.dto.request.CriterionSelection;
import com.eterate.common.dto.request.StepDraft;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.request.UpdateGoalRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.enums.CriterionRole;
import com.eterate.common.enums.Finding;
import com.eterate.service.EvidenceService;
import com.eterate.service.GoalService;
import com.eterate.service.PlanService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import com.eterate.support.TestCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class PriorityControllerTests {

    private static final String CONTRACT = "uc04";
    private static final String TEXT = "Gửi 0 và yêu cầu từ chối.";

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
    GoalService goals;

    @Autowired
    EvidenceService evidence;

    @Autowired
    PlanService plans;

    private UUID owner;
    private UUID first;
    private UUID second;
    private GoalSnapshot goal;
    private EvidenceResponse item;

    @BeforeEach
    void setUp() {
        clock.reset();
        owner = accounts.create();
        first = criteria.createPublishedVersion();
        second = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, first, second);
        item = assessments.createEvidence(owner, goal, TEXT);
    }

    @Test
    void fr07Ac01GapNamesTheConditionAndWhatWasObserved() throws Exception {
        String assessment = assess(partial(first, revision()));

        JsonNode gaps = readGaps(assessment);

        assertThat(gaps.get("goalId").asString()).isEqualTo(goalId().toString());
        assertThat(gaps.get("currentPriorityId").isNull()).isTrue();
        assertThat(gaps.get("currentPlanRevisionId").isNull()).isTrue();
        assertThat(gaps.get("items").size()).isEqualTo(1);
        JsonNode gap = gaps.at("/items/0");
        assertThat(gap.at("/basis/assessmentId").asString()).isEqualTo(assessment);
        assertThat(gap.at("/basis/criterionVersionId").asString()).isEqualTo(first.toString());
        assertThat(gap.at("/basis/conditionRef").asString()).isEqualTo("R3");
        assertThat(gap.at("/basis/evidenceRevisionIds/0").asString()).isEqualTo(revision().toString());
        assertThat(gap.get("kind").asString()).isEqualTo("missing_evidence");
        assertThat(gap.get("currentness").asString()).isEqualTo("current");
        assertThat(gap.get("expectedCondition")).isEqualTo(condition(2).get("text"));
        assertThat(gap.get("observedSupport").asString()).isEqualTo("Thiếu giới hạn.");
        assertThat(gap.get("suggestedReason").asString()).contains(condition(2).get("title").asString());
        assertThat(gap.get("citations").size()).isZero();
        assertThat(gapInAssessmentList("R3")).isEqualTo(gapId(gaps, 0));
        assertThat(readGaps(assessment)).isEqualTo(gaps);
    }

    @Test
    void everyUnresolvedFindingHasItsOwnKind() throws Exception {
        String assessment = assess(criterion(first,
                new ConditionDraft("R1", Finding.UNMET, "Sai.", List.of(new CitationDraft(revision(), 0, 5))),
                new ConditionDraft("R2", Finding.CONFLICTING, "Trái nhau.", List.of(
                        new CitationDraft(revision(), 0, 5), new CitationDraft(revision(), 6, 9))),
                new ConditionDraft("R3", Finding.MISSING, "Chưa có.", List.of())));

        JsonNode items = readGaps(assessment).get("items");

        assertThat(items).extracting(gap -> gap.get("kind").asString())
                .containsExactly("observed_unmet", "conflicting_evidence", "missing_evidence");
        assertThat(items.at("/0/citations/0/excerpt").asString()).isEqualTo("Gửi 0");
        assertThat(items.at("/1/citations").size()).isEqualTo(2);
        assertThat(items).extracting(gap -> gap.get("suggestedReason").asString()).doesNotHaveDuplicates();
    }

    @Test
    void fr07Ac04FullySupportedAssessmentHasNoGaps() throws Exception {
        List<CitationDraft> citation = List.of(new CitationDraft(revision(), 0, 5));
        String assessment = assess(criterion(first,
                new ConditionDraft("R1", Finding.SUPPORTED, "Có.", citation),
                new ConditionDraft("R2", Finding.SUPPORTED, "Có.", citation),
                new ConditionDraft("R3", Finding.SUPPORTED, "Có.", citation)));

        assertThat(readGaps(assessment).get("items").size()).isZero();
    }

    @Test
    void fr07Ac02CurrentnessFollowsEachCriterion() throws Exception {
        String assessment = assess(partial(first, revision()), partial(second, revision()));
        goals.update(owner, goalId(), goal.etag(), new UpdateGoalRequest(Change.absent(), Change.absent(),
                Change.absent(), Change.to(List.of(new CriterionSelection(first, CriterionRole.EXPLORATION),
                        new CriterionSelection(second, CriterionRole.TARGET)))));

        JsonNode gaps = readGaps(assessment);

        assertThat(gaps.get("items")).extracting(gap -> gap.get("currentness").asString())
                .containsExactly("stale", "current");
        expectProblem(select("stale", gapId(gaps, 0), null), 409, "assessment_changed");
        expectSelected(select("current", gapId(gaps, 1), null));
    }

    @Test
    void newerAssessmentGetsNewGaps() throws Exception {
        String older = assess(partial(first, revision()));
        String olderGap = gapId(readGaps(older), 0);
        clock.advance(Duration.ofMinutes(5));
        String newer = assess(partial(first, revision()));

        assertThat(gapId(readGaps(newer), 0)).isNotEqualTo(olderGap);
        JsonNode old = readGaps(older);
        assertThat(gapId(old, 0)).isEqualTo(olderGap);
        assertThat(old.at("/items/0/currentness").asString()).isEqualTo("historical");
        expectProblem(select("key", olderGap, null), 409, "assessment_changed");
    }

    @Test
    void fr07Ac03SelectionMovesThePriorityAndLeavesThePlan() throws Exception {
        UUID plan = plans.appendManualStep(owner, goalId(), "step", new AppendStepRequest(null,
                new StepDraft("Việc", "Kết quả", "Điều kiện", Change.absent()))).planRevisionId();
        String assessment = assess(partial(first, revision()));
        JsonNode gap = readGaps(assessment).at("/items/0");

        JsonNode selected = expectSelected(select("key", gapId(gap), null));

        assertThat(selected.get("goalId").asString()).isEqualTo(goalId().toString());
        assertThat(selected.at("/priority/basis")).isEqualTo(gap.get("basis"));
        assertThat(selected.at("/priority/reason").asString()).isEqualTo("Lý do của tôi");
        assertThat(selected.get("basePlanRevisionId").asString()).isEqualTo(plan.toString());
        JsonNode after = readGaps(assessment);
        assertThat(after.get("currentPriorityId")).isEqualTo(selected.at("/priority/id"));
        assertThat(after.get("currentPlanRevisionId").asString()).isEqualTo(plan.toString());
        assertThat(after.get("items")).isEqualTo(json.createArrayNode().add(gap));
    }

    @Test
    void replacingKeepsTheEarlierSelection() throws Exception {
        JsonNode gaps = readGaps(assess(partial(first, revision()), partial(second, revision())));
        String original = priorityId(expectSelected(select("one", gapId(gaps, 0), null)));

        expectProblem(select("two", gapId(gaps, 1), null), 409, "priority_changed");
        expectProblem(select("two", gapId(gaps, 1), UUID.randomUUID().toString()), 409, "priority_changed");
        String replacement = priorityId(expectSelected(select("two", gapId(gaps, 1), original)));

        assertThat(replacement).isNotEqualTo(original);
        assertThat(currentPriority()).isEqualTo(replacement);
        assertThat(selectionCount()).isEqualTo(2);
    }

    @Test
    void editedEvidenceBlocksTheSelection() throws Exception {
        JsonNode gaps = readGaps(assess(partial(first, revision())));
        evidence.update(owner, item.id(), item.etag(), new UpdateEvidenceRequest(Change.absent(), Change.to("Khác"),
                Change.absent(), Change.absent(), Change.absent(), Change.absent()));

        expectProblem(select("key", gapId(gaps, 0), UUID.randomUUID().toString()), 409, "assessment_changed");
        assertThat(selectionCount()).isZero();
    }

    @Test
    void twoTabsCannotBothSelect() throws Exception {
        JsonNode gaps = readGaps(assess(partial(first, revision()), partial(second, revision())));
        AtomicInteger tab = new AtomicInteger();

        List<MockHttpServletResponse> responses = Concurrently.run(2, () -> {
            int number = tab.getAndIncrement();
            return select("tab-" + number, gapId(gaps, number), null);
        });

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(201, 409);
        assertThat(selectionCount()).isEqualTo(1);
    }

    @Test
    void repeatedSubmitReturnsTheFirstSelection() throws Exception {
        JsonNode gaps = readGaps(assess(partial(first, revision()), partial(second, revision())));
        MockHttpServletResponse original = select("key", gapId(gaps, 0), null);
        String id = priorityId(expectSelected(original));
        expectSelected(select("next", gapId(gaps, 1), id));

        assertThat(select("key", gapId(gaps, 0), null).getContentAsString())
                .isEqualTo(original.getContentAsString());
        expectProblem(select("key", gapId(gaps, 1), null), 409, "idempotency_conflict");
        assertThat(selectionCount()).isEqualTo(2);
    }

    @Test
    void gapOfAnotherGoalIs422() throws Exception {
        String gap = gapId(readGaps(assess(partial(first, revision()))), 0);
        GoalSnapshot other = assessments.createGoal(owner, first);

        JsonNode problem = expectProblem(submit(owner, other.goal().id().toString(), "key", body(gap, null)), 422,
                "invalid_priority");

        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/gapId");
        assertThat(selectionCount()).isZero();
    }

    @Test
    void unreadableGapsAndGoalsLookTheSame() throws Exception {
        String assessment = assess(partial(first, revision()));
        String gap = gapId(readGaps(assessment), 0);
        String supported = jdbc.sql("""
                select condition.id from condition_result condition join criterion_result result
                    on result.id = condition.criterion_result_id
                where result.goal_id = :goal and condition.finding = 'supported' limit 1""")
                .param("goal", goalId()).query(String.class).single();
        UUID otherOwner = accounts.create();
        String otherGoal = assessments.createGoal(otherOwner, first).goal().id().toString();
        List<String> bodies = new ArrayList<>();
        for (String id : List.of(supported, UUID.randomUUID().toString(), "gap-r3-a1")) {
            bodies.add(api.notFoundBody(submit(owner, goalId().toString(), "key", body(id, null)), CONTRACT));
        }
        bodies.add(api.notFoundBody(submit(otherOwner, otherGoal, "key", body(gap, null)), CONTRACT));
        bodies.add(api.notFoundBody(submit(otherOwner, goalId().toString(), "key", body(gap, null)), CONTRACT));
        for (String id : List.of(assessment, UUID.randomUUID().toString(), "as1")) {
            bodies.add(api.notFoundBody(api.send(otherOwner, get(gapsPath(id))), CONTRACT));
        }

        assertThat(bodies).hasSize(8).containsOnly(bodies.getFirst());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "gapId | null | #/gapId",
            "reason | \"  \" | #/reason",
            "reason | null | #/reason",
            "reason | 5 | -",
            "expectedPriorityId | - | -",
            "support | \"supported\" | -" })
    void invalidBodyIs422(String field, String value, String pointer) throws Exception {
        ObjectNode body = (ObjectNode) json.readTree(body(UUID.randomUUID().toString(), null));
        if (value == null) {
            body.remove(field);
        }
        else {
            body.set(field, json.readTree(value));
        }

        JsonNode problem = expectProblem(submit(owner, goalId().toString(), "key", body.toString()), 422,
                "invalid_priority");

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
    }

    @Test
    void brokenJsonOrKeyIs400() throws Exception {
        String goal = goalId().toString();
        expectProblem(submit(owner, goal, "key", "{"), 400, "invalid_request");
        expectProblem(submit(owner, goal, "bad key", body(UUID.randomUUID().toString(), null)), 400,
                "invalid_request");
    }

    @Test
    void databaseRejectsAPriorityOfAnotherGoal() throws Exception {
        String priority = priorityId(expectSelected(
                select("key", gapId(readGaps(assess(partial(first, revision()))), 0), null)));
        UUID other = assessments.createGoal(owner, first).goal().id();

        assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.sql("""
                insert into goal_workspace (goal_id, owner_id, current_priority_id)
                values (:goal, :owner, cast(:priority as uuid))""")
                .param("goal", other).param("owner", owner).param("priority", priority).update());
    }

    @Test
    void sessionIsRequired() throws Exception {
        String id = UUID.randomUUID().toString();
        expectProblem(mvc.perform(get(gapsPath(id))).andReturn().getResponse(), 401, "authentication_required");
        expectProblem(mvc.perform(post(prioritiesPath(id))).andReturn().getResponse(), 401,
                "authentication_required");
    }

    private String assess(CriterionDraft... results) {
        AssessmentDraft draft = draft(results);
        UUID run = assessments.admitRun(owner, goal, List.of(revision()),
                draft.criteria().stream().map(CriterionDraft::criterionVersionId).toArray(UUID[]::new));
        assessments.record(owner, run, draft);
        jdbc.sql("update inference_run set state = 'succeeded' where id = :run").param("run", run).update();
        return jdbc.sql("select id from assessment where run_id = :run").param("run", run)
                .query(String.class).single();
    }

    private UUID goalId() {
        return goal.goal().id();
    }

    private UUID revision() {
        return item.current().revisionId();
    }

    private JsonNode condition(int index) {
        return json.readTree(TestCriteria.CONTENT).get("conditions").get(index);
    }

    private String gapId(JsonNode gaps, int index) {
        return gapId(gaps.get("items").get(index));
    }

    private String gapId(JsonNode gap) {
        return gap.at("/basis/gapId").asString();
    }

    private String priorityId(JsonNode selected) {
        return selected.at("/priority/id").asString();
    }

    private String gapInAssessmentList(String conditionRef) throws Exception {
        JsonNode saved = api.listAll(owner, "/api/v1/goals/" + goalId() + "/assessments", "uc03-assessments",
                "AssessmentList").getFirst();
        for (JsonNode condition : saved.at("/criteria/0/conditions")) {
            if (condition.get("conditionRef").asString().equals(conditionRef)) {
                return condition.get("gapId").asString();
            }
        }
        throw new AssertionError(conditionRef);
    }

    private String gapsPath(String assessment) {
        return "/api/v1/assessments/" + assessment + "/gaps";
    }

    private String prioritiesPath(String goal) {
        return "/api/v1/goals/" + goal + "/priorities";
    }

    private JsonNode readGaps(String assessment) throws Exception {
        return api.expectBody(api.send(owner, get(gapsPath(assessment))), 200, CONTRACT, "AssessmentGaps");
    }

    private String body(String gap, String expected) {
        ObjectNode body = json.createObjectNode().put("gapId", gap).put("expectedPriorityId", expected);
        return body.put("reason", " Lý do của tôi ").toString();
    }

    private MockHttpServletResponse select(String key, String gap, String expected) throws Exception {
        return submit(owner, goalId().toString(), key, body(gap, expected));
    }

    private MockHttpServletResponse submit(UUID user, String goal, String key, String body) throws Exception {
        return api.send(user, post(prioritiesPath(goal)).header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private JsonNode expectSelected(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 201, CONTRACT, "PrioritySelected");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }

    private String currentPriority() {
        return jdbc.sql("select current_priority_id from goal_workspace where goal_id = :goal")
                .param("goal", goalId()).query(String.class).single();
    }

    private int selectionCount() {
        return jdbc.sql("select count(*) from priority_selection where owner_id = :owner").param("owner", owner)
                .query(Integer.class).single();
    }
}
