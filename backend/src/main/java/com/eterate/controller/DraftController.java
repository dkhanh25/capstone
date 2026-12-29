package com.eterate.controller;

import java.util.UUID;

import com.eterate.common.constants.ApiPaths;
import com.eterate.common.constants.Paging;
import com.eterate.common.dto.request.SaveDraftRequest;
import com.eterate.common.dto.response.DraftResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.security.CurrentUser;
import com.eterate.service.DraftService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1)
public class DraftController {

    private final DraftService drafts;

    @GetMapping("/goals/{id}/drafts")
    public PageResponse<DraftResponse> list(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return drafts.list(user.id(), id, cursor, limit);
    }

    @PutMapping("/goals/{id}/drafts")
    public DraftResponse save(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @Valid @RequestBody SaveDraftRequest request) {
        return drafts.save(user.id(), id, request);
    }

    @DeleteMapping("/drafts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void discard(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id) {
        drafts.discard(user.id(), id);
    }
}
