package com.eterate.controller;

import static com.eterate.support.ScriptedModel.answerOf;
import static com.eterate.support.ScriptedModel.direct;
import static com.eterate.support.ScriptedModel.insufficient;
import static com.eterate.support.ScriptedModel.missing;
import static com.eterate.support.ScriptedModel.partial;
import static com.eterate.support.ScriptedModel.passages;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.ConditionAnswer;
import com.eterate.common.dto.ExclusionBrief;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.MappingAnswer;
import com.eterate.common.dto.request.AssociationTarget;
import com.eterate.common.dto.request.DecideMappingRequest;
import com.eterate.common.dto.response.MappingProposalResponse;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.MappingChoice;
import com.eterate.integration.AssessmentProtocol;
import com.eterate.job.InferenceWorker;
import com.eterate.service.MappingService;
import com.eterate.support.ApiClient;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.ScriptedModel;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import com.eterate.support.TestCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class AssessmentWithMappingTests {

    private static final String TEXT = "Hàm nhận từ 1 đến 5. Gửi 0 và yêu cầu từ chối. Nếu viết nhầm n < 0 thì sai.";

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
    MappingService mappings;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestCriteria criteria;

    @Autowired
    TestAssessments assessments;

    private UUID owner;
    private UUID criterion;
    private UUID other;
    private GoalSnapshot goal;
    private UUID revision;

    @BeforeEach
    void setUp() {
        clock.reset();
        jdbc.sql("update job set state = 'dead', lease_until = null where state in ('ready', 'claimed')").update();
        model.map(prompt -> new MappingAnswer(List.of(passages("R1", direct("S1", "S2")),
                passages("R2", direct("S3", "S3")), passages("R3")), null));
        model.answer(prompt -> partial("S2", "S3"));
        owner = accounts.create();
        criterion = criteria.createPublishedVersion();
        other = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion, other);
        revision = assessments.createEvidence(owner, goal, TEXT).current().revisionId();
    }

    @Test
    void fr05Ac04CitationsSayWhetherTheOwnerReviewedTheLink() throws Exception {
        MappingProposalResponse reviewed = map(criterion).getFirst();
        UUID decision = decide(reviewed, MappingChoice.CONFIRM);
        model.answer(prompt -> answerOf(finding("R1", "S2"), finding("R2", "S3"), finding("R3", "S3")));

        JsonNode saved = assess(List.of(decision), criterion);

        assertThat(saved.get("mappingDecisionIds")).isEqualTo(json.valueToTree(List.of(decision)));
        assertThat(citation(saved, 0).get("mappingStatus").asString()).isEqualTo("reviewed");
        assertThat(citation(saved, 0).get("mappingDecisionId").asString()).isEqualTo(decision.toString());
        assertThat(citation(saved, 1).get("mappingStatus").asString()).isEqualTo("provisional");
        assertThat(citation(saved, 1).get("mappingDecisionId").isNull()).isTrue();
        assertThat(citation(saved, 2).get("mappingStatus").asString()).isEqualTo("direct");
        assertThat(model.prompts().getFirst().exclusions()).isEmpty();
    }

    @Test
    void fr05Ac04RejectedLinkIsExcludedEvenWhenTheCallerLeavesItOut() throws Exception {
        MappingProposalResponse rejected = map(criterion).getFirst();
        UUID decision = decide(rejected, MappingChoice.REJECT);
        model.answer(prompt -> answerOf(missing("R1"), finding("R2", "S1"), missing("R3")));

        JsonNode saved = assess(List.of(), criterion);

        assertThat(model.prompts().getFirst().exclusions())
                .containsExactly(new ExclusionBrief("R1", List.of("S1", "S2")));
        assertThat(new AssessmentProtocol().message(model.prompts().getFirst())).contains("<exclusions>",
                "{\"condition\":\"R1\",\"segments\":[\"S1\",\"S2\"]}", "The learner removed the links");
        assertThat(saved.get("mappingDecisionIds")).isEqualTo(json.valueToTree(List.of(decision)));
        assertThat(citation(saved, 1).get("excerpt").asString()).isEqualTo("Hàm nhận từ 1 đến 5.");
    }

    @Test
    void answerThatCitesARejectedLinkIsInvalid() throws Exception {
        decide(map(criterion).getFirst(), MappingChoice.REJECT);
        model.answer(prompt -> partial("S2", "S3"));

        UUID run = assessments.admitRun(owner, goal, List.of(revision), criterion);
        worker.processNext();

        assertThat(jdbc.sql("select reason from inference_run where id = :run").param("run", run)
                .query(String.class).single()).isEqualTo("invalid_output");
        assertThat(model.prompts()).hasSize(2);
    }

    @Test
    void fr05Ac04RejectingEverythingStillGivesAResult() throws Exception {
        map(criterion).forEach(proposal -> decide(proposal, MappingChoice.REJECT));
        model.answer(prompt -> insufficient());

        JsonNode saved = assess(List.of(), criterion);

        assertThat(saved.at("/criteria/0/support").asString()).isEqualTo("insufficient");
        assertThat(saved.at("/criteria/0/currentness").asString()).isEqualTo("current");
        assertThat(saved.get("mappingDecisionIds").size()).isEqualTo(2);
    }

    @Test
    void laterConfirmationOfTheSamePassageOutweighsAnOlderRejection() throws Exception {
        decide(map(criterion).getFirst(), MappingChoice.REJECT);
        UUID confirmed = decide(map(criterion).getFirst(), MappingChoice.CONFIRM);

        JsonNode saved = assess(List.of(confirmed), criterion);

        assertThat(model.prompts().getFirst().exclusions()).isEmpty();
        assertThat(citation(saved, 0).get("mappingDecisionId").asString()).isEqualTo(confirmed.toString());
    }

    @Test
    void correctedLinkCountsWhereTheOwnerPutIt() throws Exception {
        MappingProposalResponse proposal = map(criterion).getFirst();
        UUID decision = mappings.decide(owner, proposal.proposalId(), "correct", new DecideMappingRequest(null,
                MappingChoice.CORRECT, null, new AssociationTarget(criterion, "R3", revision, 21, 46))).decisionId();
        model.answer(prompt -> answerOf(finding("R1", "S1"), missing("R2"), finding("R3", "S2")));

        JsonNode saved = assess(List.of(decision), criterion);

        assertThat(citation(saved, 0).get("mappingStatus").asString()).isEqualTo("direct");
        assertThat(citation(saved, 2).get("mappingStatus").asString()).isEqualTo("reviewed");
    }

    @Test
    void onlyTheLatestDecisionsInsideTheScopeCanBeUsed() throws Exception {
        MappingProposalResponse proposal = map(criterion).getFirst();
        UUID older = decide(proposal, MappingChoice.CONFIRM);
        UUID latest = mappings.decide(owner, proposal.proposalId(), "again", new DecideMappingRequest(older,
                MappingChoice.CONFIRM, "Đã xem lại.", null)).decisionId();
        UUID unused = assessments.createEvidence(owner, goal, TEXT).current().revisionId();

        expectScopeProblem(admit(List.of(older), revision, criterion));
        expectScopeProblem(admit(List.of(latest), revision, other));
        expectScopeProblem(admit(List.of(latest), unused, criterion));
        api.expectProblem(admit(List.of(latest, UUID.randomUUID()), revision, criterion), 404, "resource_not_found",
                "assessment");
        api.expectBody(admit(List.of(latest), revision, criterion), 202, "assessment", "AssessmentAccepted");
    }

    @Test
    void decisionOfAnotherOwnerLooksUnknown() throws Exception {
        UUID stranger = accounts.create();
        GoalSnapshot theirGoal = assessments.createGoal(stranger, criterion);
        UUID theirRevision = assessments.createEvidence(stranger, theirGoal, TEXT).current().revisionId();
        UUID run = assessments.admitMapping(stranger, theirGoal, List.of(theirRevision), criterion);
        worker.processNext();
        MappingProposalResponse theirs = mappings.listProposals(stranger, run, null, 20).items().getFirst();
        UUID decision = mappings.decide(stranger, theirs.proposalId(), "key",
                new DecideMappingRequest(null, MappingChoice.CONFIRM, null, null)).decisionId();

        api.expectProblem(admit(List.of(decision), revision, criterion), 404, "resource_not_found", "assessment");
    }

    @Test
    void nfr04Ac02ChangedDecisionMakesOnlyTheDependentResultStale() throws Exception {
        MappingProposalResponse proposal = map(criterion).getFirst();
        UUID decision = decide(proposal, MappingChoice.CONFIRM);
        assess(List.of(decision), criterion, other);
        assertThat(currentness()).containsExactly("current", "current");

        mappings.decide(owner, proposal.proposalId(), "later", new DecideMappingRequest(decision,
                MappingChoice.REJECT, null, null));

        assertThat(currentness()).containsExactly("stale", "current");
    }

    @Test
    void confirmingALinkUsedProvisionallyKeepsTheResult() throws Exception {
        List<MappingProposalResponse> proposals = map(criterion);
        assess(List.of(), criterion);

        decide(proposals.getFirst(), MappingChoice.CONFIRM);
        assertThat(currentness()).containsExactly("current");
        decide(proposals.getLast(), MappingChoice.REJECT);
        assertThat(currentness()).containsExactly("stale");
    }

    @Test
    void fr05Ac05RejectionDuringTheRunCannotProduceACurrentResult() throws Exception {
        MappingProposalResponse proposal = map(criterion).getFirst();
        model.answer(prompt -> {
            decide(proposal, MappingChoice.REJECT);
            return partial("S2", "S3");
        });

        assess(List.of(), criterion);

        assertThat(currentness()).containsExactly("historical");
    }

    @Test
    void disputeCanReturnToTheMappingThatWasUsed() throws Exception {
        List<MappingProposalResponse> proposals = map(criterion);
        UUID decision = decide(proposals.getFirst(), MappingChoice.CONFIRM);
        String assessment = assess(List.of(decision), criterion).get("assessmentId").asString();

        JsonNode dispute = api.expectBody(api.send(owner, post("/api/v1/assessments/" + assessment + "/disputes")
                .header(ApiHeaders.IDEMPOTENCY_KEY, "dispute"), """
                {"reason":"Sai chỗ","reviewTarget":"mapping"}"""),
                201, "uc03-dispute", "DisputeRecorded");

        assertThat(dispute.toString()).contains(proposals.getLast().proposalId().toString(), decision.toString());
    }

    private ConditionAnswer finding(String ref, String segment) {
        return new ConditionAnswer(ref, Finding.SUPPORTED, List.of(segment), "Có nêu.");
    }

    private List<MappingProposalResponse> map(UUID... selected) {
        UUID run = assessments.admitMapping(owner, goal, List.of(revision), selected);
        worker.processNext();
        return mappings.listProposals(owner, run, null, 20).items();
    }

    private UUID decide(MappingProposalResponse proposal, MappingChoice choice) {
        return mappings.decide(owner, proposal.proposalId(), UUID.randomUUID().toString(),
                new DecideMappingRequest(null, choice, null, null)).decisionId();
    }

    private MockHttpServletResponse admit(List<UUID> decisions, UUID evidence, UUID... selected) throws Exception {
        ObjectNode body = json.createObjectNode().put("taskKind", "assessment")
                .put("goalRevisionId", goal.goal().revisionId().toString());
        body.set("evidenceRevisionIds", json.valueToTree(List.of(evidence)));
        body.set("criterionVersionIds", json.valueToTree(Arrays.asList(selected)));
        body.set("mappingDecisionIds", json.valueToTree(decisions));
        return api.send(owner, post("/api/v1/goals/" + goal.goal().id() + "/inference-runs")
                .header(ApiHeaders.IDEMPOTENCY_KEY, UUID.randomUUID().toString()), body.toString());
    }

    private JsonNode assess(List<UUID> decisions, UUID... selected) throws Exception {
        api.expectBody(admit(decisions, revision, selected), 202, "assessment", "AssessmentAccepted");
        assertThat(worker.processNext()).isTrue();
        return saved();
    }

    private JsonNode saved() throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/goals/" + goal.goal().id() + "/assessments")), 200,
                "uc03-assessments", "AssessmentList").at("/items/0");
    }

    private JsonNode citation(JsonNode assessment, int condition) {
        return assessment.at("/criteria/0/conditions/" + condition + "/citations/0");
    }

    private List<String> currentness() {
        return jdbc.sql("""
                select result.currentness from criterion_result result
                where result.goal_id = :goal
                order by result.criterion_version_id <> :criterion""").param("goal", goal.goal().id())
                .param("criterion", criterion).query(String.class).list();
    }

    private void expectScopeProblem(MockHttpServletResponse response) throws Exception {
        JsonNode problem = api.expectProblem(response, 422, "invalid_scope", "assessment");
        assertThat(problem.at("/errors/0/pointer").asString()).isEqualTo("#/mappingDecisionIds");
    }
}
