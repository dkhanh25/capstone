package com.eterate.controller;

import static com.eterate.support.ScriptedModel.suggestion;
import static com.eterate.support.TestAssessments.draft;
import static com.eterate.support.TestAssessments.partial;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.FocusBrief;
import com.eterate.common.dto.GoalBrief;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.PlanPrompt;
import com.eterate.common.dto.StepAnswer;
import com.eterate.common.dto.StepBrief;
import com.eterate.common.dto.request.AppendStepRequest;
import com.eterate.common.dto.request.RateSuggestionRequest;
import com.eterate.common.dto.request.SelectPriorityRequest;
import com.eterate.common.dto.request.StepDraft;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.request.UpdateGoalRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.dto.response.PriorityResponse;
import com.eterate.common.enums.ActionState;
import com.eterate.common.enums.FeedbackRating;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.SuggestionKind;
import com.eterate.job.InferenceWorker;
import com.eterate.service.EvidenceService;
import com.eterate.service.GoalService;
import com.eterate.service.PlanService;
import com.eterate.service.PriorityService;
import com.eterate.service.SuggestionService;
import com.eterate.support.ApiClient;
import com.eterate.support.ContractFixtures;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.ScriptedModel;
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

@IntegrationTest
class SuggestionTests {

    private static final String CONTRACT = "uc05-progress";
    private static final String RUNS = "assessment";
    private static final JsonNode EXAMPLE = ContractFixtures.read(CONTRACT)
            .at("/scenarios/suggestions/response/body/items/0");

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
    TestCriteria criteria;

    @Autowired
    TestAssessments assessments;

    @Autowired
    GoalService goals;

    @Autowired
    EvidenceService evidence;

    @Autowired
    PriorityService priorities;

    @Autowired
    PlanService plans;

    @Autowired
    SuggestionService suggestions;

    private UUID owner;
    private UUID criterion;
    private GoalSnapshot goal;
    private EvidenceResponse item;
    private UUID gap;
    private PriorityResponse priority;

    @BeforeEach
    void setUp() {
        clock.reset();
        jdbc.sql("update job set state = 'dead', lease_until = null where state in ('ready', 'claimed')").update();
        model.suggest(this::answer);
        owner = accounts.create();
        criterion = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion);
        item = assessments.createEvidence(owner, goal, "Gửi 0 và yêu cầu từ chối.");
        gap = assess();
        priority = choose(gap, null);
    }

    @Test
    void planRunIsAdmittedAndPolledWithItsOwnShape() throws Exception {
        MockHttpServletResponse response = admit("key", body("priority", priority.id(), null));
        JsonNode accepted = api.expectBody(response, 202, RUNS, "PlanAccepted");
        String run = accepted.get("id").asString();
        assertThat(accepted.at("/acceptedScope/focus/id").asString()).isEqualTo(priority.id().toString());
        assertThat(accepted.at("/acceptedScope/minutes").asInt()).isEqualTo(15);
        assertThat(status(run).get("state").asString()).isEqualTo("pending");
        assertThat(list()).isEmpty();

        assertThat(worker.processNext()).isTrue();

        assertThat(status(run).get("state").asString()).isEqualTo("succeeded");
        assertThat(list()).singleElement()
                .satisfies(found -> assertThat(found.get("runId").asString()).isEqualTo(run));
        assertThat(admit("key", body("priority", priority.id(), null)).getContentAsString())
                .isEqualTo(response.getContentAsString());
        expectRunProblem(admit("key", body("priority", priority.id(), 5)), 409, "idempotency_conflict");
        api.expectBody(api.send(owner, post("/api/v1/inference-runs/" + run + "/cancel")), 200, "uc03-cancel",
                "PlanRunStatus");
    }

    @Test
    void fr08Ac01SuggestionNamesItsFocusTaskOutputAndCompletion() throws Exception {
        JsonNode found = suggest("priority", priority.id());

        assertThat(found.propertyNames()).containsExactlyInAnyOrderElementsOf(EXAMPLE.propertyNames());
        assertThat(found.at("/basis/gapId").asString()).isEqualTo(gap.toString());
        assertThat(found.at("/basis/conditionRef").asString()).isEqualTo("R3");
        assertThat(found.get("actionId").isNull()).isTrue();
        assertThat(found.get("currentness").asString()).isEqualTo("current");
        assertThat(found.get("kind").asString()).isEqualTo("clarify");
        assertThat(found.get("versionNo").asInt()).isOne();
        assertThat(found.at("/step/task").asString()).isEqualTo("Đọc lại ca gửi 0.");
        assertThat(found.at("/step/estimatedMinutes").asInt()).isEqualTo(10);
        assertThat(found.get("reason").asString()).isNotBlank();
        assertThat(plans.listSteps(owner, goalId(), null, null, 20).items()).isEmpty();
    }

    @Test
    void modelSeesTheChosenGapAndOnlyCitedPassages() throws Exception {
        append("Viết lại quy tắc.");

        suggest("priority", priority.id());

        PlanPrompt prompt = model.planPrompts().getFirst();
        assertThat(prompt.focus()).isEqualTo(new FocusBrief("R3", Finding.MISSING, "Thiếu giới hạn."));
        assertThat(prompt.passages()).containsExactly("Gửi");
        assertThat(prompt.goal()).isEqualTo(new GoalBrief("Kiểm thử", "API"));
        assertThat(prompt.criterion().conditions()).hasSize(3);
        assertThat(prompt.otherSteps()).containsExactly("Viết lại quy tắc.");
        assertThat(prompt.currentStep()).isNull();
        assertThat(prompt.previous()).isNull();
        assertThat(prompt.minutes()).isEqualTo(15);
    }

    @Test
    void fr08Ac03SourcesComeFromThePublishedCriterion() throws Exception {
        JsonNode source = suggest("priority", priority.id()).at("/sources/0");

        assertThat(source.get("url").asString())
                .isEqualTo("https://docs.pytest.org/en/stable/how-to/parametrize.html");
        assertThat(model.planPrompts().getFirst().criterion().sources()).singleElement()
                .satisfies(brief -> assertThat(brief.toString()).doesNotContain("http"));
    }

    @Test
    void inventedSourceFailsTheRunAndKeepsTheEarlierSuggestion() throws Exception {
        JsonNode first = suggest("priority", priority.id());
        model.suggest(prompt -> suggestion("Đọc thêm.", "D9"));

        String run = runFor("priority", priority.id());

        assertThat(status(run).get("reason").asString()).isEqualTo("invalid_output");
        assertThat(model.planPrompts()).hasSize(2);
        assertThat(list()).containsExactly(first);
    }

    @Test
    void availableMinutesReplaceTheUsualSession() throws Exception {
        admit("short", body("priority", priority.id(), 5));
        model.suggest(prompt -> suggestion("Đọc lại ca gửi 0."));
        worker.processNext();

        assertThat(model.planPrompts()).hasSize(2).allSatisfy(prompt -> assertThat(prompt.minutes()).isEqualTo(5));
        assertThat(list()).isEmpty();

        goal = goals.update(owner, goalId(), goal.etag(), new UpdateGoalRequest(Change.absent(), Change.absent(),
                Change.to(null), Change.absent()));
        suggest("priority", priority.id());
        assertThat(model.planPrompts().getLast().minutes()).isEqualTo(30);
    }

    @Test
    void askingAgainAddsAVersionAndUsesOnlyItsOwnFeedback() throws Exception {
        JsonNode first = suggest("priority", priority.id());
        suggestions.rate(owner, idOf(first, "id"), "rate", new RateSuggestionRequest(idOf(first, "versionId"), null,
                FeedbackRating.NOT_USEFUL, "Dài quá."));
        model.suggest(prompt -> suggestion("Chọn một đầu vào khác."));

        JsonNode second = suggest("priority", priority.id());

        assertThat(second.get("id")).isEqualTo(first.get("id"));
        assertThat(second.get("versionId")).isNotEqualTo(first.get("versionId"));
        assertThat(second.get("versionNo").asInt()).isEqualTo(2);
        assertThat(second.get("latestFeedback").isNull()).isTrue();
        assertThat(second.get("sources").size()).isZero();
        assertThat(model.planPrompts().getFirst().previous().rating()).isEqualTo(FeedbackRating.NOT_USEFUL);
        assertThat(model.planPrompts().getFirst().previous().reason()).isEqualTo("Dài quá.");
        assertThat(list()).hasSize(1);

        suggest("action", append("Bước khác."));
        assertThat(model.planPrompts().getLast().previous()).isNull();
    }

    @Test
    void fr08Ac05BlockedStepGetsAProposalThatChangesNothingYet() throws Exception {
        UUID step = append("Chạy bằng trình gỡ lỗi.");
        transition(step, "{\"event\":\"start\"}");
        transition(step, "{\"event\":\"block\",\"reason\":\"Máy hỏng.\"}");

        JsonNode found = suggest("action", step);

        PlanPrompt prompt = model.planPrompts().getFirst();
        assertThat(prompt.currentStep()).isEqualTo(new StepBrief("Chạy bằng trình gỡ lỗi.", "Ghi chú", "Đã ghi",
                null, ActionState.BLOCKED, "Máy hỏng."));
        assertThat(prompt.criterion()).isNull();
        assertThat(prompt.focus()).isNull();
        assertThat(prompt.otherSteps()).isEmpty();
        assertThat(found.get("basis").isNull()).isTrue();
        assertThat(found.get("actionId").asString()).isEqualTo(step.toString());
        assertThat(readStep(step).at("/step/task").asString()).isEqualTo("Chạy bằng trình gỡ lỗi.");
    }

    @Test
    void acceptedChangeIsSavedByTheOwnerAndLinked() throws Exception {
        UUID step = append("Chạy bằng trình gỡ lỗi.");
        JsonNode found = suggest("action", step);
        String version = found.get("versionId").asString();
        JsonNode before = readStep(step);

        MockHttpServletResponse saved = update(step, before.get("etag").asString(),
                "{\"task\":\"Lần theo trên giấy.\",\"suggestionVersionId\":\"" + version + "\"}");

        assertThat(api.expectBody(saved, 200, "uc05-actions", "ActionChanged").at("/action/step/task").asString())
                .isEqualTo("Lần theo trên giấy.");
        JsonNode listed = list().getFirst();
        assertThat(listed.get("savedActionId").asString()).isEqualTo(step.toString());
        assertThat(listed.get("currentness").asString()).isEqualTo("stale");
        assertThat(update(step, before.get("etag").asString(), "{\"task\":\"Khác.\"}").getStatus()).isEqualTo(412);
    }

    @Test
    void savedStepRemembersItsSuggestion() throws Exception {
        String version = suggest("priority", priority.id()).get("versionId").asString();

        JsonNode saved = api.expectBody(save(priority.id(), version), 201, "uc04", "PlanStepSaved");

        JsonNode listed = list().getFirst();
        assertThat(listed.get("savedActionId")).isEqualTo(saved.get("actionId"));
        assertThat(listed.get("currentness").asString()).isEqualTo("current");
    }

    @Test
    void suggestionCanOnlyBeSavedWhereItBelongs() throws Exception {
        UUID step = append("Bước tay.");
        String forGap = suggest("priority", priority.id()).get("versionId").asString();
        String forStep = suggest("action", step).get("versionId").asString();
        String tag = readStep(step).get("etag").asString();

        JsonNode wrongGap = api.expectProblem(save(priority.id(), forStep), 422, "invalid_plan_step", "uc04");
        JsonNode wrongStep = api.expectProblem(update(step, tag, "{\"task\":\"Khác.\",\"suggestionVersionId\":\""
                + forGap + "\"}"), 422, "invalid_plan_step", "uc05-actions");

        assertThat(List.of(wrongGap, wrongStep)).extracting(problem -> problem.at("/errors/0/pointer").asString())
                .containsOnly("#/suggestionVersionId");
        api.notFoundBody(save(priority.id(), UUID.randomUUID().toString()), "uc04");
        api.expectProblem(update(step, tag, "{\"suggestionVersionId\":\"" + forStep + "\"}"), 422,
                "invalid_plan_step", "uc05-actions");
        assertThat(save(null, forGap).getStatus()).isEqualTo(201);
    }

    @Test
    void fr08Ac06OutdatedAssessmentIsVisibleAndCannotBeAskedAbout() throws Exception {
        UUID step = saveFromPriority();
        suggest("priority", priority.id());
        editEvidence();

        assertThat(list().getFirst().get("currentness").asString()).isEqualTo("stale");
        expectRunProblem(admit("again", body("priority", priority.id(), null)), 409, "assessment_changed");

        suggest("action", step);
        PlanPrompt prompt = model.planPrompts().getLast();
        assertThat(prompt.focus()).isEqualTo(new FocusBrief("R3", null, null));
        assertThat(prompt.passages()).isEmpty();
        assertThat(prompt.criterion()).isNotNull();
    }

    @Test
    void replacedPriorityAndFinishedStepsCannotBeAskedAbout() throws Exception {
        UUID step = append("Bước tay.");
        transition(step, "{\"event\":\"skip\"}");
        PriorityResponse newer = choose(gap, priority.id());

        expectRunProblem(admit("old", body("priority", priority.id(), null)), 409, "priority_changed");
        expectRunProblem(admit("done", body("action", step, null)), 409, "invalid_transition");
        assertThat(admit("new", body("priority", newer.id(), null)).getStatus()).isEqualTo(202);
        assertThat(jdbc.sql("select count(*) from run_focus where owner_id = :owner").param("owner", owner)
                .query(Integer.class).single()).isOne();
    }

    @Test
    void focusOfAnotherGoalIs422() throws Exception {
        GoalSnapshot other = assessments.createGoal(owner, criterion);

        JsonNode problem = expectRunProblem(admit(owner, other, "key", body(other, "priority", priority.id(), null)),
                422, "invalid_scope");

        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/focus/id");
    }

    @Test
    void unreadableFocusAndGoalsLookTheSame() throws Exception {
        UUID stranger = accounts.create();
        GoalSnapshot theirs = assessments.createGoal(stranger, criterion);
        List<String> bodies = new ArrayList<>();
        for (String type : List.of("priority", "action")) {
            bodies.add(api.notFoundBody(admit("key", body(type, UUID.randomUUID(), null)), RUNS));
            bodies.add(api.notFoundBody(admit(stranger, theirs, "key", body(theirs, type, priority.id(), null)), RUNS));
        }
        bodies.add(api.notFoundBody(api.send(stranger, get(path())), CONTRACT));
        bodies.add(api.notFoundBody(api.send(owner, get("/api/v1/goals/" + UUID.randomUUID() + "/suggestions")),
                CONTRACT));

        assertThat(bodies).hasSize(6).containsOnly(bodies.getFirst());
    }

    @ParameterizedTest
    @ValueSource(strings = { "{\"type\":\"goal\",\"id\":\"x\"}", "{\"type\":\"priority\"}", "null",
            "{\"type\":\"priority\",\"more\":1}" })
    void focusHasOneKnownShape(String focus) throws Exception {
        expectRunProblem(admit("key", """
                {"taskKind":"plan","goalRevisionId":"%s","focus":%s,"availableMinutes":null}"""
                .formatted(goal.goal().revisionId(), focus)), 422, "invalid_input");
    }

    @Test
    void otherBrokenRunBodiesAre422() throws Exception {
        String valid = body("priority", priority.id(), null);
        for (String broken : List.of(valid.replace("\"plan\"", "\"other\""),
                valid.replace("\"taskKind\":\"plan\",", ""),
                valid.replace(",\"availableMinutes\":null", ""), valid.replace(":null", ":0"),
                valid.replace(":null}", ":null,\"evidenceRevisionIds\":[]}"))) {
            expectRunProblem(admit("key", broken), 422, "invalid_input");
        }
    }

    @Test
    void pagesListNewestFirstForOneGoal() throws Exception {
        suggest("priority", priority.id());
        UUID step = append("Bước tay.");
        suggest("action", step);

        List<JsonNode> all = api.listAll(owner, path() + "?limit=1", CONTRACT, "SuggestionPage");
        String cursor = api.expectBody(api.send(owner, get(path() + "?limit=1")), 200, CONTRACT, "SuggestionPage")
                .get("nextCursor").asString();
        UUID other = assessments.createGoal(owner, criterion).goal().id();

        assertThat(all).hasSize(2);
        assertThat(all.getFirst().get("actionId").asString()).isEqualTo(step.toString());
        api.expectProblem(api.send(owner, get("/api/v1/goals/" + other + "/suggestions").param("cursor", cursor)),
                400, "invalid_request", CONTRACT);
        api.expectProblem(api.send(owner, get(path()).param("limit", "0")), 400, "invalid_request", CONTRACT);
        api.expectProblem(api.send(get(path())), 401, "authentication_required", CONTRACT);
    }

    @Test
    void conflictingEvidenceNeverBecomesPractice() throws Exception {
        jdbc.sql("update condition_result set finding = 'conflicting' where id = :id").param("id", gap).update();
        model.suggest(prompt -> new StepAnswer(SuggestionKind.PRACTICE, "Thử lại.", "Ghi chú.", "Đã ghi.", 5,
                "Hai đoạn trái nhau.", List.of()));

        assertThat(status(runFor("priority", priority.id())).get("reason").asString()).isEqualTo("invalid_output");
        assertThat(list()).isEmpty();
    }

    private StepAnswer answer(PlanPrompt prompt) {
        return prompt.criterion() == null ? suggestion("Lần theo trên giấy.") : suggestion("Đọc lại ca gửi 0.", "D1");
    }

    private UUID assess() {
        UUID revision = item.current().revisionId();
        UUID run = assessments.admitRun(owner, goal, List.of(revision), criterion);
        assessments.record(owner, run, draft(partial(criterion, revision)));
        jdbc.sql("update job set state = 'dead' where run_id = :run").param("run", run).update();
        jdbc.sql("update inference_run set state = 'succeeded' where id = :run").param("run", run).update();
        UUID assessment = jdbc.sql("select id from assessment where run_id = :run").param("run", run)
                .query(UUID.class).single();
        return priorities.listGaps(owner, assessment).items().getFirst().basis().gapId();
    }

    private PriorityResponse choose(UUID chosen, UUID expected) {
        return priorities.select(owner, goalId(), UUID.randomUUID().toString(),
                new SelectPriorityRequest(chosen, expected, "Làm trước.")).priority();
    }

    private void editEvidence() {
        evidence.update(owner, item.id(), item.etag(), new UpdateEvidenceRequest(Change.absent(),
                Change.to("Gửi 6."), Change.absent(), Change.absent(), Change.absent(), Change.absent()));
    }

    private UUID append(String task) {
        UUID plan = plans.listSteps(owner, goalId(), null, null, 1).planRevisionId();
        return plans.appendManualStep(owner, goalId(), UUID.randomUUID().toString(),
                new AppendStepRequest(plan, new StepDraft(task, "Ghi chú", "Đã ghi", Change.absent()))).actionId();
    }

    private UUID saveFromPriority() throws Exception {
        JsonNode saved = json.readTree(save(priority.id(), null).getContentAsString());
        return UUID.fromString(saved.get("actionId").asString());
    }

    private MockHttpServletResponse save(UUID priorityId, String suggestionVersionId) throws Exception {
        UUID plan = plans.listSteps(owner, goalId(), null, null, 1).planRevisionId();
        String body = json.createObjectNode()
                .put("priorityId", priorityId == null ? null : priorityId.toString())
                .put("expectedPlanRevisionId", plan == null ? null : plan.toString())
                .put("suggestionVersionId", suggestionVersionId)
                .set("step", json.createObjectNode().put("task", "Bước đã sửa.").put("expectedOutput", "Ghi chú")
                        .put("completionCondition", "Đã ghi")).toString();
        return api.send(owner, post("/api/v1/goals/" + goalId() + "/plan-revisions")
                .header(ApiHeaders.IDEMPOTENCY_KEY, UUID.randomUUID().toString()), body);
    }

    private MockHttpServletResponse update(UUID step, String tag, String body) throws Exception {
        return api.send(owner, patch("/api/v1/actions/" + step).header(HttpHeaders.IF_MATCH, tag), body);
    }

    private void transition(UUID step, String body) throws Exception {
        assertThat(api.send(owner, post("/api/v1/actions/" + step + "/transitions")
                .header(HttpHeaders.IF_MATCH, readStep(step).get("etag").asString()), body).getStatus()).isEqualTo(200);
    }

    private JsonNode readStep(UUID step) throws Exception {
        return api.listAll(owner, "/api/v1/goals/" + goalId() + "/actions", "uc05-actions", "ActionList").stream()
                .filter(found -> found.get("id").asString().equals(step.toString())).findFirst().orElseThrow();
    }

    private JsonNode suggest(String type, UUID id) throws Exception {
        String run = runFor(type, id);
        return list().stream().filter(found -> found.get("runId").asString().equals(run)).findFirst().orElseThrow();
    }

    private String runFor(String type, UUID id) throws Exception {
        JsonNode accepted = api.expectBody(admit(UUID.randomUUID().toString(), body(type, id, null)), 202, RUNS,
                "PlanAccepted");
        worker.processNext();
        return accepted.get("id").asString();
    }

    private UUID goalId() {
        return goal.goal().id();
    }

    private UUID idOf(JsonNode node, String field) {
        return UUID.fromString(node.get(field).asString());
    }

    private String path() {
        return "/api/v1/goals/" + goalId() + "/suggestions";
    }

    private List<JsonNode> list() throws Exception {
        return api.listAll(owner, path(), CONTRACT, "SuggestionPage");
    }

    private String body(String type, UUID id, Integer minutes) {
        return body(goal, type, id, minutes);
    }

    private String body(GoalSnapshot target, String type, UUID id, Integer minutes) {
        return """
                {"taskKind":"plan","goalRevisionId":"%s","focus":{"type":"%s","id":"%s"},"availableMinutes":%s}"""
                .formatted(target.goal().revisionId(), type, id, minutes);
    }

    private MockHttpServletResponse admit(String key, String body) throws Exception {
        return admit(owner, goal, key, body);
    }

    private MockHttpServletResponse admit(UUID user, GoalSnapshot target, String key, String body) throws Exception {
        return api.send(user, post("/api/v1/goals/" + target.goal().id() + "/inference-runs")
                .header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private JsonNode status(String run) throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/inference-runs/" + run)), 200, RUNS, "PlanRunStatus");
    }

    private JsonNode expectRunProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, RUNS);
    }
}
