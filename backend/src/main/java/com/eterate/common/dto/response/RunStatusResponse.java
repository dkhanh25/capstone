package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.RunReason;
import com.eterate.common.enums.RunState;
import com.eterate.common.enums.TaskKind;
import com.fasterxml.jackson.annotation.JsonInclude;

public record RunStatusResponse(UUID id, RunState state, RunReason reason, Instant deadlineAt,
        List<AssessmentRefResponse> resultRefs, @JsonInclude(JsonInclude.Include.NON_NULL) TaskKind taskKind) {
}
