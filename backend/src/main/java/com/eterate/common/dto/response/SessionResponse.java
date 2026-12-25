package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.Role;

public record SessionResponse(UUID accountId, String displayName, List<Role> roles, Instant idleExpiresAt,
        Instant absoluteExpiresAt) {
}
