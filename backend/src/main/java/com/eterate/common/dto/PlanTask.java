package com.eterate.common.dto;

import java.util.Map;

public record PlanTask(PlanPrompt prompt, Map<String, Integer> sourcePositions) {
}
