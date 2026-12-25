package com.eterate.exception;

import java.util.List;

import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.enums.ErrorCode;
import lombok.Getter;

@Getter
public class InvalidInputException extends ApiException {

    private final transient List<FieldProblem> problems;

    public InvalidInputException(ErrorCode errorCode, FieldProblem... problems) {
        super(errorCode);
        this.problems = List.of(problems);
    }
}
