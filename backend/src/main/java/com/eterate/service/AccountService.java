package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.request.ConfirmVerificationRequest;
import com.eterate.common.dto.request.RegisterAccountRequest;

public interface AccountService {

    void register(RegisterAccountRequest request);

    void resendVerification(String email);

    void confirmVerification(String registrationId, ConfirmVerificationRequest request);

    void rename(UUID accountId, String displayName);
}
