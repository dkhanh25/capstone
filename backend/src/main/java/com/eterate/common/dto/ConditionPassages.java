package com.eterate.common.dto;

import java.util.List;

public record ConditionPassages(String ref, List<PassageAnswer> passages) {
}
