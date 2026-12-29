package com.eterate.service.impl;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.request.CreateReviewRequest;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.dto.response.ReviewResponse;
import com.eterate.common.entity.Action;
import com.eterate.common.entity.ActionResult;
import com.eterate.common.entity.EvidenceRevision;
import com.eterate.common.entity.GoalReview;
import com.eterate.common.entity.GoalWorkspace;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.ConflictException;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.ReviewMapper;
import com.eterate.repository.ActionRepository;
import com.eterate.repository.ActionResultRepository;
import com.eterate.repository.EvidenceRevisionRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.GoalReviewRepository;
import com.eterate.repository.GoalWorkspaceRepository;
import com.eterate.service.DraftService;
import com.eterate.service.IdempotencyService;
import com.eterate.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final GoalReviewRepository reviews;
    private final GoalRepository goals;
    private final GoalWorkspaceRepository workspaces;
    private final ActionRepository actions;
    private final ActionResultRepository results;
    private final EvidenceRevisionRepository evidenceRevisions;
    private final DraftService drafts;
    private final IdempotencyService idempotency;
    private final ReviewMapper mapper;

    @Override
    public ReviewResponse create(UUID ownerId, UUID goalId, String idempotencyKey, CreateReviewRequest request) {
        if (!goals.existsByIdAndOwnerId(goalId, ownerId)) {
            throw new NotFoundException();
        }
        requireAction(ownerId, goalId, request.actionId());
        requireResults(ownerId, request);
        EvidenceRevision evidence = request.evidenceRevisionId() == null ? null : evidenceRevisions
                .findInGoal(request.evidenceRevisionId(), ownerId, goalId).orElseThrow(NotFoundException::new);
        CreateReviewRequest content = request.normalized();
        IdempotentRequest submission = new IdempotentRequest(ownerId, "createGoalReview", idempotencyKey,
                List.of(goalId, content));
        return idempotency.execute(submission, ReviewResponse.class, () -> save(ownerId, goalId, content, evidence));
    }

    private void requireAction(UUID ownerId, UUID goalId, UUID actionId) {
        if (actionId == null) {
            return;
        }
        Action action = actions.findByIdAndOwnerId(actionId, ownerId).orElseThrow(NotFoundException::new);
        if (!action.getGoalId().equals(goalId)) {
            throw invalidReview("actionId", "must be a step of this goal");
        }
    }

    private void requireResults(UUID ownerId, CreateReviewRequest request) {
        List<ActionResult> found = results.findOwned(request.resultIds(), ownerId);
        if (found.size() != request.resultIds().size()) {
            throw new NotFoundException();
        }
        if (!found.stream().allMatch(result -> result.getActionId().equals(request.actionId()))) {
            throw invalidReview("resultIds", "must be results of the step in actionId");
        }
    }

    private ReviewResponse save(UUID ownerId, UUID goalId, CreateReviewRequest content, EvidenceRevision evidence) {
        GoalWorkspace workspace = workspaces.lockOrCreate(goalId, ownerId);
        if (!Objects.equals(workspace.getCurrentPlanId(), content.expectedPlanRevisionId())) {
            throw new ConflictException(ErrorCode.PLAN_CHANGED);
        }
        GoalReview review = reviews.save(new GoalReview(workspace, content, evidence));
        workspace.follow(review);
        drafts.reviewSaved(goalId);
        return mapper.toResponse(review);
    }

    private InvalidInputException invalidReview(String field, String detail) {
        return new InvalidInputException(ErrorCode.INVALID_REVIEW, new FieldProblem("#/" + field, detail));
    }
}
