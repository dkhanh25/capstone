package com.eterate.common.dto;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.entity.ActionResult;
import com.eterate.common.entity.PrioritySelection;
import com.eterate.common.enums.ActionState;

public record PlanStepRow(UUID id, long version, UUID revisionId, int revisionNo, int position, ActionState state,
        String stateReason, String task, String expectedOutput, String completionCondition,
        Integer estimatedMinutes, PrioritySelection sourcePriority, ActionResult latestResult, Instant updatedAt) {
}
