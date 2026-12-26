package com.eterate.service;

import java.util.UUID;

public interface AccountLinkService {

    void sendVerification(String email, UUID registrationId, String token);

    void sendRecovery(String email, UUID recoveryId, String token);
}
