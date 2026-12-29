package com.eterate.service.impl;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.eterate.common.dto.Change;
import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.request.CreateRunRequest;
import com.eterate.common.dto.request.PlanRunRequest;
import com.eterate.common.dto.request.ReviewRunRequest;
import com.eterate.common.dto.response.AssessmentRefResponse;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.dto.response.RunAcceptedResponse;
import com.eterate.common.dto.response.RunStatusResponse;
import com.eterate.common.entity.Evidence;
import com.eterate.common.entity.Goal;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.RunCriterion;
import com.eterate.common.entity.RunEvidence;
import com.eterate.common.entity.RunFocus;
import com.eterate.common.entity.RunMapping;
import com.eterate.common.enums.CriterionRole;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.RunState;
import com.eterate.common.enums.TaskKind;
import com.eterate.config.InferenceProperties;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.exception.TooManyRequestsException;
import com.eterate.mapper.AssessmentMapper;
import com.eterate.mapper.InferenceRunMapper;
import com.eterate.repository.AssessmentRepository;
import com.eterate.repository.CriterionVersionRepository;
import com.eterate.repository.EvidenceRepository;
import com.eterate.repository.EvidenceRevisionRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.GoalRevisionRepository;
import com.eterate.repository.InferenceRunRepository;
import com.eterate.service.BudgetService;
import com.eterate.service.IdempotencyService;
import com.eterate.service.InferenceRunService;
import com.eterate.service.JobService;
import com.eterate.service.PinnedMappingService;
import com.eterate.service.RunFocusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InferenceRunServiceImpl implements InferenceRunService {

    private final InferenceRunRepository runs;
    private final AssessmentRepository assessments;
    private final GoalRepository goals;
    private final GoalRevisionRepository goalRevisions;
    private final EvidenceRepository evidenceItems;
    private final EvidenceRevisionRepository evidenceRevisions;
    private final CriterionVersionRepository criterionVersions;
    private final PinnedMappingService mappings;
    private final RunFocusService focuses;
    private final IdempotencyService idempotency;
    private final BudgetService budget;
    private final JobService jobs;
    private final InferenceRunMapper mapper;
    private final AssessmentMapper assessmentMapper;
    private final InferenceProperties properties;
    private final Clock clock;

    @Override
    @Transactional
    public RunAcceptedResponse create(UUID ownerId, UUID goalId, String idempotencyKey, CreateRunRequest request) {
        return switch (request) {
            case ReviewRunRequest review -> createReview(ownerId, goalId, idempotencyKey, review);
            case PlanRunRequest plan -> createPlan(ownerId, goalId, idempotencyKey, plan);
        };
    }

    @Override
    public RunStatusResponse get(UUID ownerId, UUID runId) {
        return toStatus(findRun(ownerId, runId));
    }

    @Override
    @Transactional
    public RunStatusResponse cancel(UUID ownerId, UUID runId) {
        if (!runs.existsByIdAndOwnerId(runId, ownerId)) {
            throw new NotFoundException();
        }
        boolean canceled = jobs.cancel(runId);
        InferenceRun run = findRun(ownerId, runId);
        if (canceled) {
            run.cancel();
        }
        return toStatus(run);
    }

    private RunAcceptedResponse createReview(UUID ownerId, UUID goalId, String idempotencyKey,
            ReviewRunRequest request) {
        requireDecisionsOnlyForAssessment(request);
        Goal goal = findGoal(ownerId, goalId);
        requireReadable(ownerId, request);
        ReviewRunRequest scope = normalize(request);
        return idempotency.execute(submission(ownerId, goalId, idempotencyKey, scope), RunAcceptedResponse.class,
                () -> admit(goal, scope));
    }

    private RunAcceptedResponse createPlan(UUID ownerId, UUID goalId, String idempotencyKey, PlanRunRequest request) {
        Goal goal = findGoal(ownerId, goalId);
        if (!goalRevisions.existsByIdAndOwnerId(request.goalRevisionId(), ownerId)
                || !focuses.isReadable(ownerId, request.focus())) {
            throw new NotFoundException();
        }
        return idempotency.execute(submission(ownerId, goalId, idempotencyKey, request), RunAcceptedResponse.class,
                () -> admit(goal, request));
    }

    private Goal findGoal(UUID ownerId, UUID goalId) {
        return goals.findByIdAndOwnerId(goalId, ownerId).orElseThrow(NotFoundException::new);
    }

    private IdempotentRequest submission(UUID ownerId, UUID goalId, String idempotencyKey, CreateRunRequest scope) {
        return new IdempotentRequest(ownerId, "createAssessmentRun", idempotencyKey, List.of(goalId, scope));
    }

    private InferenceRun findRun(UUID ownerId, UUID runId) {
        return runs.findByIdAndOwnerId(runId, ownerId).orElseThrow(NotFoundException::new);
    }

    private RunStatusResponse toStatus(InferenceRun run) {
        Instant now = clock.instant();
        return new RunStatusResponse(run.getId(), run.stateAt(now), run.reasonAt(now), run.getDeadlineAt(),
                findResults(run),
                run.getTaskKind() == TaskKind.ASSESSMENT ? null : run.getTaskKind());
    }

    private List<AssessmentRefResponse> findResults(InferenceRun run) {
        return run.getState() == RunState.SUCCEEDED
                ? assessments.findByRun(run.getId()).stream().map(assessmentMapper::toRefResponse).toList()
                : List.of();
    }

    private void requireDecisionsOnlyForAssessment(ReviewRunRequest request) {
        boolean assesses = request.taskKind() == TaskKind.ASSESSMENT;
        if (assesses != request.mappingDecisionIds().present()) {
            throw new InvalidInputException(ErrorCode.INVALID_INPUT, new FieldProblem("#/mappingDecisionIds",
                    assesses ? "must not be null" : "is not used by mapping"));
        }
    }

    private void requireReadable(UUID ownerId, ReviewRunRequest request) {
        List<UUID> evidenceIds = request.evidenceRevisionIds();
        List<UUID> criterionIds = request.criterionVersionIds();
        boolean readable = goalRevisions.existsByIdAndOwnerId(request.goalRevisionId(), ownerId)
                && evidenceRevisions.countByOwnerIdAndIdIn(ownerId, evidenceIds) == evidenceIds.size()
                && criterionVersions.findVisibleByIds(criterionIds, ownerId).size() == criterionIds.size()
                && mappings.areReadable(ownerId, decisionIds(request));
        if (!readable) {
            throw new NotFoundException();
        }
    }

    private ReviewRunRequest normalize(ReviewRunRequest request) {
        return new ReviewRunRequest(request.taskKind(), request.goalRevisionId(), sorted(request.evidenceRevisionIds()),
                sorted(request.criterionVersionIds()),
                request.mappingDecisionIds().present() ? Change.to(sorted(decisionIds(request))) : Change.absent());
    }

    private List<UUID> decisionIds(ReviewRunRequest request) {
        return request.mappingDecisionIds().present() ? request.mappingDecisionIds().value() : List.of();
    }

    private List<UUID> sorted(List<UUID> ids) {
        return ids.stream().sorted().toList();
    }

    private RunAcceptedResponse admit(Goal goal, ReviewRunRequest scope) {
        requireCurrentGoal(goal, scope);
        Set<RunEvidence> evidence = pinEvidence(goal, scope);
        Set<RunCriterion> criteria = pinCriteria(goal, scope);
        Set<RunMapping> pinned = mappings.pin(goal, scope);
        InferenceRun run = start(goal, scope.taskKind(), evidence, criteria, pinned);
        return mapper.toAcceptedResponse(run, mapper.toScopeResponse(scope));
    }

    private RunAcceptedResponse admit(Goal goal, PlanRunRequest scope) {
        requireCurrentGoal(goal, scope);
        InferenceRun run = start(goal, TaskKind.PLAN, Set.of(), Set.of(), Set.of());
        RunFocus focus = focuses.pin(run, scope);
        return mapper.toAcceptedResponse(run, mapper.toScopeResponse(scope, focus.getMinutes()));
    }

    private InferenceRun start(Goal goal, TaskKind taskKind, Set<RunEvidence> evidence, Set<RunCriterion> criteria,
            Set<RunMapping> pinned) {
        Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);
        requireCapacity(goal.getOwnerId(), now);
        InferenceRun run = runs.save(new InferenceRun(goal, taskKind, properties.methodOf(taskKind),
                now.plus(properties.deadline()), evidence, criteria, pinned));
        budget.reserve(run);
        jobs.enqueue(run);
        return run;
    }

    private void requireCurrentGoal(Goal goal, CreateRunRequest scope) {
        if (!goal.getCurrentRevision().getId().equals(scope.goalRevisionId())) {
            throw invalidScope("#/goalRevisionId", "must be the current revision of this goal");
        }
    }

    private Set<RunEvidence> pinEvidence(Goal goal, ReviewRunRequest scope) {
        List<UUID> ids = scope.evidenceRevisionIds();
        requireAtMost(properties.maxEvidence(), ids.size(), "#/evidenceRevisionIds", "items");
        List<Evidence> items = evidenceItems.findByCurrentRevisions(goal.getOwnerId(), goal.getId(), ids);
        if (items.size() != ids.size()) {
            throw invalidScope("#/evidenceRevisionIds", "must be current revisions of evidence in this goal");
        }
        int characters = items.stream().map(item -> item.getCurrentRevision().getText())
                .mapToInt(text -> text.codePointCount(0, text.length())).sum();
        requireAtMost(properties.maxEvidenceCharacters(), characters, "#/evidenceRevisionIds", "characters in total");
        return items.stream().map(RunEvidence::new).collect(Collectors.toSet());
    }

    private Set<RunCriterion> pinCriteria(Goal goal, ReviewRunRequest scope) {
        List<UUID> ids = scope.criterionVersionIds();
        requireAtMost(properties.maxCriteria(), ids.size(), "#/criterionVersionIds", "items");
        Set<RunCriterion> pins = goal.getCurrentRevision().getCriteria().stream()
                .filter(pin -> ids.contains(pin.getCriterionVersionId()))
                .filter(pin -> scope.taskKind() == TaskKind.MAPPING || pin.getRole() == CriterionRole.TARGET)
                .map(RunCriterion::new).collect(Collectors.toSet());
        if (pins.size() != ids.size()) {
            throw invalidScope("#/criterionVersionIds", "must be criteria of this goal that this task can use");
        }
        return pins;
    }

    private void requireAtMost(int limit, int actual, String pointer, String unit) {
        if (actual > limit) {
            throw invalidScope(pointer, "must have at most " + limit + " " + unit);
        }
    }

    private InvalidInputException invalidScope(String pointer, String detail) {
        return new InvalidInputException(ErrorCode.INVALID_SCOPE, new FieldProblem(pointer, detail));
    }

    private void requireCapacity(UUID ownerId, Instant now) {
        runs.lockOwner(ownerId);
        List<Instant> pendingDeadlines = runs.findPendingDeadlines(ownerId, now);
        if (pendingDeadlines.size() >= properties.maxPendingRuns()) {
            throw new TooManyRequestsException(ErrorCode.ADMISSION_LIMITED,
                    Duration.between(now, pendingDeadlines.getFirst()));
        }
    }
}
