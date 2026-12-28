package com.eterate.common.dto;

import java.util.List;

import com.eterate.common.enums.TaskKind;

public record RunInput(TaskKind taskKind, List<CriterionTask> tasks) {
}
