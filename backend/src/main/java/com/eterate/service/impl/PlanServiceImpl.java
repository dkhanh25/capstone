package com.eterate.service.impl;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.PlanStepRow;
import com.eterate.common.dto.StepPosition;
import com.eterate.common.dto.request.AppendStepRequest;
import com.eterate.common.dto.request.ReorderActionsRequest;
import com.eterate.common.dto.request.SavePlanStepRequest;
import com.eterate.common.dto.request.StepDraft;
import com.eterate.common.dto.response.ActionListResponse;
import com.eterate.common.dto.response.ActionResponse;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.dto.response.PlanOrderResponse;
import com.eterate.common.dto.response.StepAppendedResponse;
import com.eterate.common.entity.Action;
import com.eterate.common.entity.ActionRevision;
import com.eterate.common.entity.GoalWorkspace;
import com.eterate.common.entity.PlanRevision;
import com.eterate.common.entity.PrioritySelection;
import com.eterate.common.enums.ActionState;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.ConflictException;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.GapMapper;
import com.eterate.mapper.PlanMapper;
import com.eterate.repository.ActionRepository;
import com.eterate.repository.ActionRevisionRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.GoalWorkspaceRepository;
import com.eterate.repository.PlanRevisionRepository;
import com.eterate.repository.PrioritySelectionRepository;
import com.eterate.service.IdempotencyService;
import com.eterate.service.PlanService;
import com.eterate.service.SuggestionService;
import com.eterate.util.CursorCodec;
import com.eterate.util.EntityTag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlanServiceImpl implements PlanService {

    private final GoalRepository goals;
    private final GoalWorkspaceRepository workspaces;
    private final PlanRevisionRepository plans;
    private final ActionRepository actions;
    private final ActionRevisionRepository actionRevisions;
    private final PrioritySelectionRepository priorities;
    private final SuggestionService suggestions;
    private final IdempotencyService idempotency;
    private final PlanMapper mapper;
    private final GapMapper gapMapper;
    private final CursorCodec cursors;

    @Override
    public ActionListResponse listSteps(UUID ownerId, UUID goalId, ActionState state, String cursor, int limit) {
        StepPosition after = cursor == null ? StepPosition.START : cursors.decode(cursor, StepPosition.class);
        requireGoal(ownerId, goalId);
        UUID planId = workspaces.findByGoalIdAndOwnerId(goalId, ownerId)
                .map(GoalWorkspace::getCurrentPlanId).orElse(null);
        if (planId == null) {
            return new ActionListResponse(goalId, null, List.of(), null);
        }
        Set<ActionState> states = state == null ? EnumSet.allOf(ActionState.class) : EnumSet.of(state);
        List<PlanStepRow> rows = plans.findStepsAfter(ownerId, planId, states, after.position(), Limit.of(limit + 1));
        PageResponse<ActionResponse> page = PageResponse.of(rows, limit, this::toActionResponse, this::cursorAt);
        return new ActionListResponse(goalId, planId, page.items(), page.nextCursor());
    }

    @Override
    @Transactional
    public StepAppendedResponse appendManualStep(UUID ownerId, UUID goalId, String idempotencyKey,
            AppendStepRequest request) {
        requireGoal(ownerId, goalId);
        AppendStepRequest content = new AppendStepRequest(request.expectedPlanRevisionId(),
                request.step().stripped());
        IdempotentRequest submission = new IdempotentRequest(ownerId, "appendManualAction", idempotencyKey,
                List.of(goalId, content));
        return idempotency.execute(submission, StepAppendedResponse.class,
                () -> appendStep(ownerId, goalId, content.expectedPlanRevisionId(), content.step(), null,
                        null));
    }

    @Override
    @Transactional
    public StepAppendedResponse saveStep(UUID ownerId, UUID goalId, String idempotencyKey,
            SavePlanStepRequest request) {
        requireGoal(ownerId, goalId);
        PrioritySelection priority = request.priorityId() == null ? null
                : priorities.findByIdAndOwnerId(request.priorityId(), ownerId).orElseThrow(NotFoundException::new);
        if (request.suggestionVersionId() != null) {
            suggestions.requireNewStep(ownerId, request.suggestionVersionId(), goalId, priority);
        }
        SavePlanStepRequest content = new SavePlanStepRequest(request.priorityId(), request.expectedPlanRevisionId(),
                request.step().stripped(), request.suggestionVersionId());
        IdempotentRequest submission = new IdempotentRequest(ownerId, "savePlanStepDraft", idempotencyKey,
                List.of(goalId, content));
        return idempotency.execute(submission, StepAppendedResponse.class,
                () -> appendStep(ownerId, goalId, content.expectedPlanRevisionId(), content.step(), priority,
                        content.suggestionVersionId()));
    }

    @Override
    @Transactional
    public PlanOrderResponse reorder(UUID ownerId, UUID goalId, ReorderActionsRequest request) {
        requireGoal(ownerId, goalId);
        GoalWorkspace workspace = workspaces.lockOrCreate(goalId, ownerId);
        if (!request.expectedPlanRevisionId().equals(workspace.getCurrentPlanId())) {
            throw new ConflictException(ErrorCode.PLAN_CHANGED);
        }
        List<UUID> order = request.actionIds();
        List<UUID> current = workspace.getCurrentPlan().getActionIds();
        if (order.size() != current.size() || !new HashSet<>(order).equals(new HashSet<>(current))) {
            throw new InvalidInputException(ErrorCode.INVALID_PLAN_STEP,
                    new FieldProblem("#/actionIds", "must list every step of the plan once"));
        }
        if (!order.equals(current)) {
            workspace.moveTo(plans.save(workspace.explain(workspace.getCurrentPlan().reorder(order))));
        }
        return new PlanOrderResponse(goalId, workspace.getCurrentPlanId(), order);
    }

    private void requireGoal(UUID ownerId, UUID goalId) {
        if (!goals.existsByIdAndOwnerId(goalId, ownerId)) {
            throw new NotFoundException();
        }
    }

    private StepAppendedResponse appendStep(UUID ownerId, UUID goalId, UUID expectedPlanId, StepDraft step,
            PrioritySelection priority, UUID suggestionVersionId) {
        if (priority != null && !priority.getGoalId().equals(goalId)) {
            throw new InvalidInputException(ErrorCode.INVALID_PLAN_STEP,
                    new FieldProblem("#/priorityId", "must be a priority of this goal"));
        }
        GoalWorkspace workspace = workspaces.lockOrCreate(goalId, ownerId);
        if (priority != null) {
            requireCurrent(priority, workspace);
        }
        UUID previousPlanId = workspace.getCurrentPlanId();
        if (!Objects.equals(previousPlanId, expectedPlanId)) {
            throw new ConflictException(ErrorCode.PLAN_CHANGED);
        }
        Action action = saveAction(ownerId, goalId, step, priority, suggestionVersionId);
        PlanRevision plan = plans.save(workspace.planWith(action));
        workspace.moveTo(plan);
        return new StepAppendedResponse(goalId, previousPlanId, plan.getId(), action.getId(), action.getState(),
                gapMapper.toPriority(priority), mapper.toStepResponse(action.getCurrentRevision()));
    }

    private void requireCurrent(PrioritySelection priority, GoalWorkspace workspace) {
        if (!priority.isCurrent()) {
            throw new ConflictException(ErrorCode.ASSESSMENT_CHANGED);
        }
        if (!priority.getId().equals(workspace.getCurrentPriorityId())) {
            throw new ConflictException(ErrorCode.PRIORITY_CHANGED);
        }
    }

    private Action saveAction(UUID ownerId, UUID goalId, StepDraft step, PrioritySelection priority,
            UUID suggestionVersionId) {
        Action action = actions.save(new Action(ownerId, goalId, priority));
        action.moveTo(actionRevisions.save(new ActionRevision(action, 1, step.task(), step.expectedOutput(),
                step.completionCondition(), step.estimatedMinutes().value(), suggestionVersionId)));
        return action;
    }

    private ActionResponse toActionResponse(PlanStepRow row) {
        return mapper.toActionResponse(row, EntityTag.of(row.id(), row.version()));
    }

    private String cursorAt(PlanStepRow row) {
        return cursors.encode(new StepPosition(row.position()));
    }
}
