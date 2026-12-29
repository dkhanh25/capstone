package com.eterate.controller;

import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.constants.ApiPaths;
import com.eterate.common.constants.Paging;
import com.eterate.common.dto.request.CreateReviewRequest;
import com.eterate.common.dto.response.HistoryEventResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.dto.response.ResumeResponse;
import com.eterate.common.dto.response.ReviewResponse;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.InvalidBody;
import com.eterate.security.CurrentUser;
import com.eterate.service.HistoryService;
import com.eterate.service.ResumeService;
import com.eterate.service.ReviewService;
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
@RequestMapping(ApiPaths.V1 + "/goals/{id}")
public class ReviewController {

    private final ReviewService reviews;
    private final HistoryService history;
    private final ResumeService resumes;

    @PostMapping("/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    @InvalidBody(ErrorCode.INVALID_REVIEW)
    public ReviewResponse create(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody CreateReviewRequest request) {
        return reviews.create(user.id(), id, key, request);
    }

    @GetMapping("/history")
    public PageResponse<HistoryEventResponse> listHistory(@AuthenticationPrincipal CurrentUser user,
            @PathVariable UUID id,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return history.list(user.id(), id, cursor, limit);
    }

    @GetMapping("/resume")
    public ResumeResponse resume(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id) {
        return resumes.get(user.id(), id);
    }
}
