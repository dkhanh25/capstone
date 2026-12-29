package com.eterate.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.request.PriorityDraft;
import com.eterate.common.dto.request.SavePriorityOrderRequest;
import com.eterate.common.dto.request.SelectPriorityRequest;
import com.eterate.common.dto.response.AssessmentGapsResponse;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.dto.response.GapResponse;
import com.eterate.common.dto.response.PriorityOrderResponse;
import com.eterate.common.dto.response.PrioritySelectedResponse;
import com.eterate.common.entity.Assessment;
import com.eterate.common.entity.ConditionResult;
import com.eterate.common.entity.CriterionCondition;
import com.eterate.common.entity.CriterionResult;
import com.eterate.common.entity.CriterionVersion;
import com.eterate.common.entity.GoalWorkspace;
import com.eterate.common.entity.PrioritySelection;
import com.eterate.common.enums.Currentness;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.GapKind;
import com.eterate.exception.ConflictException;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.GapMapper;
import com.eterate.repository.AssessmentRepository;
import com.eterate.repository.ConditionResultRepository;
import com.eterate.repository.CriterionVersionRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.GoalWorkspaceRepository;
import com.eterate.repository.PrioritySelectionRepository;
import com.eterate.service.IdempotencyService;
import com.eterate.service.PriorityService;
import com.eterate.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PriorityServiceImpl implements PriorityService {

    private final AssessmentRepository assessments;
    private final ConditionResultRepository conditionResults;
    private final CriterionVersionRepository criterionVersions;
    private final GoalRepository goals;
    private final GoalWorkspaceRepository workspaces;
    private final PrioritySelectionRepository priorities;
    private final IdempotencyService idempotency;
    private final GapMapper mapper;

    @Override
    public AssessmentGapsResponse listGaps(UUID ownerId, UUID assessmentId) {
        Assessment assessment = assessments.findByIdAndOwnerId(assessmentId, ownerId)
                .orElseThrow(NotFoundException::new);
        Optional<GoalWorkspace> workspace = workspaces.findByGoalIdAndOwnerId(assessment.getGoalId(), ownerId);
        Map<UUID, CriterionVersion> versions = criterionVersions.findVisibleByIds(assessment.getCriteria().stream()
                .map(CriterionResult::getCriterionVersionId).toList(), ownerId).stream()
                .collect(Collectors.toMap(CriterionVersion::getId, Function.identity()));
        List<GapResponse> gaps = assessment.getCriteria().stream()
                .flatMap(result -> gapsOf(result, versions.get(result.getCriterionVersionId()))).toList();
        return new AssessmentGapsResponse(assessmentId, assessment.getGoalId(),
                workspace.map(GoalWorkspace::getCurrentPriorityId).orElse(null),
                workspace.map(GoalWorkspace::getCurrentPlanId).orElse(null), gaps);
    }

    @Override
    @Transactional
    public PrioritySelectedResponse select(UUID ownerId, UUID goalId, String idempotencyKey,
            SelectPriorityRequest request) {
        requireGoal(ownerId, goalId);
        ConditionResult gap = conditionResults.findGap(request.gapId(), ownerId).orElseThrow(NotFoundException::new);
        SelectPriorityRequest content = new SelectPriorityRequest(request.gapId(), request.expectedPriorityId(),
                Texts.strip(request.reason()));
        IdempotentRequest submission = new IdempotentRequest(ownerId, "selectAssessmentPriority", idempotencyKey,
                List.of(goalId, content));
        return idempotency.execute(submission, PrioritySelectedResponse.class,
                () -> save(ownerId, goalId, gap, content));
    }

    @Override
    public PriorityOrderResponse getOrder(UUID ownerId, UUID goalId) {
        requireGoal(ownerId, goalId);
        return workspaces.findByGoalIdAndOwnerId(goalId, ownerId).map(this::toOrder)
                .orElseGet(() -> new PriorityOrderResponse(goalId, List.of(), null));
    }

    @Override
    @Transactional
    public PriorityOrderResponse saveOrder(UUID ownerId, UUID goalId, SavePriorityOrderRequest request) {
        requireGoal(ownerId, goalId);
        List<ConditionResult> gaps = findGaps(ownerId, goalId, request.items());
        GoalWorkspace workspace = lockWorkspace(ownerId, goalId, request.expectedPriorityId());
        List<PrioritySelection> order = new ArrayList<>();
        for (int i = 0; i < gaps.size(); i++) {
            order.add(new PrioritySelection(ownerId, gaps.get(i), Texts.strip(request.items().get(i).reason())));
        }
        workspace.rank(priorities.saveAll(order));
        return toOrder(workspace);
    }

    private void requireGoal(UUID ownerId, UUID goalId) {
        if (!goals.existsByIdAndOwnerId(goalId, ownerId)) {
            throw new NotFoundException();
        }
    }

    private Stream<GapResponse> gapsOf(CriterionResult result, CriterionVersion version) {
        Map<String, CriterionCondition> conditions = version.getConditions().stream()
                .collect(Collectors.toMap(CriterionCondition::getRef, Function.identity()));
        return result.getConditions().stream()
                .filter(condition -> condition.getFinding() != Finding.SUPPORTED)
                .map(condition -> mapper.toResponse(condition, conditions.get(condition.getConditionRef()),
                        GapKind.of(condition.getFinding())));
    }

    private PrioritySelectedResponse save(UUID ownerId, UUID goalId, ConditionResult gap,
            SelectPriorityRequest content) {
        requireInGoal(gap, goalId, "#/gapId");
        requireCurrent(gap);
        GoalWorkspace workspace = lockWorkspace(ownerId, goalId, content.expectedPriorityId());
        PrioritySelection priority = priorities.save(new PrioritySelection(ownerId, gap, content.reason()));
        workspace.focusOn(priority);
        return new PrioritySelectedResponse(goalId, mapper.toPriority(priority), workspace.getCurrentPlanId());
    }

    private List<ConditionResult> findGaps(UUID ownerId, UUID goalId, List<PriorityDraft> items) {
        Map<UUID, ConditionResult> found = conditionResults.findGaps(items.stream().map(PriorityDraft::gapId)
                .toList(), ownerId).stream().collect(Collectors.toMap(ConditionResult::getId, Function.identity()));
        if (!items.stream().allMatch(item -> found.containsKey(item.gapId()))) {
            throw new NotFoundException();
        }
        Set<UUID> ranked = new HashSet<>();
        List<ConditionResult> gaps = new ArrayList<>();
        for (PriorityDraft item : items) {
            String pointer = "#/items/" + gaps.size() + "/gapId";
            ConditionResult gap = found.get(item.gapId());
            requireInGoal(gap, goalId, pointer);
            if (!ranked.add(item.gapId())) {
                throw invalidPriority(pointer, "must not repeat a gap");
            }
            gaps.add(gap);
        }
        gaps.forEach(this::requireCurrent);
        return gaps;
    }

    private void requireInGoal(ConditionResult gap, UUID goalId, String pointer) {
        if (!gap.getCriterionResult().getGoalId().equals(goalId)) {
            throw invalidPriority(pointer, "must be a gap of this goal");
        }
    }

    private InvalidInputException invalidPriority(String pointer, String detail) {
        return new InvalidInputException(ErrorCode.INVALID_PRIORITY, new FieldProblem(pointer, detail));
    }

    private void requireCurrent(ConditionResult gap) {
        if (gap.getCriterionResult().getCurrentness() != Currentness.CURRENT) {
            throw new ConflictException(ErrorCode.ASSESSMENT_CHANGED);
        }
    }

    private GoalWorkspace lockWorkspace(UUID ownerId, UUID goalId, UUID expectedPriorityId) {
        GoalWorkspace workspace = workspaces.lockOrCreate(goalId, ownerId);
        if (!Objects.equals(workspace.getCurrentPriorityId(), expectedPriorityId)) {
            throw new ConflictException(ErrorCode.PRIORITY_CHANGED);
        }
        return workspace;
    }

    private PriorityOrderResponse toOrder(GoalWorkspace workspace) {
        return new PriorityOrderResponse(workspace.getGoalId(),
                workspace.getPriorities().stream().map(mapper::toRankedPriority).toList(),
                workspace.getCurrentPlanId());
    }
}
