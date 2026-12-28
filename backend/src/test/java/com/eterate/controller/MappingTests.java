package com.eterate.controller;

import static com.eterate.support.ScriptedModel.direct;
import static com.eterate.support.ScriptedModel.noMatch;
import static com.eterate.support.ScriptedModel.passages;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.MappingAnswer;
import com.eterate.common.dto.PassageAnswer;
import com.eterate.common.dto.SegmentBrief;
import com.eterate.common.dto.request.CreateGoalRequest;
import com.eterate.common.dto.request.CriterionSelection;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.request.UpdateGoalRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.enums.CriterionRole;
import com.eterate.common.enums.PassageLink;
import com.eterate.job.InferenceWorker;
import com.eterate.service.EvidenceService;
import com.eterate.service.GoalService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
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
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class MappingTests {

    private static final String CONTRACT = "uc03-mapping";
    private static final JsonNode EXAMPLES = ContractFixtures.read(CONTRACT).get("scenarios");
    private static final String TEXT = "Hàm nhận từ 1 đến 5. Gửi 0 và yêu cầu từ chối. Nếu viết nhầm n < 0 thì sai.";
    private static final String REASON = "Nêu đầu vào của ca thử.";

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

    private UUID owner;
    private UUID criterion;
    private GoalSnapshot goal;
    private EvidenceResponse item;

    @BeforeEach
    void setUp() {
        clock.reset();
        jdbc.sql("update job set state = 'dead', lease_until = null where state in ('ready', 'claimed')").update();
        model.map(prompt -> twoProposals());
        owner = accounts.create();
        criterion = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion);
        item = assessments.createEvidence(owner, goal, TEXT);
    }

    @Test
    void mappingRunIsAdmittedAndPolledWithItsOwnShape() throws Exception {
        MockHttpServletResponse response = admit("key", runBody(""));
        JsonNode accepted = api.expectBody(response, 202, "assessment", "MappingAccepted");
        String run = accepted.get("id").asString();

        assertThat(accepted.get("acceptedScope").has("mappingDecisionIds")).isFalse();
        assertThat(status(run).get("state").asString()).isEqualTo("pending");
        api.expectProblem(api.send(owner, get(path(run))), 409, "mapping_not_ready", CONTRACT);

        assertThat(worker.processNext()).isTrue();

        assertThat(status(run).get("state").asString()).isEqualTo("succeeded");
        assertThat(admit("key", runBody("")).getContentAsString()).isEqualTo(response.getContentAsString());
        assertThat(jdbc.sql("select count(*) from assessment where owner_id = :owner").param("owner", owner)
                .query(Integer.class).single()).isZero();
    }

    @Test
    void decisionsBelongOnlyToAssessmentRuns() throws Exception {
        String assessment = runBody("").replace("\"mapping\"", "\"assessment\"");

        for (String body : List.of(runBody(",\"mappingDecisionIds\":[]"), assessment)) {
            JsonNode problem = api.expectProblem(admit("key", body), 422, "invalid_input", "assessment");
            assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/mappingDecisionIds");
        }
    }

    @Test
    void criterionOfAnyRoleCanBeMappedButNotAssessed() throws Exception {
        goal = goals.create(owner, "exploring", new CreateGoalRequest("Tìm hiểu", null, null,
                List.of(new CriterionSelection(criterion, CriterionRole.EXPLORATION))));
        item = assessments.createEvidence(owner, goal, TEXT);

        api.expectBody(admit("map", runBody("")), 202, "assessment", "MappingAccepted");
        api.expectProblem(admit("assess", runBody(",\"mappingDecisionIds\":[]").replace("\"mapping\"",
                "\"assessment\"")), 422, "invalid_scope", "assessment");
    }

    @Test
    void fr05Ac01ProposalShowsTheExactPassageAndItsOrigin() throws Exception {
        UUID run = map();

        JsonNode page = proposals(run);

        assertThat(model.prompts().getFirst().evidence().getFirst().segments()).extracting(SegmentBrief::text)
                .containsExactly("Hàm nhận từ 1 đến 5.", "Gửi 0 và yêu cầu từ chối.", "Nếu viết nhầm n < 0 thì sai.");
        assertThat(page.propertyNames())
                .containsExactlyInAnyOrderElementsOf(EXAMPLES.at("/list/response/body").propertyNames());
        assertThat(page.get("runId").asString()).isEqualTo(run.toString());
        assertThat(page.get("methodVersion").asString()).isEqualTo("mapping-v1");
        assertThat(page.get("currentness").asString()).isEqualTo("current");
        assertThat(page.get("items").size()).isEqualTo(2);
        JsonNode first = page.at("/items/0");
        assertThat(first.at("/original/criterionVersionId").asString()).isEqualTo(criterion.toString());
        assertThat(first.at("/original/conditionRef").asString()).isEqualTo("R1");
        assertThat(first.at("/original/evidenceRevisionId").asString()).isEqualTo(revision().toString());
        assertThat(first.at("/original/excerpt").asString())
                .isEqualTo("Hàm nhận từ 1 đến 5. Gửi 0 và yêu cầu từ chối.");
        assertThat(first.at("/original/start").asInt()).isZero();
        assertThat(first.at("/original/end").asInt()).isEqualTo(46);
        assertThat(first.get("reason").asString()).isEqualTo(REASON);
        assertThat(first.get("latestDecision").isNull()).isTrue();
        assertThat(page.at("/items/1/original/excerpt").asString()).isEqualTo("Nếu viết nhầm n < 0 thì sai.");
        assertThat(jdbc.sql("select model_origin from evidence_mapping where run_id = :run").param("run", run)
                .query(String.class).single()).isEqualTo("fixture-adapter");
    }

    @Test
    void fr05Ac01UnrelatedEvidenceIsExplained() throws Exception {
        model.map(prompt -> new MappingAnswer(List.of(passages("R1", nearby("S1")), passages("R2"), passages("R3")),
                "Minh chứng nói về chuyện khác."));

        JsonNode page = proposals(map());

        assertThat(page.get("items").size()).isZero();
        assertThat(page.get("noAssociationReason").asString()).isEqualTo("Minh chứng nói về chuyện khác.");
    }

    @Test
    void reasonsOfSeveralCriteriaAreJoinedOnlyWhenNothingMatched() throws Exception {
        UUID other = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion, other);
        item = assessments.createEvidence(owner, goal, TEXT);
        List<String> reasons = new ArrayList<>(List.of("Lý do một.", "Lý do hai."));
        model.map(prompt -> noMatch(next(reasons)));

        assertThat(proposals(map(criterion, other)).get("noAssociationReason").asString().lines())
                .containsExactlyInAnyOrder("Lý do một.", "Lý do hai.");

        List<MappingAnswer> mixed = new ArrayList<>(List.of(twoProposals(), noMatch("Không có.")));
        model.map(prompt -> next(mixed));
        JsonNode page = proposals(map(criterion, other));
        assertThat(page.get("items").size()).isEqualTo(2);
        assertThat(page.get("noAssociationReason").isNull()).isTrue();
    }

    @Test
    void fr05Ac02InventedPassageFailsTheRunAfterOneMoreTry() throws Exception {
        model.map(prompt -> new MappingAnswer(List.of(passages("R1", direct("S1", "S9")), passages("R2"),
                passages("R3")), null));

        UUID run = map();

        assertThat(status(run.toString()).get("reason").asString()).isEqualTo("invalid_output");
        assertThat(model.prompts()).hasSize(2);
        api.expectProblem(api.send(owner, get(path(run))), 409, "mapping_not_ready", CONTRACT);
    }

    @Test
    void fr05Ac05ChangedInputsMakeTheMappingHistorical() throws Exception {
        UUID run = map();
        goal = goals.update(owner, goalId(), goal.etag(), new UpdateGoalRequest(Change.absent(), Change.absent(),
                Change.to(45), Change.absent()));
        assertThat(proposals(run).get("currentness").asString()).isEqualTo("current");
        String proposal = proposals(run).at("/items/0/proposalId").asString();

        evidence.update(owner, item.id(), item.etag(), new UpdateEvidenceRequest(Change.absent(),
                Change.to("Gửi 6."), Change.absent(), Change.absent(), Change.absent(), Change.absent()));

        JsonNode page = proposals(run);
        assertThat(page.get("currentness").asString()).isEqualTo("historical");
        assertThat(page.at("/items/0/original/excerpt").asString()).startsWith("Hàm nhận");
        expectProblem(decide(proposal, "key", decision(null, "confirm")), 409, "mapping_stale");
    }

    @Test
    void criterionRemovedFromTheGoalMakesTheMappingHistorical() throws Exception {
        UUID run = map();

        goals.update(owner, goalId(), goal.etag(), new UpdateGoalRequest(Change.absent(), Change.absent(),
                Change.absent(), Change.to(List.of())));

        assertThat(proposals(run).get("currentness").asString()).isEqualTo("historical");
    }

    @Test
    void pagesFollowOneRunOnly() throws Exception {
        UUID run = map();
        UUID other = map();

        List<JsonNode> all = api.listAll(owner, path(run) + "?limit=1", CONTRACT, "ProposalPage");
        String cursor = api.expectBody(api.send(owner, get(path(run) + "?limit=1")), 200, CONTRACT, "ProposalPage")
                .get("nextCursor").asString();

        assertThat(all).extracting(entry -> entry.at("/original/conditionRef").asString()).containsExactly("R1", "R2");
        api.expectProblem(api.send(owner, get(path(other)).param("cursor", cursor)), 400, "invalid_request", CONTRACT);
        api.expectProblem(api.send(owner, get(path(run)).param("cursor", "x")), 400, "invalid_request", CONTRACT);
        api.expectProblem(api.send(owner, get(path(run)).param("limit", "0")), 400, "invalid_request", CONTRACT);
    }

    @Test
    void foreignUnknownAndAssessmentRunsLookTheSame() throws Exception {
        UUID run = map();
        String proposal = proposals(run).at("/items/0/proposalId").asString();
        UUID assessment = assessments.admitRun(owner, goal, List.of(revision()), criterion);
        UUID otherOwner = accounts.create();
        List<String> bodies = new ArrayList<>();

        bodies.add(api.notFoundBody(api.send(otherOwner, get(path(run))), CONTRACT));
        bodies.add(api.notFoundBody(api.send(owner, get(path(UUID.randomUUID()))), CONTRACT));
        bodies.add(api.notFoundBody(api.send(owner, get(path(assessment))), CONTRACT));
        bodies.add(api.notFoundBody(decide(otherOwner, proposal, "key", decision(null, "confirm")), CONTRACT));
        bodies.add(api.notFoundBody(decide(UUID.randomUUID().toString(), "key", decision(null, "confirm")), CONTRACT));

        assertThat(bodies).hasSize(5).containsOnly(bodies.getFirst());
        assertThat(proposals(run).at("/items/0/latestDecision").isNull()).isTrue();
    }

    @Test
    void fr05Ac03EveryDecisionIsKeptBesideTheOriginal() throws Exception {
        UUID run = map();
        JsonNode proposal = proposals(run).at("/items/1");
        String id = proposal.get("proposalId").asString();

        JsonNode confirmed = expectDecision(decide(id, "confirm", decision(null, "confirm")));
        assertThat(confirmed.propertyNames())
                .containsExactlyInAnyOrderElementsOf(EXAMPLES.at("/confirm/response/body").propertyNames());
        assertThat(confirmed.get("association")).isEqualTo(proposal.get("original"));

        JsonNode corrected = expectDecision(decide(id, "correct", correction(confirmed, criterion, "R3", revision(),
                21, 46)));
        assertThat(corrected.at("/association/conditionRef").asString()).isEqualTo("R3");
        assertThat(corrected.at("/association/excerpt").asString()).isEqualTo("Gửi 0 và yêu cầu từ chối.");

        JsonNode rejected = expectDecision(decide(id, "reject", """
                {"expectedDecisionId":"%s","choice":"reject","reason":" Không đúng chỗ. ","correction":null}"""
                .formatted(corrected.get("decisionId").asString())));
        assertThat(rejected.get("association").isNull()).isTrue();
        assertThat(rejected.get("reason").asString()).isEqualTo("Không đúng chỗ.");

        JsonNode listed = proposals(run).at("/items/1");
        assertThat(listed.get("original")).isEqualTo(proposal.get("original"));
        assertThat(listed.get("latestDecision")).isEqualTo(rejected);
        assertThat(jdbc.sql("select choice from mapping_decision where proposal_id = cast(:id as uuid) order by id")
                .param("id", id).query(String.class).list()).containsExactly("confirm", "correct", "reject");
    }

    @Test
    void repeatedDecisionReturnsTheFirstResponse() throws Exception {
        String id = proposals(map()).at("/items/0/proposalId").asString();
        MockHttpServletResponse first = decide(id, "key", decision(null, "confirm"));
        expectDecision(decide(id, "later", decision(expectDecision(first), "reject")));

        assertThat(decide(id, "key", decision(null, "confirm")).getContentAsString())
                .isEqualTo(first.getContentAsString());
        expectProblem(decide(id, "key", decision(null, "reject")), 409, "idempotency_conflict");
        expectProblem(decide(id, "stale", decision(null, "confirm")), 409, "decision_changed");
        expectProblem(decide(id, "stale", decision(expectDecision(first), "confirm")), 409, "decision_changed");
    }

    @Test
    void twoTabsDecideOnce() throws Exception {
        String id = proposals(map()).at("/items/0/proposalId").asString();
        List<String> choices = new ArrayList<>(List.of("confirm", "reject"));

        List<MockHttpServletResponse> responses = Concurrently.run(2, () -> {
            String choice = next(choices);
            return decide(id, choice, decision(null, choice));
        });

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(201, 409);
        assertThat(jdbc.sql("select count(*) from mapping_decision where proposal_id = cast(:id as uuid)")
                .param("id", id).query(Integer.class).single()).isOne();
    }

    @Test
    void correctionStaysInsideTheRun() throws Exception {
        UUID outside = criteria.createPublishedVersion();
        UUID otherItem = assessments.createEvidence(owner, goal, TEXT).current().revisionId();
        String id = proposals(map()).at("/items/0/proposalId").asString();
        List<String> bodies = List.of(correction(null, outside, "R1", revision(), 0, 5),
                correction(null, criterion, "R9", revision(), 0, 5), correction(null, criterion, "R1", otherItem, 0, 5),
                correction(null, criterion, "R1", revision(), 0, 999),
                correction(null, criterion, "R1", revision(), 5, 5),
                correction(null, criterion, "R1", revision(), 20, 21));
        List<String> pointers = new ArrayList<>();

        for (String body : bodies) {
            pointers.add(expectProblem(decide(id, "key", body), 422, "invalid_mapping").at("/errors/0/pointer")
                    .asString());
        }

        assertThat(pointers).containsExactly("#/correction/conditionRef", "#/correction/conditionRef",
                "#/correction/evidenceRevisionId", "#/correction/end", "#/correction/end", "#/correction/end");
    }

    @ParameterizedTest
    @ValueSource(strings = { "{}", "{\"expectedDecisionId\":null,\"choice\":\"confirm\",\"reason\":null}",
            "{\"expectedDecisionId\":null,\"choice\":\"confirm\",\"correction\":null}",
            "{\"choice\":\"confirm\",\"reason\":null,\"correction\":null}",
            "{\"expectedDecisionId\":null,\"choice\":\"maybe\",\"reason\":null,\"correction\":null}",
            "{\"expectedDecisionId\":null,\"choice\":\"confirm\",\"reason\":\" \",\"correction\":null}",
            "{\"expectedDecisionId\":null,\"choice\":\"correct\",\"reason\":null,\"correction\":null}" })
    void invalidDecisionBodyIs422(String body) throws Exception {
        String id = proposals(map()).at("/items/0/proposalId").asString();

        expectProblem(decide(id, "key", body), 422, "invalid_input");
    }

    @ParameterizedTest
    @CsvSource({ "confirm", "reject" })
    void correctionIsOnlyForCorrecting(String choice) throws Exception {
        String id = proposals(map()).at("/items/0/proposalId").asString();
        String body = correction(null, criterion, "R1", revision(), 0, 5).replace("\"correct\"", "\"" + choice + "\"");

        assertThat(expectProblem(decide(id, "key", body), 422, "invalid_input").at("/errors/0/pointer").asString())
                .isEqualTo("#/correction");
    }

    @Test
    void sessionIsRequired() throws Exception {
        api.expectProblem(api.send(get(path(UUID.randomUUID()))), 401, "authentication_required", CONTRACT);
        api.expectProblem(api.send(post("/api/v1/mapping-proposals/" + UUID.randomUUID() + "/decisions"),
                decision(null, "confirm")), 401, "authentication_required", CONTRACT);
    }

    private static MappingAnswer twoProposals() {
        return new MappingAnswer(List.of(passages("R1", direct("S1", "S2")), passages("R2", direct("S3", "S3"),
                nearby("S1")), passages("R3", nearby("S2"))), null);
    }

    private static PassageAnswer nearby(String ref) {
        return new PassageAnswer(ref, ref, PassageLink.TOPIC_ONLY, "Chỉ gần chủ đề.");
    }

    private static synchronized <T> T next(List<T> items) {
        return items.removeFirst();
    }

    private UUID map() {
        return map(criterion);
    }

    private UUID map(UUID... selected) {
        UUID run = assessments.admitMapping(owner, goal, List.of(revision()), selected);
        worker.processNext();
        return run;
    }

    private UUID goalId() {
        return goal.goal().id();
    }

    private UUID revision() {
        return item.current().revisionId();
    }

    private String path(Object run) {
        return "/api/v1/inference-runs/" + run + "/mapping-proposals";
    }

    private String runBody(String extra) {
        return """
                {"taskKind":"mapping","goalRevisionId":"%s","evidenceRevisionIds":["%s"],
                "criterionVersionIds":["%s"]%s}"""
                .formatted(goal.goal().revisionId(), revision(), criterion, extra);
    }

    private MockHttpServletResponse admit(String key, String body) throws Exception {
        return api.send(owner, post("/api/v1/goals/" + goalId() + "/inference-runs")
                .header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private JsonNode status(String run) throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/inference-runs/" + run)), 200, "assessment",
                "MappingRunStatus");
    }

    private JsonNode proposals(UUID run) throws Exception {
        return api.expectBody(api.send(owner, get(path(run))), 200, CONTRACT, "ProposalPage");
    }

    private String decision(JsonNode previous, String choice) {
        return json.createObjectNode().put("expectedDecisionId", idOf(previous)).put("choice", choice)
                .putNull("reason").putNull("correction").toString();
    }

    private String correction(JsonNode previous, UUID criterionVersionId, String conditionRef, UUID revisionId,
            int start, int end) {
        return json.createObjectNode().put("expectedDecisionId", idOf(previous)).put("choice", "correct")
                .putNull("reason").set("correction", json.createObjectNode()
                        .put("criterionVersionId", criterionVersionId.toString()).put("conditionRef", conditionRef)
                        .put("evidenceRevisionId", revisionId.toString()).put("start", start).put("end", end))
                .toString();
    }

    private String idOf(JsonNode decision) {
        return decision == null ? null : decision.get("decisionId").asString();
    }

    private MockHttpServletResponse decide(String proposal, String key, String body) throws Exception {
        return decide(owner, proposal, key, body);
    }

    private MockHttpServletResponse decide(UUID user, String proposal, String key, String body) throws Exception {
        return api.send(user, post("/api/v1/mapping-proposals/" + proposal + "/decisions")
                .header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private JsonNode expectDecision(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 201, CONTRACT, "Decision");
    }

    private JsonNode expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        return api.expectProblem(response, status, code, CONTRACT);
    }
}
