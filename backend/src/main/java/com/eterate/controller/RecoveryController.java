package com.eterate.controller;

import com.eterate.common.constants.ApiPaths;
import com.eterate.common.dto.request.ConfirmRecoveryRequest;
import com.eterate.common.dto.request.RequestRecoveryRequest;
import com.eterate.common.dto.response.RequestedResponse;
import com.eterate.service.RecoveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiPaths.V1 + "/recoveries")
public class RecoveryController {

    private final RecoveryService recoveries;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public RequestedResponse request(@Valid @RequestBody RequestRecoveryRequest request) {
        recoveries.request(request.email());
        return RequestedResponse.REQUESTED;
    }

    @PostMapping("/{id}/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirm(@PathVariable String id, @Valid @RequestBody ConfirmRecoveryRequest request) {
        recoveries.confirm(id, request);
    }
}
