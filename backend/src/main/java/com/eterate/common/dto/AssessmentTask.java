package com.eterate.common.dto;

import java.util.Map;
import java.util.UUID;

public record AssessmentTask(UUID criterionVersionId, AssessmentPrompt prompt, Map<String, CitableSegment> segments) {
}
