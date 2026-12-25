package com.eterate.controller;

import com.eterate.common.constants.ApiPaths;
import com.eterate.common.dto.request.CreateSessionRequest;
import com.eterate.common.dto.response.AccessGrantResponse;
import com.eterate.common.dto.response.SessionResponse;
import com.eterate.security.CurrentUser;
import com.eterate.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1 + "/sessions")
public class SessionController {

    private final SessionService sessions;

    @PostMapping
    public AccessGrantResponse create(@Valid @RequestBody CreateSessionRequest request, HttpServletRequest http) {
        return sessions.create(request, http.getRemoteAddr());
    }

    @GetMapping("/current")
    public SessionResponse get(@AuthenticationPrincipal CurrentUser user) {
        return sessions.get(user.sessionId());
    }

    @DeleteMapping("/current")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@AuthenticationPrincipal CurrentUser user) {
        sessions.revoke(user.sessionId());
    }
}
