package com.eterate.common.dto.response;

public record RequestedResponse(String state) {

    public static final RequestedResponse REQUESTED = new RequestedResponse("requested");
}
