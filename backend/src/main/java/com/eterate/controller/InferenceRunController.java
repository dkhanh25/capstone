package com.eterate.controller;

import java.net.URI;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.constants.ApiPaths;
import com.eterate.common.dto.request.CreateRunRequest;
import com.eterate.common.dto.response.RunAcceptedResponse;
import com.eterate.common.dto.response.RunStatusResponse;
import com.eterate.security.CurrentUser;
import com.eterate.service.InferenceRunService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1)
public class InferenceRunController {

    private static final String RUNS = "/inference-runs";

    private final InferenceRunService runs;

    @PostMapping("/goals/{id}" + RUNS)
    public ResponseEntity<RunAcceptedResponse> create(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody CreateRunRequest request) {
        RunAcceptedResponse accepted = runs.create(user.id(), id, key, request);
        return ResponseEntity.accepted()
                .location(URI.create(ApiPaths.V1 + RUNS + "/" + accepted.id()))
                .body(accepted);
    }

    @GetMapping(RUNS + "/{id}")
    public RunStatusResponse get(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id) {
        return runs.get(user.id(), id);
    }

    @PostMapping(RUNS + "/{id}/cancel")
    public RunStatusResponse cancel(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id) {
        return runs.cancel(user.id(), id);
    }
}
