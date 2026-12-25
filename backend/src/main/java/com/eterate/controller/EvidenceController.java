package com.eterate.controller;

import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.constants.ApiPaths;
import com.eterate.common.constants.Paging;
import com.eterate.common.dto.request.CreateEvidenceRequest;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.dto.response.EvidenceRevisionListResponse;
import com.eterate.common.dto.response.EvidenceSummaryResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.enums.ErrorCode;
import com.eterate.common.enums.SourceKind;
import com.eterate.exception.InvalidFields;
import com.eterate.security.CurrentUser;
import com.eterate.service.EvidenceService;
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
@RequestMapping(ApiPaths.V1)
@InvalidFields(value = { "sourceRef", "referenceUrl", "observedAt" }, code = ErrorCode.INVALID_PROVENANCE)
public class EvidenceController {

    private final EvidenceService evidence;

    @GetMapping("/goals/{id}/evidence")
    public PageResponse<EvidenceSummaryResponse> list(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestParam(required = false) SourceKind sourceKind,
            @RequestParam(required = false) Boolean inUse,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return evidence.list(user.id(), id, sourceKind, inUse, cursor, limit);
    }

    @PostMapping("/goals/{id}/evidence")
    public ResponseEntity<EvidenceResponse> create(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestHeader(ApiHeaders.IDEMPOTENCY_KEY) @Pattern(regexp = ApiHeaders.IDEMPOTENCY_KEY_PATTERN) String key,
            @Valid @RequestBody CreateEvidenceRequest request) {
        return withTag(HttpStatus.CREATED, evidence.create(user.id(), id, key, request));
    }

    @PatchMapping("/evidence/{id}")
    public ResponseEntity<EvidenceResponse> update(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch,
            @Valid @RequestBody UpdateEvidenceRequest request) {
        return withTag(HttpStatus.OK, evidence.update(user.id(), id, ifMatch, request));
    }

    @GetMapping("/evidence/{id}/revisions")
    public EvidenceRevisionListResponse listRevisions(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return evidence.listRevisions(user.id(), id, cursor, limit);
    }

    private ResponseEntity<EvidenceResponse> withTag(HttpStatus status, EvidenceResponse response) {
        return ResponseEntity.status(status).eTag(response.etag()).body(response);
    }
}
