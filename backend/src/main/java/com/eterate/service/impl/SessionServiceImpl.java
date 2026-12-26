package com.eterate.service.impl;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.dto.request.CreateSessionRequest;
import com.eterate.common.dto.response.AccessGrantResponse;
import com.eterate.common.dto.response.SessionResponse;
import com.eterate.common.entity.AccessSession;
import com.eterate.common.entity.Account;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.RateLimit;
import com.eterate.config.AccountProperties;
import com.eterate.exception.UnauthorizedException;
import com.eterate.mapper.SessionMapper;
import com.eterate.repository.AccessSessionRepository;
import com.eterate.repository.AccountRepository;
import com.eterate.security.CurrentUser;
import com.eterate.security.PasswordHasher;
import com.eterate.service.RateLimitService;
import com.eterate.service.SessionService;
import com.eterate.util.SecretTokens;
import com.eterate.util.Sha256;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {

    private static final String TOKEN_TYPE = "Bearer";

    private final AccessSessionRepository sessions;
    private final AccountRepository accounts;
    private final RateLimitService limits;
    private final PasswordHasher passwords;
    private final SessionMapper mapper;
    private final TransactionTemplate transactions;
    private final AccountProperties properties;
    private final Clock clock;

    @Override
    public AccessGrantResponse create(CreateSessionRequest request, String clientAddress) {
        String email = request.email().toLowerCase(Locale.ROOT);
        String attemptedBy = email + " " + clientAddress;
        limits.acquire(RateLimit.LOGIN, attemptedBy);
        Optional<Account> account = accounts.findByEmail(email);
        String passwordHash = account.map(Account::getPasswordHash).orElse(null);
        if (!passwords.matches(request.password(), passwordHash)) {
            throw invalidCredentials();
        }
        limits.clear(RateLimit.LOGIN, attemptedBy);
        return transactions.execute(status -> open(account.orElseThrow()));
    }

    @Override
    @Transactional
    public Optional<CurrentUser> authenticate(String accessToken) {
        String tokenHash = Sha256.hex(accessToken);
        Instant now = now();
        if (sessions.extend(tokenHash, now, now.plus(properties.idleTimeout())) == 0) {
            return Optional.empty();
        }
        return sessions.findByTokenHash(tokenHash).map(session -> new CurrentUser(session.getAccount().getId(),
                session.getId(), session.getAccount().getRoles()));
    }

    @Override
    @Transactional(readOnly = true)
    public SessionResponse get(UUID sessionId) {
        return sessions.findWithAccount(sessionId).map(mapper::toResponse)
                .orElseThrow(() -> new UnauthorizedException(ErrorCode.AUTHENTICATION_REQUIRED));
    }

    @Override
    @Transactional
    public void revoke(UUID sessionId) {
        sessions.revoke(sessionId);
    }

    private AccessGrantResponse open(Account verified) {
        Account account = accounts.findForUpdate(verified.getId())
                .filter(current -> current.getPasswordHash().equals(verified.getPasswordHash()))
                .orElseThrow(this::invalidCredentials);
        Instant now = now();
        sessions.deleteExpired(account.getId(), now);
        String accessToken = SecretTokens.generate();
        AccessSession session = sessions.save(new AccessSession(account, Sha256.hex(accessToken),
                now.plus(properties.idleTimeout()), now.plus(properties.absoluteTimeout())));
        return new AccessGrantResponse(accessToken, TOKEN_TYPE, mapper.toResponse(session));
    }

    private UnauthorizedException invalidCredentials() {
        return new UnauthorizedException(ErrorCode.INVALID_CREDENTIALS);
    }

    private Instant now() {
        return clock.instant().truncatedTo(ChronoUnit.MICROS);
    }
}
