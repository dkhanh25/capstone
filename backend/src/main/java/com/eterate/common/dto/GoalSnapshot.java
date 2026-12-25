package com.eterate.common.dto;

import com.eterate.common.dto.response.GoalResponse;

public record GoalSnapshot(String etag, GoalResponse goal) {
}
