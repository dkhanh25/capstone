package com.eterate.job;

import static com.eterate.support.ScriptedModel.insufficient;
import static com.eterate.support.ScriptedModel.partial;
import static com.eterate.support.TestAssessments.draft;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.CriterionPrompt;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.JobClaim;
import com.eterate.common.dto.request.CreateEvidenceRequest;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.enums.JobKind;
import com.eterate.common.enums.RunReason;
import com.eterate.common.enums.SourceKind;
import com.eterate.exception.ModelException;
import com.eterate.service.EvidenceService;
import com.eterate.service.InferenceRunService;
import com.eterate.service.JobService;
import com.eterate.service.RunExecutionService;
import com.eterate.support.ApiClient;
import com.eterate.support.Concurrently;
import com.eterate.support.ContractFixtures;
import com.eterate.support.IntegrationTest;
import com.eterate.support.MutableClock;
import com.eterate.support.ScriptedModel;
import com.eterate.support.TestAccounts;
import com.eterate.support.TestAssessments;
import com.eterate.support.TestCriteria;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class InferenceWorkerTests {

    private static final JsonNode SEGMENTS = ContractFixtures.read("assessment")
            .at("/setup/worker/providerInput/segments");
    private static final String TEXT = "%s %s\n\n%s".formatted(SEGMENTS.at("/0/text").asString(),
            SEGMENTS.at("/1/text").asString(), SEGMENTS.at("/2/text").asString());

    @Autowired
    InferenceWorker worker;

    @Autowired
    ScriptedModel model;

    @Autowired
    JobService jobs;

    @Autowired
    RunExecutionService runs;

    @Autowired
    InferenceRunService inferenceRuns;

    @Autowired
    EvidenceService evidence;

    @Autowired
    ApiClient api;

    @Autowired
    JsonMapper json;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    HikariDataSource pool;

    @Autowired
    MutableClock clock;

    @Autowired
    TestAccounts accounts;

    @Autowired
    TestCriteria criteria;

    @Autowired
    TestAssessments assessments;

    private UUID owner;
    private UUID criterion;
    private GoalSnapshot goal;
    private EvidenceResponse item;

    @BeforeEach
    void setUp() {
        clock.reset();
        jdbc.sql("update job set state = 'dead', lease_until = null where state in ('ready', 'claimed')").update();
        model.answer(prompt -> partial("S2", "S3"));
        owner = accounts.create();
        criterion = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion);
        item = assessments.createEvidence(owner, goal, TEXT);
    }

    @Test
    void fr06Ac03ValidAnswerBecomesACurrentAssessment() throws Exception {
        UUID run = admit();

        assertThat(worker.processNext()).isTrue();

        expectSucceeded(run, "current", "partial");
        JsonNode saved = assessmentOf(run);
        assertThat(saved.get("modelOrigin").asString()).isEqualTo("fixture-adapter");
        assertThat(saved.at("/criteria/0/conditions/0/citations/0/excerpt")).isEqualTo(SEGMENTS.at("/1/text"));
        assertThat(saved.at("/criteria/0/conditions/1/citations/0/excerpt")).isEqualTo(SEGMENTS.at("/2/text"));
        assertThat(jobOf(run)).isEqualTo("done|1|1");
        assertThat(worker.processNext()).isFalse();
    }

    @Test
    void insufficientEvidenceIsASuccessfulRun() throws Exception {
        model.answer(prompt -> insufficient());
        UUID run = admit();

        worker.processNext();

        expectSucceeded(run, "current", "insufficient");
    }

    @Test
    void unknownSegmentFailsTheRunAfterOneMoreTry() throws Exception {
        model.answer(prompt -> partial("S99", "S2"));
        UUID run = admit();

        worker.processNext();

        expectFailed(run, "invalid_output");
        assertThat(model.prompts()).hasSize(2);
        assertThat(jobOf(run)).isEqualTo("done|1|1");
    }

    @Test
    void refusalFailsTheRun() throws Exception {
        model.answer(prompt -> {
            throw new ModelException(RunReason.PROVIDER_REFUSAL, false);
        });
        UUID run = admit();

        worker.processNext();

        expectFailed(run, "provider_refusal");
    }

    @Test
    void answerAfterTheDeadlineIsDiscarded() throws Exception {
        model.answer(prompt -> after(Duration.ofSeconds(121)));
        UUID run = admit();

        worker.processNext();

        expectFailed(run, "timed_out");
        assertThat(storedState(run)).isEqualTo("pending");
        runs.expireOverdue();
        expectFailed(run, "timed_out");
        assertThat(storedState(run)).isEqualTo("failed");
        assertThat(jobOf(run)).isEqualTo("dead|1|1");
        assertThat(worker.processNext()).isFalse();
    }

    @Test
    void expiryLeavesOtherRunsAlone() throws Exception {
        UUID finished = admit();
        worker.processNext();
        clock.advance(Duration.ofSeconds(119));
        UUID waiting = admit();
        clock.advance(Duration.ofSeconds(1));

        runs.expireOverdue();

        expectSucceeded(finished, "current", "partial");
        assertThat(storedState(waiting)).isEqualTo("pending");
        assertThat(jobOf(waiting)).isEqualTo("ready|0|0");
    }

    @Test
    void restartedRunAcceptsOnlyTheNewestClaim() throws Exception {
        UUID run = admit();
        JobClaim first = claim();
        clock.advance(Duration.ofSeconds(29));
        assertThat(jobs.claim(JobKind.INFERENCE)).isEmpty();
        clock.advance(Duration.ofSeconds(2));
        JobClaim second = claim();
        assertThat(second.runId()).isEqualTo(run);
        assertThat(List.of(first.generation(), second.generation())).containsExactly(1, 2);

        runs.succeed(first, partialDraft());
        runs.fail(first, RunReason.PROVIDER_ERROR);
        assertThat(readRun(run).get("state").asString()).isEqualTo("pending");
        assertThat(assessmentCount(run)).isZero();

        clock.advance(Duration.ofSeconds(8));
        runs.succeed(second, partialDraft());
        expectSucceeded(run, "current", "partial");
    }

    @Test
    void renewedClaimIsKeptUntilTheDeadline() {
        admit();
        JobClaim first = claim();
        for (int i = 0; i < 5; i++) {
            clock.advance(Duration.ofSeconds(20));
            assertThat(jobs.renew(first)).isTrue();
            assertThat(jobs.claim(JobKind.INFERENCE)).isEmpty();
        }
        assertThat(jobs.findNextDue(JobKind.INFERENCE)).contains(first.deadlineAt());
        clock.advance(Duration.ofSeconds(20));
        assertThat(jobs.renew(first)).isFalse();
        assertThat(jobs.claim(JobKind.INFERENCE)).isEmpty();
    }

    @Test
    void lostClaimCannotBeRenewed() {
        admit();
        JobClaim first = claim();
        clock.advance(Duration.ofSeconds(31));

        assertThat(jobs.renew(first)).isFalse();
        claim();
        assertThat(jobs.renew(first)).isFalse();
    }

    @Test
    void fr05Ac05EvidenceEditedDuringTheCallMakesTheResultHistorical() throws Exception {
        model.answer(prompt -> {
            evidence.update(owner, item.id(), item.etag(), new UpdateEvidenceRequest(Change.absent(),
                    Change.to("Khác"), Change.absent(), Change.absent(), Change.absent(), Change.absent()));
            return after(Duration.ofSeconds(10));
        });
        UUID run = admit();

        worker.processNext();

        expectSucceeded(run, "historical", "partial");
    }

    @Test
    void cancelInterruptsEveryOutstandingCallAndReleasesTheWorker() throws Exception {
        UUID second = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion, second);
        item = assessments.createEvidence(owner, goal, TEXT);
        UUID run = assessments.admitRun(owner, goal, List.of(item.current().revisionId()), criterion, second);
        CountDownLatch started = new CountDownLatch(2);
        CountDownLatch interrupted = new CountDownLatch(2);
        CountDownLatch release = new CountDownLatch(1);
        model.answer(prompt -> {
            started.countDown();
            try {
                release.await(15, TimeUnit.SECONDS);
            }
            catch (InterruptedException ex) {
                interrupted.countDown();
                Thread.currentThread().interrupt();
            }
            return partial("S2", "S3");
        });

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var processing = executor.submit(worker::processNext);
            try {
                assertThat(started.await(5, TimeUnit.SECONDS)).isTrue();
                inferenceRuns.cancel(owner, run);
                assertThat(interrupted.await(5, TimeUnit.SECONDS)).isTrue();
                assertThat(processing.get(5, TimeUnit.SECONDS)).isTrue();
            }
            finally {
                release.countDown();
            }
        }

        assertThat(readRun(run).get("state").asString()).isEqualTo("canceled");
        assertThat(assessmentCount(run)).isZero();
        assertThat(model.prompts()).hasSize(2);
    }

    @Test
    void answerForACanceledRunIsDiscarded() throws Exception {
        UUID run = admit();
        model.answer(prompt -> {
            inferenceRuns.cancel(owner, run);
            return partial("S2", "S3");
        });

        worker.processNext();

        assertThat(readRun(run).get("state").asString()).isEqualTo("canceled");
        assertThat(assessmentCount(run)).isZero();
    }

    @Test
    void unexpectedFailureLeavesTheRunForTheNextClaim() throws Exception {
        model.answer(prompt -> {
            throw new IllegalStateException("broken");
        });
        UUID run = admit();
        worker.processNext();
        assertThat(readRun(run).get("state").asString()).isEqualTo("pending");
        assertThat(worker.processNext()).isFalse();

        clock.advance(Duration.ofSeconds(31));
        model.answer(prompt -> partial("S2", "S3"));
        worker.processNext();

        expectSucceeded(run, "current", "partial");
        assertThat(jobOf(run)).isEqualTo("done|2|2");
    }

    @Test
    void simultaneousWorkersTakeDifferentJobs() throws Exception {
        admit();
        admit();

        List<Boolean> processed = Concurrently.run(4, worker::processNext);

        assertThat(processed).containsExactlyInAnyOrder(true, true, false, false);
        assertThat(model.prompts()).hasSize(2);
    }

    @Test
    void criteriaAreAskedSeparatelyAndTogether() throws Exception {
        UUID second = criteria.createPublishedVersion();
        goal = assessments.createGoal(owner, criterion, second);
        item = assessments.createEvidence(owner, goal, TEXT);
        CountDownLatch bothStarted = new CountDownLatch(2);
        model.answer(prompt -> {
            bothStarted.countDown();
            return awaited(bothStarted) ? partial("S2", "S3") : insufficient();
        });
        UUID run = assessments.admitRun(owner, goal, List.of(item.current().revisionId()), criterion, second);

        worker.processNext();

        assertThat(model.prompts()).hasSize(2);
        List<String> support = new ArrayList<>();
        assessmentOf(run).get("criteria").forEach(result -> support.add(result.get("support").asString()));
        assertThat(support).containsExactly("partial", "partial");
    }

    @Test
    void noConnectionIsHeldDuringTheCall() throws Exception {
        List<Integer> active = new ArrayList<>();
        model.answer(prompt -> {
            active.add(pool.getHikariPoolMXBean().getActiveConnections());
            return partial("S2", "S3");
        });
        admit();

        worker.processNext();

        assertThat(active).containsExactly(0);
    }

    @Test
    void promptCarriesNothingThatIdentifiesTheLearner() {
        EvidenceResponse detailed = evidence.create(owner, goal.goal().id(), "detailed",
                new CreateEvidenceRequest(SourceKind.REPORTED_OPINION, "Tên riêng", "Dòng một\nDòng hai",
                        "Phần của nhóm", "Chị Nguyễn", "https://example.test/private", null));
        assessments.admitRun(owner, goal, List.of(item.current().revisionId(), detailed.current().revisionId()),
                criterion);

        worker.processNext();

        CriterionPrompt prompt = model.prompts().getFirst();
        assertThat(prompt.evidence()).hasSize(2);
        assertThat(prompt.evidence()).flatExtracting("segments").extracting("ref")
                .containsExactly("S1", "S2", "S3", "S4", "S5");
        assertThat(prompt.evidence().getLast().contribution()).isEqualTo("Phần của nhóm");
        assertThat(prompt.criterion().goalContext()).isNotBlank();
        assertThat(prompt.criterion().conditions()).extracting("ref").containsExactly("R1", "R2", "R3");
        assertThat(json.writeValueAsString(prompt)).contains("reported_opinion").doesNotContain("Tên riêng",
                "Chị Nguyễn", "example.test", owner.toString(), item.id().toString(),
                item.current().revisionId().toString());
    }

    private UUID admit() {
        return assessments.admitRun(owner, goal, List.of(item.current().revisionId()), criterion);
    }

    private JobClaim claim() {
        return jobs.claim(JobKind.INFERENCE).orElseThrow();
    }

    private AssessmentDraft partialDraft() {
        return draft(TestAssessments.partial(criterion, item.current().revisionId()));
    }

    private AssessmentAnswer after(Duration delay) {
        clock.advance(delay);
        return partial("S2", "S3");
    }

    private boolean awaited(CountDownLatch latch) {
        try {
            return latch.await(10, TimeUnit.SECONDS);
        }
        catch (InterruptedException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private void expectSucceeded(UUID run, String currentness, String support) throws Exception {
        JsonNode status = readRun(run);
        assertThat(status.get("state").asString()).isEqualTo("succeeded");
        assertThat(status.get("reason").isNull()).isTrue();
        assertThat(status.get("resultRefs").size()).isEqualTo(1);
        assertThat(status.at("/resultRefs/0/currentness").asString()).isEqualTo(currentness);
        assertThat(assessmentOf(run).at("/criteria/0/support").asString()).isEqualTo(support);
        assertThat(assessmentCount(run)).isEqualTo(1);
    }

    private void expectFailed(UUID run, String reason) throws Exception {
        JsonNode status = readRun(run);
        assertThat(status.get("state").asString()).isEqualTo("failed");
        assertThat(status.get("reason").asString()).isEqualTo(reason);
        assertThat(status.get("resultRefs").size()).isZero();
        assertThat(assessmentCount(run)).isZero();
    }

    private JsonNode readRun(UUID run) throws Exception {
        return api.expectBody(api.send(owner, get("/api/v1/inference-runs/" + run)), 200, "assessment",
                "AssessmentRunStatus");
    }

    private JsonNode assessmentOf(UUID run) throws Exception {
        return api.listAll(owner, "/api/v1/goals/" + goal.goal().id() + "/assessments", "uc03-assessments",
                "AssessmentList").stream().filter(saved -> saved.get("runId").asString().equals(run.toString()))
                .findFirst().orElseThrow();
    }

    private int assessmentCount(UUID run) {
        return jdbc.sql("select count(*) from assessment where run_id = :run").param("run", run)
                .query(Integer.class).single();
    }

    private String storedState(UUID run) {
        return jdbc.sql("select state from inference_run where id = :run").param("run", run)
                .query(String.class).single();
    }

    private String jobOf(UUID run) {
        return jdbc.sql("select concat_ws('|', state, claim_generation, attempts) from job where run_id = :run")
                .param("run", run).query(String.class).single();
    }
}
