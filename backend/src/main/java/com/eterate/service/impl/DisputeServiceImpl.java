package com.eterate.service.impl;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

import com.eterate.common.dto.IdempotentRequest;
import com.eterate.common.dto.request.CreateDisputeRequest;
import com.eterate.common.dto.response.DisputeRecordedResponse;
import com.eterate.common.dto.response.ReviewDestinationResponse;
import com.eterate.common.entity.Assessment;
import com.eterate.common.entity.AssessmentDispute;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.RunCriterion;
import com.eterate.common.entity.RunEvidence;
import com.eterate.common.entity.RunMapping;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.ReviewTarget;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.repository.AssessmentDisputeRepository;
import com.eterate.repository.AssessmentRepository;
import com.eterate.service.DisputeService;
import com.eterate.service.IdempotencyService;
import com.eterate.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DisputeServiceImpl implements DisputeService {

    private final AssessmentDisputeRepository disputes;
    private final AssessmentRepository assessments;
    private final IdempotencyService idempotency;

    @Override
    @Transactional
    public DisputeRecordedResponse create(UUID ownerId, UUID assessmentId, String idempotencyKey,
            CreateDisputeRequest request) {
        Assessment assessment = assessments.findByIdAndOwnerId(assessmentId, ownerId)
                .orElseThrow(NotFoundException::new);
        CreateDisputeRequest content = new CreateDisputeRequest(Texts.strip(request.reason()),
                request.reviewTarget());
        IdempotentRequest submission = new IdempotentRequest(ownerId, "recordAssessmentDispute", idempotencyKey,
                List.of(assessmentId, content));
        return idempotency.execute(submission, DisputeRecordedResponse.class, () -> save(assessment, content));
    }

    private DisputeRecordedResponse save(Assessment assessment, CreateDisputeRequest content) {
        if (content.reviewTarget() == ReviewTarget.MAPPING && assessment.getRun().getMappings().isEmpty()) {
            throw new InvalidInputException(ErrorCode.MAPPING_REVIEW_UNAVAILABLE);
        }
        AssessmentDispute dispute = disputes.save(
                new AssessmentDispute(assessment, content.reason(), content.reviewTarget()));
        return new DisputeRecordedResponse(dispute.getId(), assessment.getId(), dispute.getReason(),
                dispute.getCreatedAt(), destinationOf(assessment, dispute.getReviewTarget()));
    }

    private ReviewDestinationResponse destinationOf(Assessment assessment, ReviewTarget target) {
        InferenceRun run = assessment.getRun();
        return new ReviewDestinationResponse(target, assessment.getGoalId(), run.getGoalRevisionId(),
                run.getCriteria().stream().map(RunCriterion::getCriterionVersionId).sorted().toList(),
                run.getEvidence().stream().map(RunEvidence::getEvidenceRevisionId).sorted().toList(),
                target == ReviewTarget.MAPPING ? idsOf(run, RunMapping::getProposalId) : List.of(),
                target == ReviewTarget.MAPPING ? idsOf(run, RunMapping::getDecisionId) : List.of());
    }

    private List<UUID> idsOf(InferenceRun run, Function<RunMapping, UUID> id) {
        return run.getMappings().stream().map(id).filter(Objects::nonNull).sorted().toList();
    }
}
