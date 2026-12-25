package com.eterate.service;

import com.eterate.common.enums.RateLimit;

public interface RateLimitService {

    void acquire(RateLimit limit, String subject);

    void clear(RateLimit limit, String subject);
}
