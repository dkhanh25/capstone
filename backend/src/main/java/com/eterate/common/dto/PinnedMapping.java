package com.eterate.common.dto;

import java.util.UUID;

import com.eterate.common.entity.Association;

public record PinnedMapping(UUID decisionId, boolean rejected, Association association) {

    public boolean isReviewed() {
        return decisionId != null && !rejected;
    }

    public boolean covers(UUID criterionVersionId, String conditionRef, UUID evidenceRevisionId, int start, int end) {
        return association.getCriterionVersionId().equals(criterionVersionId)
                && association.getConditionRef().equals(conditionRef)
                && association.getEvidenceRevisionId().equals(evidenceRevisionId)
                && association.getStartOffset() < end && start < association.getEndOffset();
    }
}
