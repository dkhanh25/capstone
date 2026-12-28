package com.eterate.common.dto;

import java.util.List;

public record PlanPrompt(PlanCriterionBrief criterion, GoalBrief goal, FocusBrief focus, List<String> passages,
        StepBrief currentStep, List<String> otherSteps, PreviousSuggestion previous, int minutes)
        implements ModelPrompt {
}
