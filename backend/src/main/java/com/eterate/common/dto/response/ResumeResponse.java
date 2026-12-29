package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

public record ResumeResponse(UUID goalId, UUID goalRevisionId, List<UUID> criterionVersionIds, UUID priorityId,
        UUID planRevisionId, ResumeActionResponse action, ReviewResponse latestReview, DraftResponse draft,
        NextStepResponse nextStep, boolean hasRedactions) {
}
