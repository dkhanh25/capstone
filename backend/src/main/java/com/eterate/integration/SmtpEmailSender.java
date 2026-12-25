package com.eterate.integration;

import java.nio.charset.StandardCharsets;

import com.eterate.common.dto.EmailMessage;
import com.eterate.config.EmailProperties;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SmtpEmailSender implements EmailSender {

    private static final ClassPathResource LOGO = new ClassPathResource("email/logo.png");

    private final JavaMailSender mail;
    private final EmailProperties properties;

    @Override
    public void send(EmailMessage message) {
        MimeMessage mime = mail.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mime, true, StandardCharsets.UTF_8.name());
            helper.setFrom(properties.from());
            helper.setTo(message.to());
            helper.setSubject(message.subject());
            helper.setText(message.text(), message.html());
            helper.addInline("logo", LOGO, MediaType.IMAGE_PNG_VALUE);
        }
        catch (MessagingException ex) {
            throw new MailPreparationException(ex);
        }
        mail.send(mime);
    }
}
