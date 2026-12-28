package com.eterate.controller;

import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.constants.ApiPaths;
import com.eterate.common.dto.ActionResultSnapshot;
import com.eterate.common.dto.request.RecordResultRequest;
import com.eterate.common.dto.request.SplitActionRequest;
import com.eterate.common.dto.request.TransitionActionRequest;
import com.eterate.common.dto.request.UpdateActionRequest;
import com.eterate.common.dto.response.ActionChangedResponse;
import com.eterate.common.dto.response.ActionResultResponse;
import com.eterate.common.dto.response.ActionSplitResponse;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.InvalidBody;
import com.eterate.security.CurrentUser;
import com.eterate.service.ActionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1 + "/actions/{id}")
public class ActionController {

    private final ActionService actions;

    @PatchMapping
    @InvalidBody(ErrorCode.INVALID_PLAN_STEP)
    public ResponseEntity<ActionChangedResponse> update(@AuthenticationPrincipal CurrentUser user,
            @PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch,
            @Valid @RequestBody UpdateActionRequest request) {
        return ok(actions.update(user.id(), id, ifMatch, request));
    }

    @PostMapping("/split")
    @InvalidBody(ErrorCode.INVALID_PLAN_STEP)
    public ResponseEntity<ActionSplitResponse> split(@AuthenticationPrincipal CurrentUser user,
            @PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch,
            @Valid @RequestBody SplitActionRequest request) {
        ActionSplitResponse split = actions.split(user.id(), id, ifMatch, request);
        return ResponseEntity.ok().eTag(split.first().etag()).body(split);
    }

    @PostMapping("/transitions")
    public ResponseEntity<ActionChangedResponse> transition(@AuthenticationPrincipal CurrentUser user,
            @PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch,
            @Valid @RequestBody TransitionActionRequest request) {
        return ok(actions.transition(user.id(), id, ifMatch, request));
    }

    @PostMapping("/results")
    public ResponseEntity<ActionResultResponse> recordResult(@AuthenticationPrincipal CurrentUser user,
            @PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody RecordResultRequest request) {
        ActionResultSnapshot saved = actions.recordResult(user.id(), id, ifMatch, key, request);
        return ResponseEntity.status(HttpStatus.CREATED).eTag(saved.etag()).body(saved.result());
    }

    private ResponseEntity<ActionChangedResponse> ok(ActionChangedResponse response) {
        return ResponseEntity.ok().eTag(response.action().etag()).body(response);
    }
}
