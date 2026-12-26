package com.eterate.service.impl;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import com.eterate.common.dto.request.ConfirmRecoveryRequest;
import com.eterate.common.entity.Account;
import com.eterate.common.entity.AccountRecovery;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.RateLimit;
import com.eterate.config.AccountProperties;
import com.eterate.exception.InvalidInputException;
import com.eterate.repository.AccessSessionRepository;
import com.eterate.repository.AccountRecoveryRepository;
import com.eterate.repository.AccountRepository;
import com.eterate.security.PasswordHasher;
import com.eterate.service.AccountLinkService;
import com.eterate.service.RateLimitService;
import com.eterate.service.RecoveryService;
import com.eterate.util.Ids;
import com.eterate.util.SecretTokens;
import com.eterate.util.Sha256;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class RecoveryServiceImpl implements RecoveryService {

    private final AccountRepository accounts;
    private final AccountRecoveryRepository recoveries;
    private final AccessSessionRepository sessions;
    private final RateLimitService limits;
    private final AccountLinkService links;
    private final PasswordHasher passwords;
    private final TransactionTemplate transactions;
    private final AccountProperties properties;
    private final Clock clock;

    @Override
    public void request(String email) {
        String normalized = email.toLowerCase(Locale.ROOT);
        limits.acquire(RateLimit.RECOVERY, normalized);
        transactions.executeWithoutResult(status -> accounts.findByEmail(normalized).ifPresent(this::sendLink));
    }

    @Override
    public void confirm(String recoveryId, ConfirmRecoveryRequest request) {
        UUID id = Ids.parse(recoveryId).orElseThrow(this::invalidChallenge);
        String tokenHash = Sha256.hex(request.token());
        UUID accountId = findAccountId(id, tokenHash);
        String passwordHash = passwords.hash(request.newPassword());
        transactions.executeWithoutResult(status -> {
            Account account = accounts.findForUpdate(accountId).orElseThrow(this::invalidChallenge);
            findAccountId(id, tokenHash);
            account.changePassword(passwordHash);
            recoveries.deleteAllFor(accountId);
            sessions.revokeAll(accountId);
        });
    }

    private void sendLink(Account account) {
        Instant now = clock.instant();
        recoveries.deleteExpired(account.getId(), now);
        String token = SecretTokens.generate();
        AccountRecovery recovery = recoveries.save(new AccountRecovery(account, Sha256.hex(token),
                now.plus(properties.linkLifetime())));
        links.sendRecovery(account.getEmail(), recovery.getId(), token);
    }

    private UUID findAccountId(UUID recoveryId, String tokenHash) {
        return recoveries.findAccountId(recoveryId, tokenHash, clock.instant()).orElseThrow(this::invalidChallenge);
    }

    private InvalidInputException invalidChallenge() {
        return new InvalidInputException(ErrorCode.INVALID_RECOVERY_CHALLENGE);
    }
}
