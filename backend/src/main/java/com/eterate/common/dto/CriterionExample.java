package com.eterate.common.dto;

import com.eterate.common.enums.ExampleKind;

public record CriterionExample(ExampleKind kind, String text) {
}
