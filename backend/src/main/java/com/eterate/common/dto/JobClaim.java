package com.eterate.common.dto;

import java.time.Instant;
import java.util.UUID;

public record JobClaim(UUID jobId, UUID runId, int generation, Instant deadlineAt, UUID originCorrelationId) {
}
