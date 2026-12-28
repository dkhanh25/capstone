package com.eterate.common.dto;

import java.util.List;

import com.eterate.common.enums.TaskKind;

public record RunInput(TaskKind taskKind, List<CriterionTask> tasks, PlanTask plan) {

    public static RunInput of(TaskKind taskKind, List<CriterionTask> tasks) {
        return new RunInput(taskKind, tasks, null);
    }

    public static RunInput of(PlanTask plan) {
        return new RunInput(TaskKind.PLAN, List.of(), plan);
    }
}
