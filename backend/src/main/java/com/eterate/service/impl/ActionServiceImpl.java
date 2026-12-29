package com.eterate.service.impl;

import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

import com.eterate.common.dto.ActionResultSnapshot;
import com.eterate.common.dto.Change;
import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.request.RecordResultRequest;
import com.eterate.common.dto.request.SplitActionRequest;
import com.eterate.common.dto.request.StepDraft;
import com.eterate.common.dto.request.TransitionActionRequest;
import com.eterate.common.dto.request.UpdateActionRequest;
import com.eterate.common.dto.response.ActionChangedResponse;
import com.eterate.common.dto.response.ActionResponse;
import com.eterate.common.dto.response.ActionSplitResponse;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.entity.Action;
import com.eterate.common.entity.ActionResult;
import com.eterate.common.entity.ActionRevision;
import com.eterate.common.entity.ActionTransition;
import com.eterate.common.entity.EvidenceRevision;
import com.eterate.common.entity.GoalWorkspace;
import com.eterate.common.entity.PlanRevision;
import com.eterate.common.enums.ActionEvent;
import com.eterate.common.enums.ActionState;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.ConflictException;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.PlanMapper;
import com.eterate.repository.ActionRepository;
import com.eterate.repository.ActionResultRepository;
import com.eterate.repository.ActionRevisionRepository;
import com.eterate.repository.ActionTransitionRepository;
import com.eterate.repository.EvidenceRevisionRepository;
import com.eterate.repository.GoalWorkspaceRepository;
import com.eterate.repository.PlanRevisionRepository;
import com.eterate.service.ActionService;
import com.eterate.service.DraftService;
import com.eterate.service.IdempotencyService;
import com.eterate.service.SuggestionService;
import com.eterate.util.EntityTag;
import com.eterate.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ActionServiceImpl implements ActionService {

    private final ActionRepository actions;
    private final ActionRevisionRepository revisions;
    private final ActionResultRepository results;
    private final ActionTransitionRepository transitions;
    private final EvidenceRevisionRepository evidenceRevisions;
    private final GoalWorkspaceRepository workspaces;
    private final PlanRevisionRepository plans;
    private final SuggestionService suggestions;
    private final DraftService drafts;
    private final IdempotencyService idempotency;
    private final PlanMapper mapper;

    @Override
    public ActionChangedResponse update(UUID ownerId, UUID actionId, String ifMatch, UpdateActionRequest request) {
        if (request.changesNothing()) {
            throw new InvalidInputException(ErrorCode.INVALID_PLAN_STEP);
        }
        Action action = findForUpdate(ownerId, actionId);
        EntityTag.requireMatch(ifMatch, tagOf(action));
        if (request.suggestionVersionId().present()) {
            suggestions.requireChangeOf(action, request.suggestionVersionId().value());
        }
        ActionRevision current = action.getCurrentRevision();
        rewrite(action, new StepDraft(request.task().orElse(current.getTask()),
                request.expectedOutput().orElse(current.getExpectedOutput()),
                request.completionCondition().orElse(current.getCompletionCondition()),
                Change.to(request.estimatedMinutes().orElse(current.getEstimatedMinutes()))),
                request.suggestionVersionId().value());
        UUID planId = movePlan(action, plan -> plan.revise(action));
        return changed(action, planId);
    }

    @Override
    public ActionSplitResponse split(UUID ownerId, UUID actionId, String ifMatch, SplitActionRequest request) {
        Action first = findForUpdate(ownerId, actionId);
        EntityTag.requireMatch(ifMatch, tagOf(first));
        if (first.getState().isFinished()) {
            throw new ConflictException(ErrorCode.INVALID_TRANSITION);
        }
        rewrite(first, request.first(), null);
        Action second = actions.save(new Action(ownerId, first.getGoalId(), first.getSourcePriority()));
        rewrite(second, request.second(), null);
        UUID planId = movePlan(first, plan -> plan.split(first, second));
        actions.flush();
        return new ActionSplitResponse(first.getGoalId(), planId, readStep(first, planId), readStep(second, planId));
    }

    @Override
    public ActionChangedResponse transition(UUID ownerId, UUID actionId, String ifMatch,
            TransitionActionRequest request) {
        requireFieldsOfEvent(request);
        Action action = findForUpdate(ownerId, actionId);
        EntityTag.requireMatch(ifMatch, tagOf(action));
        ActionEvent event = request.event();
        ActionState origin = action.getState();
        if (!event.isAllowedFrom(origin)) {
            throw new ConflictException(ErrorCode.INVALID_TRANSITION);
        }
        UUID resultId = event == ActionEvent.COMPLETE ? completionResult(action, request).getId() : null;
        String reason = Texts.strip(request.reason().value());
        action.apply(event, reason);
        transitions.save(new ActionTransition(action, event, origin, reason, resultId));
        UUID planId = workspaces.findByGoalIdAndOwnerId(action.getGoalId(), ownerId).orElseThrow()
                .getCurrentPlanId();
        return changed(action, planId);
    }

    @Override
    public ActionResultSnapshot recordResult(UUID ownerId, UUID actionId, String ifMatch, String idempotencyKey,
            RecordResultRequest request) {
        requireContent(request);
        Action action = findForUpdate(ownerId, actionId);
        EvidenceRevision evidence = findEvidence(action, request);
        String note = Texts.strip(request.note().value());
        RecordResultRequest content = new RecordResultRequest(new Change<>(request.note().present(), note),
                request.evidenceRevisionId());
        IdempotentRequest submission = new IdempotentRequest(ownerId, "recordActionResult", idempotencyKey,
                List.of(actionId, content));
        return idempotency.execute(submission, ActionResultSnapshot.class, () -> {
            EntityTag.requireMatch(ifMatch, tagOf(action));
            if (!action.getState().isActive()) {
                throw new ConflictException(ErrorCode.INVALID_TRANSITION);
            }
            ActionResult result = saveResult(action, note, evidence);
            actions.flush();
            return new ActionResultSnapshot(tagOf(action), mapper.toResultResponse(result));
        });
    }

    private void requireFieldsOfEvent(TransitionActionRequest request) {
        ActionEvent event = request.event();
        if (request.reason().present() && !event.takesReason()) {
            throw notUsedBy(event, "reason");
        }
        if (event == ActionEvent.BLOCK && !request.reason().present()) {
            throw invalidInput("reason", "is required for block");
        }
        boolean completes = event == ActionEvent.COMPLETE;
        if (request.result().present() && !completes) {
            throw notUsedBy(event, "result");
        }
        if (request.resultId().present() && !completes) {
            throw notUsedBy(event, "resultId");
        }
        if (completes) {
            requireOneResult(request);
        }
    }

    private void requireOneResult(TransitionActionRequest request) {
        if (request.result().present() && request.resultId().present()) {
            throw invalidInput("resultId", "must not come with a new result");
        }
        if (request.result().present()) {
            requireContent(request.result().value());
        }
        else if (!request.resultId().present()) {
            throw new InvalidInputException(ErrorCode.RESULT_REQUIRED);
        }
    }

    private void requireContent(RecordResultRequest result) {
        if (result.isEmpty()) {
            throw new InvalidInputException(ErrorCode.RESULT_REQUIRED);
        }
    }

    private InvalidInputException notUsedBy(ActionEvent event, String field) {
        return invalidInput(field, "is not used by " + event.getValue());
    }

    private InvalidInputException invalidInput(String field, String detail) {
        return new InvalidInputException(ErrorCode.INVALID_INPUT, new FieldProblem("#/" + field, detail));
    }

    private Action findForUpdate(UUID ownerId, UUID actionId) {
        return actions.findForUpdate(actionId, ownerId).orElseThrow(NotFoundException::new);
    }

    private void rewrite(Action action, StepDraft content, UUID suggestionVersionId) {
        StepDraft step = content.stripped();
        int revisionNo = action.getCurrentRevision() == null ? 1 : action.getCurrentRevision().getRevisionNo() + 1;
        action.moveTo(revisions.save(new ActionRevision(action, revisionNo, step.task(), step.expectedOutput(),
                step.completionCondition(), step.estimatedMinutes().value(), suggestionVersionId)));
    }

    private UUID movePlan(Action action, UnaryOperator<PlanRevision> change) {
        GoalWorkspace workspace = workspaces.findForUpdate(action.getGoalId(), action.getOwnerId()).orElseThrow();
        workspace.moveTo(plans.save(workspace.explain(change.apply(workspace.getCurrentPlan()))));
        return workspace.getCurrentPlanId();
    }

    private ActionResult completionResult(Action action, TransitionActionRequest request) {
        if (request.result().present()) {
            RecordResultRequest result = request.result().value();
            return saveResult(action, Texts.strip(result.note().value()), findEvidence(action, result));
        }
        ActionResult saved = results.findByIdAndActionId(request.resultId().value(), action.getId())
                .orElseThrow(NotFoundException::new);
        if (!saved.getActionRevisionId().equals(action.getCurrentRevision().getId())) {
            throw new InvalidInputException(ErrorCode.RESULT_REQUIRED,
                    new FieldProblem("#/resultId", "must belong to the current content of the step"));
        }
        return saved;
    }

    private EvidenceRevision findEvidence(Action action, RecordResultRequest result) {
        if (!result.evidenceRevisionId().present()) {
            return null;
        }
        return evidenceRevisions.findInGoal(result.evidenceRevisionId().value(), action.getOwnerId(),
                action.getGoalId()).orElseThrow(NotFoundException::new);
    }

    private ActionResult saveResult(Action action, String note, EvidenceRevision evidence) {
        ActionResult result = results.save(new ActionResult(action, note, evidence));
        action.record(result);
        drafts.resultSaved(action.getId());
        return result;
    }

    private ActionChangedResponse changed(Action action, UUID planId) {
        actions.flush();
        return new ActionChangedResponse(action.getGoalId(), planId, readStep(action, planId));
    }

    private ActionResponse readStep(Action action, UUID planId) {
        return mapper.toActionResponse(plans.findStep(planId, action.getId()), tagOf(action));
    }

    private String tagOf(Action action) {
        return EntityTag.of(action.getId(), action.getVersion());
    }
}
