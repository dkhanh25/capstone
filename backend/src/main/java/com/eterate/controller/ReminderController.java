package com.eterate.controller;

import java.util.UUID;

import com.eterate.common.constants.ApiHeaders;
import com.eterate.common.constants.ApiPaths;
import com.eterate.common.constants.Paging;
import com.eterate.common.dto.ReminderSnapshot;
import com.eterate.common.dto.request.SaveReminderRequest;
import com.eterate.common.dto.response.DeliveryResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.dto.response.ReminderResponse;
import com.eterate.common.enums.ErrorCode;
import com.eterate.exception.InvalidBody;
import com.eterate.security.CurrentUser;
import com.eterate.service.ReminderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1)
public class ReminderController {

    private final ReminderService reminders;

    @GetMapping("/goals/{id}/reminder")
    public ResponseEntity<ReminderResponse> get(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id) {
        return ok(reminders.get(user.id(), id));
    }

    @PutMapping("/goals/{id}/reminder")
    @InvalidBody(ErrorCode.INVALID_SCHEDULE)
    public ResponseEntity<ReminderResponse> save(@AuthenticationPrincipal CurrentUser user, @PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) @Pattern(regexp = ApiHeaders.ENTITY_TAG_PATTERN) String ifMatch,
            @Valid @RequestBody SaveReminderRequest request) {
        return ok(reminders.save(user.id(), id, ifMatch, request));
    }

    @GetMapping("/reminders/{id}/deliveries")
    public PageResponse<DeliveryResponse> listDeliveries(@AuthenticationPrincipal CurrentUser user,
            @PathVariable UUID id,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return reminders.listDeliveries(user.id(), id, cursor, limit);
    }

    private ResponseEntity<ReminderResponse> ok(ReminderSnapshot snapshot) {
        return ResponseEntity.ok().eTag(snapshot.etag()).body(snapshot.reminder());
    }
}
