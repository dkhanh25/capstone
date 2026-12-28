package com.eterate.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.ModelResult;
import com.eterate.common.dto.SuggestedStep;
import com.eterate.common.dto.SuggestionPosition;
import com.eterate.common.dto.request.RateSuggestionRequest;
import com.eterate.common.dto.response.FeedbackResponse;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.dto.response.SuggestionListResponse;
import com.eterate.common.dto.response.SuggestionResponse;
import com.eterate.common.entity.Action;
import com.eterate.common.entity.ActionRevision;
import com.eterate.common.entity.ConditionResult;
import com.eterate.common.entity.CriterionSource;
import com.eterate.common.entity.CriterionVersion;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.PrioritySelection;
import com.eterate.common.entity.RunFocus;
import com.eterate.common.entity.Suggestion;
import com.eterate.common.entity.SuggestionFeedback;
import com.eterate.common.entity.SuggestionSource;
import com.eterate.common.entity.SuggestionVersion;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.FeedbackRating;
import com.eterate.exception.BadRequestException;
import com.eterate.exception.ConflictException;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.SuggestionMapper;
import com.eterate.repository.ActionRevisionRepository;
import com.eterate.repository.CriterionVersionRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.RunFocusRepository;
import com.eterate.repository.SuggestionFeedbackRepository;
import com.eterate.repository.SuggestionRepository;
import com.eterate.repository.SuggestionVersionRepository;
import com.eterate.service.IdempotencyService;
import com.eterate.service.SuggestionService;
import com.eterate.util.CursorCodec;
import com.eterate.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SuggestionServiceImpl implements SuggestionService {

    private final SuggestionRepository suggestions;
    private final SuggestionVersionRepository versions;
    private final SuggestionFeedbackRepository feedbacks;
    private final RunFocusRepository focuses;
    private final GoalRepository goals;
    private final ActionRevisionRepository actionRevisions;
    private final CriterionVersionRepository criterionVersions;
    private final IdempotencyService idempotency;
    private final SuggestionMapper mapper;
    private final CursorCodec cursors;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(InferenceRun run, ModelResult<SuggestedStep> result) {
        goals.findForUpdate(run.getGoalId(), run.getOwnerId()).orElseThrow(NotFoundException::new);
        RunFocus focus = focuses.findByRunId(run.getId()).orElseThrow();
        Suggestion suggestion = suggestions.findByFocus(focus)
                .orElseGet(() -> suggestions.save(new Suggestion(focus)));
        SuggestedStep step = result.draft();
        List<SuggestionSource> sources = step.sourcePositions().stream()
                .map(position -> new SuggestionSource(criterionVersionId(focus), position)).toList();
        suggestion.moveTo(versions.save(new SuggestionVersion(suggestion, focus, step, sources,
                result.modelOrigin())));
    }

    @Override
    public SuggestionListResponse list(UUID ownerId, UUID goalId, String cursor, int limit) {
        SuggestionPosition before = cursor == null
                ? SuggestionPosition.start(goalId)
                : cursors.decode(cursor, SuggestionPosition.class);
        if (!goals.existsByIdAndOwnerId(goalId, ownerId)) {
            throw new NotFoundException();
        }
        if (!before.goalId().equals(goalId)) {
            throw new BadRequestException();
        }
        List<Suggestion> rows = suggestions.findPageBefore(ownerId, goalId, before.versionId(), Limit.of(limit + 1));
        Map<UUID, UUID> saved = findSavedActions(rows);
        Map<UUID, CriterionVersion> criteria = findCriteria(rows);
        PageResponse<SuggestionResponse> page = PageResponse.of(rows, limit,
                row -> mapper.toResponse(row, findSources(row, criteria), saved.get(row.getLatestVersion().getId())),
                row -> cursors.encode(new SuggestionPosition(goalId, row.getLatestVersion().getId())));
        return new SuggestionListResponse(goalId, page.items(), page.nextCursor());
    }

    @Override
    @Transactional
    public FeedbackResponse rate(UUID ownerId, UUID suggestionId, String idempotencyKey,
            RateSuggestionRequest request) {
        requireReasonOnlyWhenRating(request);
        Suggestion suggestion = suggestions.findForUpdate(suggestionId, ownerId).orElseThrow(NotFoundException::new);
        versions.findOwned(request.suggestionVersionId(), ownerId)
                .filter(version -> version.getSuggestion().equals(suggestion)).orElseThrow(NotFoundException::new);
        RateSuggestionRequest content = new RateSuggestionRequest(request.suggestionVersionId(),
                request.expectedFeedbackId(), request.rating(), Texts.strip(request.reason()));
        IdempotentRequest submission = new IdempotentRequest(ownerId, "recordSuggestionFeedback", idempotencyKey,
                List.of(suggestionId, content));
        UUID feedbackId = idempotency.execute(submission, UUID.class,
                () -> save(suggestion.getLatestVersion(), content));
        return mapper.toFeedbackResponse(feedbacks.findById(feedbackId).orElseThrow());
    }

    @Override
    public void requireNewStep(UUID ownerId, UUID versionId, UUID goalId, PrioritySelection priority) {
        ConditionResult gap = priority == null ? null : priority.getGap();
        Suggestion suggestion = findSuggestion(ownerId, versionId);
        boolean fits = suggestion.getGoalId().equals(goalId) && suggestion.getAction() == null
                && (gap == null || gap.equals(suggestion.getGap()));
        requireFit(fits, "must suggest a new step for this gap");
    }

    @Override
    public void requireChangeOf(Action action, UUID versionId) {
        Suggestion suggestion = findSuggestion(action.getOwnerId(), versionId);
        requireFit(action.getId().equals(suggestion.getActionId()), "must suggest a change of this step");
    }

    private UUID criterionVersionId(RunFocus focus) {
        return focus.getSourcePriority().getGap().getCriterionResult().getCriterionVersionId();
    }

    private Map<UUID, UUID> findSavedActions(List<Suggestion> rows) {
        Map<UUID, UUID> saved = new HashMap<>();
        List<UUID> versionIds = rows.stream().map(row -> row.getLatestVersion().getId()).toList();
        for (ActionRevision revision : actionRevisions.findBySuggestionVersionIdIn(versionIds)) {
            saved.putIfAbsent(revision.getSuggestionVersionId(), revision.getActionId());
        }
        return saved;
    }

    private Map<UUID, CriterionVersion> findCriteria(List<Suggestion> rows) {
        List<UUID> ids = rows.stream().flatMap(row -> row.getLatestVersion().getSources().stream())
                .map(SuggestionSource::getCriterionVersionId).distinct().toList();
        return criterionVersions.findAllById(ids).stream()
                .collect(Collectors.toMap(CriterionVersion::getId, Function.identity()));
    }

    private List<CriterionSource> findSources(Suggestion suggestion, Map<UUID, CriterionVersion> criteria) {
        return suggestion.getLatestVersion().getSources().stream()
                .map(source -> criteria.get(source.getCriterionVersionId()).getSources()
                        .get(source.getSourcePosition())).toList();
    }

    private void requireReasonOnlyWhenRating(RateSuggestionRequest request) {
        if (request.rating() == FeedbackRating.WITHDRAWN && request.reason() != null) {
            throw invalidFeedback("reason", "is not used by withdrawn");
        }
    }

    private UUID save(SuggestionVersion version, RateSuggestionRequest content) {
        if (!version.getId().equals(content.suggestionVersionId())) {
            throw new ConflictException(ErrorCode.SUGGESTION_CHANGED);
        }
        if (!Objects.equals(version.getLatestFeedbackId(), content.expectedFeedbackId())) {
            throw new ConflictException(ErrorCode.FEEDBACK_CHANGED);
        }
        boolean withdraws = content.rating() == FeedbackRating.WITHDRAWN;
        if (withdraws && !hasActiveRating(version)) {
            throw invalidFeedback("rating", "needs a rating to withdraw");
        }
        SuggestionFeedback feedback = feedbacks.save(
                new SuggestionFeedback(version, content.rating(), content.reason()));
        version.rate(feedback);
        if (withdraws) {
            feedbacks.eraseReasons(version.getId());
        }
        return feedback.getId();
    }

    private boolean hasActiveRating(SuggestionVersion version) {
        return version.getLatestFeedback() != null
                && version.getLatestFeedback().getRating() != FeedbackRating.WITHDRAWN;
    }

    private InvalidInputException invalidFeedback(String field, String detail) {
        return new InvalidInputException(ErrorCode.INVALID_FEEDBACK, new FieldProblem("#/" + field, detail));
    }

    private Suggestion findSuggestion(UUID ownerId, UUID versionId) {
        return versions.findOwned(versionId, ownerId).orElseThrow(NotFoundException::new).getSuggestion();
    }

    private void requireFit(boolean fits, String detail) {
        if (!fits) {
            throw new InvalidInputException(ErrorCode.INVALID_PLAN_STEP,
                    new FieldProblem("#/suggestionVersionId", detail));
        }
    }
}
