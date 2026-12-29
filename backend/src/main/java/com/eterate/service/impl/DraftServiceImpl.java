package com.eterate.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.dto.UpdatedAtPosition;
import com.eterate.common.dto.request.SaveDraftRequest;
import com.eterate.common.dto.response.DraftResponse;
import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.entity.Action;
import com.eterate.common.entity.WorkDraft;
import com.eterate.common.enums.DraftKind;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.ReviewMapper;
import com.eterate.repository.ActionRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.GoalWorkspaceRepository;
import com.eterate.repository.WorkDraftRepository;
import com.eterate.service.DraftService;
import com.eterate.util.CursorCodec;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DraftServiceImpl implements DraftService {

    private final WorkDraftRepository drafts;
    private final GoalRepository goals;
    private final GoalWorkspaceRepository workspaces;
    private final ActionRepository actions;
    private final ReviewMapper mapper;
    private final CursorCodec cursors;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DraftResponse> list(UUID ownerId, UUID goalId, String cursor, int limit) {
        UpdatedAtPosition after = cursor == null
                ? UpdatedAtPosition.START
                : cursors.decode(cursor, UpdatedAtPosition.class);
        requireGoal(ownerId, goalId);
        List<WorkDraft> rows = drafts.findPageAfter(ownerId, goalId, after.updatedAt(), after.id(),
                Limit.of(limit + 1));
        return PageResponse.of(rows, limit, mapper::toDraftResponse,
                draft -> cursors.encode(new UpdatedAtPosition(draft.getUpdatedAt(), draft.getId())));
    }

    @Override
    public DraftResponse save(UUID ownerId, UUID goalId, SaveDraftRequest request) {
        requireGoal(ownerId, goalId);
        requireAction(ownerId, goalId, request);
        workspaces.lockOrCreate(goalId, ownerId);
        WorkDraft draft = (request.kind() == DraftKind.REVIEW
                ? drafts.findReview(goalId)
                : drafts.findResult(request.actionId()))
                .orElseGet(() -> new WorkDraft(ownerId, goalId, request.kind()));
        draft.write(request.actionId(), request.text());
        return mapper.toDraftResponse(drafts.saveAndFlush(draft));
    }

    @Override
    public void discard(UUID ownerId, UUID draftId) {
        if (drafts.discard(draftId, ownerId) == 0) {
            throw new NotFoundException();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DraftResponse> findLatest(UUID ownerId, UUID goalId) {
        return drafts.findPageAfter(ownerId, goalId, UpdatedAtPosition.START.updatedAt(),
                UpdatedAtPosition.START.id(), Limit.of(1)).stream().findFirst().map(mapper::toDraftResponse);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void reviewSaved(UUID goalId) {
        drafts.deleteReview(goalId);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void resultSaved(UUID actionId) {
        drafts.deleteResult(actionId);
    }

    private void requireGoal(UUID ownerId, UUID goalId) {
        if (!goals.existsByIdAndOwnerId(goalId, ownerId)) {
            throw new NotFoundException();
        }
    }

    private void requireAction(UUID ownerId, UUID goalId, SaveDraftRequest request) {
        if (request.actionId() == null) {
            if (request.kind() == DraftKind.RESULT) {
                throw invalidAction("is required for a result");
            }
            return;
        }
        Action action = actions.findByIdAndOwnerId(request.actionId(), ownerId).orElseThrow(NotFoundException::new);
        if (!action.getGoalId().equals(goalId)) {
            throw invalidAction("must be a step of this goal");
        }
    }

    private InvalidInputException invalidAction(String detail) {
        return new InvalidInputException(ErrorCode.INVALID_INPUT, new FieldProblem("#/actionId", detail));
    }
}
