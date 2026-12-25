package com.eterate.integration;

import com.eterate.common.dto.EmailMessage;
import com.eterate.config.EmailConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailDispatcher {

    private final EmailSender sender;

    @Async(EmailConfig.EXECUTOR)
    @TransactionalEventListener
    public void dispatch(EmailMessage message) {
        try {
            sender.send(message);
        }
        catch (MailException ex) {
            log.warn("Email not sent: {}", ex.getClass().getSimpleName());
        }
    }
}
