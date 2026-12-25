package com.eterate.controller;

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
import com.eterate.common.dto.Change;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.JobQueued;
import com.eterate.common.dto.request.CreateEvidenceRequest;
import com.eterate.common.dto.request.CreateGoalRequest;
import com.eterate.common.dto.request.CriterionSelection;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.request.UpdateGoalRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.enums.CriterionRole;
import com.eterate.common.enums.SourceKind;
import com.eterate.service.EvidenceService;
import com.eterate.service.GoalService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
@RecordApplicationEvents
class InferenceRunControllerTests {

    private static final String CONTRACT = "assessment";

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
    ApplicationEvents events;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestCriteria criteria;

    @Autowired
    GoalService goals;

    @Autowired
    EvidenceService evidence;

    private UUID owner;
    private UUID target;
    private UUID exploration;
    private GoalSnapshot goal;
    private EvidenceResponse item;

    @BeforeEach
    void setUp() {
        clock.reset();
        owner = accounts.create();
        target = criteria.createPublishedVersion();
        exploration = criteria.createPublishedVersion();
        goal = createGoal(owner, "goal");
        item = createEvidence(goal, "item");
    }

    @Test
    void fr04Ac04RunPinsExactlyTheChosenRevisions() throws Exception {
        createEvidence(goal, "not chosen");

        MockHttpServletResponse response = submit("key", body());

        JsonNode run = expectAccepted(response);
        assertThat(run.get("state").asString()).isEqualTo("pending");
        assertThat(run.get("deadlineAt").asString()).isEqualTo("2026-12-20T10:02:00Z");
        assertThat(run.get("acceptedScope")).isEqualTo(json.readTree("""
                {"goalRevisionId":"%s","evidenceRevisionIds":["%s"],"criterionVersionIds":["%s"],"mappingDecisionIds":[]}"""
                .formatted(goal.goal().revisionId(), revisionOf(item), target)));
        assertThat(response.getHeader(HttpHeaders.LOCATION))
                .isEqualTo("/api/v1/inference-runs/" + run.get("id").asString());
        assertThat(column("select evidence_revision_id from run_evidence where run_id = cast(:id as uuid)", run))
                .containsExactly(revisionOf(item).toString());
        assertThat(column("select criterion_version_id from run_criterion where run_id = cast(:id as uuid)", run))
                .containsExactly(target.toString());
    }

    @Test
    void admissionQueuesOneJobAndSignalsTheWorker() throws Exception {
        MockHttpServletResponse response = submit("key", body());

        JsonNode run = expectAccepted(response);
        assertThat(column("""
                select concat_ws('|', job.kind, job.state, job.attempts, job.claim_generation, job.origin_correlation_id,
                    job.deadline_at = run.deadline_at, reservation.amount = 0, reservation.period_start)
                from job join inference_run run on run.id = job.run_id
                    join budget_reservation reservation on reservation.run_id = run.id
                where run.id = cast(:id as uuid)""", run))
                .containsExactly("assessment|ready|0|0|" + response.getHeader(ApiHeaders.CORRELATION_ID)
                        + "|t|t|2026-12-01");
        assertThat(events.stream(JobQueued.class)).hasSize(1);
    }

    @Test
    void pendingRunTimesOutExactlyAtItsDeadline() throws Exception {
        JsonNode run = expectAccepted(submit("key", body()));

        clock.advance(Duration.ofSeconds(120).minusMillis(1));
        JsonNode pending = readRun(run);
        assertThat(pending.get("state").asString()).isEqualTo("pending");
        assertThat(pending.get("reason").isNull()).isTrue();
        assertThat(pending.get("resultRefs").size()).isZero();
        assertThat(pending.get("deadlineAt")).isEqualTo(run.get("deadlineAt"));

        clock.advance(Duration.ofMillis(1));
        JsonNode timedOut = readRun(run);
        assertThat(timedOut.get("state").asString()).isEqualTo("failed");
        assertThat(timedOut.get("reason").asString()).isEqualTo("timed_out");
    }

    @Test
    void finishedRunKeepsItsOutcomeAfterTheDeadline() throws Exception {
        JsonNode run = expectAccepted(submit("key", body()));
        jdbc.sql("update inference_run set state = 'canceled', reason = 'canceled_by_owner' where owner_id = :owner")
                .param("owner", owner).update();
        clock.advance(Duration.ofMinutes(5));

        JsonNode canceled = readRun(run);

        assertThat(canceled.get("state").asString()).isEqualTo("canceled");
        assertThat(canceled.get("reason").asString()).isEqualTo("canceled_by_owner");
    }

    @Test
    void repeatedSubmitReturnsTheFirstResponseEvenAfterTheScopeChanged() throws Exception {
        UUID second = revisionOf(createEvidence(goal, "second"));
        MockHttpServletResponse first = submit("key", body(List.of(revisionOf(item), second), List.of(target)));
        expectAccepted(first);
        editEvidence();
        clock.advance(Duration.ofMinutes(5));

        MockHttpServletResponse repeated = submit("key", body(List.of(second, revisionOf(item)), List.of(target)));

        assertThat(repeated.getStatus()).isEqualTo(202);
        assertThat(repeated.getContentAsString()).isEqualTo(first.getContentAsString());
        assertThat(repeated.getHeader(HttpHeaders.LOCATION)).isEqualTo(first.getHeader(HttpHeaders.LOCATION));
        assertThat(jobCount()).isEqualTo(1);
        assertThat(events.stream(JobQueued.class)).hasSize(1);
    }

    @Test
    void sameKeyWithAnotherScopeOrGoalIs409() throws Exception {
        expectAccepted(submit("key", body()));
        UUID second = revisionOf(createEvidence(goal, "second"));
        GoalSnapshot otherGoal = createGoal(owner, "other");

        expectProblem(submit("key", body(List.of(second), List.of(target))), 409, "idempotency_conflict");
        expectProblem(submit(owner, otherGoal.goal().id(), "key", body()), 409, "idempotency_conflict");
        assertThat(jobCount()).isEqualTo(1);
    }

    @Test
    void simultaneousSubmitsAdmitOneRun() throws Exception {
        List<MockHttpServletResponse> responses = Concurrently.run(8, () -> submit("key", body()));

        for (MockHttpServletResponse response : responses) {
            assertThat(response.getStatus()).isEqualTo(202);
            assertThat(response.getContentAsString()).isEqualTo(responses.getFirst().getContentAsString());
        }
        assertThat(jobCount()).isEqualTo(1);
    }

    @Test
    void onlyTwoRunsCanWaitAtOnce() throws Exception {
        AtomicInteger intent = new AtomicInteger();

        List<MockHttpServletResponse> responses = Concurrently.run(6,
                () -> submit("key-" + intent.incrementAndGet(), body()));

        assertThat(responses).extracting(MockHttpServletResponse::getStatus)
                .containsExactlyInAnyOrder(202, 202, 429, 429, 429, 429);
        assertThat(jobCount()).isEqualTo(2);
        UUID otherOwner = accounts.create();
        GoalSnapshot otherGoal = createGoal(otherOwner, "goal");
        EvidenceResponse otherItem = createEvidence(otherOwner, otherGoal, "item");
        expectAccepted(submit(otherOwner, otherGoal.goal().id(), "key",
                body(otherGoal, List.of(revisionOf(otherItem)), List.of(target))));
    }

    @Test
    void limitTellsWhenToRetryAndEndsAtTheDeadline() throws Exception {
        expectAccepted(submit("first", body()));
        clock.advance(Duration.ofMillis(30_500));
        expectAccepted(submit("second", body()));

        MockHttpServletResponse limited = submit("third", body());
        expectProblem(limited, 429, "admission_limited");
        assertThat(limited.getHeader(HttpHeaders.RETRY_AFTER)).isEqualTo("90");

        clock.advance(Duration.ofSeconds(90));
        expectAccepted(submit("third", body()));
    }

    @Test
    void outdatedGoalRevisionIsOutOfScope() throws Exception {
        goals.update(owner, goal.goal().id(), goal.etag(),
                new UpdateGoalRequest(Change.to("new"), Change.absent(), Change.absent(), Change.absent()));

        expectInvalidScope(submit("key", body()), "#/goalRevisionId");
    }

    @Test
    void anotherGoalsRevisionIsOutOfScope() throws Exception {
        GoalSnapshot other = createGoal(owner, "other");

        expectInvalidScope(submit("key", body(other, List.of(revisionOf(item)), List.of(target))), "#/goalRevisionId");
    }

    @Test
    void outdatedOrUnlinkedEvidenceIsOutOfScope() throws Exception {
        UUID unlinked = revisionOf(createEvidence(createGoal(owner, "other"), "other"));
        expectInvalidScope(submit("key", body(List.of(revisionOf(item), unlinked), List.of(target))),
                "#/evidenceRevisionIds");

        editEvidence();
        expectInvalidScope(submit("key", body()), "#/evidenceRevisionIds");
    }

    @Test
    void criterionMustBeATargetOfTheGoal() throws Exception {
        UUID unpinned = criteria.createPublishedVersion();

        for (UUID criterion : List.of(exploration, unpinned)) {
            expectInvalidScope(submit("key", body(List.of(revisionOf(item)), List.of(target, criterion))),
                    "#/criterionVersionIds");
        }
        assertThat(jobCount()).isZero();
    }

    @Test
    void oversizedScopeIsOutOfScope() throws Exception {
        List<UUID> sixItems = new ArrayList<>(List.of(revisionOf(item)));
        List<UUID> sevenCriteria = new ArrayList<>(List.of(target));
        for (int i = 0; i < 6; i++) {
            sevenCriteria.add(criteria.createPublishedVersion());
        }
        for (int i = 0; i < 5; i++) {
            sixItems.add(revisionOf(createEvidence(goal, "extra-" + i)));
        }

        expectInvalidScope(submit("key", body(sixItems, List.of(target))), "#/evidenceRevisionIds");
        expectInvalidScope(submit("key", body(List.of(revisionOf(item)), sevenCriteria)), "#/criterionVersionIds");
        expectAccepted(submit("key", body(sixItems.subList(0, 5), List.of(target))));
    }

    @Test
    void evidenceTextIsLimitedInCharactersAndNotCodeUnits() throws Exception {
        UUID half = revisionOf(createText("half", "\uD83D\uDE00".repeat(10_000)));
        UUID otherHalf = revisionOf(createText("other", "a".repeat(10_000)));
        UUID one = revisionOf(createText("one", "a"));

        expectInvalidScope(submit("key", body(List.of(half, otherHalf, one), List.of(target))),
                "#/evidenceRevisionIds");
        expectAccepted(submit("key", body(List.of(half, otherHalf), List.of(target))));
    }

    @Test
    void retiredTargetOfTheGoalCanStillBeAnalyzed() throws Exception {
        criteria.retire(target);

        expectAccepted(submit("key", body()));
    }

    @Test
    void unreadableReferencesAndGoalsLookTheSame() throws Exception {
        UUID otherOwner = accounts.create();
        GoalSnapshot otherGoal = createGoal(otherOwner, "goal");
        UUID foreignEvidence = revisionOf(createEvidence(otherOwner, otherGoal, "item"));
        UUID draft = criteria.createVersion(criteria.createCriterion(TestCriteria.newCode()), 1, "draft");
        List<UUID> mine = List.of(revisionOf(item));
        List<String> bodies = new ArrayList<>();

        for (String body : List.of(
                body(otherGoal, mine, List.of(target)),
                body(List.of(foreignEvidence), List.of(target)),
                body(List.of(revisionOf(item), UUID.randomUUID()), List.of(target)),
                body(mine, List.of(draft)),
                body(mine, List.of(UUID.randomUUID())),
                body().replace("\"mappingDecisionIds\":[]", "\"mappingDecisionIds\":[\"md1\"]"),
                body().replace("\"mappingDecisionIds\":[]",
                        "\"mappingDecisionIds\":[\"" + UUID.randomUUID() + "\"]"))) {
            bodies.add(api.notFoundBody(submit("key", body), CONTRACT));
        }
        bodies.add(api.notFoundBody(submit(otherOwner, goal.goal().id(), "key", body()), CONTRACT));
        bodies.add(api.notFoundBody(submit(owner, UUID.randomUUID(), "key", body()), CONTRACT));

        assertThat(bodies).hasSize(9).containsOnly(bodies.getFirst());
        assertThat(jobCount()).isZero();
    }

    @Test
    void foreignUnknownAndMalformedRunsLookTheSame() throws Exception {
        String run = expectAccepted(submit("key", body())).get("id").asString();
        UUID otherOwner = accounts.create();
        List<String> bodies = new ArrayList<>();

        for (String id : List.of(run, UUID.randomUUID().toString(), "r1")) {
            bodies.add(api.notFoundBody(api.send(otherOwner, get("/api/v1/inference-runs/" + id)), CONTRACT));
        }

        assertThat(bodies).containsOnly(bodies.getFirst());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "taskKind | null | #/taskKind",
            "taskKind | \"mapping\" | -",
            "goalRevisionId | null | #/goalRevisionId",
            "goalRevisionId | \"\" | -",
            "evidenceRevisionIds | [] | #/evidenceRevisionIds",
            "evidenceRevisionIds | null | #/evidenceRevisionIds",
            "evidenceRevisionIds | [null] | #/evidenceRevisionIds/0",
            "criterionVersionIds | [] | #/criterionVersionIds",
            "mappingDecisionIds | null | #/mappingDecisionIds",
            "ownerId | \"x\" | -" })
    void invalidBodyIs422(String field, String value, String pointer) throws Exception {
        ObjectNode body = (ObjectNode) json.readTree(body());
        body.set(field, json.readTree(value));

        JsonNode problem = expectProblem(submit("key", body.toString()), 422, "invalid_input");

        if (pointer != null) {
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = { "evidenceRevisionIds", "criterionVersionIds", "mappingDecisionIds" })
    void repeatedReferenceIs422(String field) throws Exception {
        ObjectNode body = (ObjectNode) json.readTree(body());
        String id = UUID.randomUUID().toString();
        body.putArray(field).add(id).add(id);

        JsonNode problem = expectProblem(submit("key", body.toString()), 422, "invalid_input");

        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/" + field);
    }

    @Test
    void brokenJsonOrKeyIs400() throws Exception {
        expectProblem(submit("key", "{"), 400, "invalid_request");
        expectProblem(submit("bad key", body()), 400, "invalid_request");
        expectProblem(api.send(owner, post(path(goal.goal().id())), body()), 400, "invalid_request");
    }

    @Test
    void exhaustedBudgetIs409AndLeavesNothingBehind() throws Exception {
        clock.advance(Duration.ofDays(800));
        jdbc.sql("insert into budget_period (period_start, reserved) values ('2029-02-01', 1)").update();

        expectProblem(submit("key", body()), 409, "budget_unavailable");
        assertThat(jobCount()).isZero();
        assertThat(events.stream(JobQueued.class)).isEmpty();

        jdbc.sql("update budget_period set reserved = 0 where period_start = '2029-02-01'").update();
        expectAccepted(submit("key", body()));
    }

    @Test
    void databaseRejectsAnotherOwnersEvidenceInARun() throws Exception {
        String run = expectAccepted(submit("key", body())).get("id").asString();
        UUID otherOwner = accounts.create();
        EvidenceResponse foreign = createEvidence(otherOwner, createGoal(otherOwner, "goal"), "item");

        for (UUID linkOwner : List.of(owner, otherOwner)) {
            assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.sql("""
                    insert into run_evidence (owner_id, run_id, evidence_id, evidence_revision_id)
                    values (:owner, cast(:run as uuid), :evidence, :revision)""")
                    .param("owner", linkOwner).param("run", run)
                    .param("evidence", foreign.id()).param("revision", revisionOf(foreign)).update());
        }
    }

    @Test
    void sessionIsRequired() throws Exception {
        for (String path : List.of(path(goal.goal().id()), "/api/v1/inference-runs/" + UUID.randomUUID())) {
            expectProblem(mvc.perform(get(path)).andReturn().getResponse(), 401, "authentication_required");
        }
    }

    private GoalSnapshot createGoal(UUID user, String key) {
        return goals.create(user, key, new CreateGoalRequest("Kiểm thử", null, null,
                List.of(new CriterionSelection(target, CriterionRole.TARGET),
                        new CriterionSelection(exploration, CriterionRole.EXPLORATION))));
    }

    private EvidenceResponse createEvidence(GoalSnapshot goal, String key) {
        return createEvidence(owner, goal, key);
    }

    private EvidenceResponse createEvidence(UUID user, GoalSnapshot goal, String key) {
        return evidence.create(user, goal.goal().id(), key,
                new CreateEvidenceRequest(SourceKind.PRACTICE, key, "text", null, null, null, null));
    }

    private EvidenceResponse createText(String key, String text) {
        return evidence.create(owner, goal.goal().id(), key,
                new CreateEvidenceRequest(SourceKind.PRACTICE, key, text, null, null, null, null));
    }

    private void editEvidence() {
        evidence.update(owner, item.id(), item.etag(), new UpdateEvidenceRequest(Change.absent(), Change.to("new"),
                Change.absent(), Change.absent(), Change.absent(), Change.absent()));
    }

    private UUID revisionOf(EvidenceResponse evidence) {
        return evidence.current().revisionId();
    }

    private String body() {
        return body(List.of(revisionOf(item)), List.of(target));
    }

    private String body(List<UUID> evidenceIds, List<UUID> criterionIds) {
        return body(goal, evidenceIds, criterionIds);
    }

    private String body(GoalSnapshot goal, List<UUID> evidenceIds, List<UUID> criterionIds) {
        return """
                {"taskKind":"assessment","goalRevisionId":"%s","evidenceRevisionIds":%s,"criterionVersionIds":%s,\
                "mappingDecisionIds":[]}""".formatted(goal.goal().revisionId(), json.writeValueAsString(evidenceIds),
                json.writeValueAsString(criterionIds));
    }

    private String path(UUID goalId) {
        return "/api/v1/goals/" + goalId + "/inference-runs";
    }

    private MockHttpServletResponse submit(String key, String body) throws Exception {
        return submit(owner, goal.goal().id(), key, body);
    }

    private MockHttpServletResponse submit(UUID user, UUID goalId, String key, String body) throws Exception {
        return api.send(user, post(path(goalId)).header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private JsonNode readRun(JsonNode run) throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/inference-runs/" + run.get("id").asString())), 200,
                CONTRACT, "AssessmentRunStatus");
    }

    private List<String> column(String sql, JsonNode run) {
        return jdbc.sql(sql).param("id", run.get("id").asString()).query(String.class).list();
    }

    private int jobCount() {
        return jdbc.sql("""
                select count(*) from inference_run run join job on job.run_id = run.id
                where run.owner_id = :owner""").param("owner", owner).query(Integer.class).single();
    }

    private JsonNode expectAccepted(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 202, CONTRACT, "AssessmentAccepted");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }

    private void expectInvalidScope(MockHttpServletResponse response, String pointer) throws Exception {
        JsonNode problem = expectProblem(response, 422, "invalid_scope");
        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo(pointer);
    }
}
