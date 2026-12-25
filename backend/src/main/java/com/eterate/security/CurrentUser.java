package com.eterate.security;

import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.Role;

public record CurrentUser(UUID id, UUID sessionId, List<Role> roles) {
}
