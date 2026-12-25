package com.eterate.common.dto.response;

public record AccessGrantResponse(String accessToken, String tokenType, SessionResponse session) {
}
