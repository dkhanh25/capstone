package com.eterate.common.dto;

import java.util.Map;
import java.util.UUID;

public record CriterionTask(UUID criterionVersionId, CriterionPrompt prompt, Map<String, CitableSegment> segments) {
}
