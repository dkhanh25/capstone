package com.eterate.controller;

import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.constants.ApiPaths;
import com.eterate.common.constants.Paging;
import com.eterate.common.dto.request.CreatePersonalCriterionRequest;
import com.eterate.common.dto.request.CreatePersonalCriterionVersionRequest;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.dto.response.PersonalCriterionResponse;
import com.eterate.common.dto.response.PersonalCriterionVersionResponse;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.PersonalCriterionState;
import com.eterate.exception.InvalidBody;
import com.eterate.security.CurrentUser;
import com.eterate.service.PersonalCriterionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1 + "/personal-criteria")
public class PersonalCriterionController {

    private final PersonalCriterionService criteria;

    @GetMapping
    public PageResponse<PersonalCriterionResponse> list(@AuthenticationPrincipal CurrentUser user,
            @RequestParam(required = false) PersonalCriterionState state,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return criteria.list(user.id(), state, cursor, limit);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @InvalidBody(ErrorCode.INVALID_CRITERION)
    public PersonalCriterionVersionResponse create(@AuthenticationPrincipal CurrentUser user,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody CreatePersonalCriterionRequest request) {
        return criteria.create(user.id(), key, request);
    }

    @GetMapping("/{id}/versions")
    public PageResponse<PersonalCriterionVersionResponse> listVersions(@AuthenticationPrincipal CurrentUser user,
            @PathVariable UUID id,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return criteria.listVersions(user.id(), id, cursor, limit);
    }

    @PostMapping("/{id}/versions")
    @ResponseStatus(HttpStatus.CREATED)
    @InvalidBody(ErrorCode.INVALID_CRITERION)
    public PersonalCriterionVersionResponse addVersion(@AuthenticationPrincipal CurrentUser user,
            @PathVariable UUID id,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody CreatePersonalCriterionVersionRequest request) {
        return criteria.addVersion(user.id(), id, key, request);
    }

    @PostMapping("/{id}/archive")
    public PersonalCriterionResponse archive(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id) {
        return criteria.archive(user.id(), id);
    }
}
