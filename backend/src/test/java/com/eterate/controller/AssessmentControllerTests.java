package com.eterate.controller;

import static com.eterate.support.TestAssessments.criterion;
import static com.eterate.support.TestAssessments.draft;
import static com.eterate.support.TestAssessments.partial;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.CitationDraft;
import com.eterate.common.dto.ConditionDraft;
import com.eterate.common.dto.CriterionDraft;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.CriterionSelection;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.request.UpdateGoalRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.enums.CriterionRole;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.GoalEvent;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.service.EvidenceService;
import com.eterate.service.GoalService;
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
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;

@IntegrationTest
class AssessmentControllerTests {

    private static final String CONTRACT = "uc03-assessments";
    private static final String TEXT = "Bài test gửi 0 và yêu cầu từ chối.";

    @Autowired
    MockMvc mvc;

    @Autowired
    ApiClient api;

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
    void runThatIsStillPendingNeverShowsAResult() throws Exception {
        UUID run = record(first, revisionOf(item), partial(first, revisionOf(item)));

        JsonNode status = readRun(run);

        assertThat(status.get("state").asString()).isEqualTo("pending");
        assertThat(status.get("resultRefs")).isEmpty();
    }

    @Test
    void fr06Ac01Fr06Ac04AssessmentMatchesTheContractExample() throws Exception {
        String text = ContractFixtures.read(CONTRACT).at("/setup/er8").asString();
        JsonNode example = ContractFixtures.read(CONTRACT).at("/scenarios/partial/response/body/items/0");
        UUID revision = revisionOf(assessments.createEvidence(owner, goal, text.replace("\n", "\r\n")));
        clock.advance(Duration.ofSeconds(20));
        UUID run = record(first, revision, criterion(first,
                new ConditionDraft("R1", Finding.SUPPORTED, "Zero is outside the range.",
                        List.of(new CitationDraft(revision, 0, 56))),
                new ConditionDraft("R2", Finding.SUPPORTED, "The assertion detects an incorrect lower bound.",
                        List.of(new CitationDraft(revision, 57, 153))),
                new ConditionDraft("R3", Finding.MISSING, "Coverage limits are missing.", List.of())));

        JsonNode saved = listed("").getFirst();

        assertThat(saved.get("runId").asString()).isEqualTo(run.toString());
        assertThat(saved.get("goalRevisionId").asString()).isEqualTo(goal.goal().revisionId().toString());
        assertThat(saved.get("createdAt")).isEqualTo(example.get("createdAt"));
        assertThat(saved.get("methodVersion").asString()).isEqualTo("assessment-v2");
        assertThat(saved.get("modelOrigin")).isEqualTo(example.get("modelOrigin"));
        assertThat(saved.at("/evidenceRevisionIds/0").asString()).isEqualTo(revision.toString());
        JsonNode result = saved.at("/criteria/0");
        assertThat(result.get("support").asString()).isEqualTo("partial");
        assertThat(result.get("currentness").asString()).isEqualTo("current");
        assertThat(result.at("/conditions/0/citations/0/excerpt"))
                .isEqualTo(example.at("/criteria/0/conditions/0/citations/0/excerpt"));
        assertThat(result.at("/conditions/1/citations/0/excerpt"))
                .isEqualTo(example.at("/criteria/0/conditions/1/citations/0/excerpt"));
        assertThat(result.at("/conditions/1/gapId").isNull()).isTrue();
        assertThat(result.at("/conditions/2/gapId").isNull()).isFalse();
        assertThat(listed("").getFirst()).isEqualTo(saved);
    }

    @ParameterizedTest
    @CsvSource({ "SUPPORTED,SUPPORTED,SUPPORTED,supported", "SUPPORTED,MISSING,UNMET,partial",
            "MISSING,UNMET,MISSING,insufficient", "SUPPORTED,CONFLICTING,SUPPORTED,conflicting" })
    void supportIsAggregatedFromTheConditions(Finding r1, Finding r2, Finding r3, String support) throws Exception {
        record(first, criterion(first, condition("R1", r1), condition("R2", r2), condition("R3", r3)));

        assertThat(listed("").getFirst().at("/criteria/0/support").asString()).isEqualTo(support);
    }

    @Test
    void runPointsToItsAssessment() throws Exception {
        UUID run = record(first, partial(first, revisionOf(item)));
        jdbc.sql("update inference_run set state = 'succeeded' where id = :id").param("id", run).update();

        JsonNode current = readRun(run);
        assertThat(current.at("/resultRefs/0/assessmentId")).isEqualTo(listed("").getFirst().get("assessmentId"));
        assertThat(current.at("/resultRefs/0/currentness").asString()).isEqualTo("current");

        editEvidence(item);
        assertThat(readRun(run).at("/resultRefs/0/currentness").asString()).isEqualTo("historical");
    }

    @Test
    void fr06Ac05EditedEvidenceMakesEveryResultOfItsRunStale() throws Exception {
        EvidenceResponse other = assessments.createEvidence(owner, goal, TEXT);
        UUID run = assessments.admitRun(owner, goal, List.of(revisionOf(item), revisionOf(other)), first, second);
        assessments.record(owner, run, draft(partial(first, revisionOf(item)), partial(second, revisionOf(item))));

        editEvidence(other);

        assertThat(currentness()).containsExactly("stale", "stale");
        assertThat(listed("").getFirst().at("/criteria/0/support").asString()).isEqualTo("partial");
    }

    @Test
    void unrelatedEvidenceLeavesTheResultCurrent() throws Exception {
        record(first, partial(first, revisionOf(item)));

        editEvidence(assessments.createEvidence(owner, goal, TEXT));

        assertThat(currentness()).containsExactly("current");
    }

    @Test
    void onlyScopeChangesOfTheGoalMakeResultsStale() throws Exception {
        assessments.record(owner, assessments.admitRun(owner, goal, List.of(revisionOf(item)), first, second),
                draft(partial(first, revisionOf(item)), partial(second, revisionOf(item))));

        editGoal(new UpdateGoalRequest(Change.to("Tên mới"), Change.absent(), Change.to(30), Change.absent()));
        goals.transition(owner, goal.goal().id(), goal.etag(), GoalEvent.PAUSE);
        goal = goals.get(owner, goal.goal().id());
        assertThat(currentness()).containsExactly("current", "current");

        editGoal(new UpdateGoalRequest(Change.absent(), Change.absent(), Change.absent(),
                Change.to(List.of(new CriterionSelection(first, CriterionRole.EXPLORATION),
                        new CriterionSelection(second, CriterionRole.TARGET)))));
        assertThat(currentness()).containsExactly("stale", "current");

        editGoal(new UpdateGoalRequest(Change.absent(), Change.to("Thiết kế"), Change.absent(), Change.absent()));
        assertThat(currentness()).containsExactly("stale", "stale");
    }

    @Test
    void removingEveryCriterionMakesResultsStale() throws Exception {
        record(first, partial(first, revisionOf(item)));

        editGoal(new UpdateGoalRequest(Change.absent(), Change.absent(), Change.absent(), Change.to(List.of())));

        assertThat(currentness()).containsExactly("stale");
    }

    @Test
    void newerResultReplacesOnlyTheSameCriterion() throws Exception {
        assessments.record(owner, assessments.admitRun(owner, goal, List.of(revisionOf(item)), first, second),
                draft(partial(first, revisionOf(item)), partial(second, revisionOf(item))));
        clock.advance(Duration.ofMinutes(5));
        record(first, partial(first, revisionOf(item)));

        assertThat(currentness()).containsExactly("current", "historical", "current");
    }

    @Test
    void newerResultTurnsAStaleOneIntoHistory() throws Exception {
        record(first, partial(first, revisionOf(item)));
        item = editEvidence(item);
        clock.advance(Duration.ofMinutes(5));
        record(first, partial(first, revisionOf(item)));

        assertThat(currentness()).containsExactly("current", "historical");
    }

    @Test
    void fr05Ac05InputChangedDuringTheRunIsNeverCurrent() throws Exception {
        record(first, partial(first, revisionOf(item)));
        clock.advance(Duration.ofMinutes(5));
        List<Consumer<Void>> changes = List.of(
                ignored -> item = editEvidence(item),
                ignored -> editGoal(new UpdateGoalRequest(Change.absent(), Change.to("Khác " + UUID.randomUUID()),
                        Change.absent(), Change.absent())));

        for (Consumer<Void> change : changes) {
            UUID pinned = revisionOf(item);
            UUID run = assessments.admitRun(owner, goal, List.of(pinned), first);
            change.accept(null);
            clock.advance(Duration.ofSeconds(1));
            assessments.record(owner, run, draft(partial(first, pinned)));

            assertThat(currentness().getFirst()).isEqualTo("historical");
        }
    }

    @Test
    void availabilityChangeDuringTheRunKeepsTheResultCurrent() throws Exception {
        UUID run = assessments.admitRun(owner, goal, List.of(revisionOf(item)), first);
        editGoal(new UpdateGoalRequest(Change.absent(), Change.absent(), Change.to(5), Change.absent()));

        assessments.record(owner, run, draft(partial(first, revisionOf(item))));

        assertThat(currentness()).containsExactly("current");
    }

    @Test
    void editRacingWithTheResultNeverLeavesItCurrent() throws Exception {
        for (int round = 0; round < 4; round++) {
            UUID pinned = revisionOf(item);
            UUID run = assessments.admitRun(owner, goal, List.of(pinned), first);
            EvidenceResponse before = item;
            GoalSnapshot goalBefore = goal;
            boolean editsEvidence = round % 2 == 0;
            AtomicInteger turn = new AtomicInteger();
            Concurrently.run(2, () -> {
                if (turn.getAndIncrement() == 0) {
                    assessments.record(owner, run, draft(partial(first, pinned)));
                }
                else if (editsEvidence) {
                    item = editEvidence(before);
                }
                else {
                    goal = goals.update(owner, goalBefore.goal().id(), goalBefore.etag(), new UpdateGoalRequest(
                            Change.absent(), Change.to("Mới " + run), Change.absent(), Change.absent()));
                }
                return null;
            });

            assertThat(currentness()).doesNotContain("current");
            clock.advance(Duration.ofMinutes(5));
        }
    }

    @Test
    void twoResultsAtOnceLeaveOneCurrent() throws Exception {
        List<UUID> runs = List.of(assessments.admitRun(owner, goal, List.of(revisionOf(item)), first),
                assessments.admitRun(owner, goal, List.of(revisionOf(item)), first));
        AtomicInteger next = new AtomicInteger();

        Concurrently.run(2, () -> {
            assessments.record(owner, runs.get(next.getAndIncrement()), draft(partial(first, revisionOf(item))));
            return null;
        });

        assertThat(currentness()).containsExactlyInAnyOrder("current", "historical");
    }

    @Test
    void invalidResultIsRejectedAsAWhole() throws Exception {
        UUID revision = revisionOf(item);
        UUID foreign = revisionOf(assessments.createEvidence(owner, goal, TEXT));
        UUID run = assessments.admitRun(owner, goal, List.of(revision), first);
        ConditionDraft r1 = condition("R1", Finding.SUPPORTED);
        ConditionDraft r2 = condition("R2", Finding.MISSING);
        ConditionDraft r3 = condition("R3", Finding.MISSING);
        List<AssessmentDraft> invalid = List.of(
                draft(),
                draft(partial(second, revision)),
                draft(partial(first, revision), partial(first, revision)),
                draft(criterion(first, r1, r2)),
                draft(criterion(first, r1, r2, r3, condition("R4", Finding.MISSING))),
                draft(criterion(first, r1, r2, r2)),
                draft(criterion(first, r2, r3, new ConditionDraft("R1", Finding.SUPPORTED, "a", List.of()))),
                draft(criterion(first, r2, r3, new ConditionDraft("R1", Finding.UNMET, "a", List.of()))),
                draft(criterion(first, r2, r3, new ConditionDraft("R1", Finding.CONFLICTING, "a",
                        List.of(new CitationDraft(revision, 0, 3))))),
                draft(criterion(first, r2, r3, new ConditionDraft("R1", Finding.CONFLICTING, "a",
                        List.of(new CitationDraft(revision, 0, 3), new CitationDraft(revision, 0, 3))))),
                draft(criterion(first, r2, r3, cited(foreign, 0, 3))),
                draft(criterion(first, r2, r3, cited(revision, 0, TEXT.length() + 1))),
                draft(criterion(first, r2, r3, cited(revision, 3, 3))),
                draft(criterion(first, r2, r3, cited(revision, -1, 3))),
                draft(criterion(first, r2, r3, cited(revision, 3, 4))),
                draft(criterion(first, r2, r3, new ConditionDraft("R1", Finding.MISSING, " ", List.of()))),
                draft(new CriterionDraft(first, "a", "", null, List.of(r1, r2, r3))),
                new AssessmentDraft("", List.of(partial(first, revision))));

        for (AssessmentDraft draft : invalid) {
            assertThatExceptionOfType(InvalidAnswerException.class).as(draft.toString())
                    .isThrownBy(() -> assessments.record(owner, run, draft));
        }
        assertThat(listed("")).isEmpty();
    }

    @Test
    void citationsCountCharactersAndNotCodeUnits() throws Exception {
        UUID revision = revisionOf(assessments.createEvidence(owner, goal, "\uD83D\uDE00 cafe\u0301 ok"));

        record(first, revision, criterion(first, cited(revision, 0, 6), condition("R2", Finding.MISSING),
                condition("R3", Finding.MISSING)));

        assertThat(listed("").getFirst().at("/criteria/0/conditions/0/citations/0/excerpt").asString())
                .isEqualTo("\uD83D\uDE00 café");
    }

    @Test
    void oneRunStoresOneAssessment() {
        UUID run = record(first, partial(first, revisionOf(item)));

        assertThatExceptionOfType(DataIntegrityViolationException.class)
                .isThrownBy(() -> assessments.record(owner, run, draft(partial(first, revisionOf(item)))));
    }

    @Test
    void databaseAllowsOneCurrentResultPerCriterion() throws Exception {
        record(first, partial(first, revisionOf(item)));
        clock.advance(Duration.ofMinutes(5));
        record(first, partial(first, revisionOf(item)));

        assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.sql(
                "update criterion_result set currentness = 'current' where goal_id = :goal")
                .param("goal", goal.goal().id()).update());
    }

    @Test
    void evidenceListShowsWhatACurrentResultUses() throws Exception {
        EvidenceResponse unused = assessments.createEvidence(owner, goal, TEXT);
        assertThat(evidenceIds("inUse=true")).isEmpty();
        record(first, partial(first, revisionOf(item)));

        assertThat(evidenceIds("inUse=true")).containsExactly(item.id().toString());
        assertThat(evidenceIds("inUse=false")).containsExactly(unused.id().toString());
        assertThat(evidenceIds("")).hasSize(2);

        editEvidence(item);
        assertThat(evidenceIds("inUse=true")).isEmpty();
    }

    @Test
    void newestAssessmentComesFirstAcrossPages() throws Exception {
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (i != 2) {
                clock.advance(Duration.ofMinutes(3));
            }
            expected.addFirst(record(first, partial(first, revisionOf(item))).toString());
            jdbc.sql("update inference_run set state = 'succeeded' where owner_id = :owner").param("owner", owner)
                    .update();
        }

        assertThat(listed("limit=1").stream().map(entry -> entry.get("runId").asString()).toList())
                .containsExactlyElementsOf(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = { "limit=0", "limit=101", "cursor=bad", "cursor=e30" })
    void invalidQueryIs400(String query) throws Exception {
        expectProblem(api.send(owner, get(path(goal.goal().id()) + "?" + query)), 400, "invalid_request");
    }

    @Test
    void cursorBelongsToItsGoal() throws Exception {
        record(first, partial(first, revisionOf(item)));
        clock.advance(Duration.ofMinutes(3));
        record(first, partial(first, revisionOf(item)));
        String cursor = api.expectBody(api.send(owner, get(path(goal.goal().id()) + "?limit=1")), 200, CONTRACT,
                "AssessmentList").get("nextCursor").asString();
        GoalSnapshot other = assessments.createGoal(owner, first);

        expectProblem(api.send(owner, get(path(other.goal().id())).param("cursor", cursor)), 400, "invalid_request");
    }

    @Test
    void foreignUnknownAndMalformedGoalsLookTheSame() throws Exception {
        record(first, partial(first, revisionOf(item)));
        UUID otherOwner = accounts.create();
        List<String> bodies = new ArrayList<>();

        for (String id : List.of(goal.goal().id().toString(), UUID.randomUUID().toString(), "g1")) {
            bodies.add(api.notFoundBody(api.send(otherOwner, get("/api/v1/goals/" + id + "/assessments")), CONTRACT));
        }

        assertThat(bodies).hasSize(3).containsOnly(bodies.getFirst());
    }

    @Test
    void sessionIsRequired() throws Exception {
        expectProblem(mvc.perform(get(path(goal.goal().id()))).andReturn().getResponse(), 401,
                "authentication_required");
    }

    private ConditionDraft condition(String ref, Finding finding) {
        UUID revision = revisionOf(item);
        List<CitationDraft> citations = switch (finding) {
            case MISSING -> List.of();
            case SUPPORTED, UNMET -> List.of(new CitationDraft(revision, 0, 3));
            case CONFLICTING -> List.of(new CitationDraft(revision, 0, 3), new CitationDraft(revision, 4, 8));
        };
        return new ConditionDraft(ref, finding, "Lý do", citations);
    }

    private ConditionDraft cited(UUID revision, int start, int end) {
        return new ConditionDraft("R1", Finding.SUPPORTED, "Lý do", List.of(new CitationDraft(revision, start, end)));
    }

    private UUID record(UUID criterion, CriterionDraft result) {
        return record(criterion, revisionOf(item), result);
    }

    private UUID record(UUID criterion, UUID evidenceRevision, CriterionDraft result) {
        UUID run = assessments.admitRun(owner, goal, List.of(evidenceRevision), criterion);
        assessments.record(owner, run, draft(result));
        return run;
    }

    private UUID revisionOf(EvidenceResponse evidence) {
        return evidence.current().revisionId();
    }

    private EvidenceResponse editEvidence(EvidenceResponse evidence) {
        return this.evidence.update(owner, evidence.id(), evidence.etag(), new UpdateEvidenceRequest(Change.absent(),
                Change.to(TEXT + " Sửa."), Change.absent(), Change.absent(), Change.absent(), Change.absent()));
    }

    private void editGoal(UpdateGoalRequest request) {
        goal = goals.update(owner, goal.goal().id(), goal.etag(), request);
    }

    private String path(UUID goalId) {
        return "/api/v1/goals/" + goalId + "/assessments";
    }

    private List<JsonNode> listed(String query) throws Exception {
        return api.listAll(owner, path(goal.goal().id()) + "?" + query, CONTRACT, "AssessmentList");
    }

    private List<String> currentness() throws Exception {
        List<String> values = new ArrayList<>();
        for (JsonNode assessment : listed("")) {
            assessment.get("criteria").forEach(result -> values.add(result.get("currentness").asString()));
        }
        return values;
    }

    private List<String> evidenceIds(String query) throws Exception {
        return api.listAll(owner, "/api/v1/goals/" + goal.goal().id() + "/evidence?" + query, "uc02-evidence",
                "EvidenceList").stream().map(entry -> entry.get("id").asString()).toList();
    }

    private JsonNode readRun(UUID run) throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/inference-runs/" + run)), 200, "assessment",
                "AssessmentRunStatus");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }
}
