package com.eterate.common.dto;

import java.util.List;

public record AssessmentPrompt(CriterionBrief criterion, GoalBrief goal, List<EvidenceBrief> evidence) {
}
