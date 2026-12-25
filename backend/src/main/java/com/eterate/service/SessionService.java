package com.eterate.service;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.dto.request.CreateSessionRequest;
import com.eterate.common.dto.response.AccessGrantResponse;
import com.eterate.common.dto.response.SessionResponse;
import com.eterate.security.CurrentUser;

public interface SessionService {

    AccessGrantResponse create(CreateSessionRequest request, String clientAddress);

    Optional<CurrentUser> authenticate(String accessToken);

    SessionResponse get(UUID sessionId);

    void revoke(UUID sessionId);
}
