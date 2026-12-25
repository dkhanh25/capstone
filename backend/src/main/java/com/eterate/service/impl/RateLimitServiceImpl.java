package com.eterate.service.impl;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import com.eterate.common.entity.RateLimitHit;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.RateLimit;
import com.eterate.config.AccountProperties;
import com.eterate.exception.TooManyRequestsException;
import com.eterate.repository.RateLimitHitRepository;
import com.eterate.service.RateLimitService;
import com.eterate.util.Sha256;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RateLimitServiceImpl implements RateLimitService {

    private final RateLimitHitRepository hits;
    private final AccountProperties properties;
    private final Clock clock;

    @Override
    public void acquire(RateLimit limit, String subject) {
        String subjectHash = hash(limit, subject);
        hits.lock(subjectHash);
        Instant now = clock.instant();
        Instant windowStart = now.minus(properties.limitWindow());
        hits.deleteSomeUntil(windowStart);
        List<Instant> recent = hits.findTimesSince(subjectHash, windowStart);
        if (recent.size() >= properties.maxPerWindow(limit)) {
            throw new TooManyRequestsException(ErrorCode.RATE_LIMITED,
                    Duration.between(windowStart, recent.getFirst()));
        }
        hits.save(new RateLimitHit(subjectHash));
    }

    @Override
    public void clear(RateLimit limit, String subject) {
        hits.deleteAllFor(hash(limit, subject));
    }

    private String hash(RateLimit limit, String subject) {
        return Sha256.hex(limit + ":" + subject);
    }
}
