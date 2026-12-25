package com.eterate.service.impl;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.dto.EmailMessage;
import com.eterate.common.dto.request.ConfirmVerificationRequest;
import com.eterate.common.dto.request.RegisterAccountRequest;
import com.eterate.common.entity.Account;
import com.eterate.common.entity.AccountRegistration;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.RateLimit;
import com.eterate.config.AccountProperties;
import com.eterate.exception.InvalidInputException;
import com.eterate.exception.NotFoundException;
import com.eterate.repository.AccountRegistrationRepository;
import com.eterate.repository.AccountRepository;
import com.eterate.security.PasswordHasher;
import com.eterate.service.AccountService;
import com.eterate.service.RateLimitService;
import com.eterate.util.EmailTemplate;
import com.eterate.util.SecretTokens;
import com.eterate.util.Sha256;
import com.eterate.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private static final String VERIFICATION_SUBJECT = "Xác minh địa chỉ email cho tài khoản Eterate";
    private static final EmailTemplate VERIFICATION = new EmailTemplate("verify-email");

    private final AccountRepository accounts;
    private final AccountRegistrationRepository registrations;
    private final RateLimitService limits;
    private final PasswordHasher passwords;
    private final ApplicationEventPublisher events;
    private final TransactionTemplate transactions;
    private final AccountProperties properties;
    private final Clock clock;

    @Override
    public void register(RegisterAccountRequest request) {
        String email = normalize(request.email());
        limits.acquire(RateLimit.REGISTRATION, email);
        String passwordHash = passwords.hash(request.password());
        transactions.executeWithoutResult(status -> {
            if (!accounts.existsByEmail(email)) {
                saveRegistration(email, Texts.strip(request.displayName()), passwordHash);
            }
        });
    }

    @Override
    public void resendVerification(String email) {
        String normalized = normalize(email);
        limits.acquire(RateLimit.VERIFICATION_RESEND, normalized);
        transactions.executeWithoutResult(status ->
                registrations.findFirstByEmailOrderByCreatedAtDescIdDesc(normalized).ifPresent(this::replaceLink));
    }

    @Override
    public void confirmVerification(String registrationId, ConfirmVerificationRequest request) {
        String tokenHash = Sha256.hex(request.token());
        AccountRegistration registration = parseId(registrationId).flatMap(registrations::findById)
                .filter(candidate -> candidate.accepts(tokenHash, clock.instant()))
                .filter(candidate -> passwords.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(this::invalidChallenge);
        try {
            transactions.executeWithoutResult(status -> activate(registration.getId(), tokenHash));
        }
        catch (DataIntegrityViolationException ex) {
            throw invalidChallenge();
        }
    }

    @Override
    public void rename(UUID accountId, String displayName) {
        transactions.executeWithoutResult(status -> accounts.findById(accountId).orElseThrow(NotFoundException::new)
                .rename(Texts.strip(displayName)));
    }

    private void saveRegistration(String email, String displayName, String passwordHash) {
        Instant now = clock.instant();
        registrations.deleteExpired(email, now);
        String token = SecretTokens.generate();
        AccountRegistration registration = registrations.save(new AccountRegistration(email, displayName,
                passwordHash, Sha256.hex(token), now.plus(properties.linkLifetime())));
        sendLink(registration, token);
    }

    private void replaceLink(AccountRegistration registration) {
        String token = SecretTokens.generate();
        registration.replaceLink(Sha256.hex(token), clock.instant().plus(properties.linkLifetime()));
        sendLink(registration, token);
    }

    private void sendLink(AccountRegistration registration, String token) {
        String link = "%s/verify-email#id=%s&token=%s".formatted(properties.webUrl(), registration.getId(), token);
        Map<String, String> values = Map.of("subject", VERIFICATION_SUBJECT, "email", registration.getEmail(),
                "link", link, "minutes", String.valueOf(properties.linkLifetime().toMinutes()));
        events.publishEvent(new EmailMessage(registration.getEmail(), VERIFICATION_SUBJECT,
                VERIFICATION.text(values), VERIFICATION.html(values)));
    }

    private void activate(UUID registrationId, String tokenHash) {
        AccountRegistration registration = registrations.findForUpdate(registrationId)
                .filter(candidate -> candidate.accepts(tokenHash, clock.instant()))
                .orElseThrow(this::invalidChallenge);
        accounts.saveAndFlush(new Account(registration));
        registrations.deleteAllFor(registration.getEmail());
    }

    private Optional<UUID> parseId(String id) {
        try {
            return Optional.of(UUID.fromString(id));
        }
        catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    private String normalize(String email) {
        return email.toLowerCase(Locale.ROOT);
    }

    private InvalidInputException invalidChallenge() {
        return new InvalidInputException(ErrorCode.INVALID_VERIFICATION_CHALLENGE);
    }
}
