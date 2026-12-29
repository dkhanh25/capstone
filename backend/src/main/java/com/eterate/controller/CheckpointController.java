package com.eterate.controller;

import java.time.OffsetDateTime;

import com.eterate.common.constants.ApiPaths;
import com.eterate.common.constants.Paging;
import com.eterate.common.dto.response.CheckpointResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.security.CurrentUser;
import com.eterate.service.ReminderService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1 + "/checkpoints")
public class CheckpointController {

    private final ReminderService reminders;

    @GetMapping
    public PageResponse<CheckpointResponse> list(@AuthenticationPrincipal CurrentUser user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = Paging.DEFAULT_LIMIT) @Min(1) @Max(Paging.MAX_LIMIT) int limit) {
        return reminders.listCheckpoints(user.id(), from, to, cursor, limit);
    }
}
