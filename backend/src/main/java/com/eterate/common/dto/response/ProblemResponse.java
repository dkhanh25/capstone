package com.eterate.common.dto.response;

import java.util.List;

import com.eterate.common.enums.ErrorCode;
import com.fasterxml.jackson.annotation.JsonInclude;

public record ProblemResponse(String type, String title, int status, String code, String correlationId,
        @JsonInclude(JsonInclude.Include.NON_EMPTY) List<FieldProblem> errors) {

    public static ProblemResponse of(ErrorCode errorCode, String correlationId, List<FieldProblem> errors) {
        return new ProblemResponse("/problems/" + errorCode.code().replace('_', '-'), errorCode.getTitle(),
                errorCode.getStatus().value(), errorCode.code(), correlationId, errors);
    }
}
