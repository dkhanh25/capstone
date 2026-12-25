package com.eterate.controller;

import static com.eterate.support.TestAssessments.draft;
import static com.eterate.support.TestAssessments.partial;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.service.EvidenceService;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;

@IntegrationTest
@ExtendWith(OutputCaptureExtension.class)
class DisputeTests {

    private static final String CONTRACT = "uc03-dispute";
    private static final JsonNode FIXTURE = ContractFixtures.read(CONTRACT);
    private static final String BODY = FIXTURE.at("/request/body").toString();
    private static final String MAPPING_BODY = FIXTURE.at("/alternatives/mapping/requestOverride/body").toString();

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
    EvidenceService evidence;

    private UUID owner;
    private UUID criterion;
    private GoalSnapshot goal;
    private EvidenceResponse item;
    private String assessment;

    @BeforeEach
    void setUp() {
        clock.reset();
        owner = accounts.create();
        criterion = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion);
        item = assessments.createEvidence(owner, goal, "Gửi 0 và yêu cầu từ chối.");
        assessment = createAssessment();
    }

    @Test
    void fr06Ac06DisputeIsRecordedWithoutTouchingTheAssessment() throws Exception {
        String before = snapshot();

        JsonNode recorded = expectRecorded(submit("key", BODY));

        assertThat(recorded.get("assessmentId").asString()).isEqualTo(assessment);
        assertThat(recorded.get("reason")).isEqualTo(FIXTURE.at("/response/body/reason"));
        assertThat(recorded.get("createdAt").asString()).isEqualTo("2026-12-20T10:00:00Z");
        JsonNode review = recorded.get("review");
        assertThat(review.get("target").asString()).isEqualTo("evidence");
        assertThat(review.get("goalId").asString()).isEqualTo(goal.goal().id().toString());
        assertThat(review.get("goalRevisionId").asString()).isEqualTo(goal.goal().revisionId().toString());
        assertThat(review.at("/criterionVersionIds/0").asString()).isEqualTo(criterion.toString());
        assertThat(review.at("/evidenceRevisionIds/0").asString())
                .isEqualTo(item.current().revisionId().toString());
        assertThat(snapshot()).isEqualTo(before);
        assertThat(disputeCount()).isEqualTo(1);
    }

    @Test
    void historicalAssessmentCanBeDisputedOnItsOriginalInputs() throws Exception {
        String original = item.current().revisionId().toString();
        evidence.update(owner, item.id(), item.etag(), new UpdateEvidenceRequest(Change.absent(), Change.to("Khác"),
                Change.absent(), Change.absent(), Change.absent(), Change.absent()));

        JsonNode recorded = expectRecorded(submit("key", BODY));

        assertThat(recorded.at("/review/evidenceRevisionIds/0").asString()).isEqualTo(original);
    }

    @Test
    void mappingReviewIsUnavailableAndKeepsTheKeyFree() throws Exception {
        expectProblem(submit("key", MAPPING_BODY), 422, "mapping_review_unavailable");
        assertThat(disputeCount()).isZero();

        expectRecorded(submit("key", BODY));
    }

    @Test
    void repeatedSubmitReturnsTheFirstResponse() throws Exception {
        MockHttpServletResponse first = submit("key", BODY);
        MockHttpServletResponse repeated = submit("key", BODY.replace("\"reason\":\"", "\"reason\":\"  "));

        expectRecorded(repeated);
        assertThat(repeated.getContentAsString()).isEqualTo(first.getContentAsString());
        expectProblem(submit("key", MAPPING_BODY), 409, "idempotency_conflict");
        String other = createAssessment();
        expectProblem(submit(owner, other, "key", BODY), 409, "idempotency_conflict");
        assertThat(disputeCount()).isEqualTo(1);
        expectRecorded(submit("another", BODY));
        assertThat(disputeCount()).isEqualTo(2);
    }

    @Test
    void simultaneousSubmitsRecordOneDispute() throws Exception {
        List<MockHttpServletResponse> responses = Concurrently.run(6, () -> submit("key", BODY));

        for (MockHttpServletResponse response : responses) {
            assertThat(response.getStatus()).isEqualTo(201);
            assertThat(response.getContentAsString()).isEqualTo(responses.getFirst().getContentAsString());
        }
        assertThat(disputeCount()).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"reason\":\"  \",\"reviewTarget\":\"evidence\"}",
            "{\"reason\":null,\"reviewTarget\":\"evidence\"}",
            "{\"reviewTarget\":\"evidence\"}",
            "{\"reason\":\"a\"}",
            "{\"reason\":\"a\",\"reviewTarget\":\"plan\"}",
            "{\"reason\":5,\"reviewTarget\":\"evidence\"}",
            "{\"reason\":\"a\",\"reviewTarget\":\"evidence\",\"support\":\"supported\"}" })
    void invalidBodyIs422(String body) throws Exception {
        expectProblem(submit("key", body), 422, "invalid_dispute");
        assertThat(disputeCount()).isZero();
    }

    @Test
    void brokenJsonOrKeyIs400() throws Exception {
        expectProblem(submit("key", "{"), 400, "invalid_request");
        expectProblem(submit("bad key", BODY), 400, "invalid_request");
        expectProblem(api.send(owner, post(path(assessment)), BODY), 400, "invalid_request");
    }

    @Test
    void foreignUnknownAndMalformedAssessmentsLookTheSame() throws Exception {
        UUID otherOwner = accounts.create();
        List<String> bodies = new ArrayList<>();
        for (String id : List.of(assessment, UUID.randomUUID().toString(), "as1")) {
            bodies.add(api.notFoundBody(submit(otherOwner, id, "key", BODY), CONTRACT));
        }

        assertThat(bodies).hasSize(3).containsOnly(bodies.getFirst());
        assertThat(disputeCount()).isZero();
    }

    @Test
    void databaseRejectsADisputeByAnotherOwner() {
        assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.sql("""
                insert into assessment_dispute (id, owner_id, assessment_id, reason, review_target, created_at)
                values (gen_random_uuid(), :owner, cast(:assessment as uuid), 'a', 'evidence', now())""")
                .param("owner", accounts.create()).param("assessment", assessment).update());
    }

    @Test
    void reasonNeverReachesTheLog(CapturedOutput output) throws Exception {
        String secret = "lý do riêng " + UUID.randomUUID();
        expectRecorded(submit("key", "{\"reason\":\"" + secret + "\",\"reviewTarget\":\"evidence\"}"));
        expectProblem(submit("other", "{\"reason\":\"" + secret + "\",\"reviewTarget\":\"x\"}"), 422,
                "invalid_dispute");

        assertThat(output.getAll()).doesNotContain(secret);
    }

    @Test
    void sessionIsRequired() throws Exception {
        expectProblem(mvc.perform(post(path(assessment))).andReturn().getResponse(), 401, "authentication_required");
    }

    private String createAssessment() {
        UUID revision = item.current().revisionId();
        UUID run = assessments.admitRun(owner, goal, List.of(revision), criterion);
        assessments.record(owner, run, draft(partial(criterion, revision)));
        return jdbc.sql("select id from assessment where run_id = :run").param("run", run)
                .query(String.class).single();
    }

    private String path(String id) {
        return "/api/v1/assessments/" + id + "/disputes";
    }

    private MockHttpServletResponse submit(String key, String body) throws Exception {
        return submit(owner, assessment, key, body);
    }

    private MockHttpServletResponse submit(UUID user, String id, String key, String body) throws Exception {
        return api.send(user, post(path(id)).header(ApiHeaders.IDEMPOTENCY_KEY, key), body);
    }

    private JsonNode expectRecorded(MockHttpServletResponse response) throws Exception {
        return api.expectBody(response, 201, CONTRACT, "DisputeRecorded");
    }

    private void expectProblem(MockHttpServletResponse response, int status, String code) throws Exception {
        api.expectProblem(response, status, code, CONTRACT);
    }

    private String snapshot() throws Exception {
        return api.listAll(owner, "/api/v1/goals/" + goal.goal().id() + "/assessments", "uc03-assessments",
                "AssessmentList").toString();
    }

    private int disputeCount() {
        return jdbc.sql("select count(*) from assessment_dispute where owner_id = :owner").param("owner", owner)
                .query(Integer.class).single();
    }
}
