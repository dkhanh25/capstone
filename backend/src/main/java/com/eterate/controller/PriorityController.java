package com.eterate.controller;

import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.constants.ApiPaths;
import com.eterate.common.dto.request.SavePriorityOrderRequest;
import com.eterate.common.dto.request.SelectPriorityRequest;
import com.eterate.common.dto.response.AssessmentGapsResponse;
import com.eterate.common.dto.response.PriorityOrderResponse;
import com.eterate.common.dto.response.PrioritySelectedResponse;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.InvalidBody;
import com.eterate.security.CurrentUser;
import com.eterate.service.PriorityService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1)
public class PriorityController {

    private final PriorityService priorities;

    @GetMapping("/assessments/{id}/gaps")
    public AssessmentGapsResponse listGaps(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id) {
        return priorities.listGaps(user.id(), id);
    }

    @PostMapping("/goals/{id}/priorities")
    @ResponseStatus(HttpStatus.CREATED)
    @InvalidBody(ErrorCode.INVALID_PRIORITY)
    public PrioritySelectedResponse select(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody SelectPriorityRequest request) {
        return priorities.select(user.id(), id, key, request);
    }

    @GetMapping("/goals/{id}/priorities")
    public PriorityOrderResponse getOrder(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id) {
        return priorities.getOrder(user.id(), id);
    }

    @PutMapping("/goals/{id}/priorities")
    @InvalidBody(ErrorCode.INVALID_PRIORITY)
    public PriorityOrderResponse saveOrder(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @Valid @RequestBody SavePriorityOrderRequest request) {
        return priorities.saveOrder(user.id(), id, request);
    }
}
