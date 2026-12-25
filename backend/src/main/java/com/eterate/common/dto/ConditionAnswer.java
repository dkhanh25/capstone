package com.eterate.common.dto;

import java.util.List;

import com.eterate.common.enums.Finding;

public record ConditionAnswer(String ref, Finding finding, List<String> segmentRefs, String reason) {
}
