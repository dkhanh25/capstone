package com.eterate.integration;

import com.eterate.common.dto.EmailMessage;

public interface EmailSender {

    void send(EmailMessage message);
}
