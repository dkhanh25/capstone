package com.eterate.controller;

import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.constants.ApiPaths;
import com.eterate.common.constants.Paging;
import com.eterate.common.dto.request.AppendStepRequest;
import com.eterate.common.dto.request.ReorderActionsRequest;
import com.eterate.common.dto.request.SavePlanStepRequest;
import com.eterate.common.dto.response.ActionListResponse;
import com.eterate.common.dto.response.PlanOrderResponse;
import com.eterate.common.dto.response.StepAppendedResponse;
import com.eterate.common.enums.ActionState;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.InvalidBody;
import com.eterate.security.CurrentUser;
import com.eterate.service.PlanService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1 + "/goals/{id}")
public class PlanController {

    private final PlanService plans;

    @GetMapping("/actions")
    public ActionListResponse listSteps(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestParam(required = false) ActionState state,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return plans.listSteps(user.id(), id, state, cursor, limit);
    }

    @PostMapping("/actions")
    @ResponseStatus(HttpStatus.CREATED)
    @InvalidBody(ErrorCode.INVALID_PLAN_STEP)
    public StepAppendedResponse appendManualStep(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody AppendStepRequest request) {
        return plans.appendManualStep(user.id(), id, key, request);
    }

    @PutMapping("/actions/order")
    @InvalidBody(ErrorCode.INVALID_PLAN_STEP)
    public PlanOrderResponse reorder(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @Valid @RequestBody ReorderActionsRequest request) {
        return plans.reorder(user.id(), id, request);
    }

    @PostMapping("/plan-revisions")
    @ResponseStatus(HttpStatus.CREATED)
    @InvalidBody(ErrorCode.INVALID_PLAN_STEP)
    public StepAppendedResponse saveStep(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody SavePlanStepRequest request) {
        return plans.saveStep(user.id(), id, key, request);
    }
}
