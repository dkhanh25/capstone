package com.eterate.common.enums;

import java.util.Locale;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "Invalid request"),
    AUTHENTICATION_REQUIRED(HttpStatus.UNAUTHORIZED, "Authentication required"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid credentials"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Forbidden"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "Resource not found"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed"),
    CRITERION_RETIRED(HttpStatus.CONFLICT, "Criterion version not selectable"),
    CRITERION_CHANGED(HttpStatus.CONFLICT, "Criterion has a newer version"),
    CATALOG_IDENTITY_EXISTS(HttpStatus.CONFLICT, "Catalog identity already exists"),
    CATALOG_REVIEW_REQUIRED(HttpStatus.CONFLICT, "Catalog review required"),
    INVALID_TRANSITION(HttpStatus.CONFLICT, "Transition not allowed"),
    ASSESSMENT_CHANGED(HttpStatus.CONFLICT, "Assessment changed"),
    PRIORITY_CHANGED(HttpStatus.CONFLICT, "Priority changed"),
    MAPPING_NOT_READY(HttpStatus.CONFLICT, "Mapping not ready"),
    MAPPING_STALE(HttpStatus.CONFLICT, "Mapping inputs changed"),
    DECISION_CHANGED(HttpStatus.CONFLICT, "Decision changed"),
    PLAN_CHANGED(HttpStatus.CONFLICT, "Plan changed"),
    SUGGESTION_CHANGED(HttpStatus.CONFLICT, "Suggestion changed"),
    FEEDBACK_CHANGED(HttpStatus.CONFLICT, "Feedback changed"),
    BUDGET_UNAVAILABLE(HttpStatus.CONFLICT, "Budget unavailable"),
    IDEMPOTENCY_CONFLICT(HttpStatus.CONFLICT, "Idempotency key reused"),
    STALE_REVISION(HttpStatus.PRECONDITION_FAILED, "Resource has changed"),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported media type"),
    INVALID_CRITERION(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid criterion"),
    INVALID_GOAL(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid goal"),
    INVALID_PRIORITY(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid priority"),
    INVALID_PLAN_STEP(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid plan step"),
    INVALID_REVIEW(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid review"),
    INVALID_FEEDBACK(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid feedback"),
    RESULT_REQUIRED(HttpStatus.UNPROCESSABLE_CONTENT, "Result required"),
    INVALID_DISPUTE(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid dispute"),
    INVALID_SCHEDULE(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid schedule"),
    MAPPING_REVIEW_UNAVAILABLE(HttpStatus.UNPROCESSABLE_CONTENT, "Mapping review unavailable"),
    INVALID_MAPPING(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid mapping"),
    INVALID_INPUT(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid input"),
    INVALID_PROVENANCE(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid source details"),
    INVALID_SCOPE(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid scope"),
    INVALID_VERIFICATION_CHALLENGE(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid verification challenge"),
    INVALID_RECOVERY_CHALLENGE(HttpStatus.UNPROCESSABLE_CONTENT, "Invalid recovery challenge"),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "Rate limited"),
    ADMISSION_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "Too many pending runs"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error"),
    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "Service unavailable");

    private final HttpStatus status;
    private final String title;

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }
}
