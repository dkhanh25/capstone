package com.eterate.common.dto.response;

import java.util.UUID;

import com.eterate.common.enums.NextChoice;

public record NextStepResponse(NextChoice choice, String reason, UUID basisReviewId) {
}
