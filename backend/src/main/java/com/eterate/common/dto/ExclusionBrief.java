package com.eterate.common.dto;

import java.util.List;

public record ExclusionBrief(String condition, List<String> segments) {
}
