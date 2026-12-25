package com.eterate.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eterate.service.SessionService;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.HandlerExceptionResolver;

class BearerTokenFilterTests {

    private final SessionService sessions = mock(SessionService.class);
    private final HandlerExceptionResolver errors = mock(HandlerExceptionResolver.class);

    @Test
    void storageFailureStopsTheRequestAndIsRenderedAsAProblem() throws Exception {
        DataAccessResourceFailureException failure = new DataAccessResourceFailureException("down");
        when(sessions.authenticate(any())).thenThrow(failure);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + "a".repeat(43));
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        new BearerTokenFilter(sessions, errors).doFilter(request, response, chain);

        verify(errors).resolveException(same(request), same(response), any(), same(failure));
        assertThat(chain.getRequest()).isNull();
    }
}
