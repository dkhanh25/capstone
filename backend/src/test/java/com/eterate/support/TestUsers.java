package com.eterate.support;

import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.Role;
import com.eterate.security.CurrentUser;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

public final class TestUsers {

    private TestUsers() {
    }

    public static RequestPostProcessor signedInAs(UUID accountId, String... authorities) {
        return SecurityMockMvcRequestPostProcessors.authentication(
                new TestingAuthenticationToken(new CurrentUser(accountId, UUID.randomUUID(), List.of(Role.LEARNER)), null, authorities));
    }
}
