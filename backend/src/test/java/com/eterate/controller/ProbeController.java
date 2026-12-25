package com.eterate.controller;

import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.InvalidBody;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/probe")
class ProbeController {

    record Item(@NotBlank String name) {
    }

    record Body(@NotBlank String title, @JsonProperty(required = true) String expectedId, List<@Valid Item> items) {
    }

    record Reference(@NotNull UUID id) {
    }

    record Amount(Integer amount) {
    }

    @PostMapping("/amount")
    Amount amount(@RequestBody Amount amount) {
        return amount;
    }

    @PostMapping("/reference")
    Reference reference(@Valid @RequestBody Reference reference) {
        return reference;
    }

    @PostMapping("/body")
    Body body(@Valid @RequestBody Body body) {
        return body;
    }

    @PostMapping("/header-and-body")
    @InvalidBody(ErrorCode.RESOURCE_NOT_FOUND)
    Body headerAndBody(@RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody Body body) {
        return body;
    }

    @GetMapping("/items/{id}")
    UUID item(@PathVariable UUID id, @RequestParam(defaultValue = "20") int limit) {
        return id;
    }

    @GetMapping("/operator")
    @PreAuthorize("hasAuthority('catalog_operator')")
    String operator() {
        return "ok";
    }

    @GetMapping("/unavailable")
    void unavailable() {
        throw new DataAccessResourceFailureException("private detail");
    }

    @GetMapping("/unexpected")
    void unexpected() {
        throw new IllegalStateException("private detail");
    }
}
