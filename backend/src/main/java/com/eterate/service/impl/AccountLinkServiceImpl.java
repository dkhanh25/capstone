package com.eterate.service.impl;

import java.util.Map;
import java.util.UUID;

import com.eterate.common.dto.EmailMessage;
import com.eterate.config.AccountProperties;
import com.eterate.service.AccountLinkService;
import com.eterate.util.EmailTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountLinkServiceImpl implements AccountLinkService {

    private static final String VERIFICATION_SUBJECT = "Xác minh địa chỉ email cho tài khoản Eterate";
    private static final EmailTemplate VERIFICATION = new EmailTemplate("verify-email");
    private static final String RECOVERY_SUBJECT = "Đặt lại mật khẩu cho tài khoản Eterate";
    private static final EmailTemplate RECOVERY = new EmailTemplate("reset-password");

    private final ApplicationEventPublisher events;
    private final AccountProperties properties;

    @Override
    public void sendVerification(String email, UUID registrationId, String token) {
        send(email, VERIFICATION_SUBJECT, VERIFICATION, link("verify-email", registrationId, token));
    }

    @Override
    public void sendRecovery(String email, UUID recoveryId, String token) {
        send(email, RECOVERY_SUBJECT, RECOVERY, link("reset-password", recoveryId, token));
    }

    private String link(String page, UUID id, String token) {
        return "%s/%s#id=%s&token=%s".formatted(properties.webUrl(), page, id, token);
    }

    private void send(String email, String subject, EmailTemplate template, String link) {
        Map<String, String> values = Map.of("subject", subject, "email", email, "link", link,
                "minutes", String.valueOf(properties.linkLifetime().toMinutes()));
        events.publishEvent(new EmailMessage(email, subject, template.text(values), template.html(values)));
    }
}
