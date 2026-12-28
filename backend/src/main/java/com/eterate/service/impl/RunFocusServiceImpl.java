package com.eterate.service.impl;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.FocusBrief;
import com.eterate.common.dto.GoalBrief;
import com.eterate.common.dto.PlanCriterionBrief;
import com.eterate.common.dto.PlanPrompt;
import com.eterate.common.dto.PlanStepRow;
import com.eterate.common.dto.PlanTask;
import com.eterate.common.dto.PreviousSuggestion;
import com.eterate.common.dto.SourceBrief;
import com.eterate.common.dto.StepBrief;
import com.eterate.common.dto.request.PlanFocus;
import com.eterate.common.dto.request.PlanRunRequest;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.entity.Action;
import com.eterate.common.entity.ActionRevision;
import com.eterate.common.entity.Citation;
import com.eterate.common.entity.ConditionResult;
import com.eterate.common.entity.CriterionSource;
import com.eterate.common.entity.CriterionVersion;
import com.eterate.common.entity.GoalRevision;
import com.eterate.common.entity.GoalWorkspace;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.PrioritySelection;
import com.eterate.common.entity.RunFocus;
import com.eterate.common.entity.Suggestion;
import com.eterate.common.entity.SuggestionFeedback;
import com.eterate.common.entity.SuggestionVersion;
import com.eterate.common.enums.ActionState;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.FocusType;
import com.eterate.exception.ConflictException;
import com.eterate.exception.InvalidInputException;
import com.eterate.repository.ActionRepository;
import com.eterate.repository.CriterionVersionRepository;
import com.eterate.repository.GoalRevisionRepository;
import com.eterate.repository.GoalWorkspaceRepository;
import com.eterate.repository.PlanRevisionRepository;
import com.eterate.repository.PrioritySelectionRepository;
import com.eterate.repository.RunFocusRepository;
import com.eterate.repository.SuggestionRepository;
import com.eterate.service.RunFocusService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RunFocusServiceImpl implements RunFocusService {

    private static final int DEFAULT_MINUTES = 30;
    private static final Limit OTHER_STEPS = Limit.of(10);
    private static final Set<ActionState> OPEN = EnumSet.of(ActionState.PLANNED, ActionState.IN_PROGRESS,
            ActionState.BLOCKED, ActionState.PAUSED);

    private final RunFocusRepository focuses;
    private final PrioritySelectionRepository priorities;
    private final ActionRepository actions;
    private final GoalRevisionRepository goalRevisions;
    private final GoalWorkspaceRepository workspaces;
    private final PlanRevisionRepository plans;
    private final CriterionVersionRepository criterionVersions;
    private final SuggestionRepository suggestions;

    @Override
    public boolean isReadable(UUID ownerId, PlanFocus focus) {
        return focus.type() == FocusType.PRIORITY
                ? priorities.findByIdAndOwnerId(focus.id(), ownerId).isPresent()
                : actions.findByIdAndOwnerId(focus.id(), ownerId).isPresent();
    }

    @Override
    @Transactional
    public RunFocus pin(InferenceRun run, PlanRunRequest request) {
        int minutes = Optional.ofNullable(request.availableMinutes())
                .or(() -> Optional.ofNullable(findGoal(run).getMinutesPerSession())).orElse(DEFAULT_MINUTES);
        return focuses.save(request.focus().type() == FocusType.PRIORITY
                ? new RunFocus(run, findPriority(run, request.focus().id()), minutes)
                : new RunFocus(run, findAction(run, request.focus().id()), minutes));
    }

    @Override
    public PlanTask describe(InferenceRun run) {
        RunFocus focus = focuses.findByRunId(run.getId()).orElseThrow();
        GoalRevision goal = findGoal(run);
        PrioritySelection priority = focus.getSourcePriority();
        boolean reviewed = priority != null && priority.isCurrent();
        CriterionVersion criterion = priority == null ? null : criterionVersions
                .findById(priority.getGap().getCriterionResult().getCriterionVersionId()).orElseThrow();
        Map<String, Integer> sources = criterion == null ? Map.of() : numberSources(criterion.getSources());
        return new PlanTask(new PlanPrompt(criterion == null ? null : describe(criterion, sources),
                new GoalBrief(goal.getTitle(), goal.getSkillContext()),
                priority == null ? null : describe(priority.getGap(), reviewed),
                reviewed ? findPassages(priority.getGap()) : List.of(), describeStep(focus), findOtherSteps(focus),
                findPrevious(focus), focus.getMinutes()), sources);
    }

    private GoalRevision findGoal(InferenceRun run) {
        return goalRevisions.findById(run.getGoalRevisionId()).orElseThrow();
    }

    private PrioritySelection findPriority(InferenceRun run, UUID priorityId) {
        PrioritySelection priority = priorities.findById(priorityId).orElseThrow();
        requireSameGoal(run, priority.getGoalId());
        if (!priority.isCurrent()) {
            throw new ConflictException(ErrorCode.ASSESSMENT_CHANGED);
        }
        UUID currentId = workspaces.findById(run.getGoalId()).map(GoalWorkspace::getCurrentPriorityId).orElse(null);
        if (!priorityId.equals(currentId)) {
            throw new ConflictException(ErrorCode.PRIORITY_CHANGED);
        }
        return priority;
    }

    private Action findAction(InferenceRun run, UUID actionId) {
        Action action = actions.findById(actionId).orElseThrow();
        requireSameGoal(run, action.getGoalId());
        if (action.getState().isFinished()) {
            throw new ConflictException(ErrorCode.INVALID_TRANSITION);
        }
        return action;
    }

    private void requireSameGoal(InferenceRun run, UUID goalId) {
        if (!run.getGoalId().equals(goalId)) {
            throw new InvalidInputException(ErrorCode.INVALID_SCOPE,
                    new FieldProblem("#/focus/id", "must belong to this goal"));
        }
    }

    private Map<String, Integer> numberSources(List<CriterionSource> sources) {
        Map<String, Integer> positions = new LinkedHashMap<>();
        for (int i = 0; i < sources.size(); i++) {
            if (sources.get(i).getUrl() != null) {
                positions.put("D" + (i + 1), i);
            }
        }
        return positions;
    }

    private PlanCriterionBrief describe(CriterionVersion criterion, Map<String, Integer> sources) {
        return new PlanCriterionBrief(criterion.getTitle(), criterion.getConditions().stream()
                .map(condition -> new ConditionBrief(condition.getRef(), condition.getTitle(), condition.getText()))
                .toList(), criterion.getAcceptedEvidence(), criterion.getInferenceLimits(),
                sources.entrySet().stream().map(entry -> {
                    CriterionSource source = criterion.getSources().get(entry.getValue());
                    return new SourceBrief(entry.getKey(), source.getTitle(), source.getLocator());
                }).toList());
    }

    private FocusBrief describe(ConditionResult gap, boolean reviewed) {
        return new FocusBrief(gap.getConditionRef(), reviewed ? gap.getFinding() : null,
                reviewed ? gap.getReason() : null);
    }

    private List<String> findPassages(ConditionResult gap) {
        return gap.getCriterionResult().getConditions().stream()
                .flatMap(condition -> condition.getCitations().stream()).map(Citation::getExcerpt).distinct().toList();
    }

    private StepBrief describeStep(RunFocus focus) {
        ActionRevision step = focus.getActionRevision();
        if (step == null) {
            return null;
        }
        Action action = focus.getAction();
        return new StepBrief(step.getTask(), step.getExpectedOutput(), step.getCompletionCondition(),
                step.getEstimatedMinutes(), action.getState(),
                action.getState() == ActionState.BLOCKED ? action.getStateReason() : null);
    }

    private List<String> findOtherSteps(RunFocus focus) {
        UUID planId = workspaces.findById(focus.getGoalId()).map(GoalWorkspace::getCurrentPlanId).orElse(null);
        if (planId == null) {
            return List.of();
        }
        List<PlanStepRow> steps = new ArrayList<>(
                plans.findStepsAfter(focus.getOwnerId(), planId, OPEN, 0, OTHER_STEPS));
        steps.removeIf(step -> focus.getAction() != null && step.id().equals(focus.getAction().getId()));
        return steps.stream().map(PlanStepRow::task).toList();
    }

    private PreviousSuggestion findPrevious(RunFocus focus) {
        return suggestions.findByFocus(focus).map(Suggestion::getLatestVersion).map(this::describe).orElse(null);
    }

    private PreviousSuggestion describe(SuggestionVersion version) {
        SuggestionFeedback feedback = version.getLatestFeedback();
        return feedback == null
                ? new PreviousSuggestion(version.getTask(), null, null)
                : new PreviousSuggestion(version.getTask(), feedback.getRating(), feedback.getReason());
    }
}
