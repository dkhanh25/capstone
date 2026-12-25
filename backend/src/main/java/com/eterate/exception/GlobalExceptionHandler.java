package com.eterate.exception;

import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

import com.eterate.common.dto.response.FieldProblem;
import com.eterate.common.dto.response.ProblemResponse;
import com.eterate.common.enums.ErrorCode;
import com.eterate.filter.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.core.JacksonException;
import tools.jackson.core.exc.InputCoercionException;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.exc.InvalidFormatException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String AUTHENTICATE_CHALLENGE = "Bearer realm=\"eterate\"";
    private static final Pattern WELL_FORMED_ID = Pattern.compile("[A-Za-z0-9_-]+");

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ProblemResponse> handleApiException(ApiException ex) {
        return render(ex.getErrorCode());
    }

    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<ProblemResponse> handleInvalidInput(InvalidInputException ex) {
        return render(ex.getErrorCode(), ex.getProblems());
    }

    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<ProblemResponse> handleTooManyRequests(TooManyRequestsException ex) {
        ResponseEntity<ProblemResponse> problem = render(ex.getErrorCode());
        return ResponseEntity.status(problem.getStatusCode()).headers(problem.getHeaders())
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getRetryAfter().plusMillis(999).toSeconds()))
                .body(problem.getBody());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemResponse> handleInvalidBody(MethodArgumentNotValidException ex, HttpServletRequest request) {
        return renderInvalidBody(request, ex.getFieldErrors());
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ProblemResponse> handleInvalidParameters(HandlerMethodValidationException ex, HttpServletRequest request) {
        boolean onlyBody = ex.getParameterValidationResults().stream()
                .allMatch(result -> result.getMethodParameter().hasParameterAnnotation(RequestBody.class));
        if (!onlyBody) {
            return render(ErrorCode.INVALID_REQUEST);
        }
        return renderInvalidBody(request, ex.getBeanResults().stream()
                .flatMap(result -> result.getFieldErrors().stream()).toList());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemResponse> handleUnreadableBody(HttpMessageNotReadableException ex, HttpServletRequest request) {
        if (isBrokenJson(ex.getCause())) {
            return render(ErrorCode.INVALID_REQUEST);
        }
        if (namesUnknownId(ex.getCause())) {
            return render(ErrorCode.RESOURCE_NOT_FOUND);
        }
        return render(invalidBodyCode(request, unreadableField(ex.getCause())));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        boolean inPath = ex.getParameter().hasParameterAnnotation(PathVariable.class);
        return render(inPath ? ErrorCode.RESOURCE_NOT_FOUND : ErrorCode.INVALID_REQUEST);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemResponse> handleUnknownRoute(NoResourceFoundException ex) {
        return render(ErrorCode.RESOURCE_NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return render(ErrorCode.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ProblemResponse> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        return render(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemResponse> handleUnauthenticated(AuthenticationException ex) {
        return render(ErrorCode.AUTHENTICATION_REQUIRED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemResponse> handleAccessDenied(AccessDeniedException ex) {
        return render(ErrorCode.FORBIDDEN);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ProblemResponse> handleOptimisticLock(OptimisticLockingFailureException ex) {
        return render(ErrorCode.STALE_REVISION);
    }

    @ExceptionHandler({ DataAccessResourceFailureException.class, TransientDataAccessException.class,
            CannotCreateTransactionException.class })
    public ResponseEntity<ProblemResponse> handleUnavailable(Exception ex) {
        log.warn("Storage unavailable: {}", ex.getClass().getSimpleName());
        return render(ErrorCode.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemResponse> handleUnexpected(Exception ex) {
        if (ex instanceof ErrorResponse && ((ErrorResponse) ex).getStatusCode().is4xxClientError()) {
            return render(ErrorCode.INVALID_REQUEST);
        }
        log.error("Unexpected error", ex);
        return render(ErrorCode.INTERNAL_ERROR);
    }

    private ResponseEntity<ProblemResponse> render(ErrorCode errorCode) {
        return render(errorCode, List.of());
    }

    private ResponseEntity<ProblemResponse> render(ErrorCode errorCode, List<FieldProblem> errors) {
        ResponseEntity.BodyBuilder response = ResponseEntity.status(errorCode.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON);
        if (errorCode.getStatus() == HttpStatus.UNAUTHORIZED) {
            response.header(HttpHeaders.WWW_AUTHENTICATE, AUTHENTICATE_CHALLENGE);
        }
        return response.body(ProblemResponse.of(errorCode, MDC.get(CorrelationIdFilter.MDC_KEY), errors));
    }

    private ResponseEntity<ProblemResponse> renderInvalidBody(HttpServletRequest request, List<FieldError> errors) {
        ErrorCode errorCode = invalidBodyCode(request, errors.stream().map(FieldError::getField).toList());
        return render(errorCode, errors.stream().map(this::toFieldProblem).toList());
    }

    private boolean isBrokenJson(Throwable cause) {
        boolean numberOutOfRange = cause instanceof InputCoercionException;
        return cause == null || (cause instanceof StreamReadException && !numberOutOfRange);
    }

    private boolean namesUnknownId(Throwable cause) {
        if (!(cause instanceof InvalidFormatException)) {
            return false;
        }
        InvalidFormatException mismatch = (InvalidFormatException) cause;
        return mismatch.getTargetType() == UUID.class
                && WELL_FORMED_ID.matcher(String.valueOf(mismatch.getValue())).matches();
    }

    private List<String> unreadableField(Throwable cause) {
        if (!(cause instanceof DatabindException)) {
            return List.of();
        }
        return ((DatabindException) cause).getPath().stream().limit(1)
                .map(JacksonException.Reference::getPropertyName).toList();
    }

    private ErrorCode invalidBodyCode(HttpServletRequest request, List<String> fields) {
        Object handler = request.getAttribute(HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE);
        if (!(handler instanceof HandlerMethod)) {
            return ErrorCode.INVALID_INPUT;
        }
        HandlerMethod method = (HandlerMethod) handler;
        InvalidFields group = method.getBeanType().getAnnotation(InvalidFields.class);
        if (group != null && !fields.isEmpty() && List.of(group.value()).containsAll(fields)) {
            return group.code();
        }
        InvalidBody annotation = method.getMethodAnnotation(InvalidBody.class);
        return annotation == null ? ErrorCode.INVALID_INPUT : annotation.value();
    }

    private FieldProblem toFieldProblem(FieldError error) {
        return new FieldProblem(toPointer(error.getField()), error.getDefaultMessage());
    }

    private String toPointer(String field) {
        return "#/" + field.replace("[", "/").replace("]", "").replace('.', '/');
    }
}
