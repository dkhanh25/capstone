package com.eterate.service;

import com.eterate.common.dto.request.ConfirmRecoveryRequest;

public interface RecoveryService {

    void request(String email);

    void confirm(String recoveryId, ConfirmRecoveryRequest request);
}
