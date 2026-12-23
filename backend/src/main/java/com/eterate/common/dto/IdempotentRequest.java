package com.eterate.common.dto;

import java.util.UUID;

public record IdempotentRequest(UUID actorId, String operation, String idempotencyKey, Object content) {
}
