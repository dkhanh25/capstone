package com.eterate.controller;

import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.constants.ApiPaths;
import com.eterate.common.constants.Paging;
import com.eterate.common.dto.request.DecideMappingRequest;
import com.eterate.common.dto.response.MappingDecisionResponse;
import com.eterate.common.dto.response.MappingProposalsResponse;
import com.eterate.security.CurrentUser;
import com.eterate.service.MappingService;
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
@RequestMapping(ApiPaths.V1)
public class MappingController {

    private final MappingService mappings;

    @GetMapping("/inference-runs/{id}/mapping-proposals")
    public MappingProposalsResponse listProposals(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return mappings.listProposals(user.id(), id, cursor, limit);
    }

    @PostMapping("/mapping-proposals/{id}/decisions")
    @ResponseStatus(HttpStatus.CREATED)
    public MappingDecisionResponse decide(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody DecideMappingRequest request) {
        return mappings.decide(user.id(), id, key, request);
    }
}
