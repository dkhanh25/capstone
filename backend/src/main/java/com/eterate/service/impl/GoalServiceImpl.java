package com.eterate.service.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.eterate.common.dto.GoalEvidenceCount;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.UpdatedAtPosition;
import com.eterate.common.dto.request.CreateGoalRequest;
import com.eterate.common.dto.request.CriterionSelection;
import com.eterate.common.dto.request.UpdateGoalRequest;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.dto.response.GoalCriterionResponse;
import com.eterate.common.dto.response.GoalSummaryResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.entity.CriterionVersion;
import com.eterate.common.entity.Goal;
import com.eterate.common.entity.GoalCriterion;
import com.eterate.common.entity.GoalRevision;
import com.eterate.common.entity.GoalTransition;
import com.eterate.common.entity.Reminder;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.GoalEvent;
import com.eterate.common.enums.GoalState;
import com.eterate.exception.ConflictException;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.GoalMapper;
import com.eterate.repository.CriterionVersionRepository;
import com.eterate.repository.EvidenceRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.GoalRevisionRepository;
import com.eterate.repository.GoalTransitionRepository;
import com.eterate.repository.ReminderRepository;
import com.eterate.service.CurrentnessService;
import com.eterate.service.GoalService;
import com.eterate.service.IdempotencyService;
import com.eterate.util.CursorCodec;
import com.eterate.util.EntityTag;
import com.eterate.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GoalServiceImpl implements GoalService {

    private final GoalRepository goals;
    private final GoalRevisionRepository revisions;
    private final GoalTransitionRepository transitions;
    private final ReminderRepository reminders;
    private final CriterionVersionRepository criterionVersions;
    private final EvidenceRepository evidenceItems;
    private final CurrentnessService currentness;
    private final IdempotencyService idempotency;
    private final GoalMapper mapper;
    private final CursorCodec cursors;

    @Override
    public PageResponse<GoalSummaryResponse> list(UUID ownerId, GoalState state, String cursor, int limit) {
        UpdatedAtPosition after = cursor == null
                ? UpdatedAtPosition.START
                : cursors.decode(cursor, UpdatedAtPosition.class);
        Set<GoalState> states = state == null ? EnumSet.allOf(GoalState.class) : EnumSet.of(state);
        List<Goal> rows = goals.findPageAfter(ownerId, states, after.updatedAt(), after.id(), Limit.of(limit + 1));
        Map<UUID, Long> evidenceCounts = countEvidence(ownerId, rows);
        return PageResponse.of(rows, limit,
                goal -> mapper.toSummaryResponse(goal, evidenceCounts.getOrDefault(goal.getId(), 0L)), this::cursorAt);
    }

    @Override
    public GoalSnapshot get(UUID ownerId, UUID goalId) {
        return snapshot(goals.findByIdAndOwnerId(goalId, ownerId).orElseThrow(NotFoundException::new));
    }

    @Override
    @Transactional
    public GoalSnapshot create(UUID ownerId, String idempotencyKey, CreateGoalRequest request) {
        IdempotentRequest submission = new IdempotentRequest(ownerId, "createGoal", idempotencyKey, normalize(request));
        return idempotency.execute(submission, GoalSnapshot.class, () -> saveGoal(ownerId, request));
    }

    @Override
    @Transactional
    public GoalSnapshot update(UUID ownerId, UUID goalId, String ifMatch, UpdateGoalRequest request) {
        if (request.changesNothing()) {
            throw new InvalidInputException(ErrorCode.INVALID_GOAL);
        }
        Goal goal = findForUpdate(ownerId, goalId, ifMatch);
        GoalRevision current = goal.getCurrentRevision();
        List<GoalCriterion> criteria = request.criteria().present()
                ? pinCriteria(ownerId, request.criteria().value(), pinnedVersionIds(current))
                : List.copyOf(current.getCriteria());
        GoalRevision next = new GoalRevision(goal, current.getRevisionNo() + 1,
                Texts.strip(request.title().orElse(current.getTitle())),
                Texts.strip(request.skillContext().orElse(current.getSkillContext())),
                request.minutesPerSession().orElse(current.getMinutesPerSession()), criteria);
        GoalSnapshot updated = moveTo(goal, next);
        currentness.goalChanged(current, next);
        return updated;
    }

    @Override
    @Transactional
    public GoalSnapshot transition(UUID ownerId, UUID goalId, String ifMatch, GoalEvent event) {
        Goal goal = findForUpdate(ownerId, goalId, ifMatch);
        if (!event.isAllowedFrom(goal.getState())) {
            throw new ConflictException(ErrorCode.INVALID_TRANSITION);
        }
        goal.changeState(event.getTarget());
        transitions.save(new GoalTransition(goal, event));
        goals.flush();
        return snapshot(goal);
    }

    private Map<UUID, Long> countEvidence(UUID ownerId, List<Goal> rows) {
        return evidenceItems.countByGoal(ownerId, rows.stream().map(Goal::getId).toList()).stream()
                .collect(Collectors.toMap(GoalEvidenceCount::goalId, GoalEvidenceCount::evidenceCount));
    }

    private CreateGoalRequest normalize(CreateGoalRequest request) {
        List<CriterionSelection> sortedCriteria = request.criteria().stream()
                .sorted(Comparator.comparing(CriterionSelection::criterionVersionId)).toList();
        return new CreateGoalRequest(Texts.strip(request.title()), Texts.strip(request.skillContext()),
                request.minutesPerSession(), sortedCriteria);
    }

    private GoalSnapshot saveGoal(UUID ownerId, CreateGoalRequest request) {
        List<GoalCriterion> criteria = pinCriteria(ownerId, request.criteria(), Set.of());
        Goal goal = goals.save(new Goal(ownerId));
        GoalSnapshot created = moveTo(goal, new GoalRevision(goal, 1, Texts.strip(request.title()),
                Texts.strip(request.skillContext()), request.minutesPerSession(), criteria));
        reminders.save(new Reminder(ownerId, goal.getId()));
        return created;
    }

    private GoalSnapshot moveTo(Goal goal, GoalRevision revision) {
        goal.moveTo(revisions.save(revision));
        goals.flush();
        return snapshot(goal);
    }

    private Goal findForUpdate(UUID ownerId, UUID goalId, String ifMatch) {
        Goal goal = goals.findForUpdate(goalId, ownerId).orElseThrow(NotFoundException::new);
        EntityTag.requireMatch(ifMatch, tagOf(goal));
        return goal;
    }

    private List<GoalCriterion> pinCriteria(UUID ownerId, List<CriterionSelection> selections,
            Set<UUID> pinnedVersionIds) {
        Map<UUID, CriterionVersion> versions = findVersions(ownerId, selections.stream()
                .map(CriterionSelection::criterionVersionId).toList());
        Set<UUID> criterionIds = new HashSet<>();
        List<GoalCriterion> pins = new ArrayList<>();
        for (CriterionSelection selection : selections) {
            CriterionVersion version = versions.get(selection.criterionVersionId());
            if (version == null) {
                throw new NotFoundException();
            }
            UUID criterionId = version.getCriterion().getId();
            if (!criterionIds.add(criterionId)) {
                throw new InvalidInputException(ErrorCode.INVALID_GOAL,
                        new FieldProblem("#/criteria/" + pins.size(), "must not repeat a criterion"));
            }
            if (!version.isSelectable() && !pinnedVersionIds.contains(version.getId())) {
                throw new ConflictException(ErrorCode.CRITERION_RETIRED);
            }
            pins.add(new GoalCriterion(criterionId, version.getId(), selection.role()));
        }
        return pins;
    }

    private Set<UUID> pinnedVersionIds(GoalRevision revision) {
        return revision.getCriteria().stream().map(GoalCriterion::getCriterionVersionId).collect(Collectors.toSet());
    }

    private Map<UUID, CriterionVersion> findVersions(UUID ownerId, List<UUID> ids) {
        return criterionVersions.findVisibleByIds(ids, ownerId).stream()
                .collect(Collectors.toMap(CriterionVersion::getId, Function.identity()));
    }

    private GoalSnapshot snapshot(Goal goal) {
        List<GoalCriterion> pins = goal.getCurrentRevision().getCriteria();
        Map<UUID, CriterionVersion> versions = findVersions(goal.getOwnerId(), pins.stream()
                .map(GoalCriterion::getCriterionVersionId).toList());
        List<GoalCriterionResponse> criteria = pins.stream()
                .map(pin -> mapper.toCriterionResponse(pin, versions.get(pin.getCriterionVersionId()))).toList();
        return new GoalSnapshot(tagOf(goal), mapper.toResponse(goal, criteria));
    }

    private String tagOf(Goal goal) {
        return EntityTag.of(goal.getId(), goal.getVersion());
    }

    private String cursorAt(Goal goal) {
        return cursors.encode(new UpdatedAtPosition(goal.getUpdatedAt(), goal.getId()));
    }
}
