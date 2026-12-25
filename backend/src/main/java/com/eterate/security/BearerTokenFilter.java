package com.eterate.security;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.eterate.service.SessionService;
import com.eterate.util.SecretTokens;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Component
public class BearerTokenFilter extends OncePerRequestFilter {

    private static final Pattern CREDENTIALS = Pattern.compile("(?i:Bearer) (" + SecretTokens.PATTERN + ")");

    private final SessionService sessions;
    private final HandlerExceptionResolver errors;

    public BearerTokenFilter(SessionService sessions,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver errors) {
        this.sessions = sessions;
        this.errors = errors;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        try {
            readToken(request).flatMap(sessions::authenticate).ifPresent(this::signIn);
        }
        catch (RuntimeException ex) {
            errors.resolveException(request, response, null, ex);
            return;
        }
        chain.doFilter(request, response);
    }

    private Optional<String> readToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null) {
            return Optional.empty();
        }
        Matcher credentials = CREDENTIALS.matcher(header);
        return credentials.matches() ? Optional.of(credentials.group(1)) : Optional.empty();
    }

    private void signIn(CurrentUser user) {
        List<SimpleGrantedAuthority> authorities = user.roles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getValue())).toList();
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(user, null, authorities));
        SecurityContextHolder.setContext(context);
    }
}
