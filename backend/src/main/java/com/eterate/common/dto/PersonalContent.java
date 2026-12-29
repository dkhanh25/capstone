package com.eterate.common.dto;

import java.util.List;

public record PersonalContent(String title, List<String> conditions, List<String> sources) {
}
