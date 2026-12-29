package com.eterate.config;

import com.eterate.common.constants.ApiPaths;
import com.eterate.common.enums.Role;
import com.eterate.security.BearerTokenFilter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties(AccountProperties.class)
public class SecurityConfig {

    private static final String CATALOG = ApiPaths.V1 + "/catalog/**";
    private static final String PUBLISHED_CRITERIA = ApiPaths.V1 + "/catalog/criteria";
    private static final String[] PUBLIC_POSTS = { ApiPaths.V1 + "/accounts", ApiPaths.V1 + "/sessions",
            ApiPaths.V1 + "/email-verifications", ApiPaths.V1 + "/email-verifications/*/confirm",
            ApiPaths.V1 + "/recoveries", ApiPaths.V1 + "/recoveries/*/confirm" };

    @Bean
    public SecurityFilterChain apiSecurity(HttpSecurity http, BearerTokenFilter bearerToken,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver errors) throws Exception {
        return http
                .authorizeHttpRequests(routes -> routes
                        .requestMatchers("/actuator/health/**").permitAll()
                        .requestMatchers(HttpMethod.POST, PUBLIC_POSTS).permitAll()
                        .requestMatchers(HttpMethod.GET, PUBLISHED_CRITERIA).authenticated()
                        .requestMatchers(CATALOG).hasAuthority(Role.OPERATOR.getValue())
                        .anyRequest().authenticated())
                .addFilterBefore(bearerToken, AuthorizationFilter.class)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint((request, response, ex) ->
                                errors.resolveException(request, response, null, ex))
                        .accessDeniedHandler((request, response, ex) ->
                                errors.resolveException(request, response, null, ex)))
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .build();
    }

    @Bean
    public FilterRegistrationBean<BearerTokenFilter> onlyInsideTheSecurityChain(BearerTokenFilter bearerToken) {
        FilterRegistrationBean<BearerTokenFilter> registration = new FilterRegistrationBean<>(bearerToken);
        registration.setEnabled(false);
        return registration;
    }
}
