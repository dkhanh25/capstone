package com.eterate.common.dto.response;

import java.util.UUID;

import com.eterate.common.enums.Currentness;

public record AssessmentRefResponse(UUID assessmentId, Currentness currentness) {
}
