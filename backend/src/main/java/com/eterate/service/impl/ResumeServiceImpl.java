package com.eterate.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.PlanStepRow;
import com.eterate.common.dto.StepPosition;
import com.eterate.common.dto.response.NextStepResponse;
import com.eterate.common.dto.response.ResumeResponse;
import com.eterate.common.entity.Goal;
import com.eterate.common.entity.GoalCriterion;
import com.eterate.common.entity.GoalReview;
import com.eterate.common.entity.GoalWorkspace;
import com.eterate.common.enums.ActionState;
import com.eterate.common.enums.GoalState;
import com.eterate.common.enums.NextChoice;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.ReviewMapper;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.GoalReviewRepository;
import com.eterate.repository.GoalWorkspaceRepository;
import com.eterate.repository.PlanRevisionRepository;
import com.eterate.service.DraftService;
import com.eterate.service.HistoryService;
import com.eterate.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ResumeServiceImpl implements ResumeService {

    private static final List<ActionState> OPEN_STATES = List.of(ActionState.IN_PROGRESS, ActionState.PLANNED,
            ActionState.PAUSED, ActionState.BLOCKED);

    private final GoalRepository goals;
    private final GoalWorkspaceRepository workspaces;
    private final PlanRevisionRepository plans;
    private final GoalReviewRepository reviews;
    private final DraftService drafts;
    private final HistoryService history;
    private final ReviewMapper mapper;

    @Override
    public ResumeResponse get(UUID ownerId, UUID goalId) {
        Goal goal = goals.findByIdAndOwnerId(goalId, ownerId).orElseThrow(NotFoundException::new);
        Optional<GoalWorkspace> workspace = workspaces.findByGoalIdAndOwnerId(goalId, ownerId);
        UUID planId = workspace.map(GoalWorkspace::getCurrentPlanId).orElse(null);
        PlanStepRow step = planId == null ? null : findOpenStep(ownerId, planId);
        GoalReview review = reviews.findLatest(goalId).orElse(null);
        return new ResumeResponse(goalId, goal.getCurrentRevision().getId(),
                goal.getCurrentRevision().getCriteria().stream().map(GoalCriterion::getCriterionVersionId).toList(),
                workspace.map(GoalWorkspace::getCurrentPriorityId).orElse(null), planId, mapper.toResumeAction(step),
                mapper.toResponse(review), drafts.findLatest(ownerId, goalId).orElse(null),
                nextStep(goal, planId, step, review), false);
    }

    private PlanStepRow findOpenStep(UUID ownerId, UUID planId) {
        return OPEN_STATES.stream()
                .flatMap(state -> plans.findStepsAfter(ownerId, planId, Set.of(state), StepPosition.START.position(),
                        Limit.of(1)).stream())
                .findFirst().orElse(null);
    }

    private NextStepResponse nextStep(Goal goal, UUID planId, PlanStepRow step, GoalReview review) {
        if (goal.getState() == GoalState.PAUSED) {
            return suggest(NextChoice.PAUSE, "Mục tiêu đang tạm dừng. Tiếp tục khi bạn sẵn sàng.");
        }
        if (goal.getState() == GoalState.CLOSED) {
            return suggest(NextChoice.PAUSE, "Mục tiêu đã đóng. Mở lại nếu bạn muốn làm tiếp.");
        }
        if (review != null && isNewestEvent(goal, review)) {
            return new NextStepResponse(review.getNextChoice(), Optional.ofNullable(review.getNextReason())
                    .orElse(review.getNextChoice().getDefaultReason()), review.getId());
        }
        if (planId == null) {
            return suggest(NextChoice.CLARIFY, "Chưa có bước nào. Thêm bước đầu tiên hoặc làm rõ mục tiêu.");
        }
        if (step == null) {
            return suggest(NextChoice.REVISE_PLAN, "Không còn bước nào đang mở. Thêm bước mới hoặc đánh giá lại.");
        }
        return switch (step.state()) {
            case BLOCKED -> suggest(NextChoice.CLARIFY, "Bước đang gặp trở ngại. Làm rõ hoặc sửa bước để đi tiếp.");
            case IN_PROGRESS -> suggest(NextChoice.KEEP_PLAN, "Tiếp tục bước đang làm.");
            default -> suggest(NextChoice.KEEP_PLAN, "Làm bước tiếp theo trong kế hoạch.");
        };
    }

    private boolean isNewestEvent(Goal goal, GoalReview review) {
        return history.findNewestEvent(goal.getOwnerId(), goal.getId()).filter(review.getId()::equals).isPresent();
    }

    private NextStepResponse suggest(NextChoice choice, String reason) {
        return new NextStepResponse(choice, reason, null);
    }
}
