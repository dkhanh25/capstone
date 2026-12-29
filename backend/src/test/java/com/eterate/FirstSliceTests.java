package com.eterate;

import static com.eterate.support.ScriptedModel.partial;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.ConditionAnswer;
import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.CriterionBrief;
import com.eterate.common.enums.Finding;
import com.eterate.integration.AssessmentProtocol;
import com.eterate.integration.FakeModel;
import com.eterate.job.InferenceDispatcher;
import com.eterate.support.ApiClient;
import com.eterate.support.LiveWorkerTest;
import com.eterate.support.MutableClock;
import com.eterate.support.ScriptedModel;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

@LiveWorkerTest
class FirstSliceTests {

    private static final Duration PATIENCE = Duration.ofSeconds(20);

    @Autowired
    ApiClient api;

    @Autowired
    JsonMapper json;

    @Autowired
    MutableClock clock;

    @Autowired
    ScriptedModel model;

    @Autowired
    FakeModel simulated;

    @Autowired
    InferenceDispatcher dispatcher;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestCriteria criteria;

    private UUID owner;
    private String criterion;
    private JsonNode goal;
    private JsonNode evidence;
    private String evidenceTag;

    @BeforeEach
    void setUp() throws Exception {
        clock.reset();
        model.answer(prompt -> partial("S1", "S2"));
        owner = accounts.create();
        criterion = criteria.createPublishedVersion().toString();
        goal = create("goals", """
                {"title":"Kiểm thử","skillContext":"API","minutesPerSession":15,
                "criteria":[{"criterionVersionId":"%s","role":"target"}]}""".formatted(criterion),
                "uc01-goals", "Goal");
        MockHttpServletResponse saved = send("goals/" + id(goal) + "/evidence", """
                {"sourceKind":"practice","title":"Bài test","text":"Chỉ nhận từ 1 đến 5.\\nGửi 0 và yêu cầu từ chối.",
                "contribution":null,"sourceRef":null,"referenceUrl":null,"observedAt":null}""");
        evidence = api.expectBody(saved, 201, "uc02-evidence", "Evidence");
        evidenceTag = saved.getHeader(HttpHeaders.ETAG);
    }

    @Test
    void learnerGoesFromAGoalToASavedStep() throws Exception {
        model.answer(prompt -> simulated.ask(new AssessmentProtocol(), prompt, PATIENCE));
        assertThat(api.listAll(owner, "/api/v1/catalog/criteria", "uc07-catalog", "PublishedCriterionList"))
                .extracting(entry -> entry.get("criterionVersionId").asString()).contains(criterion);

        JsonNode run = finished(submitRun("run"));
        assertThat(run.get("state").asString()).isEqualTo("succeeded");
        String assessment = run.at("/resultRefs/0/assessmentId").asString();

        JsonNode saved = assessments().getFirst();
        assertThat(saved.get("assessmentId").asString()).isEqualTo(assessment);
        assertThat(saved.get("modelOrigin").asString()).isEqualTo("fixture-adapter");
        assertThat(saved.at("/criteria/0/support").asString()).isEqualTo("partial");
        assertThat(saved.at("/criteria/0/explanation").asString()).startsWith("Kết quả giả lập");
        assertThat(saved.at("/criteria/0/conditions/0/citations/0/excerpt").asString())
                .isEqualTo("Chỉ nhận từ 1 đến 5.");

        create("assessments/" + assessment + "/disputes", """
                {"reason":"Chưa tính phần giới hạn.","reviewTarget":"evidence"}""", "uc03-dispute", "DisputeRecorded");
        JsonNode gaps = gaps(assessment);
        assertThat(gaps.get("items")).extracting(gap -> gap.at("/basis/conditionRef").asString())
                .containsExactly("R2", "R3");

        JsonNode selected = create("goals/" + id(goal) + "/priorities", selection(gaps), "uc04", "PrioritySelected");
        JsonNode step = create("goals/" + id(goal) + "/plan-revisions",
                step(selected.at("/priority/id").asString()), "uc04", "PlanStepSaved");

        JsonNode listed = steps().getFirst();
        assertThat(listed.get("id")).isEqualTo(step.get("actionId"));
        assertThat(listed.get("sourcePriority")).isEqualTo(selected.get("priority"));
        assertThat(listed.at("/sourcePriority/basis/assessmentId").asString()).isEqualTo(assessment);
        assertThat(assessments().getFirst()).isEqualTo(saved);
    }

    @Test
    void fr12Ac03PersonalCriterionIsAssessedOnlyByItsDeclaredCondition() throws Exception {
        JsonNode personal = create("personal-criteria", """
                {"title":"Phản hồi đầu vào sai","conditions":["Có một ca bị từ chối."],"sources":["Ghi chú"]}""",
                "uc11-personal-criteria", "PersonalCriterionVersion");
        criterion = personal.get("versionId").asString();
        MockHttpServletResponse read = api.send(owner, get("/api/v1/goals/" + id(goal)));
        goal = api.expectBody(api.send(owner, patch("/api/v1/goals/" + id(goal))
                .header(HttpHeaders.IF_MATCH, read.getHeader(HttpHeaders.ETAG)), """
                {"criteria":[{"criterionVersionId":"%s","role":"target"}]}""".formatted(criterion)), 200,
                "uc01-goals", "Goal");
        AtomicReference<CriterionBrief> sent = new AtomicReference<>();
        model.answer(prompt -> {
            sent.set(prompt.criterion());
            return new AssessmentAnswer(List.of(new ConditionAnswer("R1", Finding.MISSING, List.of(), "Chưa thấy ca.")),
                    "Chưa có ca bị từ chối.", "Chỉ xét điều kiện bạn tự đặt.", null);
        });

        JsonNode run = finished(submitRun("run"));

        assertThat(run.get("state").asString()).isEqualTo("succeeded");
        assertThat(sent.get()).isEqualTo(new CriterionBrief("Phản hồi đầu vào sai", null,
                List.of(new ConditionBrief("R1", "R1", "Có một ca bị từ chối.")), null, List.of(), null, List.of()));
        JsonNode gap = gaps(run.at("/resultRefs/0/assessmentId").asString()).at("/items/0");
        assertThat(gap.get("expectedCondition").asString()).isEqualTo("Có một ca bị từ chối.");
    }

    @Test
    void restartDuringTheAnalysisStoresOneAssessment() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        CountDownLatch abandoned = new CountDownLatch(1);
        CountDownLatch returned = new CountDownLatch(1);
        model.answer(prompt -> {
            if (calls.incrementAndGet() == 1) {
                waitFor(abandoned);
                returned.countDown();
            }
            return partial("S1", "S2");
        });
        String run = submitRun("run");
        await().atMost(PATIENCE).until(() -> calls.get() == 1);

        clock.advance(Duration.ofSeconds(31));
        dispatcher.recover();
        JsonNode result = finished(run);
        abandoned.countDown();
        assertThat(returned.await(10, TimeUnit.SECONDS)).isTrue();

        assertThat(result.get("state").asString()).isEqualTo("succeeded");
        assertThat(calls).hasValue(2);
        await().during(Duration.ofMillis(500)).atMost(PATIENCE).until(() -> assessments().size() == 1);
        assertThat(readRun(run)).isEqualTo(result);
    }

    @Test
    void evidenceEditedDuringTheAnalysisLeavesNothingToPlanFrom() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch edited = new CountDownLatch(1);
        model.answer(prompt -> {
            started.countDown();
            waitFor(edited);
            return partial("S1", "S2");
        });
        String run = submitRun("run");
        assertThat(started.await(10, TimeUnit.SECONDS)).isTrue();

        api.expectBody(api.send(owner, patch("/api/v1/evidence/" + id(evidence))
                .header(HttpHeaders.IF_MATCH, evidenceTag), "{\"text\":\"Nội dung mới\"}"), 200, "uc02-evidence",
                "Evidence");
        edited.countDown();
        JsonNode result = finished(run);

        assertThat(result.get("state").asString()).isEqualTo("succeeded");
        assertThat(result.at("/resultRefs/0/currentness").asString()).isEqualTo("historical");
        JsonNode gaps = gaps(result.at("/resultRefs/0/assessmentId").asString());
        assertThat(gaps.at("/items/0/currentness").asString()).isEqualTo("historical");
        api.expectProblem(send("goals/" + id(goal) + "/priorities", selection(gaps)), 409, "assessment_changed",
                "uc04");
        create("goals/" + id(goal) + "/plan-revisions", step(null), "uc04", "PlanStepSaved");
        assertThat(steps()).hasSize(1);
    }

    @Test
    void modelTimeoutFailsTheRunAndLeavesManualPlanning() throws Exception {
        model.answer(prompt -> {
            clock.advance(Duration.ofSeconds(121));
            return partial("S1", "S2");
        });

        JsonNode timedOut = finished(submitRun("run"));

        assertThat(timedOut.get("state").asString()).isEqualTo("failed");
        assertThat(timedOut.get("reason").asString()).isEqualTo("timed_out");
        dispatcher.recover();
        assertThat(assessments()).isEmpty();
        create("goals/" + id(goal) + "/plan-revisions", step(null), "uc04", "PlanStepSaved");
        model.answer(prompt -> partial("S1", "S2"));
        assertThat(finished(submitRun("again")).get("state").asString()).isEqualTo("succeeded");
        assertThat(assessments()).hasSize(1);
    }

    @Test
    void anotherLearnerSeesNothing() throws Exception {
        String run = submitRun("run");
        String assessment = finished(run).at("/resultRefs/0/assessmentId").asString();
        JsonNode gaps = gaps(assessment);
        JsonNode selected = create("goals/" + id(goal) + "/priorities", selection(gaps), "uc04", "PrioritySelected");
        owner = accounts.create();
        Map<String, String> writes = new LinkedHashMap<>();
        writes.put("goals/" + id(goal) + "/inference-runs", runBody());
        writes.put("inference-runs/" + run + "/cancel", "");
        writes.put("assessments/" + assessment + "/disputes", "{\"reason\":\"a\",\"reviewTarget\":\"evidence\"}");
        writes.put("goals/" + id(goal) + "/priorities", selection(gaps));
        writes.put("goals/" + id(goal) + "/plan-revisions", step(selected.at("/priority/id").asString()));
        List<String> bodies = new ArrayList<>();
        for (Map.Entry<String, String> write : writes.entrySet()) {
            bodies.add(api.notFoundBody(send(write.getKey(), write.getValue()), "uc04"));
        }
        for (String path : List.of("goals/" + id(goal), "goals/" + id(goal) + "/evidence", "inference-runs/" + run,
                "goals/" + id(goal) + "/assessments", "assessments/" + assessment + "/gaps",
                "goals/" + id(goal) + "/actions")) {
            bodies.add(api.notFoundBody(api.send(owner, get("/api/v1/" + path)), "uc04"));
        }

        assertThat(bodies).hasSize(11).containsOnly(bodies.getFirst());
    }

    private MockHttpServletResponse send(String path, String body) throws Exception {
        return api.send(owner, post("/api/v1/" + path)
                .header(ApiHeaders.IDEMPOTENCY_KEY, UUID.randomUUID().toString()), body);
    }

    private JsonNode create(String path, String body, String contract, String schema) throws Exception {
        return api.expectBody(send(path, body), 201, contract, schema);
    }

    private String runBody() {
        return """
                {"taskKind":"assessment","goalRevisionId":"%s","evidenceRevisionIds":["%s"],
                "criterionVersionIds":["%s"],"mappingDecisionIds":[]}""".formatted(
                goal.get("revisionId").asString(), evidence.at("/current/revisionId").asString(), criterion);
    }

    private String submitRun(String key) throws Exception {
        return api.expectBody(api.send(owner, post("/api/v1/goals/" + id(goal) + "/inference-runs")
                .header(ApiHeaders.IDEMPOTENCY_KEY, key), runBody()), 202, "assessment", "AssessmentAccepted")
                .get("id").asString();
    }

    private JsonNode readRun(String run) throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/inference-runs/" + run)), 200, "assessment",
                "AssessmentRunStatus");
    }

    private JsonNode finished(String run) {
        return await().atMost(PATIENCE).until(() -> readRun(run),
                status -> !status.get("state").asString().equals("pending"));
    }

    private List<JsonNode> assessments() throws Exception {
        return api.listAll(owner, "/api/v1/goals/" + id(goal) + "/assessments", "uc03-assessments",
                "AssessmentList");
    }

    private JsonNode gaps(String assessment) throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/assessments/" + assessment + "/gaps")), 200, "uc04",
                "AssessmentGaps");
    }

    private List<JsonNode> steps() throws Exception {
        return api.listAll(owner, "/api/v1/goals/" + id(goal) + "/actions", "uc05-actions", "ActionList");
    }

    private String selection(JsonNode gaps) {
        return json.createObjectNode().put("gapId", gaps.at("/items/0/basis/gapId").asString())
                .put("expectedPriorityId", (String) null).put("reason", "Cần nêu rõ hơn.").toString();
    }

    private String step(String priority) {
        ObjectNode body = json.createObjectNode().put("priorityId", priority)
                .put("expectedPlanRevisionId", (String) null);
        body.putObject("step").put("task", "Viết ca biên trên").put("expectedOutput", "Một ca kiểm thử")
                .put("completionCondition", "Nêu được lỗi mà ca bắt được");
        return body.toString();
    }

    private String id(JsonNode resource) {
        return resource.get("id").asString();
    }

    private void waitFor(CountDownLatch latch) {
        try {
            latch.await(15, TimeUnit.SECONDS);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
