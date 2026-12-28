package com.eterate.common.dto;

import java.util.List;

public record CriterionPrompt(CriterionBrief criterion, GoalBrief goal, List<EvidenceBrief> evidence,
        List<ExclusionBrief> exclusions) implements ModelPrompt {
}
