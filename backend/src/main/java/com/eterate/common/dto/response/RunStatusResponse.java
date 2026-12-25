package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.RunReason;
import com.eterate.common.enums.RunState;

public record RunStatusResponse(UUID id, RunState state, RunReason reason, Instant deadlineAt,
        List<AssessmentRefResponse> resultRefs) {
}
