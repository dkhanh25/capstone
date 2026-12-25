package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.RunState;

public record RunAcceptedResponse(UUID id, RunState state, RunScopeResponse acceptedScope, Instant deadlineAt) {
}
