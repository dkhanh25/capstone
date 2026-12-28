package com.eterate.common.dto;

import java.util.List;

public record MappingAnswer(List<ConditionPassages> conditions, String noMatchReason) {
}
