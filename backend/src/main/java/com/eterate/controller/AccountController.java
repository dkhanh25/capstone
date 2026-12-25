package com.eterate.controller;

import com.eterate.common.constants.ApiPaths;
import com.eterate.common.dto.request.ConfirmVerificationRequest;
import com.eterate.common.dto.request.RegisterAccountRequest;
import com.eterate.common.dto.request.RequestVerificationRequest;
import com.eterate.common.dto.request.UpdateAccountRequest;
import com.eterate.common.dto.response.RequestedResponse;
import com.eterate.common.dto.response.SessionResponse;
import com.eterate.security.CurrentUser;
import com.eterate.service.AccountService;
import com.eterate.service.SessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1)
public class AccountController {

    private final AccountService accounts;
    private final SessionService sessions;

    @PostMapping("/accounts")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public RequestedResponse register(@Valid @RequestBody RegisterAccountRequest request) {
        accounts.register(request);
        return RequestedResponse.REQUESTED;
    }

    @PatchMapping("/accounts/current")
    public SessionResponse update(@AuthenticationPrincipal CurrentUser user,
            @Valid @RequestBody UpdateAccountRequest request) {
        accounts.rename(user.id(), request.displayName());
        return sessions.get(user.sessionId());
    }

    @PostMapping("/email-verifications")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public RequestedResponse resendVerification(@Valid @RequestBody RequestVerificationRequest request) {
        accounts.resendVerification(request.email());
        return RequestedResponse.REQUESTED;
    }

    @PostMapping("/email-verifications/{id}/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmVerification(@PathVariable String id, @Valid @RequestBody ConfirmVerificationRequest request) {
        accounts.confirmVerification(id, request);
    }
}
