package com.eterate.controller;

import java.net.URI;
import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.constants.ApiPaths;
import com.eterate.common.constants.Paging;
import com.eterate.common.dto.GoalSnapshot;
import com.eterate.common.dto.request.CreateGoalRequest;
import com.eterate.common.dto.request.TransitionGoalRequest;
import com.eterate.common.dto.request.UpdateGoalRequest;
import com.eterate.common.dto.response.GoalResponse;
import com.eterate.common.dto.response.GoalSummaryResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.GoalState;
import com.eterate.exception.InvalidBody;
import com.eterate.security.CurrentUser;
import com.eterate.service.GoalService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(GoalController.PATH)
public class GoalController {

    static final String PATH = ApiPaths.V1 + "/goals";

    private final GoalService goals;

    @GetMapping
    public PageResponse<GoalSummaryResponse> list(@AuthenticationPrincipal CurrentUser user,
            @RequestParam(required = false) GoalState state,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return goals.list(user.id(), state, cursor, limit);
    }

    @PostMapping
    @InvalidBody(ErrorCode.INVALID_GOAL)
    public ResponseEntity<GoalResponse> create(@AuthenticationPrincipal CurrentUser user,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody CreateGoalRequest request) {
        GoalSnapshot created = goals.create(user.id(), key, request);
        return ResponseEntity.created(URI.create(PATH + "/" + created.goal().id()))
                .eTag(created.etag())
                .body(created.goal());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GoalResponse> get(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id) {
        return ok(goals.get(user.id(), id));
    }

    @PatchMapping("/{id}")
    @InvalidBody(ErrorCode.INVALID_GOAL)
    public ResponseEntity<GoalResponse> update(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch,
            @Valid @RequestBody UpdateGoalRequest request) {
        return ok(goals.update(user.id(), id, ifMatch, request));
    }

    @PostMapping("/{id}/transitions")
    @InvalidBody(ErrorCode.INVALID_GOAL)
    public ResponseEntity<GoalResponse> transition(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch,
            @Valid @RequestBody TransitionGoalRequest request) {
        return ok(goals.transition(user.id(), id, ifMatch, request.event()));
    }

    private ResponseEntity<GoalResponse> ok(GoalSnapshot snapshot) {
        return ResponseEntity.ok().eTag(snapshot.etag()).body(snapshot.goal());
    }
}
