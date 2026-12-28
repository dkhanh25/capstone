package com.eterate.support;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.CitationDraft;
import com.eterate.common.dto.ConditionDraft;
import com.eterate.common.dto.CriterionDraft;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.CreateEvidenceRequest;
import com.eterate.common.dto.request.CreateGoalRequest;
import com.eterate.common.dto.request.CriterionSelection;
import com.eterate.common.dto.request.ReviewRunRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.enums.CriterionRole;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.SourceKind;
import com.eterate.common.enums.TaskKind;
import com.eterate.filter.CorrelationIdFilter;
import com.eterate.repository.InferenceRunRepository;
import com.eterate.service.AssessmentService;
import com.eterate.service.EvidenceService;
import com.eterate.service.GoalService;
import com.eterate.service.InferenceRunService;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class TestAssessments {

    private final GoalService goals;
    private final EvidenceService evidence;
    private final InferenceRunService runs;
    private final InferenceRunRepository runRepository;
    private final AssessmentService assessments;
    private final TransactionTemplate transactions;

    TestAssessments(GoalService goals, EvidenceService evidence, InferenceRunService runs,
            InferenceRunRepository runRepository, AssessmentService assessments, TransactionTemplate transactions) {
        this.goals = goals;
        this.evidence = evidence;
        this.runs = runs;
        this.runRepository = runRepository;
        this.assessments = assessments;
        this.transactions = transactions;
    }

    public GoalSnapshot createGoal(UUID owner, UUID... targets) {
        return goals.create(owner, key(), new CreateGoalRequest("Kiểm thử", "API", 15, Arrays.stream(targets)
                .map(target -> new CriterionSelection(target, CriterionRole.TARGET)).toList()));
    }

    public EvidenceResponse createEvidence(UUID owner, GoalSnapshot goal, String text) {
        return evidence.create(owner, goal.goal().id(), key(),
                new CreateEvidenceRequest(SourceKind.PRACTICE, "Bài test", text, null, null, null, null));
    }

    public UUID admitRun(UUID owner, GoalSnapshot goal, List<UUID> evidenceRevisionIds, UUID... criteria) {
        return admit(owner, goal, TaskKind.ASSESSMENT, Change.to(List.of()), evidenceRevisionIds, criteria);
    }

    public UUID admitMapping(UUID owner, GoalSnapshot goal, List<UUID> evidenceRevisionIds, UUID... criteria) {
        return admit(owner, goal, TaskKind.MAPPING, Change.absent(), evidenceRevisionIds, criteria);
    }

    private UUID admit(UUID owner, GoalSnapshot goal, TaskKind task, Change<List<UUID>> decisions,
            List<UUID> evidenceRevisionIds, UUID... criteria) {
        try (MDC.MDCCloseable ignored = MDC.putCloseable(CorrelationIdFilter.MDC_KEY, UUID.randomUUID().toString())) {
            return runs.create(owner, goal.goal().id(), key(), new ReviewRunRequest(task,
                    goal.goal().revisionId(), evidenceRevisionIds, List.of(criteria), decisions)).id();
        }
    }

    public void record(UUID owner, UUID runId, AssessmentDraft draft) {
        transactions.executeWithoutResult(status -> {
            InferenceRun run = runRepository.findByIdAndOwnerId(runId, owner).orElseThrow();
            assessments.record(run, draft);
        });
    }

    public static AssessmentDraft draft(CriterionDraft... criteria) {
        return new AssessmentDraft("fixture-adapter", List.of(criteria));
    }

    public static CriterionDraft partial(UUID criterionVersionId, UUID evidenceRevisionId) {
        List<CitationDraft> citation = List.of(new CitationDraft(evidenceRevisionId, 0, 3));
        return criterion(criterionVersionId, new ConditionDraft("R1", Finding.SUPPORTED, "Có đầu vào.", citation),
                new ConditionDraft("R2", Finding.SUPPORTED, "Có assertion.", citation),
                new ConditionDraft("R3", Finding.MISSING, "Thiếu giới hạn.", List.of()));
    }

    public static CriterionDraft criterion(UUID criterionVersionId, ConditionDraft... conditions) {
        return new CriterionDraft(criterionVersionId, "Đã giải thích biên dưới.", "Chỉ xem lời giải thích.",
                "Ca nào chưa kiểm tra?", List.of(conditions));
    }

    private String key() {
        return UUID.randomUUID().toString();
    }
}
