package com.eterate.controller;

import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.constants.ApiPaths;
import com.eterate.common.constants.Paging;
import com.eterate.common.dto.CatalogVersionSnapshot;
import com.eterate.common.dto.request.CreateCriterionRequest;
import com.eterate.common.dto.request.CreateCriterionVersionRequest;
import com.eterate.common.dto.request.PublishCriterionRequest;
import com.eterate.common.dto.request.ReviewCriterionRequest;
import com.eterate.common.dto.request.UpdateCriterionDraftRequest;
import com.eterate.common.dto.response.CatalogVersionResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.enums.CriterionStatus;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.InvalidBody;
import com.eterate.security.CurrentUser;
import com.eterate.service.CatalogAuthoringService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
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
@RequestMapping(ApiPaths.V1 + "/catalog")
public class CatalogAuthoringController {

    private final CatalogAuthoringService catalog;

    @PostMapping("/criteria")
    @InvalidBody(ErrorCode.INVALID_CRITERION)
    public ResponseEntity<CatalogVersionResponse> create(@AuthenticationPrincipal CurrentUser user,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody CreateCriterionRequest request) {
        return created(catalog.create(user.id(), key, request));
    }

    @PostMapping("/criteria/{id}/versions")
    @InvalidBody(ErrorCode.INVALID_CRITERION)
    public ResponseEntity<CatalogVersionResponse> addVersion(@AuthenticationPrincipal CurrentUser user,
            @PathVariable UUID id,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody CreateCriterionVersionRequest request) {
        return created(catalog.addVersion(user.id(), id, key, request));
    }

    @GetMapping("/versions")
    public PageResponse<CatalogVersionResponse> list(
            @RequestParam(required = false) CriterionStatus status,
            @RequestParam(required = false) UUID criterionId,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return catalog.list(status, criterionId, cursor, limit);
    }

    @GetMapping("/versions/{id}")
    public ResponseEntity<CatalogVersionResponse> get(@PathVariable UUID id) {
        return ok(catalog.get(id));
    }

    @PatchMapping("/versions/{id}")
    @InvalidBody(ErrorCode.INVALID_CRITERION)
    public ResponseEntity<CatalogVersionResponse> update(@PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch,
            @Valid @RequestBody UpdateCriterionDraftRequest request) {
        return ok(catalog.update(id, ifMatch, request.content()));
    }

    @PostMapping("/versions/{id}/reviews")
    @InvalidBody(ErrorCode.INVALID_CRITERION)
    public ResponseEntity<CatalogVersionResponse> review(@AuthenticationPrincipal CurrentUser user,
            @PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody ReviewCriterionRequest request) {
        return created(catalog.review(user.id(), id, ifMatch, key, request));
    }

    @PostMapping("/versions/{id}/publish")
    @InvalidBody(ErrorCode.INVALID_CRITERION)
    public ResponseEntity<CatalogVersionResponse> publish(@PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch,
            @Valid @RequestBody PublishCriterionRequest request) {
        return ok(catalog.publish(id, ifMatch, request.reviewId()));
    }

    @PostMapping("/versions/{id}/retire")
    public ResponseEntity<CatalogVersionResponse> retire(@PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch) {
        return ok(catalog.retire(id, ifMatch));
    }

    private ResponseEntity<CatalogVersionResponse> created(CatalogVersionSnapshot snapshot) {
        return ResponseEntity.status(HttpStatus.CREATED).eTag(snapshot.etag()).body(snapshot.version());
    }

    private ResponseEntity<CatalogVersionResponse> ok(CatalogVersionSnapshot snapshot) {
        return ResponseEntity.ok().eTag(snapshot.etag()).body(snapshot.version());
    }
}
